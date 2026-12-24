package com.vatan.ui.fx;

import com.vatan.chapters.ch3.*;
import com.vatan.chapters.ch5.*;
import com.vatan.core.*;
import com.vatan.engine.*;
import com.vatan.main.Vatan;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.RegionFocusDetector;
import com.vatan.ui.model.WarMapLayout;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class VatanFxApplication extends Application implements FxGameUI.Listener {
    private Stage primaryStage;
    private StackPane rootStack;
    private WarMap3DView mapView;
    private BorderPane hudPane;
    private StackPane menuOverlay;
    private StackPane modalLayer;

    // HUD top bar controls
    private Label eraBadge;
    private Label hudTitle;
    private Label hudSubtitle;
    private FlowPane statsFlow;
    private VBox frontStripBox;
    private Label audioBtnLabel;
    private Button audioBtn;

    // Briefing controls
    private HeraldryCanvas heraldryCanvas;
    private VBox outcomeBanner;
    private Label outcomeTitle;
    private Label outcomeText;
    private Label eventDateBadge;
    private Label eventGeoBadge;
    private Label eventTitleLabel;
    private Label eventSpeakerLabel;
    private Label eventTextLabel;
    private Button archiveBtn;
    private VBox regionIntelCard;
    private Label regionIntelTitle;
    private Label regionIntelCoords;
    private Label regionIntelNote;
    private VBox choicesBox;
    private ScrollPane eventScroll;

    private volatile String activeHistoricalDate = "";
    private volatile String activeHistoricalNote = "";
    private volatile String activeFocusRegionName = "";

    // Runtime state
    private final SaveManager saveManager = new SaveManager();
    private final List<KararKaydi> activeHistory = Collections.synchronizedList(new ArrayList<>());
    private volatile FxGameUI activeFxUI;
    private volatile Thread gameThread;
    private volatile CompletableFuture<Integer> activeChoiceFuture;
    private volatile CompletableFuture<Void> activeContinueFuture;
    private volatile Runnable activeSaveAction;
    private volatile Runnable activeCheatAction;
    private volatile String activeChapterId;
    private volatile int activeChoiceMin = 1;
    private volatile int activeChoiceMax = 1;
    private final Map<String, Integer> previousStats = new HashMap<>();

    public static void launchApp(String[] args) {
        Application.launch(VatanFxApplication.class, args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle(GameVersion.bannerTitle() + " — 3D Harekat Odası");

        mapView = new WarMap3DView();
        mapView.setOnRegionClicked(this::showRegionIntel);
        hudPane = buildHudPane();
        hudPane.setVisible(false);

        menuOverlay = buildMainMenuOverlay();
        modalLayer = new StackPane();
        modalLayer.setVisible(false);
        modalLayer.setStyle("-fx-background-color: rgba(8, 6, 4, 0.72);");

        rootStack = new StackPane(mapView, hudPane, menuOverlay, modalLayer);
        Scene scene = new Scene(rootStack, 1400, 860);
        var cssUrl = getClass().getResource("/styles/vatan-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        scene.setOnKeyPressed(ev -> {
            if (modalLayer.isVisible()) {
                if (ev.getCode() == KeyCode.ESCAPE) {
                    closeModal();
                }
                return;
            }
            if (!hudPane.isVisible()) {
                return;
            }
            if (ev.getCode() == KeyCode.ENTER && activeContinueFuture != null && !activeContinueFuture.isDone()) {
                CompletableFuture<Void> f = activeContinueFuture;
                activeContinueFuture = null;
                f.complete(null);
                return;
            }
            if (activeChoiceFuture != null && !activeChoiceFuture.isDone()) {
                int num = switch (ev.getCode()) {
                    case DIGIT1, NUMPAD1 -> 1;
                    case DIGIT2, NUMPAD2 -> 2;
                    case DIGIT3, NUMPAD3 -> 3;
                    case DIGIT4, NUMPAD4 -> 4;
                    default -> -1;
                };
                if (num >= activeChoiceMin && num <= activeChoiceMax) {
                    submitChoice(num);
                }
            }
        });

        stage.setMinWidth(1080);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.setOnCloseRequest(ev -> {
            stopActiveGame();
            MuzikKutusu.herseyiSustur();
            mapView.dispose();
            Platform.exit();
        });
        stage.show();

        // Başlangıç müziği (kayıtsız ses kartı varsa sessizce geçer)
        MuzikKutusu intro = new MuzikKutusu();
        intro.oynatOpsiyonel("secim.mp3", -12.0f);

        // Otomatik başlatma & görsel doğrulama parametreleri (--auto-start, --screenshot, --auto-close-ms)
        String autoStart = getParameters().getNamed().get("auto-start");
        String screenshotPath = getParameters().getNamed().get("screenshot");
        String autoClose = getParameters().getNamed().get("auto-close-ms");

        if (autoStart != null && !autoStart.isBlank()) {
            Platform.runLater(() -> startChapter(autoStart.trim().toLowerCase(), null));
        }

        if (screenshotPath != null && !screenshotPath.isBlank()) {
            long delayMs = 1500;
            if (autoClose != null) {
                try {
                    delayMs = Math.max(800, Long.parseLong(autoClose) - 700);
                } catch (NumberFormatException ignored) {
                }
            }
            final long waitBeforeSnap = delayMs;
            Thread snapThread = new Thread(() -> {
                try {
                    Thread.sleep(waitBeforeSnap);
                } catch (InterruptedException ignored) {
                }
                Platform.runLater(() -> saveSnapshot(scene, screenshotPath));
            }, "vatan-screenshot");
            snapThread.setDaemon(true);
            snapThread.start();
        }

        if (autoClose != null) {
            try {
                long ms = Long.parseLong(autoClose);
                Thread t = new Thread(() -> {
                    try {
                        Thread.sleep(Math.max(400, ms));
                    } catch (InterruptedException ignored) {
                    }
                    Platform.runLater(() -> {
                        stopActiveGame();
                        MuzikKutusu.herseyiSustur();
                        mapView.dispose();
                        stage.close();
                        Platform.exit();
                    });
                }, "vatan-auto-close");
                t.setDaemon(true);
                t.start();
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private void saveSnapshot(Scene scene, String outputPath) {
        try {
            WritableImage fxImg = scene.snapshot(null);
            int w = (int) fxImg.getWidth();
            int h = (int) fxImg.getHeight();
            BufferedImage buf = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            PixelReader reader = fxImg.getPixelReader();
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    buf.setRGB(x, y, reader.getArgb(x, y));
                }
            }
            File out = new File(outputPath);
            File parent = out.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            ImageIO.write(buf, "png", out);
            System.err.println("SCREENSHOT_SAVED:" + out.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Ekran görüntüsü alınamadı: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    private StackPane buildMainMenuOverlay() {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("menu-overlay");

        VBox content = new VBox(18);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(36, 56, 36, 56));
        content.setMaxWidth(1220);

        Label versionTag = new Label("3D HAREKAT ODASI  •  GERÇEK DEM DİJİTAL İKİZ  •  v" + GameVersion.VERSION);
        versionTag.getStyleClass().add("era-badge");

        Label brand = new Label("VATAN");
        brand.getStyleClass().add("menu-brand-title");

        Label subtitle = new Label("“Tarihi sadece okumayın, kararları siz verin.”");
        subtitle.getStyleClass().add("menu-brand-subtitle");

        GridPane cards = new GridPane();
        cards.setHgap(16);
        cards.setVgap(14);
        cards.setAlignment(Pos.CENTER);

        cards.add(createChapterCard("ch1", "CHAPTER 1  •  1541–1553", "Şehzade Mustafa",
                "Amasya Sancağı, Yeniçeri Ocağı ve Aköyük Ovası. Altın Çağı adaletle yönetin.", "12 Olay • 4 Son", EraTheme.OTTOMAN_GOLDEN), 0, 0);
        cards.add(createChapterCard("ch2", "CHAPTER 2  •  1876–1908", "Sultan II. Abdülhamid",
                "Yıldız Sarayı, Berlin Kongresi, Hicaz Demiryolu ve 33 yıllık denge siyaseti.", "12 Olay • 4 Son", EraTheme.YILDIZ_PALACE), 1, 0);
        cards.add(createChapterCard("ch3", "CHAPTER 3  •  1912–1922", "Enver Paşa",
                "Balkan Harbi, Cihan Harbi, 6 farklı rota ve Pamir'den İstanbul'a kader kararları.", "65 Olay • 6 Rota", EraTheme.ENVER_WAR), 2, 0);
        cards.add(createChapterCard("ch4", "CHAPTER 4  •  1919–1921", "Kazım Karabekir",
                "15. Kolordu, Yetim Babası, Sarıkamış, Kars Kalesi ve Gümrü Antlaşması.", "12 Olay • 4 Son", EraTheme.INDEPENDENCE_EAST), 0, 1);
        cards.add(createChapterCard("ch5", "CHAPTER 5  •  1993–1995", "Osman Pamukoğlu",
                "Hakkari Dağ ve Komando Tugayı, Cilo, İkiyaka ve Balkaya operasyonları.", "17 Olay • 7 Son", EraTheme.HAKKARI_NIGHT), 1, 1);

        VBox infoCard = new VBox(8);
        infoCard.getStyleClass().add("chapter-card");
        infoCard.setPrefWidth(340);
        infoCard.setAlignment(Pos.CENTER_LEFT);
        Label icTitle = new Label("3D Harita Kontrolleri");
        icTitle.getStyleClass().add("chapter-card-title");
        Label icDesc = new Label("• Sol sürükle: Haritayı döndür\n• Sağ sürükle: Haritada kaydır\n• Tekerlek: Yakınlaştır / uzaklaştır\n• Çift tık / Buton: Kamerayı sıfırla\n• Klavye: 1–4 seçim, Enter devam");
        icDesc.getStyleClass().add("chapter-card-desc");
        infoCard.getChildren().addAll(icTitle, icDesc);
        cards.add(infoCard, 2, 1);

        HBox actionRow = new HBox(14);
        actionRow.setAlignment(Pos.CENTER);
        Button loadBtn = new Button("Kayıtlı Oyunu Yükle");
        loadBtn.getStyleClass().add("continue-btn");
        loadBtn.setOnAction(e -> showLoadModal());

        Button creditsBtn = new Button("Yapım Ekibi");
        creditsBtn.getStyleClass().add("toolbar-btn");
        creditsBtn.setOnAction(e -> showCreditsModal());

        Button toggleAudio = new Button(MuzikKutusu.isSesEtkin() ? "Ses: Açık" : "Ses: Kapalı");
        toggleAudio.getStyleClass().add("toolbar-btn");
        toggleAudio.setOnAction(e -> {
            MuzikKutusu.setSesEtkin(!MuzikKutusu.isSesEtkin());
            toggleAudio.setText(MuzikKutusu.isSesEtkin() ? "Ses: Açık" : "Ses: Kapalı");
            syncAudioButtonText();
        });

        Button exitBtn = new Button("Çıkış");
        exitBtn.getStyleClass().add("toolbar-btn");
        exitBtn.setOnAction(e -> {
            stopActiveGame();
            MuzikKutusu.herseyiSustur();
            mapView.dispose();
            primaryStage.close();
            Platform.exit();
        });

        actionRow.getChildren().addAll(loadBtn, creditsBtn, toggleAudio, exitBtn);
        content.getChildren().addAll(versionTag, brand, subtitle, cards, actionRow);
        overlay.getChildren().add(content);
        return overlay;
    }

    private VBox createChapterCard(String chapterId, String era, String title, String desc, String badge, EraTheme theme) {
        VBox card = new VBox(6);
        card.getStyleClass().add("chapter-card");
        card.setPrefWidth(340);
        card.setPrefHeight(138);

        Label eraLbl = new Label(era);
        eraLbl.getStyleClass().add("chapter-card-num");
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("chapter-card-title");
        Label descLbl = new Label(desc);
        descLbl.getStyleClass().add("chapter-card-desc");
        descLbl.setWrapText(true);
        Label badgeLbl = new Label(badge);
        badgeLbl.getStyleClass().add("era-badge");

        card.getChildren().addAll(eraLbl, titleLbl, descLbl, badgeLbl);
        card.setOnMouseEntered(e -> {
            mapView.setIdleOrbit(false);
            mapView.previewChapter(chapterId, theme);
        });
        card.setOnMouseClicked(e -> startChapter(chapterId, null));
        return card;
    }

    private BorderPane buildHudPane() {
        BorderPane hud = new BorderPane();
        hud.setPickOnBounds(false);

        // Top Bar
        VBox topWrap = new VBox(8);
        topWrap.getStyleClass().add("hud-top-bar");

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2);
        hudTitle = new Label("VATAN");
        hudTitle.getStyleClass().add("hud-title");
        hudSubtitle = new Label("");
        hudSubtitle.getStyleClass().add("hud-subtitle");
        titleBox.getChildren().addAll(hudTitle, hudSubtitle);

        eraBadge = new Label("TARİHSEL");
        eraBadge.getStyleClass().add("era-badge");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button saveBtn = new Button("Kaydet");
        saveBtn.getStyleClass().add("toolbar-btn");
        saveBtn.setOnAction(e -> {
            if (activeSaveAction != null) showSaveSlotModal();
        });

        Button historyBtn = new Button("Vekayiname");
        historyBtn.getStyleClass().add("toolbar-btn");
        historyBtn.setOnAction(e -> showHistoryModal());

        Button focusBtn = new Button("Aktif Cephe");
        focusBtn.getStyleClass().add("toolbar-btn");
        focusBtn.setOnAction(e -> {
            UiSoundEffects.playSealClick();
            mapView.flyToActiveFocus();
        });

        Button resetCamBtn = new Button("Genel Harita");
        resetCamBtn.getStyleClass().add("toolbar-btn");
        resetCamBtn.setOnAction(e -> {
            UiSoundEffects.playSealClick();
            mapView.resetCamera();
        });

        archiveBtn = new Button("Tarihî Arşiv");
        archiveBtn.getStyleClass().add("toolbar-btn");
        archiveBtn.setOnAction(e -> showArchiveModal());

        audioBtn = new Button(MuzikKutusu.isSesEtkin() ? "Ses: Açık" : "Ses: Kapalı");
        audioBtn.getStyleClass().add("toolbar-btn");
        audioBtn.setOnAction(e -> {
            MuzikKutusu.setSesEtkin(!MuzikKutusu.isSesEtkin());
            syncAudioButtonText();
        });

        Button cheatBtn = new Button("Osman");
        cheatBtn.getStyleClass().add("toolbar-btn");
        cheatBtn.setOnAction(e -> {
            if (activeCheatAction != null) activeCheatAction.run();
        });

        Button menuBtn = new Button("Ana Menü");
        menuBtn.getStyleClass().add("toolbar-btn");
        menuBtn.setOnAction(e -> returnToMainMenu());

        topRow.getChildren().addAll(titleBox, eraBadge, spacer, saveBtn, historyBtn, archiveBtn, focusBtn, resetCamBtn, audioBtn, cheatBtn, menuBtn);

        statsFlow = new FlowPane(8, 6);
        statsFlow.setAlignment(Pos.CENTER_LEFT);
        topWrap.getChildren().addAll(topRow, statsFlow);
        hud.setTop(topWrap);

        // Right floating front strip + Region Intelligence Card
        frontStripBox = new VBox(4);
        frontStripBox.getStyleClass().add("front-strip");
        frontStripBox.setMaxWidth(195);

        regionIntelCard = new VBox(4);
        regionIntelCard.getStyleClass().add("front-strip");
        regionIntelCard.setMaxWidth(240);
        regionIntelCard.setVisible(false);
        regionIntelCard.setManaged(false);
        regionIntelTitle = new Label();
        regionIntelTitle.setStyle("-fx-text-fill: #f5d787; -fx-font-size: 12px; -fx-font-weight: bold;");
        regionIntelCoords = new Label();
        regionIntelCoords.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 10px;");
        regionIntelNote = new Label();
        regionIntelNote.setStyle("-fx-text-fill: #e7dcc4; -fx-font-size: 10.5px;");
        regionIntelNote.setWrapText(true);
        Button closeIntel = new Button("Gizle");
        closeIntel.getStyleClass().add("toolbar-btn");
        closeIntel.setStyle("-fx-padding: 2 8 2 8; -fx-font-size: 9.5px;");
        closeIntel.setOnAction(e -> {
            regionIntelCard.setVisible(false);
            regionIntelCard.setManaged(false);
        });
        regionIntelCard.getChildren().addAll(regionIntelTitle, regionIntelCoords, regionIntelNote, closeIntel);

        VBox rightCol = new VBox(10, frontStripBox, regionIntelCard);
        rightCol.setAlignment(Pos.TOP_RIGHT);
        rightCol.setPadding(new Insets(12, 14, 12, 12));
        rightCol.setPickOnBounds(false);
        hud.setRight(rightCol);

        // Bottom Suzerain-style briefing panel
        VBox briefing = new VBox(8);
        briefing.getStyleClass().add("briefing-panel");
        briefing.setPrefHeight(272);
        briefing.setMaxHeight(318);

        outcomeBanner = new VBox(2);
        outcomeBanner.getStyleClass().add("outcome-banner");
        outcomeBanner.setVisible(false);
        outcomeBanner.setManaged(false);
        outcomeTitle = new Label();
        outcomeTitle.getStyleClass().add("outcome-title");
        outcomeText = new Label();
        outcomeText.getStyleClass().add("outcome-text");
        outcomeText.setWrapText(true);
        outcomeBanner.getChildren().addAll(outcomeTitle, outcomeText);

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        heraldryCanvas = new HeraldryCanvas(44);
        VBox titleMetaBox = new VBox(2);
        HBox titleLine = new HBox(10);
        titleLine.setAlignment(Pos.BASELINE_LEFT);
        eventTitleLabel = new Label("Hazırlanıyor...");
        eventTitleLabel.getStyleClass().add("event-title");
        eventSpeakerLabel = new Label("");
        eventSpeakerLabel.getStyleClass().add("event-speaker");
        titleLine.getChildren().addAll(eventTitleLabel, eventSpeakerLabel);

        HBox metaLine = new HBox(8);
        metaLine.setAlignment(Pos.CENTER_LEFT);
        eventDateBadge = new Label("");
        eventDateBadge.getStyleClass().add("era-badge");
        eventDateBadge.setStyle("-fx-padding: 2 7 2 7; -fx-font-size: 10px;");
        eventDateBadge.setVisible(false);
        eventDateBadge.setManaged(false);
        eventGeoBadge = new Label("");
        eventGeoBadge.setStyle("-fx-text-fill: #9ecae1; -fx-font-size: 10.5px;");
        metaLine.getChildren().addAll(eventDateBadge, eventGeoBadge);

        titleMetaBox.getChildren().addAll(titleLine, metaLine);
        headerRow.getChildren().addAll(heraldryCanvas, titleMetaBox);

        eventTextLabel = new Label("");
        eventTextLabel.getStyleClass().add("event-text");
        eventTextLabel.setWrapText(true);
        eventScroll = new ScrollPane(eventTextLabel);
        eventScroll.setFitToWidth(true);
        eventScroll.setMaxHeight(92);
        eventScroll.setPrefHeight(78);

        choicesBox = new VBox(6);
        briefing.getChildren().addAll(outcomeBanner, headerRow, eventScroll, choicesBox);
        hud.setBottom(briefing);

        return hud;
    }

    private void syncAudioButtonText() {
        if (audioBtn != null) {
            audioBtn.setText(MuzikKutusu.isSesEtkin() ? "Ses: Açık" : "Ses: Kapalı");
        }
    }

    private void startChapter(String chapterId, SaveData save) {
        stopActiveGame();
        MuzikKutusu.herseyiSustur();
        activeChapterId = chapterId;
        activeHistory.clear();
        previousStats.clear();
        outcomeBanner.setVisible(false);
        outcomeBanner.setManaged(false);

        menuOverlay.setVisible(false);
        hudPane.setVisible(true);
        mapView.setIdleOrbit(false);

        FxGameUI fxUI = new FxGameUI(this);
        activeFxUI = fxUI;
        GameUI.setActive(fxUI);

        gameThread = new Thread(() -> {
            try {
                if ("ch3".equals(chapterId)) {
                    runChapter3Fx(fxUI, save);
                } else if ("ch5".equals(chapterId)) {
                    runChapter5Fx(fxUI, save);
                } else {
                    runScenarioFx(chapterId, fxUI, save);
                }
            } catch (FxGameUI.GameAbortedException ignored) {
                // Kullanıcı ana menüye döndü veya kapattı
            } catch (Throwable t) {
                t.printStackTrace();
                fxUI.showError("Beklenmeyen hata: " + t.getMessage());
            } finally {
                MuzikKutusu.herseyiSustur();
                GameUI.resetCli();
            }
        }, "vatan-game-engine");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    private void runScenarioFx(String chapterId, FxGameUI fxUI, SaveData save) {
        ScenarioDefinition def = ScenarioRegistry.load(chapterId);
        ScenarioState state = (save != null && save.getScenarioState() != null)
                ? save.getScenarioState().copy()
                : ScenarioState.baslat(def);
        int startIndex = save != null ? Math.max(0, Math.min(save.getCurrentQuestionIndex(), def.getEvents().size() - 1)) : 0;
        if (save != null && save.getKararGecmisi() != null) {
            activeHistory.addAll(save.getKararGecmisi());
        }

        EraTheme theme = EraTheme.fromId(def.getThemeId());
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(chapterId);
        ScenarioEngine engine = new ScenarioEngine(false);
        MuzikKutusu bgMusic = new MuzikKutusu();
        MuzikKutusu evMusic = new MuzikKutusu();
        String currentTrack = null;

        try {
            currentTrack = updateScenarioMusic(def, state, bgMusic, currentTrack);
            for (int i = startIndex; i < def.getEvents().size(); i++) {
                if (fxUI.isAborted() || state.isEnded()) {
                    break;
                }
                ScenarioEvent ev = def.getEvents().get(i);
                if (ev.getCondition() != null && !ev.getCondition().matches(state)) {
                    continue;
                }
                List<ScenarioChoice> available = engine.filterChoices(ev, state);
                if (available.isEmpty()) {
                    continue;
                }

                final int currentIdx = i;
                activeSaveAction = () -> saveScenarioSlot(def, state, currentIdx);
                activeCheatAction = () -> Platform.runLater(() -> showScenarioCheatModal(def, state));

                String focus = RegionFocusDetector.detect(ev.getTitle(), ev.getText(), ev.getFocusRegion(), profile);
                activeHistoricalDate = ev.getHistoricalDate() == null ? "" : ev.getHistoricalDate();
                activeHistoricalNote = ev.getHistoricalNote() == null ? "" : ev.getHistoricalNote();
                activeFocusRegionName = focus == null ? "" : focus;
                fxUI.pushHudSnapshot(buildScenarioSnapshot(def, state, i + 1, def.getEvents().size(), theme, profile, focus));

                if (ev.getAudio() != null && !ev.getAudio().isBlank()) {
                    evMusic.oynatOpsiyonel(ev.getAudio());
                }

                String[] choiceTexts = available.stream().map(ScenarioChoice::getText).toArray(String[]::new);
                fxUI.showEvent(ev.getTitle(), ev.getSpeaker(), ev.getText(), choiceTexts);
                int picked = fxUI.awaitChoice(1, available.size());
                evMusic.durdur();

                ScenarioChoice choice = available.get(picked - 1);
                engine.applyChoice(def, state, choice, true);
                activeHistory.add(new KararKaydi(i + 1, ev.getTitle(), picked, choice.getText(), state.getRoute()));

                String summary = buildChoiceDeltaSummary(def, choice);
                String outcomeBody = (choice.getResultText() == null ? "" : choice.getResultText())
                        + (summary.isBlank() ? "" : "\n" + summary);
                fxUI.showOutcome(choice.getResultTitle(), outcomeBody);
                fxUI.pushHudSnapshot(buildScenarioSnapshot(def, state, i + 1, def.getEvents().size(), theme, profile, focus));
                currentTrack = updateScenarioMusic(def, state, bgMusic, currentTrack);
            }

            ScenarioEnding ending = engine.resolveEnding(def, state);
            Platform.runLater(() -> showEndingModal(def.getTitle(), ending.getTitle(), ending.getRank(), ending.getText(), def.getClosingTribute(), ending.getTone()));
        } finally {
            evMusic.durdur();
            bgMusic.durdur();
        }
    }

    private void runChapter3Fx(FxGameUI fxUI, SaveData save) {
        List<Olay<IndikatorlerCh3>> events = Vatan.chapter3OlaylariniOlustur();
        IndikatorlerCh3 ind;
        int startIndex = 0;
        RastgeleOlaySecici secici = new RastgeleOlaySecici(Chapter3Events.Events.length);
        Random rnd = new Random();
        MuzikKutusu sarki = new MuzikKutusu();

        if (save != null && save.getCh3State() != null) {
            ind = save.getCh3State().toIndikatorler();
            startIndex = Math.max(0, Math.min(save.getCurrentQuestionIndex(), events.size() - 1));
            secici.setSonSecilenIndex(save.getLastRandomEventIndex());
            activeHistory.addAll(save.getKararGecmisi());
        } else {
            ind = new IndikatorlerCh3();
            captureSilently(() -> {
                Chapter3_01.baslangic(ind);
                ind.setOyunYolu("TARIHSEL");
            });
        }

        try {
            for (int i = startIndex; i < events.size(); i++) {
                if (fxUI.isAborted()) break;

                final int idx = i;
                activeSaveAction = () -> saveCh3Slot(ind, idx, secici.getSonSecilenIndex());
                activeCheatAction = () -> Platform.runLater(() -> showCh3CheatModal(ind));
                updateCh3Music(sarki, ind, i);

                Olay<IndikatorlerCh3> olay = events.get(i);
                String focus = RegionFocusDetector.detect(olay.getKisaBaslik(), olay.getMetin(), null, WarMapLayout.MapProfile.OTTOMAN_GRAND);
                activeHistoricalDate = "1912–1922 • Tur " + (i + 1) + "/65";
                activeHistoricalNote = "Chapter 3: Enver Paşa — Harbiye Nezareti orijinal tarihî olay dizisinden (v3.0-orijinal) aktarıldı.";
                activeFocusRegionName = focus == null ? "" : focus;
                fxUI.pushHudSnapshot(buildCh3Snapshot(ind, i + 1, events.size(), focus));

                String output = captureConsole(() -> olay.oynat(ind));
                if (!output.isBlank()) {
                    fxUI.showOutcome("Olay Sonucu (Tur " + (i + 1) + ")", output);
                }
                if (olay.getSonSecim() > 0 && i < events.size() - 1) {
                    activeHistory.add(new KararKaydi(i + 1, olay.getKisaBaslik(), olay.getSonSecim(), olay.getSonSecilenCevap(), ind.getOyunYolu()));
                }
                fxUI.pushHudSnapshot(buildCh3Snapshot(ind, i + 1, events.size(), focus));

                if (!ind.isOyunDevamEdiyor()) {
                    if (i >= 5 && i < events.size() - 1) {
                        String finalOut = captureConsole(() -> events.get(events.size() - 1).oynat(ind));
                        Platform.runLater(() -> showEndingModal("Chapter 3: Enver Paşa", "Bölüm Finali", ind.getOyunYolu(), finalOut, "Balkan, Cihan Harbi ve Türkistan şehitlerimize rahmetle.", "NEUTRAL"));
                    } else {
                        Platform.runLater(() -> showEndingModal("Chapter 3: Enver Paşa", "Erken Son", ind.getOyunYolu(), output, "Tarih yeni bir denemeyi bekliyor.", "BAD"));
                    }
                    return;
                }

                if (i < events.size() - 2 && rnd.nextInt(3) == 1) {
                    int rIdx = secici.siradakiIndex();
                    Chapter3Events ev = new Chapter3Events(rIdx);
                    String evOut = captureConsole(() -> ev.oynat(ind, rIdx));
                    if (!evOut.isBlank()) {
                        fxUI.showOutcome("Ani Gelişme", evOut);
                    }
                }
            }
            Platform.runLater(() -> showEndingModal("Chapter 3: Enver Paşa", "Kaderin Terazisi Tamamlandı", ind.getOyunYolu(),
                    "Enver Paşa'nın 65 olaylık tarihî yolculuğunu tamamladınız.", "Tüm şehitlerimizin ruhu şad olsun.", "GOOD"));
        } finally {
            sarki.durdur();
        }
    }

    private void runChapter5Fx(FxGameUI fxUI, SaveData save) {
        List<Olay<IndikatorlerCh5>> events = Vatan.chapter5OlaylariniOlustur();
        IndikatorlerCh5 ind;
        int startIndex = 0;
        RastgeleOlaySecici secici = new RastgeleOlaySecici(Chapter5Events.Events.length);
        Random rnd = new Random();
        MuzikKutusu sarki = new MuzikKutusu();

        if (save != null && save.getCh5State() != null) {
            ind = save.getCh5State().toIndikatorler();
            startIndex = Math.max(0, Math.min(save.getCurrentQuestionIndex(), events.size() - 1));
            secici.setSonSecilenIndex(save.getLastRandomEventIndex());
            activeHistory.addAll(save.getKararGecmisi());
        } else {
            ind = new IndikatorlerCh5();
            captureSilently(() -> Chapter5_01.baslangic(ind));
        }

        sarki.oynatOpsiyonel("music5.mp3", -14.0f);
        try {
            String lastOutput = "";
            for (int i = startIndex; i < events.size(); i++) {
                if (fxUI.isAborted()) break;
                final int idx = i;
                activeSaveAction = () -> saveCh5Slot(ind, idx, secici.getSonSecilenIndex());
                activeCheatAction = () -> Platform.runLater(() -> showCh5CheatModal(ind));

                Olay<IndikatorlerCh5> olay = events.get(i);
                String focus = RegionFocusDetector.detect(olay.getKisaBaslik(), olay.getMetin(), null, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
                activeHistoricalDate = "1993–1995 • Tur " + (i + 1) + "/17";
                activeHistoricalNote = "Chapter 5: Hakkari Dağ ve Komando Tugayı — gerçek SRTM uydu yükseklik haritası üzerinde orijinal olay akışı.";
                activeFocusRegionName = focus == null ? "" : focus;
                fxUI.pushHudSnapshot(buildCh5Snapshot(ind, i + 1, events.size(), focus));

                String output = captureConsole(() -> olay.oynat(ind));
                lastOutput = output;
                if (!output.isBlank()) {
                    fxUI.showOutcome("Harekat Raporu (Tur " + (i + 1) + ")", output);
                }
                if (olay.getSonSecim() > 0 && i < events.size() - 1) {
                    activeHistory.add(new KararKaydi(i + 1, olay.getKisaBaslik(), olay.getSonSecim(), olay.getSonSecilenCevap(), "HAKKARI"));
                }
                fxUI.pushHudSnapshot(buildCh5Snapshot(ind, i + 1, events.size(), focus));

                if (i < events.size() - 2 && rnd.nextInt(3) == 1 && ind.getPkkGucu() != 3) {
                    int rIdx = secici.siradakiIndex();
                    Chapter5Events ev = new Chapter5Events(rIdx);
                    String evOut = captureConsole(() -> ev.oynat(ind, rIdx));
                    if (!evOut.isBlank()) {
                        fxUI.showOutcome("Bölgeden Ani Haber", evOut);
                    }
                }
            }
            String finalText = lastOutput;
            Platform.runLater(() -> showEndingModal("Chapter 5: Osman Pamukoğlu", "Hakkari Operasyonu Tamamlandı", "Hakkari Dağ ve Komando Tugayı",
                    finalText.isBlank() ? "Tüm harekât kararlarınız tamamlandı." : finalText,
                    "Vatan için canını feda eden tüm şehitlerimizin ruhu şad, mekanı cennet olsun.", "GOOD"));
        } finally {
            sarki.durdur();
        }
    }

    private HudSnapshot buildScenarioSnapshot(ScenarioDefinition def, ScenarioState state, int turn, int total,
                                              EraTheme theme, WarMapLayout.MapProfile profile, String focus) {
        List<HudSnapshot.StatSnapshot> stats = new ArrayList<>();
        double crisis = 0.25;
        for (StatDefinition s : def.getStats()) {
            int val = state.getStat(s.getId());
            stats.add(new HudSnapshot.StatSnapshot(s.getId(), s.getLabel(), val, s.getMin(), s.getMax(), s.isInverted()));
            if (s.isInverted() && s.getMax() > s.getMin()) {
                crisis = (double) (val - s.getMin()) / (s.getMax() - s.getMin());
            }
        }
        Map<String, HudSnapshot.RegionSnapshot> regions = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : state.getRegions().entrySet()) {
            regions.put(e.getKey(), new HudSnapshot.RegionSnapshot(e.getKey(), e.getValue(), ScenarioState.MAX_REGION));
        }
        return new HudSnapshot(def.getId(), def.getTitle(), def.getEraLabel(), state.getRoute(), turn, total,
                theme, profile, focus, crisis, stats, regions);
    }

    private HudSnapshot buildCh3Snapshot(IndikatorlerCh3 ind, int turn, int total, String focus) {
        List<HudSnapshot.StatSnapshot> stats = List.of(
                new HudSnapshot.StatSnapshot("ordu", "Ordu", ind.getOrduGucu(), 0, 30, false),
                new HudSnapshot.StatSnapshot("ikmal", "İkmal", ind.getIkmalDurumu(), 0, 30, false),
                new HudSnapshot.StatSnapshot("moral", "Moral", ind.getAskerMorali(), 0, 30, false),
                new HudSnapshot.StatSnapshot("padisah", "Padişah", ind.getPadisahDestegi(), 0, 30, false),
                new HudSnapshot.StatSnapshot("halk", "Halk", ind.getHalkDestegi(), 0, 30, false),
                new HudSnapshot.StatSnapshot("subay", "Subay", ind.getSubayDestegi(), 0, 30, false),
                new HudSnapshot.StatSnapshot("savas", "Savaş Riski", ind.getSavasTehlikesi(), 0, 5, true)
        );
        Map<String, HudSnapshot.RegionSnapshot> regions = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : ind.getBolgeler().entrySet()) {
            regions.put(e.getKey(), new HudSnapshot.RegionSnapshot(e.getKey(), e.getValue(), 25));
        }
        return new HudSnapshot("ch3", "Chapter 3: Enver Paşa", "1912 – 1922 • Harbiye Nezareti",
                ind.getOyunYolu(), turn, total, EraTheme.ENVER_WAR, WarMapLayout.MapProfile.OTTOMAN_GRAND,
                focus, ind.getSavasTehlikesi() / 5.0, stats, regions);
    }

    private HudSnapshot buildCh5Snapshot(IndikatorlerCh5 ind, int turn, int total, String focus) {
        List<HudSnapshot.StatSnapshot> stats = List.of(
                new HudSnapshot.StatSnapshot("tsk", "TSK Gücü", ind.getTskGucu(), 0, 20, false),
                new HudSnapshot.StatSnapshot("moral", "Moral", ind.getAskerMorali(), 0, 20, false),
                new HudSnapshot.StatSnapshot("pkk", "PKK Gücü", ind.getPkkGucu(), 0, 20, true),
                new HudSnapshot.StatSnapshot("halk", "Halk", ind.getHalkDestegi(), 0, 20, false),
                new HudSnapshot.StatSnapshot("ankara", "Ankara", ind.getAnkaraDestegi(), 0, 25, false),
                new HudSnapshot.StatSnapshot("kurmay", "Kurmay", ind.getKurmayDestegi(), 0, 25, false),
                new HudSnapshot.StatSnapshot("hakimiyet", "Hakimiyet", ind.getBolgeHakimiyeti(), 0, 50, false)
        );
        int h = ind.getBolgeHakimiyeti();
        int p = ind.getPkkGucu();
        Map<String, HudSnapshot.RegionSnapshot> regions = new LinkedHashMap<>();
        regions.put("Hakkari", new HudSnapshot.RegionSnapshot("Hakkari", Math.min(25, 8 + h / 3), 25));
        regions.put("Cilo", new HudSnapshot.RegionSnapshot("Cilo", Math.max(0, Math.min(25, h / 2 - p / 4)), 25));
        regions.put("Ikiyaka", new HudSnapshot.RegionSnapshot("Ikiyaka", Math.max(0, Math.min(25, h / 2 - p / 3)), 25));
        regions.put("Balkaya", new HudSnapshot.RegionSnapshot("Balkaya", Math.max(0, Math.min(25, 22 - p)), 25));
        regions.put("Kato", new HudSnapshot.RegionSnapshot("Kato", Math.max(0, Math.min(25, h / 2)), 25));
        regions.put("Gabar", new HudSnapshot.RegionSnapshot("Gabar", Math.max(0, Math.min(25, 20 - p / 2)), 25));
        regions.put("KuzeyIrak", new HudSnapshot.RegionSnapshot("KuzeyIrak", Math.max(0, Math.min(25, 18 - p)), 25));
        return new HudSnapshot("ch5", "Chapter 5: Osman Pamukoğlu", "1993 – 1995 • Hakkari Tugayı",
                "HAKKARI", turn, total, EraTheme.HAKKARI_NIGHT, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                focus, p / 20.0, stats, regions);
    }

    // --- FxGameUI.Listener callbacks (always on FX Thread) ---
    @Override
    public void onHudSnapshot(HudSnapshot snapshot) {
        hudTitle.setText(snapshot.chapterTitle());
        hudSubtitle.setText(snapshot.eraLabel() + "  •  Tur " + snapshot.turn() + "/" + snapshot.totalTurns());
        eraBadge.setText(snapshot.route() == null ? "TARİHSEL" : snapshot.route());
        if (heraldryCanvas != null) {
            heraldryCanvas.draw(snapshot.chapterId(), snapshot.theme());
        }
        if (eventGeoBadge != null) {
            String regKey = snapshot.focusRegion() != null ? snapshot.focusRegion() : WarMapLayout.capitalFor(snapshot.chapterId());
            HistoricalGazetteer.GeoPlace p = HistoricalGazetteer.find(snapshot.mapProfile(), regKey);
            eventGeoBadge.setText(p != null ? p.displayName() + "  •  " + p.formattedCoords() : "");
        }
        if (eventDateBadge != null) {
            boolean hasDate = activeHistoricalDate != null && !activeHistoricalDate.isBlank();
            eventDateBadge.setText(activeHistoricalDate);
            eventDateBadge.setVisible(hasDate);
            eventDateBadge.setManaged(hasDate);
        }

        statsFlow.getChildren().clear();
        for (HudSnapshot.StatSnapshot s : snapshot.stats()) {
            VBox chip = new VBox(2);
            chip.getStyleClass().add("stat-chip");
            Label lbl = new Label(s.label());
            lbl.getStyleClass().add("stat-chip-label");

            Integer prev = previousStats.put(s.id(), s.value());
            String deltaTxt = "";
            if (prev != null && prev != s.value()) {
                int diff = s.value() - prev;
                deltaTxt = diff > 0 ? " (+" + diff + ")" : " (" + diff + ")";
            }
            Label val = new Label(s.value() + "/" + s.max() + deltaTxt);
            val.getStyleClass().add("stat-chip-value");
            Color barColor = s.ratio() >= 0.66 ? Color.web("#4ade80") : (s.ratio() >= 0.34 ? Color.web("#facc15") : Color.web("#f87171"));
            val.setTextFill(barColor);

            ProgressBar bar = new ProgressBar(s.ratio());
            bar.setPrefWidth(104);
            bar.setPrefHeight(5);
            String barHex = s.ratio() >= 0.66 ? "#22c55e" : (s.ratio() >= 0.34 ? "#eab308" : "#ef4444");
            bar.setStyle("-fx-accent: " + barHex + ";");

            chip.getChildren().addAll(lbl, val, bar);
            statsFlow.getChildren().add(chip);
        }

        frontStripBox.getChildren().clear();
        Label fh = new Label("CEPHE / BÖLGE");
        fh.setStyle("-fx-text-fill: #d4a843; -fx-font-size: 10px; -fx-font-weight: bold;");
        frontStripBox.getChildren().add(fh);
        for (HudSnapshot.RegionSnapshot r : snapshot.regions().values()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            Label rn = new Label(r.name());
            rn.setStyle("-fx-text-fill: #e7dcc4; -fx-font-size: 10.5px;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label rv = new Label(r.value() + "/" + r.max());
            rv.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: " +
                    (r.ratio() >= 0.66 ? "#4ade80" : (r.ratio() >= 0.34 ? "#facc15" : "#f87171")) + ";");
            row.getChildren().addAll(rn, sp, rv);
            row.setOnMouseClicked(e -> {
                UiSoundEffects.playSealClick();
                mapView.flyToRegion(r.name(), -600, -40);
                showRegionIntel(r.name());
            });
            row.setStyle("-fx-cursor: hand;");
            frontStripBox.getChildren().add(row);
        }

        mapView.applySnapshot(snapshot);
    }

    @Override
    public void onEvent(String title, String speaker, String text, String[] choices) {
        String resolvedTitle = (title == null || title.isBlank()) ? hudTitle.getText() : title;
        String resolvedSpeaker = speaker == null ? "" : speaker;
        String resolvedText = text == null ? "" : text;
        if (resolvedSpeaker.isBlank() && !resolvedText.isBlank()) {
            String[] parts = resolvedText.split("\\R", 2);
            if (parts.length == 2 && parts[0].trim().endsWith(":") && parts[0].trim().length() <= 48) {
                resolvedSpeaker = parts[0].trim().substring(0, parts[0].trim().length() - 1).trim();
                resolvedText = parts[1].trim();
            }
        }
        eventTitleLabel.setText(resolvedTitle);
        eventSpeakerLabel.setText(resolvedSpeaker);
        eventTextLabel.setText(resolvedText);
        eventScroll.setVvalue(0);

        choicesBox.getChildren().clear();
        for (int i = 0; i < choices.length; i++) {
            int choiceNum = i + 1;
            Button btn = new Button("[" + choiceNum + "]  " + choices[i]);
            btn.getStyleClass().add("choice-card");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setWrapText(true);
            btn.setOnAction(e -> submitChoice(choiceNum));
            choicesBox.getChildren().add(btn);
        }
    }

    @Override
    public void onChoiceRequested(int min, int max, CompletableFuture<Integer> future) {
        activeChoiceMin = min;
        activeChoiceMax = max;
        activeChoiceFuture = future;
    }

    @Override
    public void onContinueRequested(String prompt, CompletableFuture<Void> future) {
        activeContinueFuture = future;
        choicesBox.getChildren().clear();
        if (prompt != null && !prompt.isBlank()) {
            eventTextLabel.setText(eventTextLabel.getText() + "\n\n" + prompt);
        }
        Button contBtn = new Button("Devam Et (Enter)");
        contBtn.getStyleClass().add("continue-btn");
        contBtn.setOnAction(e -> {
            CompletableFuture<Void> f = activeContinueFuture;
            activeContinueFuture = null;
            if (f != null) f.complete(null);
        });
        choicesBox.getChildren().add(contBtn);
    }

    @Override
    public void onOutcome(String title, String text) {
        outcomeTitle.setText(title == null || title.isBlank() ? "Sonuç" : title);
        outcomeText.setText(text == null ? "" : text);
        outcomeBanner.setVisible(true);
        outcomeBanner.setManaged(true);
    }

    @Override
    public void onError(String message) {
        outcomeTitle.setText("Uyarı");
        outcomeText.setText(message);
        outcomeBanner.setVisible(true);
        outcomeBanner.setManaged(true);
    }

    private void submitChoice(int num) {
        CompletableFuture<Integer> f = activeChoiceFuture;
        if (f != null && !f.isDone()) {
            UiSoundEffects.playDecisionConfirm();
            activeChoiceFuture = null;
            f.complete(num);
        }
    }

    private void showRegionIntel(String regionName) {
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(activeChapterId);
        HistoricalGazetteer.GeoPlace place = HistoricalGazetteer.find(profile, regionName);
        if (place == null) {
            return;
        }
        regionIntelTitle.setText(place.displayName());
        regionIntelCoords.setText(place.formattedCoords());
        regionIntelNote.setText(place.historicalNote());
        regionIntelCard.setVisible(true);
        regionIntelCard.setManaged(true);
    }

    private void showArchiveModal() {
        VBox card = new VBox(10);
        Label h = new Label("Tarihî Arşiv (Codex)");
        h.getStyleClass().add("event-title");
        Label dateLbl = new Label(activeHistoricalDate.isBlank() ? "Tarihsel Kayıt" : activeHistoricalDate);
        dateLbl.getStyleClass().add("era-badge");
        Label noteLbl = new Label(activeHistoricalNote.isBlank()
                ? "Bu olay için ek arşiv notu bulunmuyor."
                : activeHistoricalNote);
        noteLbl.getStyleClass().add("event-text");
        noteLbl.setWrapText(true);

        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(activeChapterId);
        HistoricalGazetteer.GeoPlace place = HistoricalGazetteer.find(profile,
                activeFocusRegionName.isBlank() ? WarMapLayout.capitalFor(activeChapterId) : activeFocusRegionName);
        if (place != null) {
            Label geoHdr = new Label("Coğrafi Dijital İkiz — " + place.displayName());
            geoHdr.setStyle("-fx-text-fill: #f3d98f; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label geoMeta = new Label(place.formattedCoords() + "\n" + place.historicalNote());
            geoMeta.getStyleClass().add("event-text");
            geoMeta.setWrapText(true);
            card.getChildren().addAll(h, dateLbl, noteLbl, new Separator(), geoHdr, geoMeta);
        } else {
            card.getChildren().addAll(h, dateLbl, noteLbl);
        }
        Button close = new Button("Kapat");
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> closeModal());
        card.getChildren().add(close);
        showModal(card);
    }

    // --- Modals ---
    private void showModal(VBox card) {
        card.getStyleClass().add("modal-card");
        card.setMaxWidth(680);
        card.setMaxHeight(620);
        modalLayer.getChildren().setAll(card);
        modalLayer.setVisible(true);
    }

    private void closeModal() {
        modalLayer.setVisible(false);
        modalLayer.getChildren().clear();
    }

    private void showSaveSlotModal() {
        VBox card = new VBox(12);
        Label h = new Label("Oyunu Kaydet");
        h.getStyleClass().add("event-title");
        card.getChildren().add(h);
        for (String slot : SaveManager.DEFAULT_SLOTS) {
            Button b = new Button("Slot: " + slot);
            b.getStyleClass().add("choice-card");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> {
                activeSaveSlot = slot;
                if (activeSaveAction != null) activeSaveAction.run();
                closeModal();
            });
            card.getChildren().add(b);
        }
        Button cancel = new Button("Kapat");
        cancel.getStyleClass().add("toolbar-btn");
        cancel.setOnAction(e -> closeModal());
        card.getChildren().add(cancel);
        showModal(card);
    }

    private volatile String activeSaveSlot = "slot1";

    private void saveScenarioSlot(ScenarioDefinition def, ScenarioState state, int index) {
        SaveData data = new SaveData();
        data.setChapterId(def.getId());
        data.setChapterTitle(def.getTitle());
        data.setCurrentQuestionIndex(index);
        data.setKararGecmisi(new ArrayList<>(activeHistory));
        data.setScenarioState(state.copy());
        saveManager.kaydet(activeSaveSlot, data);
        Platform.runLater(() -> onOutcome("Kayıt Başarılı", "Oyun '" + activeSaveSlot + "' slotuna kaydedildi."));
    }

    private void saveCh3Slot(IndikatorlerCh3 ind, int index, int lastRandomIdx) {
        SaveData data = new SaveData();
        data.setChapterId("ch3");
        data.setChapterTitle("Chapter 3: Enver Paşa");
        data.setCurrentQuestionIndex(index);
        data.setLastRandomEventIndex(lastRandomIdx);
        data.setKararGecmisi(new ArrayList<>(activeHistory));
        data.setCh3State(SaveData.Ch3State.from(ind));
        saveManager.kaydet(activeSaveSlot, data);
        Platform.runLater(() -> onOutcome("Kayıt Başarılı", "Oyun '" + activeSaveSlot + "' slotuna kaydedildi."));
    }

    private void saveCh5Slot(IndikatorlerCh5 ind, int index, int lastRandomIdx) {
        SaveData data = new SaveData();
        data.setChapterId("ch5");
        data.setChapterTitle("Chapter 5: Osman Pamukoğlu");
        data.setCurrentQuestionIndex(index);
        data.setLastRandomEventIndex(lastRandomIdx);
        data.setKararGecmisi(new ArrayList<>(activeHistory));
        data.setCh5State(SaveData.Ch5State.from(ind));
        saveManager.kaydet(activeSaveSlot, data);
        Platform.runLater(() -> onOutcome("Kayıt Başarılı", "Oyun '" + activeSaveSlot + "' slotuna kaydedildi."));
    }

    private void showLoadModal() {
        VBox card = new VBox(12);
        Label h = new Label("Kayıtlı Oyunlar");
        h.getStyleClass().add("event-title");
        card.getChildren().add(h);

        List<SaveManager.SlotOzeti> slots = saveManager.slotlariListele();
        if (slots.isEmpty()) {
            Label empty = new Label("Henüz kayıtlı bir oyun bulunamadı (" + saveManager.getSaveDir() + ").");
            empty.getStyleClass().add("event-text");
            card.getChildren().add(empty);
        } else {
            for (SaveManager.SlotOzeti s : slots) {
                Button b = new Button(s.displayLine());
                b.getStyleClass().add("choice-card");
                b.setMaxWidth(Double.MAX_VALUE);
                b.setOnAction(e -> saveManager.yukle(s.slotAdi()).ifPresent(data -> {
                    closeModal();
                    startChapter(data.getChapterId(), data);
                }));
                card.getChildren().add(b);
            }
        }
        Button cancel = new Button("Kapat");
        cancel.getStyleClass().add("toolbar-btn");
        cancel.setOnAction(e -> closeModal());
        card.getChildren().add(cancel);
        showModal(card);
    }

    private void showHistoryModal() {
        VBox card = new VBox(10);
        Label h = new Label("Vekayiname — Karar Geçmişi");
        h.getStyleClass().add("event-title");
        VBox list = new VBox(6);
        synchronized (activeHistory) {
            if (activeHistory.isEmpty()) {
                Label empty = new Label("Henüz kaydedilmiş bir karar yok.");
                empty.getStyleClass().add("event-text");
                list.getChildren().add(empty);
            } else {
                for (KararKaydi k : activeHistory) {
                    Label item = new Label("• " + k.ozetSatiri());
                    item.getStyleClass().add("event-text");
                    item.setWrapText(true);
                    list.getChildren().add(item);
                }
            }
        }
        ScrollPane sp = new ScrollPane(list);
        sp.setFitToWidth(true);
        sp.setPrefHeight(360);
        Button close = new Button("Kapat");
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        card.getChildren().addAll(h, sp, close);
        showModal(card);
    }

    private void showScenarioCheatModal(ScenarioDefinition def, ScenarioState state) {
        VBox card = new VBox(10);
        Label h = new Label("Osman — Kader Konsolu");
        h.getStyleClass().add("event-title");
        card.getChildren().add(h);
        Map<String, Spinner<Integer>> spinners = new LinkedHashMap<>();
        for (StatDefinition s : def.getStats()) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            Label lbl = new Label(s.getLabel() + ":");
            lbl.getStyleClass().add("event-text");
            lbl.setPrefWidth(190);
            Spinner<Integer> sp = new Spinner<>(s.getMin(), s.getMax(), state.getStat(s.getId()));
            sp.setEditable(true);
            spinners.put(s.getId(), sp);
            row.getChildren().addAll(lbl, sp);
            card.getChildren().add(row);
        }
        HBox btns = new HBox(10);
        Button apply = new Button("Uygula");
        apply.getStyleClass().add("continue-btn");
        apply.setOnAction(e -> {
            for (StatDefinition s : def.getStats()) {
                state.setStat(s, spinners.get(s.getId()).getValue());
            }
            if (activeFxUI != null) {
                activeFxUI.pushHudSnapshot(buildScenarioSnapshot(def, state, 1, def.getEvents().size(),
                        EraTheme.fromId(def.getThemeId()), WarMapLayout.profileForChapter(def.getId()), null));
            }
            closeModal();
        });
        Button close = new Button("Kapat");
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        btns.getChildren().addAll(apply, close);
        card.getChildren().add(btns);
        showModal(card);
    }

    private void showCh3CheatModal(IndikatorlerCh3 ind) {
        VBox card = new VBox(10);
        Label h = new Label("Osman — Chapter 3 Kader Konsolu");
        h.getStyleClass().add("event-title");
        Spinner<Integer> ordu = new Spinner<>(0, 30, ind.getOrduGucu());
        Spinner<Integer> ikmal = new Spinner<>(0, 30, ind.getIkmalDurumu());
        Spinner<Integer> moral = new Spinner<>(0, 30, ind.getAskerMorali());
        Spinner<Integer> halk = new Spinner<>(0, 30, ind.getHalkDestegi());
        card.getChildren().addAll(h,
                labeledRow("Ordu Gücü (0-30):", ordu),
                labeledRow("İkmal Durumu (0-30):", ikmal),
                labeledRow("Asker Morali (0-30):", moral),
                labeledRow("Halk Desteği (0-30):", halk));
        HBox btns = new HBox(10);
        Button apply = new Button("Uygula");
        apply.getStyleClass().add("continue-btn");
        apply.setOnAction(e -> {
            ind.setSessizMod(true);
            ind.setOrduGucu(ordu.getValue());
            ind.setIkmalDurumu(ikmal.getValue());
            ind.setAskerMorali(moral.getValue());
            ind.setHalkDestegi(halk.getValue());
            ind.setSessizMod(false);
            if (activeFxUI != null) {
                activeFxUI.pushHudSnapshot(buildCh3Snapshot(ind, 1, 66, null));
            }
            closeModal();
        });
        Button close = new Button("Kapat");
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        btns.getChildren().addAll(apply, close);
        card.getChildren().add(btns);
        showModal(card);
    }

    private void showCh5CheatModal(IndikatorlerCh5 ind) {
        VBox card = new VBox(10);
        Label h = new Label("Osman — Chapter 5 OHAL Konsolu");
        h.getStyleClass().add("event-title");
        Spinner<Integer> tsk = new Spinner<>(0, 20, ind.getTskGucu());
        Spinner<Integer> pkk = new Spinner<>(0, 20, ind.getPkkGucu());
        Spinner<Integer> moral = new Spinner<>(0, 20, ind.getAskerMorali());
        Spinner<Integer> hak = new Spinner<>(0, 50, ind.getBolgeHakimiyeti());
        card.getChildren().addAll(h,
                labeledRow("TSK Gücü (0-20):", tsk),
                labeledRow("PKK Gücü (0-20):", pkk),
                labeledRow("Asker Morali (0-20):", moral),
                labeledRow("Bölge Hakimiyeti (0-50):", hak));
        HBox btns = new HBox(10);
        Button apply = new Button("Uygula");
        apply.getStyleClass().add("continue-btn");
        apply.setOnAction(e -> {
            captureSilently(() -> {
                ind.setTskGucu(tsk.getValue());
                ind.setPkkGucu(pkk.getValue());
                ind.setAskerMorali(moral.getValue());
                ind.setBolgeHakimiyeti(hak.getValue());
            });
            if (activeFxUI != null) {
                activeFxUI.pushHudSnapshot(buildCh5Snapshot(ind, 1, 18, null));
            }
            closeModal();
        });
        Button close = new Button("Kapat");
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        btns.getChildren().addAll(apply, close);
        card.getChildren().add(btns);
        showModal(card);
    }

    private HBox labeledRow(String text, Control control) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(text);
        lbl.getStyleClass().add("event-text");
        lbl.setPrefWidth(190);
        row.getChildren().addAll(lbl, control);
        return row;
    }

    private void showEndingModal(String chapterTitle, String endingTitle, String rank, String body, String tribute, String tone) {
        UiSoundEffects.playEndingChord(!"BAD".equalsIgnoreCase(tone));
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        Label ch = new Label(chapterTitle);
        ch.getStyleClass().add("era-badge");
        Label title = new Label(endingTitle);
        title.getStyleClass().add("event-title");
        title.setWrapText(true);
        title.setTextAlignment(TextAlignment.CENTER);
        if ("GOOD".equalsIgnoreCase(tone)) title.setTextFill(Color.web("#4ade80"));
        else if ("BAD".equalsIgnoreCase(tone)) title.setTextFill(Color.web("#f87171"));

        Label rankLbl = new Label("Tarihin Sıfatı: " + (rank == null ? "" : rank));
        rankLbl.setStyle("-fx-text-fill: #f3d98f; -fx-font-size: 13px; -fx-font-style: italic;");

        Label bodyLbl = new Label(body == null ? "" : body);
        bodyLbl.getStyleClass().add("event-text");
        bodyLbl.setWrapText(true);
        ScrollPane sp = new ScrollPane(bodyLbl);
        sp.setFitToWidth(true);
        sp.setPrefHeight(190);

        Label tribLbl = new Label(tribute == null ? "" : tribute);
        tribLbl.setStyle("-fx-text-fill: #c7b493; -fx-font-size: 11.5px; -fx-font-style: italic;");
        tribLbl.setWrapText(true);

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER);
        Button menuBtn = new Button("Ana Menüye Dön");
        menuBtn.getStyleClass().add("continue-btn");
        menuBtn.setOnAction(e -> {
            closeModal();
            returnToMainMenu();
        });
        Button histBtn = new Button("Vekayiname");
        histBtn.getStyleClass().add("toolbar-btn");
        histBtn.setOnAction(e -> showHistoryModal());
        row.getChildren().addAll(menuBtn, histBtn);

        card.getChildren().addAll(ch, title, rankLbl, sp, tribLbl, row);
        showModal(card);
    }

    private void showCreditsModal() {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        Label h = new Label("VATAN — YAPIM EKİBİ");
        h.getStyleClass().add("event-title");
        Label body = new Label(
                "Proje Yöneticisi, Baş Yazılımcı & Oyun Tasarımı\nYunus Emir Gemici\n\n" +
                        "Senaryo ve Kurgu\nEmir Yiğit Ünleyen  •  Kaan Öztürk\n\n" +
                        "Seslendirme Kadrosu\nYunus Emir Gemici  •  Emir Yiğit Ünleyen  •  Yahya Dayıoğlu\n" +
                        "Yunus Emre Mergen  •  Barış Eroğlu  •  Eren Dede  •  Kaan Öztürk\n\n" +
                        "Özel Teşekkürler\nEfsane Komutan Osman Pamukoğlu  •  Şanlı Türk Silahlı Kuvvetleri\n\n" +
                        "Orijinal AI öncesi sürüm 'orijinal-v3' dalında ve 'v3.0-orijinal' etiketinde korunmaktadır."
        );
        body.getStyleClass().add("event-text");
        body.setTextAlignment(TextAlignment.CENTER);
        body.setWrapText(true);
        Button close = new Button("Kapat");
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> closeModal());
        card.getChildren().addAll(h, body, close);
        showModal(card);
    }

    private void returnToMainMenu() {
        stopActiveGame();
        MuzikKutusu.herseyiSustur();
        hudPane.setVisible(false);
        menuOverlay.setVisible(true);
        mapView.setIdleOrbit(true);
        mapView.resetCamera();
        MuzikKutusu intro = new MuzikKutusu();
        intro.oynatOpsiyonel("secim.mp3", -12.0f);
    }

    private void stopActiveGame() {
        FxGameUI fx = activeFxUI;
        activeFxUI = null;
        if (fx != null) {
            fx.abort();
        }
        activeSaveAction = null;
        activeCheatAction = null;
        activeChoiceFuture = null;
        activeContinueFuture = null;
        Thread t = gameThread;
        gameThread = null;
        if (t != null && t.isAlive()) {
            t.interrupt();
        }
    }

    private String updateScenarioMusic(ScenarioDefinition def, ScenarioState state, MuzikKutusu music, String current) {
        String desired = def.getBackgroundMusic();
        if (def.getRouteMusic() != null && def.getRouteMusic().containsKey(state.getRoute())) {
            desired = def.getRouteMusic().get(state.getRoute());
        }
        if (desired == null || desired.isBlank() || Objects.equals(desired, current)) {
            return current;
        }
        music.oynatOpsiyonel(desired, -22.0f);
        return desired;
    }

    private void updateCh3Music(MuzikKutusu sarki, IndikatorlerCh3 ind, int idx) {
        String yeniYol = ind.getOyunYolu();
        String eskiYol = ind.getEskiOyunYolu();
        if (Objects.equals(yeniYol, eskiYol)) return;
        sarki.durdur();
        switch (yeniYol) {
            case "TARIHSEL" -> sarki.oynatOpsiyonel(idx < 48 ? "music3Tarihsel.mp3" : "music3TarihselSon.mp3", -26.0f);
            case "TURAN" -> sarki.oynatOpsiyonel("music3Turan.mp3", -26.0f);
            case "SERIAT" -> sarki.oynatOpsiyonel("music3Seriat.mp3", -26.0f);
            case "CUMHURIYET" -> sarki.oynatOpsiyonel("music3Cumhuriyet.mp3", -26.0f);
            case "PARCALANMA" -> sarki.oynatOpsiyonel("music3Parcalanma.mp3", -26.0f);
            case "KOMUNIST" -> sarki.oynatOpsiyonel("music3Komunist.mp3", -26.0f);
        }
        ind.setEskiOyunYolu(yeniYol);
    }

    private String buildChoiceDeltaSummary(ScenarioDefinition def, ScenarioChoice choice) {
        List<String> parts = new ArrayList<>();
        if (choice.getStatChanges() != null) {
            for (Map.Entry<String, Integer> e : choice.getStatChanges().entrySet()) {
                StatDefinition sd = def.findStat(e.getKey());
                if (sd != null && e.getValue() != 0) {
                    parts.add(sd.getLabel() + " " + (e.getValue() > 0 ? "+" : "") + e.getValue());
                }
            }
        }
        if (choice.getRegionChanges() != null) {
            for (Map.Entry<String, Integer> e : choice.getRegionChanges().entrySet()) {
                if (e.getValue() != 0) {
                    parts.add(e.getKey() + " " + (e.getValue() > 0 ? "+" : "") + e.getValue());
                }
            }
        }
        return parts.isEmpty() ? "" : "Etki: " + String.join("  •  ", parts);
    }

    private String captureConsole(Runnable action) {
        PrintStream old = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            action.run();
        } finally {
            System.setOut(old);
        }
        return FxGameUI.stripAnsi(baos.toString(StandardCharsets.UTF_8));
    }

    private void captureSilently(Runnable action) {
        PrintStream old = System.out;
        try {
            System.setOut(new PrintStream(java.io.OutputStream.nullOutputStream()));
            action.run();
        } finally {
            System.setOut(old);
        }
    }
}
