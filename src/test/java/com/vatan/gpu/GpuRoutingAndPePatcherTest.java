package com.vatan.gpu;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GpuRoutingAndPePatcherTest {

    @TempDir
    Path tempDir;

    @Test
    void fourTierPolicyRespectsPriorityOrder() {
        GpuAdapterInfo igpu = new GpuAdapterInfo("vk:8086:1:0", "Intel(R) Graphics", "Intel",
                GpuAdapterInfo.AdapterKind.INTEGRATED, 0, "32.0", "", true);
        GpuAdapterInfo dgpuLow = new GpuAdapterInfo("vk:1002:2:1", "AMD Radeon RX 7600M", "AMD",
                GpuAdapterInfo.AdapterKind.DISCRETE, 8192, "24.1", "", false);
        GpuAdapterInfo dgpuHigh = new GpuAdapterInfo("vk:10de:3:2", "NVIDIA GeForce RTX 5080 Laptop GPU", "NVIDIA",
                GpuAdapterInfo.AdapterKind.DISCRETE, 16303, "621.47", "", false);
        GpuAdapterInfo sw = new GpuAdapterInfo("sw:0", "Software", "Software",
                GpuAdapterInfo.AdapterKind.SOFTWARE, 0, "1.0", "", false);

        List<GpuAdapterInfo> all = List.of(igpu, dgpuLow, dgpuHigh, sw);

        // Tier 2: AUTO_DGPU picks highest-VRAM discrete GPU (RTX 5080)
        var auto = GpuDiscoveryService.selectTargetAdapter(all, GpuPreference.AUTO_DGPU, "");
        assertEquals("NVIDIA GeForce RTX 5080 Laptop GPU", auto.targetAdapter().name());
        assertEquals("DISCRETE", auto.nativeHostMode());

        // Power saving picks integrated GPU
        var save = GpuDiscoveryService.selectTargetAdapter(all, GpuPreference.POWER_SAVING, "");
        assertEquals("Intel(R) Graphics", save.targetAdapter().name());
        assertTrue(save.prefersPowerSaveHost());

        // Tier 1: MANUAL picks user-chosen adapter and honestly warns on multi-dGPU limitation
        var manual = GpuDiscoveryService.selectTargetAdapter(all, GpuPreference.MANUAL, "vk:1002:2:1");
        assertEquals("AMD Radeon RX 7600M", manual.targetAdapter().name());
        assertFalse(manual.manualPinLimitationNote().isBlank(), "Multi-dGPU limitation must be disclosed honestly");

        // Missing manual GPU falls back cleanly with explanation
        var missing = GpuDiscoveryService.selectTargetAdapter(all, GpuPreference.MANUAL, "vk:dead:beef:9");
        assertEquals("NVIDIA GeForce RTX 5080 Laptop GPU", missing.targetAdapter().name());
        assertFalse(missing.fallbackReason().isBlank());

        // No discrete -> integrated fallback
        var igpuOnly = GpuDiscoveryService.selectTargetAdapter(List.of(igpu, sw), GpuPreference.AUTO_DGPU, "");
        assertEquals("Intel(R) Graphics", igpuOnly.targetAdapter().name());
        assertTrue(igpuOnly.prefersPowerSaveHost());

        // Software only -> safe software mode
        var swOnly = GpuDiscoveryService.selectTargetAdapter(List.of(sw), GpuPreference.AUTO_DGPU, "");
        assertEquals("Software", swOnly.targetAdapter().name());
        assertFalse(swOnly.fallbackReason().isBlank());
    }

    @Test
    void peGpuExportPatcherAddsSortedExportsAndIsIdempotent() throws Exception {
        Path fakePe = tempDir.resolve("fake_pe64.exe");
        Files.write(fakePe, buildMinimalPe32PlusWithOneExport("jvmLauncherGetAPI"));

        assertEquals(List.of("jvmLauncherGetAPI"), PeGpuExportPatcher.inspectExports(fakePe));

        boolean first = PeGpuExportPatcher.patchExecutableForDiscreteGpu(fakePe);
        assertTrue(first);
        List<String> after = PeGpuExportPatcher.inspectExports(fakePe);
        assertEquals(List.of(
                "AmdPowerXpressRequestHighPerformance",
                "NvOptimusEnablement",
                "jvmLauncherGetAPI"
        ), after, "Exports must preserve original symbol and be strictly ASCII-sorted");

        // Idempotent second call
        boolean second = PeGpuExportPatcher.patchExecutableForDiscreteGpu(fakePe);
        assertFalse(second);
    }

    @Test
    void peGpuExportPatcherRejectsInvalidFiles() throws Exception {
        Path bad = tempDir.resolve("not_a_pe.bin");
        Files.write(bad, "hello world".getBytes(StandardCharsets.UTF_8));
        assertThrows(java.io.IOException.class, () -> PeGpuExportPatcher.patchExecutableForDiscreteGpu(bad));
    }

    private static byte[] buildMinimalPe32PlusWithOneExport(String symbol) {
        byte[] buf = new byte[0x800];
        ByteBuffer b = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN);
        buf[0] = 'M'; buf[1] = 'Z';
        int pe = 0x80;
        b.putInt(0x3C, pe);
        b.putInt(pe, 0x00004550); // PE\0\0
        b.putShort(pe + 4, (short) 0x8664); // AMD64
        b.putShort(pe + 6, (short) 1);      // 1 section
        b.putShort(pe + 20, (short) 240);   // SizeOfOptionalHeader
        b.putShort(pe + 24, (short) 0x20B); // PE32+
        b.putInt(pe + 24 + 32, 0x1000);     // SectionAlignment
        b.putInt(pe + 24 + 36, 0x200);      // FileAlignment
        b.putInt(pe + 24 + 56, 0x2000);     // SizeOfImage
        b.putInt(pe + 24 + 60, 0x200);      // SizeOfHeaders
        b.putInt(pe + 24 + 112, 0x1000);    // Export RVA
        b.putInt(pe + 24 + 116, 0x80);      // Export Size

        int sh = pe + 24 + 240;
        System.arraycopy(".rdata\0\0".getBytes(StandardCharsets.US_ASCII), 0, buf, sh, 8);
        b.putInt(sh + 8, 0x200);
        b.putInt(sh + 12, 0x1000);
        b.putInt(sh + 16, 0x200);
        b.putInt(sh + 20, 0x200);
        b.putInt(sh + 36, 0x40000040);

        int eo = 0x200;
        b.putInt(eo + 12, 0x1040); // Name RVA
        b.putInt(eo + 16, 1);      // Base
        b.putInt(eo + 20, 1);      // NumFuncs
        b.putInt(eo + 24, 1);      // NumNames
        b.putInt(eo + 28, 0x1030); // AddressOfFunctions
        b.putInt(eo + 32, 0x1034); // AddressOfNames
        b.putInt(eo + 36, 0x1038); // AddressOfNameOrdinals
        b.putInt(0x230, 0x1080);   // Dummy func RVA
        b.putInt(0x234, 0x1050);   // Symbol name RVA
        b.putShort(0x238, (short) 0);
        byte[] dll = "test.exe\0".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(dll, 0, buf, 0x240, dll.length);
        byte[] sym = (symbol + "\0").getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(sym, 0, buf, 0x250, sym.length);
        return buf;
    }
}
