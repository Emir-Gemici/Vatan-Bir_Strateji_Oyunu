package com.vatan.ui.fx;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Page breaks follow the actual font and the space left by the HUD. */
final class ReadingPane extends VBox {
    private final Label body = new Label();
    private final Label count = new Label();
    private final Button back = new Button("‹ Önceki");
    private final Button next = new Button("Sonraki ›");
    private final List<String> pages = new ArrayList<>();
    private final StackPane area = new StackPane(body);
    private final HBox controls = new HBox(12, back, count, next);
    private final Text measure = new Text();
    private double lastW = -1;
    private double lastH = -1;
    private String text = "";
    private int page;

    ReadingPane() {
        body.getStyleClass().add("event-text");
        body.setWrapText(true);
        body.setMaxWidth(Double.MAX_VALUE);
        body.setMinSize(0, 0);
        area.setAlignment(Pos.TOP_LEFT);
        area.setMinSize(0, 0);
        setVgrow(area, Priority.ALWAYS);
        controls.setAlignment(Pos.CENTER_LEFT);
        count.setStyle("-fx-text-fill: #eacb89;");
        back.getStyleClass().add("toolbar-btn");
        next.getStyleClass().add("toolbar-btn");
        back.setOnAction(e -> move(-1));
        next.setOnAction(e -> move(1));
        getChildren().addAll(area, controls);
        area.widthProperty().addListener(o -> paginate());
        area.heightProperty().addListener(o -> paginate());
        body.fontProperty().addListener(o -> paginate());
    }

    void setText(String value) {
        text = value;
        page = 0;
        lastW = -1;
        lastH = -1;
        paginate();
    }

    String getText() { return text; }

    void move(int delta) {
        if (pages.isEmpty()) return;
        page = Math.clamp(page + delta, 0, pages.size() - 1);
        body.setText(pages.get(page));
        count.setText((page + 1) + " / " + pages.size());
        controls.setVisible(pages.size() > 1);
        controls.setManaged(pages.size() > 1);
        back.setDisable(page == 0);
        next.setDisable(page == pages.size() - 1);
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
