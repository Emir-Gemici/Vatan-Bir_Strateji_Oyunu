package com.vatan.ui.fx;

import com.vatan.ui.model.EraTheme;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

/**
 * Detroit: Become Human tarzında aktif konuşmacının dönem ve rolüne göre
 * stilize portre madalyonu ve gerilim halesi çizen bileşen.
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
        double r = Math.min(w, h) * 0.45;
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        String sp = (speaker == null ? "" : speaker).toLowerCase();
        Color ringColor = tension >= 0.65 ? Color.web("#f87171")
                : (tension >= 0.40 ? Color.web("#f5d787") : Color.web(theme.getHighlightHex()));

        // Madalyon arka planı
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2b2118")), new Stop(1, Color.web("#0f0b08"))));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);

        // Gerilim halesi
        g.setStroke(ringColor);
        g.setLineWidth(2.4);
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);
        g.setLineWidth(0.9);
        g.setStroke(Color.web("#fff3da", 0.32));
        g.strokeOval(cx - r * 0.87, cy - r * 0.87, r * 1.74, r * 1.74);

        // Omuz ve gövde silüeti
        g.setFill(Color.web("#1c1510"));
        g.fillOval(cx - r * 0.56, cy + r * 0.14, r * 1.12, r * 0.72);
        // Baş
        g.setFill(Color.web("#d8c2a1", 0.90));
        g.fillOval(cx - r * 0.24, cy - r * 0.26, r * 0.48, r * 0.52);

        if (sp.contains("öğretmen") || sp.contains("ogretmen")) {
            // Yetimhane Başöğretmeni: zarif başörtüsü & kitap
            g.setFill(Color.web("#90c8e8", 0.85));
            g.fillArc(cx - r * 0.34, cy - r * 0.38, r * 0.68, r * 0.64, 0, 180, javafx.scene.shape.ArcType.CHORD);
            g.setFill(Color.web("#f6dc93"));
            g.fillRect(cx - r * 0.24, cy + r * 0.36, r * 0.48, r * 0.20);
        } else if (sp.contains("lala") || sp.contains("kadı") || sp.contains("kadi") || sp.contains("yahya") || sp.contains("nedim") || sp.contains("mimar")) {
            // Osmanlı kavuk / sarık
            g.setFill(Color.web("#f2ead7"));
            g.fillOval(cx - r * 0.33, cy - r * 0.48, r * 0.66, r * 0.36);
            g.setFill(Color.web("#c83e37"));
            g.fillOval(cx - r * 0.12, cy - r * 0.54, r * 0.24, r * 0.16);
        } else if (sp.contains("yeniçeri") || sp.contains("çorbacı") || sp.contains("corbaci") || sp.contains("sipahi") || sp.contains("levent")) {
            // Yeniçeri börkü / askerî başlık
            g.setFill(Color.web("#efe6d2"));
            g.fillRect(cx - r * 0.20, cy - r * 0.58, r * 0.40, r * 0.36);
            g.setFill(Color.web("#d4a843"));
            g.fillRect(cx - r * 0.24, cy - r * 0.26, r * 0.48, r * 0.08);
        } else if (sp.contains("rawlinson") || sp.contains("ingiliz") || sp.contains("elçi") || sp.contains("tercüman")) {
            // Diplomat / İngiliz subay şapkası
            g.setFill(Color.web("#5b6254"));
            g.fillRect(cx - r * 0.34, cy - r * 0.30, r * 0.68, r * 0.09);
            g.fillRect(cx - r * 0.24, cy - r * 0.46, r * 0.48, r * 0.18);
        } else if (sp.contains("hafiye") || sp.contains("kâtib") || sp.contains("katib") || sp.contains("ulak") || sp.contains("istihbarat")) {
            // Gizli haberleşme / gölgeli fes & pelerin
            g.setFill(Color.web("#7a1f1d"));
            g.fillPolygon(new double[]{cx - r * 0.22, cx + r * 0.22, cx + r * 0.17, cx - r * 0.17},
                    new double[]{cy - r * 0.20, cy - r * 0.20, cy - r * 0.50, cy - r * 0.50}, 4);
            g.setStroke(Color.web("#8ecae6", 0.78));
            g.setLineWidth(1.3);
            g.strokeLine(cx - r * 0.32, cy + r * 0.30, cx + r * 0.32, cy + r * 0.30);
        } else if (sp.contains("paşa") || sp.contains("pasa") || sp.contains("albay") || sp.contains("yüzbaşı") || sp.contains("komutan") || sp.contains("nazır") || sp.contains("sadrazam")) {
            // Kalpak / Fes + altın omuz sırması
            if ("ch4".equalsIgnoreCase(chapterId) || "ch5".equalsIgnoreCase(chapterId)) {
                g.setFill(Color.web("#3a342e"));
                g.fillRect(cx - r * 0.25, cy - r * 0.48, r * 0.50, r * 0.26);
            } else {
                g.setFill(Color.web("#9e2a2b"));
                g.fillPolygon(new double[]{cx - r * 0.22, cx + r * 0.22, cx + r * 0.17, cx - r * 0.17},
                        new double[]{cy - r * 0.20, cy - r * 0.20, cy - r * 0.50, cy - r * 0.50}, 4);
            }
            g.setStroke(Color.web("#f6dc93"));
            g.setLineWidth(2.2);
            g.strokeLine(cx - r * 0.44, cy + r * 0.34, cx - r * 0.24, cy + r * 0.34);
            g.strokeLine(cx + r * 0.24, cy + r * 0.34, cx + r * 0.44, cy + r * 0.34);
        } else {
            // Anlatıcı: altın tüy kalem amblemi
            g.setFill(Color.web("#f6dc93"));
            g.fillPolygon(new double[]{cx - r * 0.10, cx + r * 0.36, cx + r * 0.08, cx - r * 0.22},
                    new double[]{cy + r * 0.48, cy - r * 0.20, cy - r * 0.06, cy + r * 0.48}, 4);
        }
    }
}
