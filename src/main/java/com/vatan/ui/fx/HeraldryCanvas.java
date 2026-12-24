package com.vatan.ui.fx;

import java.util.Locale;

import com.vatan.ui.model.EraTheme;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;

/**
 * Her dönem için metalik altın-kızıl vektör hanedan/karargâh arması çizen Canvas bileşeni.
 */
public class HeraldryCanvas extends Canvas {
    public HeraldryCanvas(double size) {
        super(size, size);
        draw("ch1", EraTheme.OTTOMAN_GOLDEN);
    }

    public void draw(String chapterId, EraTheme theme) {
        double w = getWidth();
        double h = getHeight();
        double cx = w * 0.5;
        double cy = h * 0.5;
        double r = Math.min(w, h) * 0.44;
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, w, h);

        Color accent = Color.web(theme.getAccentHex());
        Color hi = Color.web(theme.getHighlightHex());
        Color bg = Color.web(theme.getBackgroundHex()).brighter();

        // Kalkan / madalyon gövdesi
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, bg.brighter()), new Stop(1, Color.web("#120d09"))));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);

        g.setStroke(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, hi), new Stop(0.5, accent), new Stop(1, accent.darker())));
        g.setLineWidth(2.4);
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);

        g.setLineWidth(1.0);
        g.setStroke(Color.web(theme.getHighlightHex(), 0.45));
        g.strokeOval(cx - r * 0.84, cy - r * 0.84, r * 1.68, r * 1.68);

        String ch = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        g.setFill(hi);
        g.setStroke(hi);

        switch (ch) {
            case "ch1" -> drawCrescentAndStar(g, cx, cy, r * 0.48, bg, Color.web("#f5d787"));
            case "ch2" -> drawYildizEmblem(g, cx, cy, r * 0.54, Color.web("#e8c87a"));
            case "ch3" -> drawCrossedSabers(g, cx, cy, r * 0.52, Color.web("#e66d52"), Color.web("#f5d787"));
            case "ch4" -> drawShieldAndStar(g, cx, cy, r * 0.52, Color.web("#7cc4f0"));
            case "ch5" -> drawMountainBadge(g, cx, cy, r * 0.54, Color.web("#6ce0a6"));
            default -> drawCrescentAndStar(g, cx, cy, r * 0.48, bg, hi);
        }
    }

    private void drawCrescentAndStar(GraphicsContext g, double cx, double cy, double r, Color cutout, Color gold) {
        g.setFill(gold);
        g.fillOval(cx - r, cy - r * 0.88, r * 1.76, r * 1.76);
        g.setFill(cutout);
        g.fillOval(cx - r * 0.62, cy - r * 0.70, r * 1.40, r * 1.40);
        drawStar(g, cx + r * 0.56, cy, r * 0.32, 5, gold);
    }

    private void drawYildizEmblem(GraphicsContext g, double cx, double cy, double r, Color gold) {
        drawStar(g, cx, cy, r, 8, gold);
        g.setFill(Color.web("#182235"));
        g.fillOval(cx - r * 0.34, cy - r * 0.34, r * 0.68, r * 0.68);
        g.setStroke(gold);
        g.setLineWidth(1.5);
        g.strokeOval(cx - r * 0.24, cy - r * 0.24, r * 0.48, r * 0.48);
    }

    private void drawCrossedSabers(GraphicsContext g, double cx, double cy, double r, Color crimson, Color gold) {
        // Kavisli Osmanlı kılıçları (pala/yatağan silüeti) + balçak ve kabza
        g.setStroke(gold);
        g.setLineWidth(2.4);
        g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        // Sol-aşağıdan sağ-yukarıya kavisli kılıç
        g.beginPath();
        g.moveTo(cx - r * 0.68, cy + r * 0.56);
        g.quadraticCurveTo(cx - r * 0.08, cy + r * 0.14, cx + r * 0.72, cy - r * 0.54);
        g.stroke();
        // Sağ-aşağıdan sol-yukarıya kavisli kılıç
        g.beginPath();
        g.moveTo(cx + r * 0.68, cy + r * 0.56);
        g.quadraticCurveTo(cx + r * 0.08, cy + r * 0.14, cx - r * 0.72, cy - r * 0.54);
        g.stroke();
        // Balçaklar (cross-guards)
        g.setLineWidth(2.0);
        g.strokeLine(cx - r * 0.62, cy + r * 0.30, cx - r * 0.36, cy + r * 0.62);
        g.strokeLine(cx + r * 0.62, cy + r * 0.30, cx + r * 0.36, cy + r * 0.62);
        // Üstte hilal-benzeri küçük yıldız
        drawStar(g, cx, cy - r * 0.44, r * 0.24, 5, crimson);
    }

    private void drawShieldAndStar(GraphicsContext g, double cx, double cy, double r, Color ice) {
        double[] xs = {cx - r * 0.62, cx + r * 0.62, cx + r * 0.52, cx, cx - r * 0.52};
        double[] ys = {cy - r * 0.65, cy - r * 0.65, cy + r * 0.15, cy + r * 0.78, cy + r * 0.15};
        g.setStroke(ice);
        g.setLineWidth(2.0);
        g.strokePolygon(xs, ys, 5);
        drawStar(g, cx, cy - r * 0.08, r * 0.32, 5, ice);
    }

    private void drawMountainBadge(GraphicsContext g, double cx, double cy, double r, Color emerald) {
        double[] xs = {cx - r * 0.85, cx - r * 0.22, cx + r * 0.06, cx + r * 0.38, cx + r * 0.85};
        double[] ys = {cy + r * 0.52, cy - r * 0.32, cy + r * 0.08, cy - r * 0.56, cy + r * 0.52};
        g.setFill(Color.web("#1c3a30"));
        g.fillPolygon(xs, ys, 5);
        g.setStroke(emerald);
        g.setLineWidth(2.0);
        g.strokePolygon(xs, ys, 5);
        drawStar(g, cx - r * 0.10, cy - r * 0.58, r * 0.22, 5, emerald);
    }

    private void drawStar(GraphicsContext g, double cx, double cy, double outerR, int points, Color color) {
        double innerR = outerR * 0.42;
        double[] xs = new double[points * 2];
        double[] ys = new double[points * 2];
        for (int i = 0; i < points * 2; i++) {
            double rad = (i % 2 == 0) ? outerR : innerR;
            double angle = -Math.PI / 2.0 + i * Math.PI / points;
            xs[i] = cx + Math.cos(angle) * rad;
            ys[i] = cy + Math.sin(angle) * rad;
        }
        g.setFill(color);
        g.fillPolygon(xs, ys, points * 2);
    }
}
