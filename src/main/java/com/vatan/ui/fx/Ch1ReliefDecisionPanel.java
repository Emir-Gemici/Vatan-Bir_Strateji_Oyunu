package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.WarMapLayout;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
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
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;
import java.util.Locale;

/**
 * Playable Chapter 1 local-dev "Kabartma Harita Masası" (Relief Table & Illustrated
 * Decision Folio). Docked in the left ~1/3 of the viewport so the right 2/3 shows
 * the full-height live LWJGL 3D Amasya relief table without dark bottom bars.
 */
public final class Ch1ReliefDecisionPanel extends VBox {

    public static final String LALA_CAFER_PORTRAIT_RES = "/art/ch1_b/lala_cafer_portrait.png";
    public static final String AMASYA_VIGNETTE_RES = "/art/ch1_b/amasya_valley_vignette.png";

    private static Image cachedLalaCafer;
    private static Image cachedAmasyaVignette;

    private final StackPane portraitSlot;
    private final ImageView portraitImageView;
    private final CharacterPortraitCanvas fallbackPortraitCanvas;
    private final Canvas waxSealCanvas;
    private final Label speakerLabel;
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
    private final ScrollPane folioScroll;
    private final Label attributionLabel;
    private boolean sealStamped = false;

    public Ch1ReliefDecisionPanel(Runnable onOpenArchive, Runnable onReplayVoice) {
        this(onOpenArchive, onReplayVoice, null);
    }

    public Ch1ReliefDecisionPanel(Runnable onOpenArchive, Runnable onReplayVoice, Runnable onOpenOutcome) {
        super(8);
        setAlignment(Pos.TOP_LEFT);
        setPadding(new Insets(12, 14, 10, 14));
        setFillWidth(true);
        setStyle("-fx-background-color: linear-gradient(to right, #1f1711 0%, #2a1f16 5%, #efe3c8 5.5%, #e8d9b8 55%, #e3d2ae 96%, #3c2c1d 98%, #1e1610 100%);"
                + "-fx-border-color: #9e7e46 #8a6c3c #6a512b #4e3a21;"
                + "-fx-border-width: 1 3 1 2;");

        // ── Top Hero Identity: Large Uncropped 2:3 Portrait + Speaker Name/Title + Wax Seal ──
        portraitImageView = new ImageView();
        portraitImageView.setPreserveRatio(true);
        portraitImageView.setSmooth(true);
        portraitImageView.setFitWidth(148);
        portraitImageView.setFitHeight(222);

        fallbackPortraitCanvas = new CharacterPortraitCanvas(142);
        fallbackPortraitCanvas.setVisible(false);

        Rectangle portraitShade = new Rectangle(148, 28);
        portraitShade.setFill(new LinearGradient(0, 1, 0, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(30, 21, 14, 0.55)),
                new Stop(1, Color.rgb(30, 21, 14, 0.0))));
        portraitShade.setMouseTransparent(true);
        StackPane.setAlignment(portraitShade, Pos.BOTTOM_CENTER);

        portraitSlot = new StackPane(fallbackPortraitCanvas, portraitImageView, portraitShade);
        portraitSlot.setMinWidth(148);
        portraitSlot.setPrefWidth(148);
        portraitSlot.setMaxWidth(148);
        portraitSlot.setAlignment(Pos.CENTER);
        portraitSlot.setStyle("-fx-background-color: #201812;"
                + "-fx-border-color: #7c5f34;"
                + "-fx-border-width: 2;");

        waxSealCanvas = new Canvas(46, 46);
        drawWaxSeal(false);

        speakerLabel = new Label();
        speakerLabel.setWrapText(true);
        speakerLabel.setStyle("-fx-text-fill: #6c431f; -fx-font-family: Georgia, serif; -fx-font-size: 13px; -fx-font-weight: bold;");

        titleLabel = new Label();
        titleLabel.setWrapText(true);
        titleLabel.setStyle("-fx-text-fill: #23180f; -fx-font-family: Georgia, serif; -fx-font-size: 18px; -fx-font-weight: bold;");

        metaLabel = new Label();
        metaLabel.setWrapText(true);
        metaLabel.setStyle("-fx-text-fill: #5a442d; -fx-font-size: 11px;");

        trustPill = new Label();
        trustPill.setVisible(false);
        trustPill.setManaged(false);
        trustPill.setStyle("-fx-background-color: rgba(120,86,42,0.18); -fx-text-fill: #3d2814;"
                + "-fx-border-color: #8f6b3a; -fx-border-radius: 3; -fx-background-radius: 3;"
                + "-fx-padding: 1 7 1 7; -fx-font-size: 10.5px; -fx-font-weight: bold;");

        HBox sealRow = new HBox(8, waxSealCanvas, trustPill);
        sealRow.setAlignment(Pos.CENTER_LEFT);

        VBox identityCol = new VBox(5, speakerLabel, titleLabel, metaLabel, sealRow);
        identityCol.setMinWidth(0);
        HBox.setHgrow(identityCol, Priority.ALWAYS);

        HBox heroRow = new HBox(12, portraitSlot, identityCol);
        heroRow.setAlignment(Pos.TOP_LEFT);
        heroRow.setPadding(new Insets(0, 0, 6, 6));
        heroRow.setStyle("-fx-border-color: transparent transparent #b79c71 transparent; -fx-border-width: 0 0 1 0;");

        // ── Meaningful-size Amasya Valley Vignette Plate (shown ONLY on Amasya turns!) ──
        amasyaVignetteView = new ImageView(loadAmasyaVignette());
        amasyaVignetteView.setPreserveRatio(true);
        amasyaVignetteView.setSmooth(true);
        amasyaVignetteView.setFitWidth(288);
        amasyaVignetteView.setFitHeight(162);
        Label vigCap = new Label(UiI18n.t("Amasya Vadisi ve Yeşilırmak (Temsilî Çizim)", "Amasya Valley & Yeşilırmak (Illustrative Plate)"));
        vigCap.setStyle("-fx-text-fill: #4f3b26; -fx-font-family: Georgia, serif; -fx-font-size: 9.5px; -fx-font-style: italic;");
        amasyaVignetteCard = new VBox(3, amasyaVignetteView, vigCap);
        amasyaVignetteCard.setAlignment(Pos.CENTER);
        amasyaVignetteCard.setPadding(new Insets(4, 4, 4, 4));
        amasyaVignetteCard.setStyle("-fx-background-color: #dfd0b0; -fx-border-color: #8f6f3e; -fx-border-width: 1.5;");
        amasyaVignetteCard.setVisible(false);
        amasyaVignetteCard.setManaged(false);

        // ── Textured Archival Ferman Text (NO flat sterile white box!) ──
        bodyPane = new ReadingPane();
        bodyPane.setMinWidth(0);
        bodyPane.setFontSizePx(13.5);
        bodyPane.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(247,239,220,0.88), rgba(232,217,184,0.82));"
                + "-fx-padding: 8 10 8 10;"
                + "-fx-border-color: #b79c71 transparent #b79c71 transparent; -fx-border-width: 1 0 1 0;");
        bodyPane.setTextColorOverride("#22170e");

        // ── Action & Risk Cards (warm walnut/ink styling with crisp separation!) ──
        choicesContainer = new VBox(6);
        choicesContainer.setMinWidth(0);
        choicesContainer.setStyle("-fx-background-color: transparent;");
        choicesScroll = new ScrollPane(choicesContainer);
        choicesScroll.setFitToWidth(true);
        choicesScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        choicesScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        choicesScroll.getStyleClass().add("transparent-scroll");
        choicesScroll.setMinWidth(0);
        choicesScroll.setStyle("-fx-background-color: rgba(34,24,16,0.92); -fx-background: rgba(34,24,16,0.92);"
                + "-fx-padding: 6; -fx-border-color: #8c6c3b; -fx-border-width: 1; -fx-background-radius: 2;");

        // ── Real Archive / Last Report / Replay Buttons ──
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

        HBox toolsRow = new HBox(6, outcomeBtn, archiveBtn, replayBtn);
        toolsRow.setAlignment(Pos.CENTER_LEFT);
        toolsRow.setPadding(new Insets(2, 0, 0, 6));

        attributionLabel = new Label(UiI18n.t(
                "Görsel: VATAN CC BY 4.0 • AI destekli temsili çizim (Lala Cafer Paşa, Amasya Vadisi)",
                "Art: VATAN CC BY 4.0 • AI-assisted illustrative art (Lala Cafer Pasha, Amasya Valley)"));
        attributionLabel.setWrapText(true);
        attributionLabel.setStyle("-fx-text-fill: #6a5337; -fx-font-size: 9px;");
        attributionLabel.setPadding(new Insets(0, 0, 0, 6));
        attributionLabel.setVisible(false);
        attributionLabel.setManaged(false);

        VBox folioInner = new VBox(7, heroRow, amasyaVignetteCard, bodyPane, choicesScroll, toolsRow, attributionLabel);
        folioInner.setFillWidth(true);
        folioInner.setPadding(new Insets(0, 4, 2, 4));

        folioScroll = new ScrollPane(folioInner);
        folioScroll.setFitToWidth(true);
        folioScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        folioScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        folioScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(folioScroll, Priority.ALWAYS);

        getChildren().add(folioScroll);
    }

    public void bindResponsiveDimensions(Region parentHud) {
        prefWidthProperty().bind(Bindings.min(600, Bindings.max(390, parentHud.widthProperty().multiply(0.355))));
        maxWidthProperty().bind(prefWidthProperty());
        minWidthProperty().bind(prefWidthProperty());
        bodyPane.prefHeightProperty().bind(Bindings.min(185, Bindings.max(96, parentHud.heightProperty().multiply(0.155))));
        choicesScroll.prefHeightProperty().bind(Bindings.min(285, Bindings.max(205, parentHud.heightProperty().multiply(0.31))));
        parentHud.heightProperty().addListener((obs, o, n) -> updateScaleForHeight(n.doubleValue()));
        if (parentHud.getHeight() > 0) {
            updateScaleForHeight(parentHud.getHeight());
        }
    }

    private void updateScaleForHeight(double h) {
        boolean compact = h < 800;
        double pw = compact ? 86 : 148;
        double ph = compact ? 129 : 222;
        portraitSlot.setMinWidth(pw);
        portraitSlot.setPrefWidth(pw);
        portraitSlot.setMaxWidth(pw);
        portraitImageView.setFitWidth(pw);
        portraitImageView.setFitHeight(ph);
        amasyaVignetteView.setFitWidth(compact ? 156 : 288);
        amasyaVignetteView.setFitHeight(compact ? 88 : 162);
        setPadding(compact ? new Insets(5, 8, 5, 8) : new Insets(12, 14, 10, 14));
        setSpacing(compact ? 4 : 8);
        bodyPane.setFontSizePx(compact ? 11.5 : 13.5);
        titleLabel.setStyle("-fx-text-fill: #23180f; -fx-font-family: Georgia, serif; -fx-font-size: "
                + (compact ? "13.5px" : "18px") + "; -fx-font-weight: bold;");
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
        speakerLabel.setText(speaker == null ? "" : speaker);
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
        replayBtn.setText(UiI18n.t("Tekrar Dinle", "Replay Voice"));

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
        boolean showVig = isAmasya && loadAmasyaVignette() != null;
        amasyaVignetteCard.setVisible(showVig);
        amasyaVignetteCard.setManaged(showVig);
        boolean showCredit = (isLala && portraitImageView.isVisible()) || showVig;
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
        frame.setStyle("-fx-border-color: #5d4526 #3f2e19 #4e3920 #3f2e19;"
                + "-fx-border-width: 7 7 7 7;"
                + "-fx-background-color: transparent;");
        StackPane tr = cornerClasp(Pos.TOP_RIGHT);
        StackPane br = cornerClasp(Pos.BOTTOM_RIGHT);
        StackPane overlay = new StackPane(frame, tr, br);
        overlay.setMouseTransparent(true);
        overlay.setPickOnBounds(false);
        overlay.setCache(true);
        overlay.setCacheHint(CacheHint.SPEED);
        return overlay;
    }

    private static StackPane cornerClasp(Pos pos) {
        Rectangle r = new Rectangle(20, 20, Color.TRANSPARENT);
        r.setStroke(Color.web("#b59254", 0.72));
        r.setStrokeWidth(2.0);
        StackPane p = new StackPane(r);
        p.setMaxSize(24, 24);
        p.setMouseTransparent(true);
        StackPane.setAlignment(p, pos);
        StackPane.setMargin(p, new Insets(9));
        return p;
    }

    private void drawWaxSeal(boolean stamped) {
        GraphicsContext g = waxSealCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, 46, 46);
        // Hanging ribbon tails
        g.setFill(Color.web("#6b1b18"));
        g.fillPolygon(new double[]{15, 21, 18, 12}, new double[]{32, 32, 45, 43}, 4);
        g.fillPolygon(new double[]{25, 31, 34, 28}, new double[]{32, 32, 43, 45}, 4);
        // Irregular wax edge
        g.setFill(stamped ? Color.web("#5e1917") : Color.web("#88221e"));
        g.fillOval(4, 3, 38, 36);
        g.setStroke(Color.web("#4c1210", 0.8));
        g.setLineWidth(1.2);
        g.strokeOval(4, 3, 38, 36);
        // Embossed antique brass inner ring & crest
        Color rim = stamped ? Color.web("#c5a15a") : Color.web("#dfc080");
        g.setStroke(rim);
        g.setLineWidth(1.5);
        g.strokeOval(9, 8, 28, 26);
        g.setFill(rim);
        g.fillText(stamped ? "✓" : "☾", stamped ? 18 : 17, 25);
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
