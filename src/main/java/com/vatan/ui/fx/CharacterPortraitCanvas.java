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
 * Altın çerçeveli yağlıboya tarihsel karakter portresi ve gerilim halesi çizen bileşen.
 * Görsel varlık henüz yoksa (veya headless test ortamında) klasik vektör portreye zarifçe döner.
 */
public class CharacterPortraitCanvas extends Canvas {
    public CharacterPortraitCanvas(double size) {
        super(size, size);
        draw("Anlatıcı", "ch1", EraTheme.OTTOMAN_GOLDEN, 0.25);
    }

    public void draw(String speaker, String chapterId, EraTheme theme, double tension) {
        double w = getWidth();
        double h = getHeight();
        double cx = w * 0.5;
        double cy = h * 0.5;
        double r = Math.min(w, h) * 0.455;
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        EraTheme resolvedTheme = theme == null ? EraTheme.OTTOMAN_GOLDEN : theme;
        Color ringColor = tension >= 0.65 ? Color.web("#f87171")
                : (tension >= 0.40 ? Color.web("#f5d787") : Color.web(resolvedTheme.getHighlightHex()));

        // Dış atmosfer parıltısı
        g.setFill(new RadialGradient(0, 0, cx, cy, r * 1.12, false, CycleMethod.NO_CYCLE,
                new Stop(0.75, ringColor.deriveColor(0, 1, 1, 0.28)),
                new Stop(1.0, Color.TRANSPARENT)));
        g.fillOval(cx - r * 1.12, cy - r * 1.12, r * 2.24, r * 2.24);

        // Arka plan diski
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2b2118")), new Stop(1, Color.web("#0c0907"))));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);

        Image portrait = null;
        try {
            portrait = PortraitLibrary.loadPortrait(speaker, chapterId);
        } catch (Throwable ignored) { }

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
            // Alt chiaroscuro vinyeti
            g.setFill(new RadialGradient(0, 0, cx, cy - r * 0.08, r * 1.05, false, CycleMethod.NO_CYCLE,
                    new Stop(0.55, Color.TRANSPARENT),
                    new Stop(1.0, Color.rgb(10, 7, 5, 0.62))));
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
            g.restore();
        } else {
            drawFallbackSilhouette(g, speaker, chapterId, cx, cy, r);
        }

        // Çift altın / gerilim çerçevesi
        g.setStroke(ringColor);
        g.setLineWidth(Math.max(2.0, r * 0.075));
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);
        g.setLineWidth(0.95);
        g.setStroke(Color.web("#fff3da", 0.36));
        g.strokeOval(cx - r * 0.90, cy - r * 0.90, r * 1.80, r * 1.80);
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
            g.setFill(Color.web(("ch4".equalsIgnoreCase(chapterId) || "ch5".equalsIgnoreCase(chapterId)) ? "#3a342e" : "#9e2a2b"));
            g.fillRect(cx - r * 0.24, cy - r * 0.48, r * 0.48, r * 0.26);
        }
    }
}
