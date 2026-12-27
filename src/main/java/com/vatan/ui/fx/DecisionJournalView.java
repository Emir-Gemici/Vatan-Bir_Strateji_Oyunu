package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import com.vatan.ui.model.DecisionJournal;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Map;

/** The map and the chronicle open the same read-only pages, including after a reload. */
final class DecisionJournalView {
    private DecisionJournalView() {}

    private static String turnLabel(int turn) {
        return UiI18n.t("Tur ", "Turn ") + turn;
    }

    private static String heading(String chapter) {
        return switch (chapter) {
            case "ch2" -> UiI18n.t("Saray telgrafı", "Palace telegram");
            case "ch3" -> UiI18n.t("Cephe krokisi", "Front map");
            case "ch4" -> UiI18n.t("Sevkiyat belgesi", "Supply record");
            case "ch5" -> UiI18n.t("Saha raporu", "Field report");
            default -> UiI18n.t("Mühürlü ferman", "Sealed decree");
        };
    }

    static Button mapLink(String chapter, DecisionJournal.Page page, Runnable open) {
        String place = page.place().isBlank() ? heading(chapter) : page.place();
        var link = new Button(UiI18n.t("Son karar", "Last decision") + "  ›\n"
                + turnLabel(page.turn()) + "  •  " + place, emblem(chapter));
        link.setId("map-last-decision");
        link.setAccessibleText(link.getText().replace("›\n", " ") + " · " + page.choice());
        link.setMaxWidth(Double.MAX_VALUE);
        link.setWrapText(true);
        link.setAlignment(Pos.CENTER_LEFT);
        link.setGraphicTextGap(8);
        link.getStyleClass().add("map-decision-link");
        link.setOnAction(e -> open.run());
        return link;
    }

    static VBox build(String chapter, List<DecisionJournal.Page> pages, Map<Integer, List<String>> notes,
                      int fontOffset, Runnable close) {
        var title = new Label(UiI18n.t("Vekayiname — Karar Geçmişi", "Chronicle — Decision History"));
        title.getStyleClass().add("event-title");
        title.setWrapText(true);
        var header = new HBox(12, emblem(chapter), title);
        header.setAlignment(Pos.CENTER_LEFT);
        var done = new Button(UiI18n.t("Kapat", "Close"));
        done.getStyleClass().add("continue-btn");
        done.setOnAction(e -> close.run());
        var card = new VBox(12, header);
        card.setId("decision-journal");
        if (pages.isEmpty() && notes.isEmpty()) {
            var empty = new Label(UiI18n.t("Henüz kaydedilmiş bir karar yok.", "No recorded decisions yet."));
            empty.getStyleClass().add("event-text");
            empty.setWrapText(true);
            card.getChildren().addAll(empty, done);
            return card;
        }

        var text = new ReadingPane();
        text.setId("journal-text");
        text.setFontSizePx(15 + fontOffset);
        text.setMinHeight(100);
        text.setPrefHeight(320);
        VBox.setVgrow(text, Priority.ALWAYS);
        var previous = new Button(UiI18n.t("‹ Önceki karar", "‹ Earlier decision"));
        var next = new Button(UiI18n.t("Sonraki karar ›", "Later decision ›"));
        previous.getStyleClass().add("toolbar-btn");
        next.getStyleClass().add("toolbar-btn");
        previous.setId("journal-earlier");
        next.setId("journal-later");
        var turns = new ComboBox<String>();
        turns.setId("journal-turns");
        turns.setAccessibleText(UiI18n.t("Kayıtlı kararlar", "Recorded decisions"));
        turns.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(turns, Priority.ALWAYS);
        for (var page : pages) {
            turns.getItems().add(turnLabel(page.turn()) + "   •   " + heading(chapter)
                    + (page.place().isBlank() ? "" : "   •   " + page.place()));
        }
        if (!notes.isEmpty()) turns.getItems().add(UiI18n.t("Bu oturumun saha notları", "Field notes from this session"));
        var select = turns.getSelectionModel();
        select.selectedIndexProperty().addListener((obs, old, value) -> {
            int index = value.intValue();
            if (index < 0) return;
            previous.setDisable(index == 0);
            next.setDisable(index == turns.getItems().size() - 1);
            if (index < pages.size()) {
                var entry = pages.get(index);
                String note = String.join("\n", notes.getOrDefault(entry.turn(), List.of()));
                text.setText(entry.content() + (note.isBlank() ? "" : "\n\n" + note));
            } else {
                var all = new StringBuilder();
                notes.forEach((turn, entries) -> all.append(turnLabel(turn)).append("\n")
                        .append(String.join("\n", entries)).append("\n\n"));
                text.setText(all.toString().strip());
            }
        });
        previous.setOnAction(e -> select.selectPrevious());
        next.setOnAction(e -> select.selectNext());
        select.select(Math.max(0, pages.size() - 1));
        var bar = new HBox(10, previous, turns, next);
        bar.setAlignment(Pos.CENTER);
        var footer = new HBox(done);
        footer.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(bar, text, footer);
        card.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (turns.isShowing()) return;
            if (e.getCode() == KeyCode.PAGE_UP || e.getCode() == KeyCode.PAGE_DOWN) {
                text.move(e.getCode() == KeyCode.PAGE_UP ? -1 : 1);
                e.consume();
            }
        });
        return card;
    }

    /** Static emblems drawn at display scale. They represent documents, never geographic data. */
    private static Canvas emblem(String chapter) {
        var canvas = new Canvas(54, 40);
        canvas.setMouseTransparent(true);
        var g = canvas.getGraphicsContext2D();
        g.translate(27, 20);
        g.rotate(-6);
        g.setFill(Color.web("#110d0aa0"));
        g.fillRoundRect(-19, -13, 43, 32, 3, 3);
        g.setFill(Color.web("#b7955b"));
        g.fillRoundRect(-22, -16, 44, 32, 3, 3);
        g.setFill(Color.web("#eed9a9"));
        g.fillRect(-21, -15, 42, 30);
        g.setStroke(Color.web("#704825"));
        g.setLineWidth(1.2);
        switch (chapter) {
            case "ch2" -> {
                g.setFill(Color.web("#9a5525"));
                g.fillRect(-18, -12, 36, 4);
                g.strokeRect(-18, -6, 36, 16);
                for (int y = -3; y < 10; y += 5) g.strokeLine(-15, y, 13, y);
                g.rotate(14);
                g.setFill(Color.web("#ffedc1"));
                g.fillRect(-25, 5, 50, 8);
                g.setFill(Color.web("#3e2616"));
                for (int x = -22; x < 23; x += 5) g.fillRect(x, 8, (x % 3 == 0) ? 3.2 : 1.5, 1.5);
            }
            case "ch3" -> {
                g.setFill(Color.web("#396672"));
                g.fillPolygon(new double[]{-21,-8,-12,-4,1,-7,-4,-13,-21},
                        new double[]{-15,-15,-7,-7,1,5,9,15,15}, 9);
                g.setStroke(Color.web("#953729"));
                g.setLineDashes(3, 2);
                g.strokePolyline(new double[]{11,4,9,5,15}, new double[]{-14,-6,0,7,14}, 5);
                g.setLineDashes();
                g.strokeOval(-1, -4, 8, 8);
                g.strokeLine(-3, 0, 9, 0);
                g.strokeLine(3, -6, 3, 6);
            }
            case "ch4" -> {
                g.setFill(Color.web("#c7dbe4"));
                g.fillRect(-21, -15, 42, 30);
                g.setStroke(Color.web("#435063"));
                for (int y = -9; y <= 10; y += 5) g.strokeLine(-18, y, 13, y);
                g.setFill(Color.web("#835639"));
                g.fillRect(-3, -4, 23, 17);
                g.setStroke(Color.web("#e0ae77"));
                g.strokeRect(-2, -3, 21, 15);
                g.strokeLine(-2, -3, 19, 12);
                g.strokeLine(19, -3, -2, 12);
                g.setFill(Color.web("#f5faff"));
                g.fillRoundRect(-5, -7, 27, 5, 4, 4);
                for (int x = -21; x <= 21; x += 8) g.fillOval(x, -16 + Math.abs(x % 7), 3, 3);
            }
            case "ch5" -> {
                g.setFill(Color.web("#162d41"));
                g.fillRect(-21, -15, 42, 30);
                g.setFill(Color.web("#9cd9dc"));
                g.fillOval(-16, -11, 5, 5);
                g.fillPolygon(new double[]{13,-21,-21}, new double[]{4,-6,3}, 3);
                g.setFill(Color.web("#4f858a"));
                g.fillPolygon(new double[]{-21,-12,0,6,14,21,21,-21}, new double[]{8,-2,6,0,7,1,15,15}, 8);
                g.setStroke(Color.web("#e3f3da"));
                g.strokeLine(13, 3, 13, 11);
                g.strokeLine(10, 3, 16, 3);
            }
            default -> {
                for (int y = -10; y <= 9; y += 4) g.strokeLine(-16, y, y > 1 ? 1 : 14, y);
                g.setFill(Color.web("#873328"));
                g.fillPolygon(new double[]{8,14,20,15,12}, new double[]{6,4,17,14,19}, 5);
                g.fillOval(1, -3, 17, 17);
                g.setStroke(Color.web("#db9061"));
                g.strokeOval(4, 0, 11, 11);
                g.strokeLine(7, 8, 12, 3);
            }
        }
        return canvas;
    }
}
