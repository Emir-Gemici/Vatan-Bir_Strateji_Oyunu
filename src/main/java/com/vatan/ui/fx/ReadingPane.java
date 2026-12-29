package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Sayfa kırılımlarını gerçek yazı tipine ve ekranda kalan alana göre hesaplayan,
 * ayarlanabilir yazı boyutu ve daktilo/sinematik metin hızı destekli okuma paneli.
 */
final class ReadingPane extends VBox {
    enum TextSpeed {
        INSTANT("Anlık", "Instant", 0),
        FAST("Hızlı", "Fast", 9),
        NORMAL("Normal", "Normal", 18),
        CINEMATIC("Sinematik", "Cinematic", 30);

        final String labelTr;
        final String labelEn;
        final int msPerChar;

        TextSpeed(String labelTr, String labelEn, int msPerChar) {
            this.labelTr = labelTr;
            this.labelEn = labelEn;
            this.msPerChar = msPerChar;
        }

        String localizedLabel() {
            return UiI18n.t(labelTr, labelEn);
        }

        static TextSpeed fromString(String value) {
            if (value == null || value.isBlank()) return INSTANT;
            for (TextSpeed ts : values()) {
                if (ts.name().equalsIgnoreCase(value.trim())) return ts;
            }
            return INSTANT;
        }
    }

    private final Label body = new Label();
    private final Label count = new Label();
    private final Button back = new Button();
    private final Button next = new Button();
    private final List<String> pages = new ArrayList<>();
    private final StackPane area = new StackPane(body);
    private final HBox controls = new HBox(12, back, count, next);
    private final Text measure = new Text();
    private double lastW = -1;
    private double lastH = -1;
    private String text = "";
    private int page;
    private TextSpeed textSpeed = TextSpeed.INSTANT;
    private boolean reducedMotion = false;
    private Timeline typeTimer;
    private int revealIndex = 0;
    private String textColorOverride = null;

    ReadingPane() {
        body.getStyleClass().add("event-text");
        body.setWrapText(true);
        body.setMaxWidth(Double.MAX_VALUE);
        body.setMinSize(0, 0);
        area.setAlignment(Pos.TOP_LEFT);
        area.setMinSize(0, 0);
        area.setOnMouseClicked(e -> finishReveal());
        setVgrow(area, Priority.ALWAYS);
        controls.setAlignment(Pos.CENTER_LEFT);
        count.setStyle("-fx-text-fill: #eacb89;");
        back.getStyleClass().add("toolbar-btn");
        next.getStyleClass().addAll("toolbar-btn", "reading-next");
        back.setTooltip(new Tooltip());
        next.setTooltip(new Tooltip());
        refreshLanguage();
        back.setOnAction(e -> move(-1));
        next.setOnAction(e -> move(1));
        getChildren().addAll(area, controls);
        area.widthProperty().addListener(o -> paginate());
        area.heightProperty().addListener(o -> paginate());
        body.fontProperty().addListener(o -> paginate());
    }

    private double lastFontPx = 15.0;

    void setFontSizePx(double px) {
        double clamped = Math.max(12.0, Math.min(22.0, px));
        this.lastFontPx = clamped;
        applyBodyStyle();
        lastW = -1;
        lastH = -1;
        paginate();
    }

    void setTextColorOverride(String cssHex) {
        this.textColorOverride = cssHex;
        applyBodyStyle();
    }

    private void applyBodyStyle() {
        StringBuilder sb = new StringBuilder();
        sb.append("-fx-font-size: ").append(String.format(java.util.Locale.US, "%.1fpx", lastFontPx)).append(";");
        if (textColorOverride != null && !textColorOverride.isBlank()) {
            sb.append(" -fx-text-fill: ").append(textColorOverride).append("; -fx-effect: none;");
            count.setStyle("-fx-text-fill: #4f3518; -fx-font-weight: bold;");
        } else {
            count.setStyle("-fx-text-fill: #eacb89;");
        }
        body.setStyle(sb.toString());
    }

    void setTextSpeed(String speedName) {
        this.textSpeed = TextSpeed.fromString(speedName);
    }

    void setReducedMotion(boolean reduced) {
        this.reducedMotion = reduced;
        if (reduced) finishReveal();
    }

    void setText(String value) {
        refreshLanguage();
        stopAnimations();
        text = value == null ? "" : value;
        page = 0;
        lastW = -1;
        lastH = -1;
        paginate();
    }

    void refreshLanguage() {
        back.setText(UiI18n.t("‹ Önceki", "‹ Prev"));
        next.setText(UiI18n.t("Devamını oku ›", "Read on ›"));
        back.getTooltip().setText(UiI18n.t("Önceki sayfa (Page Up)", "Previous page (Page Up)"));
        next.getTooltip().setText(UiI18n.t("Sonraki sayfa (Page Down)", "Next page (Page Down)"));
        if (!pages.isEmpty()) updatePageIndicator();
    }

    private void updatePageIndicator() {
        count.setText(UiI18n.t("Sayfa ", "Page ") + (page + 1) + " / " + pages.size());
        next.setAccessibleHelp(next.getTooltip().getText() + " · " + count.getText());
        back.setAccessibleHelp(back.getTooltip().getText() + " · " + count.getText());
    }

    String getText() { return text; }

    int getPageCount() { return pages.size(); }

    int getCurrentPage() { return page; }

    String getCurrentPageText() {
        return (pages.isEmpty() || page < 0 || page >= pages.size()) ? "" : pages.get(page);
    }

    String getDisplayedBodyText() {
        return body.getText() == null ? "" : body.getText();
    }

    List<String> getPagesSnapshot() {
        return List.copyOf(pages);
    }

    boolean isBodyWithinAreaBounds() {
        return body.getLayoutBounds().getHeight() <= area.getHeight() + 2.0;
    }

    void finishReveal() {
        if (typeTimer != null) {
            typeTimer.stop();
            typeTimer = null;
        }
        if (!pages.isEmpty()) {
            body.setText(pages.get(page));
        }
    }

    void stopAnimations() {
        if (typeTimer != null) {
            typeTimer.stop();
            typeTimer = null;
        }
    }

    void move(int delta) {
        if (pages.isEmpty()) return;
        stopAnimations();
        page = Math.clamp(page + delta, 0, pages.size() - 1);
        String pageText = pages.get(page);
        updatePageIndicator();
        controls.setVisible(pages.size() > 1);
        controls.setManaged(pages.size() > 1);
        back.setDisable(page == 0);
        next.setDisable(page == pages.size() - 1);

        if (textSpeed == TextSpeed.INSTANT || reducedMotion || pageText.length() < 4) {
            body.setText(pageText);
            return;
        }
        revealIndex = 0;
        body.setText("");
        int step = Math.max(1, pageText.length() > 300 ? 2 : 1);
        final int[] pauseTicks = {0};
        typeTimer = new Timeline(new KeyFrame(Duration.millis(textSpeed.msPerChar), ev -> {
            if (pauseTicks[0] > 0) {
                pauseTicks[0]--;
                return;
            }
            revealIndex = Math.min(pageText.length(), revealIndex + step);
            if (revealIndex > 0 && revealIndex < pageText.length() && Character.isHighSurrogate(pageText.charAt(revealIndex - 1))) {
                revealIndex++;
            }
            body.setText(pageText.substring(0, revealIndex));
            if (revealIndex >= pageText.length()) {
                stopAnimations();
                return;
            }
            // Doğal konuşma ritmi: noktalama ve duraklamalarda anlamlı nefes boşluğu
            char ch = pageText.charAt(revealIndex - 1);
            if (ch == '…' || ch == '—') {
                pauseTicks[0] = 6;
            } else if (ch == '.' || ch == '!' || ch == '?') {
                pauseTicks[0] = 4;
            } else if (ch == ',' || ch == ';' || ch == ':') {
                pauseTicks[0] = 2;
            }
        }));
        typeTimer.setCycleCount(Timeline.INDEFINITE);
        typeTimer.play();
    }

    private void paginate() {
        double w = area.getWidth();
        double h = area.getHeight();
        if (w < 80 || h < 40) return;
        if (Math.abs(w - lastW) < 2.0 && Math.abs(h - lastH) < 2.0 && !pages.isEmpty() && body.getFont().equals(measure.getFont())) {
            return;
        }
        lastW = w;
        lastH = h;
        measure.setFont(body.getFont());
        measure.setLineSpacing(body.getLineSpacing());
        measure.setWrappingWidth(w - 6);
        pages.clear();
        String rest = text;
        do {
            int low = 1, high = rest.length();
            if (high == 0) {
                pages.add("");
                break;
            }
            while (low < high) {
                int mid = (low + high + 1) / 2;
                measure.setText(rest.substring(0, mid));
                if (measure.getLayoutBounds().getHeight() <= area.getHeight() - 5) low = mid;
                else high = mid - 1;
            }
            int end = Math.min(low, rest.length());
            if (end < rest.length()) {
                int split = end;
                while (split > 0 && !Character.isWhitespace(rest.charAt(split))) split--;
                if (split > 0) end = split;
            }
            pages.add(rest.substring(0, end).strip());
            rest = rest.substring(end).stripLeading();
        } while (!rest.isEmpty());
        move(0);
    }
}
