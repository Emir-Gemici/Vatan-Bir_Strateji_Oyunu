package com.vatan.ui.model;

import com.vatan.ui.UiI18n;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 16:9, 16:10 (örn. 1920×1200, 2560×1600, 3840×2400) ve 21:9 geniş ekran destekli
 * çözünürlük, pencere modu, arayüz ölçeği ve kaplama (cover-crop) matematik yardımcıları.
 */
public final class DisplayPreset {

    public enum AspectFilter {
        ALL("Tümü", "All"),
        RATIO_16_10("16:10", "16:10"),
        RATIO_16_9("16:9", "16:9"),
        RATIO_21_9("21:9", "21:9");

        private final String labelTr;
        private final String labelEn;

        AspectFilter(String labelTr, String labelEn) {
            this.labelTr = labelTr;
            this.labelEn = labelEn;
        }

        public String getLabel() {
            return UiI18n.t(labelTr, labelEn);
        }
    }

    public enum WindowMode {
        WINDOWED("Pencereli", "Windowed"),
        BORDERLESS("Çerçevesiz Tam Ekran", "Borderless Fullscreen"),
        FULLSCREEN("Tam Ekran", "Fullscreen");

        private final String labelTr;
        private final String labelEn;

        WindowMode(String labelTr, String labelEn) {
            this.labelTr = labelTr;
            this.labelEn = labelEn;
        }

        public String getLabel() {
            return UiI18n.t(labelTr, labelEn);
        }

        public static WindowMode fromString(String value) {
            if (value == null || value.isBlank()) return WINDOWED;
            for (WindowMode m : values()) {
                if (m.name().equalsIgnoreCase(value.trim())) return m;
            }
            return WINDOWED;
        }
    }

    public record ResolutionOption(String id, int width, int height, AspectFilter aspect, String label) {
        public boolean isAuto() {
            return width <= 0 || height <= 0;
        }

        public String localizedLabel() {
            if (isAuto()) {
                return UiI18n.t("Otomatik (Ekran Çözünürlüğü)", "Automatic (Native Display)");
            }
            return label;
        }

        @Override
        public String toString() {
            return localizedLabel();
        }
    }

    public static final List<String> UI_SCALE_MODES = List.of(
            "AUTO", "90%", "100%", "115%", "125%", "150%", "175%"
    );

    private static final List<ResolutionOption> PRESETS = List.of(
            new ResolutionOption("AUTO", 0, 0, AspectFilter.ALL, "Otomatik (Ekran Çözünürlüğü)"),
            // 16:10 (modern laptop ve üretkenlik monitörleri)
            new ResolutionOption("1280x800", 1280, 800, AspectFilter.RATIO_16_10, "1280 × 800  (16:10 WXGA)"),
            new ResolutionOption("1440x900", 1440, 900, AspectFilter.RATIO_16_10, "1440 × 900  (16:10 WXGA+)"),
            new ResolutionOption("1680x1050", 1680, 1050, AspectFilter.RATIO_16_10, "1680 × 1050  (16:10 WSXGA+)"),
            new ResolutionOption("1920x1200", 1920, 1200, AspectFilter.RATIO_16_10, "1920 × 1200  (16:10 WUXGA)"),
            new ResolutionOption("2560x1600", 2560, 1600, AspectFilter.RATIO_16_10, "2560 × 1600  (16:10 WQXGA)"),
            new ResolutionOption("3840x2400", 3840, 2400, AspectFilter.RATIO_16_10, "3840 × 2400  (16:10 WQUXGA)"),
            // 16:9
            new ResolutionOption("1280x720", 1280, 720, AspectFilter.RATIO_16_9, "1280 × 720  (16:9 HD)"),
            new ResolutionOption("1366x768", 1366, 768, AspectFilter.RATIO_16_9, "1366 × 768  (16:9 Laptop)"),
            new ResolutionOption("1600x900", 1600, 900, AspectFilter.RATIO_16_9, "1600 × 900  (16:9 HD+)"),
            new ResolutionOption("1920x1080", 1920, 1080, AspectFilter.RATIO_16_9, "1920 × 1080  (16:9 Full HD)"),
            new ResolutionOption("2560x1440", 2560, 1440, AspectFilter.RATIO_16_9, "2560 × 1440  (16:9 QHD)"),
            new ResolutionOption("3840x2160", 3840, 2160, AspectFilter.RATIO_16_9, "3840 × 2160  (16:9 4K UHD)"),
            // 21:9 Ultrawide
            new ResolutionOption("2560x1080", 2560, 1080, AspectFilter.RATIO_21_9, "2560 × 1080  (21:9 Ultrawide)"),
            new ResolutionOption("3440x1440", 3440, 1440, AspectFilter.RATIO_21_9, "3440 × 1440  (21:9 UWQHD)")
    );

    private DisplayPreset() {
    }

    public static List<ResolutionOption> all() {
        return PRESETS;
    }

    public static List<ResolutionOption> filterBy(AspectFilter filter) {
        if (filter == null || filter == AspectFilter.ALL) {
            return PRESETS;
        }
        List<ResolutionOption> out = new ArrayList<>();
        out.add(PRESETS.get(0)); // AUTO her zaman kullanılabilir
        for (ResolutionOption opt : PRESETS) {
            if (opt.aspect() == filter) {
                out.add(opt);
            }
        }
        return out;
    }

    public static ResolutionOption findById(String id) {
        if (id == null || id.isBlank()) return PRESETS.get(0);
        String norm = id.trim().toLowerCase(Locale.ROOT);
        for (ResolutionOption opt : PRESETS) {
            if (opt.id().toLowerCase(Locale.ROOT).equals(norm)) return opt;
        }
        return PRESETS.get(0);
    }

    public static String detectAspectLabel(int width, int height) {
        if (width <= 0 || height <= 0) return UiI18n.t("Bilinmiyor", "Unknown");
        double ratio = width / (double) height;
        if (Math.abs(ratio - (16.0 / 10.0)) < 0.04) return "16:10";
        if (Math.abs(ratio - (16.0 / 9.0)) < 0.04) return "16:9";
        if (Math.abs(ratio - (21.0 / 9.0)) < 0.12) return "21:9";
        if (Math.abs(ratio - (3.0 / 2.0)) < 0.04) return "3:2";
        if (Math.abs(ratio - (4.0 / 3.0)) < 0.04) return "4:3";
        return String.format(Locale.US, "%.2f:1", ratio);
    }

    public static double computeAutoUiScale(double viewW, double viewH) {
        if (viewW <= 0 || viewH <= 0) return 1.0;
        double s = Math.min(viewW / 1380.0, viewH / 820.0);
        return Math.max(0.90, Math.min(1.85, s));
    }

    public static double resolveUiScale(String scaleMode, double viewW, double viewH) {
        if (scaleMode == null || scaleMode.isBlank() || "AUTO".equalsIgnoreCase(scaleMode.trim())) {
            return computeAutoUiScale(viewW, viewH);
        }
        String digits = scaleMode.trim().replace("%", "");
        try {
            double pct = Double.parseDouble(digits) / 100.0;
            return Math.max(0.80, Math.min(2.0, pct));
        } catch (NumberFormatException ignored) {
            return computeAutoUiScale(viewW, viewH);
        }
    }

    /**
     * Arka plan yağlıboya görselini 16:10, 16:9 ve 21:9 ekranlarda bozulma ve siyah bant olmadan
     * tam kaplayacak (CSS background-size: cover benzeri) kırpma penceresini döndürür: [x, y, w, h].
     */
    public static double[] computeCoverViewport(double imgW, double imgH, double viewW, double viewH) {
        if (imgW <= 0 || imgH <= 0 || viewW <= 0 || viewH <= 0) {
            return new double[]{0, 0, Math.max(1, imgW), Math.max(1, imgH)};
        }
        double imgRatio = imgW / imgH;
        double viewRatio = viewW / viewH;
        if (imgRatio > viewRatio) {
            double cropW = imgH * viewRatio;
            double x = (imgW - cropW) * 0.5;
            return new double[]{x, 0.0, cropW, imgH};
        } else {
            double cropH = imgW / viewRatio;
            double y = (imgH - cropH) * 0.5;
            return new double[]{0.0, y, imgW, cropH};
        }
    }

    public static int[] clampWindowToBounds(int reqW, int reqH, double maxW, double maxH) {
        int safeMaxW = Math.max(960, (int) Math.floor(maxW));
        int safeMaxH = Math.max(600, (int) Math.floor(maxH));
        int w = Math.max(960, Math.min(reqW, safeMaxW));
        int h = Math.max(600, Math.min(reqH, safeMaxH));
        return new int[]{w, h};
    }

    /**
     * Modal pencere boyutlarını aktif sahne sınırlarına (48px nefes payıyla) sığdırır;
     * küçük pencereleri gereksiz yere büyütmez.
     */
    public static double[] clampModalSize(double requestedW, double requestedH, double sceneW, double sceneH) {
        double safeSceneW = sceneW > 100.0 ? sceneW : 1280.0;
        double safeSceneH = sceneH > 100.0 ? sceneH : 720.0;
        double capW = Math.min(requestedW, Math.max(320.0, safeSceneW - 48.0));
        double capH = Math.min(requestedH, Math.max(240.0, safeSceneH - 48.0));
        return new double[]{capW, capH};
    }

    /**
     * F11 kısayolu için pencere modu geçişi: hem Tam Ekran hem Çerçevesiz Tam Ekran
     * modundan Pencereli moda döner; aksi hâlde Tam Ekran moduna geçer.
     */
    public static WindowMode toggleFullscreenKey(WindowMode current) {
        if (current == WindowMode.FULLSCREEN || current == WindowMode.BORDERLESS) {
            return WindowMode.WINDOWED;
        }
        return WindowMode.FULLSCREEN;
    }
}
