package com.vatan.gpu;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Windows PE32+ native yürütülebilir dosyalarına (jpackage {@code VATAN.exe})
 * temiz bir {@code .vgpu} salt-okunur veri bölümü ekleyerek NVIDIA Optimus
 * ({@code NvOptimusEnablement = 1}) ve AMD PowerXpress
 * ({@code AmdPowerXpressRequestHighPerformance = 1}) dışa aktarımlarını tanımlar.
 */
public final class PeGpuExportPatcher {
    public static final String NV_EXPORT = "NvOptimusEnablement";
    public static final String AMD_EXPORT = "AmdPowerXpressRequestHighPerformance";
    private static final int IMAGE_FILE_MACHINE_AMD64 = 0x8664;
    private static final int PE32_PLUS_MAGIC = 0x020B;
    private static final int IMAGE_SCN_CNT_INITIALIZED_DATA = 0x00000040;
    private static final int IMAGE_SCN_MEM_READ = 0x40000000;
    private static final int SECTION_HEADER_SIZE = 40;
    private static final int MAX_EXPORT_COUNT = 65535;

    private record Section(String name, long vSize, long vRva, long rawSize, long rawPtr) {}
    private record ExportEntry(String name, int rva) {}

    private PeGpuExportPatcher() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Kullanım: PeGpuExportPatcher <VATAN.exe> [--inspect]");
            System.exit(2);
        }
        Path exe = Path.of(args[0]);
        if (args.length >= 2 && "--inspect".equalsIgnoreCase(args[1])) {
            List<String> exports = inspectExports(exe);
            System.out.println("EXPORTS=" + String.join(",", exports));
            return;
        }
        boolean patched = patchExecutableForDiscreteGpu(exe);
        List<String> exports = inspectExports(exe);
        System.out.println("PATCHED=" + patched + " EXPORTS=" + String.join(",", exports));
        if (!exports.contains(NV_EXPORT) || !exports.contains(AMD_EXPORT)) {
            throw new IllegalStateException("GPU yönlendirme dışa aktarımları doğrulanamadı: " + exports);
        }
    }

    public static List<String> inspectExports(Path exePath) throws IOException {
        byte[] data = Files.readAllBytes(exePath);
        ByteBuffer buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        int pe = validatePe32Plus(buf, data.length);
        int numSections = Short.toUnsignedInt(buf.getShort(pe + 6));
        int optSize = Short.toUnsignedInt(buf.getShort(pe + 20));
        long secOff = (long) pe + 24L + optSize;
        List<Section> sections = readSections(buf, secOff, numSections, data.length);
        long expRva = Integer.toUnsignedLong(buf.getInt(pe + 24 + 112));
        long expSize = Integer.toUnsignedLong(buf.getInt(pe + 24 + 116));
        if (expRva == 0L || expSize == 0L) {
            return List.of();
        }
        int eo = rvaToOffset(sections, expRva, 40L, data.length);
        long numNamesLong = Integer.toUnsignedLong(buf.getInt(eo + 24));
        if (numNamesLong > MAX_EXPORT_COUNT) {
            throw new IOException("Geçersiz PE dışa aktarım sayısı: " + numNamesLong);
        }
        int numNames = (int) numNamesLong;
        long anRva = Integer.toUnsignedLong(buf.getInt(eo + 32));
        int anOff = rvaToOffset(sections, anRva, (long) numNames * 4L, data.length);
        List<String> names = new ArrayList<>(numNames);
        for (int i = 0; i < numNames; i++) {
            long nrva = Integer.toUnsignedLong(buf.getInt(anOff + i * 4));
            names.add(readCString(data, rvaToOffset(sections, nrva, 1L, data.length)));
        }
        return names;
    }

    public static boolean patchExecutableForDiscreteGpu(Path exePath) throws IOException {
        if (exePath == null || !Files.exists(exePath)) {
            throw new IOException("PE dosyası bulunamadı: " + exePath);
        }
        clearReadOnlyIfSupported(exePath);

        byte[] orig = Files.readAllBytes(exePath);
        ByteBuffer origBuf = ByteBuffer.wrap(orig).order(ByteOrder.LITTLE_ENDIAN);
        int pe = validatePe32Plus(origBuf, orig.length);

        int numSections = Short.toUnsignedInt(origBuf.getShort(pe + 6));
        int optSize = Short.toUnsignedInt(origBuf.getShort(pe + 20));
        int secAlign = origBuf.getInt(pe + 24 + 32);
        int fileAlign = origBuf.getInt(pe + 24 + 36);
        long sizeOfHeaders = Integer.toUnsignedLong(origBuf.getInt(pe + 24 + 60));
        long secOff = (long) pe + 24L + optSize;

        if (!isPowerOfTwo(secAlign) || !isPowerOfTwo(fileAlign)) {
            throw new IOException("Geçersiz PE hizalama değeri (2'nin kuvveti olmalı).");
        }
        if (optSize >= 152 && origBuf.getInt(pe + 24 + 144) != 0) {
            throw new IOException("İmzalı (Authenticode) PE dosyası doğrudan yamalanamaz; imzayı yama sonrası uygulayın.");
        }

        List<Section> sections = readSections(origBuf, secOff, numSections, orig.length);
        String dllName = exePath.getFileName().toString();
        Map<String, Integer> exportMap = new LinkedHashMap<>();

        long expRva = Integer.toUnsignedLong(origBuf.getInt(pe + 24 + 112));
        long expSize = Integer.toUnsignedLong(origBuf.getInt(pe + 24 + 116));
        if (expRva != 0L && expSize != 0L) {
            int eo = rvaToOffset(sections, expRva, 40L, orig.length);
            long nameRva = Integer.toUnsignedLong(origBuf.getInt(eo + 12));
            long ordBase = Integer.toUnsignedLong(origBuf.getInt(eo + 16));
            long numFuncs = Integer.toUnsignedLong(origBuf.getInt(eo + 20));
            long numNames = Integer.toUnsignedLong(origBuf.getInt(eo + 24));
            if (numFuncs > MAX_EXPORT_COUNT || numNames > MAX_EXPORT_COUNT) {
                throw new IOException("PE dışa aktarım tablosu sınır dışı.");
            }
            if (ordBase != 1L || numFuncs != numNames) {
                throw new IOException("Özel ordinal tabanı veya adsız dışa aktarımlar içeren PE güvenli değil (ordBase=" + ordBase + ").");
            }
            long afRva = Integer.toUnsignedLong(origBuf.getInt(eo + 28));
            long anRva = Integer.toUnsignedLong(origBuf.getInt(eo + 32));
            long aoRva = Integer.toUnsignedLong(origBuf.getInt(eo + 36));
            dllName = readCString(orig, rvaToOffset(sections, nameRva, 1L, orig.length));
            int afOff = rvaToOffset(sections, afRva, numFuncs * 4L, orig.length);
            int anOff = rvaToOffset(sections, anRva, numNames * 4L, orig.length);
            int aoOff = rvaToOffset(sections, aoRva, numNames * 2L, orig.length);
            for (int i = 0; i < (int) numNames; i++) {
                String nm = readCString(orig, rvaToOffset(sections, Integer.toUnsignedLong(origBuf.getInt(anOff + i * 4)), 1L, orig.length));
                int ordIdx = Short.toUnsignedInt(origBuf.getShort(aoOff + i * 2));
                if (ordIdx >= (int) numFuncs) {
                    throw new IOException("PE ordinal indeksi sınır dışı: " + ordIdx);
                }
                int funcRva = origBuf.getInt(afOff + ordIdx * 4);
                exportMap.put(nm, funcRva);
            }
        }

        if (exportMap.containsKey(NV_EXPORT) && exportMap.containsKey(AMD_EXPORT)) {
            return false;
        }
        if (secOff + (long) (numSections + 1) * SECTION_HEADER_SIZE > sizeOfHeaders) {
            throw new IOException("PE başlığında yeni .vgpu bölüm başlığı için yeterli boş alan yok.");
        }

        long maxVaEnd = 0L;
        long maxRawEnd = 0L;
        for (Section s : sections) {
            long vaEnd = alignUp(s.vRva + Math.max(s.vSize, s.rawSize), secAlign);
            long rawEnd = alignUp(s.rawPtr + s.rawSize, fileAlign);
            if (vaEnd > maxVaEnd) maxVaEnd = vaEnd;
            if (rawEnd > maxRawEnd) maxRawEnd = rawEnd;
        }
        if (maxVaEnd > 0x7FFFFFFFL || maxRawEnd > 0x7FFFFFFFL) {
            throw new IOException("PE boyutu desteklenen sınırı aşıyor.");
        }

        int newRva = (int) maxVaEnd;
        int newRaw = (int) maxRawEnd;
        exportMap.put(NV_EXPORT, newRva);
        exportMap.put(AMD_EXPORT, newRva + 4);

        List<ExportEntry> sorted = new ArrayList<>();
        for (Map.Entry<String, Integer> e : exportMap.entrySet()) {
            sorted.add(new ExportEntry(e.getKey(), e.getValue()));
        }
        sorted.sort(Comparator.comparing(e -> e.name, (a, b) -> {
            byte[] ba = a.getBytes(StandardCharsets.US_ASCII);
            byte[] bb = b.getBytes(StandardCharsets.US_ASCII);
            return Arrays.compareUnsigned(ba, bb);
        }));

        int n = sorted.size();
        int edirOff = 16;
        int afOff = edirOff + 40;
        int anOff = afOff + n * 4;
        int aoOff = anOff + n * 4;
        int strOff = (int) alignUp(aoOff + n * 2L, 4);

        byte[] dllBytes = dllName.getBytes(StandardCharsets.US_ASCII);
        long estimatedLen = (long) strOff + dllBytes.length + 1L;
        for (ExportEntry e : sorted) {
            estimatedLen += e.name.getBytes(StandardCharsets.US_ASCII).length + 1L;
        }
        int rawSize = (int) alignUp(estimatedLen, fileAlign);
        byte[] secBytes = new byte[rawSize];
        ByteBuffer secBuf = ByteBuffer.wrap(secBytes).order(ByteOrder.LITTLE_ENDIAN);

        secBuf.putInt(0, 1); // NvOptimusEnablement = 1
        secBuf.putInt(4, 1); // AmdPowerXpressRequestHighPerformance = 1

        int dllNameOff = strOff;
        System.arraycopy(dllBytes, 0, secBytes, dllNameOff, dllBytes.length);
        secBytes[dllNameOff + dllBytes.length] = 0;
        int cur = dllNameOff + dllBytes.length + 1;

        for (int i = 0; i < n; i++) {
            ExportEntry e = sorted.get(i);
            byte[] nb = e.name.getBytes(StandardCharsets.US_ASCII);
            secBuf.putInt(afOff + i * 4, e.rva);
            secBuf.putShort(aoOff + i * 2, (short) i);
            secBuf.putInt(anOff + i * 4, newRva + cur);
            System.arraycopy(nb, 0, secBytes, cur, nb.length);
            secBytes[cur + nb.length] = 0;
            cur += nb.length + 1;
        }

        int edirSz = cur - edirOff;
        secBuf.putInt(edirOff, 0);
        secBuf.putInt(edirOff + 4, 0);
        secBuf.putShort(edirOff + 8, (short) 0);
        secBuf.putShort(edirOff + 10, (short) 0);
        secBuf.putInt(edirOff + 12, newRva + dllNameOff);
        secBuf.putInt(edirOff + 16, 1);
        secBuf.putInt(edirOff + 20, n);
        secBuf.putInt(edirOff + 24, n);
        secBuf.putInt(edirOff + 28, newRva + afOff);
        secBuf.putInt(edirOff + 32, newRva + anOff);
        secBuf.putInt(edirOff + 36, newRva + aoOff);

        int outLen = Math.max(orig.length, newRaw) + rawSize;
        byte[] out = Arrays.copyOf(orig, outLen);
        System.arraycopy(secBytes, 0, out, newRaw, rawSize);
        ByteBuffer outBuf = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);

        int nh = (int) secOff + numSections * SECTION_HEADER_SIZE;
        byte[] tag = ".vgpu".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(tag, 0, out, nh, tag.length);
        outBuf.putInt(nh + 8, cur);
        outBuf.putInt(nh + 12, newRva);
        outBuf.putInt(nh + 16, rawSize);
        outBuf.putInt(nh + 20, newRaw);
        outBuf.putInt(nh + 24, 0);
        outBuf.putInt(nh + 28, 0);
        outBuf.putShort(nh + 32, (short) 0);
        outBuf.putShort(nh + 34, (short) 0);
        outBuf.putInt(nh + 36, IMAGE_SCN_CNT_INITIALIZED_DATA | IMAGE_SCN_MEM_READ);

        outBuf.putShort(pe + 6, (short) (numSections + 1));
        outBuf.putInt(pe + 24 + 56, (int) alignUp((long) newRva + cur, secAlign));
        outBuf.putInt(pe + 24 + 64, 0);
        outBuf.putInt(pe + 24 + 112, newRva + edirOff);
        outBuf.putInt(pe + 24 + 116, edirSz);

        Path tmp = Files.createTempFile(exePath.toAbsolutePath().getParent(), "vgpu.", ".tmp");
        try {
            Files.write(tmp, out);
            try {
                Files.move(tmp, exePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, exePath, StandardCopyOption.REPLACE_EXISTING);
            }
            tmp = null;
        } finally {
            if (tmp != null) {
                try { Files.deleteIfExists(tmp); } catch (IOException ignored) { }
            }
        }
        return true;
    }

    private static int validatePe32Plus(ByteBuffer buf, int len) throws IOException {
        if (len < 0x40 || buf.get(0) != 'M' || buf.get(1) != 'Z') {
            throw new IOException("Geçersiz DOS/PE imzası (MZ bekleniyordu).");
        }
        long peLong = Integer.toUnsignedLong(buf.getInt(0x3C));
        if (peLong + 24L + 120L > len || peLong > Integer.MAX_VALUE) {
            throw new IOException("Geçersiz PE başlığı.");
        }
        int pe = (int) peLong;
        if (buf.getInt(pe) != 0x00004550) {
            throw new IOException("Geçersiz PE imzası.");
        }
        int machine = Short.toUnsignedInt(buf.getShort(pe + 4));
        if (machine != IMAGE_FILE_MACHINE_AMD64) {
            throw new IOException("Yalnızca x64 (AMD64) PE32+ destekleniyor; bulunan: 0x" + Integer.toHexString(machine));
        }
        int optSize = Short.toUnsignedInt(buf.getShort(pe + 20));
        if (optSize < 120 || peLong + 24L + optSize > len) {
            throw new IOException("Geçersiz PE optional header boyutu: " + optSize);
        }
        int magic = Short.toUnsignedInt(buf.getShort(pe + 24));
        if (magic != PE32_PLUS_MAGIC) {
            throw new IOException("Yalnızca PE32+ (0x20B) destekleniyor; bulunan: 0x" + Integer.toHexString(magic));
        }
        return pe;
    }

    private static List<Section> readSections(ByteBuffer buf, long secOff, int count, int fileLen) throws IOException {
        if (secOff < 0 || secOff + (long) count * SECTION_HEADER_SIZE > fileLen) {
            throw new IOException("PE bölüm tablosu dosya sınırlarını aşıyor.");
        }
        List<Section> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int o = (int) (secOff + (long) i * SECTION_HEADER_SIZE);
            byte[] nm = new byte[8];
            buf.position(o);
            buf.get(nm);
            String name = new String(nm, StandardCharsets.US_ASCII).trim().replace("\0", "");
            long vSize = Integer.toUnsignedLong(buf.getInt(o + 8));
            long vRva = Integer.toUnsignedLong(buf.getInt(o + 12));
            long rawSize = Integer.toUnsignedLong(buf.getInt(o + 16));
            long rawPtr = Integer.toUnsignedLong(buf.getInt(o + 20));
            list.add(new Section(name, vSize, vRva, rawSize, rawPtr));
        }
        return list;
    }

    private static int rvaToOffset(List<Section> sections, long rva, long neededBytes, int fileLen) throws IOException {
        for (Section s : sections) {
            if (rva >= s.vRva && (rva - s.vRva) < s.rawSize) {
                long delta = rva - s.vRva;
                long off = s.rawPtr + delta;
                if (delta + neededBytes <= s.rawSize && off >= 0 && off + neededBytes <= fileLen) {
                    return (int) off;
                }
            }
        }
        throw new IOException("RVA geçerli bir dosya bölümüne eşlenemedi: 0x" + Long.toHexString(rva));
    }

    private static String readCString(byte[] data, int off) throws IOException {
        if (off < 0 || off >= data.length) throw new IOException("PE metin ofseti sınır dışı: " + off);
        int end = off;
        while (end < data.length && data[end] != 0) end++;
        if (end >= data.length) throw new IOException("PE metni NUL sonlandırmasız.");
        return new String(data, off, end - off, StandardCharsets.US_ASCII);
    }

    private static boolean isPowerOfTwo(int v) {
        return v > 0 && (v & (v - 1)) == 0;
    }

    private static long alignUp(long value, int alignment) {
        if (alignment <= 1) return value;
        long mask = alignment - 1L;
        return (value + mask) & ~mask;
    }

    private static void clearReadOnlyIfSupported(Path path) {
        try {
            Object ro = Files.getAttribute(path, "dos:readonly");
            if (Boolean.TRUE.equals(ro)) {
                Files.setAttribute(path, "dos:readonly", false);
            }
        } catch (Throwable ignored) { }
    }
}
