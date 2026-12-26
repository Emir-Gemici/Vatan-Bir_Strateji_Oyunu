package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.WarMapLayout;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;
import java.util.Locale;

/**
 * Playable Chapter 1 GB "Kabartma Harita Masası" & Illustrated Decision Folio.
 *
 * <p>Uses only approved CC BY 4.0 derivatives under {@code /art/ch1_b/} without
 * circular portrait masking and never covers the live LWJGL 3D map with a
 * full-screen static image.</p>
 */
public final class Ch1ReliefDecisionPanel extends HBox {

    public static final String LALA_CAFER_PORTRAIT_RES = "/art/ch1_b/lala_cafer_portrait.png";
    public static final String AMASYA_VIGNETTE_RES = "/art/ch1_b/amasya_valley_vignette.png";

    private static Image cachedLalaCafer;
    private static Image cachedAmasyaVignette;

    private final StackPane portraitSlot;
    private final ImageView portraitImageView;
    private final CharacterPortraitCanvas fallbackPortraitCanvas;
    private final Canvas waxSealCanvas;
    private final Label titleLabel;
    private final Label metaLabel;
    private final Label trustPill;
    private final Button archiveBtn;
    private final Button outcomeBtn;
    private final Button replayBtn;
    private final ImageView amasyaVignetteView;
    private final VBox amasyaVignetteCard;
    private final ReadingPane bodyPane;
    private final VBox choicesContainer;
    private final ScrollPane choicesScroll;
    private final Label attributionLabel;
    private boolean sealStamped = false;

    public Ch1ReliefDecisionPanel(Runnable onOpenArchive, Runnable onReplayVoice) {
        this(onOpenArchive, onReplayVoice, null);
    }

    public Ch1ReliefDecisionPanel(Runnable onOpenArchive, Runnable onReplayVoice, Runnable onOpenOutcome) {
        super(14);
        setAlignment(Pos.BOTTOM_LEFT);
        setPadding(new Insets(10, 16, 10, 14));
        setMaxHeight(Region.USE_PREF_SIZE);
        setStyle("-fx-background-color: linear-gradient(to top, #17120e 0%, #201913 88%, #2a2018 100%);"
                + "-fx-border-color: #8f6f3e #5f4729 #3d2c19 #5f4729;"
                + "-fx-border-width: 2 1 0 1;");

        // Left column: full-bleed rectangular portrait (NO circular mask!)
        portraitImageView = new ImageView();
        portraitImageView.setPreserveRatio(true);
        portraitImageView.setSmooth(true);
        portraitImageView.setFitWidth(138);
        portraitImageView.setFitHeight(207);

        fallbackPortraitCanvas = new CharacterPortraitCanvas(142);
        fallbackPortraitCanvas.setVisible(false);

        Rectangle walnutFade = new Rectangle(28, 207);
        walnutFade.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(23, 18, 14, 0.88)),
                new Stop(1, Color.rgb(23, 18, 14, 0.0))));
        walnutFade.setMouseTransparent(true);
        StackPane.setAlignment(walnutFade, Pos.CENTER_LEFT);

        portraitSlot = new StackPane(fallbackPortraitCanvas, portraitImageView, walnutFade);
        portraitSlot.setMinWidth(138);
        portraitSlot.setPrefWidth(138);
        portraitSlot.setMaxWidth(138);
        portraitSlot.setAlignment(Pos.CENTER);
        portraitSlot.setStyle("-fx-background-color: #16110d;"
                + "-fx-border-color: #8a6c3c;"
                + "-fx-border-width: 1.5;");

        // Right folio: header + reading/choices split
        VBox folio = new VBox(6);
        HBox.setHgrow(folio, Priority.ALWAYS);
        folio.setMinWidth(0);

        waxSealCanvas = new Canvas(34, 34);
        drawWaxSeal(false);

        titleLabel = new Label();
        titleLabel.setWrapText(true);
        titleLabel.setStyle("-fx-text-fill: #f6e6c3; -fx-font-family: Georgia, serif; -fx-font-size: 17px; -fx-font-weight: bold;");

        metaLabel = new Label();
        metaLabel.setWrapText(true);
        metaLabel.setStyle("-fx-text-fill: #cbb793; -fx-font-size: 11.5px;");

        trustPill = new Label();
        trustPill.setVisible(false);
        trustPill.setManaged(false);
        trustPill.setStyle("-fx-background-color: rgba(143,111,62,0.28); -fx-text-fill: #e8d5ae;"
                + "-fx-border-color: rgba(196,158,92,0.55); -fx-border-radius: 3; -fx-background-radius: 3;"
                + "-fx-padding: 1 7 1 7; -fx-font-size: 10.5px; -fx-font-weight: bold;");

        VBox headerText = new VBox(1, titleLabel, new HBox(8, metaLabel, trustPill));
        HBox.setHgrow(headerText, Priority.ALWAYS);
        headerText.setMinWidth(0);

        archiveBtn = new Button(UiI18n.t("Önceki Belge", "Prior Dispatch"));
        archiveBtn.getStyleClass().add("toolbar-btn");
        archiveBtn.setStyle("-fx-font-size: 10.5px; -fx-padding: 3 9 3 9;");
        archiveBtn.setVisible(false);
        archiveBtn.setManaged(false);
        archiveBtn.setOnAction(e -> { if (onOpenArchive != null) onOpenArchive.run(); });

        outcomeBtn = new Button(UiI18n.t("Son raporu oku", "Read last report"));
        outcomeBtn.getStyleClass().add("toolbar-btn");
        outcomeBtn.setStyle("-fx-font-size: 10.5px; -fx-padding: 3 9 3 9;");
        outcomeBtn.setVisible(false);
        outcomeBtn.setManaged(false);
        outcomeBtn.setOnAction(e -> { if (onOpenOutcome != null) onOpenOutcome.run(); });

        replayBtn = new Button(UiI18n.t("Tekrar Dinle", "Replay Voice"));
        replayBtn.getStyleClass().add("toolbar-btn");
        replayBtn.setStyle("-fx-font-size: 10.5px; -fx-padding: 3 9 3 9;");
        replayBtn.setOnAction(e -> { if (onReplayVoice != null) onReplayVoice.run(); });

        amasyaVignetteView = new ImageView(loadAmasyaVignette());
        amasyaVignetteView.setPreserveRatio(true);
        amasyaVignetteView.setFitWidth(132);
        amasyaVignetteView.setFitHeight(74);
        Label vigCap = new Label(UiI18n.t("Amasya (temsili)", "Amasya (illustrative)"));
        vigCap.setStyle("-fx-text-fill: #bba886; -fx-font-size: 8.5px;");
        amasyaVignetteCard = new VBox(2, amasyaVignetteView, vigCap);
        amasyaVignetteCard.setAlignment(Pos.CENTER);
        amasyaVignetteCard.setPadding(new Insets(2));
        amasyaVignetteCard.setStyle("-fx-background-color: #16110d; -fx-border-color: #7c6137; -fx-border-width: 1;");
        amasyaVignetteCard.setVisible(false);
        amasyaVignetteCard.setManaged(false);

        HBox headerRow = new HBox(10, waxSealCanvas, headerText, outcomeBtn, archiveBtn, replayBtn, amasyaVignetteCard);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        // Two-column body: warm archival parchment reading column + action/cost cards
        bodyPane = new ReadingPane();
        bodyPane.setMinWidth(0);
        bodyPane.setFontSizePx(14.5);
        bodyPane.setStyle("-fx-background-color: #efe4cd; -fx-padding: 8 11 8 11;"
                + "-fx-border-color: #9e8154; -fx-border-width: 1; -fx-background-radius: 2;");
        bodyPane.setTextColorOverride("#221a12");

        choicesContainer = new VBox(5);
        choicesContainer.setMinWidth(0);
        choicesScroll = new ScrollPane(choicesContainer);
        choicesScroll.setFitToWidth(true);
        choicesScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        choicesScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        choicesScroll.getStyleClass().add("transparent-scroll");
        choicesScroll.setMinWidth(0);
        HBox.setHgrow(choicesScroll, Priority.ALWAYS);

        HBox columns = new HBox(14, bodyPane, choicesScroll);
        columns.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(columns, Priority.ALWAYS);

        attributionLabel = new Label(UiI18n.t(
                "Görsel: VATAN CC BY 4.0 • AI destekli temsili çizim (Lala Cafer Paşa, Amasya Vadisi)",
                "Art: VATAN CC BY 4.0 • AI-assisted illustrative art (Lala Cafer Pasha, Amasya Valley)"));
        attributionLabel.setStyle("-fx-text-fill: #8f7d60; -fx-font-size: 9px;");
        attributionLabel.setVisible(false);
        attributionLabel.setManaged(false);

        folio.getChildren().addAll(headerRow, columns, attributionLabel);
        getChildren().addAll(portraitSlot, folio);
    }

    public void bindResponsiveDimensions(Region parentHud) {
        bodyPane.prefWidthProperty().bind(parentHud.widthProperty().multiply(0.39));
        bodyPane.prefHeightProperty().bind(javafx.beans.binding.Bindings
                .min(182, javafx.beans.binding.Bindings.max(154, parentHud.heightProperty().multiply(0.175))));
        choicesScroll.prefHeightProperty().bind(bodyPane.prefHeightProperty());
        parentHud.heightProperty().addListener((obs, o, n) -> {
            boolean compact = n.doubleValue() < 800;
            double pw = compact ? 108 : 138;
            double ph = compact ? 162 : 207;
            portraitSlot.setMinWidth(pw);
            portraitSlot.setPrefWidth(pw);
            portraitSlot.setMaxWidth(pw);
            portraitImageView.setFitWidth(pw);
            portraitImageView.setFitHeight(ph);
            amasyaVignetteView.setFitWidth(compact ? 100 : 132);
            amasyaVignetteView.setFitHeight(compact ? 56 : 74);
            setPadding(compact ? new Insets(6, 12, 6, 10) : new Insets(10, 16, 10, 14));
            bodyPane.setFontSizePx(compact ? 12.5 : 14.5);
            titleLabel.setStyle("-fx-text-fill: #f6e6c3; -fx-font-family: Georgia, serif; -fx-font-size: "
                    + (compact ? "14.5px" : "17px") + "; -fx-font-weight: bold;");
        });
    }

    public ReadingPane bodyPane() { return bodyPane; }
    public VBox choicesContainer() { return choicesContainer; }
    public Button replayButton() { return replayBtn; }
    public boolean isAmasyaVignetteVisible() { return amasyaVignetteCard.isVisible(); }
    public boolean isLalaCaferPortraitVisible() { return portraitImageView.isVisible() && portraitImageView.getImage() != null; }

    public void setSealStamped(boolean stamped) {
        this.sealStamped = stamped;
        drawWaxSeal(stamped);
    }

    public boolean isSealStamped() { return sealStamped; }

    public void setOutcomeBadge(String text, boolean visible) {
        outcomeBtn.setText(text == null ? "" : text);
        outcomeBtn.setVisible(visible);
        outcomeBtn.setManaged(visible);
    }

    public void clearOutcomeBadge() {
        outcomeBtn.setText("");
        outcomeBtn.setVisible(false);
        outcomeBtn.setManaged(false);
    }

    public void updateDispatch(String title, String speaker, String metaLine, String bodyText,
                               Integer trustValue, int turn, String eventId, String locationHint,
                               EraTheme theme, double crisisLevel, CharacterPortraitCanvas.Mood mood, double progress) {
        titleLabel.setText(title == null ? "" : title);
        metaLabel.setText(metaLine == null ? "" : metaLine);
        if (trustValue != null) {
            trustPill.setText(UiI18n.t("Güven: ", "Trust: ") + UiI18n.trustTier(trustValue)
                    + " (" + (trustValue > 0 ? "+" : "") + trustValue + ")");
            trustPill.setVisible(true);
            trustPill.setManaged(true);
        } else {
            trustPill.setVisible(false);
            trustPill.setManaged(false);
        }
        archiveBtn.setText(UiI18n.t("Önceki Belge", "Prior Dispatch"));
        archiveBtn.setVisible(turn >= 2);
        archiveBtn.setManaged(turn >= 2);

        boolean isLala = isLalaCaferSpeaker(speaker, eventId);
        boolean isAmasya = isAmasyaContext(eventId, locationHint, title);
        if (isLala && loadLalaCaferPortrait() != null) {
            portraitImageView.setImage(loadLalaCaferPortrait());
            portraitImageView.setVisible(true);
            fallbackPortraitCanvas.setVisible(false);
        } else {
            portraitImageView.setVisible(false);
            fallbackPortraitCanvas.setVisible(true);
            fallbackPortraitCanvas.draw(speaker, "ch1", theme, crisisLevel, mood, progress);
        }
        amasyaVignetteCard.setVisible(isAmasya && loadAmasyaVignette() != null);
        amasyaVignetteCard.setManaged(isAmasya && loadAmasyaVignette() != null);
        boolean showCredit = (isLala && portraitImageView.isVisible()) || amasyaVignetteCard.isVisible();
        attributionLabel.setVisible(showCredit);
        attributionLabel.setManaged(showCredit);
        bodyPane.setText(bodyText == null ? "" : bodyText);
    }

    public static boolean isLalaCaferSpeaker(String speaker, String eventId) {
        String s = WarMapLayout.normalize(speaker == null ? "" : speaker);
        if (s.contains("lala cafer") || s.contains("cafer pasa") || s.contains("cafer pasha")) {
            return true;
        }
        return eventId != null && "ch1_01_amasya_nakil".equalsIgnoreCase(eventId.trim());
    }

    public static boolean isAmasyaContext(String eventId, String locationHint, String title) {
        String e = eventId == null ? "" : eventId.toLowerCase(Locale.ROOT);
        String l = WarMapLayout.normalize(locationHint == null ? "" : locationHint);
        String t = WarMapLayout.normalize(title == null ? "" : title);
        return e.contains("amasya") || e.contains("yesilirmak") || l.contains("amasya") || t.contains("amasya");
    }

    public static Pane createReliefTableFrame() {
        BorderPane frame = new BorderPane();
        frame.setMouseTransparent(true);
        frame.setPickOnBounds(false);
        frame.setStyle("-fx-border-color: #6d532f #4c371f #6d532f #4c371f;"
                + "-fx-border-width: 6 6 2 6;"
                + "-fx-background-color: transparent;");
        // Subtle brass corner brackets
        StackPane tl = cornerClasp(Pos.TOP_LEFT);
        StackPane tr = cornerClasp(Pos.TOP_RIGHT);
        StackPane overlay = new StackPane(frame, tl, tr);
        overlay.setMouseTransparent(true);
        overlay.setPickOnBounds(false);
        return overlay;
    }

    private static StackPane cornerClasp(Pos pos) {
        Rectangle r = new Rectangle(18, 18, Color.TRANSPARENT);
        r.setStroke(Color.web("#b59254", 0.72));
        r.setStrokeWidth(2.0);
        StackPane p = new StackPane(r);
        p.setMaxSize(22, 22);
        p.setMouseTransparent(true);
        StackPane.setAlignment(p, pos);
        StackPane.setMargin(p, new Insets(8));
        return p;
    }

    private void drawWaxSeal(boolean stamped) {
        GraphicsContext g = waxSealCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, 34, 34);
        Color base = stamped ? Color.web("#6b1d1b") : Color.web("#8f2420");
        Color rim = stamped ? Color.web("#b08a4c") : Color.web("#d3ad6c");
        g.setFill(base);
        g.fillOval(3, 3, 28, 28);
        g.setStroke(rim);
        g.setLineWidth(1.6);
        g.strokeOval(5.5, 5.5, 23, 23);
        g.setFill(rim);
        g.fillText(stamped ? "✓" : "☾", 12, 22);
    }

    private static synchronized Image loadLalaCaferPortrait() {
        if (cachedLalaCafer == null) {
            cachedLalaCafer = loadResourceImage(LALA_CAFER_PORTRAIT_RES);
        }
        return cachedLalaCafer;
    }

    private static synchronized Image loadAmasyaVignette() {
        if (cachedAmasyaVignette == null) {
            cachedAmasyaVignette = loadResourceImage(AMASYA_VIGNETTE_RES);
        }
        return cachedAmasyaVignette;
    }

    private static Image loadResourceImage(String resPath) {
        try (InputStream is = Ch1ReliefDecisionPanel.class.getResourceAsStream(resPath)) {
            if (is != null) {
                return new Image(is);
            }
        } catch (Exception ignored) { }
        return null;
    }
}
