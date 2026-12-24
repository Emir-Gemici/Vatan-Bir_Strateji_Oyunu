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
 *
 * <p>Bu yaklaşım Windows Kayıt Defteri'ne veya sistem ayarlarına hiç dokunmadan,
 * gerçek OpenGL/D3D render işlemini yapan native sürecin harici GPU'yu tercih etmesini sağlar.</p>
 */
public final class PeGpuExportPatcher {
    public static final String NV_EXPORT = "NvOptimusEnablement";
    public static final String AMD_EXPORT = "AmdPowerXpressRequestHighPerformance";
    private static final int IMAGE_FILE_MACHINE_AMD64 = 0x8664;
    private static final int PE32_PLUS_MAGIC = 0x020B;
    private static final int IMAGE_SCN_CNT_INITIALIZED_DATA = 0x00000040;
    private static final int IMAGE_SCN_MEM_READ = 0x40000000;
    private static final int SECTION_HEADER_SIZE = 40;

    private record Section(String name, int vSize, int vRva, int rawSize, int rawPtr) {}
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

    /**
     * PE32+ dosyasındaki tüm dışa aktarım isimlerini okur.
     */
    public static List<String> inspectExports(Path exePath) throws IOException {
        byte[] data = Files.readAllBytes(exePath);
        ByteBuffer buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        int pe = validatePe32Plus(buf, data.length);
        int numSections = Short.toUnsignedInt(buf.getShort(pe + 6));
        int optSize = Short.toUnsignedInt(buf.getShort(pe + 20));
        int secOff = pe + 24 + optSize;
        List<Section> sections = readSections(buf, secOff, numSections);
        int expRva = buf.getInt(pe + 24 + 112);
        int expSize = buf.getInt(pe + 24 + 116);
        if (expRva == 0 || expSize == 0) {
            return List.of();
        }
        int eo = rvaToOffset(sections, expRva);
        int numNames = buf.getInt(eo + 24);
        int anRva = buf.getInt(eo + 32);
        List<String> names = new ArrayList<>(numNames);
        int anOff = rvaToOffset(sections, anRva);
        for (int i = 0; i < numNames; i++) {
            int nrva = buf.getInt(anOff + i * 4);
            names.add(readCString(data, rvaToOffset(sections, nrva)));
        }
        return names;
    }

    /**
     * PE32+ yürütülebilir dosyasına {@code NvOptimusEnablement=1} ve
     * {@code AmdPowerXpressRequestHighPerformance=1} dışa aktarımlarını ekler.
     *
     * @return yeni yama uygulandıysa {@code true}, zaten mevcutsa {@code false}.
     */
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
        int sizeOfHeaders = origBuf.getInt(pe + 24 + 60);
        int secOff = pe + 24 + optSize;

        List<Section> sections = readSections(origBuf, secOff, numSections);
        String dllName = exePath.getFileName().toString();
        Map<String, Integer> exportMap = new LinkedHashMap<>();

        int expRva = origBuf.getInt(pe + 24 + 112);
        int expSize = origBuf.getInt(pe + 24 + 116);
        if (expRva != 0 && expSize != 0) {
            int eo = rvaToOffset(sections, expRva);
            int nameRva = origBuf.getInt(eo + 12);
            int numNames = origBuf.getInt(eo + 24);
            int afRva = origBuf.getInt(eo + 28);
            int anRva = origBuf.getInt(eo + 32);
            int aoRva = origBuf.getInt(eo + 36);
            dllName = readCString(orig, rvaToOffset(sections, nameRva));
            int afOff = rvaToOffset(sections, afRva);
            int anOff = rvaToOffset(sections, anRva);
            int aoOff = rvaToOffset(sections, aoRva);
            for (int i = 0; i < numNames; i++) {
                String nm = readCString(orig, rvaToOffset(sections, origBuf.getInt(anOff + i * 4)));
                int ordIdx = Short.toUnsignedInt(origBuf.getShort(aoOff + i * 2));
                int funcRva = origBuf.getInt(afOff + ordIdx * 4);
                exportMap.put(nm, funcRva);
            }
        }

        if (exportMap.containsKey(NV_EXPORT) && exportMap.containsKey(AMD_EXPORT)) {
            return false;
        }
        if (secOff + (numSections + 1) * SECTION_HEADER_SIZE > sizeOfHeaders) {
            throw new IOException("PE başlığında yeni .vgpu bölüm başlığı için yeterli boş alan yok.");
        }

        int maxVaEnd = 0;
        int maxRawEnd = 0;
        for (Section s : sections) {
            int vaEnd = alignUp(s.vRva + Math.max(s.vSize, s.rawSize), secAlign);
            int rawEnd = alignUp(s.rawPtr + s.rawSize, fileAlign);
            if (vaEnd > maxVaEnd) maxVaEnd = vaEnd;
            if (rawEnd > maxRawEnd) maxRawEnd = rawEnd;
        }

        int newRva = maxVaEnd;
        int newRaw = maxRawEnd;
        exportMap.put(NV_EXPORT, newRva);
        exportMap.put(AMD_EXPORT, newRva + 4);

        List<ExportEntry> sorted = new ArrayList<>();
        for (Map.Entry<String, Integer> e : exportMap.entrySet()) {
            sorted.add(new ExportEntry(e.getKey(), e.getValue()));
        }
        // Windows PE export binary search requires strict ASCII lexicographical order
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
        int strOff = alignUp(aoOff + n * 2, 4);

        byte[] dllBytes = dllName.getBytes(StandardCharsets.US_ASCII);
        int estimatedLen = strOff + dllBytes.length + 1;
        for (ExportEntry e : sorted) {
            estimatedLen += e.name.getBytes(StandardCharsets.US_ASCII).length + 1;
        }
        int rawSize = alignUp(estimatedLen, fileAlign);
        byte[] secBytes = new byte[rawSize];
        ByteBuffer secBuf = ByteBuffer.wrap(secBytes).order(ByteOrder.LITTLE_ENDIAN);

        // DWORD NvOptimusEnablement = 1; DWORD AmdPowerXpressRequestHighPerformance = 1;
        secBuf.putInt(0, 1);
        secBuf.putInt(4, 1);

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
        secBuf.putInt(edirOff, 0);              // Characteristics
        secBuf.putInt(edirOff + 4, 0);          // TimeDateStamp
        secBuf.putShort(edirOff + 8, (short) 0);
        secBuf.putShort(edirOff + 10, (short) 0);
        secBuf.putInt(edirOff + 12, newRva + dllNameOff);
        secBuf.putInt(edirOff + 16, 1);         // Ordinal Base
        secBuf.putInt(edirOff + 20, n);         // NumberOfFunctions
        secBuf.putInt(edirOff + 24, n);         // NumberOfNames
        secBuf.putInt(edirOff + 28, newRva + afOff);
        secBuf.putInt(edirOff + 32, newRva + anOff);
        secBuf.putInt(edirOff + 36, newRva + aoOff);

        int outLen = Math.max(orig.length, newRaw) + rawSize;
        byte[] out = Arrays.copyOf(orig, outLen);
        System.arraycopy(secBytes, 0, out, newRaw, rawSize);
        ByteBuffer outBuf = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN);

        int nh = secOff + numSections * SECTION_HEADER_SIZE;
        byte[] secName = new byte[8];
        byte[] tag = ".vgpu".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(tag, 0, secName, 0, tag.length);
        System.arraycopy(secName, 0, out, nh, 8);
        outBuf.putInt(nh + 8, cur);             // VirtualSize
        outBuf.putInt(nh + 12, newRva);         // VirtualAddress
        outBuf.putInt(nh + 16, rawSize);        // SizeOfRawData
        outBuf.putInt(nh + 20, newRaw);         // PointerToRawData
        outBuf.putInt(nh + 24, 0);
        outBuf.putInt(nh + 28, 0);
        outBuf.putShort(nh + 32, (short) 0);
        outBuf.putShort(nh + 34, (short) 0);
        outBuf.putInt(nh + 36, IMAGE_SCN_CNT_INITIALIZED_DATA | IMAGE_SCN_MEM_READ);

        outBuf.putShort(pe + 6, (short) (numSections + 1));
        outBuf.putInt(pe + 24 + 56, alignUp(newRva + cur, secAlign)); // SizeOfImage
        outBuf.putInt(pe + 24 + 64, 0);                               // CheckSum
        outBuf.putInt(pe + 24 + 112, newRva + edirOff);               // Export DataDirectory RVA
        outBuf.putInt(pe + 24 + 116, edirSz);                         // Export DataDirectory Size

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
        int pe = buf.getInt(0x3C);
        if (pe < 0 || pe + 24 + 120 > len || buf.getInt(pe) != 0x00004550) {
            throw new IOException("Geçersiz PE başlığı.");
        }
        int machine = Short.toUnsignedInt(buf.getShort(pe + 4));
        if (machine != IMAGE_FILE_MACHINE_AMD64) {
            throw new IOException("Yalnızca x64 (AMD64) PE32+ destekleniyor; bulunan: 0x" + Integer.toHexString(machine));
        }
        int magic = Short.toUnsignedInt(buf.getShort(pe + 24));
        if (magic != PE32_PLUS_MAGIC) {
            throw new IOException("Yalnızca PE32+ (0x20B) destekleniyor; bulunan: 0x" + Integer.toHexString(magic));
        }
        return pe;
    }

    private static List<Section> readSections(ByteBuffer buf, int secOff, int count) {
        List<Section> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int o = secOff + i * SECTION_HEADER_SIZE;
            byte[] nm = new byte[8];
            buf.position(o);
            buf.get(nm);
            String name = new String(nm, StandardCharsets.US_ASCII).trim().replace("\0", "");
            int vSize = buf.getInt(o + 8);
            int vRva = buf.getInt(o + 12);
            int rawSize = buf.getInt(o + 16);
            int rawPtr = buf.getInt(o + 20);
            list.add(new Section(name, vSize, vRva, rawSize, rawPtr));
        }
        return list;
    }

    private static int rvaToOffset(List<Section> sections, int rva) throws IOException {
        for (Section s : sections) {
            int span = Math.max(s.vSize, s.rawSize);
            if (rva >= s.vRva && rva < s.vRva + span) {
                return s.rawPtr + (rva - s.vRva);
            }
        }
        throw new IOException("RVA herhangi bir PE bölümüne eşlenemedi: 0x" + Integer.toHexString(rva));
    }

    private static String readCString(byte[] data, int off) {
        int end = off;
        while (end < data.length && data[end] != 0) end++;
        return new String(data, off, end - off, StandardCharsets.US_ASCII);
    }

    private static int alignUp(int value, int alignment) {
        if (alignment <= 1) return value;
        return (value + alignment - 1) & ~(alignment - 1);
    }

    private static void clearReadOnlyIfSupported(Path path) {
        try {
            Object ro = Files.getAttribute(path, "dos:readonly");
            if (Boolean.TRUE.equals(ro)) {
                Files.setAttribute(path, "dos:readonly", false);
            }
        } catch (Throwable ignored) {
            // Non-Windows or filesystem without DOS attributes
        }
    }
}
