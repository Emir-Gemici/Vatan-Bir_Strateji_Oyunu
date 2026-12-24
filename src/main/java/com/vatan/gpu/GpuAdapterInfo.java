package com.vatan.gpu;

import java.util.Locale;

/**
 * Sistemde keşfedilen bir grafik adaptörünün doğrulanmış donanım meta verisi.
 */
public record GpuAdapterInfo(
        String id,
        String name,
        String vendor,
        AdapterKind kind,
        long dedicatedVramMb,
        String driverVersion,
        String pciBusId,
        boolean primaryDisplay
) {
    public enum AdapterKind {
        DISCRETE("Harici GPU", "Discrete GPU"),
        INTEGRATED("Entegre GPU", "Integrated GPU"),
        VIRTUAL("Sanal GPU", "Virtual GPU"),
        SOFTWARE("Yazılımsal", "Software"),
        UNKNOWN("Bilinmiyor", "Unknown");

        private final String labelTr;
        private final String labelEn;

        AdapterKind(String labelTr, String labelEn) {
            this.labelTr = labelTr;
            this.labelEn = labelEn;
        }

        public String getLabel(boolean english) {
            return english ? labelEn : labelTr;
        }
    }

    public boolean isDiscrete() {
        return kind == AdapterKind.DISCRETE;
    }

    public boolean isIntegrated() {
        return kind == AdapterKind.INTEGRATED;
    }

    public boolean isSoftware() {
        return kind == AdapterKind.SOFTWARE;
    }

    public String displayLabel(boolean english) {
        String vram = dedicatedVramMb > 0 ? (" • " + dedicatedVramMb + " MiB") : "";
        return name + " [" + kind.getLabel(english) + vram + "]";
    }

    public static String vendorFromPciId(int vendorId) {
        return switch (vendorId) {
            case 0x10DE -> "NVIDIA";
            case 0x1002, 0x1022 -> "AMD";
            case 0x8086 -> "Intel";
            case 0x1414 -> "Microsoft";
            case 0x106B -> "Apple";
            default -> String.format(Locale.ROOT, "Vendor 0x%04X", vendorId);
        };
    }

    public static String vendorFromName(String name) {
        if (name == null) return "Unknown";
        String n = name.toUpperCase(Locale.ROOT);
        if (n.contains("NVIDIA") || n.contains("GEFORCE") || n.contains("RTX") || n.contains("GTX") || n.contains("QUADRO")) {
            return "NVIDIA";
        }
        if (n.contains("AMD") || n.contains("RADEON") || n.contains("ATI")) {
            return "AMD";
        }
        if (n.contains("INTEL") || n.contains("UHD") || n.contains("IRIS") || n.contains("ARC")) {
            return "Intel";
        }
        if (n.contains("APPLE") || n.contains("M1") || n.contains("M2") || n.contains("M3") || n.contains("M4")) {
            return "Apple";
        }
        if (n.contains("LLVMP") || n.contains("SWIFT") || n.contains("SOFTWARE") || n.contains("WARP")) {
            return "Software";
        }
        return "Unknown";
    }
}
