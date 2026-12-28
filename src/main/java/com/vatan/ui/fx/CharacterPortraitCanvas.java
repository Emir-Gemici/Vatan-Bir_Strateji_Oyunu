package com.vatan.ui.fx;

import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.WarMapLayout;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;

/**
 * Altın çerçeveli yağlıboya tarihsel karakter portresi.
 * Hem yuvarlak HUD portresini hem büyük dikdörtgen sinematik sahne portresini destekler;
 * duygu durumu (Mood), güven/gerilim ışıklandırması ve zamanla yaşlanma/patina etkisini yansıtır.
 */
public class CharacterPortraitCanvas extends Canvas {
    public enum Mood {
        CALM("Sükûnet", "Calm", "#d4a843"),
        TRUSTED("Güvenilir", "Trusted", "#52d18e"),
        TENSE("Gergin", "Tense", "#f0b44c"),
        CRISIS("Kriz", "Crisis", "#e5544b"),
        SOLEMN("Vakar", "Solemn", "#8ea7bf"),
        TRIUMPH("Zafer", "Triumphant", "#ffe28a");

        private final String label;
        private final String english;
        private final String accentHex;

        Mood(String label, String english, String accentHex) {
            this.label = label;
            this.english = english;
            this.accentHex = accentHex;
        }

        public String getLabel() { return com.vatan.ui.UiI18n.t(label, english); }
        public String getAccentHex() { return accentHex; }

        public static Mood fromContext(double tension, Integer trust) {
            if (tension >= 0.72) return CRISIS;
            if (trust != null && trust <= -20) return TENSE;
            if (tension >= 0.48) return TENSE;
            if (trust != null && trust >= 45) return TRUSTED;
            return CALM;
        }
    }

    private boolean rectangular = false;

    public CharacterPortraitCanvas(double size) {
        this(size, size, false);
    }

    public CharacterPortraitCanvas(double width, double height, boolean rectangular) {
        super(width, height);
        this.rectangular = rectangular;
        draw("Anlatıcı", "ch1", EraTheme.OTTOMAN_GOLDEN, 0.25, Mood.CALM, 0.0);
    }

    public void draw(String speaker, String chapterId, EraTheme theme, double tension) {
        draw(speaker, chapterId, theme, tension, Mood.fromContext(tension, null), 0.0);
    }

    public void draw(String speaker, String chapterId, EraTheme theme, double tension, Mood mood, double chapterProgress) {
        double w = getWidth();
        double h = getHeight();
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        EraTheme resolvedTheme = theme == null ? EraTheme.OTTOMAN_GOLDEN : theme;
        Mood m = mood == null ? Mood.fromContext(tension, null) : mood;
        Color ringColor = m == Mood.CALM ? Color.web(resolvedTheme.getHighlightHex()) : Color.web(m.getAccentHex());
        double prog = Math.max(0.0, Math.min(1.0, chapterProgress));

        Image portrait = null;
        try {
            portrait = PortraitLibrary.loadPortrait(speaker, chapterId);
        } catch (Throwable ignored) { }

        if (rectangular) {
            drawRectangular(g, w, h, speaker, chapterId, portrait, ringColor, m, prog);
        } else {
            drawCircular(g, w, h, speaker, chapterId, portrait, ringColor, m, prog);
        }
    }

    private void drawRectangular(GraphicsContext g, double w, double h, String speaker, String chapterId,
                                 Image portrait, Color ringColor, Mood mood, double prog) {
        double pad = 6;
        double ix = pad, iy = pad, iw = w - pad * 2, ih = h - pad * 2;

        // Dış yumuşak atmosfer ışığı
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, ringColor.deriveColor(0, 1, 1, 0.20)),
                new Stop(1, Color.rgb(8, 6, 5, 0.92))));
        g.fillRoundRect(0, 0, w, h, 14, 14);

        g.save();
        g.beginPath();
        addRoundRectPath(g, ix, iy, iw, ih, 10);
        g.closePath();
        g.clip();
        if (portrait != null && !portrait.isError() && portrait.getWidth() > 0 && portrait.getHeight() > 0) {
            double srcW = portrait.getWidth();
            double srcH = portrait.getHeight();
            double targetRatio = iw / ih;
            double srcRatio = srcW / srcH;
            double sx, sy, sw, sh;
            if (srcRatio > targetRatio) {
                sh = srcH;
                sw = srcH * targetRatio;
                sx = (srcW - sw) * 0.5;
                sy = 0;
            } else {
                sw = srcW;
                sh = srcW / targetRatio;
                sx = 0;
                sy = Math.max(0, (srcH - sh) * 0.16);
            }
            g.drawImage(portrait, sx, sy, sw, sh, ix, iy, iw, ih);
        } else {
            g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#2b2118")), new Stop(1, Color.web("#0c0907"))));
            g.fillRect(ix, iy, iw, ih);
            drawFallbackSilhouette(g, speaker, chapterId, w * 0.5, h * 0.48, Math.min(iw, ih) * 0.45);
        }

        // Duygu ışık geçişi + bölüm yıl aralığına oranlı hafif zaman/yaşlanma patinası
        double patinaScale = "ch2".equalsIgnoreCase(chapterId) ? 1.0
                : (("ch1".equalsIgnoreCase(chapterId) || "ch3".equalsIgnoreCase(chapterId)) ? 0.65 : 0.25);
        double patina = (0.04 + prog * 0.14) * patinaScale;
        g.setFill(mood == Mood.CRISIS
                ? Color.rgb(120, 22, 18, 0.20)
                : (mood == Mood.SOLEMN ? Color.rgb(34, 48, 66, 0.24)
                : (mood == Mood.TRUSTED ? Color.rgb(160, 128, 52, 0.10) : Color.rgb(72, 50, 28, patina))));
        g.fillRect(ix, iy, iw, ih);

        // Alt vinyet
        g.setFill(new LinearGradient(0, 0.45, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT),
                new Stop(1, Color.rgb(6, 5, 4, 0.78))));
        g.fillRect(ix, iy, iw, ih);
        g.restore();

        // Çift ince antik bronz / duygu çerçevesi
        g.setStroke(ringColor.deriveColor(0, 1, 1, 0.85));
        g.setLineWidth(2.1);
        g.strokeRoundRect(ix, iy, iw, ih, 10, 10);
        g.setStroke(Color.web("#fff3da", 0.28));
        g.setLineWidth(0.9);
        g.strokeRoundRect(ix + 4, iy + 4, iw - 8, ih - 8, 7, 7);
    }

    private void drawCircular(GraphicsContext g, double w, double h, String speaker, String chapterId,
                              Image portrait, Color ringColor, Mood mood, double prog) {
        double cx = w * 0.5;
        double cy = h * 0.5;
        double r = Math.min(w, h) * 0.455;

        g.setFill(new RadialGradient(0, 0, cx, cy, r * 1.12, false, CycleMethod.NO_CYCLE,
                new Stop(0.75, ringColor.deriveColor(0, 1, 1, 0.28)),
                new Stop(1.0, Color.TRANSPARENT)));
        g.fillOval(cx - r * 1.12, cy - r * 1.12, r * 2.24, r * 2.24);

        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2b2118")), new Stop(1, Color.web("#0c0907"))));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);

        if (portrait != null && !portrait.isError()) {
            g.save();
            g.beginPath();
            g.arc(cx, cy, r - 2.2, r - 2.2, 0, 360);
            g.closePath();
            g.clip();
            double iw = portrait.getWidth();
            double ih = portrait.getHeight();
            if (iw > 0 && ih > 0) {
                double side = Math.min(iw, ih);
                double sx = (iw - side) * 0.5;
                double sy = (ih - side) * 0.22;
                g.drawImage(portrait, sx, sy, side, side, cx - r, cy - r, r * 2, r * 2);
            }
            if (mood == Mood.CRISIS) {
                g.setFill(Color.rgb(120, 22, 18, 0.18));
                g.fillOval(cx - r, cy - r, r * 2, r * 2);
            } else if (prog > 0.35) {
                g.setFill(Color.rgb(68, 48, 28, (prog - 0.35) * 0.18));
                g.fillOval(cx - r, cy - r, r * 2, r * 2);
            }
            g.setFill(new RadialGradient(0, 0, cx, cy - r * 0.08, r * 1.05, false, CycleMethod.NO_CYCLE,
                    new Stop(0.55, Color.TRANSPARENT),
                    new Stop(1.0, Color.rgb(10, 7, 5, 0.62))));
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
            g.restore();
        } else {
            drawFallbackSilhouette(g, speaker, chapterId, cx, cy, r);
        }

        g.setStroke(ringColor);
        g.setLineWidth(Math.max(2.0, r * 0.075));
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);
        g.setLineWidth(0.95);
        g.setStroke(Color.web("#fff3da", 0.36));
        g.strokeOval(cx - r * 0.90, cy - r * 0.90, r * 1.80, r * 1.80);
    }

    private static void addRoundRectPath(GraphicsContext g, double x, double y, double w, double h, double r) {
        g.moveTo(x + r, y);
        g.lineTo(x + w - r, y);
        g.quadraticCurveTo(x + w, y, x + w, y + r);
        g.lineTo(x + w, y + h - r);
        g.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
        g.lineTo(x + r, y + h);
        g.quadraticCurveTo(x, y + h, x, y + h - r);
        g.lineTo(x, y + r);
        g.quadraticCurveTo(x, y, x + r, y);
    }

    private void drawFallbackSilhouette(GraphicsContext g, String speaker, String chapterId, double cx, double cy, double r) {
        String sp = WarMapLayout.normalize(speaker);
        g.setFill(Color.web("#1c1510"));
        g.fillOval(cx - r * 0.56, cy + r * 0.14, r * 1.12, r * 0.72);
        g.setFill(Color.web("#d8c2a1", 0.90));
        g.fillOval(cx - r * 0.24, cy - r * 0.26, r * 0.48, r * 0.52);

        if (sp.contains("ogretmen")) {
            g.setFill(Color.web("#90c8e8", 0.85));
            g.fillArc(cx - r * 0.34, cy - r * 0.38, r * 0.68, r * 0.64, 0, 180, ArcType.CHORD);
        } else if (sp.contains("lala") || sp.contains("kadi") || sp.contains("yahya") || sp.contains("nedim") || sp.contains("mimar")) {
            g.setFill(Color.web("#f2ead7"));
            g.fillOval(cx - r * 0.33, cy - r * 0.48, r * 0.66, r * 0.36);
            g.setFill(Color.web("#c83e37"));
            g.fillOval(cx - r * 0.12, cy - r * 0.54, r * 0.24, r * 0.16);
        } else if (sp.contains("yeniceri") || sp.contains("corbaci") || sp.contains("sipahi") || sp.contains("levent")) {
            g.setFill(Color.web("#efe6d2"));
            g.fillRect(cx - r * 0.20, cy - r * 0.58, r * 0.40, r * 0.36);
            g.setFill(Color.web("#d4a843"));
            g.fillRect(cx - r * 0.24, cy - r * 0.26, r * 0.48, r * 0.08);
        } else if (sp.contains("pasa") || sp.contains("albay") || sp.contains("yuzbasi") || sp.contains("komutan")) {
            // Tarihsel doğruluk: Fes 1829'da geldiğinden Ch1 (1541–1553) için kavuk rengi kullanılır
            g.setFill(Color.web("ch1".equalsIgnoreCase(chapterId) ? "#efe6d2"
                    : (("ch4".equalsIgnoreCase(chapterId) || "ch5".equalsIgnoreCase(chapterId)) ? "#3a342e" : "#9e2a2b")));
            g.fillRect(cx - r * 0.24, cy - r * 0.48, r * 0.48, r * 0.26);
        }
    }
}
