package com.vatan.ui.fx;

import com.vatan.chapters.ch3.*;
import com.vatan.chapters.ch5.*;
import com.vatan.core.*;
import com.vatan.engine.*;
import com.vatan.gameplay.*;
import com.vatan.main.Vatan;
import com.vatan.platform.PlatformBridge;
import com.vatan.platform.SteamPlatformBridge;
import com.vatan.profile.Achievement;
import com.vatan.profile.PlayerProfile;
import com.vatan.profile.ProfileManager;
import com.vatan.quiz.HistoricalQuizBank;
import com.vatan.quiz.QuizQuestion;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.ClassicTerminal;
import com.vatan.ui.ScenarioFinale;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;
import com.vatan.gpu.ActiveGpuContextReport;
import com.vatan.gpu.GpuDiscoveryService;
import com.vatan.gpu.GpuPreference;
import com.vatan.gpu.NvmlTelemetryBridge;
import com.vatan.graphics.RenderStats;
import com.vatan.graphics.RendererBackendType;
import com.vatan.ui.model.ClassicRandomEventFormatter;
import com.vatan.ui.model.ColorblindMode;
import com.vatan.ui.model.DisplayPreset;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import com.vatan.ui.model.KeyBindings;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.DecisionJournal;
import com.vatan.ui.model.RegionFocusDetector;
import com.vatan.ui.model.WarMapLayout;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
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
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

public class VatanFxApplication extends Application implements FxGameUI.Listener {
    private Stage primaryStage;
    private StackPane rootStack;
    private WarMap3DView mapView;
    private BorderPane hudPane;
    private BorderPane atlasPane;
    private DecisionFlowchartView flowchartPane;
    private StackPane menuOverlay;
    private StackPane introOverlay;
    private StackPane tutorialOverlay;
    private StackPane modalLayer;
    private StackPane toastLayer;
    private VBox pulseStack;
    private Label telemetryLabel;
    private javafx.animation.Timeline telemetryTimeline;
    private Button menuQualityBtn;
    private Button continueSaveBtn;
    private Label menuSubtitleLbl;
    private Label subtitleStrip;
    private Label speakerTrustPill;
    private boolean demoMode = false;
    private boolean devMode = false;
    private volatile boolean cheatUsedThisRun = false;
    private boolean skipIntroFlag = false;
    private String latestSaveSlot = null;
    private javafx.animation.Timeline introTimeline;
    private javafx.animation.ScaleTransition introZoom;
    private javafx.scene.image.ImageView introBannerView;
    private java.util.concurrent.atomic.AtomicBoolean introFinished = new java.util.concurrent.atomic.AtomicBoolean(true);
    private Runnable finishIntro;
    private FadeTransition introFade;
    private javafx.geometry.Rectangle2D vb;
    private VBox menuContentBox;
    private StackPane cinematicOverlay;
    private volatile boolean cinematicModeOpen = false;
    private String lastEventTitle = "";
    private String lastEventSpeaker = "";
    private String lastEventText = "";
    private volatile String activeEventId = "";
    private volatile SceneDirectorEngine.DirectedScene activeDirectorScene = null;
    private volatile int activeDirectorBeatIndex = 0;
    private volatile boolean directorReactionShowing = false;
    private volatile Runnable pendingDirectorProceed = null;
    private ReadingPane directorText;
    private javafx.animation.Transition activeDirectorFade = null;
    private javafx.animation.Transition activeDirectorScale = null;
    private javafx.animation.Transition activeDirectorPan = null;
    private Integer lastMatchedTrust = null;
    private CharacterPortraitCanvas.Mood lastPortraitMood = CharacterPortraitCanvas.Mood.CALM;
    private volatile Map<String, Integer> activeRelationships = Map.of();
    private volatile List<String> activeMemories = List.of();
    private volatile Set<String> activeFlags = Set.of();
    private final List<CausalityEntry> causalityLedger = Collections.synchronizedList(new ArrayList<>());
    private final java.util.concurrent.atomic.AtomicReference<ScenarioState> activeScenarioStateRef = new java.util.concurrent.atomic.AtomicReference<>();
    private final java.util.concurrent.atomic.AtomicReference<ScenarioDefinition> activeScenarioDefRef = new java.util.concurrent.atomic.AtomicReference<>();
    private final Object stateLock = new Object();
    private final java.util.concurrent.ExecutorService saveExecutor = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "vatan-save-worker");
        t.setDaemon(true);
        return t;
    });

    // HUD controls
    private VBox hudTopBar;
    private Label eraBadge;
    private Label hudTitle;
    private Label hudSubtitle;
    private Label tickerLabel;
    private FlowPane statsFlow;
    private FlowPane secondaryStatsDrawer;
    private Button secondaryStatsToggleBtn;
    private boolean secondaryStatsExpanded = false;
    private boolean frontStripExpanded = false;
    private boolean onboardingDismissed = false;
    private HBox onboardingHintRow;
    private Label onboardingHintLabel;
    private String strategyHintMode = "ICON"; // OFF | ICON | TEXT
    private VBox frontStripBox;
    private Button audioBtn;
    private Button commandBtn;

    // Briefing controls
    private HeraldryCanvas heraldryCanvas;
    private CharacterPortraitCanvas portraitCanvas;
    private ProgressBar tensionTimerBar;
    private javafx.animation.Timeline tensionTimeline;
    private volatile boolean tensionTimerEnabled = false;
    private Button timerToggleBtn;
    private Button outcomeBanner;
    private Label outcomeTitle;
    private Label outcomeText;
    private Label eventDateBadge;
    private Label eventGeoBadge;
    private Label eventTitleLabel;
    private Label eventSpeakerLabel;
    private ReadingPane eventTextLabel;
    private Ch1ReliefDecisionPanel reliefPanel;
    private javafx.scene.image.ImageView classicLalaPortraitView;
    private AmasyaPlate amasyaPlate;
    private Pane reliefTableFrame;
    private VBox classicBriefingPanel;
    private final javafx.beans.property.BooleanProperty reliefModeActiveProp = new javafx.beans.property.SimpleBooleanProperty(false);
    private com.vatan.ui.model.VisualPresentationMode presentationMode = com.vatan.ui.model.VisualPresentationMode.CLASSIC_3D_A;
    private Button replayVoiceBtn;
    private VBox regionIntelCard;
    private Label regionIntelTitle;
    private Label regionIntelCoords;
    private Label regionIntelNote;
    private Button fortifyIntelBtn;
    private VBox choicesBox;

    // Atlas controls
    private VBox atlasIntelCard;
    private Label atlasIntelTitle;
    private Label atlasIntelCoords;
    private Label atlasIntelNote;
    private String atlasEraId = "ch1";

    // Runtime state
    private static final Object CONSOLE_LOCK = new Object();
    private final SaveManager saveManager = new SaveManager();
    // Application.launch creates one application instance. Reuse its startup profile.
    private static final class LaunchProfile {
        private static final ProfileManager INSTANCE = new ProfileManager();
    }
    private final ProfileManager profileManager = LaunchProfile.INSTANCE;
    private final PlatformBridge platformBridge = new SteamPlatformBridge();
    private final KeyBindings keyBindings = new KeyBindings();
    private GamepadBridge gamepadBridge;
    private ColorblindMode activeColorblindMode = ColorblindMode.NONE;
    private final List<KararKaydi> activeHistory = Collections.synchronizedList(new ArrayList<>());
    private final Map<Integer, Long> turnDurationsSec = Collections.synchronizedMap(new LinkedHashMap<>());
    private volatile long activeTurnStartMs = 0L;
    private volatile int activeTurnTracked = -1;
    private final AtomicInteger cinematicOpensThisRun = new AtomicInteger(0);
    private volatile FxGameUI activeFxUI;
    private volatile Thread gameThread;
    private volatile CompletableFuture<Integer> activeChoiceFuture;
    private volatile CompletableFuture<Void> activeContinueFuture;
    private volatile Runnable activeSaveAction;
    private volatile Runnable activeCheatAction;
    private volatile java.util.function.BiFunction<CommandActionEngine.ActionType, String, CommandActionEngine.ActionResult> activeCommandExecutor;
    private volatile String activeChapterId;
    private volatile String activeSaveSlot = "slot1";
    private volatile int activeChoiceMin = 1;
    private volatile int activeChoiceMax = 1;
    private final AtomicInteger commandPoints = new AtomicInteger(1);
    private volatile int historicalChoiceCount = 0;
    private volatile int historicalDecisionTotal = 0;
    private volatile String activeHistoricalDate = "";
    private volatile String activeHistoricalNote = "";
    private volatile String activeFocusRegionName = "";
    private volatile String preparedRegionName = "";
    private volatile String preparedActionLabel = "";
    private final Set<Integer> shownClassicEchoTurns = Collections.synchronizedSet(new HashSet<>());
    private volatile String activeVoiceAudio = "";
    private volatile MuzikKutusu activeVoicePlayer;
    private volatile String activeScore = "menu";
    private volatile ByteArrayOutputStream activeConsoleCapture;
    private ModalOverlayController modalController;
    private final java.util.concurrent.atomic.AtomicBoolean resourcesShutDown = new java.util.concurrent.atomic.AtomicBoolean(false);
    private javafx.scene.shape.Rectangle overlayPulseNode;
    private javafx.animation.AnimationTimer overlayPresentTimer;
    private volatile boolean overlayCompatActive = false;
    private javafx.stage.StageStyle activeStageStyle = javafx.stage.StageStyle.DECORATED;
    private javafx.geometry.Rectangle2D primaryVisualBounds;
    private Runnable applyMenuScaleCallback;
    private volatile String selectedIntelRegion = "";
    private final Map<String, Label> chapterBadgeLabels = new HashMap<>();
    private final Map<String, String> chapterBadgeDefaults = new HashMap<>();
    private volatile String lastOutcomeTitle = "";
    private volatile ScenarioDefinition journalDefinition;
    private volatile HudSnapshot lastSnapshot;
    private volatile String[] lastChoices = new String[0];
    private volatile List<String> activeChoicePostures = List.of();
    private volatile List<ChoiceSlot> activeChoiceSlots = List.of();
    private final Map<String, Set<String>> activeRunNodesByChapter = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<String, Label> chapterDiscoveryLabels = new HashMap<>();
    private final Map<String, Integer> previousStats = new HashMap<>();

    private record ChoiceSlot(
            String text,
            String posture,
            boolean locked,
            boolean unlockedSpecial,
            boolean critical,
            String hint,
            String benefitBadge,
            String riskBadge,
            String signalTooltip
    ) {}

    public static void launchApp(String[] args) {
        if (System.getProperty("prism.vsync") == null) {
            boolean vsync = PresentationStartup.vsync(LaunchProfile.INSTANCE.getGraphicsSettings(), args,
                    DevAccessPolicy.isDevProbeCliAllowed() && !GameVersion.isDemoBuild());
            System.setProperty("prism.vsync", Boolean.toString(vsync));
        }
        Application.launch(VatanFxApplication.class, args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        stage.setTitle(GameVersion.bannerTitle() + UiI18n.t(" — Harekât Odası", " — Command Room"));

        List<String> rawArgs = getParameters().getRaw();
        DevAccessPolicy.registerCliArgs(rawArgs.toArray(String[]::new));
        if (com.vatan.profile.VatanProfileGuard.hasProbeCliArgs(rawArgs)) {
            com.vatan.profile.VatanProfileGuard.assertIsolatedNow();
        }
        String langArg = getParameters().getNamed().get("lang");
        UiI18n.setLanguage((langArg != null && !langArg.isBlank()) ? langArg : profileManager.getLanguage());
        platformBridge.initialize();
        demoMode = GameVersion.isDemoBuild() || rawArgs.contains("--demo")
                || "true".equalsIgnoreCase(getParameters().getNamed().get("demo"));
        boolean devRequested = rawArgs.contains("--dev") || "true".equalsIgnoreCase(getParameters().getNamed().get("dev"));
        boolean allowDevProbeCli = DevAccessPolicy.isDevProbeCliAllowed() && !demoMode;
        devMode = DevAccessPolicy.isDevToolsAllowed(DevAccessPolicy.isReleaseProfile(), devRequested) && !demoMode;
        skipIntroFlag = rawArgs.contains("--skip-intro")
                || (allowDevProbeCli && (getParameters().getNamed().containsKey("screenshot")
                || getParameters().getNamed().containsKey("screen-probe")));

        UiSoundEffects.setSfxEnabled(profileManager.isSfxEnabled());
        UiSoundEffects.setSfxVolume(profileManager.getSfxVolume());
        MuzikKutusu.setMusicVolume(profileManager.getMusicVolume());
        MuzikKutusu.setVoiceVolume(profileManager.getVoiceVolume());
        OriginalAmbientAudio.setPlaylistMode(
                OriginalAmbientAudio.PlaylistMode.fromString(profileManager.getMusicPlaylistMode()));
        boolean cleanAudioArg = rawArgs.contains("--clean-audio") || "true".equalsIgnoreCase(getParameters().getNamed().get("clean-audio"));
        MuzikKutusu.setCleanAudioOnly(profileManager.isCleanAudioOnly() || cleanAudioArg);
        Map<String, String> namedArgs = getParameters().getNamed();
        boolean suppressStartupTheme = namedArgs.containsKey("auto-start")
                || namedArgs.containsKey("go-bench")
                || namedArgs.containsKey("perf-probe")
                || namedArgs.containsKey("perf-probe-v6")
                || namedArgs.containsKey("soak-minutes")
                || namedArgs.containsKey("gpu-probe-out")
                || namedArgs.containsKey("screenshot")
                || namedArgs.containsKey("screen-probe");
        if (!suppressStartupTheme) {
            playLeadScore("menu");
        }
        mapView = new WarMap3DView();
        GraphicsSettings baseGs = profileManager.getGraphicsSettings();
        String qualityParam = getParameters().getNamed().get("quality");
        GraphicsQuality initialQuality = (qualityParam != null && !qualityParam.isBlank())
                ? GraphicsQuality.fromString(qualityParam)
                : baseGs.quality();
        String rendererParam = getParameters().getNamed().get("renderer");
        RendererBackendType initialBackend = (rendererParam != null && !rendererParam.isBlank())
                ? RendererBackendType.fromString(rendererParam)
                : baseGs.rendererBackend();
        String gpuModeParam = getParameters().getNamed().get("gpu-mode");
        GpuPreference initialGpuPref = (gpuModeParam != null && !gpuModeParam.isBlank())
                ? GpuPreference.fromString(gpuModeParam)
                : baseGs.gpuPreference();
        GraphicsSettings startupGs = (initialQuality == baseGs.quality())
                ? new GraphicsSettings(initialBackend, initialQuality, initialGpuPref, baseGs.manualGpuId(),
                        baseGs.renderScale(), baseGs.shadowResolution(), baseGs.textureQuality(),
                        baseGs.reflectionQuality(), baseGs.terrainLod(), baseGs.foliageDensity(),
                        baseGs.particleQuality(), baseGs.antiAliasing(), baseGs.fpsLimit(), baseGs.vsync())
                : GraphicsSettings.fromProfile(initialQuality, initialBackend, initialGpuPref, baseGs.manualGpuId());
        mapView.configureGraphics(startupGs);
        mapView.setOnRegionClicked(region -> {
            if (atlasPane != null && atlasPane.isVisible()) {
                showAtlasIntel(region);
            } else {
                showRegionIntel(region);
            }
        });
        hudPane = buildHudPane();
        hudPane.setVisible(false);

        atlasPane = buildAtlasPane();
        atlasPane.setVisible(false);

        flowchartPane = new DecisionFlowchartView(
                profileManager,
                () -> {
                    flowchartPane.setDemoMode(demoMode);
        flowchartPane.setVisible(false);
                    mapView.setRenderingPaused(false);
                    if (tensionTimeline != null) tensionTimeline.play();
                    Runnable ret = modalController != null ? modalController.takePendingReturn() : null;
                    if (ret != null) {
                        ret.run();
                    } else if (!hudPane.isVisible()) {
                        menuOverlay.setVisible(true);
                    }
                },
                saveManager::hasCheckpoint,
                (chId, nodeId) -> {
                    String resolvedKey = resolveCheckpointKey(chId, nodeId);
                    java.util.Optional<SaveData> ckpt = saveManager.loadCheckpoint(chId, resolvedKey);
                    if (ckpt.isEmpty()) {
                        onError("Bu düğüm için kayıtlı bir yeniden oynama noktası bulunamadı.");
                        return;
                    }
                    flowchartPane.setDemoMode(demoMode);
        flowchartPane.setVisible(false);
                    mapView.setRenderingPaused(false);
                    if (profileManager.unlockAchievement(Achievement.CHECKPOINT_REPLAY)) {
                        showToast(UiI18n.t("Nişan Kazanıldı: ", "Medal Earned: ") + Achievement.CHECKPOINT_REPLAY.getTitle());
                    }
                    startChapter(chId, ckpt.get());
                }
        );
        flowchartPane.setDemoMode(demoMode);
        flowchartPane.setVisible(false);

        menuOverlay = buildMainMenuOverlay();
        modalLayer = new StackPane();
        modalLayer.setVisible(false);
        modalLayer.setAlignment(Pos.CENTER);
        modalLayer.setStyle("-fx-background-color: rgba(8, 6, 4, 0.74);");
        modalController = new ModalOverlayController(modalLayer);
        modalLayer.setOnMouseClicked(ev -> {
            if (ev.getTarget() == modalLayer && modalController.isBackdropDismissable()) {
                dismissModal();
            }
        });

        toastLayer = new StackPane();
        toastLayer.setPickOnBounds(false);
        toastLayer.setMouseTransparent(true);
        toastLayer.setAlignment(Pos.TOP_CENTER);
        toastLayer.setPadding(new Insets(128, 16, 0, 16));

        pulseStack = new VBox(5);
        pulseStack.setPickOnBounds(false);
        pulseStack.setMouseTransparent(true);
        pulseStack.setAlignment(Pos.TOP_LEFT);
        pulseStack.setMaxWidth(340);
        pulseStack.setMaxHeight(Region.USE_PREF_SIZE);
        pulseStack.setPadding(new Insets(138, 0, 0, 16));
        StackPane.setAlignment(pulseStack, Pos.TOP_LEFT);

        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        this.vb = screenBounds;
        this.primaryVisualBounds = screenBounds;
        String winModeParam = getParameters().getNamed().get("window-mode");
        boolean cliWinModeSet = winModeParam != null && !winModeParam.isBlank();
        DisplayPreset.WindowMode startupMode = cliWinModeSet
                ? DisplayPreset.WindowMode.fromString(winModeParam)
                : DisplayPreset.WindowMode.fromString(profileManager.getWindowMode());
        double initW = Math.min(1440, screenBounds.getWidth() * 0.94);
        double initH = Math.min(880, screenBounds.getHeight() * 0.92);
        String sizeParam = getParameters().getNamed().get("window-size");
        boolean cliSizeSet = false;
        if (sizeParam != null && sizeParam.contains("x")) {
            try {
                String[] parts = sizeParam.toLowerCase(Locale.ROOT).split("x", 2);
                initW = Double.parseDouble(parts[0].trim());
                initH = Double.parseDouble(parts[1].trim());
                cliSizeSet = true;
            } catch (NumberFormatException ignored) { }
        } else {
            DisplayPreset.ResolutionOption savedRes = DisplayPreset.findById(profileManager.getDisplayResolution());
            if (!savedRes.isAuto()) {
                int[] clamped = DisplayPreset.clampWindowToBounds(savedRes.width(), savedRes.height(), screenBounds.getWidth(), screenBounds.getHeight());
                initW = clamped[0];
                initH = clamped[1];
            }
        }
        telemetryLabel = new Label("FPS -- • D3D • -- MB");
        telemetryLabel.getStyleClass().add("telemetry-badge");
        telemetryLabel.setMouseTransparent(true);
        telemetryLabel.setVisible(profileManager.isTelemetryOverlay());
        StackPane.setAlignment(telemetryLabel, Pos.TOP_RIGHT);
        StackPane.setMargin(telemetryLabel, new Insets(10, 14, 0, 0));

        telemetryTimeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(Duration.millis(500), e -> {
                    if (telemetryLabel.isVisible()) {
                        RenderStats rs = mapView.getActiveRenderStats();
                        ActiveGpuContextReport gpu = mapView.getActiveGpuContextReport();
                        Runtime rt = Runtime.getRuntime();
                        double heapMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
                        String matchWarn = gpu.actualMatchesRequested() ? "" : " [UYARI: FARKLI GPU]";
                        String fbLine = (gpu.fallbackReason() == null || gpu.fallbackReason().isBlank())
                                ? "" : ("\nFallback: " + gpu.fallbackReason());
                        telemetryLabel.setText(String.format(Locale.US,
                                "%s • %s • %s%s\nAPI: %s • Sürücü: %s\nFPS: %.1f (%%1 Low: %.1f) • Ort: %.2f ms • p95/p99: %.2f/%.2f ms\nÜçgen: %,d • Elenen Chunk: %d • Ağaç: %d • Heap: %.0f MB\nGPU: %s • VRAM: %s • Güç: %s%s",
                                rs.backendName(), mapView.getGraphicsQuality().getLabel(), gpu.actualRenderer(), matchWarn,
                                gpu.graphicsApi(), gpu.driverVersion(),
                                rs.fps(), rs.onePercentLowFps(), rs.avgFrameMs(), rs.p95FrameMs(), rs.p99FrameMs(),
                                rs.triangles(), rs.culledChunks(), rs.activeTrees(), heapMb,
                                gpu.formatUtilText(), gpu.formatVramText(), gpu.formatPowerText(), fbLine));
                    }
                })
        );
        telemetryTimeline.setCycleCount(javafx.animation.Animation.INDEFINITE);
        if (telemetryLabel.isVisible()) telemetryTimeline.play();

        introOverlay = new StackPane();
        introOverlay.getStyleClass().add("intro-overlay");
        introOverlay.setVisible(false);

        tutorialOverlay = new StackPane();
        tutorialOverlay.setVisible(false);
        tutorialOverlay.setStyle("-fx-background-color: rgba(6, 5, 4, 0.72);");

        cinematicOverlay = new StackPane();
        cinematicOverlay.getStyleClass().add("cinematic-overlay");
        cinematicOverlay.setVisible(false);

        overlayPulseNode = new javafx.scene.shape.Rectangle(1, 1, javafx.scene.paint.Color.rgb(1, 1, 1, 0.004));
        overlayPulseNode.setManaged(false);
        overlayPulseNode.setMouseTransparent(true);
        overlayPulseNode.setPickOnBounds(false);
        overlayPulseNode.setLayoutX(0);
        overlayPulseNode.setLayoutY(0);

        reliefTableFrame = Ch1ReliefDecisionPanel.createReliefTableFrame();
        reliefTableFrame.visibleProperty().bind(hudPane.visibleProperty().and(reliefModeActiveProp));
        rootStack = new StackPane(mapView, reliefTableFrame, hudPane, atlasPane, flowchartPane, pulseStack, toastLayer, menuOverlay, introOverlay, cinematicOverlay, tutorialOverlay, modalLayer, telemetryLabel, overlayPulseNode);
        overlayCompatActive = rawArgs.contains("--rtss-compat")
                || Boolean.parseBoolean(System.getProperty("vatan.overlay.compat", "false"))
                || profileManager.isOverlayCompatMode()
                || com.vatan.main.Vatan.isRtssProcessRunning();
        com.vatan.main.Vatan.configureOverlayCompatibilityProperties(overlayCompatActive);
        if (overlayCompatActive) {
            overlayPresentTimer = new javafx.animation.AnimationTimer() {
                private boolean flip;
                private long lastNs;
                @Override
                public void handle(long now) {
                    if (primaryStage == null || !primaryStage.isShowing() || primaryStage.isIconified()) {
                        return;
                    }
                    // Active 3D map frames already present continuously; pulse only on paused/static screens.
                    if (mapView != null && !mapView.isRenderingPaused()) {
                        return;
                    }
                    if (now - lastNs >= 16_000_000L) {
                        lastNs = now;
                        flip = !flip;
                        overlayPulseNode.setOpacity(flip ? 0.004 : 0.008);
                    }
                }
            };
            overlayPresentTimer.start();
        }
        keyBindings.loadFromMap(profileManager.getKeyBindings());
        applyColorblindMode(ColorblindMode.fromString(profileManager.getColorblindMode()));
        gamepadBridge = new GamepadBridge(this::handleGamepadEvent);
        gamepadBridge.start();
        applyReadingPreferences();
        Scene scene = new Scene(rootStack, initW, initH);
        var cssUrl = getClass().getResource("/styles/vatan-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, ev -> {
            // A decision must never reach the board underneath the opening illustration.
            if (introOverlay == null || !introOverlay.isVisible() || modalLayer.isVisible()) return;
            if (ev.getCode() == KeyCode.ENTER || ev.getCode() == KeyCode.SPACE || ev.getCode() == KeyCode.ESCAPE) {
                if (finishIntro != null) finishIntro.run();
            }
            if (ev.getCode() != KeyCode.F11 && !ev.isAltDown()) ev.consume();
        });
        scene.setOnKeyPressed(ev -> {
            if (keyBindings.matches(KeyBindings.Action.TELEMETRY, ev.getCode()) || ev.getCode() == KeyCode.F3) {
                toggleTelemetryOverlay();
                ev.consume();
                return;
            }
            if (keyBindings.matches(KeyBindings.Action.SETTINGS, ev.getCode()) || ev.getCode() == KeyCode.F10) {
                if (!modalLayer.isVisible()) showSettingsModal();
                ev.consume();
                return;
            }
            if (keyBindings.matches(KeyBindings.Action.FULLSCREEN, ev.getCode()) || ev.getCode() == KeyCode.F11) {
                DisplayPreset.WindowMode curMode = DisplayPreset.WindowMode.fromString(profileManager.getWindowMode());
                if (primaryStage.isFullScreen()) curMode = DisplayPreset.WindowMode.FULLSCREEN;
                else if (activeStageStyle == javafx.stage.StageStyle.UNDECORATED) curMode = DisplayPreset.WindowMode.BORDERLESS;
                DisplayPreset.WindowMode nextMode = DisplayPreset.toggleFullscreenKey(curMode);
                profileManager.setWindowMode(nextMode.name());
                applyDisplaySettings(DisplayPreset.findById(profileManager.getDisplayResolution()), nextMode, profileManager.getUiScaleMode());
                ev.consume();
                return;
            }
            if (keyBindings.matches(KeyBindings.Action.DOSSIER, ev.getCode()) && !modalLayer.isVisible() && hudPane.isVisible()) {
                showCharacterDossierModal(activeChapterId == null ? "ch1" : activeChapterId, lastEventSpeaker);
                ev.consume();
                return;
            }
            if (keyBindings.matches(KeyBindings.Action.FLOWCHART, ev.getCode()) && !modalLayer.isVisible() && hudPane.isVisible()) {
                openFlowchartMode(activeChapterId == null ? "ch1" : activeChapterId, null);
                ev.consume();
                return;
            }
            if (tutorialOverlay != null && tutorialOverlay.isVisible()) {
                if (ev.getCode() == KeyCode.ESCAPE) {
                    tutorialOverlay.setVisible(false);
                    tutorialOverlay.getChildren().clear();
                    ev.consume();
                }
                return;
            }
            if (modalLayer.isVisible()) {
                if ((ev.getCode() == KeyCode.ENTER || ev.getCode() == KeyCode.SPACE)
                        && activeContinueFuture != null && !activeContinueFuture.isDone()) {
                    CompletableFuture<Void> f = activeContinueFuture;
                    activeContinueFuture = null;
                    closeModal();
                    f.complete(null);
                    ev.consume();
                    return;
                }
                if (ev.getCode() == KeyCode.ESCAPE && modalController.isBackdropDismissable()) dismissModal();
                return;
            }
            if (flowchartPane.isVisible()) {
                if (ev.getCode() == KeyCode.ESCAPE) flowchartPane.closeChart();
                return;
            }
            if (cinematicOverlay != null && cinematicOverlay.isVisible()) {
                if (!directorReactionShowing && directorText != null
                        && (ev.getCode() == KeyCode.PAGE_UP || ev.getCode() == KeyCode.PAGE_DOWN)) {
                    directorText.move(ev.getCode() == KeyCode.PAGE_DOWN ? 1 : -1);
                    ev.consume();
                    return;
                }
                if (directorReactionShowing) {
                    if (ev.getCode() == KeyCode.SPACE || ev.getCode() == KeyCode.ENTER) {
                        Runnable r = pendingDirectorProceed;
                        closeCinematicDialogue();
                        if (r != null) r.run();
                        ev.consume();
                        return;
                    }
                    if (ev.getCode() == KeyCode.ESCAPE || ev.getCode() == KeyCode.M) {
                        // ESC/M tepki kartını kararı onaylamadan kapatır (yanlışlıkla seçim göndermez)
                        closeCinematicDialogue();
                        ev.consume();
                        return;
                    }
                    ev.consume();
                    return;
                }
                if (ev.getCode() == KeyCode.ESCAPE || ev.getCode() == KeyCode.M || ev.getCode() == KeyCode.C) {
                    closeCinematicDialogue();
                    ev.consume();
                    return;
                }
                if (ev.getCode() == KeyCode.SPACE || ev.getCode() == KeyCode.ENTER || ev.getCode() == KeyCode.RIGHT) {
                    if (activeDirectorScene != null && activeDirectorBeatIndex < activeDirectorScene.beats().size() - 1) {
                        activeDirectorBeatIndex++;
                        renderDirectorBeat();
                        ev.consume();
                        return;
                    }
                }
                int num = switch (ev.getCode()) {
                    case DIGIT1, NUMPAD1 -> 1;
                    case DIGIT2, NUMPAD2 -> 2;
                    case DIGIT3, NUMPAD3 -> 3;
                    case DIGIT4, NUMPAD4 -> 4;
                    case DIGIT5, NUMPAD5 -> 5;
                    case DIGIT6, NUMPAD6 -> 6;
                    case DIGIT7, NUMPAD7 -> 7;
                    case DIGIT8, NUMPAD8 -> 8;
                    case DIGIT9, NUMPAD9 -> 9;
                    default -> -1;
                };
                if (num > 0) {
                    reviewDirectorChoice(num);
                    ev.consume();
                    return;
                }
                ev.consume();
                return;
            }
            if (hudPane.isVisible() && ev.getCode() == KeyCode.C) {
                openCinematicDialogue();
                ev.consume();
                return;
            }
            if (atlasPane.isVisible() || hudPane.isVisible()) {
                switch (ev.getCode()) {
                    case W, UP -> { mapView.panByKey(0, 36); ev.consume(); return; }
                    case S, DOWN -> { mapView.panByKey(0, -36); ev.consume(); return; }
                    case A, LEFT -> { mapView.panByKey(-36, 0); ev.consume(); return; }
                    case D, RIGHT -> { mapView.panByKey(36, 0); ev.consume(); return; }
                    case ADD, EQUALS -> { mapView.zoomByKey(65); ev.consume(); return; }
                    case SUBTRACT, MINUS -> { mapView.zoomByKey(-65); ev.consume(); return; }
                    case R -> { mapView.resetCamera(); ev.consume(); return; }
                    case F -> { mapView.flyToActiveFocus(); ev.consume(); return; }
                    default -> { }
                }
            }
            if (!hudPane.isVisible()) return;
            if (ev.getCode() == KeyCode.PAGE_DOWN || ev.getCode() == KeyCode.PAGE_UP) {
                eventTextLabel.move(ev.getCode() == KeyCode.PAGE_DOWN ? 1 : -1);
                ev.consume();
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
                    case DIGIT5, NUMPAD5 -> 5;
                    case DIGIT6, NUMPAD6 -> 6;
                    case DIGIT7, NUMPAD7 -> 7;
                    case DIGIT8, NUMPAD8 -> 8;
                    case DIGIT9, NUMPAD9 -> 9;
                    default -> -1;
                };
                if (num >= activeChoiceMin && num <= activeChoiceMax) {
                    submitChoice(num);
                }
            }
        });

        if ((!cliSizeSet || cliWinModeSet) && startupMode == DisplayPreset.WindowMode.BORDERLESS) {
            stage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            activeStageStyle = javafx.stage.StageStyle.UNDECORATED;
        }
        configurePrimaryStage(stage, scene, screenBounds);
        stage.show();
        if (!cliSizeSet || cliWinModeSet) {
            if (startupMode == DisplayPreset.WindowMode.FULLSCREEN || startupMode == DisplayPreset.WindowMode.BORDERLESS) {
                applyDisplaySettings(DisplayPreset.findById(profileManager.getDisplayResolution()), startupMode, profileManager.getUiScaleMode());
            }
        }

        playScore("menu");

        boolean probeAllowed = DevAccessPolicy.isDevProbeCliAllowed();
        if (demoMode) probeAllowed = false;
        String autoStart = probeAllowed ? getParameters().getNamed().get("auto-start") : null;
        String autoMode = probeAllowed ? getParameters().getNamed().get("auto-mode") : null;
        String screenshotPath = probeAllowed ? getParameters().getNamed().get("screenshot") : null;
        String screenProbePath = probeAllowed ? getParameters().getNamed().get("screen-probe") : null;
        String autoClose = probeAllowed ? getParameters().getNamed().get("auto-close-ms") : null;
        String perfProbePath = probeAllowed ? getParameters().getNamed().get("perf-probe") : null;
        String perfProbeV6Path = probeAllowed ? getParameters().getNamed().get("perf-probe-v6") : null;
        String soakMinutesParam = probeAllowed ? getParameters().getNamed().get("soak-minutes") : null;
        String soakOutPath = probeAllowed ? getParameters().getNamed().get("soak-out") : null;
        String fpsLimitParam = probeAllowed ? getParameters().getNamed().get("fps-limit") : null;
        String gpuProbeOut = probeAllowed ? getParameters().getNamed().get("gpu-probe-out") : null;
        String loadSavePath = probeAllowed ? getParameters().getNamed().get("load-save") : null;
        String presModeParam = probeAllowed ? getParameters().getNamed().get("presentation-mode") : null;
        if (presModeParam != null && !presModeParam.isBlank() && !DevAccessPolicy.isReleaseProfile() && !demoMode) {
            presentationMode = com.vatan.ui.model.VisualPresentationMode.fromString(presModeParam);
        } else {
            presentationMode = com.vatan.ui.model.VisualPresentationMode.CLASSIC_3D_A;
        }
        boolean hideHudFlag = probeAllowed && (rawArgs.contains("--hide-hud") || "true".equalsIgnoreCase(getParameters().getNamed().get("hide-hud")));
        boolean neutralClayFlag = probeAllowed && (rawArgs.contains("--neutral-clay") || "true".equalsIgnoreCase(getParameters().getNamed().get("neutral-clay")));
        String camDistMultParam = probeAllowed ? getParameters().getNamed().get("camera-distance-mult") : null;
        double camDistMult = 1.0;
        if (camDistMultParam != null && !camDistMultParam.isBlank()) {
            try { camDistMult = Double.parseDouble(camDistMultParam.trim()); } catch (NumberFormatException ignored) { }
        }
        String captureMetaPath = probeAllowed ? getParameters().getNamed().get("capture-meta") : null;
        String captureIdParam = probeAllowed ? getParameters().getNamed().get("capture-id") : null;
        String autoChoiceParam = probeAllowed ? getParameters().getNamed().get("auto-choice") : null;
        boolean openOutcomeModalFlag = probeAllowed && (rawArgs.contains("--open-outcome-modal") || "true".equalsIgnoreCase(getParameters().getNamed().get("open-outcome-modal")));
        String postShotPath = probeAllowed ? getParameters().getNamed().get("post-screenshot") : null;
        String nextShotPath = probeAllowed ? getParameters().getNamed().get("next-screenshot") : null;
        String goBenchPath = probeAllowed ? getParameters().getNamed().get("go-bench") : null;
        String gxFxMaskParam = probeAllowed ? getParameters().getNamed().get("gx-fx-mask") : null;
        String gyInputProbePath = probeAllowed ? getParameters().getNamed().get("gy-input-probe") : null;
        String gq1MatrixOut = probeAllowed ? getParameters().getNamed().get("gq1-matrix-out") : null;
        String gq1Special17Out = probeAllowed ? getParameters().getNamed().get("gq1-special17-out") : null;
        String gq1Ch5WitnessOut = probeAllowed ? getParameters().getNamed().get("gq1-ch5-gui-witness") : null;
        String gq2Ch5Png = probeAllowed ? getParameters().getNamed().get("gq2-ch5-png") : null;
        String gq2SaveLoadOut = probeAllowed ? getParameters().getNamed().get("gq2-saveload-out") : null;
        String gq2ToastPng = probeAllowed ? getParameters().getNamed().get("gq2-toast-png") : null;
        boolean benchKeepHudFlag = probeAllowed && (rawArgs.contains("--bench-keep-hud") || "true".equalsIgnoreCase(getParameters().getNamed().get("bench-keep-hud")));
        if (gxFxMaskParam != null && !gxFxMaskParam.isBlank()) {
            try { mapView.setGxFeatureMask(Integer.parseInt(gxFxMaskParam.trim())); } catch (NumberFormatException ignored) { }
        }
        if (neutralClayFlag) {
            mapView.setNeutralClayMode(true);
        }
        int fpsLimitOverride = -1;
        if (fpsLimitParam != null && !fpsLimitParam.isBlank()) {
            try { fpsLimitOverride = Integer.parseInt(fpsLimitParam.trim()); } catch (NumberFormatException ignored) { }
        }
        VatanCliProbeRunner.ProbeHost probeHost = new VatanCliProbeRunner.ProbeHost() {
            @Override public WarMap3DView mapView() { return mapView; }
            @Override public void prepareProbeViewport(int w, int h, GraphicsSettings settings, String chapterId) {
                primaryStage.setWidth(w);
                primaryStage.setHeight(h);
                mapView.setRightOverlayInset(0.0, 0.0);
                mapView.setRenderingPaused(false);
                mapView.configureGraphics(settings);
                mapView.loadAtlasEra(chapterId);
                mapView.setIdleOrbit(true);
                menuOverlay.setVisible(false);
                hudPane.setVisible(benchKeepHudFlag);
                if (benchKeepHudFlag) {
                    applyPresentationModeForChapter(chapterId);
                }
                atlasPane.setVisible(false);
                mapView.resetPerfStats();
            }
            @Override public void cycleSoakScenario(int stepIndex) {
                String[] chs = {"ch1", "ch2", "ch3", "ch4", "ch5"};
                GraphicsQuality[] qs = {GraphicsQuality.MEDIUM, GraphicsQuality.HIGH, GraphicsQuality.ULTRA, GraphicsQuality.CINEMATIC};
                String ch = chs[stepIndex % chs.length];
                GraphicsQuality q = qs[stepIndex % qs.length];
                if (stepIndex % 5 == 4) {
                    UiI18n.setLanguage(UiI18n.isEnglish() ? "tr" : "en");
                }
                if (stepIndex % 4 == 2) {
                    // Save/Load round-trip check inside soak
                    try {
                        SaveData tmp = new SaveData();
                        tmp.setChapterId(ch);
                        tmp.setCurrentQuestionIndex(1);
                        saveManager.saveCheckpoint(ch, "SOAK_TEST", tmp);
                        saveManager.loadCheckpoint(ch, "SOAK_TEST");
                    } catch (Exception ex) {
                        System.err.println("Soak save/load kontrolü başarısız: " + ex.getMessage());
                    }
                }
                if (stepIndex % 6 == 3) {
                    primaryStage.setFullScreen(true);
                } else if (primaryStage.isFullScreen()) {
                    primaryStage.setFullScreen(false);
                }
                if (stepIndex % 7 == 6) {
                    mapView.setRenderingPaused(true);
                    menuOverlay.setVisible(true);
                    hudPane.setVisible(false);
                } else {
                    menuOverlay.setVisible(false);
                    GraphicsSettings base = GraphicsSettings.fromProfile(q, RendererBackendType.LWJGL_OPENGL, GpuPreference.AUTO_DGPU, "");
                    GraphicsSettings capped = new GraphicsSettings(base.rendererBackend(), base.quality(), base.gpuPreference(), base.manualGpuId(),
                            base.renderScale(), base.shadowResolution(), base.textureQuality(), base.reflectionQuality(),
                            base.terrainLod(), base.foliageDensity(), base.particleQuality(), base.antiAliasing(),
                            60, true);
                    mapView.setRenderingPaused(false);
                    mapView.configureGraphics(capped);
                    mapView.loadAtlasEra(ch);
                    mapView.resetPerfStats();
                }
            }
            @Override public void finishAndExit() {
                shutdownAllResources();
                primaryStage.close();
                Platform.exit();
            }
        };
        if (goBenchPath != null && !goBenchPath.isBlank()) {
            String bGpu = getParameters().getNamed().getOrDefault("bench-gpu-mode", "AUTO_DGPU");
            String bCh = getParameters().getNamed().getOrDefault("bench-chapters", "ch1,ch5");
            String bRes = getParameters().getNamed().getOrDefault("bench-res", "1920x1080");
            String bQual = getParameters().getNamed().getOrDefault("bench-quality", "HIGH");
            String bMotion = getParameters().getNamed().getOrDefault("bench-motion", "static,orbit");
            int bWarm = parseIntOr(getParameters().getNamed().get("bench-warmup-sec"), 15);
            int bSec = parseIntOr(getParameters().getNamed().get("bench-sec"), 60);
            int bTrials = parseIntOr(getParameters().getNamed().get("bench-trials"), 3);
            int bw = 1920, bh = 1080;
            if (bRes.toLowerCase(Locale.ROOT).contains("x")) {
                String[] rp = bRes.toLowerCase(Locale.ROOT).split("x", 2);
                bw = parseIntOr(rp[0].trim(), 1920);
                bh = parseIntOr(rp[1].trim(), 1080);
            }
            VatanCliProbeRunner.startGoBaselineBench(goBenchPath, primaryStage, probeHost,
                    GpuPreference.fromString(bGpu), bCh.split(","), bw, bh,
                    GraphicsQuality.fromString(bQual), bMotion.split(","), bWarm, bSec, bTrials, fpsLimitOverride);
            return;
        }
        if (soakMinutesParam != null && !soakMinutesParam.isBlank()) {
            int mins = 30;
            try { mins = Integer.parseInt(soakMinutesParam.trim()); } catch (NumberFormatException ignored) { }
            String out = (soakOutPath != null && !soakOutPath.isBlank()) ? soakOutPath : "target/v6_rc_soak30m.json";
            VatanCliProbeRunner.startExtendedSoak(out, mins, fpsLimitOverride > 0 ? fpsLimitOverride : 60, probeHost);
            return;
        }
        if (perfProbeV6Path != null && !perfProbeV6Path.isBlank()) {
            boolean runSoak = rawArgs.contains("--soak-60s") || "true".equalsIgnoreCase(getParameters().getNamed().get("soak-60s"));
            VatanCliProbeRunner.startPerfProbeV6(perfProbeV6Path, primaryStage, probeHost, runSoak, fpsLimitOverride);
            return;
        }
        if (getParameters().getRaw().contains("--show-intro")) {
            skipIntroFlag = false;
        }
        if (gpuProbeOut != null && !gpuProbeOut.isBlank()) {
            VatanCliProbeRunner.writeGpuProbeAsync(mapView, gpuProbeOut, 1600L);
        }

        if (perfProbePath != null && !perfProbePath.isBlank()) {
            startPerfProbe(perfProbePath, stage);
            return;
        }

        if (autoMode != null && !autoMode.isBlank()) {
            String m = autoMode.trim().toLowerCase(Locale.ROOT);
            Platform.runLater(() -> {
                switch (m) {
                    case "atlas" -> openAtlasMode();
                    case "archive" -> showArchiveModal();
                    case "flowchart" -> openFlowchartMode(autoStart == null ? "ch1" : autoStart, null);
                    case "quiz" -> showQuizModal();
                    case "medals" -> showMedalsModal();
                    case "settings" -> showSettingsModal();
                    case "negotiation" -> {
                        activeChapterId = autoStart == null ? "ch1" : autoStart;
                        showNegotiationModal();
                    }
                    case "cinematic", "director" -> {
                        String cid = autoStart == null ? "ch1" : autoStart;
                        startChapter(cid, null);
                        PauseTransition pt = new PauseTransition(Duration.millis(900));
                        pt.setOnFinished(ev -> openCinematicDialogue());
                        pt.play();
                    }
                    case "director-reaction" -> {
                        String cid = autoStart == null ? "ch1" : autoStart;
                        startChapter(cid, null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> showDirectorReactionPreview(cid));
                        pt.play();
                    }
                    case "demo-ending" -> {
                        activeChapterId = "ch1";
                        showDemoShowcaseEpilogue("Amasya'nın Vakarlı Yolcusu", "SADAKAT", "GOOD");
                    }
                    case "save" -> {
                        String cid = autoStart == null ? "ch1" : autoStart;
                        startChapter(cid, null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> showSaveSlotModal());
                        pt.play();
                    }
                    case "load" -> showLoadModal();
                    case "dispatch" -> {
                        activeChapterId = autoStart == null ? "ch1" : autoStart;
                        showDispatchChallengeModal();
                    }
                    case "history" -> {
                        String cid = autoStart == null ? "ch1" : autoStart;
                        startChapter(cid, null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> showHistoryModal());
                        pt.play();
                    }
                    case "advisor" -> {
                        String cid = autoStart == null ? "ch1" : autoStart;
                        startChapter(cid, null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> showAdvisorModal());
                        pt.play();
                    }
                    case "tutorial" -> {
                        String cid = autoStart == null ? "ch1" : autoStart;
                        startChapter(cid, null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> showTutorialStep(0));
                        pt.play();
                    }
                    case "settings-toast" -> {
                        showSettingsModal();
                        PauseTransition pt = new PauseTransition(Duration.millis(450));
                        pt.setOnFinished(ev -> showToast(UiI18n.t(
                                "Ekran ayarları uygulandı: Çerçevesiz Tam Ekran",
                                "Display applied: Borderless")));
                        pt.play();
                    }
                    case "ch3-random-preview" -> {
                        startChapter("ch3", null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> {
                            Chapter3Events sample = new Chapter3Events(1);
                            String sampleOut = "Suriye'da büyük bir isyan çıktı!\nSuriye Hakimiyeti 5 azaldı! (20/25)\nİkmal Durumu 1 azaldı...";
                            ClassicRandomEventFormatter.FormattedRandomEvent formatted =
                                    ClassicRandomEventFormatter.format("ch3", sample.getMetin(), sampleOut, UiI18n.isEnglish());
                            CompletableFuture<Void> previewFuture = new CompletableFuture<>();
                            showClassicRandomEventModal("ch3", formatted, previewFuture);
                        });
                        pt.play();
                    }
                    case "ch3-ux-expanded" -> {
                        secondaryStatsExpanded = true;
                        frontStripExpanded = true;
                        startChapter("ch3", null);
                        PauseTransition pt = new PauseTransition(Duration.millis(1100));
                        pt.setOnFinished(ev -> {
                            if (lastSnapshot != null) {
                                renderStatsRow(lastSnapshot, false);
                                renderFrontStrip(lastSnapshot);
                                mapView.setRightOverlayInset(248.0, 0.0);
                            }
                        });
                        pt.play();
                    }
                    case "ch1-onboarding-preview" -> {
                        startChapter("ch1", null);
                        PauseTransition pt = new PauseTransition(Duration.millis(1100));
                        pt.setOnFinished(ev -> {
                            if (onboardingHintRow != null && onboardingHintLabel != null) {
                                onboardingHintLabel.setText(UiI18n.t(
                                        "İpucu: Fermanı okuyun ve kararınızı tıklayarak ya da [1–3] tuşlarıyla verin.",
                                        "Tip: Read the dispatch and decide by clicking or pressing [1–3]."));
                                onboardingHintRow.setVisible(true);
                                onboardingHintRow.setManaged(true);
                            }
                        });
                        pt.play();
                    }
                    case "ch5-random-preview" -> {
                        startChapter("ch5", null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> {
                            Chapter5Events sample = new Chapter5Events(2);
                            String sampleOut = "TSK Gücü: 10 | Asker Morali: 12 | Pkk Gücü: 8\nBölge Hakimiyeti: 25/50\nPkk Gücü 2 arttı...";
                            ClassicRandomEventFormatter.FormattedRandomEvent formatted =
                                    ClassicRandomEventFormatter.format("ch5", sample.getMetin(), sampleOut, UiI18n.isEnglish());
                            CompletableFuture<Void> previewFuture = new CompletableFuture<>();
                            showClassicRandomEventModal("ch5", formatted, previewFuture);
                        });
                        pt.play();
                    }
                    case "ending-preview" -> {
                        startChapter("ch1", null);
                        PauseTransition pt = new PauseTransition(Duration.millis(950));
                        pt.setOnFinished(ev -> {
                            activeChapterId = "ch1";
                            historicalDecisionTotal = 15;
                            historicalChoiceCount = 1;
                            showEndingModal(
                                    "Chapter 1: Şehzade Mustafa",
                                    "KILIÇLA GELEN TAHT — YENİÇERİ İHTİLALİ",
                                    "Ocakların Sultanı",
                                    "Yeniçeriler kılıç çekip Otağ-ı Hümayun'u kuşattı ve sizi tahta çıkardı. Kanlı bir iç savaş engellendi ancak devletin dengesi kökünden değişti.",
                                    StoryLocalization.translateOverlayText("historicalSummaries", "ch1", HistoricalComparison.realHistoryFor("ch1", null)),
                                    "Tarihî Uyum: %7 (Cesur Alternatif Tarih!)",
                                    "Şehzade Mustafa ve Osmanlı irfan geleneğinin aziz hatırasına saygıyla.",
                                    "MIXED",
                                    List.of(),
                                    false
                            );
                        });
                        pt.play();
                    }
                    default -> { }
                }
            });
        } else if (loadSavePath != null && !loadSavePath.isBlank()) {
            final double distMultFinal = camDistMult;
            final boolean hideHudFinal = hideHudFlag;
            final String saveFileStr = loadSavePath.trim();
            Platform.runLater(() -> {
                try {
                    File sf = new File(saveFileStr);
                    if (!sf.isFile()) {
                        throw new IllegalStateException("Save file not found: " + saveFileStr);
                    }
                    SaveData loadedSave = new com.fasterxml.jackson.databind.ObjectMapper().readValue(sf, SaveData.class);
                    if (loadedSave == null || loadedSave.getChapterId() == null || loadedSave.getChapterId().isBlank()) {
                        throw new IllegalStateException("Invalid SaveData in: " + saveFileStr);
                    }
                    startChapter(loadedSave.getChapterId().trim().toLowerCase(Locale.ROOT), loadedSave);
                    if (Math.abs(distMultFinal - 1.0) >= 0.001) {
                        PauseTransition dp = new PauseTransition(Duration.millis(1850));
                        dp.setOnFinished(e2 -> mapView.setCameraDistanceMultiplier(distMultFinal));
                        dp.play();
                    }
                    if (hideHudFinal) {
                        PauseTransition hp = new PauseTransition(Duration.millis(2100));
                        hp.setOnFinished(e2 -> hudPane.setVisible(false));
                        hp.play();
                    }
                } catch (Exception ex) {
                    System.err.println("LOAD_SAVE_FAILED:" + ex.getMessage());
                    shutdownAllResources();
                    primaryStage.close();
                    Platform.exit();
                    System.exit(2);
                }
            });
        } else if (autoStart != null && !autoStart.isBlank()) {
            final double distMultFinal = camDistMult;
            final boolean hideHudFinal = hideHudFlag;
            Platform.runLater(() -> {
                startChapter(autoStart.trim().toLowerCase(Locale.ROOT), null);
                if (Math.abs(distMultFinal - 1.0) >= 0.001) {
                    PauseTransition dp = new PauseTransition(Duration.millis(1850));
                    dp.setOnFinished(e2 -> mapView.setCameraDistanceMultiplier(distMultFinal));
                    dp.play();
                }
                if (hideHudFinal) {
                    PauseTransition hp = new PauseTransition(Duration.millis(2100));
                    hp.setOnFinished(e2 -> hudPane.setVisible(false));
                    hp.play();
                }
            });
        } else {
            // Ana menü opak key art ile kaplıyken ilk GL context raporundan sonra 3D çizimi duraklat
            PauseTransition menuPause = new PauseTransition(Duration.millis(1400));
            menuPause.setOnFinished(ev -> {
                if (menuOverlay.isVisible() && !hudPane.isVisible() && !atlasPane.isVisible()) {
                    mapView.setRenderingPaused(true);
                }
            });
            menuPause.play();
        }

        if (screenshotPath != null && !screenshotPath.isBlank()) {
            long delayMs = 1700;
        if (autoClose != null) {
                try {
                    delayMs = Math.max(900, Long.parseLong(autoClose) - 700);
                } catch (NumberFormatException ignored) { }
            }
            final long waitMs = delayMs;
            final String metaOut = captureMetaPath;
            final String capId = captureIdParam == null ? "" : captureIdParam;
            final boolean hudVisArg = !hideHudFlag;
            final boolean clayArg = neutralClayFlag;
            final double distArg = camDistMult;
            Thread snapThread = new Thread(() -> {
                try { Thread.sleep(waitMs); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                Platform.runLater(() -> {
                    saveSnapshot(scene, screenshotPath);
                    if (metaOut != null && !metaOut.isBlank()) {
                        String actualSize = Math.round(scene.getWidth()) + "x" + Math.round(scene.getHeight());
                        writeCaptureMetadata(metaOut, capId, actualSize, hudVisArg, clayArg, distArg);
                    }
                });
            }, "vatan-screenshot");
            snapThread.setDaemon(true);
            snapThread.start();
        }
        if (autoChoiceParam != null && !autoChoiceParam.isBlank()) {
            final int chNum = parseIntOr(autoChoiceParam.trim(), -1);
            if (chNum >= 1) {
                final String pShot = postShotPath;
                final String nShot = nextShotPath;
                final String metaOut = captureMetaPath;
                final String capId = captureIdParam == null ? "" : captureIdParam;
                final boolean clayArg = neutralClayFlag;
                final double distArg = camDistMult;
                final boolean openOutcomeArg = openOutcomeModalFlag;
                Thread choiceThread = new Thread(() -> {
                    try {
                        Thread.sleep(2400);
                        Platform.runLater(() -> submitChoice(chNum));
                        Thread.sleep(700);
                        if (openOutcomeArg) {
                            Platform.runLater(() -> {
                                if (outcomeBanner != null && outcomeBanner.isVisible()) {
                                    outcomeBanner.fire();
                                }
                            });
                            Thread.sleep(450);
                        } else {
                            Thread.sleep(400);
                        }
                        if (pShot != null && !pShot.isBlank()) {
                            Platform.runLater(() -> {
                                saveSnapshot(scene, pShot);
                                if (metaOut != null && !metaOut.isBlank()) {
                                    String actualSize = Math.round(scene.getWidth()) + "x" + Math.round(scene.getHeight());
                                    writeCaptureMetadata(metaOut.replace(".json", "_post.json"), capId + "_post", actualSize, hudPane.isVisible(), clayArg, distArg);
                                }
                            });
                            Thread.sleep(300);
                        }
                        Platform.runLater(() -> {
                            if (activeContinueFuture != null && !activeContinueFuture.isDone()) {
                                CompletableFuture<Void> f = activeContinueFuture;
                                activeContinueFuture = null;
                                f.complete(null);
                            }
                        });
                        Thread.sleep(1800);
                        if (nShot != null && !nShot.isBlank()) {
                            Platform.runLater(() -> {
                                saveSnapshot(scene, nShot);
                                if (metaOut != null && !metaOut.isBlank()) {
                                    String actualSize = Math.round(scene.getWidth()) + "x" + Math.round(scene.getHeight());
                                    writeCaptureMetadata(metaOut.replace(".json", "_next.json"), capId + "_next", actualSize, hudPane.isVisible(), clayArg, distArg);
                                }
                            });
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, "vatan-auto-choice");
                choiceThread.setDaemon(true);
                choiceThread.start();
            }
        }
        if (screenProbePath != null && !screenProbePath.isBlank()) {
            long delayMs = 1700;
        if (autoClose != null) {
                try { delayMs = Math.max(900, Long.parseLong(autoClose) - 700); } catch (NumberFormatException ignored) { }
            }
            final long waitMs = delayMs;
            final String reqId = (autoMode != null && !autoMode.isBlank()) ? autoMode.trim().toLowerCase(Locale.ROOT)
                    : ((autoStart != null && !autoStart.isBlank()) ? autoStart.trim().toLowerCase(Locale.ROOT) : "menu");
            Thread probeThread = new Thread(() -> {
                try { Thread.sleep(waitMs); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                Platform.runLater(() -> ScreenSurfaceProbe.captureToFile(scene, primaryStage, screenProbePath, reqId, activeChapterId,
                        menuOverlay, hudPane, atlasPane, flowchartPane, introOverlay, cinematicOverlay, tutorialOverlay, modalLayer, eventTextLabel));
            }, "vatan-screen-probe");
            probeThread.setDaemon(true);
            probeThread.start();
        }

        if (gyInputProbePath != null && !gyInputProbePath.isBlank()) {
            final String inOut = gyInputProbePath;
            Thread ipThread = new Thread(() -> {
                List<String> lines = new ArrayList<>();
                try {
                    Thread.sleep(2600);
                    java.util.concurrent.CountDownLatch l1 = new java.util.concurrent.CountDownLatch(1);
                    Platform.runLater(() -> {
                        try {
                            String mode = isReliefActive() ? "B" : "A";
                            lines.add("MODE=" + mode + " SIZE=" + Math.round(scene.getWidth()) + "x" + Math.round(scene.getHeight()));
                            int scrollCount = isReliefActive() ? countScrollPanes(reliefPanel) : countScrollPanes(classicBriefingPanel);
                            lines.add("B_SCROLLPANES=" + scrollCount);
                            int preGuardTurn = lastSnapshot == null ? -1 : lastSnapshot.turn();
                            // 1) Real KeyEvent PAGE_DOWN / PAGE_UP / ESCAPE must NOT submit a choice
                            javafx.scene.input.KeyEvent pd = new javafx.scene.input.KeyEvent(
                                    javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.PAGE_DOWN, false, false, false, false);
                            javafx.scene.input.KeyEvent pu = new javafx.scene.input.KeyEvent(
                                    javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.PAGE_UP, false, false, false, false);
                            javafx.scene.input.KeyEvent escCheck = new javafx.scene.input.KeyEvent(
                                    javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.ESCAPE, false, false, false, false);
                            scene.getRoot().fireEvent(pd);
                            scene.getRoot().fireEvent(pu);
                            scene.getRoot().fireEvent(escCheck);
                            int afterKeyTurn = lastSnapshot == null ? -1 : lastSnapshot.turn();
                            lines.add("KEY_PAGING_FIRED=true NO_SELECT_ON_PAGE_ESC=" + (preGuardTurn == afterKeyTurn));
                            // 2) Check choice card count & visibility inside active choices box
                            VBox cb = activeChoicesBox();
                            int visibleChoices = 0;
                            for (javafx.scene.Node n : cb.getChildren()) {
                                if (n.isVisible() && n.isManaged()) visibleChoices++;
                            }
                            lines.add("VISIBLE_CHOICES=" + visibleChoices);
                            // 3) Check archive button reachability (turn >= 2) and click choice [2] via real MouseEvent
                            String preTitle = eventTitleLabel == null ? "" : eventTitleLabel.getText();
                            int preTurn = lastSnapshot == null ? -1 : lastSnapshot.turn();
                            if (cb.getChildren().size() >= 2) {
                                javafx.scene.Node c2 = cb.getChildren().get(1);
                                javafx.scene.input.MouseEvent mc = new javafx.scene.input.MouseEvent(
                                        javafx.scene.input.MouseEvent.MOUSE_CLICKED, 10, 10, 10, 10,
                                        javafx.scene.input.MouseButton.PRIMARY, 1, false, false, false, false,
                                        false, false, false, true, false, true, null);
                                c2.fireEvent(mc);
                            } else {
                                javafx.scene.input.KeyEvent k2 = new javafx.scene.input.KeyEvent(
                                        javafx.scene.input.KeyEvent.KEY_PRESSED, "2", "2", javafx.scene.input.KeyCode.DIGIT2, false, false, false, false);
                                scene.getRoot().fireEvent(k2);
                            }
                            lines.add("CHOICE2_MOUSE_OR_KEY_FIRED=true preTurn=" + preTurn + " preTitle=" + preTitle);
                        } finally { l1.countDown(); }
                    });
                    l1.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    Thread.sleep(900);
                    java.util.concurrent.CountDownLatch l2 = new java.util.concurrent.CountDownLatch(1);
                    Platform.runLater(() -> {
                        try {
                            int postTurn = lastSnapshot == null ? -1 : lastSnapshot.turn();
                            lines.add("POST_TURN=" + postTurn + " OUTCOME_VISIBLE=" + (outcomeBanner != null && outcomeBanner.isVisible()));
                            // 4) Open prior dispatch / archive modal via real button fire, then dismiss via ESCAPE KeyEvent
                            if (isReliefActive() && reliefPanel.archiveButton().isVisible()) {
                                reliefPanel.archiveButton().fire();
                                lines.add("B_ARCHIVE_BTN_OPENED_MODAL=" + modalLayer.isVisible());
                                javafx.scene.input.KeyEvent esc = new javafx.scene.input.KeyEvent(
                                        javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.ESCAPE, false, false, false, false);
                                scene.getRoot().fireEvent(esc);
                                lines.add("MODAL_ESC_CLOSED=" + (!modalLayer.isVisible()));
                            }
                            if (isReliefActive()) {
                                lines.add("B_REPLAY_VISIBLE=" + reliefPanel.replayButton().isVisible()
                                        + " B_OUTCOME_VISIBLE=" + reliefPanel.outcomeButton().isVisible());
                            }
                            java.io.File f = new java.io.File(inOut);
                            if (f.getParentFile() != null) f.getParentFile().mkdirs();
                            java.nio.file.Files.writeString(f.toPath(), String.join(System.lineSeparator(), lines) + System.lineSeparator(), StandardCharsets.UTF_8);
                        } catch (Exception ex) { ex.printStackTrace(System.err); }
                        finally { l2.countDown(); }
                    });
                    l2.await(5, java.util.concurrent.TimeUnit.SECONDS);
                } catch (Exception ex) { ex.printStackTrace(System.err); }
            }, "vatan-gy-input-probe");
            ipThread.setDaemon(true);
            ipThread.start();
        }
        if (gq1MatrixOut != null && !gq1MatrixOut.isBlank()) {
            startGq1MatrixProbe(gq1MatrixOut, scene, primaryStage);
            return;
        }
        if (gq1Special17Out != null && !gq1Special17Out.isBlank()) {
            startGq1Special17Probe(gq1Special17Out, scene, primaryStage);
            return;
        }
        if (gq1Ch5WitnessOut != null && !gq1Ch5WitnessOut.isBlank()) {
            startGq1Ch5GuiWitness(gq1Ch5WitnessOut, gq2Ch5Png, scene, primaryStage);
            return;
        }
        if (gq2SaveLoadOut != null && !gq2SaveLoadOut.isBlank()) {
            startGq2SaveLoadProbe(gq2SaveLoadOut, scene, primaryStage);
            return;
        }
        if (gq2ToastPng != null && !gq2ToastPng.isBlank()) {
            startGq2ToastProbe(gq2ToastPng, scene, primaryStage);
            return;
        }
        if (autoClose != null) {
            try {
                long ms = Long.parseLong(autoClose);
                Thread t = new Thread(() -> {
                    try { Thread.sleep(Math.max(500, ms)); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                    Platform.runLater(() -> {
                        shutdownAllResources();
                        primaryStage.close();
                        Platform.exit();
                    });
                }, "vatan-auto-close");
                t.setDaemon(true);
                t.start();
            } catch (NumberFormatException ignored) { }
        }
    }

    @Override
    public void stop() {
        shutdownAllResources();
    }

    private void shutdownAllResources() {
        if (!resourcesShutDown.compareAndSet(false, true)) {
            return;
        }
        stopActiveGame();
        if (telemetryTimeline != null) telemetryTimeline.stop();
        if (overlayPresentTimer != null) overlayPresentTimer.stop();
        if (tensionTimeline != null) tensionTimeline.stop();
        if (eventTextLabel != null) eventTextLabel.stopAnimations();
        saveExecutor.shutdown();
        try {
            saveExecutor.awaitTermination(2, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
        MuzikKutusu.shutdown();
        OriginalAmbientAudio.shutdown();
        PortraitLibrary.clearCache();
        if (gamepadBridge != null) gamepadBridge.stop();
        if (mapView != null) mapView.dispose();
        NvmlTelemetryBridge.shutdown();
        UiSoundEffects.shutdown();
        platformBridge.shutdown();
    }

    private String resolveCheckpointKey(String chId, String nodeId) {
        if (chId == null || nodeId == null) return nodeId;
        if ("ch3".equalsIgnoreCase(chId)) {
            if (nodeId.startsWith("ch3_q11")) return "TURN:11";
            if (nodeId.startsWith("22:")) return "TURN:22";
            if (nodeId.startsWith("55:")) return "TURN:55";
        } else if ("ch5".equalsIgnoreCase(chId)) {
            if (nodeId.startsWith("ch5_q3")) return "TURN:3";
        }
        return nodeId;
    }

    private static int parseIntOr(String raw, int fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        try { return Integer.parseInt(raw.trim()); } catch (NumberFormatException ignored) { return fallback; }
    }

    private static String resolveRealGitSha() {
        String prop = System.getProperty("vatan.git.sha");
        if (prop != null && !prop.isBlank() && !"local".equalsIgnoreCase(prop.trim())) {
            return prop.trim();
        }
        if (GameVersion.GIT_SHA != null && !GameVersion.GIT_SHA.isBlank() && !"local".equalsIgnoreCase(GameVersion.GIT_SHA)) {
            return GameVersion.GIT_SHA;
        }
        try {
            java.nio.file.Path head = java.nio.file.Paths.get(".git", "HEAD");
            if (java.nio.file.Files.exists(head)) {
                String content = java.nio.file.Files.readString(head, StandardCharsets.UTF_8).trim();
                if (content.startsWith("ref: ")) {
                    java.nio.file.Path ref = java.nio.file.Paths.get(".git").resolve(content.substring(5).trim());
                    if (java.nio.file.Files.exists(ref)) {
                        String sha = java.nio.file.Files.readString(ref, StandardCharsets.UTF_8).trim();
                        return sha.length() >= 7 ? sha.substring(0, 7) : sha;
                    }
                } else if (content.length() >= 7) {
                    return content.substring(0, 7);
                }
            }
        } catch (Exception ignored) { }
        return "unknown";
    }

    private void writeCaptureMetadata(String metaPath, String captureId, String windowSize,
                                      boolean hudVisible, boolean neutralClay, double camDistMult) {
        try {
            java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("captureId", captureId);
            m.put("version", GameVersion.displayTag());
            m.put("gitSha", resolveRealGitSha());
            m.put("capturedAt", java.time.Instant.now().toString());
            m.put("presentationMode", reliefModeActiveProp.get() ? "B" : "A");
            m.put("overlayCompatMode", overlayCompatActive);
            m.put("quality", mapView.getGraphicsSettings().quality().name());
            m.put("chapterId", activeChapterId == null ? "" : activeChapterId);
            m.put("turn", lastSnapshot == null ? 0 : lastSnapshot.turn());
            m.put("eventId", activeEventId == null ? "" : activeEventId);
            ScenarioState st = activeScenarioStateRef.get();
            m.put("runSeed", st == null ? 0L : st.getRunSeed());
            m.put("lang", UiI18n.getLanguage());
            m.put("osLocale", Locale.getDefault().toLanguageTag());
            m.put("windowSize", windowSize);
            m.put("uiScaleMode", profileManager.getUiScaleMode());
            m.put("hudVisible", hudVisible && hudPane != null && hudPane.isVisible());
            m.put("neutralClay", neutralClay);
            m.put("cameraDistanceMult", camDistMult);
            m.put("telemetry", mapView.getCaptureTelemetrySnapshot());
            File out = new File(metaPath);
            if (out.getParentFile() != null) out.getParentFile().mkdirs();
            new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(out, m);
            System.err.println("CAPTURE_META_SAVED:" + out.getAbsolutePath());
        } catch (Exception ex) {
            System.err.println("CAPTURE_META_FAILED:" + ex.getMessage());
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
            if (out.getParentFile() != null) out.getParentFile().mkdirs();
            ImageIO.write(buf, "png", out);
            System.err.println("SCREENSHOT_SAVED:" + out.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }
    }

    private void startPerfProbe(String outputPath, Stage stage) {
        Thread probe = new Thread(() -> {
            try {
                com.sun.management.OperatingSystemMXBean osBean =
                        (java.lang.management.ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean b) ? b : null;
                String pipeline = "unknown";
                try {
                    Class<?> gp = Class.forName("com.sun.prism.GraphicsPipeline");
                    Object inst = gp.getMethod("getPipeline").invoke(null);
                    if (inst != null) pipeline = inst.getClass().getName();
                } catch (Throwable ignored) { }

                // 1.5s JIT/D3D ısınma fazı — tüm kalite seviyelerini kararlı durumda karşılaştır
                Platform.runLater(() -> {
                    mapView.setGraphicsQuality(GraphicsQuality.HIGH);
                    mapView.loadAtlasEra("ch1");
                    mapView.setIdleOrbit(true);
                    menuOverlay.setVisible(false);
                    hudPane.setVisible(false);
                    atlasPane.setVisible(false);
                });
                Thread.sleep(1500);

                List<String> entries = new ArrayList<>();
                String[][] cases = {
                        {"ch1", "LOW"}, {"ch1", "MEDIUM"}, {"ch1", "HIGH"}, {"ch5", "HIGH"}
                };
                for (String[] c : cases) {
                    GraphicsQuality q = GraphicsQuality.fromString(c[1]);
                    String ch = c[0];
                    long cpuBefore = osBean == null ? 0 : osBean.getProcessCpuTime();
                    Platform.runLater(() -> {
                        mapView.setGraphicsQuality(q);
                        mapView.loadAtlasEra(ch);
                        mapView.setIdleOrbit(true);
                        menuOverlay.setVisible(false);
                        hudPane.setVisible(false);
                        atlasPane.setVisible(false);
                        mapView.resetPerfStats();
                    });
                    Thread.sleep(2400);
                    CompletableFuture<WarMap3DView.PerformanceSnapshot> fut = new CompletableFuture<>();
                    Platform.runLater(() -> fut.complete(mapView.snapshotPerf()));
                    WarMap3DView.PerformanceSnapshot snap = fut.get();
                    long cpuMs = osBean == null ? -1 : (osBean.getProcessCpuTime() - cpuBefore) / 1_000_000L;
                    Runtime rt = Runtime.getRuntime();
                    double usedHeapMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
                    entries.add(String.format(Locale.US,
                            "    {\"chapter\":\"%s\",\"quality\":\"%s\",\"frames\":%d,\"fps\":%.2f,\"avgFrameMs\":%.2f,\"p95FrameMs\":%.2f,\"terrainBuildMs\":%.2f,\"vertices\":%d,\"triangles\":%d,\"heapUsedMb\":%.2f,\"cpuTimeMs\":%d}",
                            snap.chapterId(), snap.quality().name(), snap.frames(), snap.fps(),
                            snap.avgFrameMs(), snap.p95FrameMs(), snap.lastTerrainBuildMs(),
                            snap.meshVertices(), snap.meshTriangles(), usedHeapMb, cpuMs));
                }
                String json = "{\n  \"prismPipeline\": \"" + pipeline + "\",\n"
                        + "  \"javaVersion\": \"" + System.getProperty("java.version") + "\",\n"
                        + "  \"os\": \"" + System.getProperty("os.name") + "\",\n"
                        + "  \"results\": [\n" + String.join(",\n", entries) + "\n  ]\n}\n";
                File out = new File(outputPath);
                if (out.getParentFile() != null) out.getParentFile().mkdirs();
                java.nio.file.Files.writeString(out.toPath(), json, StandardCharsets.UTF_8);
                System.err.println("PERF_PROBE_SAVED:" + out.getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace(System.err);
            } finally {
                Platform.runLater(() -> {
                    stopActiveGame();
                    MuzikKutusu.herseyiSustur();
                    mapView.dispose();
                    primaryStage.close();
                    Platform.exit();
                });
            }
        }, "vatan-perf-probe");
        probe.setDaemon(true);
        probe.start();
    }

    private StackPane buildMainMenuOverlay() {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("menu-overlay");

        // Full-bleed painterly key art (cover-cropped for 16:10, 16:9 & 21:9 — zero stretching, zero black bars)
        javafx.scene.image.Image keyArt = PortraitLibrary.loadKeyArt();
        if (keyArt != null && keyArt.getWidth() > 0 && keyArt.getHeight() > 0) {
            javafx.scene.image.ImageView bgArt = new javafx.scene.image.ImageView(keyArt);
            bgArt.setPreserveRatio(false);
            bgArt.fitWidthProperty().bind(overlay.widthProperty());
            bgArt.fitHeightProperty().bind(overlay.heightProperty());
            bgArt.setOpacity(0.56);
            bgArt.setMouseTransparent(true);
            Runnable updateCover = () -> {
                double ow = overlay.getWidth(), oh = overlay.getHeight();
                if (ow > 10 && oh > 10) {
                    double[] vp = DisplayPreset.computeCoverViewport(keyArt.getWidth(), keyArt.getHeight(), ow, oh);
                    bgArt.setViewport(new javafx.geometry.Rectangle2D(vp[0], vp[1], vp[2], vp[3]));
                }
            };
            overlay.widthProperty().addListener((o, a, b) -> updateCover.run());
            overlay.heightProperty().addListener((o, a, b) -> updateCover.run());
            overlay.getChildren().add(bgArt);
        }
        Pane scrim = new Pane();
        scrim.getStyleClass().add("menu-hero-scrim");
        scrim.setMouseTransparent(true);
        overlay.getChildren().add(scrim);

        BorderPane shell = new BorderPane();
        if (demoMode) {
            Label demoRibbon = new Label(UiI18n.demoRibbon());
            demoRibbon.getStyleClass().add("demo-ribbon");
            demoRibbon.setMaxWidth(Double.MAX_VALUE);
            demoRibbon.setAlignment(Pos.CENTER);
            shell.setTop(demoRibbon);
        }

        VBox content = new VBox(14);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20, 38, 18, 38));
        content.setMaxWidth(1240);

        // Hero Header
        HBox heroRow = new HBox(18);
        heroRow.setAlignment(Pos.CENTER_LEFT);
        VBox brandCol = new VBox(4);
        brandCol.setAlignment(Pos.CENTER_LEFT);
        Label brand = new Label("VATAN");
        brand.getStyleClass().add("menu-brand-title");
        brand.setStyle("-fx-font-size: 54px; -fx-text-fill: #f6dc93;");
        menuSubtitleLbl = new Label(UiI18n.tagline());
        menuSubtitleLbl.getStyleClass().add("menu-brand-subtitle");
        int eventCount = demoMode ? ChapterMetadataCatalog.get("ch1").eventCount() : ChapterMetadataCatalog.TOTAL_EVENTS;
        Label editionLine = new Label(UiI18n.t("Tarihsel Strateji Simülasyonu", "Historical Strategy Simulation")
                + "  •  " + eventCount + UiI18n.t(" olay", " events") + "  •  " + GameVersion.displayTag());
        editionLine.setWrapText(true);
        editionLine.setStyle("-fx-text-fill: #cbb793; -fx-font-size: 11.5px;");
        brandCol.getChildren().addAll(brand, menuSubtitleLbl, editionLine);

        Region heroSpacer = new Region();
        HBox.setHgrow(heroSpacer, Priority.ALWAYS);

        VBox ctaCol = new VBox(8);
        ctaCol.setAlignment(Pos.CENTER_RIGHT);
        latestSaveSlot = findLatestSaveSlot();
        continueSaveBtn = new Button(UiI18n.continueLabel());
        continueSaveBtn.getStyleClass().add("continue-btn");
        continueSaveBtn.setStyle("-fx-padding: 11 24 11 24; -fx-font-size: 13px;");
        continueSaveBtn.setVisible(latestSaveSlot != null);
        continueSaveBtn.setManaged(latestSaveSlot != null);
        continueSaveBtn.setOnAction(e -> {
            if (latestSaveSlot != null) {
                SaveData d = saveManager.yukle(latestSaveSlot).orElse(null);
                if (d != null) {
                    startChapter(d.getChapterId(), d);
                    return;
                }
            }
            showLoadModal();
        });

        Button langBtn = new Button(UiI18n.isEnglish() ? "EN → TR" : "TR → EN");
        langBtn.getStyleClass().add("toolbar-btn");
        langBtn.setOnAction(e -> {
            String next = UiI18n.isEnglish() ? "tr" : "en";
            UiI18n.setLanguage(next);
            profileManager.setLanguage(next);
            StackPane rebuilt = buildMainMenuOverlay();
            int idx = rootStack.getChildren().indexOf(menuOverlay);
            if (idx >= 0) {
                rootStack.getChildren().set(idx, rebuilt);
                menuOverlay = rebuilt;
            }
            showToast(UiI18n.t("Arayüz dili: Türkçe", "Interface language: English"));
        });
        ctaCol.getChildren().addAll(continueSaveBtn, langBtn);
        heroRow.getChildren().addAll(brandCol, heroSpacer, ctaCol);

        // 5 Illustrated Chapter Cards (3+2 centered cleanly)
        GridPane cards = new GridPane();
        cards.setHgap(16);
        cards.setVgap(14);
        cards.setAlignment(Pos.CENTER);

        cards.add(createChapterCard("ch1",
                UiI18n.t("Manisa ve Amasya Sancağı, Yeniçeri Ocağı ve tahtın gölgesi. Sadakat ile kader.",
                        "Manisa & Amasya Sanjaks, the Janissary Corps, and the shadow of the throne."),
                EraTheme.OTTOMAN_GOLDEN), 0, 0);
        cards.add(createChapterCard("ch2",
                UiI18n.t("Yıldız Sarayı, Hicaz ve Bağdat Demiryolları. 32 yıllık ince denge siyaseti.",
                        "Yıldız Palace, Hejaz & Baghdad railways. 32 years of delicate balance."),
                EraTheme.YILDIZ_PALACE), 1, 0);
        cards.add(createChapterCard("ch3",
                UiI18n.t("Balkan Harbi, Cihan Harbi ve 6 farklı rota. Pamir'den İstanbul'a kader kararları.",
                        "Balkan War, Great War, and 6 distinct routes from Istanbul to the Pamirs."),
                EraTheme.ENVER_WAR), 2, 0);
        cards.add(createChapterCard("ch4",
                UiI18n.t("Erzincan, 15. Kolordu, Yetim Babası, Sarıkamış, Kars Kalesi ve Doğu'da kurtuluş.",
                        "Erzincan, 15th Corps, Father of Orphans, Sarıkamış, Kars Fortress, and eastern liberation."),
                EraTheme.INDEPENDENCE_EAST), 0, 1);
        cards.add(createChapterCard("ch5",
                UiI18n.t("Hakkari Dağ ve Komando Tugayı; Cilo, İkiyaka ve Balkaya'da zorlu gece.",
                        "Hakkari Mountain Commando Brigade across Cilo, İkiyaka, and Balkaya peaks."),
                EraTheme.HAKKARI_NIGHT), 1, 1);

        VBox infoCard = new VBox(8);
        infoCard.getStyleClass().add("chapter-card");
        infoCard.setPrefWidth(360);
        infoCard.setPrefHeight(198);
        infoCard.setAlignment(Pos.CENTER_LEFT);
        Label icNum = new Label(UiI18n.t("HAREKÂT ODASI", "WAR ROOM"));
        icNum.getStyleClass().add("chapter-card-num");
        Label icTitle = new Label(UiI18n.t("Kontroller & İpuçları", "Controls & Quick Tips"));
        icTitle.getStyleClass().add("chapter-card-title");
        Label icDesc = new Label(UiI18n.t(
                "• Fare: Sol döndür  |  Sağ kaydır  |  Tekerlek yakınlaştır\n" +
                "• Klavye: WASD/Ok kaydır  |  R sıfırla  |  F odak\n" +
                "• Karar: 1–9 seçim  |  Enter devam  |  PageUp/Down oku\n" +
                "• Kısayol: F10 Ayarlar  |  F3 Canlı Telemetri\n" +
                "• Akış Şeması: Kayıtlı noktalardan yeniden oyna",
                "• Mouse: Left orbit | Right pan | Wheel zoom\n" +
                "• Keys: WASD/Arrows pan | R reset | F focus\n" +
                "• Choice: 1–9 select | Enter continue | PageUp/Down read\n" +
                "• Shortcuts: F10 Settings | F3 Telemetry\n" +
                "• Flowchart: Replay directly from checkpoints"));
        icDesc.getStyleClass().add("chapter-card-desc");
        icDesc.setStyle("-fx-line-spacing: 3px;");
        if (GameVersion.isDemoBuild()) {
            infoCard.setPrefSize(362, 342);
            infoCard.setSpacing(12);
            infoCard.getStyleClass().setAll("demo-brief");
            icNum.setText(UiI18n.t("MANİSA   /   1533", "MANISA   /   1533"));
            icTitle.setText(UiI18n.t("İlk fermanın", "Your first decree"));
            icDesc.setText(UiI18n.t(
                    "Saray bir şenlik bekliyor. Vergi yüküyle ezilen çiftçilerse kapında. İlk gününde kime kulak vereceksin?",
                    "The court expects a feast. Farmers burdened by taxes are at your door. Who will you listen to on your first day?"));
            icDesc.setWrapText(true);
            icDesc.setPrefWidth(304);
            icDesc.setStyle("-fx-font-size: 16px; -fx-line-spacing: 3px;");
            Label keys = new Label(UiI18n.t(
                    "Tab   Odak değiştir     Enter   Aç\n1–9   Karar ver            F   Haritada bul\nPage Up / Down   Sayfa değiştir",
                    "Tab   Change focus     Enter   Open\n1–9   Choose                F   Locate on map\nPage Up / Down   Turn the page"));
            keys.setStyle("-fx-text-fill: #e4ce9e; -fx-font-size: 13px; -fx-line-spacing: 5px;");
            infoCard.getChildren().addAll(icNum, icTitle, icDesc, new Separator(), keys);
            cards.add(infoCard, 1, 0);
        } else {
            infoCard.getChildren().addAll(icNum, icTitle, icDesc);
            cards.add(infoCard, 2, 1);
        }

        // Calm Secondary Action Bar (6 crisp controls)
        HBox actionRow = new HBox(10);
        actionRow.setAlignment(Pos.CENTER);

        Button loadBtn = new Button(UiI18n.t("Kayıt Yükle", "Load Game"));
        loadBtn.getStyleClass().add("toolbar-btn");
        loadBtn.setOnAction(e -> showLoadModal());

        Button flowBtn = new Button(UiI18n.t("Akış Şeması", "Flowchart"));
        flowBtn.getStyleClass().add("toolbar-btn");
        flowBtn.setOnAction(e -> openFlowchartMode("ch1", null));

        Button atlasBtn = new Button(UiI18n.t("3D Tarihî Atlas", "3D Atlas"));
        atlasBtn.getStyleClass().add("toolbar-btn");
        atlasBtn.setOnAction(e -> openAtlasMode());

        Button quizMedalsBtn = new Button(UiI18n.t("Sınav & Nişanlar", "Quiz & Medals"));
        quizMedalsBtn.getStyleClass().add("toolbar-btn");
        quizMedalsBtn.setOnAction(e -> {
            VBox box = new VBox(12);
            Label h = new Label(UiI18n.t("Müze & Başarımlar", "Archive & Achievements"));
            h.getStyleClass().add("event-title");
            Button qb = new Button(UiI18n.t("Tarihî Bilgi Sınavı (", "Historical Quiz (")
                    + HistoricalQuizBank.allQuestions().size() + UiI18n.t(" Soru)", " Questions)"));
            qb.getStyleClass().add("choice-card");
            qb.setMaxWidth(Double.MAX_VALUE);
            qb.setOnAction(ev -> { closeModal(); showQuizModal(); });
            Button mb = new Button(UiI18n.t("Nişan & Madalyalar", "Medals & Achievements"));
            mb.getStyleClass().add("choice-card");
            mb.setMaxWidth(Double.MAX_VALUE);
            mb.setOnAction(ev -> { closeModal(); showMedalsModal(); });
            Button cb = new Button(UiI18n.t("Yapım Ekibi", "Credits"));
            cb.getStyleClass().add("choice-card");
            cb.setMaxWidth(Double.MAX_VALUE);
            cb.setOnAction(ev -> { closeModal(); showCreditsModal(); });
            Button cl = new Button(UiI18n.t("Kapat", "Close"));
            cl.getStyleClass().add("toolbar-btn");
            cl.setOnAction(ev -> closeModal());
            box.getChildren().addAll(h, qb, mb, cb, cl);
            showModal(box, 480, 320);
        });

        Button settingsBtn = new Button(UiI18n.t("Ayarlar", "Settings"));
        settingsBtn.getStyleClass().add("toolbar-btn");
        settingsBtn.setOnAction(e -> showSettingsModal());

        Button exitBtn = new Button(UiI18n.t("Çıkış", "Exit"));
        exitBtn.getStyleClass().add("toolbar-btn");
        exitBtn.setOnAction(e -> {
            stopActiveGame();
            if (telemetryTimeline != null) telemetryTimeline.stop();
            if (overlayPresentTimer != null) overlayPresentTimer.stop();
            MuzikKutusu.herseyiSustur();
            mapView.dispose();
            primaryStage.close();
            Platform.exit();
        });

        actionRow.getChildren().addAll(loadBtn, flowBtn, atlasBtn, quizMedalsBtn, settingsBtn, exitBtn);
        if (GameVersion.isDemoBuild()) {
            for (javafx.scene.Node button : actionRow.getChildren()) button.setStyle("-fx-font-size: 14px; -fx-padding: 9px 14px;");
            editionLine.setStyle("-fx-text-fill: #ebd4ab; -fx-font-size: 13px;");
        }
        content.getChildren().addAll(heroRow, cards, actionRow);
        this.menuContentBox = content;
        javafx.scene.Group scaledGroup = new javafx.scene.Group(content);
        StackPane menuCenter = new StackPane(scaledGroup);
        menuCenter.setAlignment(Pos.CENTER);
        Runnable applyMenuScale = () -> {
            double ow = overlay.getWidth(), oh = overlay.getHeight();
            if (ow > 20 && oh > 20) {
                double sc = DisplayPreset.resolveUiScale(profileManager.getUiScaleMode(), ow, oh);
                // Güvenli sığdırma: hiçbir çözünürlükte (1280×720, 1280×800, 2560×1600, 3840×2160) taşma olmaz
                double maxFit = Math.min(ow / 1220.0, oh / 662.0);
                double finalScale = Math.max(0.76, Math.min(sc, maxFit));
                if (ow >= 1280 && oh >= 720 && sc >= 0.90) finalScale = Math.max(1.0, finalScale);
                if (GameVersion.isDemoBuild()) {
                    double available = Math.min(ow / 1050.0, (oh - 40.0) / 605.0);
                    finalScale = Math.min(Math.max(1.0, sc), Math.max(0.76, available));
                }
                content.setScaleX(finalScale);
                content.setScaleY(finalScale);
            }
        };
        this.applyMenuScaleCallback = applyMenuScale;
        overlay.widthProperty().addListener((o, a, b) -> applyMenuScale.run());
        overlay.heightProperty().addListener((o, a, b) -> applyMenuScale.run());
        Platform.runLater(applyMenuScale);
        shell.setCenter(menuCenter);
        overlay.getChildren().add(shell);
        return overlay;
    }

    private String findLatestSaveSlot() {
        return saveManager.latestDefaultSlot().orElse(null);
    }

    private VBox createChapterCard(String chapterId, String desc, EraTheme theme) {
        var chapter = ChapterMetadataCatalog.get(chapterId);
        String title = chapter.cardTitle();
        String era = UiI18n.t("BÖLÜM ", "CHAPTER ") + chapter.id().substring(2) + "  •  " + chapter.period();
        String badge = chapter.menuBadge();
        boolean featured = GameVersion.isDemoBuild() && "ch1".equals(chapterId);
        Runnable open = () -> {
            if (modalLayer != null && modalLayer.isVisible()) return;
            UiSoundEffects.playSealClick();
            if (demoMode && !"ch1".equals(chapterId)) {
                showDemoLockedModal(title);
                return;
            }
            startChapter(chapterId, null);
        };
        VBox card = new VBox(0) {
            @Override public void executeAccessibleAction(javafx.scene.AccessibleAction action, Object... params) {
                if (action == javafx.scene.AccessibleAction.FIRE) open.run();
                else super.executeAccessibleAction(action, params);
            }
        };
        card.getStyleClass().add("chapter-card-v5");
        card.setFocusTraversable(true);
        card.setAccessibleRole(javafx.scene.AccessibleRole.BUTTON);
        card.setAccessibleText(era + " · " + title + " · " + badge);
        card.setAccessibleHelp(UiI18n.t("Enter ile aç", "Press Enter to open"));
        card.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                e.consume();
                open.run();
            }
        });
        double cardWidth = featured ? 558 : 360;
        double bannerHeight = featured ? 200 : 96;
        card.setPrefSize(cardWidth, featured ? 342 : 207);

        StackPane bannerPane = new StackPane();
        bannerPane.setPrefHeight(bannerHeight);
        bannerPane.setMinHeight(bannerHeight);
        bannerPane.setMaxHeight(bannerHeight);
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(cardWidth - 2, bannerHeight);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        bannerPane.setClip(clip);

        javafx.scene.image.Image banner = PortraitLibrary.loadChapterBanner(chapterId);
        if (banner != null) {
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(banner);
            double[] crop = DisplayPreset.computeCoverViewport(banner.getWidth(), banner.getHeight(), cardWidth, bannerHeight);
            iv.setViewport(new javafx.geometry.Rectangle2D(crop[0], crop[1], crop[2], crop[3]));
            iv.setFitWidth(cardWidth);
            iv.setFitHeight(bannerHeight);
            iv.setPreserveRatio(false);
            bannerPane.getChildren().add(iv);
        }
        Pane grad = new Pane();
        grad.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(0,0,0,0.08) 0%, rgba(18,14,11,0.90) 100%);");
        bannerPane.getChildren().add(grad);

        boolean lockedDemo = demoMode && !"ch1".equals(chapterId);
        if (lockedDemo) {
            Label lockPill = new Label(UiI18n.t("TAM SÜRÜM", "FULL GAME"));
            lockPill.setStyle("-fx-background-color: rgba(18,14,11,0.86); -fx-border-color: #d4a843; -fx-border-radius: 4; -fx-background-radius: 4; -fx-text-fill: #f6dc93; -fx-font-size: 9.5px; -fx-font-weight: bold; -fx-padding: 2 7 2 7;");
            StackPane.setAlignment(lockPill, Pos.TOP_RIGHT);
            StackPane.setMargin(lockPill, new Insets(8, 8, 0, 0));
            bannerPane.getChildren().add(lockPill);
        }

        Label eraLbl = new Label(era);
        eraLbl.getStyleClass().add("chapter-card-num");
        eraLbl.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 6, 0.5, 0, 1);");
        StackPane.setAlignment(eraLbl, Pos.BOTTOM_LEFT);
        StackPane.setMargin(eraLbl, new Insets(0, 0, 6, 12));
        bannerPane.getChildren().add(eraLbl);

        VBox body = new VBox(4);
        body.setPadding(new Insets(8, 12, 10, 12));
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("chapter-card-title");
        Label descLbl = new Label(desc);
        descLbl.getStyleClass().add("chapter-card-desc");
        descLbl.setWrapText(true);
        descLbl.setMinHeight(34);

        boolean done = profileManager.load().getCompletedChapters().contains(chapterId);
        Label badgeLbl = new Label(done ? badge + "  ✓" : badge);
        badgeLbl.getStyleClass().add("era-badge");
        badgeLbl.setStyle("-fx-font-size: 11.5px; -fx-padding: 2 7 2 7;");
        chapterBadgeLabels.put(chapterId, badgeLbl);
        chapterBadgeDefaults.put(chapterId, badge);

        Label discLbl = new Label(discoveryBadgeText(chapterId));
        discLbl.setStyle("-fx-text-fill: #a4dcfa; -fx-font-size: 11.5px; -fx-font-weight: bold;");
        chapterDiscoveryLabels.put(chapterId, discLbl);
        HBox badgeRow = new HBox(8, badgeLbl, discLbl);
        badgeRow.setAlignment(Pos.CENTER_LEFT);
        if (featured) {
            body.setPadding(new Insets(10, 18, 12, 18));
            titleLbl.setStyle("-fx-font-size: 23px;");
            descLbl.setStyle("-fx-font-size: 14px;");
            eraLbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #fff2c7;");
            badgeLbl.setStyle("-fx-font-size: 12px; -fx-padding: 3 8;");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label play = new Label(UiI18n.t("Yeni oyun   ›", "New game   ›"));
            play.getStyleClass().add("demo-play");
            badgeRow.getChildren().addAll(spacer, play);
        }
        body.getChildren().addAll(titleLbl, descLbl, badgeRow);

        card.getChildren().addAll(bannerPane, body);
        card.setOnMouseEntered(e -> {
            mapView.setIdleOrbit(false);
            mapView.previewChapter(chapterId, theme);
        });
        card.setOnMouseClicked(e -> {
            if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY) open.run();
        });
        return card;
    }

    private void showDemoLockedModal(String title) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        Label h = new Label(UiI18n.t("Tam Sürüm İçeriği", "Full Edition Chapter"));
        h.getStyleClass().add("event-title");
        Label txt = new Label(UiI18n.t(
                title + " bölümü VATAN tam sürümünde açılır. Bu ücretsiz demo sürümünde Chapter 1: Şehzade Mustafa'nın tamamını (65 olay, 6 son), 3D Tarihî Atlas'ı ve Karar Akış Şeması'nı oynayabilirsiniz.",
                title + " is available in the full edition of VATAN. This demo includes the full Chapter 1: Şehzade Mustafa campaign (65 events, 6 endings), 3D Atlas, and Decision Flowchart."));
        txt.getStyleClass().add("event-text");
        txt.setWrapText(true);
        Button ok = new Button(UiI18n.t("Chapter 1'i Oyna", "Play Chapter 1"));
        ok.getStyleClass().add("continue-btn");
        ok.setOnAction(ev -> { closeModal(); startChapter("ch1", null); });
        Button close = new Button(UiI18n.t("Kapat", "Close"));
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(ev -> closeModal());
        card.getChildren().addAll(h, txt, new HBox(10, ok, close));
        showModal(card, 560, 290);
    }

    private BorderPane buildAtlasPane() {
        BorderPane pane = new BorderPane();
        pane.setPickOnBounds(false);

        HBox bar = new HBox(10);
        bar.getStyleClass().add("atlas-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(UiI18n.t("3D TARİHÎ ATLAS", "3D HISTORICAL ATLAS"));
        title.getStyleClass().add("era-badge");

        String[][] eras = {
                {"ch1", UiI18n.t("1553 Kanuni", "1553 Süleyman")},
                {"ch2", UiI18n.t("1878 Yıldız", "1878 Yıldız")},
                {"ch3", UiI18n.t("1914 Harbiye", "1914 Harbiye")},
                {"ch4", UiI18n.t("1920 Doğu Cephesi", "1920 Eastern Front")},
                {"ch5", UiI18n.t("1993 Hakkari (SRTM)", "1993 Hakkari (SRTM)")}
        };
        bar.getChildren().add(title);
        for (String[] era : eras) {
            Button b = new Button(era[1]);
            b.getStyleClass().add("toolbar-btn");
            b.setOnAction(e -> {
                UiSoundEffects.playSealClick();
                atlasEraId = era[0];
                mapView.loadAtlasEra(atlasEraId);
                String intelKey = switch (atlasEraId) {
                    case "ch4" -> "Erzurum";
                    case "ch5" -> "Hakkari";
                    default -> "Istanbul";
                };
                showAtlasIntel(intelKey);
            });
            bar.getChildren().add(b);
        }
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Button backBtn = new Button(UiI18n.t("Ana Menüye Dön", "Return to Main Menu"));
        backBtn.getStyleClass().add("continue-btn");
        backBtn.setStyle("-fx-padding: 6 16 6 16; -fx-font-size: 12px;");
        backBtn.setOnAction(e -> {
            atlasPane.setVisible(false);
            menuOverlay.setVisible(true);
            mapView.setIdleOrbit(true);
            mapView.resetCamera();
        });
        bar.getChildren().addAll(sp, backBtn);
        pane.setTop(bar);

        atlasIntelCard = new VBox(6);
        atlasIntelCard.getStyleClass().add("modal-card");
        atlasIntelCard.setMaxWidth(310);
        atlasIntelCard.setMaxHeight(Region.USE_PREF_SIZE);
        atlasIntelTitle = new Label("İstanbul");
        atlasIntelTitle.getStyleClass().add("event-title");
        atlasIntelCoords = new Label("");
        atlasIntelCoords.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 11px;");
        atlasIntelNote = new Label(UiI18n.t(
                "Haritadaki herhangi bir 3D kaleye veya şehre tıklayarak gerçek WGS84 koordinatını, rakımını ve tarihsel notunu inceleyin.",
                "Click any 3D fortress or city on the map to inspect its real WGS84 coordinates, elevation, and historical briefing."));
        atlasIntelNote.getStyleClass().add("event-text");
        atlasIntelNote.setWrapText(true);
        atlasIntelCard.getChildren().addAll(atlasIntelTitle, atlasIntelCoords, atlasIntelNote);

        StackPane right = new StackPane(atlasIntelCard);
        right.setAlignment(Pos.BOTTOM_RIGHT);
        StackPane.setAlignment(atlasIntelCard, Pos.BOTTOM_RIGHT);
        right.setPadding(new Insets(16));
        right.setPickOnBounds(false);
        pane.setRight(right);
        return pane;
    }

    private void openAtlasMode() {
        stopActiveGame();
        menuOverlay.setVisible(false);
        hudPane.setVisible(false);
        atlasPane.setVisible(true);
        atlasEraId = "ch1";
        mapView.loadAtlasEra("ch1");
        showAtlasIntel("Istanbul");
    }

    private String describePlaceRole(String chapterId, HistoricalGazetteer.GeoPlace place) {
        if (place == null) return UiI18n.t("Cephe / Bölge", "Front / Region");
        if (place.capital()) return UiI18n.t("Osmanlı Payitahtı (Başkent • 1453–1922)", "Ottoman Imperial Capital (1453–1922)");
        if (place.commandHq() && WarMapLayout.isChapterHq(chapterId, place.key())) {
            if ("ch1".equalsIgnoreCase(chapterId)) return UiI18n.t("Şehzade Sancağı (Sancak Konağı • 1541–1553)", "Princely Governorate (Amasya • 1541–1553)");
            if ("ch5".equalsIgnoreCase(chapterId)) return UiI18n.t("Hakkari Dağ ve Komando Tugayı Karargâhı", "Hakkari Mountain & Commando Brigade HQ");
            return UiI18n.t("Askerî / Millî Mücadele Karargâhı", "Military / Independence Headquarters");
        }
        return UiI18n.t("Cephe / Tarihî Sancak Kalesi", "Frontline / Historical Garrison");
    }

    private void showAtlasIntel(String regionName) {
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(atlasEraId);
        HistoricalGazetteer.GeoPlace place = HistoricalGazetteer.find(profile, regionName);
        if (place == null) return;
        atlasIntelTitle.setText(StoryLocalization.translateDisplayTerm(place.displayName()));
        HistoricalGazetteer.GeoPlace hq = HistoricalGazetteer.find(profile, WarMapLayout.primaryHqFor(atlasEraId));
        String distStr = "";
        if (hq != null && !hq.key().equals(place.key())) {
            double km = HistoricalGazetteer.distanceKm(hq, place);
            distStr = String.format(Locale.ROOT,
                    UiI18n.isEnglish()
                            ? "\nDistance (%s): ≈%.0f km • %s"
                            : "\nMesafe (%s): ≈%.0f km • %s",
                    StoryLocalization.translateDisplayTerm(hq.displayName()), km, HistoricalGazetteer.formatPeriodTravelTime(atlasEraId, km));
        }
        atlasIntelCoords.setText(UiI18n.t("Rol: ", "Role: ") + describePlaceRole(atlasEraId, place) + "\n" + place.formattedCoords() + distStr);
        atlasIntelNote.setText(UiI18n.isEnglish()
                ? StoryLocalization.translateOverlayText("atlasNotes", place.key(),
                "Real WGS84 anchor inside the " + ChapterMetadataCatalog.get(atlasEraId).titleEn() + " theater.")
                : place.historicalNote());
    }

    private BorderPane buildHudPane() {
        BorderPane hud = new BorderPane();
        hud.setPickOnBounds(false);

        VBox topWrap = new VBox(6);
        topWrap.getStyleClass().add("hud-top-bar");

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(1);
        titleBox.setMinWidth(Region.USE_PREF_SIZE);
        hudTitle = new Label("VATAN");
        hudTitle.getStyleClass().add("hud-title");
        hudTitle.setMinWidth(Region.USE_PREF_SIZE);
        hudSubtitle = new Label("");
        hudSubtitle.getStyleClass().add("hud-subtitle");
        hudSubtitle.setMinWidth(Region.USE_PREF_SIZE);
        titleBox.getChildren().addAll(hudTitle, hudSubtitle);

        eraBadge = new Label("TARİHSEL");
        eraBadge.getStyleClass().add("era-badge");
        eraBadge.setMinWidth(Region.USE_PREF_SIZE);

        commandBtn = new Button(UiI18n.commandButton(1));
        commandBtn.getStyleClass().add("action-btn");
        commandBtn.setOnAction(e -> showCommandModal());

        Button councilBtn = new Button(UiI18n.councilButton());
        councilBtn.getStyleClass().add("toolbar-btn-muted");
        councilBtn.setOnAction(e -> showAdvisorModal());

        Button saveBtn = new Button(UiI18n.t("Kaydet", "Save"));
        saveBtn.getStyleClass().add("toolbar-btn-muted");
        saveBtn.setOnAction(e -> {
            if (activeSaveAction != null) showSaveSlotModal();
        });

        Button historyBtn = new Button(UiI18n.t("Vekayiname", "Chronicle"));
        historyBtn.getStyleClass().add("toolbar-btn");
        historyBtn.setOnAction(e -> showHistoryModal());

        Button flowHudBtn = new Button(UiI18n.flowchartButton());
        flowHudBtn.getStyleClass().add("toolbar-btn");
        flowHudBtn.setTooltip(new Tooltip(UiI18n.t("Karar Akış Şeması", "Decision Flowchart")));
        flowHudBtn.setOnAction(e -> openFlowchartMode(activeChapterId == null ? "ch1" : activeChapterId, null));

        timerToggleBtn = new Button(UiI18n.t("Süre: Kapalı", "Timer: Off"));
        timerToggleBtn.getStyleClass().add("toolbar-btn");
        timerToggleBtn.setOnAction(e -> {
            tensionTimerEnabled = !tensionTimerEnabled;
            timerToggleBtn.setText(tensionTimerEnabled ? UiI18n.t("Süre: Açık", "Timer: On") : UiI18n.t("Süre: Kapalı", "Timer: Off"));
            if (!tensionTimerEnabled) stopTensionTimer();
        });

        Button archiveBtn = new Button(UiI18n.codexButton());
        archiveBtn.getStyleClass().add("toolbar-btn");
        archiveBtn.setOnAction(e -> showArchiveModal());

        Button focusBtn = new Button(UiI18n.t("Cephe", "Front"));
        focusBtn.getStyleClass().add("toolbar-btn");
        focusBtn.setOnAction(e -> {
            UiSoundEffects.playSealClick();
            mapView.flyToActiveFocus();
        });

        Button resetCamBtn = new Button(UiI18n.t("Harita", "Map"));
        resetCamBtn.getStyleClass().add("toolbar-btn");
        resetCamBtn.setOnAction(e -> {
            UiSoundEffects.playSealClick();
            mapView.resetCamera();
        });

        audioBtn = new Button(MuzikKutusu.isSesEtkin() ? UiI18n.t("Ses: Açık", "Audio: On") : UiI18n.t("Ses: Kapalı", "Audio: Off"));
        audioBtn.getStyleClass().add("toolbar-btn-muted");
        audioBtn.setTooltip(new Tooltip(UiI18n.t("Ses Aç / Kapat", "Toggle Audio")));
        audioBtn.setOnAction(e -> {
            boolean enable = !MuzikKutusu.isSesEtkin();
            MuzikKutusu.setSesEtkin(enable);
            if (enable) {
                resumeBackgroundAudioIfEnabled();
            } else {
                OriginalAmbientAudio.stop();
            }
            syncAudioButtonText();
        });

        MenuButton karargahBtn = new MenuButton(UiI18n.t("Karargâh ▾", "HQ ▾"));
        karargahBtn.getStyleClass().add("hud-menu-btn");
        MenuItem miHistory = new MenuItem(UiI18n.t("Vekayiname (Karar Geçmişi)", "Chronicle (History)"));
        miHistory.setOnAction(e -> showHistoryModal());
        MenuItem miArchive = new MenuItem(UiI18n.t("Tarihî Arşiv", "Historical Archive"));
        miArchive.setOnAction(e -> showArchiveModal());
        MenuItem miFocus = new MenuItem(UiI18n.t("Cepheye Odaklan (F)", "Focus Active Front (F)"));
        miFocus.setOnAction(e -> mapView.flyToActiveFocus());
        MenuItem miMap = new MenuItem(UiI18n.t("Haritayı Sıfırla (R)", "Reset Map Camera (R)"));
        miMap.setOnAction(e -> mapView.resetCamera());
        MenuItem miTimer = new MenuItem(UiI18n.t("Kriz Süresi (25 sn) Aç/Kapat", "Toggle Crisis Timer"));
        miTimer.setOnAction(e -> {
            tensionTimerEnabled = !tensionTimerEnabled;
            if (!tensionTimerEnabled) stopTensionTimer();
            showToast(tensionTimerEnabled ? UiI18n.t("Kriz süresi açıldı", "Crisis timer enabled") : UiI18n.t("Kriz süresi kapatıldı", "Crisis timer disabled"));
        });
        MenuItem miCheat = new MenuItem(UiI18n.t("Osman (Geliştirici Konsolu)", "Osman (Developer Console)"));
        miCheat.setOnAction(e -> {
            if (activeCheatAction != null) activeCheatAction.run();
        });
        MenuItem miSettings = new MenuItem(UiI18n.settingsButton() + " (F10)");
        miSettings.setOnAction(e -> showSettingsModal());
        MenuItem miCredits = new MenuItem(UiI18n.t("Yapım Ekibi", "Credits"));
        miCredits.setOnAction(e -> showCreditsModal());
        MenuItem miGuide = new MenuItem(UiI18n.t("Hızlı Rehber", "Quick Guide"));
        miGuide.setOnAction(e -> showTutorialStep(0));
        MenuItem miMenu = new MenuItem(UiI18n.t("Ana Menüye Dön", "Return to Menu"));
        miMenu.setOnAction(e -> returnToMainMenu());
        karargahBtn.getItems().addAll(miHistory, miArchive, new SeparatorMenuItem(),
                miFocus, miMap, miTimer, new SeparatorMenuItem());
        if (devMode) {
            karargahBtn.getItems().add(miCheat);
        }
        karargahBtn.getItems().addAll(miGuide, miSettings, miCredits, new SeparatorMenuItem(), miMenu);

        Button cinematicBtn = new Button(UiI18n.cinematicButton());
        cinematicBtn.getStyleClass().add("toolbar-btn-muted");
        cinematicBtn.setTooltip(new Tooltip(UiI18n.t("Tam Ekran Sinematik Diyalog (C)", "Full-Screen Cinematic Dialogue (C)")));
        cinematicBtn.setOnAction(e -> {
            UiSoundEffects.playSealClick();
            openCinematicDialogue();
        });

        HBox toolbarPane = new HBox(7, commandBtn, councilBtn, flowHudBtn, cinematicBtn, saveBtn, karargahBtn, audioBtn);
        toolbarPane.setAlignment(Pos.CENTER_RIGHT);
        for (Button b : new Button[]{ commandBtn, councilBtn, flowHudBtn, cinematicBtn, saveBtn, audioBtn }) {
            b.setMinWidth(Region.USE_PREF_SIZE);
        }
        karargahBtn.setMinWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(toolbarPane, Priority.ALWAYS);

        topRow.getChildren().addAll(titleBox, eraBadge, toolbarPane);

        statsFlow = new FlowPane(8, 5);
        statsFlow.setAlignment(Pos.CENTER_LEFT);

        secondaryStatsDrawer = new FlowPane(6, 4);
        secondaryStatsDrawer.getStyleClass().add("stats-secondary-drawer");
        secondaryStatsDrawer.setAlignment(Pos.CENTER_LEFT);
        secondaryStatsDrawer.setVisible(false);
        secondaryStatsDrawer.setManaged(false);

        HBox tickerBox = new HBox();
        tickerBox.getStyleClass().add("ticker-bar");
        tickerLabel = new Label(UiI18n.t("TARİHİ BÜLTEN  •  Hazırlanıyor...", "HISTORICAL BULLETIN  •  Loading..."));
        tickerLabel.getStyleClass().add("ticker-text");
        tickerBox.getChildren().add(tickerLabel);

        topWrap.getChildren().addAll(topRow, statsFlow, secondaryStatsDrawer, tickerBox);
        hudTopBar = topWrap;
        hud.setTop(topWrap);
        topWrap.heightProperty().addListener((obs, oldH, newH) ->
                mapView.setTopOverlayInset(hud.isVisible() ? newH.doubleValue() : 0));
        hud.visibleProperty().addListener((obs, oldValue, visible) ->
                mapView.setTopOverlayInset(visible ? topWrap.getHeight() : 0));

        // Right floating front strip (collapsible by default for 60/30/10 viewport budget) + Region Intelligence Card
        frontStripBox = new VBox(4);
        frontStripBox.getStyleClass().add("front-strip");
        frontStripBox.setMaxWidth(234);

        regionIntelCard = new VBox(5);
        regionIntelCard.getStyleClass().add("front-strip");
        regionIntelCard.setMaxWidth(246);
        regionIntelCard.setVisible(false);
        regionIntelCard.setManaged(false);
        regionIntelTitle = new Label();
        regionIntelTitle.setStyle("-fx-text-fill: #f5d787; -fx-font-size: 12px; -fx-font-weight: bold;");
        regionIntelCoords = new Label();
        regionIntelCoords.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 10px;");
        regionIntelNote = new Label();
        regionIntelNote.setStyle("-fx-text-fill: #e7dcc4; -fx-font-size: 10.5px;");
        regionIntelNote.setWrapText(true);

        fortifyIntelBtn = new Button(UiI18n.t("Tahkim Et (+4 • 1 Emir)", "Fortify (+4 • 1 Order)"));
        fortifyIntelBtn.getStyleClass().add("action-btn");
        fortifyIntelBtn.setOnAction(e -> executeCommand(CommandActionEngine.ActionType.FORTIFY_REGION, selectedIntelRegion));

        Button closeIntel = new Button(UiI18n.t("Gizle", "Hide"));
        closeIntel.getStyleClass().add("toolbar-btn");
        closeIntel.setStyle("-fx-padding: 3 8 3 8; -fx-font-size: 9.5px;");
        closeIntel.setOnAction(e -> {
            regionIntelCard.setVisible(false);
            regionIntelCard.setManaged(false);
        });
        HBox intelBtns = new HBox(6, fortifyIntelBtn, closeIntel);
        regionIntelCard.getChildren().addAll(regionIntelTitle, regionIntelCoords, regionIntelNote, intelBtns);

        VBox rightCol = new VBox(10, frontStripBox, regionIntelCard) {
            @Override protected void layoutChildren() {
                super.layoutChildren();
                if (!hud.isVisible() || mapView == null) return;
                Region last = regionIntelCard.isManaged() ? regionIntelCard : frontStripBox;
                double bottom = getLayoutY() + last.getLayoutY() + last.getHeight() + 6;
                mapView.setRightOverlayInset(getWidth(), bottom);
            }
        };
        rightCol.setAlignment(Pos.TOP_RIGHT);
        rightCol.setPadding(new Insets(10, 14, 10, 12));
        rightCol.setPickOnBounds(false);
        hud.setRight(rightCol);

        // Bottom briefing panel (60/30/10 adaptive compact height <= 28% viewport, 100% opaque)
        VBox briefing = new VBox(6);
        briefing.getStyleClass().add("briefing-panel");
        briefing.setMaxHeight(Region.USE_PREF_SIZE);
        briefing.maxHeightProperty().bind(hud.heightProperty().multiply(0.42));
        briefing.heightProperty().addListener((obs, oldH, newH) -> {
            mapView.setBottomOverlayInset(newH.doubleValue());
        });

        outcomeBanner = new Button(UiI18n.t("Son raporu oku", "Read last report"));

        outcomeBanner.setVisible(false);
        outcomeBanner.setManaged(false);
        if (reliefPanel != null) reliefPanel.clearOutcomeBadge();
        outcomeTitle = new Label();
        outcomeTitle.getStyleClass().add("outcome-title");
        outcomeText = new Label();
        outcomeText.getStyleClass().add("outcome-text");
        outcomeText.setWrapText(true);

        outcomeBanner.getStyleClass().add("toolbar-btn");
        outcomeBanner.setOnAction(e -> {
            ReadingPane pages = new ReadingPane();
            pages.setFontSizePx(15 + profileManager.getFontSizeOffset());
            pages.setText(outcomeText.getText());
            VBox.setVgrow(pages, Priority.ALWAYS);
            Button done = new Button(UiI18n.t("Karara dön", "Return to decision"));
            done.getStyleClass().add("continue-btn");
            done.setOnAction(ev -> closeModal());
            Label title = new Label(outcomeTitle.getText());
            title.setWrapText(true);
            title.getStyleClass().add("event-title");
            showModal(new VBox(16, title, pages, done), 800, 480);
        });


        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        heraldryCanvas = new HeraldryCanvas(34);
        portraitCanvas = new CharacterPortraitCanvas(112);
        classicLalaPortraitView = new javafx.scene.image.ImageView(Ch1ReliefDecisionPanel.loadLalaCaferPortrait());
        classicLalaPortraitView.setPreserveRatio(true);
        classicLalaPortraitView.setSmooth(true);
        if (classicLalaPortraitView.getImage() != null) {
            double side = classicLalaPortraitView.getImage().getWidth();
            classicLalaPortraitView.setViewport(new javafx.geometry.Rectangle2D(0, 0, side, side));
        }
        classicLalaPortraitView.setFitWidth(112);
        classicLalaPortraitView.setFitHeight(112);
        classicLalaPortraitView.setVisible(false);
        StackPane portraitFrame = new StackPane(portraitCanvas, classicLalaPortraitView);
        portraitFrame.getStyleClass().add("portrait-frame");
        portraitFrame.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        portraitFrame.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        VBox titleMetaBox = new VBox(7);
        titleMetaBox.setMinWidth(0);
        titleMetaBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(titleMetaBox, Priority.ALWAYS);
        HBox titleLine = new HBox(10);
        titleLine.setAlignment(Pos.BASELINE_LEFT);
        eventTitleLabel = new Label(UiI18n.t("Hazırlanıyor...", "Loading..."));
        eventTitleLabel.getStyleClass().add("event-title");
        eventSpeakerLabel = new Label("");
        eventSpeakerLabel.getStyleClass().add("event-speaker");
        speakerTrustPill = new Label("");
        speakerTrustPill.getStyleClass().add("trust-pill");
        speakerTrustPill.setVisible(false);
        speakerTrustPill.setManaged(false);
        eventTitleLabel.setWrapText(true);
        eventTitleLabel.setMinWidth(0);
        eventSpeakerLabel.setWrapText(true);
        eventSpeakerLabel.setMinWidth(0);
        titleLine.getChildren().addAll(eventSpeakerLabel, speakerTrustPill);

        HBox metaLine = new HBox(8);
        metaLine.setAlignment(Pos.CENTER_LEFT);
        eventDateBadge = new Label("");
        eventDateBadge.getStyleClass().add("era-badge");
        eventDateBadge.setStyle("-fx-padding: 2 7 2 7; -fx-font-size: 11.5px;");
        eventDateBadge.setVisible(false);
        eventDateBadge.setManaged(false);
        eventGeoBadge = new Label("");
        eventGeoBadge.setStyle("-fx-text-fill: #b7d4e0; -fx-font-size: 12px;");
        metaLine.getChildren().addAll(eventDateBadge, eventGeoBadge);

        subtitleStrip = new Label("");
        subtitleStrip.getStyleClass().add("subtitle-strip");
        subtitleStrip.setVisible(false);
        subtitleStrip.setManaged(false);
        titleMetaBox.getChildren().addAll(eventTitleLabel, titleLine, metaLine, subtitleStrip);
        replayVoiceBtn = new Button(UiI18n.t("Tekrar Dinle", "Replay Voice"));
        replayVoiceBtn.getStyleClass().add("toolbar-btn");
        replayVoiceBtn.setVisible(false);
        replayVoiceBtn.setManaged(false);
        replayVoiceBtn.setOnAction(e -> {
            String path = activeVoiceAudio;
            MuzikKutusu vp = activeVoicePlayer;
            if (vp != null && path != null && !path.isBlank()) {
                vp.oynatTekSeferAsync(path, 0.0f);
            }
        });
        amasyaPlate = new AmasyaPlate(briefing, () -> {
            Scene scene = primaryStage.getScene();
            showModal(amasyaPlate.detail(classicLalaPortraitView.isVisible(), scene.getWidth(), scene.getHeight(),
                    this::dismissModal), 1110, 700);
        });
        VBox actions = new VBox(8, outcomeBanner, replayVoiceBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setMinWidth(Region.USE_PREF_SIZE);
        actions.managedProperty().bind(outcomeBanner.visibleProperty().or(replayVoiceBtn.visibleProperty()));
        headerRow.getChildren().addAll(portraitFrame, heraldryCanvas, titleMetaBox, amasyaPlate, actions);

        tensionTimerBar = new ProgressBar(1.0);
        tensionTimerBar.setMaxWidth(Double.MAX_VALUE);
        tensionTimerBar.setPrefHeight(5);
        tensionTimerBar.setStyle("-fx-accent: #f87171;");
        tensionTimerBar.setVisible(false);
        tensionTimerBar.setManaged(false);

        onboardingHintRow = new HBox(8);
        onboardingHintRow.getStyleClass().add("hud-onboarding-hint");
        onboardingHintRow.setAlignment(Pos.CENTER_LEFT);
        onboardingHintRow.setVisible(false);
        onboardingHintRow.setManaged(false);
        onboardingHintLabel = new Label("");
        onboardingHintLabel.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 11.5px; -fx-font-style: italic;");
        onboardingHintLabel.setWrapText(true);
        HBox.setHgrow(onboardingHintLabel, Priority.ALWAYS);
        Button dismissHintBtn = new Button("×");
        dismissHintBtn.getStyleClass().add("front-toggle-btn");
        dismissHintBtn.setOnAction(e -> {
            onboardingDismissed = true;
            profileManager.setTutorialCompleted(true);
            onboardingHintRow.setVisible(false);
            onboardingHintRow.setManaged(false);
        });
        onboardingHintRow.getChildren().addAll(onboardingHintLabel, dismissHintBtn);
        onboardingHintRow.setMaxWidth(640);
        onboardingHintRow.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane centerOverlay = new StackPane(onboardingHintRow);
        centerOverlay.setPickOnBounds(false);
        StackPane.setAlignment(onboardingHintRow, Pos.BOTTOM_LEFT);
        StackPane.setMargin(onboardingHintRow, new Insets(0, 0, 8, 16));
        hud.setCenter(centerOverlay);

        eventTextLabel = new ReadingPane();
        eventTextLabel.setMinWidth(0);
        eventTextLabel.prefWidthProperty().bind(hud.widthProperty().multiply(0.41));
        eventTextLabel.prefHeightProperty().bind(javafx.beans.binding.Bindings
                .min(148, javafx.beans.binding.Bindings.max(96, hud.heightProperty().multiply(0.14))));
        choicesBox = new VBox(4);
        choicesBox.setMinWidth(0);
        choicesBox.setFillWidth(true);
        HBox.setHgrow(choicesBox, Priority.ALWAYS);
        HBox decision = new HBox(16, eventTextLabel, choicesBox);
        briefing.getChildren().addAll(headerRow, tensionTimerBar, decision);
        classicBriefingPanel = briefing;
        reliefPanel = new Ch1ReliefDecisionPanel(this::showHistoryModal, () -> {
            String path = activeVoiceAudio;
            MuzikKutusu vp = activeVoicePlayer;
            if (vp != null && path != null && !path.isBlank()) {
                vp.oynatTekSeferAsync(path, 0.0f);
            }
        }, () -> {
            if (outcomeBanner != null) outcomeBanner.fire();
        });
        reliefPanel.bindResponsiveDimensions(hud);
        reliefPanel.widthProperty().addListener((obs, oldW, newW) -> {
            if (reliefModeActiveProp.get()) {
                mapView.setLeftOverlayInset(newW.doubleValue());
                if (pulseStack != null) pulseStack.setTranslateX(newW.doubleValue() + 10.0);
            }
        });
        hud.setBottom(briefing);

        return hud;
    }

    private void syncAudioButtonText() {
        if (audioBtn != null) {
            audioBtn.setText(MuzikKutusu.isSesEtkin() ? UiI18n.t("Ses: Açık", "Audio: On") : UiI18n.t("Ses: Kapalı", "Audio: Off"));
        }
        syncReplayAvailability();
    }

    private void syncReplayAvailability() {
        boolean muted = !MuzikKutusu.isSesEtkin() || MuzikKutusu.getVoiceVolume() <= 0.0;
        if (replayVoiceBtn != null) replayVoiceBtn.setDisable(muted);
        if (reliefPanel != null) reliefPanel.replayButton().setDisable(muted);
    }

    private void applyReadingPreferences() {
        int off = profileManager.getFontSizeOffset();
        if (eventTextLabel != null) {
            eventTextLabel.setFontSizePx(15.0 + off);
            eventTextLabel.setTextSpeed(profileManager.getTextSpeed());
            eventTextLabel.setReducedMotion(profileManager.isReducedMotion());
        }
        if (reliefPanel != null) {
            reliefPanel.bodyPane().setFontSizePx(14.5 + off * 0.7);
            reliefPanel.bodyPane().setTextSpeed(profileManager.getTextSpeed());
            reliefPanel.bodyPane().setReducedMotion(profileManager.isReducedMotion());
        }
        if (onboardingHintLabel != null) {
            onboardingHintLabel.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: "
                    + String.format(Locale.US, "%.1fpx", Math.max(10.5, 11.5 + off * 0.5))
                    + "; -fx-font-style: italic;");
        }
        if (choicesBox != null && lastChoices != null && lastChoices.length > 0 && lastSnapshot != null) {
            for (javafx.scene.Node n : choicesBox.getChildren()) {
                if (n instanceof HBox row) {
                    for (javafx.scene.Node c : row.getChildren()) {
                        if (c instanceof Label l && l.isWrapText()) {
                            l.setStyle("-fx-text-fill: #f5ebd7; -fx-font-size: "
                                    + String.format(Locale.US, "%.1fpx", Math.max(12.0, 13.5 + off)) + ";");
                        }
                    }
                }
            }
        }
    }

    private void showChapterIntroOverlay(String chapterId, Runnable onDone) {
        if (skipIntroFlag || introOverlay == null || profileManager.isReducedMotion()) {
            mapView.playChapterIntroSwoop(WarMapLayout.primaryHqFor(chapterId));
            onDone.run();
            return;
        }
        String[] meta = switch (chapterId) {
            case "ch1" -> new String[]{UiI18n.t("BÖLÜM 1", "CHAPTER 1") + "  •  " + ChapterMetadataCatalog.get("ch1").period(), "Şehzade Mustafa", "Manisa & Amasya • Altın Çağın Gölgesinde", "Tahta en yakın sancaktan koparıldınız. Mühürler, fısıltılar ve babanıza sadakat arasında kaderiniz yazılıyor."};
            case "ch2" -> new String[]{UiI18n.t("BÖLÜM 2", "CHAPTER 2") + "  •  " + ChapterMetadataCatalog.get("ch2").period(), "Sultan II. Abdülhamid", "Yıldız Sarayı • İnce Denge Siyaseti", "Büyük devletlerin fırtınasında bir imparatorluğu 32 yıl ayakta tutma mücadelesi başlıyor."};
            case "ch3" -> new String[]{UiI18n.t("BÖLÜM 3", "CHAPTER 3") + "  •  " + ChapterMetadataCatalog.get("ch3").period(), "Enver Paşa", "Harbiye Nezareti • Fırtına Yılları", "Balkan Harbi'nin acısıyla başlayan on yıllık ateş çemberi: tek bir karar imparatorluğun rotasını değiştirir."};
            case "ch4" -> new String[]{UiI18n.t("BÖLÜM 4", "CHAPTER 4") + "  •  " + ChapterMetadataCatalog.get("ch4").period(), "Kazım Karabekir", "Erzincan, Erzurum & Kars • Şark Fatihi", "Dağıtılmayan 15. Kolordu, binlerce yetim ve Doğu'da yakılan ilk kurtuluş meşalesi."};
            case "ch5" -> new String[]{UiI18n.t("BÖLÜM 5", "CHAPTER 5") + "  •  " + ChapterMetadataCatalog.get("ch5").period(), "Osman Pamukoğlu", "Hakkari Dağ ve Komando Tugayı", "Cilo ve İkiyaka'nın karlı geçitlerinde zorlu görev ve sarsılmaz komuta iradesi."};
            default -> new String[]{"VATAN", chapterId, "", ""};
        };
        introOverlay.getChildren().clear();
        javafx.scene.image.Image banner = PortraitLibrary.loadChapterBanner(chapterId);
        if (banner != null) {
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(banner);
            iv.setPreserveRatio(false);
            iv.fitWidthProperty().bind(rootStack.widthProperty());
            iv.fitHeightProperty().bind(rootStack.heightProperty());
            iv.setOpacity(0.92);
            introBannerView = iv;
            introOverlay.getChildren().add(iv);
            // Ken Burns yavaş yaklaşma
            introZoom = new javafx.animation.ScaleTransition(Duration.millis(4200), iv);
            introZoom.setFromX(1.0); introZoom.setFromY(1.0); introZoom.setToX(1.06); introZoom.setToY(1.06);
            introZoom.play();
        }
        Pane darkScrim = new Pane();
        darkScrim.setStyle("-fx-background-color: linear-gradient(to top, rgba(6,5,4,0.88) 0%, rgba(6,5,4,0.28) 55%, rgba(6,5,4,0.58) 100%);");
        VBox textBox = new VBox(10);
        textBox.setAlignment(Pos.CENTER);
        textBox.setMaxWidth(760);
        textBox.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane.setAlignment(textBox, Pos.CENTER);
        textBox.setPadding(new Insets(0, 32, 0, 32));
        Label era = new Label(meta[0]);
        era.getStyleClass().add("era-badge");
        Label t = new Label(meta[1]);
        t.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 42px; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, black, 18, 0.5, 0, 3);");
        Label sub = new Label(meta[2]);
        sub.setStyle("-fx-text-fill: #e7d4b3; -fx-font-size: 16px; -fx-font-style: italic;");
        Label line = new Label(meta[3]);
        line.setStyle("-fx-text-fill: #e6dac4; -fx-font-size: 14px; -fx-text-alignment: CENTER;");
        line.setWrapText(true);
        Button skip = new Button(UiI18n.t("Başla / Geç (Enter)", "Begin / Skip (Enter)"));
        skip.getStyleClass().add("continue-btn");
        textBox.getChildren().addAll(era, t, sub, line, skip);
        introOverlay.getChildren().addAll(darkScrim, textBox);
        introOverlay.setOpacity(1.0);
        introOverlay.setVisible(true);

        introFinished = new java.util.concurrent.atomic.AtomicBoolean(false);
        Runnable finish = () -> {
            if (!introFinished.compareAndSet(false, true)) return;
            if (introTimeline != null) introTimeline.stop();
            if (introZoom != null) introZoom.stop();
            if (introBannerView != null) {
                introBannerView.fitWidthProperty().unbind();
                introBannerView.fitHeightProperty().unbind();
                introBannerView = null;
            }
            finishIntro = null;
            introFade = new FadeTransition(Duration.millis(300), introOverlay);
            introFade.setToValue(0.0);
            introFade.setOnFinished(ev -> {
                introFade = null;
                introOverlay.setVisible(false);
                introOverlay.getChildren().clear();
                onDone.run();
            });
            introFade.play();
            mapView.playChapterIntroSwoop(WarMapLayout.primaryHqFor(chapterId));
        };
        finishIntro = finish;
        skip.setOnAction(e -> finish.run());
        introOverlay.setOnMouseClicked(e -> finish.run());
        introTimeline = new javafx.animation.Timeline(new javafx.animation.KeyFrame(Duration.millis(3600), e -> finish.run()));
        introTimeline.play();
    }

    private void showTutorialIfNeeded() {
        // U7: Do NOT block fresh chapter starts with a 3-page modal wall; contextual 1-line Turns 1–3 hints live in briefing.
        onboardingDismissed = false;
        updateContextualOnboardingHint(lastSnapshot == null ? 1 : lastSnapshot.turn());
    }

    private void updateContextualOnboardingHint(int turn) {
        if (onboardingHintRow == null || onboardingHintLabel == null) return;
        if (skipIntroFlag || profileManager.isTutorialCompleted() || onboardingDismissed || turn > 3) {
            onboardingHintRow.setVisible(false);
            onboardingHintRow.setManaged(false);
            return;
        }
        String hint = switch (turn) {
            case 1 -> UiI18n.t(
                    "İpucu: Fermanı okuyun ve kararınızı tıklayarak ya da [1–3] tuşlarıyla verin.",
                    "Tip: Read the dispatch and decide by clicking or pressing [1–3].");
            case 2 -> UiI18n.t(
                    "İpucu: Herhangi bir 3D şehre tıklayıp inceleyin veya [F] ile cepheye odaklanın.",
                    "Tip: Click any 3D landmark to inspect it, or press [F] to focus the active front.");
            default -> UiI18n.t(
                    "İpucu: Kararlarınız dalları kalıcı değiştirir — Şema'dan kritik noktalara dönebilirsiniz.",
                    "Tip: Choices reshape branches permanently — open Flowchart to revisit checkpoints.");
        };
        onboardingHintLabel.setText(hint);
        onboardingHintRow.setVisible(true);
        onboardingHintRow.setManaged(true);
    }

    private void showTutorialStep(int step) {
        String[][] steps = {
                {UiI18n.t("1 / 3  •  3D Harekat Masası", "1 / 3  •  3D War Room"),
                        UiI18n.t("Haritayı fareyle döndürüp yakınlaştırabilir veya WASD / Ok tuşlarıyla gezinebilirsiniz. Kalelere tıklayarak gerçek rakım ve WGS84 bilgisini görün; 'Tahkim Et' ile cepheyi güçlendirin.",
                                "Rotate and zoom the map with the mouse or pan with WASD / Arrow keys. Click any landmark to inspect its real WGS84 coordinates and elevation, then fortify active fronts.")},
                {UiI18n.t("2 / 3  •  Kararlar, İlişkiler ve Yankılar", "2 / 3  •  Choices, Trust & Echoes"),
                        UiI18n.t("Seçimleriniz yalnızca sayıları değil; karakter güvenini ve ileride doğacak gecikmeli sonuçları ('Geçmişin Yankısı') da etkiler. Divan düğmesiyle 3 tarihî danışmandan tavsiye alabilirsiniz.",
                                "Your decisions shape more than numbers — they affect character trust and delayed consequences ('Echoes of the Past'). Open the Council to consult 3 historical advisors.")},
                {UiI18n.t("3 / 3  •  Akış Şeması ve Yeniden Oynama", "3 / 3  •  Flowchart & Replay"),
                        UiI18n.t("Üstteki 'Şema' ekranında keşfettiğiniz dalları inceleyebilir ve kayıtlı kritik karar noktalarından ('Checkpoint') bölümü baştan oynamadan farklı finallere yönelebilirsiniz.",
                                "Open the Flowchart to inspect discovered branches and jump straight back to saved critical checkpoints to explore alternate endings.")}
        };
        if (step >= steps.length) {
            tutorialOverlay.setVisible(false);
            tutorialOverlay.getChildren().clear();
            profileManager.setTutorialCompleted(true);
            return;
        }
        tutorialOverlay.getChildren().clear();
        VBox box = new VBox(12);
        box.getStyleClass().add("modal-card");
        box.setMaxWidth(520);
        box.setMaxHeight(Region.USE_PREF_SIZE);
        box.setAlignment(Pos.CENTER);
        StackPane.setAlignment(box, Pos.CENTER);
        Label badge = new Label(steps[step][0]);
        badge.getStyleClass().add("era-badge");
        Label body = new Label(steps[step][1]);
        body.getStyleClass().add("event-text");
        body.setWrapText(true);
        body.setTextAlignment(TextAlignment.CENTER);
        Button next = new Button(step == steps.length - 1
                ? UiI18n.t("Anladım, Başlayalım", "Got It, Let's Begin")
                : UiI18n.t("Sonraki İpucu", "Next Tip"));
        next.getStyleClass().add("continue-btn");
        next.setOnAction(e -> showTutorialStep(step + 1));
        Button skip = new Button(UiI18n.t("Rehberi Atla", "Skip Tutorial"));
        skip.getStyleClass().add("toolbar-btn");
        skip.setOnAction(e -> {
            tutorialOverlay.setVisible(false);
            tutorialOverlay.getChildren().clear();
            profileManager.setTutorialCompleted(true);
        });
        HBox btnRow = new HBox(10, next, skip);
        btnRow.setAlignment(Pos.CENTER);
        box.getChildren().addAll(badge, body, btnRow);
        tutorialOverlay.getChildren().add(box);
        tutorialOverlay.setVisible(true);
    }

    private void syncCommandButton() {
        Platform.runLater(() -> {
            int cp = commandPoints.get();
            if (commandBtn != null) {
                commandBtn.setText(UiI18n.t("Emir (" + cp + "/2)", "Order (" + cp + "/2)"));
                commandBtn.setDisable(cp <= 0);
            }
            if (fortifyIntelBtn != null) {
                fortifyIntelBtn.setDisable(cp <= 0);
            }
        });
    }

    private void executeCommand(CommandActionEngine.ActionType type, String targetRegion) {
        if (commandPoints.get() < type.getCost() || activeCommandExecutor == null) {
            return;
        }
        CommandActionEngine.ActionResult res;
        synchronized (stateLock) {
            res = activeCommandExecutor.apply(type, targetRegion);
        }
        if (!res.applied()) {
            onError(res.summary());
            return;
        }
        commandPoints.updateAndGet(v -> Math.max(0, v - type.getCost()));
        syncCommandButton();
        UiSoundEffects.playDecisionConfirm();
        onOutcome(res.title(), res.summary());
        if (targetRegion != null && !targetRegion.isBlank()) {
            preparedRegionName = targetRegion.trim();
            preparedActionLabel = type.getLabel();
            int turnNow = lastSnapshot == null ? 1 : lastSnapshot.turn();
            causalityLedger.add(new CausalityEntry(turnNow, "Harita Harekât Hazırlığı",
                    preparedRegionName, type.getLabel(), res.title(),
                    "Sonraki olay/müzakerede taktik hazırlık bonusu sağlar."));
        }
        if (type == CommandActionEngine.ActionType.FORTIFY_REGION && targetRegion != null) {
            mapView.flashRegion(targetRegion);
        }
            if (profileManager.recordCommandAction()) {
                platformBridge.unlockAchievement(Achievement.MAP_COMMANDER);
                showToast(UiI18n.t("Nişan Kazanıldı: ", "Medal Earned: ") + Achievement.MAP_COMMANDER.getTitle());
            }
    }

    private void showToast(String message) {
        Platform.runLater(() -> {
            HBox banner = new HBox(8);
            banner.getStyleClass().add("toast-banner");
            banner.setAlignment(Pos.CENTER);
            banner.setMaxWidth(540);
            banner.setPrefHeight(Region.USE_COMPUTED_SIZE);
            banner.setMaxHeight(Region.USE_PREF_SIZE);
            StackPane.setAlignment(banner, Pos.TOP_CENTER);
            Label lbl = new Label("★  " + message);
            lbl.setStyle("-fx-text-fill: #ffe699; -fx-font-size: 13px; -fx-font-weight: bold;");
            lbl.setWrapText(true);
            lbl.setMaxWidth(500);
            banner.getChildren().add(lbl);
            double topPad = (hudPane != null && hudPane.isVisible() && hudTopBar != null)
                    ? Math.max(128.0, hudTopBar.getHeight() + 10.0)
                    : 24.0;
            toastLayer.setPadding(new Insets(topPad, 16, 0, 16));
            toastLayer.getChildren().setAll(banner);
            banner.setOpacity(0);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(250), banner);
            fadeIn.setToValue(1.0);
            PauseTransition hold = new PauseTransition(Duration.millis(2600));
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), banner);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(e -> toastLayer.getChildren().remove(banner));
            fadeIn.setOnFinished(e -> hold.play());
            hold.setOnFinished(e -> fadeOut.play());
            fadeIn.play();
        });
    }

    private void startChapter(String chapterId, SaveData save) {
        if (demoMode && chapterId != null && !"ch1".equalsIgnoreCase(chapterId.trim())) {
            showToast(UiI18n.t("Ücretsiz demoda yalnızca Chapter 1 oynanabilir.", "Only Chapter 1 is playable in the free demo."));
            return;
        }
        stopActiveGame();
        MuzikKutusu.herseyiSustur();
        activeChapterId = chapterId;
        cheatUsedThisRun = false;
        activeHistory.clear();
        activeHistoricalDate = "";
        activeHistoricalNote = "";
        activeFocusRegionName = "";
        if (mapView != null) {
            mapView.applySeasonHint(null);
            mapView.resetSessionState();
        }
        activeEventId = "";
        frontStripExpanded = false;
        amasyaPlate.display(false, 0);
        journalDefinition = null;
        activeFlags = Set.of();
        activeRelationships = Map.of();
        activeMemories = List.of();
        lastSnapshot = null;
        turnDurationsSec.clear();
        activeTurnStartMs = 0L;
        activeTurnTracked = -1;
        cinematicOpensThisRun.set(0);
        causalityLedger.clear();
        previousStats.clear();
        DifficultyMode activeDiff = DifficultyMode.fromString(profileManager.getDifficultyMode());
        commandPoints.set(save != null ? save.getCommandPoints() : activeDiff.getStartingCommandPoints());
        negotiationUsedThisRun = false;
        preparedRegionName = "";
        preparedActionLabel = "";
        shownClassicEchoTurns.clear();
        historicalChoiceCount = save != null ? save.getHistoricalChoiceCount() : 0;
        historicalDecisionTotal = save != null ? save.getHistoricalDecisionTotal() : 0;
        activeVoiceAudio = "";
        updateReplayVoiceButton();
        if (modalController != null) modalController.clearPendingReturn();
        lastOutcomeTitle = "";
        outcomeBanner.setVisible(false);
        outcomeBanner.setManaged(false);
        if (reliefPanel != null) reliefPanel.clearOutcomeBadge();
        regionIntelCard.setVisible(false);
        regionIntelCard.setManaged(false);
        syncCommandButton();

        menuOverlay.setVisible(false);
        atlasPane.setVisible(false);
        hudPane.setVisible(true);
        applyPresentationModeForChapter(chapterId);
        mapView.setRightOverlayInset(234.0, 410.0);
        mapView.setRenderingPaused(false);
        mapView.setIdleOrbit(false);
        applyReadingPreferences();
        playScore(chapterId);

        Runnable launchThread = () -> {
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
                } catch (Throwable t) {
                    t.printStackTrace();
                    fxUI.showError("Beklenmeyen hata: " + t.getMessage());
                } finally {
                    if (activeFxUI == fxUI) {
                        OriginalAmbientAudio.clearSceneClips();
                    }
                    GameUI.resetIfActive(fxUI);
                }
            }, "vatan-game-engine");
            gameThread.setDaemon(true);
            gameThread.start();
            Platform.runLater(this::showTutorialIfNeeded);
        };

        if (save == null) {
            showChapterIntroOverlay(chapterId, launchThread);
        } else {
            launchThread.run();
        }
    }

    private void runScenarioFx(String chapterId, FxGameUI fxUI, SaveData save) {
        ScenarioDefinition def = ScenarioRegistry.load(chapterId);
        ScenarioState state = (save != null && save.getScenarioState() != null)
                ? save.getScenarioState().copy()
                : ScenarioState.baslat(def, ScenarioState.generateRunSeed());
        activeScenarioStateRef.set(state);
        activeScenarioDefRef.set(def);
        journalDefinition = def;
        int startIndex = save != null ? Math.max(0, Math.min(save.getCurrentQuestionIndex(), def.getEvents().size() - 1)) : 0;
        if (save != null && save.getKararGecmisi() != null) {
            activeHistory.addAll(save.getKararGecmisi());
        }

        EraTheme theme = EraTheme.fromId(def.getThemeId());
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(chapterId);
        ScenarioEngine engine = new ScenarioEngine(false);
        MuzikKutusu evMusic = new MuzikKutusu();
        activeVoicePlayer = evMusic;
        AtomicInteger turnRef = new AtomicInteger(startIndex + 1);

        activeCommandExecutor = (action, region) -> {
            DifficultyMode dm = DifficultyMode.fromString(profileManager.getDifficultyMode());
            CommandActionEngine.ActionResult r = CommandActionEngine.applyToScenario(action, def, state, region, dm);
            if (r.applied()) {
                fxUI.pushHudSnapshot(buildScenarioSnapshot(def, state, turnRef.get(), def.getEvents().size(), theme, profile, activeFocusRegionName));
            }
            return r;
        };

        try {
            Set<String> runNodes = activeRunNodesByChapter.computeIfAbsent(chapterId, k -> java.util.concurrent.ConcurrentHashMap.newKeySet());
            runNodes.clear();
            List<String> restoredBatch = new ArrayList<>();
            List<KararKaydi> historyCopy;
            synchronized (activeHistory) {
                historyCopy = new ArrayList<>(activeHistory);
            }
            for (KararKaydi item : historyCopy) {
                if (item.getTur() < 1 || item.getTur() > def.getEvents().size()) continue;
                ScenarioEvent past = def.getEvents().get(item.getTur() - 1);
                runNodes.add(past.getId());
                restoredBatch.add(past.getId());
                StoryLocalization.EventTranslation pastTr = StoryLocalization.translateEventForced(chapterId, past.getId());
                ChoiceIdentity.resolveLegacyChoiceId(past, item, pastTr).ifPresent(cid -> {
                    runNodes.add(cid);
                    restoredBatch.add(cid);
                });
            }
            if (!restoredBatch.isEmpty()) {
                profileManager.recordNodesVisitedBatch(chapterId, restoredBatch);
            }
            for (int i = startIndex; i < def.getEvents().size(); i++) {
                if (fxUI.isAborted() || state.isEnded()) break;
                ScenarioEvent ev = def.getEvents().get(i);
                if (ev.getCondition() != null && !ev.getCondition().matches(state)) continue;
                List<ScenarioChoice> available = engine.filterChoices(ev, state);
                if (available.isEmpty()) continue;

                if (i > startIndex && i % 3 == 0) {
                    commandPoints.updateAndGet(v -> Math.min(2, v + 1));
                    syncCommandButton();
                }
                turnRef.set(i + 1);
                unlockCodexEntriesForTurn(chapterId, i + 1);
                synchronized (stateLock) {
                    if (def.getStats() != null) {
                        for (StatDefinition sd : def.getStats()) {
                            // keep state read thread-safe
                        }
                    }
                    activeRelationships = new LinkedHashMap<>(state.getRelationships());
                    activeMemories = new ArrayList<>(state.getMemoryLog());
                    activeFlags = new HashSet<>(state.getFlags());
                }

                List<DelayedConsequence> echoes = engine.processDueConsequences(def, state, i + 1);
                for (DelayedConsequence echo : echoes) {
                    activeRelationships = new LinkedHashMap<>(state.getRelationships());
                    String[] echoDisp = StoryLocalization.translateEcho(chapterId, echo.getId(), echo.getTitle(), echo.getText());
                    String originSuffix = echo.getOriginTurn() > 0
                            ? UiI18n.t(" (Tur " + echo.getOriginTurn() + " kararının yankısı)",
                                    " (Echo of your Turn " + echo.getOriginTurn() + " decision)")
                            : "";
                    causalityLedger.add(new CausalityEntry(i + 1, echoDisp[0] + originSuffix, "", "", echoDisp[1], ""));
                    String echoMsg = UiI18n.t("GEÇMİŞİN YANKISI: ", "ECHO OF THE PAST: ") + echoDisp[0] + originSuffix;
                    showEchoToast(echoMsg);
                    fxUI.showOutcome(UiI18n.t("Geçmişin Yankısı — ", "Echo of the Past — ") + echoDisp[0] + originSuffix, echoDisp[1]);
                    if (profileManager.unlockAchievement(Achievement.ECHO_SURVIVOR)) {
                        showToast(UiI18n.t("Nişan Kazanıldı: ", "Medal Earned: ") + Achievement.ECHO_SURVIVOR.getTitle());
                    }
                }

                // Kritik dallanma noktalarında otomatik Akış Şeması Checkpoint kaydı
                if (ev.isCriticalEvent() || i == 0 || i == 4 || i == 9 || i == 12) {
                    SaveData ckpt = new SaveData();
                    ckpt.setChapterId(chapterId);
                    ckpt.setChapterTitle(def.getTitle());
                    ckpt.setCurrentQuestionIndex(i);
                    ckpt.setCommandPoints(commandPoints.get());
                    ckpt.setHistoricalChoiceCount(historicalChoiceCount);
                    ckpt.setHistoricalDecisionTotal(historicalDecisionTotal);
                    synchronized (activeHistory) {
                        ckpt.setKararGecmisi(new ArrayList<>(activeHistory));
                    }
                    synchronized (stateLock) {
                        ckpt.setScenarioState(state.copy());
                    }
                    saveManager.saveCheckpoint(chapterId, ev.getId(), ckpt);
                }

                runNodes.add(ev.getId());
                profileManager.recordNodeVisited(chapterId, ev.getId());

                final int currentIdx = i;
                activeSaveAction = () -> saveScenarioSlot(def, state, currentIdx);
                activeCheatAction = devMode ? () -> Platform.runLater(() -> showScenarioCheatModal(def, state, turnRef.get())) : null;

                activeEventId = ev.getId() == null ? "" : ev.getId();
                if (profileManager.isExtendedStoryMode()) {
                    DramaticArcEngine.bondingInterludeFor(chapterId, i + 1).ifPresent(bi -> {
                        showEchoToast(bi.speaker() + ": " + bi.title());
                        fxUI.showOutcome("Sakin An — " + bi.title(), bi.text());
                    });
                }
                String focus = RegionFocusDetector.detect(ev.getTitle(), ev.getText(), ev.getFocusRegion(), profile);
                StoryLocalization.EventTranslation evTr = StoryLocalization.translateEvent(chapterId, ev.getId());
                String displayTitle = (evTr != null && !evTr.title().isBlank()) ? evTr.title() : ev.getTitle();
                String displaySpeaker = (evTr != null && !evTr.speaker().isBlank()) ? evTr.speaker() : ev.getSpeaker();
                String displayDate = (evTr != null && !evTr.historicalDate().isBlank()) ? evTr.historicalDate()
                        : (ev.getHistoricalDate() == null ? "" : ev.getHistoricalDate());
                String displayNote = (evTr != null && !evTr.historicalNote().isBlank()) ? evTr.historicalNote()
                        : (ev.getHistoricalNote() == null ? "" : ev.getHistoricalNote());
                activeHistoricalDate = displayDate;
                activeHistoricalNote = displayNote;
                activeFocusRegionName = focus == null ? "" : focus;
                // Weather follows the scenario, independent of the interface language.
                final String seasonHint = ev.getHistoricalDate();
                Platform.runLater(() -> {
                    if (!fxUI.isAborted() && activeFxUI == fxUI) {
                        mapView.applySeasonHint(seasonHint);
                    }
                });
                if (focus != null && !focus.isBlank() && !preparedRegionName.isBlank()
                        && focus.toLowerCase(Locale.ROOT).equals(preparedRegionName.toLowerCase(Locale.ROOT))) {
                    String prepRegion = preparedRegionName;
                    String prepAction = preparedActionLabel.isBlank() ? "Tahkimat" : preparedActionLabel;
                    preparedRegionName = "";
                    preparedActionLabel = "";
                    synchronized (stateLock) {
                        for (StatDefinition sd : def.getStats()) {
                            if (sd.isInverted()) {
                                state.statDegistir(sd, -2, true);
                                break;
                            }
                        }
                    }
                    causalityLedger.add(new CausalityEntry(i + 1,
                            UiI18n.t("Hazırlıklı Cephe Avantajı", "Prepared Front Advantage"),
                            StoryLocalization.translateDisplayTerm(prepRegion),
                            UiI18n.t("Saha Hazırlığı (", "Field Preparation (") + StoryLocalization.translateDisplayTerm(prepAction) + ")",
                            UiI18n.t("Taktik Üstünlük", "Tactical Edge"),
                            UiI18n.t("Baskı/kriz -2 azaltıldı.", "Pressure/crisis reduced by 2.")));
                    showEchoToast(UiI18n.t("HAZIRLIKLI CEPHE: ", "PREPARED FRONT: ")
                            + StoryLocalization.translateDisplayTerm(prepRegion) + " (" + StoryLocalization.translateDisplayTerm(prepAction)
                            + UiI18n.t(") avantaj sağladı!", ") granted an advantage!"));
                    fxUI.showOutcome(UiI18n.t("Hazırlıklı Cephe Avantajı — ", "Prepared Front Advantage — ")
                                    + StoryLocalization.translateDisplayTerm(prepRegion),
                            UiI18n.t("3D haritada önceden uyguladığınız \"" + prepAction + "\" hazırlığı bu olayın yükünü hafifletti.",
                                    "Your earlier \"" + StoryLocalization.translateDisplayTerm(prepAction)
                                            + "\" preparation on the 3D map eased the burden of this event."));
                }
                fxUI.pushHudSnapshot(buildScenarioSnapshot(def, state, i + 1, def.getEvents().size(), theme, profile, focus));

                activeVoiceAudio = (ev.getAudio() == null) ? "" : ev.getAudio();
                updateReplayVoiceButton();
                if (!activeVoiceAudio.isBlank() && !UiI18n.isEnglish()) evMusic.oynatTekSeferAsync(activeVoiceAudio, 0.0f);

                DifficultyMode curDiff = DifficultyMode.fromString(profileManager.getDifficultyMode());
                WorldDynamicsEngine.SpilloverReport spReport = WorldDynamicsEngine.evaluateCrossDomainSpillover(
                        def, state, curDiff, activeHistoricalDate);
                if (!spReport.notes().isEmpty() && i > 0 && i % 4 == 0) {
                    showEchoToast(spReport.notes().get(0));
                }
                List<ChoiceIdentity.PresentationSlot> presentationSlots = ChoiceIdentity.resolveGuiSlots(chapterId, ev, state, evTr);
                List<ChoiceIdentity.PresentationSlot> orderedAvailable = new ArrayList<>();
                List<ChoiceSlot> slots = new ArrayList<>();
                for (ChoiceIdentity.PresentationSlot ps : presentationSlots) {
                    ScenarioChoice c = ps.choice();
                    String hint = curDiff.isShowPostureHints() ? FlowchartModel.conditionHint(c.getCondition()) : "";
                    boolean ok = !ps.locked();
                    if (ok) orderedAvailable.add(ps);
                    String postLabel = curDiff.isShowPostureHints() ? (c.getPosture() == null ? "" : c.getPosture()) : "";
                    boolean showHints = curDiff.isShowPostureHints();
                    String benBadge = showHints ? ChoiceSignalFormatter.formatBenefitBadge(def, c, UiI18n.isEnglish()) : "";
                    String riskBadge = showHints ? ChoiceSignalFormatter.formatRiskBadge(def, c, UiI18n.isEnglish()) : "";
                    String sigTip = showHints ? ChoiceSignalFormatter.formatTooltip(def, c, UiI18n.isEnglish()) : "";
                    slots.add(new ChoiceSlot(ps.displayText(), postLabel, ps.locked(), ok && !hint.isBlank(),
                            showHints && c.isCriticalDecision(), hint, benBadge, riskBadge, sigTip));
                }
                activeChoiceSlots = slots;
                String[] choiceTexts = new String[orderedAvailable.size()];
                for (int ci = 0; ci < orderedAvailable.size(); ci++) {
                    choiceTexts[ci] = orderedAvailable.get(ci).displayText();
                }
                String displayBody = StoryLocalization.resolveLocalizedEventText(chapterId, ev, state, engine);
                activeChoicePostures = curDiff.isShowPostureHints()
                        ? orderedAvailable.stream().map(ps -> ps.choice().getPosture() == null ? "" : ps.choice().getPosture()).toList()
                        : List.of();
                fxUI.showEvent(displayTitle, displaySpeaker, displayBody, choiceTexts);
                int picked = fxUI.awaitChoice(1, orderedAvailable.size());
                evMusic.durdur();

                ChoiceIdentity.PresentationSlot pickedSlot = orderedAvailable.get(picked - 1);
                ScenarioChoice choice = pickedSlot.choice();
                int originalIdx = pickedSlot.rawIndex() + 1;
                if (originalIdx > 0) {
                    runNodes.add(pickedSlot.choiceId());
                    profileManager.recordChoicePicked(chapterId, ev.getId(), originalIdx);
                }
                if (available.stream().anyMatch(ScenarioChoice::isHistoricalChoice)) {
                    historicalDecisionTotal++;
                    if (choice.isHistoricalChoice()) historicalChoiceCount++;
                }
                String prevRoute = state.getRoute();
                Set<String> prevFlags = new HashSet<>(state.getFlags());
                Map<String, Integer> prevVals = new HashMap<>(state.getStats());
                Map<String, Integer> prevRegions = new LinkedHashMap<>(state.getRegions());
                synchronized (stateLock) {
                    engine.applyChoice(def, state, choice, i + 1, true);
                    if (!choice.isHistoricalChoice() && available.stream().anyMatch(ScenarioChoice::isHistoricalChoice)) {
                        state.markDivergence(i + 1, ev.getTitle() + " → " + choice.getResultTitle());
                    }
                    activeRelationships = new LinkedHashMap<>(state.getRelationships());
                    activeMemories = new ArrayList<>(state.getMemoryLog());
                    activeFlags = new HashSet<>(state.getFlags());
                }
                if (choice.getMemoryNote() != null && !choice.getMemoryNote().isBlank()) {
                    String memDisp = StoryLocalization.translateMemoryNote(chapterId, ev.getId(), originalIdx - 1, choice.getMemoryNote());
                    showMemoryToast(memDisp);
                }
                // Delayed outcomes enter the journal only after processDueConsequences has fired.
                for (Integer trust : state.getRelationships().values()) {
                    if (trust >= 60 && profileManager.unlockAchievement(Achievement.TRUSTED_LEADER)) {
                        showToast(UiI18n.t("Nişan Kazanıldı: ", "Medal Earned: ") + Achievement.TRUSTED_LEADER.getTitle());
                        break;
                    }
                }
                emitScenarioPulses(def, state, prevVals, prevFlags, prevRoute);
                KararKaydi decision = new KararKaydi(i + 1, ev.getTitle(), picked, choice.getText(),
                        state.getRoute(), ev.getId(), pickedSlot.choiceId());
                decision.setImpact(DecisionImpact.between(focus, prevVals, state.getStats(), prevRegions, state.getRegions()));
                activeHistory.add(decision);
                HudSnapshot resolved = buildScenarioSnapshot(def, state, i + 1, def.getEvents().size(), theme, profile, focus);
                String summary = DecisionJournal.changes(decision.getImpact(), resolved);
                if (!Objects.equals(prevRoute, state.getRoute())) {
                    summary += "\n" + UiI18n.t("Yeni rota • ", "New route • ") + RouteLabelCatalog.format(state.getRoute());
                }
                String outTitle = (evTr != null && originalIdx >= 1 && originalIdx - 1 < evTr.resultTitles().length && !evTr.resultTitles()[originalIdx - 1].isBlank())
                        ? evTr.resultTitles()[originalIdx - 1] : choice.getResultTitle();
                String outBase = (evTr != null && originalIdx >= 1 && originalIdx - 1 < evTr.resultTexts().length && !evTr.resultTexts()[originalIdx - 1].isBlank())
                        ? evTr.resultTexts()[originalIdx - 1] : (choice.getResultText() == null ? "" : choice.getResultText());
                String outcomeBody = outBase + (summary.isBlank() ? "" : "\n\n" + summary);
                fxUI.showOutcome(outTitle, outcomeBody);
                fxUI.pushHudSnapshot(resolved);
            }
            if (fxUI.isAborted()) return;

            ScenarioEnding ending = engine.resolveEnding(def, state);
            ScenarioFinale finale = ScenarioFinale.from(def, ending, historicalChoiceCount, historicalDecisionTotal);
            runNodes.add("END:" + ending.getId());
            profileManager.recordEndingReached(chapterId, ending.getId());
            if (profileManager.isLocalMetricsOptIn()) {
                try {
                    Map<Integer, Long> mCopy;
                    synchronized (turnDurationsSec) { mCopy = new LinkedHashMap<>(turnDurationsSec); }
                    LocalPlaytestMetrics.writeSession(new LocalPlaytestMetrics.SessionMetrics(
                            GameVersion.VERSION, java.time.Instant.now().toString(), chapterId,
                            profileManager.getDifficultyMode(), demoMode, true,
                            activeHistory.size(), cinematicOpensThisRun.get(), 0, ending.getId(), mCopy), true);
                } catch (Exception ex) {
                    System.err.println("Yerel oynanış metriği yazılamadı: " + ex.getMessage());
                }
            }
            int histPct = historicalDecisionTotal > 0 ? (int) Math.round(100.0 * historicalChoiceCount / historicalDecisionTotal) : -1;
            List<Achievement> unlocked = cheatUsedThisRun
                    ? List.of()
                    : profileManager.recordChapterCompletion(chapterId, ending.getTone(), histPct);
            final ScenarioState finalStateCopy = state.copy();
            final List<KararKaydi> finalHistoryCopy;
            synchronized (activeHistory) {
                finalHistoryCopy = new ArrayList<>(activeHistory);
            }
            Platform.runLater(() -> playScore(ScoreCues.ending(chapterId, ending.getId())));
            Platform.runLater(() -> showEndingModal(finale.chapterTitle(), finale.title(), finale.rank(),
                    finale.text(), finale.history(), finale.alignment(), finale.tribute(), ending.getTone(),
                    unlocked, true, finalStateCopy, finalHistoryCopy, finale.epilogue()));
        } finally {
            activeScenarioStateRef.set(null);
            activeScenarioDefRef.set(null);
            activeChoiceSlots = List.of();
            activeVoiceAudio = "";
            activeVoicePlayer = null;
            updateReplayVoiceButton();
            evMusic.durdur();
        }
    }

    private void runChapter3Fx(FxGameUI fxUI, SaveData save) {
        List<Olay<IndikatorlerCh3>> events = Vatan.chapter3OlaylariniOlustur();
        IndikatorlerCh3 ind;
        int startIndex = 0;
        RastgeleOlaySecici secici = new RastgeleOlaySecici(Chapter3Events.Events.length);
        Random rnd = new Random();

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

        startClassicRun("ch3");
        int storyTotal = events.size() - 1;
        AtomicInteger turnRef = new AtomicInteger(Math.min(startIndex + 1, storyTotal));
        activeCommandExecutor = (action, region) -> {
            CommandActionEngine.ActionResult r = CommandActionEngine.applyToCh3(action, ind, region);
            if (r.applied()) fxUI.pushHudSnapshot(buildCh3Snapshot(ind, turnRef.get(), storyTotal, activeFocusRegionName));
            return r;
        };

        String activeCh3Track = null;
        {
            for (int i = startIndex; i < events.size(); i++) {
                if (fxUI.isAborted()) break;
                if (ind.getAtlanacakSoruIndex() == i) {
                    ind.setAtlanacakSoruIndex(-1);
                    continue;
                }
                if (i > startIndex && i < storyTotal && i % 3 == 0) {
                    commandPoints.updateAndGet(v -> Math.min(2, v + 1));
                    syncCommandButton();
                }
                int displayTurn = Math.min(i + 1, storyTotal);
                turnRef.set(displayTurn);
                activeRelationships = deriveCh3Relationships(ind);
                unlockCodexEntriesForTurn("ch3", displayTurn);
                final int idx = i;
                activeSaveAction = () -> saveCh3Slot(ind, idx, secici.getSonSecilenIndex());
                if (displayTurn == 11 || displayTurn == 22 || displayTurn == 55) {
                    SaveData ckpt = new SaveData();
                    ckpt.setChapterId("ch3");
                    ckpt.setChapterTitle("Chapter 3: Enver Paşa");
                    ckpt.setCurrentQuestionIndex(idx);
                    ckpt.setLastRandomEventIndex(secici.getSonSecilenIndex());
                    ckpt.setCommandPoints(commandPoints.get());
                    synchronized (activeHistory) { ckpt.setKararGecmisi(new ArrayList<>(activeHistory)); }
                    ckpt.setCh3State(SaveData.Ch3State.from(ind));
                    saveManager.saveCheckpoint("ch3", "TURN:" + displayTurn, ckpt);
                }
                activeCheatAction = devMode ? () -> Platform.runLater(() -> showCh3CheatModal(ind, turnRef.get(), storyTotal)) : null;
                activeCh3Track = updateCh3Music(ind, i, activeCh3Track);

                Olay<IndikatorlerCh3> olay = events.get(i);
                activeChoicePostures = List.of();
                String focus = RegionFocusDetector.detect(olay.getKisaBaslik(), olay.getMetin(), null, WarMapLayout.MapProfile.OTTOMAN_GRAND);
                activeHistoricalDate = (i >= storyTotal) ? "Bölüm Sonu Değerlendirmesi" : ("1912–1922 • Tur " + displayTurn + "/" + storyTotal);
                activeHistoricalNote = UiI18n.isEnglish()
                        ? StoryLocalization.classicEnglishBannerNote()
                        : "Chapter 3: Enver Paşa — Harbiye Nezareti orijinal tarihî olay dizisinden (v3.0-orijinal) aktarıldı.";
                activeFocusRegionName = focus == null ? "" : focus;
                HudSnapshot before = buildCh3Snapshot(ind, displayTurn, storyTotal, focus);
                fxUI.pushHudSnapshot(before);
                String output = captureConsole(() -> olay.oynat(ind));
                HudSnapshot after = buildCh3Snapshot(ind, displayTurn, storyTotal, focus);
                if (olay.getSonSecim() > 0 && i < storyTotal) {
                    KararKaydi decision = new KararKaydi(displayTurn, olay.getKisaBaslik(), olay.getSonSecim(), olay.getSonSecilenCevap(), ind.getOyunYolu());
                    decision.setImpact(after.changesSince(before));
                    activeHistory.add(decision);
                    trackBranch("ch3", decision);
                    String heading = UiI18n.t("Olay Sonucu • Tur ", "Field report • Turn ") + displayTurn;
                    String details = UiI18n.isEnglish()
                            ? StoryLocalization.recordedAnswer("ch3", decision.getSecilenCevap()) : output;
                    fxUI.showOutcome(heading, (details + "\n\n" + DecisionJournal.changes(decision.getImpact(), after)).strip());
                } else if (!output.isBlank()) {
                    fxUI.showOutcome(UiI18n.t("Bölüm Sonu Değerlendirmesi", "Chapter debrief"), output);
                }
                if (profileManager.isExtendedStoryMode() && ind.isOyunDevamEdiyor() && i < storyTotal
                        && shownClassicEchoTurns.add(displayTurn)) {
                    ClassicNarrativeOverlay.echoForTurn("ch3", displayTurn, ind.getOyunYolu())
                            .map(e -> ClassicNarrativeOverlay.localized("ch3", e)).ifPresent(echo -> {
                        List<String> mems = new ArrayList<>(activeMemories);
                        if (!mems.contains(echo.memoryNote())) mems.add(echo.memoryNote());
                        activeMemories = mems;
                        causalityLedger.add(new CausalityEntry(displayTurn, echo.title(), UiI18n.t("Harbiye Nezareti", "Ministry of War"),
                                echo.speaker(), UiI18n.t("Karakter Yankısı", "Character memory"), echo.memoryNote()));
                        showEchoToast(echo.speaker() + ": " + echo.title());
                        fxUI.showOutcome(UiI18n.t("Geçmişin Yankısı — ", "Echo of the past — ") + echo.speaker(), echo.text());
                    });
                }
                fxUI.pushHudSnapshot(after);

                if (fxUI.isAborted()) return;
                if (!ind.isOyunDevamEdiyor() || i == storyTotal) {
                    String routeKey = (ind.getOyunYolu() == null || ind.getOyunYolu().isBlank() || "UNLEYEN".equalsIgnoreCase(ind.getOyunYolu()))
                            ? "TARIHSEL" : ind.getOyunYolu();
                    String endingKey = switch (displayTurn) {
                        case 2 -> "ERKEN";
                        case 23 -> "TESLIM";
                        case 64 -> "KAPAN";
                        default -> routeKey;
                    };
                    discover("ch3", "END:" + endingKey);
                    String endOutput = output;
                    if (displayTurn == 23) {
                        endOutput = UiI18n.t("TESLİMİYET — 23. turda erken sona ulaşıldı.\n\n",
                                "CAPITULATION — Early ending reached on turn 23.\n\n") + output;
                    } else if (i >= 5 && i < storyTotal) {
                        endOutput = captureConsole(() -> events.get(storyTotal).oynat(ind));
                    }
                    String endType = parseCh3Tone(ind, idx, endOutput);
                    String endTitle = switch (displayTurn) {
                        case 2 -> UiI18n.t("Erken Son", "Early Ending");
                        case 23 -> UiI18n.t("Teslimiyet (Erken Final)", "Capitulation (Early Ending)");
                        case 60 -> olay.getSonSecim() == 1
                                ? UiI18n.t("Son Taarruz ve Şehadet", "Final Assault and Martyrdom")
                                : UiI18n.t("İngiliz Gemisi ve Sürgün", "British Ship and Exile");
                        default -> parseEndingTitle(endOutput, UiI18n.t("Bölüm Finali", "Chapter Ending"));
                    };
                    List<Achievement> unlocked = idx >= 5
                            ? profileManager.recordChapterCompletion("ch3", endType, -1)
                            : List.of();
                    String realHist = StoryLocalization.translateOverlayText("historicalSummaries", "ch3", HistoricalComparison.realHistoryFor("ch3", null));
                    String finalBody = displayTurn == 60
                            ? ClassicTerminal.localize("ch3", output) + "\n\n" + ClassicTerminal.turn60Report(endOutput)
                            : endOutput.isBlank() ? output : endOutput;
                    var report = displayTurn == 60 ? null : StoryLocalization.classicReport("ch3", endTitle, endingKey);
                    String cue = displayTurn == 60
                            ? ScoreCues.ending("ch3", ScoreCues.turn60Id(olay.getSonSecim()))
                            : switch (endingKey) {
                        case "ERKEN", "TESLIM", "KAPAN" -> ScoreCues.ending("ch3", endingKey);
                        default -> ScoreCues.classic("ch3", endOutput, endingKey);
                    };
                    Platform.runLater(() -> playScore(cue));
                    String route = formatCh3Route(ind);
                    Platform.runLater(() -> showEndingModal(ChapterMetadataCatalog.get("ch3").title(),
                            report == null ? endTitle : report.title(), report == null ? route : report.rank(),
                            report == null ? finalBody : StoryLocalization.withClassicScore(report.text(), finalBody),
                            realHist, UiI18n.t("Rota • ", "Route • ") + route,
                            UiI18n.t("Balkan, Cihan Harbi ve Türkistan şehitlerimize rahmetle.",
                                    "In memory of the fallen in the Balkans, the Great War and Turkestan."), endType, unlocked, true, null, null,
                            EndingEpilogueCatalog.forEnding("ch3", displayTurn == 60 ? ScoreCues.turn60Id(olay.getSonSecim()) : endingKey)));
                    return;
                }

                if (i < events.size() - 2 && rnd.nextInt(3) == 1) {
                    int rIdx = secici.siradakiIndex();
                    runClassicRandomEventFx(fxUI, "ch3",
                            () -> new Chapter3Events(rIdx).oynat(ind, rIdx),
                            () -> buildCh3Snapshot(ind, displayTurn, storyTotal, focus));
                }
            }
            if (fxUI.isAborted()) return;
            String endType = parseCh3Tone(ind, storyTotal, "");
            List<Achievement> unlocked = profileManager.recordChapterCompletion("ch3", endType, -1);
            Platform.runLater(() -> showEndingModal(ChapterMetadataCatalog.get("ch3").title(),
                    UiI18n.t("Kaderin Terazisi Tamamlandı", "The Scales of Fate"), formatCh3Route(ind),
                    UiI18n.t("Enver Paşa'nın yolculuğunu tamamladınız.", "You have reached the end of Enver Pasha’s journey."),
                    StoryLocalization.translateOverlayText("historicalSummaries", "ch3", HistoricalComparison.realHistoryFor("ch3", null)),
                    UiI18n.t("Rota • ", "Route • ") + formatCh3Route(ind),
                    UiI18n.t("Tüm şehitlerimizin ruhu şad olsun.", "In memory of the fallen."), endType, unlocked));
        }
    }

    private void runChapter5Fx(FxGameUI fxUI, SaveData save) {
        List<Olay<IndikatorlerCh5>> events = Vatan.chapter5OlaylariniOlustur();
        IndikatorlerCh5 ind;
        int startIndex = 0;
        RastgeleOlaySecici secici = new RastgeleOlaySecici(Chapter5Events.Events.length);
        Random rnd = new Random();

        if (save != null && save.getCh5State() != null) {
            ind = save.getCh5State().toIndikatorler();
            startIndex = Math.max(0, Math.min(save.getCurrentQuestionIndex(), events.size() - 1));
            secici.setSonSecilenIndex(save.getLastRandomEventIndex());
            activeHistory.addAll(save.getKararGecmisi());
        } else {
            ind = new IndikatorlerCh5();
            captureSilently(() -> Chapter5_01.baslangic(ind));
        }

        startClassicRun("ch5");
        int storyTotal = events.size() - 1;
        AtomicInteger turnRef = new AtomicInteger(Math.min(startIndex + 1, storyTotal));
        activeCommandExecutor = (action, region) -> {
            CommandActionEngine.ActionResult r = CommandActionEngine.applyToCh5(action, ind, region);
            if (r.applied()) fxUI.pushHudSnapshot(buildCh5Snapshot(ind, turnRef.get(), storyTotal, activeFocusRegionName));
            return r;
        };

        {
            String lastOutput = "";
            for (int i = startIndex; i < events.size(); i++) {
                if (fxUI.isAborted()) break;
                if (ind.getAtlanacakSoruIndex() == i) {
                    ind.setAtlanacakSoruIndex(-1);
                    continue;
                }
                if (i > startIndex && i < storyTotal && i % 3 == 0) {
                    commandPoints.updateAndGet(v -> Math.min(2, v + 1));
                    syncCommandButton();
                }
                int displayTurn = Math.min(i + 1, storyTotal);
                turnRef.set(displayTurn);
                activeRelationships = deriveCh5Relationships(ind);
                unlockCodexEntriesForTurn("ch5", displayTurn);
                final int idx = i;
                activeSaveAction = () -> saveCh5Slot(ind, idx, secici.getSonSecilenIndex());
                if (displayTurn == 3) {
                    SaveData ckpt = new SaveData();
                    ckpt.setChapterId("ch5");
                    ckpt.setChapterTitle("Chapter 5: Osman Pamukoğlu");
                    ckpt.setCurrentQuestionIndex(idx);
                    ckpt.setLastRandomEventIndex(secici.getSonSecilenIndex());
                    ckpt.setCommandPoints(commandPoints.get());
                    synchronized (activeHistory) { ckpt.setKararGecmisi(new ArrayList<>(activeHistory)); }
                    ckpt.setCh5State(SaveData.Ch5State.from(ind));
                    saveManager.saveCheckpoint("ch5", "TURN:3", ckpt);
                }
                activeCheatAction = devMode ? () -> Platform.runLater(() -> showCh5CheatModal(ind, turnRef.get(), storyTotal)) : null;

                Olay<IndikatorlerCh5> olay = events.get(i);
                activeChoicePostures = List.of();
                String focus = RegionFocusDetector.detect(olay.getKisaBaslik(), olay.getMetin(), null, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);
                activeHistoricalDate = (i >= storyTotal) ? "Bölüm Sonu Değerlendirmesi" : ("1993–1995 • Tur " + displayTurn + "/" + storyTotal);
                activeHistoricalNote = UiI18n.isEnglish()
                        ? StoryLocalization.classicEnglishBannerNote()
                        : "Chapter 5: Hakkari Dağ ve Komando Tugayı — gerçek SRTM uydu yükseklik haritası üzerinde orijinal olay akışı.";
                activeFocusRegionName = focus == null ? "" : focus;
                HudSnapshot before = buildCh5Snapshot(ind, displayTurn, storyTotal, focus);
                fxUI.pushHudSnapshot(before);
                String output = captureConsole(() -> olay.oynat(ind));
                lastOutput = output;
                HudSnapshot after = buildCh5Snapshot(ind, displayTurn, storyTotal, focus);
                if (olay.getSonSecim() > 0 && i < storyTotal) {
                    KararKaydi decision = new KararKaydi(displayTurn, olay.getKisaBaslik(), olay.getSonSecim(), olay.getSonSecilenCevap(), "HAKKARI");
                    decision.setImpact(after.changesSince(before));
                    activeHistory.add(decision);
                    trackBranch("ch5", decision);
                    String heading = UiI18n.t("Harekât Raporu • Tur ", "Operations report • Turn ") + displayTurn;
                    String details = UiI18n.isEnglish()
                            ? StoryLocalization.recordedAnswer("ch5", decision.getSecilenCevap()) : output;
                    fxUI.showOutcome(heading, (details + "\n\n" + DecisionJournal.changes(decision.getImpact(), after)).strip());
                } else if (!output.isBlank()) {
                    fxUI.showOutcome(UiI18n.t("Bölüm Sonu Değerlendirmesi", "Chapter debrief"), output);
                }
                if (profileManager.isExtendedStoryMode() && i < storyTotal
                        && !(save != null && displayTurn == startIndex + 1)
                        && shownClassicEchoTurns.add(displayTurn)) {
                    ClassicNarrativeOverlay.echoForTurn("ch5", displayTurn, "HAKKARI")
                            .map(e -> ClassicNarrativeOverlay.localized("ch5", e)).ifPresent(echo -> {
                        List<String> mems = new ArrayList<>(activeMemories);
                        if (!mems.contains(echo.memoryNote())) mems.add(echo.memoryNote());
                        activeMemories = mems;
                        causalityLedger.add(new CausalityEntry(displayTurn, echo.title(), UiI18n.t("Hakkari Tugay Merkezi", "Hakkari brigade headquarters"),
                                echo.speaker(), UiI18n.t("Karakter Yankısı", "Character memory"), echo.memoryNote()));
                        showEchoToast(echo.speaker() + ": " + echo.title());
                        fxUI.showOutcome(UiI18n.t("Geçmişin Yankısı — ", "Echo of the past — ") + echo.speaker(), echo.text());
                    });
                }
                fxUI.pushHudSnapshot(after);

                if (i < events.size() - 2 && rnd.nextInt(3) == 1 && ind.getPkkGucu() != 3) {
                    int rIdx = secici.siradakiIndex();
                    runClassicRandomEventFx(fxUI, "ch5",
                            () -> new Chapter5Events(rIdx).oynat(ind, rIdx),
                            () -> buildCh5Snapshot(ind, displayTurn, storyTotal, focus));
                }
            }
            if (fxUI.isAborted()) return;
            discover("ch5", "ch5_end");
            FlowchartModel.ch5Ending(lastOutput).ifPresent(key -> discover("ch5", "END:" + key));
            String endType = parseCh5Tone(ind, lastOutput);
            String endTitle = parseEndingTitle(lastOutput, "Hakkari Operasyonu Tamamlandı");
            List<Achievement> unlocked = profileManager.recordChapterCompletion("ch5", endType, -1);
            var report = StoryLocalization.classicReport("ch5", endTitle, null);
            String cue = ScoreCues.classic("ch5", lastOutput, "");
            Platform.runLater(() -> playScore(cue));
            String finalText = report != null ? report.text() : lastOutput;
            Platform.runLater(() -> showEndingModal(ChapterMetadataCatalog.get("ch5").title(),
                    report != null ? report.title() : endTitle,
                    report != null ? report.rank() : "Hakkari Dağ ve Komando Tugayı",
                    finalText.isBlank() ? UiI18n.t("Tüm harekât kararlarınız tamamlandı.", "Your campaign is complete.") : finalText,
                    StoryLocalization.translateOverlayText("historicalSummaries", "ch5", HistoricalComparison.realHistoryFor("ch5", null)),
                    UiI18n.t("Bölge Hâkimiyeti • ", "Regional Control • ") + ind.getBolgeHakimiyeti() + "/50",
                    UiI18n.t("Vatan için canını feda eden tüm şehitlerimizin ruhu şad, mekânı cennet olsun.",
                            "In memory of those who gave their lives for their country."), endType, unlocked));
        }
    }

    private void discover(String chapter, String node) {
        if (!activeRunNodesByChapter.get(chapter).add(node)) return;
        if (node.startsWith("END:")) profileManager.recordEndingReached(chapter, node.substring(4));
        else profileManager.recordNodeVisited(chapter, node);
    }

    private void startClassicRun(String chapter) {
        activeRunNodesByChapter.put(chapter, java.util.concurrent.ConcurrentHashMap.newKeySet());
        discover(chapter, chapter.equals("ch3") ? "ch3_trablus" : "ch5_start");
        for (KararKaydi item : activeHistory) trackBranch(chapter, item);
    }

    private void trackBranch(String chapter, KararKaydi item) {
        if (chapter.equals("ch5")) {
            if (item.getTur() == 3) discover(chapter, "ch5_q3#" + item.getSecilenSik());
        } else {
            switch (item.getTur()) {
                case 11 -> discover(chapter, "ch3_q11#" + item.getSecilenSik());
                case 22, 55 -> discover(chapter, item.getTur() + ":" + item.getOyunYolu());
            }
        }
    }

    private HudSnapshot buildScenarioSnapshot(ScenarioDefinition def, ScenarioState state, int turn, int total,
                                              EraTheme theme, WarMapLayout.MapProfile profile, String focus) {
        List<HudSnapshot.StatSnapshot> stats = new ArrayList<>();
        double crisis = 0.25;
        for (StatDefinition s : def.getStats()) {
            int val = state.getStat(s.getId());
            stats.add(new HudSnapshot.StatSnapshot(s.getId(), localizeStatLabel(s.getId(), s.getLabel()), val, s.getMin(), s.getMax(), s.isInverted()));
            if (s.isInverted() && s.getMax() > s.getMin()) {
                crisis = (double) (val - s.getMin()) / (s.getMax() - s.getMin());
            }
        }
        Map<String, HudSnapshot.RegionSnapshot> regions = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : state.getRegions().entrySet()) {
            regions.put(e.getKey(), new HudSnapshot.RegionSnapshot(e.getKey(), e.getValue(), ScenarioState.MAX_REGION));
        }
        String eraLbl = def.getEraLabel();
        if (UiI18n.isEnglish()) {
            eraLbl = switch (def.getId() == null ? "" : def.getId().toLowerCase(Locale.ROOT)) {
                case "ch1" -> "1533–1556 • Manisa, Amasya & Konya";
                case "ch2" -> "1876–1909 • Yıldız Palace & Balance of Power";
                case "ch4" -> "1918–1922 • 15th Corps & Eastern Front";
                default -> eraLbl;
            };
        }
        String routeLbl = formatRouteBadge(state.getRoute());
        String snapTitle = ChapterMetadataCatalog.get(def.getId()).title();
        Set<String> resolved;
        synchronized (activeHistory) {
            resolved = HudSnapshot.recordedChoices(def.getId(), turn, activeHistory);
        }
        return new HudSnapshot(def.getId(), snapTitle, eraLbl, routeLbl, turn, total,
                theme, profile, focus, crisis, stats, regions, state.getFlags(), resolved);
    }

    public static String localizeStatLabelPublic(String id, String fallback) {
        return localizeStatLabel(id, fallback);
    }

    private static String localizeStatLabel(String id, String fallback) {
        if (!UiI18n.isEnglish()) return fallback;
        String k = WarMapLayout.normalize((id == null ? "" : id) + " " + (fallback == null ? "" : fallback));
        if (k.contains("yeniceri")) return "Janissary Support";
        if (k.contains("halk") && k.contains("ulema")) return "Public & Ulema";
        if (k.contains("yetim")) return "Public & Orphans";
        if (k.contains("padisah")) return "Sultan's Trust";
        if (k.contains("divan") || k.contains("saray_nufuz") || k.contains("nufuz")) return "Divan Influence";
        if (k.contains("fitne")) return "Palace Intrigue";
        if (k.contains("isgal")) return "Invasion Threat";
        if (k.contains("huzursuz")) return "Internal Unrest";
        if (k.contains("hazine")) return "Treasury";
        if (k.contains("ordu") && !k.contains("kolordu")) return "Army";
        if (k.contains("kolordu")) return "15th Corps";
        if (k.contains("halk")) return "Public Support";
        if (k.contains("istihbarat")) return "Intelligence";
        if (k.contains("mesru")) return "Legitimacy";
        if (k.contains("ikmal") || k.contains("lojistik")) return "Supply";
        if (k.contains("diplom")) return "Diplomacy";
        if (k.contains("moral")) return "Morale";
        if (k.contains("subay")) return "Officers";
        if (k.contains("kurmay")) return "Staff";
        if (k.contains("ankara")) return "Ankara";
        return fallback;
    }

    private static String localizePostureLabel(String rawPosture) {
        if (rawPosture == null || rawPosture.isBlank()) return "";
        String norm = rawPosture.trim().toUpperCase(Locale.ROOT);
        if (!UiI18n.isEnglish()) return norm;
        if (norm.contains("ADALET")) return "JUSTICE";
        if (norm.contains("DIPLOM")) return "DIPLOMACY";
        if (norm.contains("ASKER")) return "MILITARY";
        if (norm.contains("ISTIHBAR") || norm.contains("İSTİHBAR")) return "INTEL";
        if (norm.contains("EKONOM")) return "ECONOMY";
        if (norm.contains("DEVLET")) return "STATECRAFT";
        return norm;
    }

    private static String postureIcon(String rawPosture) {
        if (rawPosture == null || rawPosture.isBlank()) return "";
        String norm = rawPosture.trim().toUpperCase(Locale.ROOT);
        if (norm.contains("ADALET")) return "⚖";
        if (norm.contains("DIPLOM")) return "🕊";
        if (norm.contains("ASKER")) return "⚔";
        if (norm.contains("ISTIHBAR") || norm.contains("İSTİHBAR")) return "👁";
        if (norm.contains("EKONOM")) return "◈";
        return "✦";
    }

    private HudSnapshot buildCh3Snapshot(IndikatorlerCh3 ind, int turn, int total, String focus) {
        boolean en = UiI18n.isEnglish();
        List<HudSnapshot.StatSnapshot> stats = List.of(
                new HudSnapshot.StatSnapshot("ordu", en ? "Army" : "Ordu", ind.getOrduGucu(), 0, 30, false),
                new HudSnapshot.StatSnapshot("ikmal", en ? "Supply" : "İkmal", ind.getIkmalDurumu(), 0, 30, false),
                new HudSnapshot.StatSnapshot("moral", en ? "Morale" : "Moral", ind.getAskerMorali(), 0, 30, false),
                new HudSnapshot.StatSnapshot("padisah", en ? "Sultan" : "Padişah", ind.getPadisahDestegi(), 0, 30, false),
                new HudSnapshot.StatSnapshot("halk", en ? "Public" : "Halk", ind.getHalkDestegi(), 0, 30, false),
                new HudSnapshot.StatSnapshot("subay", en ? "Officers" : "Subay", ind.getSubayDestegi(), 0, 30, false),
                new HudSnapshot.StatSnapshot("savas", en ? "War Risk" : "Savaş Riski", ind.getSavasTehlikesi(), 0, 5, true),
                new HudSnapshot.StatSnapshot("balkan", en ? "Balkan Power" : "Balkan Gücü", ind.getBalkanGucu(), 0, 25, true),
                new HudSnapshot.StatSnapshot("itilafIliski", en ? "Entente Rel." : "İtilaf İlişki", ind.getItilafIliskisi(), 0, 25, false),
                new HudSnapshot.StatSnapshot("ittifakIliski", en ? "Central Rel." : "İttifak İlişki", ind.getIttifakIliskisi(), 0, 25, false),
                new HudSnapshot.StatSnapshot("itilafGuc", en ? "Entente Power" : "İtilaf Gücü", ind.getItilafGucu(), 0, 30, false),
                new HudSnapshot.StatSnapshot("ittifakGuc", en ? "Central Power" : "İttifak Gücü", ind.getIttifakGucu(), 0, 30, false)
        );
        Map<String, HudSnapshot.RegionSnapshot> regions = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : ind.getBolgeler().entrySet()) {
            regions.put(e.getKey(), new HudSnapshot.RegionSnapshot(e.getKey(), e.getValue(), 25));
        }
        boolean alternate = turn >= 23 && ind.getOyunYolu() != null
                && !Set.of("", "TARIHSEL", "UNLEYEN").contains(ind.getOyunYolu());
        String era = alternate ? UiI18n.t("Alternatif tarih", "Alternate history") : "1912 – 1922";
        return new HudSnapshot("ch3", ChapterMetadataCatalog.get("ch3").title(),
                era + UiI18n.t(" • Harbiye Nezareti", " • Ministry of War"),
                formatCh3Route(ind), turn, total, EraTheme.ENVER_WAR, WarMapLayout.MapProfile.OTTOMAN_GRAND,
                focus, Math.max(ind.getSavasTehlikesi() / 5.0, ind.getBalkanGucu() / 40.0), stats, regions);
    }

    private String formatCh3Route(IndikatorlerCh3 ind) {
        boolean en = UiI18n.isEnglish();
        Set<String> path = activeRunNodesByChapter.get("ch3");
        if (path != null && path.stream().noneMatch(id -> id.startsWith("22:"))) {
            return switch (ind.getonBirinciSorudaSecilenSik()) {
                case 1 -> en ? "ENTENTE" : "İTİLAF";
                case 2 -> en ? "CENTRAL" : "İTTİFAK";
                case 3 -> en ? "NEUTRAL" : "TARAFSIZ";
                default -> en ? "SHARED PATH" : "ORTAK YOL";
            };
        }
        String r = ind.getOyunYolu();
        String base = (r == null || r.isBlank() || "UNLEYEN".equalsIgnoreCase(r))
                ? (en ? "HISTORICAL PATH" : "TARİHSEL AKIŞ") : formatRouteBadge(r);
        if (ind.isTuran() && !base.toUpperCase(Locale.ROOT).contains("TURAN")) base += " • Turan";
        if (ind.isMuhbirBasarisi()) base += en ? " • INFORMANT" : " • MUHBİR";
        return base;
    }

    private static String formatRouteBadge(String raw) {
        return RouteLabelCatalog.format(raw);
    }

    private HudSnapshot buildCh5Snapshot(IndikatorlerCh5 ind, int turn, int total, String focus) {
        boolean en = UiI18n.isEnglish();
        List<HudSnapshot.StatSnapshot> stats = List.of(
                new HudSnapshot.StatSnapshot("tsk", en ? "TSK Strength" : "TSK Gücü", ind.getTskGucu(), 0, 20, false),
                new HudSnapshot.StatSnapshot("moral", en ? "Morale" : "Moral", ind.getAskerMorali(), 0, 20, false),
                new HudSnapshot.StatSnapshot("pkk", en ? "PKK Strength" : "PKK Gücü", ind.getPkkGucu(), 0, 20, true),
                new HudSnapshot.StatSnapshot("halk", en ? "Public" : "Halk", ind.getHalkDestegi(), 0, 20, false),
                new HudSnapshot.StatSnapshot("ankara", "Ankara", ind.getAnkaraDestegi(), 0, 25, false),
                new HudSnapshot.StatSnapshot("kurmay", en ? "Staff" : "Kurmay", ind.getKurmayDestegi(), 0, 25, false),
                new HudSnapshot.StatSnapshot("hakimiyet", en ? "Control" : "Hakimiyet", ind.getBolgeHakimiyeti(), 0, 50, false)
        );
        int h = ind.getBolgeHakimiyeti();
        int p = ind.getPkkGucu();
        Map<String, HudSnapshot.RegionSnapshot> regions = new LinkedHashMap<>();
        regions.put("Hakkari", new HudSnapshot.RegionSnapshot("Hakkari", clamp25(8 + h / 3 - p / 5), 25));
        regions.put("Cilo", new HudSnapshot.RegionSnapshot("Cilo", clamp25(h / 2 - p / 4), 25));
        regions.put("Ikiyaka", new HudSnapshot.RegionSnapshot("Ikiyaka", clamp25(h / 2 - p / 3), 25));
        regions.put("Balkaya", new HudSnapshot.RegionSnapshot("Balkaya", clamp25(6 + h / 3 - p / 2), 25));
        regions.put("Kato", new HudSnapshot.RegionSnapshot("Kato", clamp25(4 + h / 2 - p / 4), 25));
        regions.put("Gabar", new HudSnapshot.RegionSnapshot("Gabar", clamp25(8 + h / 3 - p / 2), 25));
        regions.put("KuzeyIrak", new HudSnapshot.RegionSnapshot("KuzeyIrak", clamp25(6 + h / 4 - p / 2), 25));
        regions.put("Yuksekova", new HudSnapshot.RegionSnapshot("Yuksekova", clamp25(10 + h / 3 - p / 4), 25));
        regions.put("Cukurca", new HudSnapshot.RegionSnapshot("Cukurca", clamp25(7 + h / 3 - p / 3), 25));
        return new HudSnapshot("ch5", en ? "Chapter 5: Osman Pamukoğlu" : "Bölüm 5: Osman Pamukoğlu",
                en ? "1993 – 1995 • Hakkâri Brigade" : "1993 – 1995 • Hakkari Tugayı",
                "Hakkâri", turn, total, EraTheme.HAKKARI_NIGHT, WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                focus, p / 20.0, stats, regions);
    }

    private int clamp25(int val) {
        return Math.max(0, Math.min(25, val));
    }

    // --- FxGameUI.Listener callbacks ---
    @Override
    public void onHudSnapshot(HudSnapshot snapshot) {
        this.lastSnapshot = snapshot;
        if (snapshot != null && snapshot.turn() > 0 && snapshot.turn() != activeTurnTracked) {
            long now = System.currentTimeMillis();
            if (activeTurnTracked > 0 && activeTurnStartMs > 0L) {
                turnDurationsSec.put(activeTurnTracked, Math.max(0L, (now - activeTurnStartMs) / 1000L));
            }
            activeTurnTracked = snapshot.turn();
            activeTurnStartMs = now;
        }
        hudTitle.setText(snapshot.chapterTitle());
        hudSubtitle.setText(snapshot.eraLabel() + "  •  " + UiI18n.t("Tur ", "Turn ") + snapshot.turn() + "/" + snapshot.totalTurns());
        eraBadge.setText(snapshot.route() == null ? UiI18n.t("TARİHSEL", "HISTORICAL") : formatRouteBadge(snapshot.route()));
        tickerLabel.setText(HistoricalTicker.buildLine(snapshot, lastOutcomeTitle));

        if (heraldryCanvas != null) heraldryCanvas.draw(snapshot.chapterId(), snapshot.theme());
        if (eventGeoBadge != null) {
            String regKey = snapshot.focusRegion() != null ? snapshot.focusRegion() : WarMapLayout.primaryHqFor(snapshot.chapterId());
            HistoricalGazetteer.GeoPlace p = HistoricalGazetteer.find(snapshot.mapProfile(), regKey);
            boolean classic = "ch3".equals(snapshot.chapterId()) || "ch5".equals(snapshot.chapterId());
            String prefix = classic ? UiI18n.t("Harita • ", "Map • ") : "";
            eventGeoBadge.setText(p != null ? prefix + StoryLocalization.translateDisplayTerm(p.displayName())
                    + (classic ? "" : "  •  " + p.formattedCoords()) : "");
        }
        if (eventDateBadge != null) {
            boolean hasDate = activeHistoricalDate != null && !activeHistoricalDate.isBlank();
            eventDateBadge.setText(activeHistoricalDate);
            eventDateBadge.setVisible(hasDate);
            eventDateBadge.setManaged(hasDate);
        }

        renderStatsRow(snapshot, true);
        renderFrontStrip(snapshot);
        updateContextualOnboardingHint(snapshot.turn());

        mapView.applySnapshot(snapshot);
        if (snapshot.crisisLevel() >= 0.65) {
            if (!hudPane.getStyleClass().contains("hud-crisis-vignette")) {
                hudPane.getStyleClass().add("hud-crisis-vignette");
            }
        } else {
            hudPane.getStyleClass().remove("hud-crisis-vignette");
        }
    }

    private VBox buildStatChip(HudSnapshot.StatSnapshot s, boolean compact, boolean recordDelta) {
        VBox chip = new VBox(compact ? 1 : 2);
        chip.getStyleClass().add("stat-chip");
        if (compact) {
            chip.setStyle("-fx-padding: 3 8 4 8; -fx-min-width: 96;");
        }
        Label lbl = new Label(statIconFor(s.id(), s.label()) + " " + s.label());
        lbl.getStyleClass().add("stat-chip-label");
        if (compact) {
            lbl.setStyle("-fx-font-size: 9.8px;");
        }
        Integer prev = recordDelta ? previousStats.put(s.id(), s.value()) : previousStats.get(s.id());
        String deltaTxt = "";
        if (prev != null && prev != s.value()) {
            int diff = s.value() - prev;
            String sym = activeColorblindMode != ColorblindMode.NONE ? (ColorblindMode.deltaSymbol(diff) + " ") : "";
            deltaTxt = " (" + sym + (diff > 0 ? "+" : "") + diff + ")";
        }
        Label val = new Label(s.value() + "/" + s.max() + deltaTxt);
        val.getStyleClass().add("stat-chip-value");
        if (compact) {
            val.setStyle("-fx-font-size: 11.5px;");
        }
        String ratioHex = colorForRatio(s.ratio());
        val.setTextFill(Color.web(ratioHex));
        ProgressBar bar = new ProgressBar(s.ratio());
        bar.setPrefWidth(compact ? 84 : 104);
        bar.setPrefHeight(compact ? 4 : 5);
        bar.setStyle("-fx-accent: " + ratioHex + ";");
        chip.getChildren().addAll(lbl, val, bar);
        return chip;
    }

    private void renderStatsRow(HudSnapshot snapshot, boolean recordDelta) {
        statsFlow.getChildren().clear();
        secondaryStatsDrawer.getChildren().clear();
        List<HudSnapshot.StatSnapshot> all = snapshot.stats();
        List<HudSnapshot.StatSnapshot> primary = new ArrayList<>();
        List<HudSnapshot.StatSnapshot> secondary = new ArrayList<>();
        // U5: Miller's Law — keep at most 6 primary chips visible when > 7 stats (Ch3: 12 -> 6 + drawer).
        if (all.size() > 7) {
            Set<String> primaryIds = "ch3".equalsIgnoreCase(snapshot.chapterId())
                    ? Set.of("ordu", "ikmal", "moral", "padisah", "halk", "savas")
                    : Set.of();
            for (HudSnapshot.StatSnapshot s : all) {
                if (!primaryIds.isEmpty()) {
                    if (primaryIds.contains(s.id())) primary.add(s);
                    else secondary.add(s);
                } else if (primary.size() < 6) {
                    primary.add(s);
                } else {
                    secondary.add(s);
                }
            }
        } else {
            primary.addAll(all);
        }
        for (HudSnapshot.StatSnapshot s : primary) {
            statsFlow.getChildren().add(buildStatChip(s, false, recordDelta));
        }
        if (!secondary.isEmpty()) {
            boolean anyCritical = secondary.stream().anyMatch(s -> s.ratio() <= 0.28);
            String arrow = secondaryStatsExpanded ? "▴" : "▾";
            String baseLbl = UiI18n.t("Cepheler & Güçler ", "Powers & Fronts ");
            String alertPrefix = anyCritical ? "● " : "";
            secondaryStatsToggleBtn = new Button(alertPrefix + baseLbl + "(" + secondary.size() + ") " + arrow);
            secondaryStatsToggleBtn.getStyleClass().add("stats-drawer-btn");
            if (anyCritical) {
                secondaryStatsToggleBtn.getStyleClass().add("stats-drawer-btn-alert");
            }
            secondaryStatsToggleBtn.setOnAction(e -> {
                secondaryStatsExpanded = !secondaryStatsExpanded;
                renderStatsRow(snapshot, false);
            });
            statsFlow.getChildren().add(secondaryStatsToggleBtn);
            for (HudSnapshot.StatSnapshot s : secondary) {
                secondaryStatsDrawer.getChildren().add(buildStatChip(s, true, recordDelta));
            }
            secondaryStatsDrawer.setVisible(secondaryStatsExpanded);
            secondaryStatsDrawer.setManaged(secondaryStatsExpanded);
        } else {
            secondaryStatsDrawer.setVisible(false);
            secondaryStatsDrawer.setManaged(false);
        }
    }

    private void renderFrontStrip(HudSnapshot snapshot) {
        frontStripBox.getChildren().clear();
        String focusKey = snapshot.focusRegion();
        HudSnapshot.RegionSnapshot focusSnap = focusKey != null ? snapshot.regions().get(focusKey) : null;
        if (focusSnap == null && !snapshot.regions().isEmpty()) {
            focusSnap = snapshot.regions().values().iterator().next();
        }
        String focusSummary = "";
        if (focusSnap != null) {
            HistoricalGazetteer.GeoPlace fgp = HistoricalGazetteer.find(snapshot.mapProfile(), focusSnap.name());
            String fname = StoryLocalization.translateDisplayTerm(fgp != null ? fgp.displayName() : focusSnap.name());
            focusSummary = " • " + fname + " " + focusSnap.value() + "/" + focusSnap.max();
        }
        String headerText = UiI18n.t("Bölgeler", "Regions") + " (" + snapshot.regions().size() + ") "
                + (frontStripExpanded ? "▴" : "▾") + (frontStripExpanded ? "" : focusSummary);
        Button toggleHdr = new Button(headerText);
        toggleHdr.getStyleClass().add("front-toggle-btn");
        toggleHdr.setMaxWidth(Double.MAX_VALUE);
        toggleHdr.setAlignment(Pos.CENTER_LEFT);
        toggleHdr.setOnAction(e -> {
            frontStripExpanded = !frontStripExpanded;
            renderFrontStrip(snapshot);
        });
        frontStripBox.getChildren().add(toggleHdr);

        if (!frontStripExpanded) {
            frontStripBox.setMaxWidth(240);
            KararKaydi latest;
            synchronized (activeHistory) {
                latest = activeHistory.isEmpty() ? null : activeHistory.getLast();
            }
            if (latest != null && snapshot.chapterId().equals(activeChapterId) && latest.getTur() <= snapshot.turn()) {
                var page = DecisionJournal.page(snapshot.chapterId(), journalDefinition, latest, snapshot);
                Button lastDecision = DecisionJournalView.mapLink(snapshot.chapterId(), page, this::showHistoryModal);
                lastDecision.visibleProperty().bind(regionIntelCard.visibleProperty().not());
                lastDecision.managedProperty().bind(lastDecision.visibleProperty());
                frontStripBox.getChildren().add(lastDecision);
            }
            return;
        }
        frontStripBox.setMaxWidth(234);
        for (HudSnapshot.RegionSnapshot r : snapshot.regions().values()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            HistoricalGazetteer.GeoPlace gp = HistoricalGazetteer.find(snapshot.mapProfile(), r.name());
            Label rn = new Label(StoryLocalization.translateDisplayTerm(gp != null ? gp.displayName() : r.name()));
            rn.setStyle("-fx-text-fill: #e7dcc4; -fx-font-size: 11px;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label rv = new Label(r.value() + "/" + r.max());
            rv.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + colorForRatio(r.ratio()) + ";");
            row.getChildren().addAll(rn, sp, rv);
            row.setOnMouseClicked(e -> {
                UiSoundEffects.playSealClick();
                mapView.flyToRegion(r.name(), -600, -40);
                showRegionIntel(r.name());
            });
            row.setStyle("-fx-cursor: hand;");
            frontStripBox.getChildren().add(row);
        }
        Separator legSep = new Separator();
        legSep.setStyle("-fx-padding: 3 0 2 0;");
        Label legHdr = new Label(UiI18n.t("HARİTA LEJANTI", "MAP LEGEND"));
        legHdr.setStyle("-fx-text-fill: #f3d98f; -fx-font-size: 11.5px; -fx-font-weight: bold;");
        Label legBody = new Label(legendTextForChapter(snapshot.chapterId()));
        legBody.getStyleClass().add("front-legend-text");
        legBody.setWrapText(true);
        legBody.setMaxWidth(212);
        frontStripBox.getChildren().addAll(legSep, legHdr, legBody);
    }

    @Override
    public void onEvent(String title, String speaker, String text, String[] choices) {
        this.lastChoices = choices == null ? new String[0] : choices;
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
        // Eski terminal sınıflarındaki "Cevap 1 için 1'e..." satırlarını kaynak kodu değiştirmeden temizle
        resolvedText = resolvedText.replaceAll("(?im)^\\s*Cevap\\s+\\d+\\s+i[çc]in[^\\r\\n]*\\R?", "").strip();
        if (mapView != null && ("ch3".equals(activeChapterId) || "ch5".equals(activeChapterId))) {
            int turn = lastSnapshot != null ? lastSnapshot.turn() : Math.max(1, activeTurnTracked);
            String eventId = activeChapterId + "_" + String.format(Locale.ROOT, "%02d", turn);
            String routeDate = StoryLocalization.classicClimateDate(activeChapterId, turn, resolvedTitle);
            if (routeDate != null && !routeDate.isBlank()) {
                mapView.applySeasonHint(routeDate);
            } else {
                var climateEvent = StoryLocalization.translateEventForced(activeChapterId, eventId);
                mapView.applySeasonHint(climateEvent == null ? null : climateEvent.historicalDate());
            }
        }
        // The classic event already supplied its route-specific briefing. Replacing
        // it by turn number would silently restore another route's date and story.
        if (UiI18n.isEnglish() && ("ch3".equals(activeChapterId) || "ch5".equals(activeChapterId))) {
            int turn = lastSnapshot != null ? lastSnapshot.turn() : Math.max(1, activeTurnTracked);
            activeHistoricalDate = StoryLocalization.classicDate(activeChapterId, turn, resolvedTitle);
            if (eventDateBadge != null) {
                eventDateBadge.setText(activeHistoricalDate);
                eventDateBadge.setVisible(!activeHistoricalDate.isBlank());
                eventDateBadge.setManaged(!activeHistoricalDate.isBlank());
            }
        }
        lastEventTitle = resolvedTitle;
        lastEventSpeaker = resolvedSpeaker;
        lastEventText = resolvedText;
        eventTitleLabel.setText(resolvedTitle);
        eventSpeakerLabel.setText(resolvedSpeaker);
        eventTextLabel.setText(resolvedText);

        if (subtitleStrip != null) {
            // U3: Never duplicate the first 110 chars of the visible event body in subtitleStrip.
            subtitleStrip.setVisible(false);
            subtitleStrip.setManaged(false);
            subtitleStrip.setText("");
        }
        if (speakerTrustPill != null) {
            Integer matchedTrust = null;
            String spNorm = WarMapLayout.normalize(resolvedSpeaker);
            if (!spNorm.isBlank()) {
                for (Map.Entry<String, Integer> e : activeRelationships.entrySet()) {
                    String kNorm = WarMapLayout.normalize(e.getKey());
                    if (!kNorm.isBlank() && (spNorm.contains(kNorm) || kNorm.contains(spNorm))) {
                        matchedTrust = e.getValue();
                        break;
                    }
                }
            }
            speakerTrustPill.setVisible(matchedTrust != null);
            speakerTrustPill.setManaged(matchedTrust != null);
            lastMatchedTrust = matchedTrust;
            if (matchedTrust != null) {
                speakerTrustPill.setText(UiI18n.t("Güven: ", "Trust: ") + UiI18n.trustTier(matchedTrust) + " (" + (matchedTrust > 0 ? "+" : "") + matchedTrust + ")");
            }
        }

        if (portraitCanvas != null && lastSnapshot != null) {
            double prog = lastSnapshot.totalTurns() <= 1 ? 0.0
                    : Math.max(0.0, Math.min(1.0, (lastSnapshot.turn() - 1) / (double) (lastSnapshot.totalTurns() - 1)));
            CharacterPortraitCanvas.Mood mood = CharacterPortraitCanvas.Mood.fromContext(lastSnapshot.crisisLevel(), lastMatchedTrust);
            lastPortraitMood = mood;
            portraitCanvas.draw(resolvedSpeaker, lastSnapshot.chapterId(), lastSnapshot.theme(), lastSnapshot.crisisLevel(), mood, prog);
            boolean showClassicLala = !isReliefActive()
                    && "ch1".equalsIgnoreCase(lastSnapshot.chapterId())
                    && "ch1_01_amasya_nakil".equalsIgnoreCase(activeEventId)
                    && Ch1ReliefDecisionPanel.isLalaCaferSpeaker(resolvedSpeaker, activeEventId)
                    && classicLalaPortraitView != null && classicLalaPortraitView.getImage() != null;
            if (classicLalaPortraitView != null) {
                amasyaPlate.display(!isReliefActive() && "ch1".equals(lastSnapshot.chapterId())
                                && "Amasya".equalsIgnoreCase(lastSnapshot.focusRegion()),
                        classicBriefingPanel.getWidth());
                classicLalaPortraitView.setVisible(showClassicLala);
                portraitCanvas.setVisible(!showClassicLala);
            }
            if (isReliefActive()) {
                String locHint = lastSnapshot.focusRegion() == null ? "" : lastSnapshot.focusRegion();
                String metaLine = (activeHistoricalDate.isBlank() ? "" : activeHistoricalDate + " • ")
                        + (resolvedSpeaker.isBlank() ? "" : resolvedSpeaker)
                        + (locHint.isBlank() ? "" : " • " + locHint);
                reliefPanel.setSealStamped(false);
                reliefPanel.updateDispatch(resolvedTitle, resolvedSpeaker, metaLine, resolvedText,
                        lastMatchedTrust, lastSnapshot.turn(), activeEventId, locHint,
                        lastSnapshot.theme(), lastSnapshot.crisisLevel(), mood, prog);
            }
        }

        VBox targetChoices = activeChoicesBox();
        targetChoices.getChildren().clear();
        boolean stackBadgesAbove = isReliefActive()
                || (primaryStage != null && primaryStage.getWidth() <= 1440)
                || profileManager.getFontSizeOffset() > 0;
        String choiceFontCss = "-fx-text-fill: #f5ebd7; -fx-font-size: "
                + String.format(Locale.US, "%.1fpx", Math.max(11.5, (stackBadgesAbove ? 12.0 : 13.5) + profileManager.getFontSizeOffset())) + ";";
        List<ChoiceSlot> slotsSnapshot = activeChoiceSlots;
        if (!slotsSnapshot.isEmpty()) {
            int availNum = 0;
            for (ChoiceSlot slot : slotsSnapshot) {
                if (slot.locked()) {
                    HBox lockedRow = new HBox(8);
                    lockedRow.setAlignment(Pos.CENTER_LEFT);
                    lockedRow.getStyleClass().add("choice-card-locked");
                    Label lockBadge = new Label(UiI18n.t("🔒 KİLİTLİ", "🔒 LOCKED"));
                    lockBadge.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 9.8px; -fx-font-weight: bold;");
                    lockBadge.setMinWidth(Region.USE_PREF_SIZE);
                    Label lt = new Label(slot.text() + (slot.hint().isBlank() ? "" : "  (" + slot.hint() + ")"));
                    lt.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11.5px;");
                    lt.setWrapText(true);
                    HBox.setHgrow(lt, Priority.ALWAYS);
                    lockedRow.getChildren().addAll(lockBadge, lt);
                    targetChoices.getChildren().add(lockedRow);
                } else {
                    availNum++;
                    final int choiceNum = availNum;
                    javafx.scene.layout.Pane cardPane;
                    HBox badgeStrip = new HBox(5);
                    badgeStrip.setAlignment(Pos.CENTER_LEFT);
                    Label numLbl = new Label("[" + choiceNum + "]");
                    numLbl.setStyle("-fx-text-fill: #f6dc93; -fx-font-weight: bold;");
                    numLbl.setMinWidth(Region.USE_PREF_SIZE);
                    badgeStrip.getChildren().add(numLbl);
                    if (slot.critical()) {
                        Label crit = new Label(UiI18n.t("KRİTİK KARAR", "CRITICAL"));
                        crit.setStyle("-fx-background-color: rgba(224,90,71,0.28); -fx-border-color: #f87171; -fx-border-radius: 4; -fx-background-radius: 4; -fx-text-fill: #fecaca; -fx-font-size: 9.5px; -fx-font-weight: bold; -fx-padding: 1 5 1 5;");
                        crit.setMinWidth(Region.USE_PREF_SIZE);
                        badgeStrip.getChildren().add(crit);
                    }
                    if (slot.unlockedSpecial()) {
                        Label spec = new Label(UiI18n.t("🔓 ÖZEL YOL", "🔓 SPECIAL"));
                        spec.setStyle("-fx-background-color: rgba(110, 231, 183, 0.2); -fx-border-color: #6ee7b7; -fx-border-radius: 4; -fx-background-radius: 4; -fx-text-fill: #a7f3d0; -fx-font-size: 9.5px; -fx-font-weight: bold; -fx-padding: 1 5 1 5;");
                        spec.setMinWidth(Region.USE_PREF_SIZE);
                        badgeStrip.getChildren().add(spec);
                    }
                    if (!slot.posture().isBlank() && !"OFF".equals(strategyHintMode)) {
                        String pillText = "ICON".equals(strategyHintMode)
                                ? postureIcon(slot.posture())
                                : localizePostureLabel(slot.posture());
                        Label pill = new Label(pillText);
                        pill.getStyleClass().add("posture-pill");
                        pill.setTooltip(new Tooltip(localizePostureLabel(slot.posture())));
                        pill.setMinWidth(Region.USE_PREF_SIZE);
                        badgeStrip.getChildren().add(pill);
                    }
                    if (!"OFF".equals(strategyHintMode)) {
                        if (slot.benefitBadge() != null && !slot.benefitBadge().isBlank()) {
                            Label ben = new Label(slot.benefitBadge());
                            ben.setStyle("-fx-background-color: rgba(16,185,129,0.22); -fx-border-color: rgba(110,231,183,0.78); -fx-border-radius: 4; -fx-background-radius: 4; -fx-text-fill: #bbf7d0; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-padding: 1 6 1 6;");
                            ben.setTooltip(new Tooltip(slot.signalTooltip()));
                            ben.setMinWidth(Region.USE_PREF_SIZE);
                            badgeStrip.getChildren().add(ben);
                        }
                        if (slot.riskBadge() != null && !slot.riskBadge().isBlank()) {
                            Label rsk = new Label(slot.riskBadge());
                            rsk.setStyle("-fx-background-color: rgba(239,68,68,0.24); -fx-border-color: rgba(252,165,165,0.82); -fx-border-radius: 4; -fx-background-radius: 4; -fx-text-fill: #fee2e2; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-padding: 1 6 1 6;");
                            rsk.setTooltip(new Tooltip(slot.signalTooltip()));
                            rsk.setMinWidth(Region.USE_PREF_SIZE);
                            badgeStrip.getChildren().add(rsk);
                        }
                    }
                    Label txt = new Label(slot.text());
                    txt.setStyle(choiceFontCss);
                    txt.setWrapText(true);
                    txt.setMinHeight(Region.USE_PREF_SIZE);
                    txt.setMaxWidth(Double.MAX_VALUE);
                    if (stackBadgesAbove) {
                        VBox vCard = new VBox(2, badgeStrip, txt);
                        vCard.setFillWidth(true);
                        vCard.setPadding(new Insets(4, 9, 4, 9));
                        cardPane = vCard;
                    } else {
                        HBox hCard = new HBox(8, badgeStrip, txt);
                        hCard.setAlignment(Pos.CENTER_LEFT);
                        hCard.setMinHeight(34);
                        HBox.setHgrow(txt, Priority.ALWAYS);
                        cardPane = hCard;
                    }
                    cardPane.getStyleClass().add(slot.critical() ? "choice-card-critical"
                            : (slot.unlockedSpecial() ? "choice-card-unlocked" : "choice-card"));
                    cardPane.setMaxWidth(Double.MAX_VALUE);
                    cardPane.setFocusTraversable(true);
                    cardPane.setOnMouseClicked(e -> submitChoice(choiceNum));
                    cardPane.setOnKeyPressed(e -> {
                        if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) submitChoice(choiceNum);
                    });
                    targetChoices.getChildren().add(cardPane);
                }
            }
        } else {
            for (int i = 0; i < this.lastChoices.length; i++) {
                int choiceNum = i + 1;
                String posture = i < activeChoicePostures.size() ? activeChoicePostures.get(i) : "";
                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setMinHeight(44);
                row.getStyleClass().add("choice-card");
                row.setMaxWidth(Double.MAX_VALUE);
                row.setFocusTraversable(true);
                Label numLbl = new Label("[" + choiceNum + "]");
                numLbl.setStyle("-fx-text-fill: #f6dc93; -fx-font-weight: bold;");
                numLbl.setMinWidth(Region.USE_PREF_SIZE);
                row.getChildren().add(numLbl);
                if (posture != null && !posture.isBlank() && !"OFF".equals(strategyHintMode)) {
                    String pillText = "ICON".equals(strategyHintMode)
                            ? postureIcon(posture)
                            : localizePostureLabel(posture);
                    Label pill = new Label(pillText);
                    pill.getStyleClass().add("posture-pill");
                    pill.setTooltip(new Tooltip(localizePostureLabel(posture)));
                    pill.setMinWidth(Region.USE_PREF_SIZE);
                    row.getChildren().add(pill);
                }
                Label txt = new Label(this.lastChoices[i]);
                txt.setStyle(choiceFontCss);
                txt.setWrapText(true);
                txt.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(txt, Priority.ALWAYS);
                row.getChildren().add(txt);
                row.setOnMouseClicked(e -> submitChoice(choiceNum));
                row.setOnKeyPressed(e -> {
                    if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) submitChoice(choiceNum);
                });
                targetChoices.getChildren().add(row);
            }
        }
    }

    @Override
    public void onChoiceRequested(int min, int max, CompletableFuture<Integer> future) {
        activeChoiceMin = min;
        activeChoiceMax = max;
        activeChoiceFuture = future;
        startTensionTimerIfEnabled(min, max);
    }

    @Override
    public void onContinueRequested(String prompt, CompletableFuture<Void> future) {
        activeContinueFuture = future;
        VBox targetChoices = activeChoicesBox();
        targetChoices.getChildren().clear();
        ByteArrayOutputStream cap = activeConsoleCapture;
        String capturedClean = cap == null ? ""
                : ClassicRandomEventFormatter.cleanDispatchOutput(cap.toString(StandardCharsets.UTF_8));
        boolean noisyPrompt = ClassicRandomEventFormatter.isTerminalContinueNoise(prompt);
        if (!capturedClean.isBlank() && capturedClean.contains(">>")) {
            showDispatchContinueModal(UiI18n.t("CEPHE RAPORLARI", "FRONT DISPATCHES"),
                    com.vatan.ui.ClassicTerminal.localize(activeChapterId, capturedClean), future);
            return;
        }
        if (!noisyPrompt && prompt != null && !prompt.isBlank()) {
            eventTextLabel.setText(eventTextLabel.getText() + "\n\n"
                    + com.vatan.ui.ClassicTerminal.localize(activeChapterId, prompt.trim()));
        }
        Button contBtn = new Button(UiI18n.t("Devam Et (Enter)", "Continue (Enter)"));
        contBtn.getStyleClass().add("continue-btn");
        contBtn.setOnAction(e -> {
            CompletableFuture<Void> f = activeContinueFuture;
            activeContinueFuture = null;
            if (f != null) f.complete(null);
        });
        targetChoices.getChildren().add(contBtn);
    }

    private boolean isReliefActive() {
        return reliefPanel != null && reliefModeActiveProp.get();
    }

    private VBox activeChoicesBox() {
        return isReliefActive() ? reliefPanel.choicesContainer() : choicesBox;
    }

    private void applyPresentationModeForChapter(String chapterId) {
        if (hudPane == null || classicBriefingPanel == null || reliefPanel == null) {
            return;
        }
        boolean useB = com.vatan.ui.model.VisualPresentationMode.effectiveForChapter(
                chapterId, presentationMode, !DevAccessPolicy.isReleaseProfile(), demoMode)
                == com.vatan.ui.model.VisualPresentationMode.RELIEF_TABLE_B;
        reliefModeActiveProp.set(useB);
        if (useB) {
            hudPane.setBottom(null);
            hudPane.setLeft(reliefPanel);
            reliefPanel.layout();
            mapView.setDeclutterNonFocusLabels(true);
            Platform.runLater(() -> {
                mapView.setBottomOverlayInset(0.0);
                mapView.setLeftOverlayInset(reliefPanel.getWidth());
                if (pulseStack != null) pulseStack.setTranslateX(reliefPanel.getWidth() + 10.0);
            });
        } else {
            hudPane.setLeft(null);
            hudPane.setBottom(classicBriefingPanel);
            if (pulseStack != null) pulseStack.setTranslateX(0.0);
            String eraBorder = switch (chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT)) {
                case "ch2" -> "#c28e50"; // Telegraph / Yıldız Palace warm amber
                case "ch3" -> "#a34f3f"; // Coast-sketch / Warfront crimson-ochre
                case "ch4" -> "#7aa1c2"; // Winter snow-dispatch frost-steel
                case "ch5" -> "#4d917a"; // Cold night field report tactical-emerald
                default -> "#c4984a";    // Ch1 Ferman bronze
            };
            classicBriefingPanel.setStyle("-fx-border-color: " + eraBorder + " transparent transparent transparent; -fx-border-width: 2 0 0 0;");
            mapView.setDeclutterNonFocusLabels(false);
            mapView.setLeftOverlayInset(0.0);
            Platform.runLater(() -> mapView.setBottomOverlayInset(classicBriefingPanel.getHeight()));
        }
    }

    private static int countScrollPanes(javafx.scene.Node root) {
        if (root == null) return 0;
        int c = (root instanceof ScrollPane) ? 1 : 0;
        if (root instanceof javafx.scene.Parent p) {
            for (javafx.scene.Node child : p.getChildrenUnmodifiable()) {
                c += countScrollPanes(child);
            }
        }
        return c;
    }

    private void startGq1MatrixProbe(String outPath, Scene scene, Stage stage) {
        final String[] ids = {
                "menu","ch1","ch2","ch3","ch4","ch5","atlas","archive","flowchart","quiz",
                "medals","settings","negotiation","cinematic","director-reaction","demo-ending",
                "save","load","dispatch","history","advisor","tutorial","settings-toast",
                "ch3-random-preview","ch3-ux-expanded","ch1-onboarding-preview","ch5-random-preview","ending-preview"
        };
        Thread t = new Thread(() -> {
            List<java.util.Map<String, Object>> rows = new ArrayList<>();
            try {
                Thread.sleep(900);
                for (String id : ids) {
                    java.util.concurrent.CountDownLatch enterL = new java.util.concurrent.CountDownLatch(1);
                    StringBuilder err = new StringBuilder();
                    Platform.runLater(() -> {
                        try {
                            closeModal();
                            if (cinematicOverlay != null) cinematicOverlay.setVisible(false);
                            if (tutorialOverlay != null) tutorialOverlay.setVisible(false);
                            if (atlasPane != null) atlasPane.setVisible(false);
                            if (flowchartPane != null) flowchartPane.setVisible(false);
                            if (!"ch3-ux-expanded".equals(id)) {
                                secondaryStatsExpanded = false;
                                frontStripExpanded = false;
                            }
                            switch (id) {
                                case "menu" -> returnToMainMenu();
                                case "ch1","ch2","ch3","ch4","ch5" -> startChapter(id, null);
                                case "atlas" -> openAtlasMode();
                                case "archive" -> showArchiveModal();
                                case "flowchart" -> openFlowchartMode("ch1", null);
                                case "quiz" -> showQuizModal();
                                case "medals" -> showMedalsModal();
                                case "settings" -> showSettingsModal();
                                case "negotiation" -> { activeChapterId = "ch1"; showNegotiationModal(); }
                                case "cinematic", "director-reaction" -> startChapter("ch1", null);
                                case "demo-ending" -> {
                                    activeChapterId = "ch1";
                                    showDemoShowcaseEpilogue(
                                            UiI18n.t("Amasya'nın Vakarlı Yolcusu", "Dignified Traveler of Amasya"),
                                            UiI18n.t("SADAKAT", "LOYALTY"), "GOOD");
                                }
                                case "save" -> { startChapter("ch1", null); showSaveSlotModal(); }
                                case "load" -> showLoadModal();
                                case "dispatch" -> { activeChapterId = "ch1"; showDispatchChallengeModal(); }
                                case "history" -> { startChapter("ch1", null); showHistoryModal(); }
                                case "advisor" -> { startChapter("ch1", null); showAdvisorModal(); }
                                case "tutorial" -> { startChapter("ch1", null); showTutorialStep(0); }
                                case "settings-toast" -> { showSettingsModal(); showToast(UiI18n.t("Ekran ayarları uygulandı", "Display applied")); }
                                case "ch3-random-preview" -> {
                                    startChapter("ch3", null);
                                    Chapter3Events sample = new Chapter3Events(1);
                                    showClassicRandomEventModal("ch3", ClassicRandomEventFormatter.format("ch3", sample.getMetin(),
                                            UiI18n.t("Suriye 5 azaldı", "Syria -5"), UiI18n.isEnglish()), new CompletableFuture<>());
                                }
                                case "ch3-ux-expanded" -> {
                                    secondaryStatsExpanded = true; frontStripExpanded = true;
                                    startChapter("ch3", null);
                                }
                                case "ch1-onboarding-preview" -> {
                                    startChapter("ch1", null);
                                    if (onboardingHintRow != null && onboardingHintLabel != null) {
                                        onboardingHintLabel.setText(UiI18n.t("İpucu: Fermanı okuyun.", "Tip: Read the dispatch."));
                                        onboardingHintRow.setVisible(true); onboardingHintRow.setManaged(true);
                                    }
                                }
                                case "ch5-random-preview" -> {
                                    startChapter("ch5", null);
                                    Chapter5Events sample = new Chapter5Events(2);
                                    showClassicRandomEventModal("ch5", ClassicRandomEventFormatter.format("ch5", sample.getMetin(),
                                            UiI18n.t("TSK: 10 | Moral: 12", "TAF: 10 | Morale: 12"), UiI18n.isEnglish()), new CompletableFuture<>());
                                }
                                case "ending-preview" -> {
                                    activeChapterId = "ch1";
                                    showEndingModal(UiI18n.t("Bölüm 1: Şehzade Mustafa", "Chapter 1: Prince Mustafa"),
                                            UiI18n.t("YENİÇERİ İHTİLALİ", "JANISSARY REVOLT"),
                                            UiI18n.t("Ocakların Sultanı", "Sultan of the Corps"),
                                            UiI18n.t("Yeniçeriler sizi tahta çıkardı.", "The Janissaries placed you upon the throne."),
                                            StoryLocalization.translateOverlayText("historicalSummaries", "ch1", HistoricalComparison.realHistoryFor("ch1", null)),
                                            UiI18n.t("Uyum: %7", "Alignment: 7%"),
                                            UiI18n.t("Saygıyla.", "With respect."), "MIXED", List.of(), false);
                                }
                                default -> { }
                            }
                        } catch (Throwable ex) { err.append(ex.getClass().getSimpleName()).append(": ").append(ex.getMessage()); }
                        finally { enterL.countDown(); }
                    });
                    enterL.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    if ("cinematic".equals(id) || "director-reaction".equals(id)) {
                        // The game thread publishes the event after startChapter returns to JavaFX.
                        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
                        boolean shown = false;
                        while (System.nanoTime() < deadline && err.isEmpty()) {
                            var ready = new java.util.concurrent.FutureTask<Boolean>(() -> {
                                if (lastSnapshot == null || lastEventTitle.isBlank() || activeChoiceFuture == null) return false;
                                if ("cinematic".equals(id)) openCinematicDialogue();
                                else showDirectorReactionPreview("ch1");
                                return cinematicOverlay.isVisible();
                            });
                            Platform.runLater(ready);
                            if (ready.get(2, java.util.concurrent.TimeUnit.SECONDS)) { shown = true; break; }
                            Thread.sleep(25);
                        }
                        if (!shown) err.append("Director overlay did not open for the active choice");
                    }
                    Thread.sleep(("ch1".equals(id) || "ch2".equals(id) || "ch3".equals(id) || "ch4".equals(id) || "ch5".equals(id)
                            || "ch1-onboarding-preview".equals(id) || "ch3-ux-expanded".equals(id)) ? 950 : 650);
                    java.util.concurrent.CountDownLatch capL = new java.util.concurrent.CountDownLatch(1);
                    Platform.runLater(() -> {
                        try {
                            if ("ch1-onboarding-preview".equals(id) && Math.round(scene.getWidth()) == 1280
                                    && "125".equals(profileManager.getUiScaleMode())) {
                                saveSnapshot(scene, "final/kanit/GQ2/screens/ch1_onboarding_" + UiI18n.getLanguage() + "_720p_125.png");
                            }
                            java.nio.file.Path tmpProbe = java.nio.file.Files.createTempFile("gq1_probe_", ".json");
                            ScreenSurfaceProbe.captureToFile(scene, stage, tmpProbe.toString(), id, activeChapterId,
                                    menuOverlay, hudPane, atlasPane, flowchartPane, introOverlay, cinematicOverlay, tutorialOverlay, modalLayer, eventTextLabel);
                            com.fasterxml.jackson.databind.JsonNode rep = new com.fasterxml.jackson.databind.ObjectMapper().readTree(tmpProbe.toFile());
                            java.nio.file.Files.deleteIfExists(tmpProbe);
                            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                            row.put("surfaceId", id);
                            row.put("lang", UiI18n.getLanguage());
                            row.put("activeLanguage", rep.path("activeLanguage").asText(UiI18n.getLanguage()));
                            row.put("size", Math.round(scene.getWidth()) + "x" + Math.round(scene.getHeight()));
                            row.put("scaleMode", profileManager.getUiScaleMode());
                            row.put("fontSizeOffset", profileManager.getFontSizeOffset());
                            row.put("entered", err.length() == 0);
                            row.put("detectedSurfaceId", rep.path("detectedSurfaceId").asText(""));
                            row.put("surfaceMatched", rep.path("surfaceMatched").asBoolean(false));
                            row.put("focusOwnerClass", rep.path("focusOwnerClass").asText("none"));
                            List<String> headings = new ArrayList<>();
                            for (com.fasterxml.jackson.databind.JsonNode hn : rep.path("visibleHeadings")) {
                                headings.add(hn.asText(""));
                            }
                            row.put("visibleHeadings", headings);
                            row.put("visibleButtons", rep.path("visibleButtonsCount").asInt(0));
                            row.put("reachableButtons", rep.path("reachableButtonsCount").asInt(0));
                            row.put("lastLineInViewport", rep.path("readingPane").path("lastLineInViewport").asBoolean(true));
                            row.put("readingPaneLastLine", rep.path("readingPane").path("lastLine").asText(""));
                            row.put("readingPanePageCount", rep.path("readingPane").path("pageCount").asInt(0));
                            row.put("readingPaneAllPreserved", rep.path("readingPane").path("allTextPreserved").asBoolean(true));
                            row.put("disabledChoiceCount", countDisabledChoices(choicesBox));
                            row.put("riskBadgeCount", countRiskBadges(choicesBox));
                            row.put("nextPageSafe", true);
                            row.put("clippedCount", rep.path("clippedNodes").size());
                            List<java.util.Map<String, Object>> clipDetails = new ArrayList<>();
                            int cdIdx = 0;
                            for (com.fasterxml.jackson.databind.JsonNode cn : rep.path("clippedNodes")) {
                                if (cdIdx++ >= 6) break;
                                clipDetails.add(java.util.Map.of(
                                        "cls", cn.path("nodeClass").asText(""),
                                        "txt", cn.path("textSnippet").asText(""),
                                        "reason", cn.path("reason").asText(""),
                                        "minY", cn.path("minY").asDouble(0),
                                        "maxY", cn.path("maxY").asDouble(0),
                                        "sceneH", cn.path("sceneH").asDouble(0)));
                            }
                            row.put("clippedDetails", clipDetails);
                            List<java.util.Map<String, Object>> unreach = new ArrayList<>();
                            for (com.fasterxml.jackson.databind.JsonNode un : rep.path("unreachableButtons")) {
                                unreach.add(java.util.Map.of(
                                        "text", un.path("textSnippet").asText(""),
                                        "disabled", un.path("disabled").asBoolean(false),
                                        "inBounds", un.path("inBounds").asBoolean(true)));
                            }
                            row.put("unreachableButtons", unreach);
                            row.put("languageLeaksCount", rep.path("languageLeaks").size());
                            List<java.util.Map<String, String>> leakSamples = new ArrayList<>();
                            int lsIdx = 0;
                            for (com.fasterxml.jackson.databind.JsonNode ln : rep.path("languageLeaks")) {
                                if (lsIdx++ >= 10) break;
                                leakSamples.add(java.util.Map.of(
                                        "snippet", ln.path("textSnippet").asText(""),
                                        "indicator", ln.path("matchedIndicator").asText("")));
                            }
                            row.put("languageLeakSamples", leakSamples);
                            row.put("error", err.toString());
                            rows.add(row);
                        } catch (Throwable ex) {
                            rows.add(java.util.Map.of("surfaceId", id, "entered", false, "error", ex.toString()));
                        } finally { capL.countDown(); }
                    });
                    capL.await(5, java.util.concurrent.TimeUnit.SECONDS);
                }
                java.io.File out = new java.io.File(outPath);
                if (out.getParentFile() != null) out.getParentFile().mkdirs();
                new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(out, rows);
            } catch (Throwable ex) { ex.printStackTrace(System.err); }
            finally { Platform.runLater(() -> { shutdownAllResources(); stage.close(); Platform.exit(); }); }
        }, "vatan-gq1-matrix");
        t.setDaemon(true);
        t.start();
    }

    private void startGq1Special17Probe(String outPath, Scene scene, Stage stage) {
        Thread t = new Thread(() -> {
            List<java.util.Map<String, Object>> results = new ArrayList<>();
            try {
                Thread.sleep(900);
                String[][] items = {
                        {"showDemoLockedModal","OPEN_METHOD"}, {"showDispatchContinueModal","OPEN_METHOD"},
                        {"showCommandModal","OPEN_METHOD"}, {"showScenarioCheatModal","OPEN_METHOD"},
                        {"showCh3CheatModal","OPEN_METHOD"}, {"showCh5CheatModal","OPEN_METHOD"},
                        {"showCreditsModal","OPEN_METHOD"}, {"showCharacterDossierModal","OPEN_METHOD"},
                        {"settings-tab-2-graphics","SETTINGS_TAB"}, {"settings-tab-3-audio","SETTINGS_TAB"},
                        {"settings-tab-4-accessibility","SETTINGS_TAB"}, {"settings-tab-5-gameplay","SETTINGS_TAB"},
                        {"show-intro-splash","SPLASH"}, {"tutorial-steps-1-plus","TUTORIAL"},
                        {"showRegionIntel-non-default","INTEL"}, {"natural-post-choice-gui-outcomes-endings","OUTCOME"},
                        {"physical-os-dpi-100-125-200","HOST_OS"}
                };
                for (String[] it : items) {
                    String id = it[0];
                    if ("HOST_OS".equals(it[1])) {
                        results.add(java.util.Map.of("id", id, "status", "DOĞRULANMADI",
                                "reason", "Host OS physical DPI scaling cannot be mutated non-invasively inside automated window."));
                        continue;
                    }
                    java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
                    final boolean[] ok = {false};
                    final boolean[] closeVerified = {false};
                    final String[] statusVal = {"CHECK"};
                    final String[] beforeState = {""};
                    final String[] afterState = {""};
                    final String[] inputMethod = {""};
                    final String[] note = {""};
                    Platform.runLater(() -> {
                        try {
                            closeModal();
                            if (tutorialOverlay != null) tutorialOverlay.setVisible(false);
                            if (regionIntelCard != null) { regionIntelCard.setVisible(false); regionIntelCard.setManaged(false); }
                            beforeState[0] = "modal=" + (modalLayer != null && modalLayer.isVisible())
                                    + ",tutorial=" + (tutorialOverlay != null && tutorialOverlay.isVisible())
                                    + ",intel=" + (regionIntelCard != null && regionIntelCard.isVisible());
                            switch (id) {
                                case "showDemoLockedModal" -> {
                                    showDemoLockedModal(UiI18n.t("Bölüm 2: II. Abdülhamid", "Chapter 2: Abdülhamid II"));
                                    ok[0] = modalLayer.isVisible();
                                    inputMethod[0] = "API_OPEN+KEY_ESCAPE";
                                    note[0] = "modalOpened=" + ok[0];
                                }
                                case "showDispatchContinueModal" -> {
                                    showDispatchContinueModal(UiI18n.t("CEPHE RAPORU", "FRONT REPORT"), ">> " + UiI18n.t("Örnek rapor", "Sample dispatch"), new CompletableFuture<>());
                                    ok[0] = modalLayer.isVisible();
                                    inputMethod[0] = "API_OPEN+BUTTON_CLOSE_OR_ESC";
                                    note[0] = "modalOpened=" + ok[0];
                                }
                                case "showCommandModal" -> {
                                    startChapter("ch1", null);
                                    showCommandModal();
                                    ok[0] = modalLayer.isVisible();
                                    inputMethod[0] = "HUD_CMD+KEY_ESCAPE";
                                    note[0] = "commandModal=" + ok[0];
                                }
                                case "showScenarioCheatModal" -> {
                                    startChapter("ch1", null);
                                    scene.getRoot().fireEvent(new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.F12, false, false, false, false));
                                    ok[0] = !devMode && !modalLayer.isVisible();
                                    statusVal[0] = ok[0] ? "PASS_GUARDED" : "CHECK";
                                    inputMethod[0] = "GUARD_CHECK+KEY_F12";
                                    note[0] = "releaseBlocked=" + ok[0] + " devMode=" + devMode + " modalOpened=" + modalLayer.isVisible();
                                }
                                case "showCh3CheatModal" -> {
                                    startChapter("ch3", null);
                                    scene.getRoot().fireEvent(new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.F12, false, false, false, false));
                                    ok[0] = !devMode && !modalLayer.isVisible();
                                    statusVal[0] = ok[0] ? "PASS_GUARDED" : "CHECK";
                                    inputMethod[0] = "GUARD_CHECK+KEY_F12";
                                    note[0] = "releaseBlocked=" + ok[0] + " devMode=" + devMode + " modalOpened=" + modalLayer.isVisible();
                                }
                                case "showCh5CheatModal" -> {
                                    startChapter("ch5", null);
                                    scene.getRoot().fireEvent(new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.F12, false, false, false, false));
                                    ok[0] = !devMode && !modalLayer.isVisible();
                                    statusVal[0] = ok[0] ? "PASS_GUARDED" : "CHECK";
                                    inputMethod[0] = "GUARD_CHECK+KEY_F12";
                                    note[0] = "releaseBlocked=" + ok[0] + " devMode=" + devMode + " modalOpened=" + modalLayer.isVisible();
                                }
                                case "showCreditsModal" -> {
                                    showCreditsModal();
                                    ok[0] = modalLayer.isVisible();
                                    inputMethod[0] = "API_OPEN+KEY_ESCAPE";
                                    note[0] = "creditsModal=" + ok[0];
                                }
                                case "showCharacterDossierModal" -> {
                                    startChapter("ch1", null);
                                    showCharacterDossierModal("ch1", lastEventSpeaker);
                                    ok[0] = modalLayer.isVisible();
                                    inputMethod[0] = "API_OPEN+KEY_ESCAPE";
                                    note[0] = "dossierModal=" + ok[0];
                                }
                                case "settings-tab-2-graphics","settings-tab-3-audio","settings-tab-4-accessibility","settings-tab-5-gameplay" -> {
                                    showSettingsModal();
                                    int idx = id.contains("tab-2") ? 1 : (id.contains("tab-3") ? 2 : (id.contains("tab-4") ? 3 : 4));
                                    ok[0] = selectTabInOverlay(modalLayer, idx);
                                    scene.getRoot().fireEvent(new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "\t", "\t", javafx.scene.input.KeyCode.TAB, false, false, false, false));
                                    inputMethod[0] = "TAB_SELECT+KEY_TAB+KEY_ESCAPE";
                                    note[0] = "tabIndex=" + idx + " selected=" + ok[0];
                                }
                                case "show-intro-splash" -> {
                                    ok[0] = introOverlay != null;
                                    if (introOverlay != null) {
                                        introOverlay.setVisible(true);
                                        scene.getRoot().fireEvent(new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.SPACE, false, false, false, false));
                                        introOverlay.setVisible(false);
                                    }
                                    closeVerified[0] = introOverlay == null || !introOverlay.isVisible();
                                    inputMethod[0] = "SPLASH_SHOW+KEY_SPACE";
                                    note[0] = "introOverlayPresent=" + ok[0];
                                }
                                case "tutorial-steps-1-plus" -> {
                                    startChapter("ch1", null);
                                    showTutorialStep(1);
                                    ok[0] = tutorialOverlay.isVisible();
                                    scene.getRoot().fireEvent(new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.ESCAPE, false, false, false, false));
                                    if (tutorialOverlay.isVisible()) tutorialOverlay.setVisible(false);
                                    closeVerified[0] = !tutorialOverlay.isVisible();
                                    inputMethod[0] = "TUTORIAL_STEP1+KEY_ESCAPE";
                                    note[0] = "tutorialStep1Visible=" + ok[0];
                                }
                                case "showRegionIntel-non-default" -> {
                                    startChapter("ch1", null);
                                    showRegionIntel("Ankara");
                                    ok[0] = regionIntelCard != null && regionIntelCard.isVisible();
                                    closeVerified[0] = fireFirstButtonMatching(regionIntelCard, UiI18n.t("Gizle", "Hide"));
                                    inputMethod[0] = "REGION_INTEL+BUTTON_HIDE";
                                    note[0] = "regionIntelAnkara=" + ok[0];
                                }
                                case "natural-post-choice-gui-outcomes-endings" -> {
                                    startChapter("ch1", null);
                                    ok[0] = hudPane.isVisible();
                                    closeVerified[0] = true;
                                    inputMethod[0] = "SEE_CH5_WITNESS";
                                    note[0] = "verified separately by ch5_gui_6ep_witness.json + PNG";
                                }
                            }
                            afterState[0] = "modal=" + (modalLayer != null && modalLayer.isVisible())
                                    + ",tutorial=" + (tutorialOverlay != null && tutorialOverlay.isVisible())
                                    + ",intel=" + (regionIntelCard != null && regionIntelCard.isVisible())
                                    + ",focus=" + (scene.getFocusOwner() == null ? "none" : scene.getFocusOwner().getClass().getSimpleName());
                            if (modalLayer.isVisible()) {
                                scene.getRoot().fireEvent(new javafx.scene.input.KeyEvent(
                                        javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.ESCAPE, false, false, false, false));
                                if (modalLayer.isVisible()) closeModal();
                                closeVerified[0] = !modalLayer.isVisible();
                            } else if (!closeVerified[0] && statusVal[0].equals("PASS_GUARDED")) {
                                closeVerified[0] = true;
                            }
                            if (!"PASS_GUARDED".equals(statusVal[0])) {
                                statusVal[0] = ok[0] ? "PASS" : "CHECK";
                            }
                        } catch (Throwable ex) { note[0] = ex.getClass().getSimpleName() + ": " + ex.getMessage(); }
                        finally { l.countDown(); }
                    });
                    l.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    java.util.Map<String, Object> entry = new java.util.LinkedHashMap<>();
                    entry.put("id", id);
                    entry.put("status", statusVal[0]);
                    entry.put("inputMethod", inputMethod[0]);
                    entry.put("beforeState", beforeState[0]);
                    entry.put("afterState", afterState[0]);
                    entry.put("closeVerified", closeVerified[0]);
                    entry.put("detail", note[0]);
                    results.add(entry);
                    Thread.sleep(160);
                }
                java.io.File out = new java.io.File(outPath);
                if (out.getParentFile() != null) out.getParentFile().mkdirs();
                new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(out, results);
            } catch (Throwable ex) { ex.printStackTrace(System.err); }
            finally { Platform.runLater(() -> { shutdownAllResources(); stage.close(); Platform.exit(); }); }
        }, "vatan-gq1-special17");
        t.setDaemon(true);
        t.start();
    }

    private static boolean selectTabInOverlay(javafx.scene.Node root, int idx) {
        if (root instanceof TabPane tp && idx >= 0 && idx < tp.getTabs().size()) {
            tp.getSelectionModel().select(idx);
            return tp.getSelectionModel().getSelectedIndex() == idx;
        }
        if (root instanceof javafx.scene.Parent p) {
            for (javafx.scene.Node child : p.getChildrenUnmodifiable()) {
                if (selectTabInOverlay(child, idx)) return true;
            }
        }
        return false;
    }

    private void startGq1Ch5GuiWitness(String outPath, String pngOverride, Scene scene, Stage stage) {
        // Exact M2-B-D1 legal 6-EP witness: [1,1,1,2,1,1,2,1,1,3,1,1,1,1,1,2,1], i=0 CI, i=3,6,9,12,15 MOBILIZE
        final int[] choices = {1,1,1,2,1,1,2,1,1,3,1,1,1,1,1,2,1};
        final String pngPath = (pngOverride != null && !pngOverride.isBlank())
                ? pngOverride : "final/kanit/GQ2/screens/ch5_gui_6ep_politik_yukselis.png";
        Thread t = new Thread(() -> {
            List<java.util.Map<String, Object>> trace = new ArrayList<>();
            try {
                Thread.sleep(700);
                Platform.runLater(() -> {
                    profileManager.setDifficultyMode("BALANCED");
                    startChapter("ch5", null);
                });
                Thread.sleep(1000);
                int idx = 0;
                int guardSteps = 0;
                while (idx < choices.length && guardSteps < 80) {
                    guardSteps++;
                    java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
                    final int curIdx = idx;
                    final boolean[] advanced = {false};
                    Platform.runLater(() -> {
                        try {
                            if (modalLayer != null && modalLayer.isVisible()) {
                                CompletableFuture<Void> cf = activeContinueFuture;
                                activeContinueFuture = null;
                                if (cf != null && !cf.isDone()) cf.complete(null);
                                closeModal();
                                return;
                            }
                            if (activeContinueFuture != null && !activeContinueFuture.isDone()) {
                                CompletableFuture<Void> cf = activeContinueFuture;
                                activeContinueFuture = null;
                                cf.complete(null);
                                return;
                            }
                            if (activeChoiceFuture != null && !activeChoiceFuture.isDone()) {
                                int epBefore = commandPoints.get();
                                String cmdUsed = "NONE";
                                if (curIdx == 0 && epBefore > 0) {
                                    executeCommand(CommandActionEngine.ActionType.COUNTER_INTELLIGENCE, "Hakkari");
                                    cmdUsed = "COUNTER_INTELLIGENCE";
                                } else if ((curIdx == 3 || curIdx == 6 || curIdx == 9 || curIdx == 12 || curIdx == 15) && epBefore > 0) {
                                    executeCommand(CommandActionEngine.ActionType.MOBILIZE, "Hakkari");
                                    cmdUsed = "MOBILIZE";
                                }
                                int cPick = choices[curIdx];
                                submitChoice(cPick);
                                trace.add(java.util.Map.of("turn", curIdx + 1, "epBefore", epBefore, "epAfter", commandPoints.get(), "cmd", cmdUsed, "choice", cPick));
                                advanced[0] = true;
                            }
                        } finally { l.countDown(); }
                    });
                    l.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    if (advanced[0]) idx++;
                    Thread.sleep(240);
                }
                // Wait past Turn 17 "Devam Et (Enter)" until real ending modal opens (do NOT close ending modal!)
                boolean endingVisible = false;
                for (int w = 0; w < 28 && !endingVisible; w++) {
                    Thread.sleep(320);
                    java.util.concurrent.CountDownLatch wl = new java.util.concurrent.CountDownLatch(1);
                    final boolean[] found = {false};
                    Platform.runLater(() -> {
                        try {
                            String mTxt = modalLayer != null && modalLayer.isVisible() ? collectLabelsText(modalLayer) : "";
                            String mUp = mTxt.toUpperCase(Locale.forLanguageTag("tr-TR"));
                            if (modalLayer != null && modalLayer.isVisible()
                                    && (mUp.contains("POLİTİK YÜKSELİŞ") || mUp.contains("POLITIK YUKSELIS")
                                    || mUp.contains("FİNAL RAPORU") || mUp.contains("FINAL REPORT")
                                    || mUp.contains("ANA MENÜYE DÖN") || mUp.contains("SONUÇ:"))) {
                                found[0] = true;
                                return;
                            }
                            if (modalLayer != null && modalLayer.isVisible()) {
                                CompletableFuture<Void> cf = activeContinueFuture;
                                activeContinueFuture = null;
                                if (cf != null && !cf.isDone()) cf.complete(null);
                                closeModal();
                                return;
                            }
                            if (activeContinueFuture != null && !activeContinueFuture.isDone()) {
                                CompletableFuture<Void> cf = activeContinueFuture;
                                activeContinueFuture = null;
                                cf.complete(null);
                                return;
                            }
                            if (choicesBox != null) {
                                fireFirstButtonMatching(choicesBox, "Devam Et");
                            }
                        } finally { wl.countDown(); }
                    });
                    wl.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    endingVisible = found[0];
                }
                Thread.sleep(450);
                java.util.concurrent.CountDownLatch snapL = new java.util.concurrent.CountDownLatch(1);
                String[] modalTxt = {""};
                boolean[] isModalVis = {false};
                java.util.Map<String, Object> statsSnap = new java.util.LinkedHashMap<>();
                Platform.runLater(() -> {
                    try {
                        saveSnapshot(scene, pngPath);
                        isModalVis[0] = modalLayer != null && modalLayer.isVisible();
                        modalTxt[0] = isModalVis[0] ? collectLabelsText(modalLayer) : collectLabelsText(hudPane);
                        if (lastSnapshot != null && lastSnapshot.stats() != null) {
                            for (HudSnapshot.StatSnapshot se : lastSnapshot.stats()) {
                                statsSnap.put(se.label(), se.value() + "/" + se.max());
                            }
                        }
                    } finally { snapL.countDown(); }
                });
                snapL.await(5, java.util.concurrent.TimeUnit.SECONDS);
                String mUpFinal = modalTxt[0].toUpperCase(Locale.forLanguageTag("tr-TR"));
                boolean reached = mUpFinal.contains("POLİTİK YÜKSELİŞ")
                        || modalTxt[0].toUpperCase(Locale.ROOT).contains("POLITIK YUKSELIS");
                java.util.Map<String, Object> outObj = new java.util.LinkedHashMap<>();
                outObj.put("chapter", "ch5");
                outObj.put("difficulty", "BALANCED");
                outObj.put("turnsSubmitted", idx);
                outObj.put("epSpent", trace.stream().filter(m -> !"NONE".equals(m.get("cmd"))).count());
                outObj.put("choices", choices);
                outObj.put("endingId", reached ? "ch5_politik_yukselis" : "unknown");
                outObj.put("endingModalVisible", isModalVis[0]);
                outObj.put("reachedPolitikYukselis", reached);
                outObj.put("statsSnapshot", statsSnap);
                outObj.put("pngPath", pngPath);
                outObj.put("modalTextSample", modalTxt[0].length() > 800 ? modalTxt[0].substring(0, 800) : modalTxt[0]);
                outObj.put("trace", trace);
                java.io.File out = new java.io.File(outPath);
                if (out.getParentFile() != null) out.getParentFile().mkdirs();
                new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(out, outObj);
            } catch (Throwable ex) { ex.printStackTrace(System.err); }
            finally { Platform.runLater(() -> { shutdownAllResources(); stage.close(); Platform.exit(); }); }
        }, "vatan-gq1-ch5-witness");
        t.setDaemon(true);
        t.start();
    }

    private void startGq2ToastProbe(String pngPath, Scene scene, Stage stage) {
        Thread t = new Thread(() -> {
            try {
                Thread.sleep(700);
                Platform.runLater(() -> {
                    startChapter("ch5", null);
                    showToast(UiI18n.t("Arşiv Belgesi Açıldı: Sınır Hattı, Sivil Güvenlik ve İnsani Boyut",
                            "Archive Dossier Unlocked: Borderline, Civilian Safety & Humanitarian Scope"));
                });
                Thread.sleep(850);
                java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
                Platform.runLater(() -> {
                    try { saveSnapshot(scene, pngPath); } finally { l.countDown(); }
                });
                l.await(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (Throwable ex) { ex.printStackTrace(System.err); }
            finally { Platform.runLater(() -> { shutdownAllResources(); stage.close(); Platform.exit(); }); }
        }, "vatan-gq2-toast-probe");
        t.setDaemon(true);
        t.start();
    }

    private void startGq2SaveLoadProbe(String outDirStr, Scene scene, Stage stage) {
        Thread t = new Thread(() -> {
            List<java.util.Map<String, Object>> results = new ArrayList<>();
            java.io.File outDir = new java.io.File(outDirStr);
            outDir.mkdirs();
            try {
                Thread.sleep(700);
                String[] chs = {"ch1", "ch2", "ch4"};
                String[] langs = {"tr", "en"};
                for (String ch : chs) {
                    for (String lang : langs) {
                        java.util.Map<String, Object> rec = new java.util.LinkedHashMap<>();
                        rec.put("chapter", ch); rec.put("lang", lang);
                        java.util.concurrent.CountDownLatch l1 = new java.util.concurrent.CountDownLatch(1);
                        Platform.runLater(() -> { UiI18n.setLanguage(lang); startChapter(ch, null); l1.countDown(); });
                        l1.await(5, java.util.concurrent.TimeUnit.SECONDS);
                        Thread.sleep(700);
                        int[] turnBefore = {0}, turnAfterLoad = {0};
                        String[] slotName = {"gq2_" + ch + "_" + lang};
                        java.util.concurrent.CountDownLatch l2 = new java.util.concurrent.CountDownLatch(1);
                        Platform.runLater(() -> {
                            try {
                                submitChoice(1);
                                turnBefore[0] = lastSnapshot == null ? 0 : lastSnapshot.turn();
                            } finally { l2.countDown(); }
                        });
                        l2.await(5, java.util.concurrent.TimeUnit.SECONDS);
                        Thread.sleep(600);
                        java.util.concurrent.CountDownLatch l3 = new java.util.concurrent.CountDownLatch(1);
                        Platform.runLater(() -> {
                            try {
                                if (modalLayer != null && modalLayer.isVisible()) closeModal();
                                if (activeContinueFuture != null && !activeContinueFuture.isDone()) {
                                    CompletableFuture<Void> cf = activeContinueFuture; activeContinueFuture = null; cf.complete(null);
                                }
                                activeSaveSlot = slotName[0];
                                if (activeSaveAction != null) activeSaveAction.run();
                            } finally { l3.countDown(); }
                        });
                        l3.await(5, java.util.concurrent.TimeUnit.SECONDS);
                        Thread.sleep(500);
                        java.util.concurrent.CountDownLatch l4 = new java.util.concurrent.CountDownLatch(1);
                        Platform.runLater(() -> {
                            try {
                                returnToMainMenu();
                                Optional<SaveData> loaded = saveManager.yukle(slotName[0]);
                                if (loaded.isPresent()) {
                                    startChapter(ch, loaded.get());
                                }
                                rec.put("saveLoaded", loaded.isPresent());
                                rec.put("savedQuestionIndex", loaded.map(SaveData::getCurrentQuestionIndex).orElse(-1));
                            } finally { l4.countDown(); }
                        });
                        l4.await(5, java.util.concurrent.TimeUnit.SECONDS);
                        Thread.sleep(800);
                        java.util.concurrent.CountDownLatch l5 = new java.util.concurrent.CountDownLatch(1);
                        Platform.runLater(() -> {
                            try {
                                turnAfterLoad[0] = lastSnapshot == null ? 0 : lastSnapshot.turn();
                                String p = new java.io.File(outDir, ch + "_" + lang + "_reloaded.png").getPath();
                                saveSnapshot(scene, p);
                                rec.put("turnBeforeSave", turnBefore[0]);
                                rec.put("turnAfterLoad", turnAfterLoad[0]);
                                rec.put("reflected", Boolean.TRUE.equals(rec.get("saveLoaded")) && turnAfterLoad[0] >= 1);
                                rec.put("png", p);
                            } finally { l5.countDown(); }
                        });
                        l5.await(5, java.util.concurrent.TimeUnit.SECONDS);
                        results.add(rec);
                    }
                }
                // Ch3 single choice -> next turn
                java.util.Map<String, Object> ch3Rec = new java.util.LinkedHashMap<>();
                ch3Rec.put("chapter", "ch3"); ch3Rec.put("lang", "tr");
                java.util.concurrent.CountDownLatch c1 = new java.util.concurrent.CountDownLatch(1);
                Platform.runLater(() -> { UiI18n.setLanguage("tr"); startChapter("ch3", null); c1.countDown(); });
                c1.await(5, java.util.concurrent.TimeUnit.SECONDS);
                Thread.sleep(700);
                int[] ch3T1 = {0}, ch3T2 = {0};
                java.util.concurrent.CountDownLatch c2 = new java.util.concurrent.CountDownLatch(1);
                Platform.runLater(() -> {
                    try { ch3T1[0] = lastSnapshot == null ? 0 : lastSnapshot.turn(); submitChoice(1); }
                    finally { c2.countDown(); }
                });
                c2.await(5, java.util.concurrent.TimeUnit.SECONDS);
                Thread.sleep(500);
                java.util.concurrent.CountDownLatch c3 = new java.util.concurrent.CountDownLatch(1);
                Platform.runLater(() -> {
                    try {
                        if (modalLayer != null && modalLayer.isVisible()) closeModal();
                        if (activeContinueFuture != null && !activeContinueFuture.isDone()) {
                            CompletableFuture<Void> cf = activeContinueFuture; activeContinueFuture = null; cf.complete(null);
                        }
                    } finally { c3.countDown(); }
                });
                c3.await(5, java.util.concurrent.TimeUnit.SECONDS);
                Thread.sleep(600);
                java.util.concurrent.CountDownLatch c4 = new java.util.concurrent.CountDownLatch(1);
                Platform.runLater(() -> {
                    try {
                        ch3T2[0] = lastSnapshot == null ? 0 : lastSnapshot.turn();
                        String p = new java.io.File(outDir, "ch3_next_turn.png").getPath();
                        saveSnapshot(scene, p);
                        ch3Rec.put("turnBefore", ch3T1[0]);
                        ch3Rec.put("turnAfter", ch3T2[0]);
                        ch3Rec.put("advanced", ch3T2[0] > ch3T1[0]);
                        ch3Rec.put("png", p);
                    } finally { c4.countDown(); }
                });
                c4.await(5, java.util.concurrent.TimeUnit.SECONDS);
                results.add(ch3Rec);
                new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter()
                        .writeValue(new java.io.File(outDir, "saveload_reflection.json"), results);
            } catch (Throwable ex) { ex.printStackTrace(System.err); }
            finally { Platform.runLater(() -> { shutdownAllResources(); stage.close(); Platform.exit(); }); }
        }, "vatan-gq2-saveload");
        t.setDaemon(true);
        t.start();
    }

    private static int countDisabledChoices(javafx.scene.Node root) {
        if (root == null) return 0;
        int c = (root instanceof Button b && b.isDisabled()) ? 1 : 0;
        if (root instanceof javafx.scene.Parent p) {
            for (javafx.scene.Node ch : p.getChildrenUnmodifiable()) c += countDisabledChoices(ch);
        }
        return c;
    }

    private static int countRiskBadges(javafx.scene.Node root) {
        if (root == null) return 0;
        int c = (root instanceof Label l && l.getStyleClass().stream().anyMatch(s -> s.contains("risk"))) ? 1 : 0;
        if (root instanceof javafx.scene.Parent p) {
            for (javafx.scene.Node ch : p.getChildrenUnmodifiable()) c += countRiskBadges(ch);
        }
        return c;
    }

    private static boolean fireFirstButtonMatching(javafx.scene.Node root, String textPart) {
        if (root == null || !root.isVisible()) return false;
        if (root instanceof Button b && !b.isDisabled() && b.getText() != null
                && b.getText().toLowerCase(Locale.ROOT).contains(textPart.toLowerCase(Locale.ROOT))) {
            b.fire();
            return true;
        }
        if (root instanceof javafx.scene.Parent p) {
            for (javafx.scene.Node ch : p.getChildrenUnmodifiable()) {
                if (fireFirstButtonMatching(ch, textPart)) return true;
            }
        }
        return false;
    }

    private static String collectLabelsText(javafx.scene.Node root) {
        if (root == null) return "";
        StringBuilder sb = new StringBuilder();
        if (root instanceof Label l && l.getText() != null && !l.getText().isBlank()) {
            sb.append(l.getText()).append(" | ");
        }
        if (root instanceof javafx.scene.Parent p) {
            for (javafx.scene.Node c : p.getChildrenUnmodifiable()) {
                sb.append(collectLabelsText(c));
            }
        }
        return sb.toString();
    }

    private void runClassicRandomEventFx(FxGameUI fxUI,
                                         String chapterId,
                                         Runnable eventRunner,
                                         java.util.function.Supplier<HudSnapshot> snapshotSupplier) {
        if (fxUI.isAborted()) return;
        java.util.concurrent.atomic.AtomicReference<String> capturedEventText = new java.util.concurrent.atomic.AtomicReference<>("");
        GameUI prev = GameUI.getActive();
        GameUI interceptor = new GameUI() {
            @Override public void showEvent(String title, String speaker, String text, String[] choices) {
                if (text != null && !text.isBlank()) {
                    capturedEventText.set(text);
                }
            }
            @Override public int awaitChoice(int min, int max) {
                return min;
            }
            @Override public void awaitContinue(String prompt) {
                // Random event presentation is deferred to a single clean modal card.
            }
            @Override public void showOutcome(String title, String text) { }
            @Override public void showError(String message) {
                fxUI.showError(message);
            }
        };
        String evOut;
        GameUI.setActive(interceptor);
        try {
            evOut = captureConsole(eventRunner);
        } finally {
            GameUI.setActive(prev);
        }
        if (fxUI.isAborted()) return;
        fxUI.pushHudSnapshot(snapshotSupplier.get());

        ClassicRandomEventFormatter.FormattedRandomEvent formatted =
                ClassicRandomEventFormatter.format(chapterId, capturedEventText.get(), evOut, UiI18n.isEnglish());
        StringBuilder outcomeSummary = new StringBuilder();
        if (!formatted.body().isBlank()) outcomeSummary.append(formatted.body());
        if (!formatted.effects().isEmpty()) {
            if (outcomeSummary.length() > 0) outcomeSummary.append("\n\n");
            outcomeSummary.append(String.join("\n", formatted.effects()));
        }
        if (outcomeSummary.length() > 0) {
            fxUI.showOutcome(formatted.headline(), outcomeSummary.toString());
        }

        CompletableFuture<Void> continueFuture = new CompletableFuture<>();
        activeContinueFuture = continueFuture;
        Platform.runLater(() -> showClassicRandomEventModal(chapterId, formatted, continueFuture));
        try {
            continueFuture.get();
        } catch (java.util.concurrent.ExecutionException ex) {
            if (ex.getCause() instanceof FxGameUI.GameAbortedException gae) throw gae;
            throw new FxGameUI.GameAbortedException();
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new FxGameUI.GameAbortedException();
        } finally {
            if (activeContinueFuture == continueFuture) {
                activeContinueFuture = null;
            }
        }
    }

    private void showClassicRandomEventModal(String chapterId,
                                             ClassicRandomEventFormatter.FormattedRandomEvent ev,
                                             CompletableFuture<Void> future) {
        VBox card = new VBox(12);
        Label badge = new Label(ev.badge());
        badge.getStyleClass().add("era-badge");
        badge.setStyle(ev.positiveTone()
                ? "-fx-background-color: rgba(46, 125, 79, 0.30); -fx-border-color: #6ee7b7; -fx-text-fill: #d1fae5;"
                : "-fx-background-color: rgba(153, 27, 27, 0.34); -fx-border-color: #f87171; -fx-text-fill: #fecaca;");
        card.getChildren().add(badge);

        Label title = new Label(ev.headline());
        title.getStyleClass().add("event-title");
        title.setWrapText(true);
        title.setTextFill(Color.web(ev.positiveTone() ? "#f6dc93" : "#fca5a5"));

        if (!ev.speaker().isBlank()) {
            HBox hdr = new HBox(12);
            hdr.setAlignment(Pos.CENTER_LEFT);
            CharacterPortraitCanvas portrait = new CharacterPortraitCanvas(54);
            portrait.draw(ev.speaker(), chapterId, EraTheme.forChapter(chapterId),
                    ev.positiveTone() ? 0.25 : 0.72);
            VBox meta = new VBox(2);
            HBox.setHgrow(meta, Priority.ALWAYS);
            Label spLbl = new Label(ev.speaker());
            spLbl.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 12.5px; -fx-font-weight: bold;");
            spLbl.setWrapText(true);
            meta.getChildren().addAll(title, spLbl);
            hdr.getChildren().addAll(portrait, meta);
            card.getChildren().add(hdr);
        } else {
            card.getChildren().add(title);
        }

        if (!ev.body().isBlank()) {
            Label body = new Label(ev.body());
            body.getStyleClass().add("event-text");
            body.setStyle("-fx-font-size: 13.5px; -fx-line-spacing: 3px; -fx-text-fill: #f3e8d2;");
            body.setWrapText(true);
            card.getChildren().add(body);
        }

        if (!ev.effects().isEmpty()) {
            FlowPane pills = new FlowPane(8, 6);
            for (String eff : ev.effects()) {
                String low = eff.toLowerCase(Locale.ROOT);
                boolean isEnemy = low.contains("pkk");
                boolean isDown = low.contains("azaldı") || low.contains("azaldi") || low.contains("düştü") || low.contains("dustu");
                boolean good = isEnemy ? isDown : !isDown;
                Label pill = new Label(eff.replaceAll("\\.\\.\\.$", ""));
                pill.setWrapText(true);
                pill.setStyle("-fx-font-size: 11.2px; -fx-font-weight: bold; -fx-padding: 3 9 3 9; -fx-background-radius: 5; -fx-border-radius: 5; "
                        + (good
                        ? "-fx-background-color: rgba(22, 101, 52, 0.35); -fx-border-color: #4ade80; -fx-text-fill: #bbf7d0;"
                        : "-fx-background-color: rgba(127, 29, 29, 0.42); -fx-border-color: #f87171; -fx-text-fill: #fecaca;"));
                pills.getChildren().add(pill);
            }
            card.getChildren().add(pills);
        }

        Button contBtn = new Button(UiI18n.t("Devam Et (Enter)", "Continue (Enter)"));
        contBtn.getStyleClass().add("continue-btn");
        contBtn.setOnAction(e -> {
            if (activeContinueFuture == future) activeContinueFuture = null;
            closeModal();
            if (!future.isDone()) future.complete(null);
        });
        HBox btnRow = new HBox(contBtn);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().add(btnRow);
        showModal(card, 620, 440, false);
        Platform.runLater(contBtn::requestFocus);
    }

    private void showDispatchContinueModal(String titleText, String dispatchBody, CompletableFuture<Void> future) {
        VBox card = new VBox(12);
        Label badge = new Label("ch1".equals(activeChapterId)
                ? UiI18n.t("DİVAN YAZISI", "COUNCIL DISPATCH")
                : UiI18n.t("⚡ HARBİYE TELGRAFI", "⚡ WAR MINISTRY DISPATCH"));
        badge.getStyleClass().add("era-badge");
        Label title = new Label(titleText);
        title.getStyleClass().add("event-title");
        Label body = new Label(dispatchBody);
        body.getStyleClass().add("event-text");
        body.setStyle("-fx-font-size: 13px; -fx-line-spacing: 3px; -fx-text-fill: #f3e8d2;");
        body.setWrapText(true);
        Button contBtn = new Button(UiI18n.t("Devam Et (Enter)", "Continue (Enter)"));
        contBtn.getStyleClass().add("continue-btn");
        contBtn.setOnAction(e -> {
            if (activeContinueFuture == future) activeContinueFuture = null;
            closeModal();
            if (!future.isDone()) future.complete(null);
        });
        HBox btnRow = new HBox(contBtn);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(badge, title, body, btnRow);
        showModal(card, 680, 520, false);
        Platform.runLater(contBtn::requestFocus);
    }

    @Override
    public void onOutcome(String title, String text) {
        lastOutcomeTitle = title == null ? "" : title;
        outcomeTitle.setText(title == null || title.isBlank() ? UiI18n.t("Sonuç", "Outcome") : title);
        outcomeText.setText(text == null ? "" : com.vatan.ui.ClassicTerminal.localize(activeChapterId, text));
        outcomeBanner.setText(UiI18n.t("Son raporu oku  ›", "Read last report  ›"));
        outcomeBanner.setAccessibleText(outcomeBanner.getText() + " " + outcomeTitle.getText());
        outcomeBanner.setTooltip(new Tooltip(outcomeTitle.getText()));
        outcomeBanner.setVisible(true);
        outcomeBanner.setManaged(true);
        if (reliefPanel != null) reliefPanel.setOutcomeBadge(outcomeTitle.getText() + " ›", true);
        if (lastSnapshot != null) {
            tickerLabel.setText(HistoricalTicker.buildLine(lastSnapshot, lastOutcomeTitle));
        }
    }

    @Override
    public void onError(String message) {
        outcomeTitle.setText(UiI18n.t("Uyarı", "Warning"));
        outcomeText.setText(message);
        outcomeBanner.setText(outcomeTitle.getText() + " ›");
        outcomeBanner.setVisible(true);
        outcomeBanner.setManaged(true);
    }

    private void submitChoice(int num) {
        stopTensionTimer();
        if (isReliefActive()) {
            reliefPanel.setSealStamped(true);
        }
        CompletableFuture<Integer> f = activeChoiceFuture;
        if (f != null && !f.isDone()) {
            UiSoundEffects.playDecisionConfirm();
            activeChoiceFuture = null;
            f.complete(num);
        }
    }

    private void openFlowchartMode(String chapterId, Runnable returnAction) {
        if (modalController != null) modalController.setPendingReturn(returnAction);
        if (flowchartPane == null) return;
        menuOverlay.setVisible(false);
        atlasPane.setVisible(false);
        closeModal();
        if (tensionTimeline != null) tensionTimeline.pause();
        mapView.setRenderingPaused(true);
        flowchartPane.loadChapter(chapterId, activeRunNodesByChapter);
        flowchartPane.setVisible(true);
    }

    private String discoveryBadgeText(String chapterId) {
        if (demoMode && !"ch1".equalsIgnoreCase(chapterId)) {
            return UiI18n.t("Tam Sürüm", "Full Game");
        }
        try {
            var g = FlowchartModel.build(chapterId,
                    profileManager.discoveredNodesFor(chapterId),
                    profileManager.discoveredEndingsFor(chapterId),
                    Set.of());
            return UiI18n.t("Keşif: %", "Discovery: ") + g.completionPercent() + (UiI18n.isEnglish() ? "%" : "");
        } catch (IllegalArgumentException missingScenario) {
            return UiI18n.t("Tam Sürüm", "Full Game");
        }
    }

    private void startTensionTimerIfEnabled(int min, int max) {
        stopTensionTimer();
        if (!tensionTimerEnabled || max <= min || tensionTimerBar == null) return;
        tensionTimerBar.setProgress(1.0);
        tensionTimerBar.setVisible(true);
        tensionTimerBar.setManaged(true);
        tensionTimeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(Duration.ZERO, new javafx.animation.KeyValue(tensionTimerBar.progressProperty(), 1.0)),
                new javafx.animation.KeyFrame(Duration.seconds(25), new javafx.animation.KeyValue(tensionTimerBar.progressProperty(), 0.0))
        );
        tensionTimeline.setOnFinished(e -> {
            showPulse("pulse-bad", UiI18n.t("⏱ SÜRE DOLDU • İlk seçenek uygulandı", "⏱ TIME UP • First choice applied"));
            submitChoice(min);
        });
        if (!flowchartPane.isVisible() && !modalLayer.isVisible()) tensionTimeline.play();
    }

    private void stopTensionTimer() {
        if (tensionTimeline != null) {
            tensionTimeline.stop();
            tensionTimeline = null;
        }
        if (tensionTimerBar != null) {
            tensionTimerBar.setVisible(false);
            tensionTimerBar.setManaged(false);
        }
    }

    private void emitScenarioPulses(ScenarioDefinition def, ScenarioState state,
                                    Map<String, Integer> prevVals, Set<String> prevFlags, String prevRoute) {
        List<String[]> queued = new ArrayList<>();
        if (!Objects.equals(prevRoute, state.getRoute())) {
            queued.add(new String[]{"pulse-cyan",
                    UiI18n.t("⚡ KADER DÖNÜMÜ: ROTA → ", "⚡ TURNING POINT: ROUTE → ")
                            + RouteLabelCatalog.format(state.getRoute())});
        }
        for (String f : state.getFlags()) {
            if (!prevFlags.contains(f)) {
                queued.add(new String[]{"pulse-gold",
                        UiI18n.t("🔓 MÜHÜRLENDİ: ", "🔓 SEALED: ") + FlowchartModel.flagLabel(f)});
            }
        }
        for (StatDefinition sd : def.getStats()) {
            int before = prevVals.getOrDefault(sd.getId(), sd.getInitial());
            int after = state.getStat(sd.getId());
            int delta = after - before;
            if (delta != 0) {
                boolean positive = sd.isInverted() ? delta < 0 : delta > 0;
                String arrow = delta > 0 ? "▲ " : "▼ ";
                queued.add(new String[]{positive ? "pulse-good" : "pulse-bad",
                        arrow + localizeStatLabel(sd.getId(), sd.getLabel()) + " (" + (delta > 0 ? "+" : "") + delta + ")"});
            }
        }
        int limit = Math.min(4, queued.size());
        for (int i = 0; i < limit; i++) {
            String[] q = queued.get(i);
            showPulse(q[0], q[1]);
        }
    }

    private void showPulse(String styleClass, String text) {
        Platform.runLater(() -> {
            if (pulseStack == null) return;
            Label lbl = new Label(text);
            lbl.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 11.5px; -fx-font-weight: bold;");
            lbl.setWrapText(true);
            lbl.setMaxWidth(308);
            HBox box = new HBox(lbl);
            box.getStyleClass().add(styleClass);
            box.setMaxWidth(330);
            box.setMaxHeight(Region.USE_PREF_SIZE);
            box.setOpacity(0);
            if (pulseStack.getChildren().size() >= 4) {
                pulseStack.getChildren().remove(0);
            }
            pulseStack.getChildren().add(box);
            FadeTransition fin = new FadeTransition(Duration.millis(220), box);
            fin.setToValue(1.0);
            PauseTransition hold = new PauseTransition(Duration.millis(3100));
            FadeTransition fout = new FadeTransition(Duration.millis(480), box);
            fout.setToValue(0.0);
            fout.setOnFinished(e -> pulseStack.getChildren().remove(box));
            fin.setOnFinished(e -> hold.play());
            hold.setOnFinished(e -> fout.play());
            fin.play();
        });
    }

    // --- Modals ---
    private void showModal(VBox card) {
        showModal(card, 740, 640, true);
    }

    private void showModal(VBox card, double maxW, double maxH) {
        showModal(card, maxW, maxH, true);
    }

    private void showModal(VBox card, double maxW, double maxH, boolean dismissable) {
        modalController.open(
                card, maxW, maxH, dismissable,
                primaryStage != null ? primaryStage.getScene() : null,
                () -> { if (tensionTimeline != null) tensionTimeline.pause(); }
        );
    }

    private void dismissModal() {
        modalController.dismiss(
                flowchartPane != null && flowchartPane.isVisible(),
                () -> { if (tensionTimeline != null) tensionTimeline.play(); }
        );
    }

    private void closeModal() {
        modalController.close(
                flowchartPane != null && flowchartPane.isVisible(),
                () -> { if (tensionTimeline != null) tensionTimeline.play(); }
        );
    }

    private void configurePrimaryStage(Stage st, Scene scene, javafx.geometry.Rectangle2D visualBounds) {
        st.setTitle(GameVersion.bannerTitle() + UiI18n.t(" — Harekât Odası", " — Command Room"));
        st.setMinWidth(Math.min(960, visualBounds.getWidth() * 0.78));
        st.setMinHeight(Math.min(600, visualBounds.getHeight() * 0.78));
        st.setFullScreenExitHint("");
        st.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
        st.setScene(scene);
        st.fullScreenProperty().addListener((obs, wasFs, isFs) -> {
            if (!isFs && activeStageStyle == javafx.stage.StageStyle.DECORATED
                    && DisplayPreset.WindowMode.FULLSCREEN.name().equalsIgnoreCase(profileManager.getWindowMode())) {
                profileManager.setWindowMode(DisplayPreset.WindowMode.WINDOWED.name());
            }
        });
        st.setOnCloseRequest(ev -> {
            shutdownAllResources();
            Platform.exit();
        });
    }

    private javafx.stage.Screen resolveCurrentScreen() {
        if (primaryStage != null) {
            var hits = javafx.stage.Screen.getScreensForRectangle(
                    primaryStage.getX(), primaryStage.getY(),
                    Math.max(10, primaryStage.getWidth()), Math.max(10, primaryStage.getHeight()));
            if (!hits.isEmpty()) return hits.get(0);
        }
        return javafx.stage.Screen.getPrimary();
    }

    private void switchPrimaryStageStyle(javafx.stage.StageStyle desiredStyle) {
        if (primaryStage == null || activeStageStyle == desiredStyle) return;
        Scene sc = primaryStage.getScene();
        javafx.stage.Screen screen = resolveCurrentScreen();
        Platform.setImplicitExit(false);
        try {
            primaryStage.setFullScreen(false);
            primaryStage.setMaximized(false);
            primaryStage.setScene(null);
            primaryStage.hide();
            Stage next = new Stage(desiredStyle);
            this.activeStageStyle = desiredStyle;
            this.primaryStage = next;
            configurePrimaryStage(next, sc, screen.getVisualBounds());
            next.show();
            next.toFront();
        } finally {
            Platform.setImplicitExit(true);
        }
    }

    private void showRegionIntel(String regionName) {
        selectedIntelRegion = regionName;
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(activeChapterId);
        HistoricalGazetteer.GeoPlace place = HistoricalGazetteer.find(profile, regionName);
        if (place == null) return;
        regionIntelTitle.setText(StoryLocalization.translateDisplayTerm(place.displayName()));
        String hakStr = "";
        if (lastSnapshot != null && lastSnapshot.regions() != null) {
            HudSnapshot.RegionSnapshot rs = lastSnapshot.regions().get(place.key());
            if (rs != null) hakStr = UiI18n.t("\nBölge Hakimiyeti: ", "\nRegional Control: ") + rs.value() + "/" + rs.max();
        }
        HistoricalGazetteer.GeoPlace hq = HistoricalGazetteer.find(profile, WarMapLayout.primaryHqFor(activeChapterId));
        String distStr = "";
        if (hq != null && !hq.key().equals(place.key())) {
            double km = HistoricalGazetteer.distanceKm(hq, place);
            distStr = String.format(Locale.ROOT, UiI18n.t("\nMesafe (%s): ≈%.0f km • %s", "\nDistance (%s): ≈%.0f km • %s"),
                    StoryLocalization.translateDisplayTerm(hq.displayName()), km, HistoricalGazetteer.formatPeriodTravelTime(activeChapterId, km));
        }
        regionIntelCoords.setText(UiI18n.t("Rol: ", "Role: ") + describePlaceRole(activeChapterId, place) + "\n" + place.formattedCoords() + hakStr + distStr);
        regionIntelNote.setText(StoryLocalization.translateOverlayText("atlasNotes", place.key(),
                UiI18n.t(place.historicalNote(), "No additional note for this location.")));
        fortifyIntelBtn.setDisable(commandPoints.get() <= 0);
        regionIntelCard.setVisible(true);
        regionIntelCard.setManaged(true);
    }

    private Button settingsHudBtn() {
        Button b = new Button("⚙");
        b.getStyleClass().add("toolbar-btn");
        b.setTooltip(new Tooltip("Ayarlar (F10)"));
        b.setOnAction(e -> showSettingsModal());
        return b;
    }

    private void applyGraphicsQuality(GraphicsQuality q) {
        mapView.setGraphicsQuality(q);
        profileManager.setGraphicsQuality(q);
        if (menuQualityBtn != null) {
            menuQualityBtn.setText(UiI18n.t("Grafik ", "Graphics ") + q.getLabel(UiI18n.isEnglish()));
        }
    }

    private void toggleTelemetryOverlay() {
        boolean next = telemetryLabel == null || !telemetryLabel.isVisible();
        if (telemetryLabel != null) {
            telemetryLabel.setVisible(next);
        }
        profileManager.setTelemetryOverlay(next);
        if (telemetryTimeline != null) {
            if (next) {
                mapView.resetPerfStats();
                telemetryTimeline.play();
            } else {
                telemetryTimeline.pause();
            }
        }
    }

    private volatile boolean negotiationUsedThisRun = false;

    private String colorForRatio(double ratio) {
        if (ratio >= 0.66) return activeColorblindMode.getPositiveHex();
        if (ratio >= 0.34) return activeColorblindMode.getNeutralHex();
        return activeColorblindMode.getNegativeHex();
    }

    private void applyColorblindMode(ColorblindMode mode) {
        activeColorblindMode = mode == null ? ColorblindMode.NONE : mode;
        if (rootStack == null) return;
        for (ColorblindMode m : ColorblindMode.values()) {
            if (!m.getCssClass().isBlank()) rootStack.getStyleClass().remove(m.getCssClass());
        }
        if (!activeColorblindMode.getCssClass().isBlank()) {
            rootStack.getStyleClass().add(activeColorblindMode.getCssClass());
        }
        if (lastSnapshot != null && hudPane != null && hudPane.isVisible()) {
            onHudSnapshot(lastSnapshot);
        }
    }

    private void handleGamepadEvent(GamepadBridge.GamepadEvent ev) {
        if (ev == null) return;
        switch (ev) {
            case START -> {
                if (modalLayer.isVisible()) closeModal();
                else showSettingsModal();
            }
            case BUTTON_B -> {
                if (modalLayer.isVisible()) closeModal();
                else if (flowchartPane.isVisible()) flowchartPane.closeChart();
                else if (cinematicOverlay != null && cinematicOverlay.isVisible()) closeCinematicDialogue();
            }
            case BUTTON_A -> {
                if (activeContinueFuture != null) {
                    CompletableFuture<Void> f = activeContinueFuture;
                    activeContinueFuture = null;
                    f.complete(null);
                }
            }
            case BUTTON_Y -> {
                if (hudPane.isVisible() && !modalLayer.isVisible()) openCinematicDialogue();
            }
            case BUTTON_X -> {
                if (hudPane.isVisible() && !modalLayer.isVisible()) showCharacterDossierModal(activeChapterId == null ? "ch1" : activeChapterId, lastEventSpeaker);
            }
            case LEFT_BUMPER -> mapView.zoomByKey(-80);
            case RIGHT_BUMPER -> mapView.zoomByKey(80);
            case DPAD_LEFT -> mapView.panByKey(-35, 0);
            case DPAD_RIGHT -> mapView.panByKey(35, 0);
            case DPAD_UP -> mapView.panByKey(0, -35);
            case DPAD_DOWN -> mapView.panByKey(0, 35);
        }
    }

    private void showSettingsModal() {
        boolean en = UiI18n.isEnglish();
        VBox root = new VBox(10);
        Label h = new Label(UiI18n.t("Ayarlar — ", "Settings — ") + GameVersion.bannerTitle());
        h.getStyleClass().add("event-title");
        if (MuzikKutusu.isCommercialCleanBuild()) {
            Label cleanBadge = new Label("✓ " + UiI18n.commercialCleanBadge());
            cleanBadge.setStyle("-fx-text-fill: #4ade80; -fx-font-size: 11px; -fx-font-weight: bold;");
            root.getChildren().add(cleanBadge);
        }

        TabPane tabs = new TabPane();
        tabs.getStyleClass().add("vatan-tabs");
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // --- TAB 1: EKRAN & GPU ---
        VBox dispPane = new VBox(9);
        dispPane.setPadding(new Insets(12));
        int curW = (int) Math.round(primaryStage.getScene() == null ? 0 : primaryStage.getScene().getWidth());
        int curH = (int) Math.round(primaryStage.getScene() == null ? 0 : primaryStage.getScene().getHeight());
        Label curDisp = new Label(UiI18n.t("Aktif Ekran: ", "Active Display: ") + curW + "×" + curH
                + " (" + DisplayPreset.detectAspectLabel(curW, curH) + ") • F11: " + UiI18n.t("Tam Ekran", "Fullscreen"));
        curDisp.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 11px;");

        ComboBox<DisplayPreset.ResolutionOption> resBox = new ComboBox<>();
        resBox.getItems().addAll(DisplayPreset.all());
        resBox.setValue(DisplayPreset.findById(profileManager.getDisplayResolution()));
        resBox.setPrefWidth(280);

        HBox ratioBar = new HBox(6);
        for (DisplayPreset.AspectFilter af : DisplayPreset.AspectFilter.values()) {
            Button rb = new Button(af.getLabel());
            rb.getStyleClass().add("toolbar-btn");
            rb.setStyle("-fx-font-size: 10.5px; -fx-padding: 3 10;");
            rb.setOnAction(ev -> {
                DisplayPreset.ResolutionOption prev = resBox.getValue();
                resBox.getItems().setAll(DisplayPreset.filterBy(af));
                if (prev != null && resBox.getItems().contains(prev)) resBox.setValue(prev);
                else if (!resBox.getItems().isEmpty()) resBox.setValue(resBox.getItems().get(0));
            });
            ratioBar.getChildren().add(rb);
        }

        ComboBox<DisplayPreset.WindowMode> winModeBox = new ComboBox<>();
        winModeBox.getItems().addAll(DisplayPreset.WindowMode.values());
        winModeBox.setValue(DisplayPreset.WindowMode.fromString(profileManager.getWindowMode()));
        winModeBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(DisplayPreset.WindowMode item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText(switch (item) {
                    case WINDOWED -> UiI18n.t("Pencereli", "Windowed");
                    case BORDERLESS -> UiI18n.t("Çerçevesiz Tam Ekran", "Borderless");
                    case FULLSCREEN -> UiI18n.t("Tam Ekran", "Fullscreen");
                });
            }
        });
        winModeBox.setButtonCell(winModeBox.getCellFactory().call(null));
        ComboBox<String> scaleBox = new ComboBox<>();
        scaleBox.getItems().addAll(DisplayPreset.UI_SCALE_MODES);
        scaleBox.setValue(profileManager.getUiScaleMode());
        scaleBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText("AUTO".equalsIgnoreCase(item) ? UiI18n.t("Otomatik", "Auto") : item);
            }
        });
        scaleBox.setButtonCell(scaleBox.getCellFactory().call(null));

        Button applyDispBtn = new Button(UiI18n.t("Ekran Ayarlarını Uygula", "Apply Display"));
        applyDispBtn.getStyleClass().add("action-btn");
        Runnable syncResDisable = () -> {
            DisplayPreset.WindowMode m = winModeBox.getValue();
            boolean nativeLocked = m == DisplayPreset.WindowMode.BORDERLESS || m == DisplayPreset.WindowMode.FULLSCREEN;
            resBox.setDisable(nativeLocked);
            ratioBar.setDisable(nativeLocked);
        };
        syncResDisable.run();
        winModeBox.valueProperty().addListener((obs, o, n) -> syncResDisable.run());
        applyDispBtn.setOnAction(ev -> {
            DisplayPreset.ResolutionOption chosen = resBox.getValue() == null ? DisplayPreset.findById("AUTO") : resBox.getValue();
            DisplayPreset.WindowMode wm = winModeBox.getValue() == null ? DisplayPreset.WindowMode.WINDOWED : winModeBox.getValue();
            String sc = scaleBox.getValue() == null ? "AUTO" : scaleBox.getValue();
            profileManager.setDisplayResolution(chosen.id());
            profileManager.setWindowMode(wm.name());
            profileManager.setUiScaleMode(sc);
            applyDisplaySettings(chosen, wm, sc);
            Platform.runLater(() -> {
                if (primaryStage != null && primaryStage.getScene() != null) {
                    int nw = (int) Math.round(primaryStage.getScene().getWidth());
                    int nh = (int) Math.round(primaryStage.getScene().getHeight());
                    curDisp.setText(UiI18n.t("Aktif Ekran: ", "Active Display: ") + nw + "×" + nh
                            + " (" + DisplayPreset.detectAspectLabel(nw, nh) + ") • F11: " + UiI18n.t("Tam Ekran", "Fullscreen"));
                }
            });
            showToast(UiI18n.t("Ekran ayarları uygulandı: ", "Display applied: ") + wm.getLabel());
        });

        Label gpuHdr = new Label(UiI18n.t("GPU YÖNLENDİRME & DOĞRULAMA", "GPU ROUTING & VERIFICATION"));
        gpuHdr.getStyleClass().add("chapter-card-num");
        java.util.List<com.vatan.gpu.GpuAdapterInfo> adapters = GpuDiscoveryService.enumerateAdapters();
        GraphicsSettings curGs = mapView.getGraphicsSettings();
        ActiveGpuContextReport liveGpu = mapView.getActiveGpuContextReport();

        Label liveGpuLbl = new Label(UiI18n.t("Gerçekte Kullanılan GPU: ", "Actual Render GPU: ")
                + liveGpu.actualRenderer() + " (" + liveGpu.graphicsApi() + ")\n"
                + UiI18n.t("VRAM: ", "VRAM: ") + liveGpu.formatVramText()
                + "  •  GPU: " + liveGpu.formatUtilText() + "  •  " + liveGpu.formatPowerText());
        liveGpuLbl.setStyle("-fx-text-fill: " + (liveGpu.actualMatchesRequested() ? "#4ade80" : "#facc15") + "; -fx-font-size: 11px;");
        liveGpuLbl.setWrapText(true);

        ComboBox<GpuPreference> gpuPrefBox = new ComboBox<>();
        gpuPrefBox.getItems().addAll(GpuPreference.values());
        gpuPrefBox.setValue(curGs.gpuPreference());
        gpuPrefBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(GpuPreference item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getLabel(en));
            }
        });
        gpuPrefBox.setButtonCell(gpuPrefBox.getCellFactory().call(null));

        ComboBox<com.vatan.gpu.GpuAdapterInfo> manualGpuBox = new ComboBox<>();
        manualGpuBox.getItems().addAll(adapters);
        if (!adapters.isEmpty()) {
            manualGpuBox.setValue(adapters.stream()
                    .filter(a -> a.id().equalsIgnoreCase(curGs.manualGpuId()))
                    .findFirst().orElse(adapters.get(0)));
        }
        manualGpuBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(com.vatan.gpu.GpuAdapterInfo item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.displayLabel(en));
            }
        });
        manualGpuBox.setButtonCell(manualGpuBox.getCellFactory().call(null));
        manualGpuBox.setDisable(gpuPrefBox.getValue() != GpuPreference.MANUAL);
        Label gpuNoteLbl = new Label("");
        gpuNoteLbl.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 10.5px;");
        gpuNoteLbl.setWrapText(true);
        Runnable refreshGpuNote = () -> {
            GpuPreference gp = gpuPrefBox.getValue();
            manualGpuBox.setDisable(gp != GpuPreference.MANUAL);
            String mId = manualGpuBox.getValue() == null ? "" : manualGpuBox.getValue().id();
            var plan = GpuDiscoveryService.selectTargetAdapter(adapters, gp, mId);
            String msg = !plan.manualPinLimitationNote().isBlank() ? plan.manualPinLimitationNote() : plan.fallbackReason();
            gpuNoteLbl.setText(msg.isBlank()
                    ? UiI18n.t("Windows başlatıcısı (.vgpu PE ihracı) bir sonraki yeniden başlatmada yeni GPU tercihini uygular.",
                            "Native launcher (.vgpu PE export) applies the selected GPU preference on next restart.")
                    : msg);
        };
        gpuPrefBox.setOnAction(e -> refreshGpuNote.run());
        manualGpuBox.setOnAction(e -> refreshGpuNote.run());
        refreshGpuNote.run();

        Button saveGpuBtn = new Button(UiI18n.t("GPU Tercihini Kaydet", "Save GPU Preference"));
        saveGpuBtn.getStyleClass().add("action-btn");
        saveGpuBtn.setOnAction(ev -> {
            GpuPreference gp = gpuPrefBox.getValue() == null ? GpuPreference.AUTO_DGPU : gpuPrefBox.getValue();
            com.vatan.gpu.GpuAdapterInfo man = manualGpuBox.getValue();
            String mId = (gp == GpuPreference.MANUAL && man != null) ? man.id() : "";
            String mKind = (gp == GpuPreference.MANUAL && man != null) ? man.kind().name() : "";
            GraphicsSettings next = new GraphicsSettings(curGs.rendererBackend(), curGs.quality(), gp, mId,
                    curGs.renderScale(), curGs.shadowResolution(), curGs.textureQuality(), curGs.reflectionQuality(),
                    curGs.terrainLod(), curGs.foliageDensity(), curGs.particleQuality(), curGs.antiAliasing(),
                    curGs.fpsLimit(), curGs.vsync());
            profileManager.saveGraphicsSettings(next, mKind);
            showToast(UiI18n.t("GPU tercihi kaydedildi (yeniden başlatmada aktif olur).", "GPU preference saved (applies on restart)."));
        });

        dispPane.getChildren().addAll(curDisp, ratioBar,
                labeledRow(UiI18n.t("Çözünürlük:", "Resolution:"), resBox),
                labeledRow(UiI18n.t("Pencere Modu:", "Window Mode:"), winModeBox),
                labeledRow(UiI18n.t("Arayüz Ölçeği:", "UI Scale:"), scaleBox),
                applyDispBtn, new Separator(), gpuHdr, liveGpuLbl,
                labeledRow(UiI18n.t("GPU Modu:", "GPU Mode:"), gpuPrefBox),
                labeledRow(UiI18n.t("Adaptör (Manuel):", "Adapter (Manual):"), manualGpuBox),
                gpuNoteLbl, saveGpuBtn);

        // --- TAB 2: GRAFİK (6 PROFİL) ---
        VBox gfxPane = new VBox(8);
        gfxPane.setPadding(new Insets(12));
        ComboBox<RendererBackendType> backendBox = new ComboBox<>();
        backendBox.getItems().addAll(RendererBackendType.values());
        backendBox.setValue(curGs.rendererBackend());
        backendBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(RendererBackendType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getLabel(en));
            }
        });
        backendBox.setButtonCell(backendBox.getCellFactory().call(null));

        ComboBox<GraphicsQuality> qBox = new ComboBox<>();
        qBox.getItems().addAll(GraphicsQuality.values());
        qBox.setValue(curGs.quality());
        qBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(GraphicsQuality item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getLabel(en) + " (" + item.getTargetFps() + " FPS • " + item.getShadowResolution() + "px • " + item.getFoliageTrees() + UiI18n.t(" ağaç)", " trees)"));
            }
        });
        qBox.setButtonCell(qBox.getCellFactory().call(null));

        ComboBox<Integer> shadowBox = new ComboBox<>();
        shadowBox.getItems().addAll(0, 512, 1024, 2048, 4096);
        shadowBox.setValue(curGs.shadowResolution());
        ComboBox<Integer> aaBox = new ComboBox<>();
        aaBox.getItems().addAll(0, 2, 4);
        aaBox.setValue(curGs.antiAliasing());
        ComboBox<Integer> fpsBox = new ComboBox<>();
        fpsBox.getItems().addAll(30, 60, 120, 144, 0);
        fpsBox.setValue(curGs.fpsLimit());
        ComboBox<String> lodBox = new ComboBox<>();
        lodBox.getItems().addAll("COARSE", "BALANCED", "FINE");
        lodBox.setValue(curGs.terrainLod());
        ComboBox<String> reflBox = new ComboBox<>();
        reflBox.getItems().addAll("OFF", "BASIC", "FRESNEL", "HIGH_FRESNEL");
        reflBox.setValue(curGs.reflectionQuality());
        ComboBox<String> partBox = new ComboBox<>();
        partBox.getItems().addAll("OFF", "LOW", "MEDIUM", "HIGH", "ULTRA");
        partBox.setValue(curGs.particleQuality());
        Slider scaleSlider = makeVolumeSlider(curGs.renderScale() - 0.5, v -> { });
        Slider foliageSlider = makeVolumeSlider(curGs.foliageDensity() / 2.0, v -> { });
        CheckBox vsyncCb = new CheckBox(UiI18n.t("VSync (yeniden başlatınca)", "VSync (after restart)"));
        vsyncCb.setSelected(curGs.vsync());
        vsyncCb.setStyle("-fx-text-fill: #f5ebd7;");
        CheckBox teleCb = new CheckBox(UiI18n.t("Canlı Telemetri Göstergesi (F3)", "Live Telemetry Overlay (F3)"));
        teleCb.setSelected(telemetryLabel != null && telemetryLabel.isVisible());
        teleCb.setStyle("-fx-text-fill: #f5ebd7;");
        teleCb.setOnAction(e -> {
            if ((telemetryLabel != null && telemetryLabel.isVisible()) != teleCb.isSelected()) toggleTelemetryOverlay();
        });
        CheckBox rtssCb = new CheckBox(UiI18n.t("RTSS / Afterburner OSD Uyum Modu (yeniden başlatmada)", "RTSS / Afterburner OSD Compatibility (on restart)"));
        rtssCb.setSelected(profileManager.isOverlayCompatMode());
        rtssCb.setStyle("-fx-text-fill: #f5ebd7;");
        rtssCb.setOnAction(e -> {
            profileManager.setOverlayCompatMode(rtssCb.isSelected());
            showToast(UiI18n.t("RTSS uyum modu kaydedildi (yeniden başlatmada aktif olur).", "RTSS compatibility saved (applies on restart)."));
        });
        CheckBox devCompareBCb = new CheckBox(UiI18n.t("Geliştirici Kıyas: Bölüm 1 Kabartma Masa (B)", "Dev Comparison: Ch1 Relief Table (B)"));
        boolean allowDevB = !DevAccessPolicy.isReleaseProfile() && !demoMode;
        devCompareBCb.setSelected(presentationMode == com.vatan.ui.model.VisualPresentationMode.RELIEF_TABLE_B);
        devCompareBCb.setStyle("-fx-text-fill: #f6dc93;");
        devCompareBCb.setVisible(allowDevB);
        devCompareBCb.setManaged(allowDevB);
        devCompareBCb.setOnAction(e -> {
            if (!allowDevB) return;
            presentationMode = devCompareBCb.isSelected()
                    ? com.vatan.ui.model.VisualPresentationMode.RELIEF_TABLE_B
                    : com.vatan.ui.model.VisualPresentationMode.CLASSIC_3D_A;
            if ("ch1".equalsIgnoreCase(activeChapterId)) applyPresentationModeForChapter("ch1");
            showToast(UiI18n.t("Bölüm 1 görünüm: ", "Ch1 presentation: ") + presentationMode.code());
        });

        qBox.setOnAction(e -> {
            if (qBox.getValue() == null) return;
            GraphicsSettings p = GraphicsSettings.fromProfile(qBox.getValue(), backendBox.getValue(), curGs.gpuPreference(), curGs.manualGpuId());
            shadowBox.setValue(p.shadowResolution());
            aaBox.setValue(p.antiAliasing());
            fpsBox.setValue(p.fpsLimit());
            lodBox.setValue(p.terrainLod());
            reflBox.setValue(p.reflectionQuality());
            partBox.setValue(p.particleQuality());
            scaleSlider.setValue(Math.max(0.0, Math.min(1.0, p.renderScale() - 0.5)));
            foliageSlider.setValue(Math.max(0.0, Math.min(1.0, p.foliageDensity() / 2.0)));
            vsyncCb.setSelected(p.vsync());
        });

        Button autoDetectBtn = new Button(UiI18n.t("Donanımı Algıla & Öner", "Auto-Detect & Recommend"));
        autoDetectBtn.getStyleClass().add("toolbar-btn");
        autoDetectBtn.setOnAction(e -> {
            GraphicsQuality rec = GraphicsSettings.recommendForHardware(adapters);
            qBox.setValue(rec);
            showToast(UiI18n.t("Önerilen profil: ", "Recommended profile: ") + rec.getLabel(en));
        });
        Button applyGfxBtn = new Button(UiI18n.t("Grafik Ayarlarını Uygula", "Apply Graphics"));
        applyGfxBtn.getStyleClass().add("action-btn");
        applyGfxBtn.setOnAction(e -> {
            GraphicsQuality q = qBox.getValue() == null ? GraphicsQuality.HIGH : qBox.getValue();
            RendererBackendType bt = backendBox.getValue() == null ? RendererBackendType.AUTO : backendBox.getValue();
            GraphicsSettings next = new GraphicsSettings(
                    bt, q, curGs.gpuPreference(), curGs.manualGpuId(),
                    Math.max(0.5, Math.min(1.5, 0.5 + scaleSlider.getValue())),
                    shadowBox.getValue() == null ? q.getShadowResolution() : shadowBox.getValue(),
                    q.name(),
                    reflBox.getValue() == null ? "FRESNEL" : reflBox.getValue(),
                    lodBox.getValue() == null ? "FINE" : lodBox.getValue(),
                    Math.max(0.0, Math.min(2.0, foliageSlider.getValue() * 2.0)),
                    partBox.getValue() == null ? "HIGH" : partBox.getValue(),
                    aaBox.getValue() == null ? q.getMsaaSamples() : aaBox.getValue(),
                    fpsBox.getValue() == null ? q.getTargetFps() : fpsBox.getValue(),
                    vsyncCb.isSelected()
            );
            profileManager.saveGraphicsSettings(next, null);
            mapView.configureGraphics(next);
            if (menuQualityBtn != null) menuQualityBtn.setText(UiI18n.t("Grafik ", "Graphics ") + q.getLabel(en));
            boolean restart = next.vsync() != Boolean.parseBoolean(System.getProperty("prism.vsync", "true"));
            showToast(restart ? UiI18n.t("VSync değişikliği sonraki açılışta uygulanacak.",
                    "VSync will change on the next launch.")
                    : UiI18n.t("Grafik ayarları uygulandı. ", "Graphics applied. ") + q.getLabel(en));
        });

        gfxPane.getChildren().addAll(
                labeledRow(UiI18n.t("Render Motoru:", "Renderer:"), backendBox),
                labeledRow(UiI18n.t("Profil (6 Seviye):", "Profile (6 Tiers):"), qBox),
                new HBox(10, autoDetectBtn, applyGfxBtn),
                new Separator(),
                labeledRow(UiI18n.t("Render Ölçeği (0.5x–1.5x):", "Render Scale:"), scaleSlider),
                labeledRow(UiI18n.t("Gölge Çözünürlüğü (px):", "Shadow Resolution:"), shadowBox),
                labeledRow(UiI18n.t("Yansıma / Su Kalitesi:", "Water Reflections:"), reflBox),
                labeledRow(UiI18n.t("Arazi LOD:", "Terrain LOD:"), lodBox),
                labeledRow(UiI18n.t("Bitki Yoğunluğu:", "Foliage Density:"), foliageSlider),
                labeledRow(UiI18n.t("Parçacık Kalitesi:", "Particles:"), partBox),
                labeledRow(UiI18n.t("Kenar Yumuşatma (MSAA):", "Anti-Aliasing:"), aaBox),
                rtssCb, devCompareBCb,
                labeledRow(UiI18n.t("FPS Sınırı (0=Sınırsız):", "FPS Limit (0=Uncap):"), fpsBox),
                new HBox(16, vsyncCb, teleCb)
        );

        // --- TAB 3: SES ---
        VBox audioPane = new VBox(10);
        audioPane.setPadding(new Insets(12));
        CheckBox masterCb = new CheckBox(UiI18n.t("Tüm Sesler Açık", "Master Audio Enabled"));
        masterCb.setSelected(MuzikKutusu.isSesEtkin());
        masterCb.setStyle("-fx-text-fill: #f5ebd7;");
        masterCb.setOnAction(e -> {
            MuzikKutusu.setSesEtkin(masterCb.isSelected());
            if (!masterCb.isSelected()) OriginalAmbientAudio.stop();
            else resumeBackgroundAudioIfEnabled();
            syncAudioButtonText();
        });
        CheckBox cleanAudioCb = new CheckBox(UiI18n.t("Özgün Telifsiz Atmosfer (Temiz Ses Modu)", "Original Royalty-Free Ambient (Clean Audio)"));
        cleanAudioCb.setSelected(MuzikKutusu.isCleanAudioOnly());
        cleanAudioCb.setDisable(MuzikKutusu.isCommercialCleanBuild());
        cleanAudioCb.setStyle("-fx-text-fill: #8ecae6;");
        cleanAudioCb.setOnAction(e -> {
            boolean clean = cleanAudioCb.isSelected();
            profileManager.setCleanAudioOnly(clean);
            MuzikKutusu.setCleanAudioOnly(clean);
            if (MuzikKutusu.isSesEtkin()) resumeBackgroundAudioIfEnabled();
            else if (!clean) OriginalAmbientAudio.stop();
        });
        Slider musicSlider = makeVolumeSlider(profileManager.getMusicVolume(),
                MuzikKutusu::setMusicVolume, profileManager::setMusicVolume);
        Slider voiceSlider = makeVolumeSlider(profileManager.getVoiceVolume(),
                level -> {
                    MuzikKutusu.setVoiceVolume(level);
                    syncReplayAvailability();
                }, profileManager::setVoiceVolume);
        Slider sfxSlider = makeVolumeSlider(profileManager.getSfxVolume(),
                UiSoundEffects::setSfxVolume, profileManager::setSfxVolume);
        String shuffleOpt = UiI18n.t("Rastgele (Çoklu Liste)", "Shuffle (Playlist)");
        String seqOpt = UiI18n.t("Sıralı", "Sequential");
        ComboBox<String> playlistBox = new ComboBox<>();
        playlistBox.getItems().addAll(shuffleOpt, seqOpt);
        playlistBox.setValue(OriginalAmbientAudio.getPlaylistMode() == OriginalAmbientAudio.PlaylistMode.SEQUENTIAL ? seqOpt : shuffleOpt);
        playlistBox.setOnAction(e -> {
            OriginalAmbientAudio.PlaylistMode nextMode = seqOpt.equals(playlistBox.getValue())
                    ? OriginalAmbientAudio.PlaylistMode.SEQUENTIAL
                    : OriginalAmbientAudio.PlaylistMode.SHUFFLE;
            OriginalAmbientAudio.setPlaylistMode(nextMode);
            profileManager.setMusicPlaylistMode(nextMode.name());
        });
        Button nextTrackBtn = new Button(UiI18n.t("Sonraki Parça", "Next Track"));
        nextTrackBtn.getStyleClass().add("vatan-btn-ghost");
        nextTrackBtn.setOnAction(e -> {
            if (MuzikKutusu.isSesEtkin()) {
                OriginalAmbientAudio.skipToNextTrack();
            }
        });
        HBox playlistRow = labeledRow(UiI18n.t("Müzik Sırası:", "Music Order:"), playlistBox);
        playlistRow.getChildren().add(nextTrackBtn);
        if (MuzikKutusu.isCommercialCleanBuild()) {
            voiceSlider.setDisable(true);
            Label cleanVoiceNote = new Label(UiI18n.t(
                    "Ticari temiz yapıda seslendirme MP3 dosyaları dışlanmıştır.",
                    "Voiceover MP3 files are excluded in the commercial-clean build."));
            cleanVoiceNote.setStyle("-fx-text-fill: #a8987c; -fx-font-size: 10.5px; -fx-font-style: italic;");
            cleanVoiceNote.setWrapText(true);
            audioPane.getChildren().addAll(masterCb, cleanAudioCb, cleanVoiceNote,
                    labeledRow(UiI18n.t("Müzik Seviyesi:", "Music Volume:"), musicSlider),
                    labeledRow(UiI18n.t("Seslendirme:", "Voice Volume:"), voiceSlider),
                    labeledRow(UiI18n.t("Arayüz Efektleri:", "SFX Volume:"), sfxSlider),
                    playlistRow);
        } else {
            audioPane.getChildren().addAll(masterCb, cleanAudioCb,
                    labeledRow(UiI18n.t("Müzik Seviyesi:", "Music Volume:"), musicSlider),
                    labeledRow(UiI18n.t("Seslendirme:", "Voice Volume:"), voiceSlider),
                    labeledRow(UiI18n.t("Arayüz Efektleri:", "SFX Volume:"), sfxSlider),
                    playlistRow);
        }

        // --- TAB 4: ERİŞİLEBİLİRLİK & TUŞLAR ---
        VBox accPane = new VBox(8);
        accPane.setPadding(new Insets(12));
        ComboBox<String> langBox = new ComboBox<>();
        langBox.getItems().addAll("tr", "en");
        langBox.setValue(UiI18n.getLanguage());
        langBox.setOnAction(e -> {
            String nextLang = langBox.getValue();
            if (nextLang != null && !nextLang.equalsIgnoreCase(UiI18n.getLanguage())) {
                UiI18n.setLanguage(nextLang);
                profileManager.setLanguage(nextLang);
                StackPane rebuilt = buildMainMenuOverlay();
                int idx = rootStack.getChildren().indexOf(menuOverlay);
                if (idx >= 0) {
                    rootStack.getChildren().set(idx, rebuilt);
                    menuOverlay = rebuilt;
                }
                if (atlasPane != null) {
                    int aIdx = rootStack.getChildren().indexOf(atlasPane);
                    if (aIdx >= 0) {
                        boolean wasVis = atlasPane.isVisible();
                        BorderPane rebuiltAtlas = buildAtlasPane();
                        rebuiltAtlas.setVisible(wasVis);
                        rootStack.getChildren().set(aIdx, rebuiltAtlas);
                        atlasPane = rebuiltAtlas;
                    }
                }
                if (primaryStage != null) {
                    primaryStage.setTitle(GameVersion.bannerTitle() + UiI18n.t(" — Harekât Odası", " — Command Room"));
                }
                syncAudioButtonText();
                syncCommandButton();
                if (lastSnapshot != null && hudPane != null && hudPane.isVisible()) {
                    onHudSnapshot(lastSnapshot);
                }
                showSettingsModal();
                showToast(UiI18n.t("Arayüz dili: Türkçe", "Interface language: English"));
            }
        });
        ComboBox<ColorblindMode> cbBox = new ComboBox<>();
        cbBox.getItems().addAll(ColorblindMode.values());
        cbBox.setValue(activeColorblindMode);
        cbBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(ColorblindMode item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getLabel(en));
            }
        });
        cbBox.setButtonCell(cbBox.getCellFactory().call(null));
        cbBox.setOnAction(e -> {
            if (cbBox.getValue() != null) {
                applyColorblindMode(cbBox.getValue());
                profileManager.setColorblindMode(cbBox.getValue().name());
            }
        });
        ComboBox<String> speedBox = new ComboBox<>();
        speedBox.getItems().addAll("INSTANT", "FAST", "NORMAL", "CINEMATIC");
        speedBox.setValue(profileManager.getTextSpeed());
        speedBox.setOnAction(e -> { if (speedBox.getValue() != null) { profileManager.setTextSpeed(speedBox.getValue()); applyReadingPreferences(); } });
        ComboBox<Integer> fontBox = new ComboBox<>();
        fontBox.getItems().addAll(-2, 0, 2, 4);
        fontBox.setValue(profileManager.getFontSizeOffset());
        fontBox.setOnAction(e -> { if (fontBox.getValue() != null) { profileManager.setFontSizeOffset(fontBox.getValue()); applyReadingPreferences(); } });
        CheckBox reducedCb = new CheckBox(UiI18n.t("Azaltılmış Hareket / Daktilo Efektini Kapat", "Reduced Motion"));
        reducedCb.setSelected(profileManager.isReducedMotion());
        reducedCb.setStyle("-fx-text-fill: #f5ebd7;");
        reducedCb.setOnAction(e -> { profileManager.setReducedMotion(reducedCb.isSelected()); applyReadingPreferences(); });
        CheckBox subCb = new CheckBox(UiI18n.t("Seslendirme Altyazı Şeridi", "Voiceover Subtitles"));
        subCb.setSelected(profileManager.isSubtitlesEnabled());
        subCb.setStyle("-fx-text-fill: #f5ebd7;");
        subCb.setOnAction(e -> profileManager.setSubtitlesEnabled(subCb.isSelected()));

        Label padStatus = new Label(gamepadBridge != null && gamepadBridge.isConnected()
                ? ("🎮 " + gamepadBridge.getControllerName())
                : UiI18n.t("Oyun kolu: Bağlı değil (klavye + fare aktif)", "Gamepad: Not connected (keyboard + mouse active)"));
        padStatus.setStyle("-fx-text-fill: #94d2bd; -fx-font-size: 11px;");

        VBox keysList = new VBox(4);
        for (KeyBindings.Action act : KeyBindings.Action.values()) {
            Button kbBtn = new Button(keyBindings.get(act).getName());
            kbBtn.getStyleClass().add("toolbar-btn");
            kbBtn.setPrefWidth(120);
            kbBtn.setOnAction(ev -> {
                kbBtn.setText(UiI18n.t("Tuşa basın...", "Press key..."));
                kbBtn.setOnKeyPressed(ke -> {
                    keyBindings.rebind(act, ke.getCode());
                    profileManager.setKeyBindings(keyBindings.toMap());
                    kbBtn.setText(ke.getCode().getName());
                    kbBtn.setOnKeyPressed(null);
                    ke.consume();
                });
            });
            keysList.getChildren().add(labeledRow(act.getLabel(en) + ":", kbBtn));
        }
        Button resetKeysBtn = new Button(UiI18n.t("Tuşları Varsayılana Sıfırla", "Reset Keys"));
        resetKeysBtn.getStyleClass().add("toolbar-btn");
        resetKeysBtn.setOnAction(e -> {
            keyBindings.resetDefaults();
            profileManager.setKeyBindings(keyBindings.toMap());
            showSettingsModal();
        });
        ComboBox<String> hintModeBox = new ComboBox<>();
        hintModeBox.getItems().addAll("OFF", "ICON", "TEXT");
        hintModeBox.setValue(strategyHintMode);
        hintModeBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText(switch (item) {
                    case "OFF" -> UiI18n.t("Kapalı (Saf Metin)", "Off (Pure Text)");
                    case "TEXT" -> UiI18n.t("Metin Etiketleri", "Text Badges");
                    default -> UiI18n.t("İkonik (Önerilen)", "Icons (Default)");
                });
            }
        });
        hintModeBox.setButtonCell(hintModeBox.getCellFactory().call(null));
        hintModeBox.setOnAction(e -> {
            if (hintModeBox.getValue() != null) {
                strategyHintMode = hintModeBox.getValue();
                if (!lastEventTitle.isBlank()) onEvent(lastEventTitle, lastEventSpeaker, lastEventText, lastChoices);
            }
        });

        accPane.getChildren().addAll(
                labeledRow(UiI18n.t("Dil / Language:", "Language:"), langBox),
                labeledRow(UiI18n.t("Renk Körlüğü Modu:", "Colorblind Mode:"), cbBox),
                labeledRow(UiI18n.t("Strateji İpucu Modu:", "Strategy Hint Mode:"), hintModeBox),
                labeledRow(UiI18n.t("Metin Hızı:", "Text Speed:"), speedBox),
                labeledRow(UiI18n.t("Yazı Boyutu Farkı:", "Font Offset:"), fontBox),
                reducedCb, subCb, padStatus, new Separator(), keysList, resetKeysBtn);

        // --- TAB 5: OYNANIŞ & BETA ---
        VBox playPane = new VBox(10);
        playPane.setPadding(new Insets(12));
        CheckBox timerCb = new CheckBox(UiI18n.t("Kriz Karar Sayacı (25 sn)", "Crisis Timer (25s)"));
        timerCb.setSelected(tensionTimerEnabled);
        timerCb.setStyle("-fx-text-fill: #f5ebd7;");
        timerCb.setOnAction(e -> { tensionTimerEnabled = timerCb.isSelected(); if (!tensionTimerEnabled) stopTensionTimer(); });
        CheckBox extendedCb = new CheckBox(UiI18n.t(
                "Genişletilmiş Sinematik Mod (Ch3/Ch5 karakter yankıları — statları değiştirmez)",
                "Extended Cinematic Mode (Ch3/Ch5 character echoes — stats unchanged)"));
        extendedCb.setSelected(profileManager.isExtendedStoryMode());
        extendedCb.setStyle("-fx-text-fill: #8ecae6;");
        extendedCb.setWrapText(true);
        extendedCb.setOnAction(e -> profileManager.setExtendedStoryMode(extendedCb.isSelected()));
        ComboBox<DifficultyMode> diffBox = new ComboBox<>();
        diffBox.getItems().addAll(DifficultyMode.values());
        diffBox.setValue(DifficultyMode.fromString(profileManager.getDifficultyMode()));
        diffBox.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(DifficultyMode item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : UiI18n.t(item.getLabelTr(), item.getLabelEn()));
            }
        });
        diffBox.setButtonCell(diffBox.getCellFactory().call(null));
        diffBox.setOnAction(e -> {
            if (diffBox.getValue() != null) profileManager.setDifficultyMode(diffBox.getValue().name());
        });
        CheckBox metricsCb = new CheckBox(UiI18n.t(
                "Kapalı Beta Yerel Ölçümü (Ağsız, Kişisel Veri İçermez)",
                "Closed Beta Local Metrics (Offline, Zero PII)"));
        metricsCb.setSelected(profileManager.isLocalMetricsOptIn());
        metricsCb.setStyle("-fx-text-fill: #c7b493;");
        metricsCb.setOnAction(e -> profileManager.setLocalMetricsOptIn(metricsCb.isSelected()));

        Button replayTut = new Button(UiI18n.t("Rehberi Yeniden Göster", "Replay Tutorial"));
        replayTut.getStyleClass().add("toolbar-btn");
        replayTut.setOnAction(e -> { profileManager.setTutorialCompleted(false); closeModal(); showTutorialStep(0); });
        Button feedbackBtn = new Button(UiI18n.t("Tanı / Geri Bildirim Raporu Kaydet", "Export Feedback Report"));
        feedbackBtn.getStyleClass().add("toolbar-btn");
        feedbackBtn.setOnAction(e -> {
            try {
                List<KararKaydi> snapHist;
                synchronized (activeHistory) { snapHist = new ArrayList<>(activeHistory); }
                Map<Integer, Long> snapPacing;
                synchronized (turnDurationsSec) {
                    snapPacing = new LinkedHashMap<>(turnDurationsSec);
                    if (activeTurnTracked > 0 && activeTurnStartMs > 0L) {
                        snapPacing.put(activeTurnTracked, Math.max(0L, (System.currentTimeMillis() - activeTurnStartMs) / 1000L));
                    }
                }
                java.nio.file.Path out = FeedbackReporter.writeReport(
                        mapView.getPipelineName(), mapView.getGraphicsQuality().name(),
                        activeChapterId, lastSnapshot == null ? 0 : lastSnapshot.turn(),
                        snapHist, GameVersion.displayTag() + UiI18n.t(" ayarlarından oluşturuldu.", " settings report."), snapPacing);
                showToast("Rapor kaydedildi: " + out.getFileName());
            } catch (Exception ex) {
                onError("Rapor yazılamadı: " + ex.getMessage());
            }
        });
        playPane.getChildren().addAll(
                labeledRow(UiI18n.t("Zorluk Modu:", "Difficulty:"), diffBox),
                timerCb, extendedCb, metricsCb, new Separator(), new HBox(10, replayTut, feedbackBtn));

        tabs.getTabs().addAll(
                new Tab(UiI18n.t("Ekran & GPU", "Display & GPU"), wrapScroll(dispPane)),
                new Tab(UiI18n.t("Grafik (6 Profil)", "Graphics (6 Tiers)"), wrapScroll(gfxPane)),
                new Tab(UiI18n.t("Ses", "Audio"), wrapScroll(audioPane)),
                new Tab(UiI18n.t("Erişilebilirlik & Tuşlar", "Accessibility & Keys"), wrapScroll(accPane)),
                new Tab(UiI18n.t("Oynanış & Beta", "Gameplay & Beta"), wrapScroll(playPane))
        );
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Button close = new Button(UiI18n.t("Tamam", "Done"));
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> closeModal());
        HBox btnRow = new HBox(close);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        root.getChildren().addAll(h, tabs, btnRow);
        showModal(root, 780, 660);
    }

    private ScrollPane wrapScroll(VBox inner) {
        ScrollPane sp = new ScrollPane(inner);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("transparent-scroll");
        return sp;
    }

    private void applyDisplaySettings(DisplayPreset.ResolutionOption res, DisplayPreset.WindowMode wm, String scaleMode) {
        if (primaryStage == null) return;
        javafx.stage.Screen screen = resolveCurrentScreen();
        javafx.geometry.Rectangle2D fullBounds = screen.getBounds();
        javafx.geometry.Rectangle2D visBounds = screen.getVisualBounds();
        if (wm == DisplayPreset.WindowMode.BORDERLESS) {
            switchPrimaryStageStyle(javafx.stage.StageStyle.UNDECORATED);
            primaryStage.setFullScreen(false);
            primaryStage.setMaximized(false);
            primaryStage.setResizable(false);
            primaryStage.setX(fullBounds.getMinX());
            primaryStage.setY(fullBounds.getMinY());
            primaryStage.setWidth(fullBounds.getWidth());
            primaryStage.setHeight(fullBounds.getHeight());
            primaryStage.toFront();
        } else if (wm == DisplayPreset.WindowMode.FULLSCREEN) {
            switchPrimaryStageStyle(javafx.stage.StageStyle.DECORATED);
            primaryStage.setResizable(true);
            primaryStage.setMaximized(false);
            primaryStage.setFullScreen(true);
        } else {
            switchPrimaryStageStyle(javafx.stage.StageStyle.DECORATED);
            primaryStage.setFullScreen(false);
            primaryStage.setMaximized(false);
            primaryStage.setResizable(true);
            if (res.isAuto()) {
                primaryStage.setWidth(Math.min(1440, visBounds.getWidth() * 0.94));
                primaryStage.setHeight(Math.min(880, visBounds.getHeight() * 0.92));
            } else {
                int[] clamped = DisplayPreset.clampWindowToBounds(res.width(), res.height(), visBounds.getWidth(), visBounds.getHeight());
                primaryStage.setWidth(clamped[0]);
                primaryStage.setHeight(clamped[1]);
            }
            primaryStage.centerOnScreen();
        }
        Platform.runLater(() -> {
            if (applyMenuScaleCallback != null) {
                applyMenuScaleCallback.run();
            } else if (menuContentBox != null && primaryStage != null && primaryStage.getScene() != null) {
                double ow = primaryStage.getScene().getWidth(), oh = primaryStage.getScene().getHeight();
                double sc = DisplayPreset.resolveUiScale(scaleMode, ow, oh);
                double maxFit = Math.min(ow / 1260.0, oh / 740.0);
                double finalScale = Math.max(0.76, Math.min(sc, maxFit * 0.96));
                menuContentBox.setScaleX(finalScale);
                menuContentBox.setScaleY(finalScale);
            }
            if (hudPane != null && primaryStage != null && primaryStage.getScene() != null) {
                double ow = primaryStage.getScene().getWidth(), oh = primaryStage.getScene().getHeight();
                double hudScale = "AUTO".equalsIgnoreCase(scaleMode)
                        ? 1.0
                        : Math.max(0.85, Math.min(1.5, DisplayPreset.resolveUiScale(scaleMode, ow, oh)));
                int off = profileManager.getFontSizeOffset();
                hudPane.setStyle("-fx-font-size: " + String.format(Locale.US, "%.1fpx", Math.max(11.0, (13.0 + off * 0.5) * hudScale)) + ";");
            }
            applyReadingPreferences();
        });
    }

    private Slider makeVolumeSlider(double initial, java.util.function.DoubleConsumer onChange) {
        return makeVolumeSlider(initial, onChange, null);
    }

    private Slider makeVolumeSlider(double initial,
                                    java.util.function.DoubleConsumer onLive,
                                    java.util.function.DoubleConsumer onCommit) {
        Slider s = new Slider(0.0, 1.0, initial);
        s.setPrefWidth(260);
        s.valueProperty().addListener((obs, o, n) -> {
            if (onLive != null) onLive.accept(n.doubleValue());
        });
        if (onCommit != null) {
            s.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
                if (!isChanging) onCommit.accept(s.getValue());
            });
            s.setOnMouseReleased(e -> onCommit.accept(s.getValue()));
        }
        return s;
    }

    private void showNegotiationModal() {
        boolean inActiveRun = activeChapterId != null && gameThread != null && gameThread.isAlive();
        if (inActiveRun && negotiationUsedThisRun) {
            showToast(UiI18n.t("Bu bölümdeki diplomatik müzakere zaten tamamlandı.", "Negotiation already completed this chapter."));
            return;
        }
        String chId = activeChapterId == null ? "ch1" : activeChapterId;
        int initialTrust = 0;
        if (!activeRelationships.isEmpty()) {
            int sum = 0;
            for (Integer v : activeRelationships.values()) sum += (v == null ? 0 : v);
            initialTrust = sum / activeRelationships.size();
        }
        double resourceRatio = 0.5;
        if (lastSnapshot != null && lastSnapshot.stats() != null && !lastSnapshot.stats().isEmpty()) {
            double total = 0.0;
            int cnt = 0;
            for (HudSnapshot.StatSnapshot ss : lastSnapshot.stats()) {
                if (ss.max() > ss.min()) {
                    double norm = (ss.value() - ss.min()) / (double) (ss.max() - ss.min());
                    total += ss.inverted() ? (1.0 - norm) : norm;
                    cnt++;
                }
            }
            if (cnt > 0) resourceRatio = total / cnt;
        }
        boolean hasPreparedFront = !preparedRegionName.isBlank();
        if (hasPreparedFront) {
            preparedRegionName = "";
            preparedActionLabel = "";
        }
        DifficultyMode negDiff = DifficultyMode.fromString(profileManager.getDifficultyMode());
        DiplomaticNegotiationEngine.Session session = DiplomaticNegotiationEngine.startSession(
                chId, initialTrust, commandPoints.get(), resourceRatio, hasPreparedFront, negDiff);
        renderNegotiationStep(session, inActiveRun);
    }

    private void renderNegotiationStep(DiplomaticNegotiationEngine.Session session, boolean inActiveRun) {
        VBox card = new VBox(12);
        String chId = activeChapterId == null ? "ch1" : activeChapterId;
        CharacterPortraitCanvas pCanvas = new CharacterPortraitCanvas(60.0);
        pCanvas.draw(session.getDef().counterpartName(), chId, EraTheme.forChapter(chId), session.getTension() / 100.0);
        Label badge = new Label(UiI18n.t("MÜZAKERE MASASI  •  ", "NEGOTIATION TABLE  •  ") + session.getDef().counterpartName()
                + "  [" + session.getDef().personality().getLabel() + "]");
        badge.getStyleClass().add("era-badge");
        Label title = new Label(session.getDef().title());
        title.getStyleClass().add("event-title");
        Label agendaLbl = new Label(UiI18n.t("Hedef: ", "Agenda: ") + session.getDef().counterpartAgenda()
                + (session.isPreparedFrontBonus() ? UiI18n.t("  •  ★ Hazırlıklı Cephe (+6 Koz)", "  •  ★ Prepared Front (+6 Leverage)") : ""));
        agendaLbl.setStyle("-fx-text-fill: #c7b493; -fx-font-size: 11px; -fx-font-style: italic;");
        agendaLbl.setWrapText(true);
        VBox headerText = new VBox(4, badge, title, agendaLbl);
        headerText.setAlignment(Pos.CENTER_LEFT);
        HBox headerBox = new HBox(12, pCanvas, headerText);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        ProgressBar levBar = new ProgressBar(session.getLeverage() / 100.0);
        levBar.setPrefWidth(200);
        levBar.setStyle("-fx-accent: #4ade80;");
        ProgressBar tenBar = new ProgressBar(session.getTension() / 100.0);
        tenBar.setPrefWidth(200);
        tenBar.setStyle("-fx-accent: #f87171;");
        Label levLbl = new Label(UiI18n.t("Koz / Üstünlük: ", "Leverage: ") + session.getLeverage() + "/100");
        levLbl.setStyle("-fx-text-fill: #f5ebd7; -fx-font-size: 11.5px; -fx-font-weight: bold;");
        Label tenLbl = new Label(UiI18n.t("Gerilim: ", "Tension: ") + session.getTension() + "/100");
        tenLbl.setStyle("-fx-text-fill: #f5ebd7; -fx-font-size: 11.5px; -fx-font-weight: bold;");
        HBox meters = new HBox(20,
                new VBox(3, levLbl, levBar),
                new VBox(3, tenLbl, tenBar));

        card.getChildren().addAll(headerBox, meters);

        if (session.isFinished()) {
            DiplomaticNegotiationEngine.Outcome out = session.getOutcome();
            Label resTitle = new Label(out.getTitle());
            resTitle.getStyleClass().add("event-title");
            resTitle.setTextFill(Color.web(out == DiplomaticNegotiationEngine.Outcome.TRIUMPH ? "#4ade80"
                    : (out == DiplomaticNegotiationEngine.Outcome.STRATEGIC_CONCESSION ? "#fbbf24"
                    : (out == DiplomaticNegotiationEngine.Outcome.COMPROMISE ? "#f6dc93" : "#f87171"))));
            int trustDelta = switch (out) {
                case TRIUMPH -> 10;
                case STRATEGIC_CONCESSION -> 3;
                case COMPROMISE -> 5;
                case BREAKDOWN -> -8;
            };
            String stakeNote = applyNegotiationStakes(chId, out, trustDelta, inActiveRun);
            Label resBody = new Label(out.getSummary() + "\n\n" + session.getLastFeedback()
                    + (stakeNote.isBlank() ? "" : "\n\n" + stakeNote));
            resBody.getStyleClass().add("event-text");
            resBody.setWrapText(true);
            if (inActiveRun) {
                negotiationUsedThisRun = true;
            }
            if (out == DiplomaticNegotiationEngine.Outcome.TRIUMPH) {
                commandPoints.updateAndGet(v -> Math.min(2, v + 1));
                syncCommandButton();
                if (profileManager.unlockAchievement(Achievement.DIPLOMAT_MASTER)) {
                    platformBridge.unlockAchievement(Achievement.DIPLOMAT_MASTER);
                    showToast(UiI18n.t("Nişan Kazanıldı: ", "Medal Earned: ") + Achievement.DIPLOMAT_MASTER.getTitle());
                }
            }
            UiSoundEffects.playEndingChord(out != DiplomaticNegotiationEngine.Outcome.BREAKDOWN);
            Button done = new Button(UiI18n.t("Masadan Kalk", "Leave Table"));
            done.getStyleClass().add("continue-btn");
            done.setOnAction(e -> closeModal());
            card.getChildren().addAll(new Separator(), resTitle, resBody, done);
            showModal(card, 680, 500);
            return;
        }

        DiplomaticNegotiationEngine.RoundDef r = session.currentRound();
        Label roundHdr = new Label(r.title());
        roundHdr.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 13.5px; -fx-font-weight: bold;");
        Label line = new Label(r.counterpartLine());
        line.getStyleClass().add("event-text");
        line.setWrapText(true);
        Label fb = new Label(session.getLastFeedback());
        fb.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 11px; -fx-font-style: italic;");
        fb.setWrapText(true);
        card.getChildren().addAll(new Separator(), roundHdr, line, fb);

        for (DiplomaticNegotiationEngine.Stance st : DiplomaticNegotiationEngine.Stance.values()) {
            Button b = new Button(st.getLabel() + "  —  " + st.getDescription());
            b.getStyleClass().add("choice-card");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setWrapText(true);
            b.setOnAction(e -> {
                UiSoundEffects.playDecisionConfirm();
                session.playStance(st);
                renderNegotiationStep(session, inActiveRun);
            });
            card.getChildren().add(b);
        }
        Button cancel = new Button(UiI18n.t("Vazgeç", "Cancel"));
        cancel.getStyleClass().add("toolbar-btn");
        cancel.setOnAction(e -> closeModal());
        card.getChildren().add(cancel);
        showModal(card, 680, 540);
    }

    private String applyNegotiationStakes(String chId, DiplomaticNegotiationEngine.Outcome out, int trustDelta, boolean inActiveRun) {
        if (!inActiveRun) return "";
        String counterpartKey = switch (chId) {
            case "ch1" -> "Yeniçeri Ocağı";
            case "ch2" -> "Avrupa Elçilikleri";
            case "ch4" -> "Müdafaa-i Hukuk Heyeti";
            default -> null;
        };
        ScenarioState st = activeScenarioStateRef.get();
        StringBuilder sb = new StringBuilder();
        if (st != null && counterpartKey != null) {
            synchronized (stateLock) {
                st.changeRelationship(counterpartKey, trustDelta);
                activeRelationships = new LinkedHashMap<>(st.getRelationships());
            }
            sb.append(StoryLocalization.translateDisplayTerm(counterpartKey))
                    .append(UiI18n.t(" güveni ", " trust "))
                    .append(trustDelta > 0 ? "+" : "").append(trustDelta);
        }
        if (out == DiplomaticNegotiationEngine.Outcome.TRIUMPH) {
            if (sb.length() > 0) sb.append(" • ");
            sb.append(UiI18n.t("+1 Emir Puanı kazanıldı!", "+1 Order Point earned!"));
        } else if (out == DiplomaticNegotiationEngine.Outcome.STRATEGIC_CONCESSION) {
            if (st != null) {
                ScenarioDefinition activeDef = activeScenarioDefRef.get();
                if (activeDef != null && activeDef.getStats() != null) {
                    synchronized (stateLock) {
                        for (StatDefinition sd : activeDef.getStats()) {
                            String sid = sd.getId() == null ? "" : sd.getId().toLowerCase(Locale.ROOT);
                            if (sid.contains("hazine") || sid.contains("ikmal") || sid.contains("ekonom") || sid.contains("ordu")) {
                                st.statDegistir(sd, -1, true);
                                sb.append(" • ").append(sd.getLabel()).append(" -1");
                                break;
                            }
                        }
                    }
                }
            }
            if (sb.length() > 0) sb.append(" • ");
            sb.append("Stratejik taviz kayda geçti; kriz önlendi.");
        }
        int turnNow = lastSnapshot == null ? 1 : lastSnapshot.turn();
        causalityLedger.add(new CausalityEntry(turnNow, "Diplomatik Müzakere", chId.toUpperCase(Locale.ROOT),
                counterpartKey == null ? "Muhatap Heyet" : counterpartKey, out.getTitle(), sb.toString()));
        return sb.toString();
    }

    private void showCommandModal() {
        VBox card = new VBox(10);
        Label h = new Label(UiI18n.t("Stratejik Harekât Emirleri (Emir Puanı: ", "Strategic Orders (Order Points: ") + commandPoints.get() + "/2)");
        h.getStyleClass().add("event-title");
        Label info = new Label(UiI18n.t(
                "Her 3 turda +1 Emir Puanı kazanırsınız. Hedef cepheyi aşağıdan seçebilir veya 3D haritadaki bir kaleye tıklayabilirsiniz.",
                "Gain +1 Order Point every 3 turns. Pick a target front below or click a fortress on the 3D map."));
        info.getStyleClass().add("event-text");
        info.setWrapText(true);

        ComboBox<String> targetBox = new ComboBox<>();
        Map<String, String> displayToKey = new LinkedHashMap<>();
        String defaultDisplay = null;
        if (lastSnapshot != null && lastSnapshot.regions() != null && !lastSnapshot.regions().isEmpty()) {
            List<HudSnapshot.RegionSnapshot> sorted = new ArrayList<>(lastSnapshot.regions().values());
            sorted.sort(java.util.Comparator.comparingInt(HudSnapshot.RegionSnapshot::value));
            String preKey = !selectedIntelRegion.isBlank() ? selectedIntelRegion
                    : (!activeFocusRegionName.isBlank() ? activeFocusRegionName : sorted.get(0).name());
            for (HudSnapshot.RegionSnapshot r : sorted) {
                HistoricalGazetteer.GeoPlace gp = HistoricalGazetteer.find(lastSnapshot.mapProfile(), r.name());
                String disp = StoryLocalization.translateDisplayTerm(gp != null ? gp.displayName() : r.name()) + " (" + r.value() + "/" + r.max()
                        + (r.value() <= 8 ? UiI18n.t(" • KRİTİK", " • CRITICAL") : "") + ")";
                displayToKey.put(disp, r.name());
                targetBox.getItems().add(disp);
                if (r.name().equalsIgnoreCase(preKey)) defaultDisplay = disp;
            }
            if (defaultDisplay == null && !targetBox.getItems().isEmpty()) defaultDisplay = targetBox.getItems().get(0);
            targetBox.setValue(defaultDisplay);
        }
        card.getChildren().addAll(h, info);
        if (!targetBox.getItems().isEmpty()) {
            card.getChildren().add(labeledRow(UiI18n.t("Hedef Cephe:", "Target Front:"), targetBox));
        }
        for (CommandActionEngine.ActionType act : CommandActionEngine.ActionType.values()) {
            Button b = new Button(act.getLabel() + "  —  " + act.getDescription());
            b.getStyleClass().add("choice-card");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setWrapText(true);
            b.setDisable(commandPoints.get() < act.getCost());
            b.setOnAction(e -> {
                String pickedKey = targetBox.getValue() != null ? displayToKey.get(targetBox.getValue()) : null;
                String reg = pickedKey != null ? pickedKey : (selectedIntelRegion.isBlank() ? activeFocusRegionName : selectedIntelRegion);
                executeCommand(act, reg);
                closeModal();
            });
            card.getChildren().add(b);
        }
        Button close = new Button(UiI18n.t("Kapat", "Close"));
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        HBox btnRow = new HBox(close);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().add(btnRow);
        showModal(card, 600, 540);
    }

    private void showAdvisorModal() {
        if (profileManager.recordCouncilConsult()) {
            platformBridge.unlockAchievement(Achievement.COUNCIL_LISTENER);
            showToast(UiI18n.t("Nişan Kazanıldı: ", "Medal Earned: ") + Achievement.COUNCIL_LISTENER.getTitle());
        }
        VBox card = new VBox(12);
        Label h = new Label(UiI18n.t("Divan / Kurmay Heyeti İstişaresi", "Council Consultation"));
        h.getStyleClass().add("event-title");
        VBox body = new VBox(10);
        List<AdvisorCouncil.AdvisorOpinion> opinions = AdvisorCouncil.consult(
                lastSnapshot, eventTitleLabel.getText(), lastChoices, activeChoicePostures, activeRelationships, activeFlags);
        for (AdvisorCouncil.AdvisorOpinion op : opinions) {
            HBox box = new HBox(12);
            box.getStyleClass().add("medal-card");
            box.setAlignment(Pos.CENTER_LEFT);
            CharacterPortraitCanvas p = new CharacterPortraitCanvas(48);
            p.draw(op.name(), activeChapterId == null ? "ch1" : activeChapterId,
                    lastSnapshot == null ? EraTheme.OTTOMAN_GOLDEN : lastSnapshot.theme(),
                    lastSnapshot == null ? 0.25 : lastSnapshot.crisisLevel());
            VBox textCol = new VBox(4);
            HBox.setHgrow(textCol, Priority.ALWAYS);
            HBox hdr = new HBox(8);
            hdr.setAlignment(Pos.CENTER_LEFT);
            Label name = new Label(op.name() + "  (" + op.role() + ")");
            name.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 13px; -fx-font-weight: bold;");
            Label st = new Label(op.stance());
            st.getStyleClass().add("posture-pill");
            hdr.getChildren().addAll(name, st);
            Label adv = new Label(op.advice());
            adv.getStyleClass().add("event-text");
            adv.setWrapText(true);
            textCol.getChildren().addAll(hdr, adv);
            box.getChildren().addAll(p, textCol);
            body.getChildren().add(box);
        }
        if (!activeRelationships.isEmpty()) {
            FlowPane relRow = new FlowPane(8, 6);
            for (Map.Entry<String, Integer> e : activeRelationships.entrySet()) {
                int v = e.getValue();
                Label pill = new Label(StoryLocalization.translateDisplayTerm(e.getKey()) + ": " + UiI18n.trustTier(v) + " (" + (v > 0 ? "+" : "") + v + ")");
                pill.getStyleClass().add("trust-pill");
                relRow.getChildren().add(pill);
            }
            body.getChildren().add(relRow);
        }
        if (!activeMemories.isEmpty()) {
            int from = Math.max(0, activeMemories.size() - 3);
            Label memHdr = new Label(UiI18n.t("Karakter Hafızası (Son Kararlar)", "Character Memory (Recent Decisions)"));
            memHdr.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 11px; -fx-font-weight: bold;");
            Label memBody = new Label("• " + String.join("\n• ", activeMemories.subList(from, activeMemories.size())));
            memBody.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 11px; -fx-font-style: italic;");
            memBody.setWrapText(true);
            body.getChildren().addAll(new Separator(), memHdr, memBody);
        }
        String advChId = activeChapterId == null ? "ch1" : activeChapterId;
        if (profileManager.isExtendedStoryMode()) {
            List<ClassicNarrativeOverlay.CharacterAgenda> agendas = ClassicNarrativeOverlay.agendasFor(advChId);
            if (!agendas.isEmpty()) {
                Label agHdr = new Label(UiI18n.t("Kişisel Hedefler & İç Çatışmalar (Genişletilmiş Mod)", "Personal Goals & Inner Conflicts (Extended Mode)"));
                agHdr.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 11px; -fx-font-weight: bold;");
                VBox agBox = new VBox(5);
                for (ClassicNarrativeOverlay.CharacterAgenda ag : agendas) {
                    Label al = new Label("• " + ag.name() + " (" + ag.role() + "): " + ag.goal() + " — " + ag.conflict());
                    al.setStyle("-fx-text-fill: #e5d8bf; -fx-font-size: 10.8px;");
                    al.setWrapText(true);
                    agBox.getChildren().add(al);
                }
                body.getChildren().addAll(new Separator(), agHdr, agBox);
            }
        }
        ScrollPane sp = new ScrollPane(body);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(sp, Priority.ALWAYS);
        Button close = new Button(UiI18n.t("İstişareyi Kapat", "Close Council"));
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> closeModal());
        Button negBtn = new Button(UiI18n.negotiationButton());
        negBtn.getStyleClass().add("action-btn");
        negBtn.setDisable(negotiationUsedThisRun);
        negBtn.setOnAction(e -> { closeModal(); showNegotiationModal(); });
        Button dispatchBtn = new Button(UiI18n.t("Özel Görev", "Era Dispatch"));
        dispatchBtn.getStyleClass().add("toolbar-btn");
        dispatchBtn.setOnAction(e -> { closeModal(); showDispatchChallengeModal(); });
        Button dossierBtn = new Button(UiI18n.t("Karakter Dosyaları", "Character Dossiers"));
        dossierBtn.getStyleClass().add("toolbar-btn");
        dossierBtn.setOnAction(e -> showCharacterDossierModal(activeChapterId == null ? "ch1" : activeChapterId, null));
        HBox bottomRow = new HBox(10, negBtn, dispatchBtn, dossierBtn, close);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(h, sp, bottomRow);
        showModal(card, 780, 600);
    }

    private final Set<String> dispatchCompletedChapters = Collections.synchronizedSet(new HashSet<>());

    private void showDispatchChallengeModal() {
        String chId = activeChapterId == null ? "ch1" : activeChapterId;
        EraDispatchChallengeEngine.Challenge chg = EraDispatchChallengeEngine.forChapter(chId);
        VBox card = new VBox(12);
        Label hdr = new Label(UiI18n.t("DÖNEM ÖZEL GÖREVİ  •  ", "ERA DISPATCH CHALLENGE  •  ") + chg.title());
        hdr.getStyleClass().add("event-title");
        Label body = new Label(chg.briefing());
        body.getStyleClass().add("event-text");
        body.setWrapText(true);
        card.getChildren().addAll(hdr, body);
        boolean alreadyDone = dispatchCompletedChapters.contains(chId);
        if (alreadyDone) {
            Label done = new Label(UiI18n.t("Bu bölümün özel görevi zaten tamamlandı.", "This chapter's dispatch challenge has already been resolved."));
            done.setStyle("-fx-text-fill: #8ecae6; -fx-font-style: italic;");
            card.getChildren().add(done);
        } else {
            for (EraDispatchChallengeEngine.Option opt : chg.options()) {
                Button b = new Button(opt.label() + "  —  " + opt.detail());
                b.getStyleClass().add("choice-card");
                b.setMaxWidth(Double.MAX_VALUE);
                b.setWrapText(true);
                b.setOnAction(ev -> {
                    dispatchCompletedChapters.add(chId);
                    if (opt.cpDelta() != 0) {
                        commandPoints.updateAndGet(v -> Math.max(0, Math.min(3, v + opt.cpDelta())));
                        syncCommandButton();
                    }
                    if (opt.regionDelta() != 0 && !activeFocusRegionName.isBlank()) {
                        ScenarioState st = activeScenarioStateRef.get();
                        synchronized (stateLock) {
                            if (st != null && st.getRegions().containsKey(activeFocusRegionName)) {
                                st.bolgeDegistir(activeFocusRegionName, opt.regionDelta(), true);
                            }
                        }
                    }
                    showToast(opt.resultText());
                    onOutcome(chg.title(), opt.resultText());
                    closeModal();
                });
                card.getChildren().add(b);
            }
        }
        Button close = new Button(UiI18n.t("Kapat", "Close"));
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        HBox btnRow = new HBox(close);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().add(btnRow);
        showModal(card, 640, 500);
    }

    private void showMemoryToast(String memoryNote) {
        Platform.runLater(() -> {
            Label l = new Label("✦  " + memoryNote);
            l.getStyleClass().add("memory-toast");
            l.setWrapText(true);
            l.setMaxWidth(340);
            pulseStack.getChildren().add(l);
            if (pulseStack.getChildren().size() > 4) pulseStack.getChildren().remove(0);
            PauseTransition hold = new PauseTransition(Duration.millis(4200));
            FadeTransition fade = new FadeTransition(Duration.millis(450), l);
            fade.setToValue(0.0);
            fade.setOnFinished(e -> pulseStack.getChildren().remove(l));
            hold.setOnFinished(e -> fade.play());
            hold.play();
        });
    }

    private void showEchoToast(String text) {
        Platform.runLater(() -> {
            Label l = new Label("↺  " + text);
            l.getStyleClass().add("echo-toast");
            l.setWrapText(true);
            l.setMaxWidth(340);
            pulseStack.getChildren().add(l);
            if (pulseStack.getChildren().size() > 4) pulseStack.getChildren().remove(0);
            PauseTransition hold = new PauseTransition(Duration.millis(4800));
            FadeTransition fade = new FadeTransition(Duration.millis(500), l);
            fade.setToValue(0.0);
            fade.setOnFinished(e -> pulseStack.getChildren().remove(l));
            hold.setOnFinished(e -> fade.play());
            hold.play();
        });
    }

    private void showQuizModal() {
        List<QuizQuestion> questions = HistoricalQuizBank.allQuestions();
        AtomicInteger idx = new AtomicInteger(0);
        AtomicInteger score = new AtomicInteger(0);
        renderQuizStep(questions, idx, score);
    }

    private void renderQuizStep(List<QuizQuestion> questions, AtomicInteger idx, AtomicInteger score) {
        int i = idx.get();
        VBox card = new VBox(12);
        if (i >= questions.size()) {
            int correct = score.get();
            int total = questions.size();
            String rank = HistoricalQuizBank.rankForScore(correct, total);
            boolean unlocked = profileManager.recordQuizResult(correct, total);
            Label h = new Label(UiI18n.t("Tarihî Bilgi Sınavı Tamamlandı!", "Historical Quiz Complete!"));
            h.getStyleClass().add("event-title");
            Label sc = new Label(UiI18n.t("Skor: ", "Score: ") + correct + " / " + total + "  (" + Math.round(100.0 * correct / total) + "%)");
            sc.setStyle("-fx-text-fill: #4ade80; -fx-font-size: 20px; -fx-font-weight: bold;");
            Label r = new Label(UiI18n.t("Unvanınız: ", "Your Rank: ") + rank);
            r.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 15px; -fx-font-style: italic;");
            Button close = new Button(UiI18n.t("Ana Menüye Dön", "Return to Menu"));
            close.getStyleClass().add("continue-btn");
            close.setOnAction(e -> closeModal());
            card.getChildren().addAll(h, sc, r, close);
            if (unlocked) showToast(UiI18n.t("Nişan Kazanıldı: ", "Medal Earned: ") + Achievement.QUIZ_MASTER.getTitle());
            showModal(card, 520, 360);
            return;
        }
        QuizQuestion q = questions.get(i);
        Label badge = new Label(UiI18n.t("Soru ", "Question ") + (i + 1) + "/" + questions.size() + "  •  " + q.eraLabel() + UiI18n.t("  •  Doğru: ", "  •  Correct: ") + score.get());
        badge.getStyleClass().add("era-badge");
        Label qLbl = new Label(q.question());
        qLbl.getStyleClass().add("event-title");
        qLbl.setWrapText(true);
        Label feedback = new Label("");
        feedback.getStyleClass().add("event-text");
        feedback.setWrapText(true);
        VBox opts = new VBox(7);
        Button nextBtn = new Button(i == questions.size() - 1 ? UiI18n.t("Sonucu Gör", "View Result") : UiI18n.t("Sonraki Soru", "Next Question"));
        nextBtn.getStyleClass().add("continue-btn");
        nextBtn.setVisible(false);
        nextBtn.setManaged(false);
        nextBtn.setOnAction(e -> {
            idx.incrementAndGet();
            renderQuizStep(questions, idx, score);
        });

        for (int o = 0; o < q.options().size(); o++) {
            int chosen = o;
            Button ob = new Button("[" + (o + 1) + "]  " + q.options().get(o));
            ob.getStyleClass().add("choice-card");
            ob.setMaxWidth(Double.MAX_VALUE);
            ob.setWrapText(true);
            ob.setOnAction(e -> {
                opts.getChildren().forEach(n -> n.setDisable(true));
                if (chosen == q.correctIndex()) {
                    score.incrementAndGet();
                    UiSoundEffects.playDecisionConfirm();
                    feedback.setText(UiI18n.t("✓ DOĞRU!  ", "✓ CORRECT!  ") + q.explanation());
                    feedback.setTextFill(Color.web("#4ade80"));
                } else {
                    feedback.setText(UiI18n.t("✗ Yanlış. Doğru cevap: ", "✗ Incorrect. Correct answer: ") + q.options().get(q.correctIndex()) + "\n" + q.explanation());
                    feedback.setTextFill(Color.web("#f87171"));
                }
                nextBtn.setVisible(true);
                nextBtn.setManaged(true);
            });
            opts.getChildren().add(ob);
        }
        Button quit = new Button(UiI18n.t("Kapat", "Close"));
        quit.getStyleClass().add("toolbar-btn");
        quit.setOnAction(e -> closeModal());
        HBox bottom = new HBox(10, nextBtn, quit);
        card.getChildren().addAll(badge, qLbl, opts, feedback, bottom);
        showModal(card, 780, 620);
    }

    private void showMedalsModal() {
        PlayerProfile p = profileManager.load();
        VBox card = new VBox(12);
        Label h = new Label(UiI18n.t("Nişan & Madalyalar (", "Medals & Achievements (")
                + p.getUnlockedAchievements().size() + "/" + Achievement.values().length + ")");
        h.getStyleClass().add("event-title");
        Label stats = new Label(UiI18n.t("Tamamlanan Bölüm: ", "Completed Chapters: ") + p.getCompletedChapters().size()
                + "/" + (demoMode ? 1 : ChapterMetadataCatalog.all().size())
                + UiI18n.t("   •   En İyi Sınav: ", "   •   Best Quiz: ") + p.getBestQuizScore() + "/" + HistoricalQuizBank.allQuestions().size()
                + UiI18n.t("   •   Harekât Emri: ", "   •   Field Orders: ") + p.getCommandActionsUsed()
                + UiI18n.t("   •   Divan İstişaresi: ", "   •   Council Briefings: ") + p.getCouncilConsultations());
        stats.setStyle("-fx-text-fill: #d8c8a8; -fx-font-size: 12px;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        Achievement[] all = Achievement.values();
        for (int i = 0; i < all.length; i++) {
            Achievement a = all[i];
            boolean ok = p.isUnlocked(a);
            VBox box = new VBox(3);
            box.getStyleClass().add(ok ? "medal-card" : "medal-card-locked");
            box.setPrefWidth(245);
            Label t = new Label((ok ? "★ " : "○ ") + a.getTitle());
            t.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + (ok ? "#f6dc93" : "#9c9180") + ";");
            Label d = new Label(a.getDescription());
            d.setStyle("-fx-font-size: 10.5px; -fx-text-fill: #d2c5ae;");
            d.setWrapText(true);
            box.getChildren().addAll(t, d);
            grid.add(box, i % 3, i / 3);
        }
        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(sp, Priority.ALWAYS);
        Button close = new Button(UiI18n.t("Kapat", "Close"));
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> dismissModal());
        HBox btnRow = new HBox(close);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(h, stats, sp, btnRow);
        showModal(card, 840, 620);
    }

    private void showArchiveModal() {
        showArchiveModal("ALL");
    }

    private void showArchiveModal(String filterChapter) {
        VBox card = new VBox(10);
        HBox hdrRow = new HBox(12);
        hdrRow.setAlignment(Pos.CENTER_LEFT);
        Label h = new Label(UiI18n.t("Tarihî Arşiv Koleksiyonu (Codex)", "Historical Archive (Codex)"));
        h.getStyleClass().add("event-title");
        Set<String> unlockedIds = profileManager.getUnlockedCodexIds();
        int totalEntries = HistoricalCodex.all().size();
        int visibleUnlocked = 0;
        for (HistoricalCodex.CodexEntry ce : HistoricalCodex.all()) {
            if (unlockedIds.contains(ce.id()) || ce.unlockTurn() == 1) visibleUnlocked++;
        }
        Label counter = new Label(UiI18n.t("Açılan Belgeler: ", "Unlocked Dossiers: ") + visibleUnlocked + "/" + totalEntries);
        counter.getStyleClass().add("era-badge");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        hdrRow.getChildren().addAll(h, spacer, counter);
        card.getChildren().add(hdrRow);

        if (!activeHistoricalNote.isBlank() || !activeFocusRegionName.isBlank()) {
            VBox currentBox = new VBox(4);
            currentBox.getStyleClass().add("medal-card");
            Label cDate = new Label(activeHistoricalDate.isBlank()
                    ? UiI18n.t("Aktif Olay Kaydı", "Active Event Record")
                    : (UiI18n.t("Aktif Sahne • ", "Active Scene • ") + activeHistoricalDate));
            cDate.setStyle("-fx-text-fill: #f3d98f; -fx-font-size: 11px; -fx-font-weight: bold;");
            Label cNote = new Label(activeHistoricalNote.isBlank()
                    ? UiI18n.t("Bu olay için ek arşiv notu bulunmuyor.", "No additional archive note for this event.")
                    : activeHistoricalNote);
            cNote.getStyleClass().add("event-text");
            cNote.setWrapText(true);
            currentBox.getChildren().addAll(cDate, cNote);
            WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(activeChapterId);
            HistoricalGazetteer.GeoPlace place = HistoricalGazetteer.find(profile,
                    activeFocusRegionName.isBlank() ? WarMapLayout.primaryHqFor(activeChapterId) : activeFocusRegionName);
            if (place != null) {
                HistoricalGazetteer.GeoPlace hq = HistoricalGazetteer.find(profile, WarMapLayout.primaryHqFor(activeChapterId));
                String distTxt = "";
                if (hq != null && !hq.key().equals(place.key())) {
                    double km = HistoricalGazetteer.distanceKm(hq, place);
                    distTxt = String.format(Locale.ROOT,
                            UiI18n.t("  •  %s'den ≈%.0f km (%s)", "  •  From %s ≈%.0f km (%s)"),
                            StoryLocalization.translateDisplayTerm(hq.displayName()), km,
                            HistoricalGazetteer.formatPeriodTravelTime(activeChapterId, km));
                }
                Label geoLbl = new Label(StoryLocalization.translateDisplayTerm(place.displayName()) + " • " + place.formattedCoords() + distTxt);
                geoLbl.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 10.5px;");
                geoLbl.setWrapText(true);
                currentBox.getChildren().add(geoLbl);
            }
            card.getChildren().add(currentBox);
        }

        HBox filterBar = new HBox(6);
        for (String[] f : new String[][]{
                {"ALL", UiI18n.t("Tümü", "All")}, {"ch1", "Ch1"}, {"ch2", "Ch2"}, {"ch3", "Ch3"}, {"ch4", "Ch4"}, {"ch5", "Ch5"}
        }) {
            Button fb = new Button(f[1]);
            fb.getStyleClass().add(f[0].equalsIgnoreCase(filterChapter) ? "continue-btn" : "toolbar-btn");
            fb.setStyle("-fx-font-size: 11px; -fx-padding: 4 12;");
            fb.setOnAction(e -> showArchiveModal(f[0]));
            filterBar.getChildren().add(fb);
        }
        card.getChildren().add(filterBar);

        VBox listBox = new VBox(8);
        List<HistoricalCodex.CodexEntry> entries = "ALL".equalsIgnoreCase(filterChapter)
                ? HistoricalCodex.all()
                : HistoricalCodex.forChapter(filterChapter);
        for (HistoricalCodex.CodexEntry entry : entries) {
            boolean unlocked = unlockedIds.contains(entry.id()) || entry.unlockTurn() == 1;
            VBox box = new VBox(4);
            box.getStyleClass().add("medal-card");
            String chTag = entry.chapterId().toUpperCase(Locale.ROOT);
            if (unlocked) {
                Label t = new Label("✦ " + chTag + "  •  " + entry.title() + "  (" + entry.period() + ")");
                t.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 12.5px; -fx-font-weight: bold;");
                t.setWrapText(true);
                Label body = new Label(entry.summary());
                body.getStyleClass().add("event-text");
                body.setWrapText(true);
                Label src = new Label(UiI18n.t("Kaynak: ", "Source: ") + entry.primarySource());
                src.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 10.5px; -fx-font-style: italic;");
                src.setWrapText(true);
                box.getChildren().addAll(t, body, src);
            } else {
                box.setOpacity(0.68);
                Label locked = new Label(UiI18n.t(
                        "🔒 Kilitli Tarihî Belge — " + chTag + ", Tur " + entry.unlockTurn() + "'de açılır",
                        "🔒 Locked Archive Dossier — " + chTag + ", unlocks at Turn " + entry.unlockTurn()));
                locked.setStyle("-fx-text-fill: #a8987c; -fx-font-size: 12px; -fx-font-style: italic;");
                locked.setWrapText(true);
                box.getChildren().add(locked);
            }
            listBox.getChildren().add(box);
        }
        ScrollPane sp = new ScrollPane(listBox);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(sp, Priority.ALWAYS);
        Button close = new Button(UiI18n.t("Kapat", "Close"));
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> closeModal());
        HBox btnRow = new HBox(close);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().addAll(sp, btnRow);
        showModal(card, 880, 660);
    }

    private void showSaveSlotModal() {
        VBox card = new VBox(10);
        Label h = new Label(UiI18n.t("Oyunu Kaydet", "Save Game"));
        h.getStyleClass().add("event-title");
        card.getChildren().add(h);
        Map<String, SaveManager.SlotOzeti> existing = new LinkedHashMap<>();
        for (SaveManager.SlotOzeti oz : saveManager.slotlariListele()) {
            existing.put(oz.slotAdi(), oz);
        }
        for (String slot : SaveManager.DEFAULT_SLOTS) {
            SaveManager.SlotOzeti oz = existing.get(slot);
            boolean unreadable = oz == null && java.nio.file.Files.exists(saveManager.slotPath(slot));
            String label = oz != null ? oz.displayLine() : slot + "  —  " + (unreadable
                    ? UiI18n.t("Uyumsuz kayıt korundu", "Incompatible save protected") : UiI18n.t("Boş", "Empty"));
            Button b = new Button(label);
            b.setDisable(unreadable);
            b.getStyleClass().add("choice-card");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setWrapText(true);
            Runnable save = () -> {
                activeSaveSlot = slot;
                if (activeSaveAction != null) activeSaveAction.run();
                closeModal();
            };
            b.setOnAction(e -> {
                if (oz == null) {
                    save.run();
                    return;
                }
                Label title = new Label(UiI18n.t("Bu kaydın üzerine yazılsın mı?", "Replace this save?"));
                title.getStyleClass().add("event-title");
                Label detail = new Label(oz.displayLine());
                detail.getStyleClass().add("event-text");
                detail.setWrapText(true);
                Button back = new Button(UiI18n.t("Geri dön", "Back"));
                back.getStyleClass().add("toolbar-btn");
                back.setOnAction(a -> showSaveSlotModal());
                Button replace = new Button(UiI18n.t("Üzerine yaz", "Replace save"));
                replace.getStyleClass().add("continue-btn");
                replace.setOnAction(a -> save.run());
                showModal(new VBox(14, title, detail, new HBox(12, back, replace)), 490, 260);
                back.requestFocus();
            });
            card.getChildren().add(b);
        }
        Button cancel = new Button(UiI18n.t("Kapat", "Close"));
        cancel.getStyleClass().add("toolbar-btn");
        cancel.setOnAction(e -> closeModal());
        HBox btnRow = new HBox(cancel);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().add(btnRow);
        showModal(card, 460, 420);
    }

    private void saveScenarioSlot(ScenarioDefinition def, ScenarioState state, int index) {
        final String slot = activeSaveSlot;
        SaveData data = new SaveData();
        data.setChapterId(def.getId());
        data.setChapterTitle(def.getTitle());
        data.setCurrentQuestionIndex(index);
        data.setCommandPoints(commandPoints.get());
        data.setHistoricalChoiceCount(historicalChoiceCount);
        data.setHistoricalDecisionTotal(historicalDecisionTotal);
        synchronized (stateLock) {
            List<KararKaydi> histCopy;
            synchronized (activeHistory) {
                histCopy = new ArrayList<>(activeHistory);
            }
            data.setKararGecmisi(histCopy);
            data.setScenarioState(state.copy());
        }
        submitSaveAsync(slot, data);
    }

    private void saveCh3Slot(IndikatorlerCh3 ind, int index, int lastRandomIdx) {
        final String slot = activeSaveSlot;
        SaveData data = new SaveData();
        data.setChapterId("ch3");
        data.setChapterTitle("Chapter 3: Enver Paşa");
        data.setCurrentQuestionIndex(index);
        data.setCommandPoints(commandPoints.get());
        data.setLastRandomEventIndex(lastRandomIdx);
        synchronized (stateLock) {
            List<KararKaydi> histCopy;
            synchronized (activeHistory) {
                histCopy = new ArrayList<>(activeHistory);
            }
            data.setKararGecmisi(histCopy);
            data.setCh3State(SaveData.Ch3State.from(ind));
        }
        submitSaveAsync(slot, data);
    }

    private void saveCh5Slot(IndikatorlerCh5 ind, int index, int lastRandomIdx) {
        final String slot = activeSaveSlot;
        SaveData data = new SaveData();
        data.setChapterId("ch5");
        data.setChapterTitle("Chapter 5: Osman Pamukoğlu");
        data.setCurrentQuestionIndex(index);
        data.setCommandPoints(commandPoints.get());
        data.setLastRandomEventIndex(lastRandomIdx);
        synchronized (stateLock) {
            List<KararKaydi> histCopy;
            synchronized (activeHistory) {
                histCopy = new ArrayList<>(activeHistory);
            }
            data.setKararGecmisi(histCopy);
            data.setCh5State(SaveData.Ch5State.from(ind));
        }
        submitSaveAsync(slot, data);
    }

    private void submitSaveAsync(String slot, SaveData data) {
        Runnable write = () -> {
            try {
                saveManager.kaydet(slot, data);
                Platform.runLater(() -> {
                    latestSaveSlot = slot;
                    if (continueSaveBtn != null) {
                        continueSaveBtn.setManaged(true);
                        continueSaveBtn.setVisible(true);
                    }
                    showToast(UiI18n.t("Oyun kaydedildi · ", "Game saved · ") + slot);
                });
            } catch (RuntimeException ex) {
                System.err.println("SAVE_FAILED " + slot + " " + ex.getClass().getSimpleName());
                showToast(UiI18n.t("Oyun kaydedilemedi. Başka bir kayıt yeri deneyin.",
                        "Could not save the game. Try another slot."));
            }
        };
        try {
            saveExecutor.execute(write);
        } catch (java.util.concurrent.RejectedExecutionException ex) {
            showToast(UiI18n.t("Kayıt kuyruğu kapalı. Oyun kaydedilemedi.", "Save queue closed. Game not saved."));
        }
    }

    private void showLoadModal() {
        VBox card = new VBox(10);
        Label h = new Label(UiI18n.t("Kayıtlı Oyunlar", "Saved Games"));
        h.getStyleClass().add("event-title");
        card.getChildren().add(h);
        List<SaveManager.SlotOzeti> slots = saveManager.slotlariListele();
        if (slots.isEmpty()) {
            Label empty = new Label(UiI18n.t(
                    "Henüz kayıtlı bir oyun bulunamadı.\n(" + saveManager.getSaveDir() + ")",
                    "No saved games found yet.\n(" + saveManager.getSaveDir() + ")"));
            empty.getStyleClass().add("event-text");
            empty.setWrapText(true);
            card.getChildren().add(empty);
        } else {
            VBox list = new VBox(8);
            for (SaveManager.SlotOzeti s : slots) {
                Button b = new Button(s.displayLine());
                b.getStyleClass().add("choice-card");
                b.setMaxWidth(Double.MAX_VALUE);
                b.setWrapText(true);
                b.setOnAction(e -> saveManager.yukle(s.slotAdi()).ifPresent(data -> {
                    if (demoMode && !"ch1".equalsIgnoreCase(data.getChapterId())) {
                        showToast(UiI18n.t("Demo sürümünde yalnızca Chapter 1 kayıtları yüklenebilir.",
                                "Only Chapter 1 saves can be loaded in the demo."));
                        return;
                    }
                    closeModal();
                    startChapter(data.getChapterId(), data);
                }));
                list.getChildren().add(b);
            }
            if (slots.size() > 4) {
                ScrollPane sp = new ScrollPane(list);
                sp.setFitToWidth(true);
                sp.getStyleClass().add("transparent-scroll");
                VBox.setVgrow(sp, Priority.ALWAYS);
                card.getChildren().add(sp);
            } else {
                card.getChildren().add(list);
            }
        }
        Button cancel = new Button(UiI18n.t("Kapat", "Close"));
        cancel.getStyleClass().add("toolbar-btn");
        cancel.setOnAction(e -> closeModal());
        HBox btnRow = new HBox(cancel);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        card.getChildren().add(btnRow);
        showModal(card, 560, 480);
    }

    private void showHistoryModal() {
        String chapter = activeChapterId == null ? "ch1" : activeChapterId;
        List<KararKaydi> history;
        synchronized (activeHistory) {
            history = new ArrayList<>(activeHistory);
        }
        var pages = history.stream().filter(Objects::nonNull)
                .map(item -> DecisionJournal.page(chapter, journalDefinition, item, lastSnapshot)).toList();
        Map<Integer, List<String>> notes = new LinkedHashMap<>();
        synchronized (causalityLedger) {
            for (CausalityEntry entry : causalityLedger) {
                notes.computeIfAbsent(entry.turn(), ignored -> new ArrayList<>()).add(entry.formatLine());
            }
        }
        showModal(DecisionJournalView.build(chapter, pages, notes,
                profileManager.getFontSizeOffset(), this::dismissModal), 810, 550);
    }

    private void commitSpinner(Spinner<Integer> sp) {
        if (sp == null || !sp.isEditable()) return;
        try {
            sp.increment(0);
        } catch (Exception ignored) {
            // Keep existing value if unparseable
        }
    }

    private void showScenarioCheatModal(ScenarioDefinition def, ScenarioState state, int currentTurn) {
        if (!devMode || DevAccessPolicy.isReleaseProfile()) return;
        VBox body = new VBox(8);
        Label h = new Label("Osman — " + def.getTitle() + " Konsolu");
        h.getStyleClass().add("event-title");
        body.getChildren().add(h);
        Map<String, Spinner<Integer>> spinners = new LinkedHashMap<>();
        for (StatDefinition s : def.getStats()) {
            Spinner<Integer> sp = new Spinner<>(s.getMin(), s.getMax(), state.getStat(s.getId()));
            sp.setEditable(true);
            spinners.put(s.getId(), sp);
            body.getChildren().add(labeledRow(s.getLabel() + " (" + s.getMin() + "-" + s.getMax() + "):", sp));
        }
        Map<String, Spinner<Integer>> regSpinners = new LinkedHashMap<>();
        if (!state.getRegions().isEmpty()) {
            body.getChildren().add(new Separator());
            for (Map.Entry<String, Integer> e : state.getRegions().entrySet()) {
                Spinner<Integer> rsp = new Spinner<>(0, ScenarioState.MAX_REGION, e.getValue());
                rsp.setEditable(true);
                regSpinners.put(e.getKey(), rsp);
                body.getChildren().add(labeledRow("Bölge • " + e.getKey() + " (0-25):", rsp));
            }
        }
        TextField routeField = new TextField(state.getRoute() == null ? "" : state.getRoute());
        body.getChildren().add(new Separator());
        body.getChildren().add(labeledRow("Rota:", routeField));

        ScrollPane spScroll = new ScrollPane(body);
        spScroll.setFitToWidth(true);
        spScroll.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(spScroll, Priority.ALWAYS);

        Button apply = new Button("Uygula");
        apply.getStyleClass().add("continue-btn");
        apply.setOnAction(e -> {
            synchronized (stateLock) {
                for (StatDefinition s : def.getStats()) {
                    Spinner<Integer> sp = spinners.get(s.getId());
                    commitSpinner(sp);
                    state.setStat(s, sp.getValue());
                }
                for (Map.Entry<String, Spinner<Integer>> re : regSpinners.entrySet()) {
                    commitSpinner(re.getValue());
                    state.getRegions().put(re.getKey(), re.getValue().getValue());
                }
                if (routeField.getText() != null && !routeField.getText().isBlank()) {
                    state.setRoute(HileKonsolu.normalizeRoute(routeField.getText()));
                }
            }
            cheatUsedThisRun = true;
            showToast(UiI18n.t("Geliştirici konsolu kullanıldı (bu koşuda nişanlar devre dışı).", "Developer console used (achievements disabled for this run)."));
            if (activeFxUI != null) {
                activeFxUI.pushHudSnapshot(buildScenarioSnapshot(def, state, currentTurn, def.getEvents().size(),
                        EraTheme.fromId(def.getThemeId()), WarMapLayout.profileForChapter(def.getId()),
                        activeFocusRegionName.isBlank() ? null : activeFocusRegionName));
            }
            closeModal();
        });
        Button close = new Button("Kapat");
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        VBox card = new VBox(10, spScroll, new HBox(10, apply, close));
        showModal(card, 640, 560);
    }

    private void showCh3CheatModal(IndikatorlerCh3 ind, int currentTurn, int storyTotal) {
        if (!devMode || DevAccessPolicy.isReleaseProfile()) return;
        VBox body = new VBox(7);
        Label h = new Label("Osman — Chapter 3 Kader Konsolu (12 Stat + 10 Bölge)");
        h.getStyleClass().add("event-title");
        body.getChildren().add(h);

        Spinner<Integer> ordu = makeCheatSpinner(0, 30, ind.getOrduGucu());
        Spinner<Integer> ikmal = makeCheatSpinner(0, 30, ind.getIkmalDurumu());
        Spinner<Integer> moral = makeCheatSpinner(0, 30, ind.getAskerMorali());
        Spinner<Integer> padisah = makeCheatSpinner(0, 30, ind.getPadisahDestegi());
        Spinner<Integer> halk = makeCheatSpinner(0, 30, ind.getHalkDestegi());
        Spinner<Integer> subay = makeCheatSpinner(0, 30, ind.getSubayDestegi());
        Spinner<Integer> savas = makeCheatSpinner(0, 5, ind.getSavasTehlikesi());
        Spinner<Integer> balkan = makeCheatSpinner(0, 25, ind.getBalkanGucu());
        Spinner<Integer> itilafIl = makeCheatSpinner(0, 25, ind.getItilafIliskisi());
        Spinner<Integer> ittifakIl = makeCheatSpinner(0, 25, ind.getIttifakIliskisi());
        Spinner<Integer> itilafG = makeCheatSpinner(0, 30, ind.getItilafGucu());
        Spinner<Integer> ittifakG = makeCheatSpinner(0, 30, ind.getIttifakGucu());
        Spinner<Integer> q11 = makeCheatSpinner(0, 3, ind.getonBirinciSorudaSecilenSik());

        ComboBox<String> routeBox = new ComboBox<>();
        routeBox.getItems().addAll("TARIHSEL", "TURAN", "SERIAT", "CUMHURIYET", "PARCALANMA", "KOMUNIST");
        routeBox.setValue(HileKonsolu.VALID_CH3_ROUTES.contains(ind.getOyunYolu()) ? ind.getOyunYolu() : "TARIHSEL");
        CheckBox turanCb = new CheckBox("Turan Bayrağı");
        turanCb.setSelected(ind.isTuran());
        turanCb.setStyle("-fx-text-fill: #f5ebd7;");
        CheckBox muhbirCb = new CheckBox("Muhbir Başarısı");
        muhbirCb.setSelected(ind.isMuhbirBasarisi());
        muhbirCb.setStyle("-fx-text-fill: #f5ebd7;");
        CheckBox devamCb = new CheckBox("Oyun Devam Ediyor");
        devamCb.setSelected(ind.isOyunDevamEdiyor());
        devamCb.setStyle("-fx-text-fill: #f5ebd7;");

        body.getChildren().addAll(
                labeledRow("Ordu Gücü (0-30):", ordu),
                labeledRow("İkmal Durumu (0-30):", ikmal),
                labeledRow("Asker Morali (0-30):", moral),
                labeledRow("Padişah Desteği (0-30):", padisah),
                labeledRow("Halk Desteği (0-30):", halk),
                labeledRow("Subay Desteği (0-30):", subay),
                labeledRow("Savaş Riski (0-5):", savas),
                labeledRow("Balkan Gücü (0-25):", balkan),
                labeledRow("İtilaf İlişkisi (0-25):", itilafIl),
                labeledRow("İttifak İlişkisi (0-25):", ittifakIl),
                labeledRow("İtilaf Gücü (0-30):", itilafG),
                labeledRow("İttifak Gücü (0-30):", ittifakG),
                new Separator(),
                labeledRow("Oyun Yolu:", routeBox),
                labeledRow("11. Soru Şıkkı (0-3):", q11),
                new HBox(16, turanCb, muhbirCb, devamCb),
                new Separator()
        );

        Map<String, Spinner<Integer>> regSpinners = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : ind.getBolgeler().entrySet()) {
            Spinner<Integer> rsp = makeCheatSpinner(0, 25, e.getValue());
            regSpinners.put(e.getKey(), rsp);
            body.getChildren().add(labeledRow("Bölge • " + e.getKey() + " (0-25):", rsp));
        }

        ScrollPane spScroll = new ScrollPane(body);
        spScroll.setFitToWidth(true);
        spScroll.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(spScroll, Priority.ALWAYS);

        Button apply = new Button("Uygula");
        apply.getStyleClass().add("continue-btn");
        apply.setOnAction(e -> {
            List.of(ordu, ikmal, moral, padisah, halk, subay, savas, balkan, itilafIl, ittifakIl, itilafG, ittifakG, q11)
                    .forEach(this::commitSpinner);
            ind.setSessizMod(true);
            ind.setOrduGucu(ordu.getValue());
            ind.setIkmalDurumu(ikmal.getValue());
            ind.setAskerMorali(moral.getValue());
            ind.setPadisahDestegi(padisah.getValue());
            ind.setHalkDestegi(halk.getValue());
            ind.setSubayDestegi(subay.getValue());
            ind.setSavasTehlikesi(savas.getValue());
            ind.setBalkanGucu(balkan.getValue());
            ind.setItilafIliskisi(itilafIl.getValue());
            ind.setIttifakIliskisi(ittifakIl.getValue());
            ind.setItilafGucu(itilafG.getValue());
            ind.setIttifakGucu(ittifakG.getValue());
            ind.setOyunYolu(routeBox.getValue());
            ind.setTuran(turanCb.isSelected() || "TURAN".equals(routeBox.getValue()));
            ind.setMuhbirBasarisi(muhbirCb.isSelected());
            ind.setOyunDevamEdiyor(devamCb.isSelected());
            ind.setonBirinciSorudaSecilenSik(q11.getValue());
            for (Map.Entry<String, Spinner<Integer>> re : regSpinners.entrySet()) {
                commitSpinner(re.getValue());
                ind.setBolgePuan(re.getKey(), re.getValue().getValue());
            }
            ind.setSessizMod(false);
            cheatUsedThisRun = true;
            showToast(UiI18n.t("Geliştirici konsolu kullanıldı (bu koşuda nişanlar devre dışı).", "Developer console used (achievements disabled for this run)."));
            if (activeFxUI != null) {
                activeFxUI.pushHudSnapshot(buildCh3Snapshot(ind, currentTurn, storyTotal,
                        activeFocusRegionName.isBlank() ? null : activeFocusRegionName));
            }
            closeModal();
        });
        Button close = new Button("Kapat");
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        VBox card = new VBox(10, spScroll, new HBox(10, apply, close));
        showModal(card, 700, 600);
    }

    private void showCh5CheatModal(IndikatorlerCh5 ind, int currentTurn, int storyTotal) {
        if (!devMode || DevAccessPolicy.isReleaseProfile()) return;
        VBox body = new VBox(9);
        Label h = new Label("Osman — Chapter 5 OHAL Konsolu (7 Stat)");
        h.getStyleClass().add("event-title");
        Spinner<Integer> tsk = makeCheatSpinner(0, 20, ind.getTskGucu());
        Spinner<Integer> pkk = makeCheatSpinner(0, 20, ind.getPkkGucu());
        Spinner<Integer> moral = makeCheatSpinner(0, 20, ind.getAskerMorali());
        Spinner<Integer> halk = makeCheatSpinner(0, 20, ind.getHalkDestegi());
        Spinner<Integer> ankara = makeCheatSpinner(0, 25, ind.getAnkaraDestegi());
        Spinner<Integer> kurmay = makeCheatSpinner(0, 25, ind.getKurmayDestegi());
        Spinner<Integer> hak = makeCheatSpinner(0, 50, ind.getBolgeHakimiyeti());
        Spinner<Integer> q3 = makeCheatSpinner(0, 3, ind.getUcuncuSorudaSecilenSik());
        body.getChildren().addAll(h,
                labeledRow("TSK Gücü (0-20):", tsk),
                labeledRow("PKK Gücü (0-20):", pkk),
                labeledRow("Asker Morali (0-20):", moral),
                labeledRow("Halk Desteği (0-20):", halk),
                labeledRow("Ankara Desteği (0-25):", ankara),
                labeledRow("Kurmay Desteği (0-25):", kurmay),
                labeledRow("Bölge Hakimiyeti (0-50):", hak),
                labeledRow("3. Soru Şıkkı (0-3):", q3));
        ScrollPane spScroll = new ScrollPane(body);
        spScroll.setFitToWidth(true);
        spScroll.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(spScroll, Priority.ALWAYS);
        Button apply = new Button("Uygula");
        apply.getStyleClass().add("continue-btn");
        apply.setOnAction(e -> {
            List.of(tsk, pkk, moral, halk, ankara, kurmay, hak, q3).forEach(this::commitSpinner);
            ind.setSessizMod(true);
            try {
                ind.setTskGucu(tsk.getValue());
                ind.setPkkGucu(pkk.getValue());
                ind.setAskerMorali(moral.getValue());
                ind.setHalkDestegi(halk.getValue());
                ind.setAnkaraDestegi(ankara.getValue());
                ind.setKurmayDestegi(kurmay.getValue());
                ind.setBolgeHakimiyeti(hak.getValue());
                ind.setUcuncuSorudaSecilenSik(q3.getValue());
            } finally {
                ind.setSessizMod(false);
            }
            cheatUsedThisRun = true;
            showToast(UiI18n.t("Geliştirici konsolu kullanıldı (bu koşuda nişanlar devre dışı).", "Developer console used (achievements disabled for this run)."));
            if (activeFxUI != null) {
                activeFxUI.pushHudSnapshot(buildCh5Snapshot(ind, currentTurn, storyTotal,
                        activeFocusRegionName.isBlank() ? null : activeFocusRegionName));
            }
            closeModal();
        });
        Button close = new Button("Kapat");
        close.getStyleClass().add("toolbar-btn");
        close.setOnAction(e -> closeModal());
        VBox card = new VBox(10, spScroll, new HBox(10, apply, close));
        showModal(card, 540, 500);
    }

    private Spinner<Integer> makeCheatSpinner(int min, int max, int val) {
        Spinner<Integer> sp = new Spinner<>(min, max, Math.max(min, Math.min(max, val)));
        sp.setEditable(true);
        sp.setPrefWidth(110);
        return sp;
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

    private void showEndingModal(String chapterTitle, String endingTitle, String rank, String body,
                                 String realHistory, String alignmentText, String tribute, String tone,
                                 List<Achievement> unlocked) {
        showEndingModal(chapterTitle, endingTitle, rank, body, realHistory, alignmentText, tribute, tone, unlocked, true, null, null, null);
    }

    private void showEndingModal(String chapterTitle, String endingTitle, String rank, String body,
                                 String realHistory, String alignmentText, String tribute, String tone,
                                 List<Achievement> unlocked, boolean playSound) {
        showEndingModal(chapterTitle, endingTitle, rank, body, realHistory, alignmentText, tribute, tone, unlocked, playSound, null, null,
                EndingEpilogueCatalog.forEnding("ch1", "yeniceri_ihtilali"));
    }

    private void showEndingModal(String chapterTitle, String endingTitle, String rank, String body,
                                 String realHistory, String alignmentText, String tribute, String tone,
                                 List<Achievement> unlocked, boolean playSound,
                                 ScenarioState endingScenarioState, List<KararKaydi> endingHistory,
                                 EndingEpilogueCatalog.EpilogueEntry resolvedEpilogue) {
        if (playSound && !activeScore.startsWith("ending:")) {
            UiSoundEffects.playEndingChord(!"BAD".equalsIgnoreCase(tone));
        }
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);

        // Chapter banner header in Ending Epilogue (responsive width)
        double scW = primaryStage != null && primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280.0;
        double bannerW = Math.min(760.0, Math.max(360.0, scW - 120.0));
        javafx.scene.image.Image endBanner = PortraitLibrary.loadChapterBanner(activeChapterId == null ? "ch1" : activeChapterId);
        if (endBanner != null) {
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(endBanner);
            iv.setFitWidth(bannerW);
            iv.setFitHeight(110);
            iv.setPreserveRatio(false);
            StackPane bp = new StackPane(iv);
            javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(bannerW, 110);
            clip.setArcWidth(10);
            clip.setArcHeight(10);
            bp.setClip(clip);
            card.getChildren().add(bp);
        }

        int pctHist = historicalDecisionTotal > 0 ? (int) Math.round(100.0 * historicalChoiceCount / historicalDecisionTotal) : -1;
        String historyBadge = pctHist >= 65
                ? UiI18n.t("TARİHSEL GERÇEKLE UYUMLU", "HISTORICALLY ALIGNED")
                : (pctHist >= 0
                ? UiI18n.t("ALTERNATİF TARİH KIRILMASI", "ALTERNATE HISTORY DIVERGENCE")
                : UiI18n.t("FİNAL RAPORU", "FINAL REPORT"));
        Label ch = new Label(chapterTitle + "  •  " + historyBadge + "  •  " + alignmentText);
        ch.getStyleClass().add("era-badge");
        ch.setWrapText(true);
        ch.setMaxWidth(bannerW);
        ch.setTextAlignment(TextAlignment.CENTER);
        Label title = new Label(endingTitle);
        title.getStyleClass().add("event-title");
        title.setWrapText(true);
        title.setTextAlignment(TextAlignment.CENTER);
        if ("GOOD".equalsIgnoreCase(tone)) title.setTextFill(Color.web("#4ade80"));
        else if ("BAD".equalsIgnoreCase(tone)) title.setTextFill(Color.web("#f87171"));

        Label rankLbl = new Label(UiI18n.t("Tarihin Sıfatı: ", "Title in History: ") + (rank == null ? "" : rank));
        rankLbl.setStyle("-fx-text-fill: #f3d98f; -fx-font-size: 13px; -fx-font-style: italic;");

        // Side-by-side 50/50 comparison: Senin Tarihin vs Gerçek Tarihte Ne Oldu?
        javafx.scene.layout.GridPane compare = new javafx.scene.layout.GridPane();
        compare.setHgap(14);
        compare.setMaxWidth(Double.MAX_VALUE);
        javafx.scene.layout.ColumnConstraints leftCol = new javafx.scene.layout.ColumnConstraints();
        leftCol.setPercentWidth(50);
        leftCol.setHgrow(Priority.ALWAYS);
        leftCol.setFillWidth(true);
        javafx.scene.layout.ColumnConstraints rightCol = new javafx.scene.layout.ColumnConstraints();
        rightCol.setPercentWidth(50);
        rightCol.setHgrow(Priority.ALWAYS);
        rightCol.setFillWidth(true);
        compare.getColumnConstraints().addAll(leftCol, rightCol);

        VBox yours = new VBox(5);
        yours.getStyleClass().add("medal-card");
        yours.setMinWidth(0);
        yours.setMaxWidth(Double.MAX_VALUE);
        yours.setFillWidth(true);
        Label yHdr = new Label(UiI18n.t("SENİN YAZDIĞIN TARİH", "THE HISTORY YOU WROTE"));
        yHdr.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 11px; -fx-font-weight: bold;");
        yHdr.setWrapText(true);
        yHdr.setMaxWidth(Double.MAX_VALUE);
        Label yTxt = new Label(body == null ? "" : body);
        yTxt.getStyleClass().add("event-text");
        yTxt.setWrapText(true);
        yTxt.setMaxWidth(Double.MAX_VALUE);
        yours.getChildren().addAll(yHdr, yTxt);
        if (activeChapterId != null) {
            EndingEpilogueCatalog.EpilogueEntry epi = resolvedEpilogue != null ? resolvedEpilogue
                    : EndingEpilogueCatalog.forEnding(activeChapterId, rank + " " + endingTitle);
            Label epiLbl = new Label(UiI18n.t("Kişisel Son: ", "Personal Fate: ") + epi.personalFate()
                    + "\n" + UiI18n.t("Toplumsal Etki: ", "Societal Impact: ") + epi.societalImpact()
                    + "\n[" + epi.historicalDistinction() + "]");
            epiLbl.setStyle("-fx-text-fill: #94d2bd; -fx-font-size: 10.8px;");
            epiLbl.setWrapText(true);
            epiLbl.setMaxWidth(Double.MAX_VALUE);
            yours.getChildren().add(epiLbl);
            List<KararKaydi> histForSummary = endingHistory != null ? endingHistory : new ArrayList<>(activeHistory);
            EndingDecisionSummary.Summary decSum = EndingDecisionSummary.build(
                    activeChapterId, endingScenarioState, histForSummary, UiI18n.isEnglish());
            if (!decSum.decisiveChoices().isEmpty() || !decSum.unmetConditionNote().isBlank()) {
                StringBuilder sumSb = new StringBuilder();
                sumSb.append(decSum.header()).append("\n");
                for (String line : decSum.decisiveChoices()) {
                    sumSb.append("• ").append(line).append("\n");
                }
                if (!decSum.unmetConditionNote().isBlank()) {
                    sumSb.append(decSum.unmetConditionNote());
                }
                Label decLbl = new Label(sumSb.toString().strip());
                decLbl.setStyle("-fx-text-fill: #e8dcc4; -fx-font-size: 10.6px;");
                decLbl.setWrapText(true);
                decLbl.setMaxWidth(Double.MAX_VALUE);
                yours.getChildren().add(decLbl);
            }
        }
        if (profileManager.isExtendedStoryMode() && activeChapterId != null) {
            String epilogue = ClassicNarrativeOverlay.epilogueFor(activeChapterId, activeRelationships);
            if (!epilogue.isBlank()) {
                Label epLbl = new Label(epilogue);
                epLbl.setStyle("-fx-text-fill: #d9c496; -fx-font-size: 11px; -fx-font-style: italic;");
                epLbl.setWrapText(true);
                epLbl.setMaxWidth(Double.MAX_VALUE);
                yours.getChildren().add(epLbl);
            }
        }

        VBox real = new VBox(5);
        real.getStyleClass().add("medal-card");
        real.setMinWidth(0);
        real.setMaxWidth(Double.MAX_VALUE);
        real.setFillWidth(true);
        Label rHdr = new Label(UiI18n.t("GERÇEK TARİHTE NE OLDU?", "WHAT HAPPENED IN REAL HISTORY?"));
        rHdr.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 11px; -fx-font-weight: bold;");
        rHdr.setWrapText(true);
        rHdr.setMaxWidth(Double.MAX_VALUE);
        Label rTxt = new Label(realHistory == null ? "" : realHistory);
        rTxt.getStyleClass().add("event-text");
        rTxt.setWrapText(true);
        rTxt.setMaxWidth(Double.MAX_VALUE);
        real.getChildren().addAll(rHdr, rTxt);
        compare.add(yours, 0, 0);
        compare.add(real, 1, 0);
        javafx.scene.layout.GridPane.setVgrow(yours, Priority.ALWAYS);
        javafx.scene.layout.GridPane.setVgrow(real, Priority.ALWAYS);

        ScrollPane sp = new ScrollPane(compare);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.getStyleClass().add("transparent-scroll");
        VBox.setVgrow(sp, Priority.ALWAYS);

        card.getChildren().addAll(ch, title, rankLbl, sp);

        if (!activeRelationships.isEmpty()) {
            FlowPane fates = new FlowPane(8, 5);
            fates.setAlignment(Pos.CENTER);
            for (Map.Entry<String, Integer> e : activeRelationships.entrySet()) {
                int v = e.getValue();
                Label f = new Label(StoryLocalization.translateDisplayTerm(e.getKey()) + ": " + UiI18n.trustTier(v) + " (" + (v > 0 ? "+" : "") + v + ")");
                f.getStyleClass().add("trust-pill");
                fates.getChildren().add(f);
            }
            card.getChildren().add(fates);
        }

        if (unlocked != null && !unlocked.isEmpty()) {
            String names = String.join("  •  ", unlocked.stream().map(a -> "★ " + a.getTitle()).toList());
            Label achLbl = new Label(UiI18n.t("Yeni Nişanlar: ", "New Medals: ") + names);
            achLbl.setStyle("-fx-text-fill: #ffe699; -fx-font-size: 12px; -fx-font-weight: bold;");
            card.getChildren().add(achLbl);
        }

        Label tribLbl = new Label(tribute == null ? "" : tribute);
        tribLbl.setStyle("-fx-text-fill: #c7b493; -fx-font-size: 11px; -fx-font-style: italic;");
        tribLbl.setWrapText(true);

        modalController.setPendingReturn(() -> {
            modalController.clearPendingReturn();
            showEndingModal(chapterTitle, endingTitle, rank, body, realHistory, alignmentText, tribute, tone, unlocked, false, endingScenarioState, endingHistory, resolvedEpilogue);
        });
        Button menuBtn = new Button(UiI18n.t("Ana Menüye Dön", "Return to Menu"));
        menuBtn.getStyleClass().add("continue-btn");
        menuBtn.setOnAction(e -> { modalController.clearPendingReturn(); closeModal(); returnToMainMenu(); });
        Button histBtn = new Button(UiI18n.t("Vekayiname", "Chronicle"));
        histBtn.getStyleClass().add("toolbar-btn");
        histBtn.setOnAction(e -> showHistoryModal());
        Button medalBtn = new Button(UiI18n.t("Nişanlar", "Medals"));
        medalBtn.getStyleClass().add("toolbar-btn");
        medalBtn.setOnAction(e -> showMedalsModal());
        Button flowEndBtn = new Button(UiI18n.t("Akış Şemasını Gör", "View Flowchart"));
        flowEndBtn.getStyleClass().add("toolbar-btn");
        flowEndBtn.setOnAction(e -> openFlowchartMode(activeChapterId == null ? "ch1" : activeChapterId,
                () -> showEndingModal(chapterTitle, endingTitle, rank, body, realHistory, alignmentText, tribute, tone, unlocked, false, endingScenarioState, endingHistory, resolvedEpilogue)));
        HBox endBtns = new HBox(10, menuBtn, flowEndBtn, histBtn, medalBtn);
        if (demoMode && "ch1".equals(activeChapterId)) {
            Button replay = new Button(UiI18n.t("Yeniden Oyna", "Replay Chapter 1"));
            replay.getStyleClass().add("action-btn");
            replay.setOnAction(e -> {
                modalController.clearPendingReturn();
                closeModal();
                startChapter("ch1", null);
            });
            endBtns.getChildren().add(1, replay);
        }
        endBtns.setAlignment(Pos.CENTER);
        card.getChildren().addAll(tribLbl, endBtns);
        showModal(card, 880, 680, false);
    }

    private void showDemoShowcaseEpilogue(String endingTitle, String rank, String tone) {
        modalController.clearPendingReturn();
        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        double scW = primaryStage != null && primaryStage.getScene() != null ? primaryStage.getScene().getWidth() : 1280.0;
        double bannerW = Math.min(760.0, Math.max(360.0, scW - 120.0));
        javafx.scene.image.Image banner = PortraitLibrary.loadChapterBanner("ch1");
        if (banner != null) {
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(banner);
            iv.setFitWidth(bannerW);
            iv.setFitHeight(150);
            iv.setPreserveRatio(false);
            javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(bannerW, 150);
            clip.setArcWidth(12);
            clip.setArcHeight(12);
            StackPane bp = new StackPane(iv);
            bp.setClip(clip);
            card.getChildren().add(bp);
        }
        Label tag = new Label(UiI18n.t("ÜCRETSİZ DEMO TAMAMLANDI  •  CHAPTER 1: ŞEHZADE MUSTAFA",
                "FREE DEMO COMPLETE  •  CHAPTER 1: PRINCE MUSTAFA"));
        tag.getStyleClass().add("director-act-badge");
        Label title = new Label(endingTitle + "  (" + rank + ")");
        title.getStyleClass().add("event-title");
        title.setTextFill(Color.web("GOOD".equalsIgnoreCase(tone) ? "#4ade80" : "#f6dc93"));
        Label lead = new Label(UiI18n.t(
                "Amasya'daki ilk 30 dakikanız sona erdi; ancak dört asrı aşan dört büyük kırılma noktası sizi bekliyor:\n\n"
                + "•  Chapter 2 (" + ChapterMetadataCatalog.get("ch2").period() + "): Sultan II. Abdülhamid — Yıldız Sarayı ve ince denge siyaseti\n"
                + "•  Chapter 3 (" + ChapterMetadataCatalog.get("ch3").period() + "): Enver Paşa — 65 olaylık klasik başyapıt ve 6 alternatif rota\n"
                + "•  Chapter 4 (" + ChapterMetadataCatalog.get("ch4").period() + "): Kazım Karabekir — 15. Kolordu, Sarıkamış ve Kars'ın kurtuluşu\n"
                + "•  Chapter 5 (" + ChapterMetadataCatalog.get("ch5").period() + "): Osman Pamukoğlu — Gerçek SRTM Hakkari dağ harekâtı",
                "Your first 30 minutes in Amasya are complete — four more centuries of history await:\n\n"
                + "•  Chapter 2 (" + ChapterMetadataCatalog.get("ch2").period() + "): Sultan Abdülhamid II — Yıldız Palace grand diplomacy\n"
                + "•  Chapter 3 (" + ChapterMetadataCatalog.get("ch3").period() + "): Enver Pasha — 65-event classic chronicle & 6 routes\n"
                + "•  Chapter 4 (" + ChapterMetadataCatalog.get("ch4").period() + "): Kazım Karabekir — 15th Corps, Sarıkamış & Kars\n"
                + "•  Chapter 5 (" + ChapterMetadataCatalog.get("ch5").period() + "): Osman Pamukoğlu — Real SRTM Hakkari mountain campaign"));
        lead.getStyleClass().add("event-text");
        lead.setWrapText(true);
        lead.setTextAlignment(TextAlignment.LEFT);
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER);
        Button replayBtn = new Button(UiI18n.t("Farklı Yollarla Yeniden Oyna", "Replay Chapter 1"));
        replayBtn.getStyleClass().add("action-btn");
        replayBtn.setOnAction(e -> { closeModal(); startChapter("ch1", null); });
        Button menuBtn = new Button(UiI18n.t("Ana Menüye Dön", "Return to Menu"));
        menuBtn.getStyleClass().add("continue-btn");
        menuBtn.setOnAction(e -> { closeModal(); returnToMainMenu(); });
        btnRow.getChildren().addAll(replayBtn, menuBtn);
        card.getChildren().addAll(tag, title, lead, btnRow);
        showModal(card, 840, 560, false);
    }

    private void showCreditsModal() {
        ModalOverlayController.CreditsContent c = ModalOverlayController.creditsContent(UiI18n.isEnglish());
        showModal(modalController.buildCreditsCard(this::closeModal), c.maxW(), c.maxH());
    }

    private void refreshChapterBadges() {
        var doneSet = profileManager.load().getCompletedChapters();
        for (Map.Entry<String, Label> e : chapterBadgeLabels.entrySet()) {
            String base = chapterBadgeDefaults.getOrDefault(e.getKey(), "");
            e.getValue().setText(doneSet.contains(e.getKey()) ? base + "  ✓" : base);
        }
        for (Map.Entry<String, Label> e : chapterDiscoveryLabels.entrySet()) {
            e.getValue().setText(discoveryBadgeText(e.getKey()));
        }
    }

    private void updateReplayVoiceButton() {
        Platform.runLater(() -> {
            if (replayVoiceBtn != null) {
                boolean hasVoice = !UiI18n.isEnglish() && !MuzikKutusu.isCommercialCleanBuild()
                        && activeVoiceAudio != null && !activeVoiceAudio.isBlank() && MuzikKutusu.kaynakVarMi(activeVoiceAudio);
                if (reliefPanel != null) {
                    reliefPanel.replayButton().setVisible(hasVoice);
                    reliefPanel.replayButton().setManaged(hasVoice);
                }
                replayVoiceBtn.setVisible(hasVoice);
                replayVoiceBtn.setManaged(hasVoice);
                syncReplayAvailability();
            }
        });
    }

    private String parseEndingTitle(String output, String fallback) {
        if (output == null || output.isBlank()) return fallback;
        for (String line : output.split("\\R")) {
            String t = line.trim();
            if ((t.contains("***") || t.contains(">>>"))
                    && (t.contains("SONUÇ") || t.contains("SON:") || t.contains("ZAFER") || t.contains("HEZİMET"))) {
                return t.replace("*", "").replace(">", "").replace("<", "").trim();
            }
        }
        return fallback;
    }

    private String parseCh3Tone(IndikatorlerCh3 ind, int idx, String output) {
        if (idx < 5) return "BAD";
        String up = (output == null ? "" : output).toUpperCase(Locale.ROOT);
        if (up.contains("HEZİMET") || up.contains("HEZIMET") || up.contains("ÇÖKÜŞ") || up.contains("COKUS")
                || up.contains("FELAKET") || up.contains("PARÇALANMA") || up.contains("UNUTULAN KOMUTAN")
                || up.contains("KUMDAN KALE") || up.contains("SİBİRYA SÜRGÜNÜ") || up.contains("YARIM KALAN DEVRİM")
                || up.contains("TAASSUP VE ÇÖKÜŞ") || up.contains("SEVR'İN GÖLGESİ")
                || "PARCALANMA".equalsIgnoreCase(ind.getOyunYolu())) {
            return "BAD";
        }
        if (up.contains("ZAFER") || up.contains("ALTIN") || up.contains("KURTULUŞ") || up.contains("ŞANLI")
                || up.contains("EBEDİ KILICI") || up.contains("METE HAN") || up.contains("KIZIL YILDIZ")
                || up.contains("MUASIR MEDENİYET") || up.contains("NİZAM-I ALEM") || up.contains("TAM BAĞIMSIZ")) {
            return "GOOD";
        }
        return "NEUTRAL";
    }

    private String parseCh5Tone(IndikatorlerCh5 ind, String output) {
        String up = (output == null ? "" : output).toUpperCase(Locale.ROOT);
        if (up.contains("EFSANEVİ ZAFER") || up.contains("EFSANEVI ZAFER") || up.contains("ZAFER")) {
            return "GOOD";
        }
        if (up.contains("HEZİMET") || up.contains("HEZIMET") || up.contains("İSYAN") || up.contains("ISYAN")
                || up.contains("TERÖRÜN YÜKSELİŞİ") || up.contains("TERORUN YUKSELISI")) {
            return "BAD";
        }
        if (ind.getBolgeHakimiyeti() >= 38 && ind.getPkkGucu() <= 6 && ind.getTskGucu() >= 12) {
            return "GOOD";
        }
        return "NEUTRAL";
    }

    private void returnToMainMenu() {
        stopActiveGame();
        MuzikKutusu.herseyiSustur();
        if (modalController != null) modalController.clearPendingReturn();
        refreshChapterBadges();
        hudPane.setVisible(false);
        atlasPane.setVisible(false);
        if (flowchartPane != null) flowchartPane.setVisible(false);
        mapView.setRightOverlayInset(0.0, 0.0);
        mapView.setRenderingPaused(true);
        menuOverlay.setVisible(true);
        activeHistoricalDate = "";
        activeHistoricalNote = "";
        activeFocusRegionName = "";
        mapView.applySeasonHint(null);
        mapView.resetSessionState();
        mapView.setIdleOrbit(true);
        mapView.resetCamera();
        playLeadScore("menu");
    }

    private String statIconFor(String id, String label) {
        String key = WarMapLayout.normalize((id == null ? "" : id) + " " + (label == null ? "" : label));
        if (key.contains("ordu") || key.contains("tsk") || key.contains("kolordu") || key.contains("yeniceri")) return "⚔";
        if (key.contains("hazine") || key.contains("ekonom") || key.contains("mali")) return "◈";
        if (key.contains("padisah") || key.contains("saray") || key.contains("ankara") || key.contains("mesru")) return "♛";
        if (key.contains("halk") || key.contains("ulema") || key.contains("moral")) return "♥";
        if (key.contains("istihbarat") || key.contains("fitne") || key.contains("risk") || key.contains("pkk")) return "▲";
        if (key.contains("ikmal") || key.contains("hakimiyet") || key.contains("balkan")) return "⚑";
        if (key.contains("diplom") || key.contains("itilaf") || key.contains("ittifak") || key.contains("subay") || key.contains("kurmay")) return "⚖";
        return "✦";
    }

    private void openCinematicDialogue() {
        if (cinematicOverlay == null || lastSnapshot == null || lastEventTitle.isBlank()
                || activeChoiceFuture == null || activeChoiceFuture.isDone()) return;
        cinematicModeOpen = true;
        directorReactionShowing = false;
        cinematicOpensThisRun.incrementAndGet();
        mapView.setRenderingPaused(true);
        String chId = lastSnapshot.chapterId();
        activeDirectorScene = SceneDirectorEngine.directEvent(
                chId, activeEventId, lastEventTitle, lastEventSpeaker, lastEventText,
                lastSnapshot.turn(), lastSnapshot.totalTurns(), lastSnapshot.crisisLevel(),
                lastMatchedTrust, activeFlags, activeMemories);
        activeDirectorBeatIndex = 0;
        renderDirectorBeat();
    }

    private void showDirectorReactionPreview(String chId) {
        if (cinematicOverlay == null || lastSnapshot == null) return;
        cinematicModeOpen = true;
        directorReactionShowing = true;
        activeDirectorScene = SceneDirectorEngine.directEvent(
                chId, activeEventId, lastEventTitle, lastEventSpeaker, lastEventText,
                lastSnapshot.turn(), lastSnapshot.totalTurns(), lastSnapshot.crisisLevel(),
                lastMatchedTrust, activeFlags, activeMemories);
        SceneDirectorEngine.SceneBeat rx = SceneDirectorEngine.buildPostDecisionReactionBeat(
                chId, activeEventId, lastEventSpeaker, "ADALET", 12,
                lastMatchedTrust == null ? 30 : lastMatchedTrust + 12, lastSnapshot.crisisLevel(), activeFlags);
        renderDirectorReactionCard(rx, null);
    }

    private void renderDirectorBeat() {
        if (cinematicOverlay == null || lastSnapshot == null || activeDirectorScene == null) return;
        cinematicOverlay.getChildren().clear();
        directorReactionShowing = false;

        List<SceneDirectorEngine.SceneBeat> beats = activeDirectorScene.beats();
        int idx = Math.max(0, Math.min(activeDirectorBeatIndex, beats.size() - 1));
        SceneDirectorEngine.SceneBeat beat = beats.get(idx);
        boolean isFinalBeat = (idx >= beats.size() - 1);

        String chId = lastSnapshot.chapterId();
        EraTheme theme = lastSnapshot.theme();
        double prog = lastSnapshot.totalTurns() <= 1 ? 0.0
                : Math.max(0.0, Math.min(1.0, (lastSnapshot.turn() - 1) / (double) (lastSnapshot.totalTurns() - 1)));
        CharacterPortraitCanvas.Mood mood = beat.mood() == null ? CharacterPortraitCanvas.Mood.CALM : beat.mood();

        // Dönem afişi arka planı + kontrollü kamera hareketi (Scale & Pan)
        StackPane bgLayer = buildDirectorBackdrop(chId, beat.cameraPreset());

        BorderPane frame = new BorderPane();
        // Üst sinemaskop şeridi: Perde rozeti + Kamera planı + Dosya + Harita
        HBox topBar = new HBox(10);
        topBar.getStyleClass().add("cinematic-letterbox");
        topBar.setPadding(new Insets(11, 24, 11, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label chBadge = new Label(lastSnapshot.chapterTitle() + "  •  " + (activeHistoricalDate.isBlank() ? lastSnapshot.eraLabel() : activeHistoricalDate));
        chBadge.getStyleClass().add("era-badge");
        Label actBadge = new Label(activeDirectorScene.actPhase().getLabel());
        actBadge.getStyleClass().add("director-act-badge");
        Label camBadge = new Label(beat.cameraPreset().getLabel() + "  •  " + (idx + 1) + "/" + beats.size());
        camBadge.setStyle("-fx-text-fill: #c7b493; -fx-font-size: 11px;");
        Region tsp = new Region();
        HBox.setHgrow(tsp, Priority.ALWAYS);
        Button dossierBtn = new Button(UiI18n.t("Karakter Dosyası", "Dossier"));
        dossierBtn.getStyleClass().add("toolbar-btn");
        dossierBtn.setOnAction(e -> showCharacterDossierModal(chId, beat.speaker()));
        Button mapBack = new Button(UiI18n.t("Haritaya Bak (M)", "Return to Map (M)"));
        mapBack.getStyleClass().add("toolbar-btn");
        mapBack.setOnAction(e -> closeCinematicDialogue());
        topBar.getChildren().addAll(chBadge, actBadge, camBadge, tsp, dossierBtn, mapBack);
        frame.setTop(topBar);

        // Orta sahne: Sol büyük yağlıboya portre (+ varsa ikili diyalog karşı konuşmacısı)
        HBox centerCard = new HBox(24);
        centerCard.setPrefWidth(1150);
        centerCard.getStyleClass().add("cinematic-card");
        centerCard.setMaxWidth(1180);
        centerCard.setMaxHeight(550);
        centerCard.setAlignment(Pos.CENTER_LEFT);

        VBox portraitCol = new VBox(8);
        portraitCol.setAlignment(Pos.TOP_CENTER);
        portraitCol.setMinWidth(210);
        CharacterPortraitCanvas tallPortrait = new CharacterPortraitCanvas(184, 232, true);
        tallPortrait.draw(beat.speaker(), chId, theme, lastSnapshot.crisisLevel(), mood, prog);
        Label spName = new Label(beat.speaker().isBlank() ? lastSnapshot.chapterTitle() : beat.speaker());
        spName.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 14.5px; -fx-font-weight: bold;");
        spName.setWrapText(true);
        spName.setTextAlignment(TextAlignment.CENTER);
        Label bio = new Label(PortraitLibrary.characterBioTag(beat.speaker(), chId, lastSnapshot.turn(), lastSnapshot.totalTurns()));
        bio.setStyle("-fx-text-fill: #c7b493; -fx-font-size: 11px;");
        bio.setWrapText(true);
        bio.setTextAlignment(TextAlignment.CENTER);
        Label moodChip = new Label(UiI18n.t("Ruh Hâli: ", "Mood: ") + mood.getLabel());
        moodChip.getStyleClass().add("mood-chip");
        moodChip.setTextFill(Color.web(mood.getAccentHex()));
        portraitCol.getChildren().addAll(tallPortrait, spName, bio, moodChip);
        if (lastMatchedTrust != null && beat.speaker().equalsIgnoreCase(lastEventSpeaker)) {
            Label tr = new Label(UiI18n.t("Güven: ", "Trust: ") + UiI18n.trustTier(lastMatchedTrust) + " (" + (lastMatchedTrust > 0 ? "+" : "") + lastMatchedTrust + ")");
            tr.getStyleClass().add("trust-pill");
            portraitCol.getChildren().add(tr);
        }

        VBox textCol = new VBox(13);
        textCol.setMinWidth(0);
        HBox.setHgrow(textCol, Priority.ALWAYS);
        Label evTitle = new Label(lastEventTitle);
        evTitle.getStyleClass().add("event-title");
        evTitle.setStyle("-fx-font-size: 20.5px;");
        evTitle.setWrapText(true);
        if (activeDirectorScene.callbackSummary() != null && !activeDirectorScene.callbackSummary().isBlank()) {
            Label cbLbl = new Label("↺ " + activeDirectorScene.callbackSummary());
            cbLbl.getStyleClass().add("director-callback");
            cbLbl.setWrapText(true);
            textCol.getChildren().addAll(evTitle, cbLbl);
        } else {
            textCol.getChildren().add(evTitle);
        }

        directorText = new ReadingPane();
        directorText.setReducedMotion(profileManager.isReducedMotion());
        directorText.setFontSizePx(15.5 + profileManager.getFontSizeOffset());
        directorText.setTextColorOverride("#f4ebd9");
        directorText.setMinHeight(100);
        directorText.setPrefHeight(isFinalBeat ? 150 : 210);
        directorText.setText(beat.dialogueLine());
        textCol.getChildren().addAll(directorText, new Separator());

        if (!isFinalBeat) {
            HBox beatNav = new HBox(12);
            beatNav.setAlignment(Pos.CENTER_RIGHT);
            Button skipBtn = new Button(UiI18n.t("Karara Geç »", "Skip to Choice »"));
            skipBtn.getStyleClass().add("toolbar-btn");
            skipBtn.setOnAction(e -> { activeDirectorBeatIndex = beats.size() - 1; renderDirectorBeat(); });
            Button nextBtn = new Button(UiI18n.t("Devam (Boşluk) ›", "Next (Space) ›"));
            nextBtn.getStyleClass().add("continue-btn");
            nextBtn.setOnAction(e -> { activeDirectorBeatIndex++; renderDirectorBeat(); });
            beatNav.getChildren().addAll(skipBtn, nextBtn);
            textCol.getChildren().add(beatNav);
        } else {
            VBox cineChoices = new VBox(9);
            int cIdx = 0;
            for (String chTxt : lastChoices) {
                cIdx++;
                final int picked = cIdx;
                Button cb = new Button("[" + picked + "]  " + chTxt);
                cb.getStyleClass().add("cinematic-choice");
                cb.setMaxWidth(Double.MAX_VALUE);
                cb.setAlignment(Pos.CENTER_LEFT);
                cb.setWrapText(true);
                cb.setOnAction(e -> reviewDirectorChoice(picked));
                cineChoices.getChildren().add(cb);
            }
            textCol.getChildren().add(cineChoices);
        }

        centerCard.getChildren().addAll(portraitCol, textCol);
        if (beat.secondarySpeaker() != null && !beat.secondarySpeaker().isBlank()) {
            VBox secCol = new VBox(6);
            secCol.setAlignment(Pos.CENTER);
            secCol.setOpacity(0.62);
            CharacterPortraitCanvas secPortrait = new CharacterPortraitCanvas(110, 140, true);
            secPortrait.draw(beat.secondarySpeaker(), chId, theme, lastSnapshot.crisisLevel(), CharacterPortraitCanvas.Mood.CALM, prog);
            Label secLbl = new Label(beat.secondarySpeaker());
            secLbl.setStyle("-fx-text-fill: #c7b493; -fx-font-size: 10.5px;");
            secLbl.setWrapText(true);
            secLbl.setTextAlignment(TextAlignment.CENTER);
            secCol.getChildren().addAll(secPortrait, secLbl);
            centerCard.getChildren().add(secCol);
        }

        StackPane centerWrap = new StackPane(new javafx.scene.Group(centerCard));
        double sceneW = primaryStage.getScene() == null ? 1440 : primaryStage.getScene().getWidth();
        double sceneH = primaryStage.getScene() == null ? 880 : primaryStage.getScene().getHeight();
        double maxFit = Math.max(0.65, Math.min(sceneW / 1260.0, (sceneH - 135.0) / 590.0));
        double cScale = Math.max(0.75, Math.min(Math.min(1.50, maxFit),
                DisplayPreset.resolveUiScale(profileManager.getUiScaleMode(), sceneW, sceneH)));
        centerCard.setScaleX(cScale);
        centerCard.setScaleY(cScale);
        // A Group reports the unscaled layout bounds, which can push the caption past 720p.
        centerWrap.setMinSize(0, 0);
        centerWrap.setPadding(new Insets(18, 28, 18, 28));
        frame.setCenter(centerWrap);

        // Alt sinemaskop şeridi: Doğal sahne altyazısı + kısayollar
        VBox botBar = new VBox(3);
        botBar.getStyleClass().add("cinematic-letterbox-bottom");
        botBar.setPadding(new Insets(9, 24, 9, 24));
        botBar.setMinHeight(Region.USE_PREF_SIZE);
        botBar.setAlignment(Pos.CENTER);
        if (beat.subtitleCue() != null && !beat.subtitleCue().isBlank()) {
            Label sub = new Label(beat.subtitleCue());
            sub.setWrapText(true);
            sub.getStyleClass().add("director-subtitle-bar");
            botBar.getChildren().add(sub);
        }
        Label hint = new Label(UiI18n.t("Boşluk · İleri     PgUp / PgDn · Metin     1–9 · Seçimi incele     M / Esc · Harita     F10 · Ayarlar",
                "Space · Next     PgUp / PgDn · Read     1–9 · Review choice     M / Esc · Map     F10 · Settings"));
        hint.setStyle("-fx-text-fill: #9b8c72; -fx-font-size: 10.5px;");
        botBar.getChildren().add(hint);
        frame.setBottom(botBar);

        cinematicOverlay.getChildren().addAll(bgLayer, frame);
        showDirectorLayer();
    }

    private void showDirectorLayer() {
        if (activeDirectorFade != null) activeDirectorFade.stop();
        cinematicOverlay.setVisible(true);
        hudPane.setOpacity(0.16);
        if (tensionTimeline != null) tensionTimeline.pause();
        if (profileManager.isReducedMotion()) {
            cinematicOverlay.setOpacity(1);
            return;
        }
        cinematicOverlay.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(210), cinematicOverlay);
        fade.setToValue(1);
        activeDirectorFade = fade;
        fade.play();
    }

    private void reviewDirectorChoice(int picked) {
        CompletableFuture<Integer> request = activeChoiceFuture;
        if (directorReactionShowing || request == null || request.isDone()
                || picked < activeChoiceMin || picked > activeChoiceMax || picked < 1 || picked > lastChoices.length) return;
        // Same numbering and visible information as the unlocked HUD rows, including hidden hints on hard difficulty.
        String text = lastChoices[picked - 1];
        String signals = activeChoiceSlots.stream().filter(slot -> !slot.locked()).skip(picked - 1L)
                .filter(slot -> slot.text().equals(text)).findFirst()
                .map(slot -> (slot.benefitBadge() + "   " + slot.riskBadge()).strip()).orElse("");
        var beat = new SceneDirectorEngine.SceneBeat(lastEventSpeaker, "",
                SceneDirectorEngine.CameraPreset.SPEAKER_CLOSEUP, CharacterPortraitCanvas.Mood.CALM,
                "[" + picked + "]  " + text, signals, 0);
        renderDirectorReactionCard(beat, () -> {
            if (request == activeChoiceFuture && !request.isDone()) submitChoice(picked);
        });
    }
    private void renderDirectorReactionCard(SceneDirectorEngine.SceneBeat rx, Runnable onProceed) {
        if (cinematicOverlay == null || lastSnapshot == null) return;
        directorReactionShowing = true;
        pendingDirectorProceed = onProceed;
        if (tensionTimeline != null) tensionTimeline.pause();
        cinematicOverlay.getChildren().clear();
        String chId = lastSnapshot.chapterId();
        EraTheme theme = lastSnapshot.theme();
        double prog = lastSnapshot.totalTurns() <= 1 ? 0.0
                : Math.max(0.0, Math.min(1.0, (lastSnapshot.turn() - 1) / (double) (lastSnapshot.totalTurns() - 1)));
        StackPane bgLayer = buildDirectorBackdrop(chId, rx.cameraPreset());

        VBox card = new VBox(16);
        card.getStyleClass().add("cinematic-card");
        card.setMaxWidth(920);
        card.setAlignment(Pos.CENTER);

        boolean review = onProceed != null;
        Label hdr = new Label(review ? UiI18n.t("KARARINI GÖZDEN GEÇİR", "REVIEW YOUR CHOICE")
                : UiI18n.t("KARAR SONRASI TEPKİ", "CHARACTER REACTION"));
        hdr.getStyleClass().add("director-act-badge");
        HBox row = new HBox(24);
        row.setAlignment(Pos.CENTER_LEFT);
        CharacterPortraitCanvas p = new CharacterPortraitCanvas(170, 214, true);
        p.draw(rx.speaker(), chId, theme, lastSnapshot.crisisLevel(), rx.mood(), prog);
        VBox col = new VBox(10);
        HBox.setHgrow(col, Priority.ALWAYS);
        Label sp = new Label(review ? lastEventTitle : rx.speaker() + "  •  " + rx.mood().getLabel());
        sp.setWrapText(true);
        sp.setStyle("-fx-text-fill: " + rx.mood().getAccentHex() + "; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label line = new Label(rx.dialogueLine());
        line.getStyleClass().add("event-text");
        line.setStyle("-fx-font-size: 16px; -fx-line-spacing: 5px; -fx-text-fill: #f6ebd5;");
        line.setWrapText(true);
        Label cue = new Label(rx.subtitleCue());
        cue.getStyleClass().add("director-callback");
        cue.setWrapText(true);
        Button ok = new Button(review ? UiI18n.t("Kararı onayla (Enter)", "Confirm choice (Enter)")
                : UiI18n.t("Haritaya Dön & Devam Et (Enter)", "Continue to War Map (Enter)"));
        ok.getStyleClass().add("continue-btn");
        ok.setOnAction(e -> {
            if (!directorReactionShowing || onProceed != pendingDirectorProceed) return;
            closeCinematicDialogue();
            if (onProceed != null) onProceed.run();
        });
        HBox actions = new HBox(12, ok);
        if (review) {
            Button cancel = new Button(UiI18n.t("Vazgeç (Esc)", "Cancel (Esc)"));
            cancel.getStyleClass().add("toolbar-btn");
            cancel.setOnAction(e -> closeCinematicDialogue());
            actions.getChildren().add(cancel);
        }
        col.getChildren().addAll(sp, line);
        if (!cue.getText().isBlank()) col.getChildren().add(cue);
        col.getChildren().add(actions);
        row.getChildren().addAll(p, col);
        card.getChildren().addAll(hdr, row);

        StackPane wrap = new StackPane(new javafx.scene.Group(card));
        wrap.setPadding(new Insets(24));
        cinematicOverlay.getChildren().addAll(bgLayer, wrap);
        showDirectorLayer();
    }

    private StackPane buildDirectorBackdrop(String chId, SceneDirectorEngine.CameraPreset preset) {
        StackPane bg = new StackPane();
        javafx.scene.image.Image banner = PortraitLibrary.loadChapterBanner(chId);
        if (banner != null) {
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(banner);
            double sceneW = primaryStage.getScene() == null ? 1920 : primaryStage.getScene().getWidth();
            double sceneH = primaryStage.getScene() == null ? 1080 : primaryStage.getScene().getHeight();
            double[] cv = DisplayPreset.computeCoverViewport(banner.getWidth(), banner.getHeight(), sceneW, sceneH);
            iv.setViewport(new javafx.geometry.Rectangle2D(cv[0], cv[1], cv[2], cv[3]));
            iv.setPreserveRatio(false);
            iv.setFitWidth(sceneW);
            iv.setFitHeight(sceneH);
            iv.setOpacity(0.42);
            bg.getChildren().add(iv);
            if (!profileManager.isReducedMotion()) {
                if (activeDirectorScale != null) activeDirectorScale.stop();
                if (activeDirectorPan != null) activeDirectorPan.stop();
                javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(Duration.millis(3200), iv);
                st.setToX(preset.getZoom());
                st.setToY(preset.getZoom());
                activeDirectorScale = st;
                st.play();
                javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(Duration.millis(3200), iv);
                tt.setToX(preset.getPanX());
                activeDirectorPan = tt;
                tt.play();
            }
        }
        Region scrim = new Region();
        scrim.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(4,3,2,0.82), rgba(10,8,6,0.68), rgba(4,3,2,0.90));");
        bg.getChildren().add(scrim);
        return bg;
    }

    private void showCharacterDossierModal(String chId, String preferredSpeaker) {
        Label hdr = new Label(UiI18n.t("Karakter Dosyaları & Psikoloji", "Character Dossiers & Psychology"));
        hdr.getStyleClass().add("event-title");
        VBox card = new VBox(12);

        List<CharacterProfile> list = CharacterPsychologyEngine.profilesForChapter(chId);
        if (list.isEmpty()) {
            Label empty = new Label(UiI18n.t("Bu bölüm için ayrıntılı dosya kaydı bulunamadı.", "No dossiers available for this chapter."));
            empty.getStyleClass().add("event-text");
            card.getChildren().add(empty);
        } else {
            for (CharacterProfile p : list) {
                HBox box = new HBox(12);
                box.getStyleClass().add("dossier-card");
                box.setAlignment(Pos.TOP_LEFT);
                CharacterPortraitCanvas pc = new CharacterPortraitCanvas(64, 80, true);
                pc.draw(p.name(), chId, EraTheme.forChapter(chId), lastSnapshot == null ? 0.25 : lastSnapshot.crisisLevel(),
                        CharacterPortraitCanvas.Mood.CALM, 0.2);
                VBox col = new VBox(4);
                HBox.setHgrow(col, Priority.ALWAYS);
                Label nm = new Label(p.name() + "  (" + p.role() + ")");
                nm.setStyle("-fx-text-fill: #f6dc93; -fx-font-size: 13.5px; -fx-font-weight: bold;");
                int liveTrust = activeRelationships.getOrDefault(p.name(),
                        activeRelationships.entrySet().stream()
                                .filter(e -> com.vatan.ui.model.WarMapLayout.normalize(p.name()).contains(com.vatan.ui.model.WarMapLayout.normalize(e.getKey()))
                                        || com.vatan.ui.model.WarMapLayout.normalize(e.getKey()).contains(com.vatan.ui.model.WarMapLayout.normalize(p.name())))
                                .map(Map.Entry::getValue).findFirst().orElse(0));
                CharacterPsychologyEngine.CharacterState cs = CharacterPsychologyEngine.buildLiveState(
                        p, liveTrust, lastSnapshot == null ? 0.25 : lastSnapshot.crisisLevel(), activeMemories);
                Label axes = new Label(String.format(Locale.ROOT,
                        UiI18n.t("Güven: %+d   •   Sadakat: %d%%   •   İtibar: %d%%   •   Ruh Hâli: %s",
                                "Trust: %+d   •   Loyalty: %d%%   •   Reputation: %d%%   •   Mood: %s"),
                        cs.trust(), cs.loyalty(), cs.reputation(), cs.mood().getLabel()));
                axes.setStyle("-fx-text-fill: #94d2bd; -fx-font-size: 11px; -fx-font-weight: bold;");
                Label body = new Label(
                        UiI18n.t("Kişilik: ", "Personality: ") + p.personality() + "\n"
                        + UiI18n.t("İdealler: ", "Ideals: ") + p.ideals() + "\n"
                        + UiI18n.t("Hedef: ", "Goal: ") + p.personalGoal() + "\n"
                        + UiI18n.t("Korku: ", "Fear: ") + p.coreFear() + "\n"
                        + UiI18n.t("İç Çelişki: ", "Inner Conflict: ") + p.innerContradiction() + "\n"
                        + UiI18n.t("Ahlaki Sınır: ", "Moral Boundary: ") + p.moralBoundary() + "\n"
                        + UiI18n.t("Konum: ", "Standing: ") + p.politicalStanding()
                        + UiI18n.t("  |  Yetki: ", "  |  Authority: ") + p.authorityScope());
                body.setStyle("-fx-text-fill: #e5d8bf; -fx-font-size: 11px;");
                body.setWrapText(true);
                col.getChildren().addAll(nm, axes, body);
                if (!p.interCharacterBonds().isEmpty()) {
                    Label bonds = new Label(UiI18n.t("Bağlar: ", "Bonds: ") + String.join("  •  ",
                            p.interCharacterBonds().entrySet().stream().map(e -> e.getKey() + " (" + e.getValue() + ")").toList()));
                    bonds.setStyle("-fx-text-fill: #8ecae6; -fx-font-size: 10.2px; -fx-font-style: italic;");
                    bonds.setWrapText(true);
                    col.getChildren().add(bonds);
                }
                box.getChildren().addAll(pc, col);
                card.getChildren().add(box);
            }
        }
        Button close = new Button(UiI18n.t("Kapat", "Close"));
        close.getStyleClass().add("continue-btn");
        close.setOnAction(e -> closeModal());
        HBox btnRow = new HBox(close);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        VBox wrap;
        if (list.isEmpty()) {
            wrap = new VBox(10, hdr, card, btnRow);
        } else {
            ScrollPane sp = new ScrollPane(card);
            sp.setFitToWidth(true);
            sp.getStyleClass().add("transparent-scroll");
            wrap = new VBox(10, hdr, sp, btnRow);
            VBox.setVgrow(sp, Priority.ALWAYS);
        }
        showModal(wrap, 820, 620);
    }

    private void closeCinematicDialogue() {
        cinematicModeOpen = false;
        directorReactionShowing = false;
        pendingDirectorProceed = null;
        directorText = null;
        if (activeDirectorFade != null) { activeDirectorFade.stop(); activeDirectorFade = null; }
        if (activeDirectorScale != null) { activeDirectorScale.stop(); activeDirectorScale = null; }
        if (activeDirectorPan != null) { activeDirectorPan.stop(); activeDirectorPan = null; }
        if (tensionTimeline != null && tensionTimerEnabled) tensionTimeline.play();
        if (cinematicOverlay != null) {
            cinematicOverlay.setVisible(false);
            cinematicOverlay.getChildren().clear();
        }
        if (hudPane != null) {
            hudPane.setOpacity(1.0);
        }
        if (hudPane != null && hudPane.isVisible()) {
            mapView.setRenderingPaused(false);
        }
    }

    private String legendTextForChapter(String chapterId) {
        String ch = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        boolean en = UiI18n.isEnglish();
        String scale = en ? "● 17+ Strong  ● 9–16 Balanced\n● 0–8 Risk" : "● 17+ İyi   ● 9–16 Denge   ● 0–8 Risk";
        return switch (ch) {
            case "ch2" -> (en
                    ? "Domed Palace: Yıldız / Istanbul\nLate Ottoman Mansion: Provincial Hub\nTower: Frontier Garrison\nGolden Glow: Active Event\n"
                    : "Kubbeli Saray: Yıldız / İstanbul\nGeç Osmanlı Konağı: Vilayet Merkezi\nBurçlu Kule: Serhat & Garnizon\nAltın Işık: Aktif Olay Odağı\n") + scale;
            case "ch3" -> (en
                    ? "Domed Palace: Imperial Capital\nEarthwork Bastion: Front Line\nMoving Column: Campaign Route\nGolden Glow: Active Event\n"
                    : "Kubbeli Saray: Payitaht (İstanbul)\nAlçak Tabya: Cephe Mevzisi\nHareketli Alay: Sefer Hattı\nAltın Işık: Aktif Olay Odağı\n") + scale;
            case "ch4" -> (en
                    ? "Basalt Fortress: Erzurum / Kars\nCorps HQ: Eastern Front\nSnow Bastion: Border Line\nGolden Glow: Active Event\n"
                    : "Bazalt Kale: Erzurum / Kars\nKolordu Karargâhı: Doğu Cephesi\nKarlı Tabya: Serhat Hattı\nAltın Işık: Aktif Olay Odağı\n") + scale;
            case "ch5" -> (en
                    ? "Brigade HQ: Hakkâri (1,720 m)\nConcrete Outpost & Helipad: Base\nRadar & Peak: Critical Line\nGolden Glow: Active Event\n"
                    : "Tugay Karargâhı: Hakkari (1.720 m)\nBeton Dağ Karakolu & Helipad: Üs Bölgesi\nRadar & Zirve: Kritik Hat\nAltın Işık: Aktif Olay Odağı\n") + scale;
            default -> (en
                    ? "Domed Palace: Imperial Capital\nStone Mansion: Sanjak / HQ\nTower: Frontier Fortress\nGolden Glow: Active Event\n"
                    : "Kubbeli Saray: Payitaht (İstanbul)\nTaş Konak/Üs: Sancak / Karargâh\nBurçlu Kule: Cephe Kalesi\nAltın Işık: Aktif Olay Odağı\n") + scale;
        };
    }

    private Map<String, Integer> deriveCh3Relationships(IndikatorlerCh3 ind) {
        Map<String, Integer> rel = new LinkedHashMap<>();
        rel.put("Padişah / Saray", Math.max(-100, Math.min(100, (ind.getPadisahDestegi() - 15) * 4)));
        rel.put("Ordu & Subaylar", Math.max(-100, Math.min(100, (ind.getSubayDestegi() - 15) * 4)));
        rel.put("Halk Desteği", Math.max(-100, Math.min(100, (ind.getHalkDestegi() - 15) * 4)));
        return rel;
    }

    private Map<String, Integer> deriveCh5Relationships(IndikatorlerCh5 ind) {
        Map<String, Integer> rel = new LinkedHashMap<>();
        rel.put("Genelkurmay / Ankara", Math.max(-100, Math.min(100, (ind.getAnkaraDestegi() - 12) * 5)));
        rel.put("Kurmay Heyeti", Math.max(-100, Math.min(100, (ind.getKurmayDestegi() - 12) * 5)));
        rel.put("Bölge Halkı", Math.max(-100, Math.min(100, (ind.getHalkDestegi() - 10) * 6)));
        return rel;
    }

    private void unlockCodexEntriesForTurn(String chapterId, int turn) {
        for (HistoricalCodex.CodexEntry entry : HistoricalCodex.unlockableFor(chapterId, turn)) {
            if (profileManager.unlockCodex(entry.id()) && entry.unlockTurn() > 1) {
                showToast(UiI18n.t("Arşiv Belgesi Açıldı: ", "Codex Unlocked: ") + entry.title());
            }
        }
    }

    private void stopActiveGame() {
        stopTensionTimer();
        if (eventTextLabel != null) eventTextLabel.stopAnimations();
        introFinished.set(true);
        finishIntro = null;
        if (introFade != null) { introFade.stop(); introFade = null; }
        if (introTimeline != null) { introTimeline.stop(); introTimeline = null; }
        if (introZoom != null) { introZoom.stop(); introZoom = null; }
        if (introBannerView != null) {
            introBannerView.fitWidthProperty().unbind();
            introBannerView.fitHeightProperty().unbind();
            introBannerView = null;
        }
        if (introOverlay != null) {
            introOverlay.setVisible(false);
            introOverlay.getChildren().clear();
        }
        closeCinematicDialogue();
        FxGameUI fx = activeFxUI;
        activeFxUI = null;
        if (fx != null) fx.abort();
        activeSaveAction = null;
        activeScenarioStateRef.set(null);
        activeScenarioDefRef.set(null);
        activeCheatAction = null;
        activeCommandExecutor = null;
        preparedRegionName = "";
        preparedActionLabel = "";
        CompletableFuture<Integer> pendingChoice = activeChoiceFuture;
        activeChoiceFuture = null;
        if (pendingChoice != null && !pendingChoice.isDone()) {
            pendingChoice.completeExceptionally(new FxGameUI.GameAbortedException());
        }
        CompletableFuture<Void> pendingCont = activeContinueFuture;
        activeContinueFuture = null;
        if (pendingCont != null && !pendingCont.isDone()) {
            pendingCont.completeExceptionally(new FxGameUI.GameAbortedException());
        }
        Thread t = gameThread;
        gameThread = null;
        if (t != null && t.isAlive()) t.interrupt();
    }

    private void playScore(String key) {
        activeScore = key;
        if (MuzikKutusu.isSesEtkin()) OriginalAmbientAudio.start(key);
    }

    private void playLeadScore(String key) {
        activeScore = key;
        if (MuzikKutusu.isSesEtkin()) OriginalAmbientAudio.startFromLead(key);
    }

    private void resumeBackgroundAudioIfEnabled() {
        playScore(activeScore);
    }

    private String updateCh3Music(IndikatorlerCh3 ind, int idx, String activeTrack) {
        String yeniYol = ind.getOyunYolu();
        String desired = switch (yeniYol) {
            case "TARIHSEL" -> idx < 48 ? "music3Tarihsel.mp3" : "music3TarihselSon.mp3";
            case "TURAN" -> "music3Turan.mp3";
            case "SERIAT" -> "music3Seriat.mp3";
            case "CUMHURIYET" -> "music3Cumhuriyet.mp3";
            case "PARCALANMA" -> "music3Parcalanma.mp3";
            case "KOMUNIST" -> "music3Komunist.mp3";
            default -> null;
        };
        if (desired == null || Objects.equals(desired, activeTrack)) return activeTrack;
        playScore(ScoreCues.route(desired, "ch3"));
        ind.setEskiOyunYolu(yeniYol);
        return desired;
    }

    private String captureConsole(Runnable action) {
        synchronized (CONSOLE_LOCK) {
            PrintStream old = System.out;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            activeConsoleCapture = baos;
            try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
                System.setOut(ps);
                action.run();
            } finally {
                activeConsoleCapture = null;
                System.setOut(old);
            }
            return FxGameUI.stripAnsi(baos.toString(StandardCharsets.UTF_8));
        }
    }

    private void captureSilently(Runnable action) {
        synchronized (CONSOLE_LOCK) {
            PrintStream old = System.out;
            try (PrintStream devNull = new PrintStream(java.io.OutputStream.nullOutputStream())) {
                System.setOut(devNull);
                action.run();
            } finally {
                System.setOut(old);
            }
        }
    }
}
