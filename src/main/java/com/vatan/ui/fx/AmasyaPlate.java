package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** An optional illustrated close-up. The strategic view remains live behind the briefing. */
final class AmasyaPlate extends Button {
    private final Image original = Ch1ReliefDecisionPanel.loadAmasyaVignette();
    private final ImageView vista = new ImageView(original);
    private final Label caption = new Label();
    private boolean relevant;

    AmasyaPlate(VBox briefing, Runnable open) {
        setId("amasya-plate");
        getStyleClass().add("amasya-plate");
        caption.getStyleClass().add("plate-caption");
        StackPane picture = new StackPane(vista, caption);
        StackPane.setAlignment(caption, Pos.BOTTOM_LEFT);
        picture.setMouseTransparent(true);
        setGraphic(picture);
        setOnAction(e -> open.run());
        setVisible(false);
        managedProperty().bind(visibleProperty());
        briefing.widthProperty().addListener((obs, oldWidth, newWidth) -> resizePlate(newWidth.doubleValue()));
    }

    void display(boolean show, double available) {
        relevant = show;
        caption.setText(UiI18n.t("Amasya  •  Çizimi aç  ›", "Amasya  •  View illustration  ›"));
        setAccessibleText(caption.getText());
        resizePlate(available);
    }

    private void resizePlate(double width) {
        setVisible(relevant && original != null && width >= 1080);
        if (!isVisible()) return;
        double w = Math.min(455, Math.rint(width * 0.28));
        double h = 106;
        double sourceHeight = original.getWidth() * h / w;
        vista.setViewport(new Rectangle2D(0, (original.getHeight() - sourceHeight) * .53,
                original.getWidth(), sourceHeight));
        vista.setFitWidth(w);
        vista.setFitHeight(h);
    }

    VBox detail(boolean showPortrait, double sceneWidth, double sceneHeight, Runnable back) {
        Label title = new Label(UiI18n.t("Amasya Vadisi ve Yeşilırmak", "Amasya Valley and the Yeşilırmak"));
        title.getStyleClass().add("event-title");
        Label credit = new Label(UiI18n.t("Temsilî çizim", "Illustrative artwork") + "   •   VATAN   •   CC BY 4.0");
        credit.getStyleClass().add("event-speaker");
        double width = Math.min(1040, sceneWidth * .88);
        double height = Math.min((width - 20) / (16.0 / 9 + (showPortrait ? 2.0 / 3 : 0)),
                Math.max(160, sceneHeight * .82 - 205));
        HBox pictures = new HBox(12);
        pictures.setAlignment(Pos.CENTER);
        if (showPortrait) {
            pictures.getChildren().add(image(Ch1ReliefDecisionPanel.loadLalaCaferPortrait(), height,
                    UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha")));
        }
        pictures.getChildren().add(image(original, height, title.getText()));
        Button done = new Button(UiI18n.t("Karara dön", "Return to decision"));
        done.getStyleClass().add("continue-btn");
        done.setOnAction(e -> back.run());
        VBox card = new VBox(12, title, pictures, credit, done);
        card.setAlignment(Pos.CENTER);
        card.setId("amasya-illustration");
        return card;
    }

    private static ImageView image(Image source, double height, String label) {
        ImageView view = new ImageView(source);
        view.setPreserveRatio(true);
        view.setFitHeight(height);
        view.setAccessibleText(label);
        return view;
    }
}
