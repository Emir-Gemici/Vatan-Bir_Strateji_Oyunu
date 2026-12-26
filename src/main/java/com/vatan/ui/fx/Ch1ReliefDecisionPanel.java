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
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;
import java.util.Locale;

/**
 * Playable Chapter 1 local-dev "Kabartma Harita Masası" (Relief Table & Illustrated
 * Decision Folio). Zero ScrollPanes: uses a BorderPane with a pinned header, flexible
 * reading + choices body, and permanently visible footer bar so every choice and action
 * button stays reachable at 720p, 720p+%125, 1080p, and 1600p without clipping or forced scroll.
 */
public final class Ch1ReliefDecisionPanel extends BorderPane {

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
    private final Label attributionLabel;
    private final VBox centerBox;
    private final HBox toolsRow;
    private boolean sealStamped = false;
    private boolean compactMode = false;
    private boolean hasAmasyaContext = false;

    public Ch1ReliefDecisionPanel(Runnable onOpenArchive, Runnable onReplayVoice) {
        this(onOpenArchive, onReplayVoice, null);
    }

    public Ch1ReliefDecisionPanel(Runnable onOpenArchive, Runnable onReplayVoice, Runnable onOpenOutcome) {
        setPadding(new Insets(10, 12, 8, 12));
        setStyle("-fx-background-color: linear-gradient(to right, #1f1711 0%, #2a1f16 3.5%, #f0e4ca 4%, #eadab9 58%, #e2d1ac 96%, #3c2c1d 98%, #1e1610 100%);"
                + "-fx-border-color: #9e7e46 #8a6c3c #6a512b #4e3a21;"
                + "-fx-border-width: 1 3 1 2;");

        // ── Top Hero Identity: Uncropped Portrait + Single Speaker Name + Title + Wax Seal ──
        portraitImageView = new ImageView();
        portraitImageView.setPreserveRatio(true);
        portraitImageView.setSmooth(true);
        portraitImageView.setFitWidth(104);
        portraitImageView.setFitHeight(156);

        fallbackPortraitCanvas = new CharacterPortraitCanvas(98);
        fallbackPortraitCanvas.setVisible(false);

        Rectangle portraitShade = new Rectangle(104, 20);
        portraitShade.setFill(new LinearGradient(0, 1, 0, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(30, 21, 14, 0.48)),
                new Stop(1, Color.rgb(30, 21, 14, 0.0))));
        portraitShade.setMouseTransparent(true);
        StackPane.setAlignment(portraitShade, Pos.BOTTOM_CENTER);

        portraitSlot = new StackPane(fallbackPortraitCanvas, portraitImageView, portraitShade);
        portraitSlot.setMinWidth(104);
        portraitSlot.setPrefWidth(104);
        portraitSlot.setMaxWidth(104);
        portraitSlot.setAlignment(Pos.CENTER);
        portraitSlot.setStyle("-fx-background-color: #201812; -fx-border-color: #7c5f34; -fx-border-width: 2;");

        waxSealCanvas = new Canvas(44, 44);
        drawWaxSeal(false);

        speakerLabel = new Label();
        speakerLabel.setWrapText(true);
        speakerLabel.setStyle("-fx-text-fill: #6c431f; -fx-font-family: Georgia, serif; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        titleLabel = new Label();
        titleLabel.setWrapText(true);
        titleLabel.setStyle("-fx-text-fill: #1f150c; -fx-font-family: Georgia, serif; -fx-font-size: 16px; -fx-font-weight: bold;");

        metaLabel = new Label();
        metaLabel.setWrapText(true);
        metaLabel.setStyle("-fx-text-fill: #5a442d; -fx-font-size: 10.5px;");

        trustPill = new Label();
        trustPill.setVisible(false);
        trustPill.setManaged(false);
        trustPill.setStyle("-fx-background-color: rgba(120,86,42,0.18); -fx-text-fill: #35210f;"
                + "-fx-border-color: #8f6b3a; -fx-border-radius: 3; -fx-background-radius: 3;"
                + "-fx-padding: 1 7 1 7; -fx-font-size: 10.5px; -fx-font-weight: bold;");

        HBox sealRow = new HBox(7, waxSealCanvas, trustPill);
        sealRow.setAlignment(Pos.CENTER_LEFT);

        VBox identityCol = new VBox(3, speakerLabel, titleLabel, metaLabel, sealRow);
        identityCol.setMinWidth(0);
        HBox.setHgrow(identityCol, Priority.ALWAYS);

        HBox heroRow = new HBox(10, portraitSlot, identityCol);
        heroRow.setAlignment(Pos.TOP_LEFT);
        heroRow.setPadding(new Insets(0, 0, 5, 4));
        heroRow.setStyle("-fx-border-color: transparent transparent #b79c71 transparent; -fx-border-width: 0 0 1 0;");
        setTop(heroRow);

        // ── Optional Wide Amasya Valley Plate (hidden on compact <840px heights so 3 choices fit!) ──
        amasyaVignetteView = new ImageView(loadAmasyaVignette());
        amasyaVignetteView.setPreserveRatio(true);
        amasyaVignetteView.setSmooth(true);
        amasyaVignetteView.setFitWidth(280);
        amasyaVignetteView.setFitHeight(104);
        Label vigCap = new Label(UiI18n.t("Amasya Vadisi ve Yeşilırmak (Temsilî Çizim)", "Amasya Valley & Yeşilırmak (Illustrative Plate)"));
        vigCap.setStyle("-fx-text-fill: #4f3b26; -fx-font-family: Georgia, serif; -fx-font-size: 9px; -fx-font-style: italic;");
        amasyaVignetteCard = new VBox(2, amasyaVignetteView, vigCap);
        amasyaVignetteCard.setAlignment(Pos.CENTER);
        amasyaVignetteCard.setPadding(new Insets(3, 4, 3, 4));
        amasyaVignetteCard.setStyle("-fx-background-color: #dfd0b0; -fx-border-color: #8f6f3e; -fx-border-width: 1;");
        amasyaVignetteCard.setVisible(false);
        amasyaVignetteCard.setManaged(false);

        // ── Scroll-Free Paginated Ferman Text ──
        bodyPane = new ReadingPane();
        bodyPane.setMinWidth(0);
        bodyPane.setFontSizePx(13.0);
        bodyPane.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(249,241,224,0.92), rgba(235,221,190,0.86));"
                + "-fx-padding: 6 9 6 9;"
                + "-fx-border-color: #b79c71 transparent #b79c71 transparent; -fx-border-width: 1 0 1 0;");
        bodyPane.setTextColorOverride("#1e140b");
        VBox.setVgrow(bodyPane, Priority.ALWAYS);

        // ── Scroll-Free Full-Width Choice Cards (NO ScrollPane!) ──
        choicesContainer = new VBox(5);
        choicesContainer.setMinWidth(0);
        choicesContainer.setFillWidth(true);
        choicesContainer.setPadding(new Insets(5, 6, 5, 6));
        choicesContainer.setStyle("-fx-background-color: rgba(34,24,16,0.94);"
                + "-fx-border-color: #8c6c3b; -fx-border-width: 1; -fx-background-radius: 2;");

        centerBox = new VBox(5, amasyaVignetteCard, bodyPane, choicesContainer);
        centerBox.setFillWidth(true);
        centerBox.setPadding(new Insets(5, 0, 5, 4));
        setCenter(centerBox);

        // ── Permanently Pinned Footer Bar (NEVER clipped at 720p or 1080p!) ──
        archiveBtn = new Button(UiI18n.t("Önceki Belge", "Prior Dispatch"));
        archiveBtn.getStyleClass().add("toolbar-btn-muted");
        archiveBtn.setStyle("-fx-font-size: 10.5px; -fx-padding: 3 8 3 8;");
        archiveBtn.setVisible(false);
        archiveBtn.setManaged(false);
        archiveBtn.setOnAction(e -> { if (onOpenArchive != null) onOpenArchive.run(); });

        outcomeBtn = new Button(UiI18n.t("Son raporu oku", "Read last report"));
        outcomeBtn.getStyleClass().add("toolbar-btn-muted");
        outcomeBtn.setStyle("-fx-font-size: 10.5px; -fx-padding: 3 8 3 8;");
        outcomeBtn.setVisible(false);
        outcomeBtn.setManaged(false);
        outcomeBtn.setOnAction(e -> { if (onOpenOutcome != null) onOpenOutcome.run(); });

        replayBtn = new Button(UiI18n.t("Tekrar Dinle", "Replay Voice"));
        replayBtn.getStyleClass().add("toolbar-btn-muted");
        replayBtn.setStyle("-fx-font-size: 10.5px; -fx-padding: 3 8 3 8;");
        replayBtn.setOnAction(e -> { if (onReplayVoice != null) onReplayVoice.run(); });

        toolsRow = new HBox(6, outcomeBtn, archiveBtn, replayBtn);
        toolsRow.setAlignment(Pos.CENTER_LEFT);

        attributionLabel = new Label(UiI18n.t(
                "Görsel: VATAN CC BY 4.0 • Temsilî çizim (Lala Cafer Paşa, Amasya Vadisi)",
                "Art: VATAN CC BY 4.0 • Illustrative art (Lala Cafer Pasha, Amasya Valley)"));
        attributionLabel.setWrapText(true);
        attributionLabel.setStyle("-fx-text-fill: #5f492e; -fx-font-size: 8.8px;");
        attributionLabel.setVisible(false);
        attributionLabel.setManaged(false);

        VBox footer = new VBox(2, toolsRow, attributionLabel);
        footer.setPadding(new Insets(4, 0, 2, 4));
        footer.setStyle("-fx-border-color: #b79c71 transparent transparent transparent; -fx-border-width: 1 0 0 0;");
        setBottom(footer);
    }

    public void bindResponsiveDimensions(Region parentHud) {
        prefWidthProperty().bind(Bindings.min(580, Bindings.max(410, parentHud.widthProperty().multiply(0.365))));
        maxWidthProperty().bind(prefWidthProperty());
        minWidthProperty().bind(prefWidthProperty());
        parentHud.heightProperty().addListener((obs, o, n) -> updateScaleForHeight(n.doubleValue()));
        if (parentHud.getHeight() > 0) {
            updateScaleForHeight(parentHud.getHeight());
        }
    }

    private void updateScaleForHeight(double h) {
        compactMode = h < 840;
        double pw = compactMode ? 68 : 112;
        double ph = compactMode ? 102 : 168;
        portraitSlot.setMinWidth(pw);
        portraitSlot.setPrefWidth(pw);
        portraitSlot.setMaxWidth(pw);
        portraitImageView.setFitWidth(pw);
        portraitImageView.setFitHeight(ph);
        setPadding(compactMode ? new Insets(5, 9, 5, 10) : new Insets(10, 12, 8, 12));
        centerBox.setSpacing(compactMode ? 3 : 6);
        choicesContainer.setSpacing(compactMode ? 3 : 5);
        bodyPane.setFontSizePx(compactMode ? 11.5 : 13.0);
        bodyPane.setPrefHeight(compactMode ? 88 : 138);
        bodyPane.setMaxHeight(compactMode ? 118 : 185);
        titleLabel.setStyle("-fx-text-fill: #1f150c; -fx-font-family: Georgia, serif; -fx-font-size: "
                + (compactMode ? "13px" : "16px") + "; -fx-font-weight: bold;");
        boolean showVig = !compactMode && hasAmasyaContext && loadAmasyaVignette() != null;
        amasyaVignetteCard.setVisible(showVig);
        amasyaVignetteCard.setManaged(showVig);
    }

    public ReadingPane bodyPane() { return bodyPane; }
    public VBox choicesContainer() { return choicesContainer; }
    public Button replayButton() { return replayBtn; }
    public Button archiveButton() { return archiveBtn; }
    public Button outcomeButton() { return outcomeBtn; }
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
        // Never duplicate speaker name inside metaLine!
        String cleanMeta = metaLine == null ? "" : metaLine;
        if (speaker != null && !speaker.isBlank()) {
            cleanMeta = cleanMeta.replace(speaker + " • ", "").replace(" • " + speaker, "").replace(speaker, "").trim();
            if (cleanMeta.startsWith("•")) cleanMeta = cleanMeta.substring(1).trim();
        }
        metaLabel.setText(cleanMeta);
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
        hasAmasyaContext = isAmasyaContext(eventId, locationHint, title);
        if (isLala && loadLalaCaferPortrait() != null) {
            portraitImageView.setImage(loadLalaCaferPortrait());
            portraitImageView.setVisible(true);
            fallbackPortraitCanvas.setVisible(false);
        } else {
            portraitImageView.setVisible(false);
            fallbackPortraitCanvas.setVisible(true);
            fallbackPortraitCanvas.draw(speaker, "ch1", theme, crisisLevel, mood, progress);
        }
        boolean showVig = !compactMode && hasAmasyaContext && loadAmasyaVignette() != null;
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
        Rectangle r = new Rectangle(18, 18, Color.TRANSPARENT);
        r.setStroke(Color.web("#b59254", 0.72));
        r.setStrokeWidth(2.0);
        StackPane p = new StackPane(r);
        p.setMaxSize(22, 22);
        p.setMouseTransparent(true);
        StackPane.setAlignment(p, pos);
        StackPane.setMargin(p, new Insets(9));
        return p;
    }

    private void drawWaxSeal(boolean stamped) {
        GraphicsContext g = waxSealCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, 44, 44);
        // Draped silk ribbon tails with shadow edge
        g.setFill(Color.web("#4c110f"));
        g.fillPolygon(new double[]{13, 19, 16, 10}, new double[]{30, 30, 43, 41}, 4);
        g.fillPolygon(new double[]{25, 31, 34, 28}, new double[]{30, 30, 41, 43}, 4);
        g.setFill(Color.web("#741c19"));
        g.fillPolygon(new double[]{14, 19, 17, 12}, new double[]{30, 30, 42, 40}, 4);
        g.fillPolygon(new double[]{25, 30, 32, 27}, new double[]{30, 30, 40, 42}, 4);
        // Layered irregular pouring wax rim with radial depth
        g.setFill(Color.web("#440f0e", 0.65));
        g.fillOval(5, 5, 36, 34);
        RadialGradient wax = new RadialGradient(0, 0, 17, 13, 22, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web(stamped ? "#8b2a24" : "#b8352e")),
                new Stop(0.6, Color.web(stamped ? "#631917" : "#84201c")),
                new Stop(1.0, Color.web("#3f0e0d")));
        g.setFill(wax);
        g.fillOval(4, 3, 36, 34);
        // Embossed antique inner depression
        g.setStroke(Color.web("#3a0b09", 0.85));
        g.setLineWidth(1.6);
        g.strokeOval(8, 7, 28, 26);
        Color rim = stamped ? Color.web("#d5b36d") : Color.web("#eed396");
        g.setStroke(rim);
        g.setLineWidth(1.2);
        g.strokeOval(10, 9, 24, 22);
        g.setFill(rim);
        g.fillText(stamped ? "✓" : "☾", stamped ? 17 : 16, 24);
    }

    public static synchronized Image loadLalaCaferPortrait() {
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
