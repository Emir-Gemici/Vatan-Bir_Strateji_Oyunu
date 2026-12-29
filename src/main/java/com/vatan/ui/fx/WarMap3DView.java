package com.vatan.ui.fx;

import com.vatan.ui.UiI18n;
import com.vatan.ui.StoryLocalization;

import com.vatan.gpu.ActiveGpuContextReport;
import com.vatan.gpu.GpuAdapterInfo;
import com.vatan.gpu.GpuDiscoveryService;
import com.vatan.graphics.EraWorldBuilder;
import com.vatan.graphics.LwjglOffscreenRenderer;
import com.vatan.graphics.MapRendererBackend;
import com.vatan.graphics.MapSnow;
import com.vatan.graphics.VisualEnvironmentState.WeatherMode;
import com.vatan.graphics.RenderStats;
import com.vatan.graphics.RendererBackendType;
import com.vatan.graphics.WorldDecisionVisualState;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.TerrainMeshBuilder;
import com.vatan.ui.model.WarMapLayout;
import javafx.animation.AnimationTimer;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Point2D;
import javafx.geometry.Point3D;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.DrawMode;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.Sphere;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

public class WarMap3DView extends StackPane {
    private static final double MAP_WIDTH = 1080;
    private static final double MAP_DEPTH = 810;
    private static final double MAX_HEIGHT_OTTOMAN = 66;
    private static final double MAX_HEIGHT_HAKKARI = 112;

    private final Group worldRoot = new Group();
    private final Group mapGroup = new Group();
    private final Group propGroup = new Group();
    private final Group roadGroup = new Group();
    private final Group pinGroup = new Group();
    private final Group routeArcGroup = new Group();
    private final Group fleetGroup = new Group();
    private final Group particleGroup = new Group();
    private final Group compassGroup = new Group();
    private final Group compassRing = new Group();
    private final Pane labelOverlay = new Pane();

    private final PerspectiveCamera camera = new PerspectiveCamera(true);
    private final Translate camPivot = new Translate(0, 0, 0);
    private final Rotate camYaw = new Rotate(0, Rotate.Y_AXIS);
    private final Rotate camPitch = new Rotate(-48, Rotate.X_AXIS);
    private final Translate camDistance = new Translate(0, 0, -960);

    private final AmbientLight ambientLight = new AmbientLight();
    private final PointLight keyLight = new PointLight();
    private final PointLight crisisLight = new PointLight();

    private final SubScene subScene;
    private MapRendererBackend glBackend;
    private boolean glActive = false;
    private String glFallbackReason = "";
    private GraphicsSettings graphicsSettings = GraphicsSettings.defaults();
    private double lastCrisisLevel = 0.2;
    private float currentTimeOfDay = 0.35f;
    private final Map<String, HudSnapshot.RegionSnapshot> lastRegionStates = new LinkedHashMap<>();
    private WorldDecisionVisualState lastWorldState = WorldDecisionVisualState.EMPTY;
    private volatile String debugMode = "final";
    private volatile double debugSplitRatio = 0.5;
    private volatile int debugEffectStage = 8;
    private volatile int debugCityStage = 8;
    private volatile String debugWeather = "default";
    private volatile double debugFixedTimeSec = -1.0;
    private volatile Runnable approachSkipListener;
    private volatile boolean directCameraLock = false;
    private final Pane backdropPane = new Pane();
    private final Pane vignettePane = new Pane();
    private MeshView terrainView;
    private Box seaPlane;
    private TerrainGrid currentGrid;
    private WarMapLayout.MapProfile currentProfile = WarMapLayout.MapProfile.OTTOMAN_GRAND;
    private EraTheme currentTheme = EraTheme.OTTOMAN_GOLDEN;
    private String currentChapterId = "ch1";
    private String currentCapital = "Istanbul";
    private String activeFocusRegion;

    private final Map<String, RegionPin3D> pins = new LinkedHashMap<>();
    private final Map<String, Image> textureCache = new HashMap<>();
    private final Map<String, Image> bumpCache = new HashMap<>();
    private final Map<String, TriangleMesh> meshCache = new HashMap<>();
    private final Map<String, PhongMaterial> materialPool = new HashMap<>();
    private final List<Particle3D> particles = new ArrayList<>();
    private final List<Ship3D> ships = new ArrayList<>();
    private final PhongMaterial particleMaterial = new PhongMaterial(Color.web("#f3d98f", 0.62));
    private Group expeditionRegiment;
    private double[] arcStart;
    private double[] arcEnd;
    private final AnimationTimer animTimer;
    private double elapsedSec = 0;
    private double flashTimer = 0;
    private String flashedRegion;
    private boolean idleOrbit = true;
    private boolean atlasMode = false;
    private boolean renderingPaused = false;
    private boolean disposed = false;
    private String seasonOverride = null;
    private String fxSnowSeason;
    private final Map<Box, WarMapLayout.RegionCoord> fortRoofs = new HashMap<>();
    private GraphicsQuality quality = GraphicsQuality.HIGH;
    private Consumer<String> onRegionClicked;
    private final List<RegionPin3D> orderedPins = new ArrayList<>();
    private final double[] labelBoxBuf = new double[48 * 4];
    private boolean labelsDirty = true;
    private int labelThrottleTick = 0;
    private double lastProjYaw = Double.NaN, lastProjPitch = Double.NaN;
    private double lastProjPx = Double.NaN, lastProjPy = Double.NaN, lastProjPz = Double.NaN;
    private double lastProjDist = Double.NaN, lastProjW = Double.NaN, lastProjH = Double.NaN;
    private boolean lastPropsVisible = true;
    private PhongMaterial activeSeaMat;

    // Gerçek performans telemetrisi
    private long renderedFrames = 0;
    private long lastTerrainBuildNs = 0;
    private int lastMeshVertices = 0;
    private int lastMeshTriangles = 0;
    private final List<Double> frameDeltasMs = new ArrayList<>();
    private long perfWindowStartNs = 0;

    private double lastMouseX;
    private double lastMouseY;
    private Timeline cameraFlight;
    private volatile double rightOverlayWidth = 0.0;
    private volatile double rightOverlayHeight = 0.0;
    private double topOverlayHeight;
    private volatile double leftOverlayInset = 0.0;
    private volatile double bottomOverlayInset = -1.0; // -1 = auto (0.30 * H gameplay, 0.0 atlas)
    private volatile boolean declutterNonFocusLabels = false;
    private final double[] lastProjVp = new double[16];
    private boolean lastProjVpValid = false;

    public boolean isRenderingPaused() {
        return renderingPaused;
    }

    public void setLeftOverlayInset(double leftPx) {
        this.leftOverlayInset = Math.max(0.0, leftPx);
        this.labelsDirty = true;
    }

    public void setDeclutterNonFocusLabels(boolean declutter) {
        this.declutterNonFocusLabels = declutter;
        this.labelsDirty = true;
    }

    public void setGxFeatureMask(int mask) {
        if (glBackend instanceof com.vatan.graphics.LwjglOffscreenRenderer lwjgl) {
            lwjgl.setGxFeatureMask(mask);
        }
    }

    public void setRightOverlayInset(double width, double height) {
        if (rightOverlayWidth == width && rightOverlayHeight == height) return;
        this.rightOverlayWidth = Math.max(0.0, width);
        this.rightOverlayHeight = Math.max(0.0, height);
        this.labelsDirty = true;
    }

    public void setTopOverlayInset(double height) {
        topOverlayHeight = Math.max(0.0, height);
        labelsDirty = true;
    }

    public void setBottomOverlayInset(double bottomPx) {
        this.bottomOverlayInset = Math.max(0.0, bottomPx);
        this.labelsDirty = true;
    }

    public static double clampLabelYForBottomOverlay(double desiredY, double viewH, double bottomInset) {
        double maxSafeY = Math.max(62.0, viewH - Math.max(0.0, bottomInset) - 28.0);
        return Math.max(62.0, Math.min(maxSafeY, desiredY));
    }

    public static double coupledPitchForGlDistance(double dist, double userPitchDeg) {
        double clamped = Math.max(22.0, Math.min(112.0, dist));
        double targetBand = clamped < 45.0
                ? (-26.0 - ((clamped - 22.0) / 23.0) * 9.0)
                : (clamped > 55.0
                ? (-42.0 - ((clamped - 55.0) / 57.0) * 18.0)
                : -35.0);
        // Blend softly so manual drag pitch still responds while zoom naturally arcs along terrain
        return Math.max(-72.0, Math.min(-22.0, userPitchDeg * 0.45 + targetBand * 0.55));
    }

    public static double clampLabelXForRightOverlay(double desiredX, double labelW, double viewW,
                                                    double y, double rightInsetW, double rightInsetH) {
        double maxSafeX = (rightInsetW > 0 && y < rightInsetH)
                ? (viewW - rightInsetW - labelW - 12.0)
                : (viewW - labelW - 8.0);
        return Math.max(8.0, Math.min(Math.max(8.0, maxSafeX), desiredX));
    }

    public record PerformanceSnapshot(
            String chapterId,
            GraphicsQuality quality,
            long frames,
            double fps,
            double avgFrameMs,
            double p95FrameMs,
            double lastTerrainBuildMs,
            int meshVertices,
            int meshTriangles
    ) {}

    public WarMap3DView() {
        setStyle("-fx-background-color: #0f0c0a;");
        labelOverlay.setPickOnBounds(false);
        labelOverlay.setMouseTransparent(true);

        camera.setNearClip(10);
        camera.setFarClip(4500);
        camera.setFieldOfView(42);
        camera.getTransforms().addAll(camPivot, camYaw, camPitch, camDistance);

        keyLight.setTranslateX(-380);
        keyLight.setTranslateY(-560);
        keyLight.setTranslateZ(420);

        crisisLight.setTranslateX(260);
        crisisLight.setTranslateY(-240);
        crisisLight.setTranslateZ(-120);

        propGroup.setMouseTransparent(true);
        roadGroup.setMouseTransparent(true);
        worldRoot.getChildren().addAll(mapGroup, roadGroup, propGroup, fleetGroup, pinGroup, routeArcGroup, particleGroup, compassGroup,
                ambientLight, keyLight, crisisLight);

        subScene = new SubScene(worldRoot, 1180, 660, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.TRANSPARENT);
        subScene.setCamera(camera);
        subScene.widthProperty().bind(widthProperty());
        subScene.heightProperty().bind(heightProperty());

        backdropPane.setMouseTransparent(true);
        vignettePane.setMouseTransparent(true);
        vignettePane.setStyle("-fx-background-color: radial-gradient(center 50% 48%, radius 74%, rgba(0,0,0,0) 50%, rgba(6,5,4,0.62) 100%);");

        buildWarTableFrame();
        buildCompassRose();
        buildParticles();
        buildFleet();
        rebuildTerrain("ch1", WarMapLayout.MapProfile.OTTOMAN_GRAND, EraTheme.OTTOMAN_GOLDEN);

        getChildren().addAll(backdropPane, subScene, vignettePane, labelOverlay);
        widthProperty().addListener((obs, o, n) -> { if (glBackend != null) glBackend.resize((int) Math.round(n.doubleValue()), (int) Math.round(getHeight())); });
        heightProperty().addListener((obs, o, n) -> { if (glBackend != null) glBackend.resize((int) Math.round(getWidth()), (int) Math.round(n.doubleValue())); });
        installCameraControls();

        animTimer = new AnimationTimer() {
            private long lastNs = 0;
            private long lastTickNs = 0;

            @Override
            public void handle(long now) {
                if (disposed || renderingPaused) {
                    lastNs = now;
                    lastTickNs = now;
                    return;
                }
                if (glActive && glBackend != null && !glBackend.isInitialized()) {
                    String reason = glBackend.getInitFailureReason();
                    String msg = UiI18n.isEnglish()
                            ? "OpenGL stopped. Switched to JavaFX 3D compatibility mode."
                            : "OpenGL durdu. JavaFX 3D uyumluluk moduna geçildi.";
                    System.err.println("[VATAN-3D] " + msg + (reason == null || reason.isBlank() ? "" : " " + reason));
                    disableGlBackend(msg);
                    labelsDirty = true;
                }
                long minIntervalNs = 1_000_000_000L / Math.max(15, quality.getTargetFps());
                if (lastTickNs != 0 && (now - lastTickNs) < (long) (minIntervalNs * 0.85)) {
                    return;
                }
                if (lastNs == 0) {
                    lastNs = now;
                    lastTickNs = now;
                    perfWindowStartNs = now;
                    return;
                }
                double rawDtMs = (now - lastTickNs) / 1_000_000.0;
                double dt = Math.min(0.05, (now - lastNs) / 1_000_000_000.0);
                lastNs = now;
                lastTickNs = now;
                elapsedSec += dt;
                updateAnimations(dt);
                if (!pins.isEmpty() && labelOverlay.isVisible()) {
                    double curY = camYaw.getAngle(), curP = camPitch.getAngle();
                    double curPx = camPivot.getX(), curPy = camPivot.getY(), curPz = camPivot.getZ();
                    double curD = camDistance.getZ(), curW = getWidth(), curH = getHeight();
                    boolean camChanged = Math.abs(curY - lastProjYaw) > 0.04
                            || Math.abs(curP - lastProjPitch) > 0.04
                            || Math.abs(curPx - lastProjPx) > 0.25
                            || Math.abs(curPy - lastProjPy) > 0.25
                            || Math.abs(curPz - lastProjPz) > 0.25
                            || Math.abs(curD - lastProjDist) > 0.5
                            || Math.abs(curW - lastProjW) > 0.5
                            || Math.abs(curH - lastProjH) > 0.5;
                    boolean shouldProject = labelsDirty || camChanged || !lastProjVpValid;
                    if (shouldProject) {
                        updateFloatingLabels();
                        labelsDirty = false;
                        lastProjVpValid = true;
                        lastProjYaw = curY; lastProjPitch = curP;
                        lastProjPx = curPx; lastProjPy = curPy; lastProjPz = curPz;
                        lastProjDist = curD; lastProjW = curW; lastProjH = curH;
                    }
                }
                renderedFrames++;
                if (frameDeltasMs.size() < 600) {
                    frameDeltasMs.add(rawDtMs);
                }
            }
        };
        animTimer.start();
    }

    public GraphicsQuality getGraphicsQuality() {
        return quality;
    }

    public GraphicsSettings getGraphicsSettings() {
        return graphicsSettings;
    }

    public boolean isGlRendererActive() {
        return glActive && glBackend != null && glBackend.isInitialized();
    }

    public String getGlFallbackReason() {
        return glFallbackReason;
    }

    public void configureGraphics(GraphicsSettings settings) {
        if (settings == null) return;
        this.graphicsSettings = settings;
        setGraphicsQuality(settings.quality());
        RendererBackendType wanted = settings.rendererBackend();
        boolean preferGl = wanted == RendererBackendType.LWJGL_OPENGL
                || (wanted == RendererBackendType.AUTO && settings.quality() != GraphicsQuality.POTATO);
        if (preferGl) {
            ensureGlBackend();
        } else {
            disableGlBackend(UiI18n.isEnglish()
                    ? "JavaFX 3D compatibility mode is active."
                    : "JavaFX 3D uyumluluk modu etkin.");
        }
        if (glActive && glBackend != null) {
            glBackend.applySettings(settings);
        }
    }

    private void ensureGlBackend() {
        if (disposed) return;
        if (glActive && glBackend != null && glBackend.isInitialized()) return;
        if (glBackend == null) {
            LwjglOffscreenRenderer candidate = new LwjglOffscreenRenderer();
            int w = (int) Math.max(640, Math.round(getWidth() > 100 ? getWidth() : 1280));
            int h = (int) Math.max(400, Math.round(getHeight() > 100 ? getHeight() : 720));
            if (candidate.initialize(w, h, graphicsSettings)) {
                glBackend = candidate;
                glActive = true;
                glFallbackReason = "";
                javafx.scene.image.ImageView view = glBackend.getOutputView();
                if (!getChildren().contains(view)) {
                    int idx = getChildren().indexOf(subScene);
                    getChildren().add(Math.max(0, idx + 1), view);
                }
                view.setVisible(true);
                subScene.setVisible(false);
                glBackend.setPaused(renderingPaused);
                syncGlSceneState();
            } else {
                glFallbackReason = candidate.getInitFailureReason().isBlank()
                        ? (UiI18n.isEnglish() ? "OpenGL 3.3 could not start. Using JavaFX 3D."
                                             : "OpenGL 3.3 başlatılamadı. JavaFX 3D kullanılıyor.")
                        : candidate.getInitFailureReason();
                candidate.dispose();
                glActive = false;
                subScene.setVisible(true);
            }
        }
    }

    private void disableGlBackend(String reason) {
        boolean restoreMap = glActive && !disposed;
        this.glFallbackReason = reason == null ? "" : reason;
        if (glBackend != null) {
            javafx.scene.image.ImageView view = glBackend.getOutputView();
            getChildren().remove(view);
            glBackend.dispose();
            glBackend = null;
        }
        glActive = false;
        if (restoreMap) {
            // GL chapter changes detach the JavaFX terrain. Pins and routes stay current.
            double crisis = lastCrisisLevel;
            rebuildTerrain(currentChapterId, currentProfile, currentTheme);
            updateLighting(currentTheme, crisis);
            lastProjVpValid = false;
        }
        if (subScene != null) subScene.setVisible(true);
    }

    private void syncGlSceneState() {
        if (!glActive || glBackend == null) return;
        glBackend.setAtlasMode(atlasMode);
        String tex = DigitalTwinTerrainLoader.textureResourceFor(currentChapterId);
        glBackend.loadEra(currentChapterId, currentProfile, currentTheme, currentGrid, tex);
        glBackend.setRegionStates(lastRegionStates, activeFocusRegion);
        glBackend.setAtmosphere(lastCrisisLevel, seasonOverride, currentTimeOfDay);
        if (glBackend instanceof LwjglOffscreenRenderer lr) {
            lr.setDecisionState(lastWorldState);
            lr.setRenderDebugOptions(debugMode, debugSplitRatio, debugEffectStage, debugCityStage, debugWeather, debugFixedTimeSec);
            if (approachSkipListener != null) lr.setApproachSkipListener(approachSkipListener);
        }
        syncGlCamera();
    }

    private void applyDecisionState(WorldDecisionVisualState state) {
        lastWorldState = state;
        if (glActive && glBackend instanceof LwjglOffscreenRenderer lr) {
            lr.setDecisionState(state);
        }
    }

    /** Dev-only diagnostic toggles for Ref #1/#2/#3/#4 & deterministic comparison captures. */
    public void setRenderDebugOptions(String mode, double splitRatio, int effectStage, int cityStage,
                                      String weatherOverride, double fixedTimeSec) {
        this.debugMode = mode == null ? "final" : mode;
        this.debugSplitRatio = Math.max(0.0, Math.min(1.0, splitRatio));
        this.debugEffectStage = effectStage;
        this.debugCityStage = cityStage;
        this.debugWeather = weatherOverride == null ? "default" : weatherOverride;
        this.debugFixedTimeSec = fixedTimeSec;
        if (glActive && glBackend instanceof LwjglOffscreenRenderer lr) {
            lr.setRenderDebugOptions(debugMode, debugSplitRatio, debugEffectStage, debugCityStage, debugWeather, debugFixedTimeSec);
        } else {
            updateLighting(currentTheme, lastCrisisLevel);
        }
    }

    /** 6–9s skippable first-approach spline for Amasya (plays once per eventId; honors reduceMotion). */
    public boolean triggerApproachIfFirst(String eventId, String regionName, boolean reduceMotion) {
        if (glActive && glBackend instanceof LwjglOffscreenRenderer lr) {
            idleOrbit = false;
            if (cameraFlight != null) cameraFlight.stop();
            return lr.triggerApproachIfFirst(eventId, regionName, reduceMotion);
        }
        return false;
    }

    public void skipApproach() {
        if (glActive && glBackend instanceof LwjglOffscreenRenderer lr) {
            lr.skipApproach();
        }
    }

    public boolean isApproachActive() {
        return glActive && glBackend instanceof LwjglOffscreenRenderer lr && lr.isApproachActive();
    }

    public void setApproachSkipListener(Runnable onSkipped) {
        this.approachSkipListener = onSkipped;
        if (glBackend instanceof LwjglOffscreenRenderer lr) {
            lr.setApproachSkipListener(onSkipped);
        }
    }

    /** Zero-damping exact camera lock for deterministic RC1 vs RC2 & clay split-screen captures. */
    public void setCameraDirect(double pivotX, double pivotY, double pivotZ, double yawDeg, double pitchDeg, double dist) {
        idleOrbit = false;
        if (cameraFlight != null) cameraFlight.stop();
        directCameraLock = true;
        camPivot.setX(pivotX);
        camPivot.setY(pivotY);
        camPivot.setZ(pivotZ);
        camYaw.setAngle(yawDeg);
        camPitch.setAngle(pitchDeg);
        camDistance.setZ(dist);
        if (glActive && glBackend instanceof LwjglOffscreenRenderer lr) {
            float sx = EraWorldBuilder.MAP_W / (float) MAP_WIDTH;
            float sz = EraWorldBuilder.MAP_D / (float) MAP_DEPTH;
            float px = (float) pivotX * sx;
            float py = (float) (-pivotY * 0.14);
            float pz = (float) (-pivotZ * sz);
            float glDist = (float) Math.max(18.0, Math.min(115.0, Math.abs(dist) * 0.072));
            lr.setCameraDirect(px, Math.max(0f, py), pz, (float) yawDeg, (float) pitchDeg, glDist);
        }
        labelsDirty = true;
    }

    /** 0.0 = closest zoom, 1.0 = farthest map view (for distance-mixed ambient audio). */
    public double getCameraDistanceNormalized() {
        double d = Math.abs(camDistance.getZ());
        return Math.max(0.0, Math.min(1.0, (d - 320.0) / (1600.0 - 320.0)));
    }

    /** 0.0 = zoomed out high map, 1.0 = zoomed close to valley/river. */
    public double getCurrentCameraZoomNormalized() {
        return 1.0 - getCameraDistanceNormalized();
    }

    public String getActiveChapterId() {
        return currentChapterId;
    }

    private void syncGlCamera() {
        if (!glActive || glBackend == null) return;
        if (directCameraLock || isApproachActive()) return;
        // Map JavaFX camera coordinates (1080×810) into LWJGL world coordinates (140×88)
        float sx = EraWorldBuilder.MAP_W / (float) MAP_WIDTH;
        float sz = EraWorldBuilder.MAP_D / (float) MAP_DEPTH;
        float px = (float) camPivot.getX() * sx;
        float py = (float) (-camPivot.getY() * 0.14);
        float pz = (float) (-camPivot.getZ() * sz);
        float dist = (float) Math.max(22.0, Math.min(112.0, Math.abs(camDistance.getZ()) * 0.072));
        float pitch = (float) coupledPitchForGlDistance(dist, camPitch.getAngle());
        glBackend.setAtlasMode(atlasMode);
        glBackend.setCamera(px, Math.max(0f, py), pz, (float) camYaw.getAngle(), pitch, dist);
    }

    public void setTimeOfDay(float normalizedTimeOfDay) {
        this.currentTimeOfDay = Math.max(0f, Math.min(1f, normalizedTimeOfDay));
        if (glActive && glBackend != null) {
            glBackend.setAtmosphere(lastCrisisLevel, seasonOverride, this.currentTimeOfDay);
        }
    }

    public void setNeutralClayMode(boolean enabled) {
        if (glBackend instanceof com.vatan.graphics.LwjglOffscreenRenderer lwjgl) {
            lwjgl.setNeutralClayMode(enabled);
        }
    }

    public void setCameraDistanceMultiplier(double multiplier) {
        if (Double.isNaN(multiplier) || Double.isInfinite(multiplier) || multiplier <= 0.1 || Math.abs(multiplier - 1.0) < 0.001) {
            return;
        }
        if (cameraFlight != null) {
            cameraFlight.stop();
        }
        double clamped = Math.max(0.25, Math.min(2.6, multiplier));
        double curZ = camDistance.getZ();
        camDistance.setZ(Math.max(-2400.0, Math.min(-180.0, curZ * clamped)));
    }

    public java.util.Map<String, Object> getCaptureTelemetrySnapshot() {
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        RenderStats rs = getActiveRenderStats();
        ActiveGpuContextReport gpu = getActiveGpuContextReport();
        m.put("backendName", rs.backendName());
        m.put("quality", quality.name());
        m.put("renderScale", graphicsSettings.clampedRenderScale());
        m.put("fpsLimit", graphicsSettings.fpsLimit());
        m.put("vsync", graphicsSettings.vsync());
        m.put("actualRenderer", gpu.actualRenderer());
        m.put("gpuVendor", gpu.actualVendor());
        m.put("graphicsApi", gpu.graphicsApi());
        m.put("driverVersion", gpu.driverVersion());
        m.put("requestedGpu", gpu.requestedAdapterName());
        m.put("gpuPreference", gpu.requestedPreference());
        m.put("actualMatchesRequested", gpu.actualMatchesRequested());
        m.put("fallbackReason", gpu.fallbackReason());
        m.put("fps", round2(rs.fps()));
        m.put("low1Fps", round2(rs.onePercentLowFps()));
        m.put("avgMs", round2(rs.avgFrameMs()));
        m.put("p95Ms", round2(rs.p95FrameMs()));
        m.put("p99Ms", round2(rs.p99FrameMs()));
        m.put("drawCalls", rs.drawCalls());
        m.put("triangles", rs.triangles());
        m.put("culledChunks", rs.culledChunks());
        m.put("activeTrees", rs.activeTrees());
        m.put("activeParticles", rs.activeParticles());
        m.put("vramUsedMb", gpu.vramUsedMb());
        m.put("vramTotalMb", gpu.vramTotalMb());
        m.put("gpuUtilPct", gpu.gpuUtilPct());
        m.put("powerWatts", round2(gpu.powerWatts()));
        m.put("tempCelsius", gpu.tempCelsius());
        m.put("fxPivotX", round2(camPivot.getX()));
        m.put("fxPivotY", round2(camPivot.getY()));
        m.put("fxPivotZ", round2(camPivot.getZ()));
        m.put("fxYawDeg", round2(camYaw.getAngle()));
        m.put("fxPitchDeg", round2(camPitch.getAngle()));
        m.put("fxDistZ", round2(camDistance.getZ()));
        if (glBackend instanceof com.vatan.graphics.LwjglOffscreenRenderer lwjgl) {
            com.vatan.graphics.LwjglOffscreenRenderer.CameraPoseSnapshot cp = lwjgl.getCameraPoseSnapshot();
            java.util.Map<String, Object> glCam = new java.util.LinkedHashMap<>();
            glCam.put("pivotX", round2(cp.pivotX()));
            glCam.put("pivotY", round2(cp.pivotY()));
            glCam.put("pivotZ", round2(cp.pivotZ()));
            glCam.put("yawDeg", round2(cp.yawDeg()));
            glCam.put("pitchDeg", round2(cp.pitchDeg()));
            glCam.put("distance", round2(cp.distance()));
            glCam.put("eyeX", round2(cp.eyeX()));
            glCam.put("eyeY", round2(cp.eyeY()));
            glCam.put("eyeZ", round2(cp.eyeZ()));
            java.util.List<Double> vpList = new java.util.ArrayList<>(16);
            for (float v : cp.viewProjection()) vpList.add(Math.round(v * 10000.0) / 10000.0);
            glCam.put("viewProjection", vpList);
            glCam.put("seasonOverride", cp.seasonOverride() == null ? "" : cp.seasonOverride());
            glCam.put("timeOfDayNormalized", round2(cp.timeOfDayNormalized()));
            glCam.put("crisisLevel", round2(cp.crisisLevel()));
            glCam.put("neutralClayMode", cp.neutralClayMode());
            m.put("glCamera", glCam);
        }
        return m;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    public ActiveGpuContextReport getActiveGpuContextReport() {
        if (glActive && glBackend != null) {
            return glBackend.getGpuContextReport();
        }
        GpuDiscoveryService.GpuSelectionPlan plan = GpuDiscoveryService.selectTargetAdapter(
                GpuDiscoveryService.enumerateAdapters(), graphicsSettings.gpuPreference(), graphicsSettings.manualGpuId());
        String pipe = getPipelineName();
        return new ActiveGpuContextReport(
                "JavaFX-3D (" + pipe + ")",
                "JavaFX Prism",
                "Prism " + pipe + " (compatibility renderer)",
                "JavaFX Prism " + pipe,
                System.getProperty("java.version"),
                plan.targetAdapter().name(),
                graphicsSettings.gpuPreference().name(),
                false,
                glFallbackReason.isBlank()
                        ? UiI18n.t("JavaFX 3D uyumluluk modu aktif.", "JavaFX 3D compatibility mode is active.")
                        : glFallbackReason,
                -1, -1, -1, -1.0,
                "Prism D3D/ES2"
        );
    }

    public RenderStats getActiveRenderStats() {
        if (glActive && glBackend != null) {
            return glBackend.getRenderStats();
        }
        PerformanceSnapshot ps = snapshotPerf();
        return new RenderStats("JavaFX-3D", ps.frames(), ps.fps(), ps.p95FrameMs() > 0 ? 1000.0 / ps.p95FrameMs() : ps.fps(),
                ps.avgFrameMs(), ps.p95FrameMs(), ps.p95FrameMs(), ps.lastTerrainBuildMs(),
                1, ps.meshTriangles(), 0, quality.getFoliageTrees(), quality.getParticleCount(), 0, 0);
    }

    public com.vatan.graphics.LwjglOffscreenRenderer.FxPresentationStats getFxPresentationStats() {
        if (glActive && glBackend instanceof com.vatan.graphics.LwjglOffscreenRenderer lw) {
            return lw.getFxPresentationStats();
        }
        return com.vatan.graphics.LwjglOffscreenRenderer.FxPresentationStats.empty();
    }

    public void setGraphicsQuality(GraphicsQuality newQuality) {
        GraphicsQuality resolved = newQuality == null ? GraphicsQuality.HIGH : newQuality;
        if (this.quality == resolved) {
            return;
        }
        this.quality = resolved;
        this.graphicsSettings = GraphicsSettings.fromProfile(resolved, graphicsSettings.rendererBackend(),
                graphicsSettings.gpuPreference(), graphicsSettings.manualGpuId());
        applyQualityToSceneObjects();
        rebuildTerrain(currentChapterId, currentProfile, currentTheme);
        if (glActive && glBackend != null) {
            glBackend.applySettings(this.graphicsSettings);
        }
    }

    public void setRenderingPaused(boolean paused) {
        if (disposed || this.renderingPaused == paused) {
            return;
        }
        this.renderingPaused = paused;
        labelOverlay.setVisible(!paused);
        if (paused) {
            animTimer.stop();
        } else {
            resetPerfStats();
            animTimer.start();
        }
        if (glBackend != null) {
            glBackend.setPaused(paused);
        }
    }

    public void applySeasonHint(String historicalDate) {
        seasonOverride = MapSnow.season(historicalDate);
        updateLighting(currentTheme, lastCrisisLevel);
    }

    public void beginFrameTrial() {
        if (glActive && glBackend instanceof LwjglOffscreenRenderer lr) lr.beginFrameTrial();
    }

    public com.vatan.graphics.FrameTrial.Result endFrameTrial() {
        return glBackend instanceof LwjglOffscreenRenderer lr ? lr.endFrameTrial() : null;
    }

    public void resetPerfStats() {
        renderedFrames = 0;
        frameDeltasMs.clear();
        perfWindowStartNs = System.nanoTime();
        if (glBackend != null) {
            glBackend.resetStats();
        }
    }

    private PhongMaterial pooledMaterial(String key, Color diffuse, Color specular, double specPower) {
        return materialPool.computeIfAbsent(key, k -> {
            PhongMaterial m = new PhongMaterial(diffuse);
            if (specular != null) {
                m.setSpecularColor(specular);
                m.setSpecularPower(specPower);
            }
            return m;
        });
    }

    public String getPipelineName() {
        try {
            Class<?> gp = Class.forName("com.sun.prism.GraphicsPipeline");
            Object inst = gp.getMethod("getPipeline").invoke(null);
            if (inst != null) {
                String n = inst.getClass().getSimpleName();
                return n.replace("Pipeline", "");
            }
        } catch (Throwable ignored) { }
        return "FX";
    }

    public void panByKey(double dx, double dz) {
        idleOrbit = false;
        if (cameraFlight != null) cameraFlight.stop();
        double rad = Math.toRadians(camYaw.getAngle());
        double nextX = camPivot.getX() + (dx * Math.cos(rad) + dz * Math.sin(rad));
        double nextZ = camPivot.getZ() + (-dx * Math.sin(rad) + dz * Math.cos(rad));
        camPivot.setX(Math.max(-MAP_WIDTH * 0.55, Math.min(MAP_WIDTH * 0.55, nextX)));
        camPivot.setZ(Math.max(-MAP_DEPTH * 0.55, Math.min(MAP_DEPTH * 0.55, nextZ)));
    }

    public void zoomByKey(double delta) {
        double next = camDistance.getZ() + delta;
        camDistance.setZ(Math.max(-1600, Math.min(-320, next)));
    }

    public PerformanceSnapshot snapshotPerf() {
        double elapsedMs = Math.max(1.0, (System.nanoTime() - perfWindowStartNs) / 1_000_000.0);
        double fps = renderedFrames / (elapsedMs / 1000.0);
        double avg = 0.0;
        double p95 = 0.0;
        if (!frameDeltasMs.isEmpty()) {
            List<Double> sorted = new ArrayList<>(frameDeltasMs);
            sorted.sort(Double::compareTo);
            double sum = 0.0;
            for (double v : sorted) sum += v;
            avg = sum / sorted.size();
            p95 = sorted.get(Math.min(sorted.size() - 1, (int) Math.floor(sorted.size() * 0.95)));
        }
        return new PerformanceSnapshot(
                currentChapterId, quality, renderedFrames, fps, avg, p95,
                lastTerrainBuildNs / 1_000_000.0, lastMeshVertices, lastMeshTriangles
        );
    }

    private void applyQualityToSceneObjects() {
        int activeParticles = Math.min(particles.size(), quality.getParticleCount());
        for (int i = 0; i < particles.size(); i++) {
            particles.get(i).node.setVisible(i < activeParticles);
        }
        particleGroup.setVisible(activeParticles > 0);
        fleetGroup.setVisible(quality.isShowFleet() && currentProfile == WarMapLayout.MapProfile.OTTOMAN_GRAND);
        boolean showProps = quality != GraphicsQuality.LOW && quality != GraphicsQuality.POTATO && camDistance.getZ() > -1180;
        propGroup.setVisible(showProps);
        lastPropsVisible = showProps;
        roadGroup.setVisible(quality != GraphicsQuality.LOW && quality != GraphicsQuality.POTATO);
    }

    public void setOnRegionClicked(Consumer<String> handler) {
        this.onRegionClicked = handler;
    }

    public void setIdleOrbit(boolean idleOrbit) {
        this.idleOrbit = idleOrbit;
    }

    public void dispose() {
        disposed = true;
        animTimer.stop();
        disableGlBackend("Disposed");
        if (cameraFlight != null) {
            cameraFlight.stop();
            cameraFlight = null;
        }
        subScene.widthProperty().unbind();
        subScene.heightProperty().unbind();
        if (terrainView != null) {
            terrainView.setMaterial(null);
            terrainView.setMesh(null);
            terrainView = null;
        }
        if (seaPlane != null) {
            seaPlane.setMaterial(null);
            seaPlane = null;
        }
        currentGrid = null;
        onRegionClicked = null;
        expeditionRegiment = null;
        textureCache.clear();
        bumpCache.clear();
        meshCache.clear();
        materialPool.clear();
        fortRoofs.clear();
        pins.clear();
        orderedPins.clear();
        particles.clear();
        ships.clear();
        activeSeaMat = null;
        pinGroup.getChildren().clear();
        propGroup.getChildren().clear();
        roadGroup.getChildren().clear();
        labelOverlay.getChildren().clear();
        routeArcGroup.getChildren().clear();
        fleetGroup.getChildren().clear();
        particleGroup.getChildren().clear();
        compassRing.getChildren().clear();
        compassGroup.getChildren().clear();
        mapGroup.getChildren().clear();
    }

    public void resetSessionState() {
        if (glBackend != null) {
            glBackend.resetSessionState();
        }
    }

    public void loadAtlasEra(String chapterId) {
        seasonOverride = null;
        directCameraLock = false;
        this.atlasMode = true;
        applyDecisionState(WorldDecisionVisualState.EMPTY);
        EraTheme theme = EraTheme.forChapter(chapterId);
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(chapterId);
        rebuildTerrain(chapterId, profile, theme);
        currentCapital = WarMapLayout.primaryHqFor(chapterId);
        String atlasFocus = switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch4" -> "Erzurum";
            case "ch5" -> "Hakkari";
            default -> "Istanbul";
        };
        activeFocusRegion = null;
        Map<String, HudSnapshot.RegionSnapshot> atlasRegions = new LinkedHashMap<>();
        for (HistoricalGazetteer.GeoPlace p : HistoricalGazetteer.placesFor(profile).values()) {
            int score = p.capital() ? 24 : (WarMapLayout.isChapterHq(chapterId, p.key()) ? 20 : 18);
            atlasRegions.put(p.key(), new HudSnapshot.RegionSnapshot(p.key(), score, 25));
        }
        updatePins(atlasRegions, atlasFocus);
        routeArcGroup.getChildren().clear();
        updateLighting(theme, 0.15);
        idleOrbit = false;
        resetCamera();
    }

    public void flashRegion(String regionName) {
        this.flashedRegion = regionName;
        this.flashTimer = 1.6;
    }

    public void previewChapter(String chapterId, EraTheme theme) {
        seasonOverride = null;
        this.atlasMode = false;
        applyDecisionState(WorldDecisionVisualState.EMPTY);
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(chapterId);
        if (!chapterId.equalsIgnoreCase(currentChapterId) || profile != currentProfile || theme != currentTheme) {
            rebuildTerrain(chapterId, profile, theme);
        }
        currentCapital = WarMapLayout.primaryHqFor(chapterId);
        updateLighting(theme, 0.2);
        flyToRegion(currentCapital, -680, -44);
    }

    private double defaultChapterFocusFxDist(String chapterId) {
        String ch = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        // GL dist = abs(fxDist) * 0.072 -> ch1/2 ~64, ch3 ~66, ch4 ~60, ch5 ~56
        return switch (ch) {
            case "ch3" -> -915;
            case "ch4" -> -835;
            case "ch5" -> -775;
            default -> -890;
        };
    }

    private double defaultChapterFocusPitch(String chapterId) {
        String ch = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        return switch (ch) {
            case "ch4" -> -37;
            case "ch5" -> -34;
            default -> -38;
        };
    }

    public void applySnapshot(HudSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        this.atlasMode = false;
        applyDecisionState(WorldDecisionVisualState.fromHud(snapshot));
        if (!snapshot.chapterId().equalsIgnoreCase(currentChapterId)
                || snapshot.mapProfile() != currentProfile
                || snapshot.theme() != currentTheme) {
            seasonOverride = null;
            rebuildTerrain(snapshot.chapterId(), snapshot.mapProfile(), snapshot.theme());
        }
        currentCapital = WarMapLayout.primaryHqFor(snapshot.chapterId());
        updateLighting(snapshot.theme(), snapshot.crisisLevel());
        updatePins(snapshot.regions(), snapshot.focusRegion());
        rebuildCampaignArc(currentCapital, snapshot.focusRegion());
        if (snapshot.focusRegion() == null || snapshot.focusRegion().isBlank()) {
            activeFocusRegion = null;
        } else if (!snapshot.focusRegion().equals(activeFocusRegion)) {
            activeFocusRegion = snapshot.focusRegion();
            flyToRegion(snapshot.focusRegion(),
                    defaultChapterFocusFxDist(snapshot.chapterId()),
                    defaultChapterFocusPitch(snapshot.chapterId()));
        }
    }

    public void resetCamera() {
        directCameraLock = false;
        if (cameraFlight != null) {
            cameraFlight.stop();
        }
        double targetZ = currentProfile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? 0 : 100;
        Interpolator ease = Interpolator.SPLINE(0.22, 0.10, 0.25, 1.0);
        cameraFlight = new Timeline(new KeyFrame(Duration.millis(760),
                new KeyValue(camPivot.xProperty(), 0, ease),
                new KeyValue(camPivot.yProperty(), -12, ease),
                new KeyValue(camPivot.zProperty(), targetZ, ease),
                new KeyValue(camYaw.angleProperty(), 0, ease),
                new KeyValue(camPitch.angleProperty(), -42, ease),
                new KeyValue(camDistance.zProperty(), -920, ease)
        ));
        cameraFlight.play();
    }

    public void playChapterIntroSwoop(String focusRegion) {
        idleOrbit = false;
        directCameraLock = false;
        if (cameraFlight != null) {
            cameraFlight.stop();
        }
        String target = (focusRegion == null || focusRegion.isBlank()) ? currentCapital : focusRegion;
        WarMapLayout.RegionCoord coord = WarMapLayout.coordFor(currentProfile, target);
        double maxH = currentMaxHeight();
        double wx = coord == null ? 0 : coord.nx() * (MAP_WIDTH * 0.5);
        double wz = coord == null ? 0 : -coord.nz() * (MAP_DEPTH * 0.5);
        double wy = (coord == null || currentGrid == null) ? -12 : -currentGrid.sampleHeightNormalized(coord.nx(), coord.nz()) * maxH * 0.65;
        double yawHint = coord == null ? 0 : -coord.nx() * 11.0;

        camPivot.setX(wx * 0.25);
        camPivot.setY(-18);
        camPivot.setZ(wz * 0.25 + 65);
        camYaw.setAngle(yawHint - 14);
        camPitch.setAngle(-46);
        camDistance.setZ(-1080);

        Interpolator ease = Interpolator.SPLINE(0.18, 0.08, 0.22, 1.0);
        cameraFlight = new Timeline(new KeyFrame(Duration.millis(1450),
                new KeyValue(camPivot.xProperty(), wx, ease),
                new KeyValue(camPivot.yProperty(), wy, ease),
                new KeyValue(camPivot.zProperty(), wz, ease),
                new KeyValue(camYaw.angleProperty(), yawHint, ease),
                new KeyValue(camPitch.angleProperty(), defaultChapterFocusPitch(currentChapterId), ease),
                new KeyValue(camDistance.zProperty(), defaultChapterFocusFxDist(currentChapterId), ease)
        ));
        cameraFlight.play();
    }

    public void flyToActiveFocus() {
        if (activeFocusRegion != null) {
            flyToRegion(activeFocusRegion, -620, -42);
        } else {
            flyToRegion(currentCapital, -640, -42);
        }
    }

    public void flyToRegion(String regionName, double targetDist, double targetPitch) {
        directCameraLock = false;
        WarMapLayout.RegionCoord coord = WarMapLayout.coordFor(currentProfile, regionName);
        if (coord == null || currentGrid == null) {
            return;
        }
        double maxH = currentMaxHeight();
        double wx = coord.nx() * (MAP_WIDTH * 0.5);
        double wz = -coord.nz() * (MAP_DEPTH * 0.5);
        double wy = -currentGrid.sampleHeightNormalized(coord.nx(), coord.nz()) * maxH * 0.65;
        double yawHint = -coord.nx() * 11.0;

        if (cameraFlight != null) {
            cameraFlight.stop();
        }
        Interpolator ease = Interpolator.SPLINE(0.22, 0.10, 0.25, 1.0);
        cameraFlight = new Timeline(new KeyFrame(Duration.millis(900),
                new KeyValue(camPivot.xProperty(), wx, ease),
                new KeyValue(camPivot.yProperty(), wy, ease),
                new KeyValue(camPivot.zProperty(), wz, ease),
                new KeyValue(camYaw.angleProperty(), yawHint, ease),
                new KeyValue(camPitch.angleProperty(), targetPitch, ease),
                new KeyValue(camDistance.zProperty(), targetDist, ease)
        ));
        cameraFlight.play();
    }

    private double currentMaxHeight() {
        return currentProfile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? MAX_HEIGHT_HAKKARI : MAX_HEIGHT_OTTOMAN;
    }

    private void rebuildTerrain(String chapterId, WarMapLayout.MapProfile profile, EraTheme theme) {
        long t0 = System.nanoTime();
        currentChapterId = chapterId;
        currentProfile = profile;
        currentTheme = theme;
        mapGroup.getChildren().removeIf(n -> n == terrainView || n == seaPlane);

        currentGrid = TerrainMeshBuilder.loadDigitalTwinOrFallback(profile);
        if (!glActive) {
            String meshKey = profile.name() + ":" + quality.name();
            TriangleMesh mesh = meshCache.computeIfAbsent(meshKey, k -> {
                TerrainGrid renderGrid = TerrainMeshBuilder.downsample(currentGrid, quality.getTerrainStride());
                return TerrainMeshBuilder.toTriangleMesh(renderGrid, MAP_WIDTH, MAP_DEPTH, currentMaxHeight());
            });
            lastMeshVertices = mesh.getPoints().size() / 3;
            lastMeshTriangles = mesh.getFaces().size() / 6;

            PhongMaterial mat = new PhongMaterial();
            Image bakedTex = loadBakedTexture(chapterId);
            if (bakedTex != null) {
                mat.setDiffuseMap(bakedTex);
            } else {
                String texKey = "fallback:" + chapterId + ":" + theme.name();
                Image fallbackTex = textureCache.computeIfAbsent(texKey,
                        k -> TerrainMeshBuilder.buildReliefTexture(currentGrid, theme, 512, 384));
                mat.setDiffuseMap(fallbackTex);
            }
            if (quality != GraphicsQuality.LOW) {
                Image bump = bumpCache.computeIfAbsent(profile.name(),
                        k -> TerrainMeshBuilder.buildBumpMap(currentGrid, 256, 192,
                                profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? 14.0 : 9.0));
                mat.setBumpMap(bump);
            }
            mat.setSpecularColor(Color.rgb(48, 40, 30, 0.24));
            mat.setSpecularPower(118);

            terrainView = new MeshView(mesh);
            terrainView.setMaterial(mat);
            terrainView.setDrawMode(DrawMode.FILL);
            terrainView.setCullFace(CullFace.NONE);

            Color seaBase = Color.web(theme.getSeaHex()).interpolate(Color.web("#0b2230"), 0.58);
            PhongMaterial seaMat = new PhongMaterial(Color.color(seaBase.getRed(), seaBase.getGreen(), seaBase.getBlue(),
                    profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? 0.0 : 0.72));
            seaMat.setSpecularColor(Color.web(theme.getHighlightHex(), 0.28));
            seaMat.setSpecularPower(72);
            activeSeaMat = seaMat;
            seaPlane = new Box(MAP_WIDTH - 4, 2.5, MAP_DEPTH - 4);
            seaPlane.setMaterial(seaMat);
            seaPlane.setTranslateY(1.2);
            seaPlane.setVisible(profile != WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);

            mapGroup.getChildren().addAll(terrainView, seaPlane);
            rebuildEnvironmentalProps(profile);
            rebuildHistoricalRoads(chapterId, profile);
        }
        labelsDirty = true;
        applyQualityToSceneObjects();
        updateAtmosphereBackdrop(theme);
        updateLighting(theme, 0.2);
        lastTerrainBuildNs = System.nanoTime() - t0;
        syncGlSceneState();
    }

    private void rebuildEnvironmentalProps(WarMapLayout.MapProfile profile) {
        propGroup.getChildren().clear();
        if (glActive || currentGrid == null || quality == GraphicsQuality.LOW || quality == GraphicsQuality.POTATO) return;
        int maxTrees = quality == GraphicsQuality.HIGH ? 75 : 32;
        String cacheKey = "trees:" + profile.name() + ":" + quality.name();
        TriangleMesh treeMesh = meshCache.computeIfAbsent(cacheKey, k -> {
            List<double[]> cityAvoid = new ArrayList<>();
            for (WarMapLayout.RegionCoord rc : WarMapLayout.coordsFor(profile).values()) {
                cityAvoid.add(new double[]{rc.nx(), rc.nz()});
            }
            Random rnd = new Random(profile.name().hashCode() ^ 0x51A7L);
            double maxH = currentMaxHeight();
            TriangleMesh mesh = new TriangleMesh();
            float[] pts = new float[maxTrees * 5 * 3];
            // Store both snow masks as UVs. Only the material changes when an event changes date.
            float[] uvs = new float[(maxTrees + 1) * 2];
            uvs[0] = uvs[1] = 0.25f;
            boolean regional = profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS;
            int[] faces = new int[maxTrees * 4 * 6];
            int pIdx = 0;
            int fIdx = 0;
            int placed = 0;
            for (int attempt = 0; attempt < 520 && placed < maxTrees; attempt++) {
                double nx = (rnd.nextDouble() - 0.5) * 1.72;
                double nz = (rnd.nextDouble() - 0.5) * 1.66;
                double h = currentGrid.sampleHeightNormalized(nx, nz);
                if (h < 0.14 || h > 0.58) continue;
                boolean tooClose = false;
                for (double[] c : cityAvoid) {
                    double dx = nx - c[0];
                    double dz = nz - c[1];
                    if (dx * dx + dz * dz < 0.011) { tooClose = true; break; }
                }
                if (tooClose) continue;
                float wx = (float) (nx * (MAP_WIDTH * 0.5));
                float wz = (float) (-nz * (MAP_DEPTH * 0.5));
                float ty = (float) (-Math.pow(Math.max(0.0, h), 0.90) * maxH);
                float r = (float) (3.2 + rnd.nextDouble() * 1.8);
                float th = (float) (8.5 + rnd.nextDouble() * 5.0);
                int vBase = placed * 5;
                int tip = placed + 1;
                uvs[2 * tip] = (float) (0.25 + 0.5 * MapSnow.coverage(nx, nz, h, regional, false));
                uvs[2 * tip + 1] = (float) (0.25 + 0.5 * MapSnow.coverage(nx, nz, h, regional, true));
                // Apex + 4 taban köşesi (tek çizim çağrısında tüm orman!)
                pts[pIdx++] = wx; pts[pIdx++] = ty - th; pts[pIdx++] = wz;
                pts[pIdx++] = wx - r; pts[pIdx++] = ty + 0.4f; pts[pIdx++] = wz - r;
                pts[pIdx++] = wx + r; pts[pIdx++] = ty + 0.4f; pts[pIdx++] = wz - r;
                pts[pIdx++] = wx + r; pts[pIdx++] = ty + 0.4f; pts[pIdx++] = wz + r;
                pts[pIdx++] = wx - r; pts[pIdx++] = ty + 0.4f; pts[pIdx++] = wz + r;
                int a = vBase;
                int b1 = vBase + 1, b2 = vBase + 2, b3 = vBase + 3, b4 = vBase + 4;
                int[][] tris = {{a, b1, b2}, {a, b2, b3}, {a, b3, b4}, {a, b4, b1}};
                for (int[] tri : tris) {
                    faces[fIdx++] = tri[0]; faces[fIdx++] = tip;
                    faces[fIdx++] = tri[1]; faces[fIdx++] = 0;
                    faces[fIdx++] = tri[2]; faces[fIdx++] = 0;
                }
                placed++;
            }
            if (placed == 0) return null;
            mesh.getPoints().addAll(java.util.Arrays.copyOf(pts, placed * 5 * 3));
            mesh.getTexCoords().addAll(uvs);
            mesh.getFaces().addAll(java.util.Arrays.copyOf(faces, placed * 4 * 6));
            return mesh;
        });
        if (treeMesh == null) return;
        MeshView mv = new MeshView(treeMesh);
        mv.setMaterial(treeMaterial());
        mv.setCullFace(CullFace.NONE);
        propGroup.getChildren().add(mv);
    }

    private PhongMaterial treeMaterial() {
        Color pine = Color.web("#1f3d26");
        if (fxSnowSeason == null) return pooledMaterial("treeBatchPine", pine, null, 0);
        PhongMaterial mat = pooledMaterial("trees:" + fxSnowSeason, Color.WHITE, null, 0);
        if (mat.getDiffuseMap() == null) {
            boolean high = "HIGHLANDS".equals(fxSnowSeason);
            Color snow = Color.web("#bdcfd4");
            WritableImage palette = new WritableImage(2, 2);
            var pixels = palette.getPixelWriter();
            pixels.setColor(0, 0, pine);
            pixels.setColor(1, 0, high ? pine : snow);
            pixels.setColor(0, 1, high ? snow : pine);
            pixels.setColor(1, 1, snow);
            mat.setDiffuseMap(palette);
        }
        return mat;
    }

    private void updateFortRoof(Box roof, WarMapLayout.RegionCoord coord) {
        boolean snowy = fxSnowSeason != null && MapSnow.coverage(coord.nx(), coord.nz(),
                currentGrid.sampleHeightNormalized(coord.nx(), coord.nz()), false,
                "HIGHLANDS".equals(fxSnowSeason)) > 0.5;
        roof.setMaterial(snowy ? pooledMaterial("fortSnowCap", Color.web("#d9e3eb"), null, 0)
                : pooledMaterial("fortSlate", Color.web("#3a322a"), null, 0));
    }

    private void rebuildHistoricalRoads(String chapterId, WarMapLayout.MapProfile profile) {
        roadGroup.getChildren().clear();
        if (glActive || currentGrid == null || quality == GraphicsQuality.LOW || quality == GraphicsQuality.POTATO) return;
        boolean railEra = "ch2".equalsIgnoreCase(chapterId) || "ch3".equalsIgnoreCase(chapterId) || "ch4".equalsIgnoreCase(chapterId);
        // Tarihsel doğruluk: Ankara–Erzurum–Kars demiryolu 1939'da ulaştığından Ch2-Ch4'te doğu hattı taş/ikmal yoludur.
        String[][] railPairs = profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS
                ? new String[0][]
                : (railEra ? new String[][]{
                        {"Istanbul", "Edirne"}, {"Edirne", "Selanik"}, {"Istanbul", "Ankara"},
                        {"Ankara", "Konya"}, {"Konya", "Suriye"}
                } : new String[0][]);
        String[][] stonePairs = profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS
                ? new String[][]{
                        {"Hakkari", "Yuksekova"}, {"Hakkari", "Cukurca"}, {"Yuksekova", "Ikiyaka"},
                        {"Hakkari", "Kato"}, {"Ikiyaka", "Balkaya"}
                }
                : (railEra ? new String[][]{
                        {"Ankara", "Amasya"}, {"Amasya", "Erzurum"}, {"Erzurum", "Kars"}, {"Istanbul", "Manisa"}
                } : new String[][]{
                        {"Istanbul", "Edirne"}, {"Edirne", "Selanik"}, {"Istanbul", "Ankara"},
                        {"Ankara", "Amasya"}, {"Amasya", "Erzurum"}, {"Erzurum", "Kars"},
                        {"Ankara", "Konya"}, {"Konya", "Suriye"}, {"Istanbul", "Manisa"}
                });
        addBatchedRoadLayer("roadsStone:" + profile.name() + ":" + railEra, profile, stonePairs, false);
        if (railPairs.length > 0) {
            addBatchedRoadLayer("roadsRail:" + profile.name() + ":" + railEra, profile, railPairs, true);
        }
    }

    private void addBatchedRoadLayer(String cacheKey, WarMapLayout.MapProfile profile, String[][] pairs, boolean railLayer) {
        if (pairs == null || pairs.length == 0) return;
        TriangleMesh roadMesh = meshCache.computeIfAbsent(cacheKey, k -> {
            int segs = 10;
            int maxQuads = pairs.length * segs;
            float[] pts = new float[maxQuads * 4 * 3];
            float[] uvs = new float[]{0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f};
            int[] faces = new int[maxQuads * 2 * 6];
            double maxH = currentMaxHeight();
            double halfW = railLayer ? 0.95 : 1.25;
            int pIdx = 0, fIdx = 0, count = 0;
            for (String[] pair : pairs) {
                WarMapLayout.RegionCoord a = WarMapLayout.coordFor(profile, pair[0]);
                WarMapLayout.RegionCoord b = WarMapLayout.coordFor(profile, pair[1]);
                if (a == null || b == null) continue;
                for (int i = 0; i < segs; i++) {
                    double t0 = i / (double) segs;
                    double t1 = t0 + 0.078;
                    double nx0 = a.nx() + (b.nx() - a.nx()) * t0;
                    double nz0 = a.nz() + (b.nz() - a.nz()) * t0;
                    double nx1 = a.nx() + (b.nx() - a.nx()) * t1;
                    double nz1 = a.nz() + (b.nz() - a.nz()) * t1;
                    double mh = currentGrid.sampleHeightNormalized((nx0 + nx1) * 0.5, (nz0 + nz1) * 0.5);
                    if (mh < 0.05 && profile != WarMapLayout.MapProfile.HAKKARI_MOUNTAINS) continue;
                    double y0 = -Math.pow(Math.max(0.0, currentGrid.sampleHeightNormalized(nx0, nz0)), 0.90) * maxH - 1.5;
                    double y1 = -Math.pow(Math.max(0.0, currentGrid.sampleHeightNormalized(nx1, nz1)), 0.90) * maxH - 1.5;
                    double x0 = nx0 * (MAP_WIDTH * 0.5), z0 = -nz0 * (MAP_DEPTH * 0.5);
                    double x1 = nx1 * (MAP_WIDTH * 0.5), z1 = -nz1 * (MAP_DEPTH * 0.5);
                    double dx = x1 - x0, dz = z1 - z0;
                    double len = Math.max(0.001, Math.hypot(dx, dz));
                    double px = -dz / len * halfW, pz = dx / len * halfW;
                    int vb = count * 4;
                    pts[pIdx++] = (float) (x0 - px); pts[pIdx++] = (float) y0; pts[pIdx++] = (float) (z0 - pz);
                    pts[pIdx++] = (float) (x0 + px); pts[pIdx++] = (float) y0; pts[pIdx++] = (float) (z0 + pz);
                    pts[pIdx++] = (float) (x1 + px); pts[pIdx++] = (float) y1; pts[pIdx++] = (float) (z1 + pz);
                    pts[pIdx++] = (float) (x1 - px); pts[pIdx++] = (float) y1; pts[pIdx++] = (float) (z1 - pz);
                    faces[fIdx++] = vb; faces[fIdx++] = 0; faces[fIdx++] = vb + 1; faces[fIdx++] = 1; faces[fIdx++] = vb + 2; faces[fIdx++] = 2;
                    faces[fIdx++] = vb; faces[fIdx++] = 0; faces[fIdx++] = vb + 2; faces[fIdx++] = 2; faces[fIdx++] = vb + 3; faces[fIdx++] = 3;
                    count++;
                }
            }
            if (count == 0) return null;
            TriangleMesh mesh = new TriangleMesh();
            mesh.getPoints().addAll(java.util.Arrays.copyOf(pts, count * 4 * 3));
            mesh.getTexCoords().addAll(uvs);
            mesh.getFaces().addAll(java.util.Arrays.copyOf(faces, count * 2 * 6));
            return mesh;
        });
        if (roadMesh == null) return;
        PhongMaterial roadMat = pooledMaterial(railLayer ? "roadRail" : "roadStone",
                railLayer ? Color.web("#6b5c49", 0.78) : Color.web("#b59867", 0.68), null, 0);
        MeshView mv = new MeshView(roadMesh);
        mv.setMaterial(roadMat);
        mv.setCullFace(CullFace.NONE);
        roadGroup.getChildren().add(mv);
    }

    private void updateAtmosphereBackdrop(EraTheme theme) {
        String bg = theme.getBackgroundHex();
        String horizon = switch (theme) {
            case OTTOMAN_GOLDEN -> "#3a291a";
            case YILDIZ_PALACE -> "#1c2c42";
            case ENVER_WAR -> "#3e1d19";
            case INDEPENDENCE_EAST -> "#1f3448";
            case HAKKARI_NIGHT -> "#172d28";
        };
        backdropPane.setStyle("-fx-background-color: "
                + "radial-gradient(center 50% 42%, radius 68%, " + horizon + " 0%, " + bg + " 66%, #060504 100%);");
        if (subScene != null) {
            subScene.setFill(Color.TRANSPARENT);
        }
    }

    private Image loadBakedTexture(String chapterId) {
        String key = (chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT));
        if (textureCache.containsKey(key)) {
            return textureCache.get(key);
        }
        String path = DigitalTwinTerrainLoader.textureResourceFor(key);
        try (InputStream in = getClass().getResourceAsStream(path)) {
            Image img = in == null ? null : new Image(in);
            textureCache.put(key, img);
            return img;
        } catch (Exception e) {
            return null;
        }
    }

    private void buildWarTableFrame() {
        // Kaba parlak sarı çerçeve yerine sade obsidyen/koyu ceviz kaide ve mat antik bronz ince şerit
        PhongMaterial walnut = new PhongMaterial(Color.web("#18120e"));
        walnut.setSpecularColor(Color.web("#2f231a"));
        walnut.setSpecularPower(22);
        PhongMaterial antiqueBronze = new PhongMaterial(Color.web("#5a4526"));
        antiqueBronze.setSpecularColor(Color.web("#9e8049"));
        antiqueBronze.setSpecularPower(35);

        double thick = 26;
        double h = 34;
        Box north = new Box(MAP_WIDTH + thick * 2, h, thick);
        north.setTranslateZ(MAP_DEPTH * 0.5 + thick * 0.5);
        north.setTranslateY(17);
        north.setMaterial(walnut);

        Box south = new Box(MAP_WIDTH + thick * 2, h, thick);
        south.setTranslateZ(-(MAP_DEPTH * 0.5 + thick * 0.5));
        south.setTranslateY(17);
        south.setMaterial(walnut);

        Box west = new Box(thick, h, MAP_DEPTH);
        west.setTranslateX(-(MAP_WIDTH * 0.5 + thick * 0.5));
        west.setTranslateY(17);
        west.setMaterial(walnut);

        Box east = new Box(thick, h, MAP_DEPTH);
        east.setTranslateX(MAP_WIDTH * 0.5 + thick * 0.5);
        east.setTranslateY(17);
        east.setMaterial(walnut);

        Box inlayN = new Box(MAP_WIDTH + 4, 1.4, 2.2);
        inlayN.setTranslateZ(MAP_DEPTH * 0.5 + 1.0);
        inlayN.setTranslateY(0.2);
        inlayN.setMaterial(antiqueBronze);
        Box inlayS = new Box(MAP_WIDTH + 4, 1.4, 2.2);
        inlayS.setTranslateZ(-(MAP_DEPTH * 0.5 + 1.0));
        inlayS.setTranslateY(0.2);
        inlayS.setMaterial(antiqueBronze);
        Box inlayW = new Box(2.2, 1.4, MAP_DEPTH + 4);
        inlayW.setTranslateX(-(MAP_WIDTH * 0.5 + 1.0));
        inlayW.setTranslateY(0.2);
        inlayW.setMaterial(antiqueBronze);
        Box inlayE = new Box(2.2, 1.4, MAP_DEPTH + 4);
        inlayE.setTranslateX(MAP_WIDTH * 0.5 + 1.0);
        inlayE.setTranslateY(0.2);
        inlayE.setMaterial(antiqueBronze);

        Box tableBase = new Box(MAP_WIDTH + thick * 2 + 18, 18, MAP_DEPTH + thick * 2 + 18);
        tableBase.setMaterial(new PhongMaterial(Color.web("#0b0806")));
        tableBase.setTranslateY(36);

        mapGroup.getChildren().addAll(north, south, west, east, inlayN, inlayS, inlayW, inlayE, tableBase);
    }

    private void buildCompassRose() {
        PhongMaterial brass = new PhongMaterial(Color.web("#d4a843"));
        brass.setSpecularColor(Color.web("#fff3c4"));
        Cylinder ring = new Cylinder(34, 4);
        ring.setMaterial(brass);
        Cylinder outerNotch = new Cylinder(36, 1.5);
        outerNotch.setMaterial(new PhongMaterial(Color.web("#7a5c28")));
        outerNotch.setTranslateY(2);
        compassRing.getChildren().addAll(ring, outerNotch);

        // Kuzey (+Z) sabit kırmızı ibre ve belirgin ok başı
        compassRing.setRotationAxis(Rotate.Y_AXIS);
        Box nsNeedle = new Box(5, 6, 78);
        nsNeedle.setMaterial(pooledMaterial("compassRed", Color.web("#c83e37"), null, 0));
        Box northCapL = new Box(12, 6, 5);
        northCapL.setMaterial(pooledMaterial("compassNorth", Color.web("#ef4444"), null, 0));
        northCapL.setTranslateX(-4);
        northCapL.setTranslateZ(35);
        northCapL.setRotate(40);
        Box northCapR = new Box(12, 6, 5);
        northCapR.setMaterial(pooledMaterial("compassNorth", Color.web("#ef4444"), null, 0));
        northCapR.setTranslateX(4);
        northCapR.setTranslateZ(35);
        northCapR.setRotate(-40);
        Box ewNeedle = new Box(78, 5, 5);
        ewNeedle.setMaterial(brass);
        Sphere center = new Sphere(7.5);
        center.setMaterial(pooledMaterial("compassCenter", Color.web("#f7e3a1"), null, 0));
        center.setTranslateY(-5);

        compassGroup.getChildren().addAll(compassRing, nsNeedle, northCapL, northCapR, ewNeedle, center);
        compassGroup.setTranslateX(-MAP_WIDTH * 0.42);
        compassGroup.setTranslateZ(-MAP_DEPTH * 0.36);
        compassGroup.setTranslateY(-24);
    }

    private void buildFleet() {
        // Akdeniz & Ege & Karadeniz üzerinde zarif 3D donanma silüetleri (kadırga/zırhlı)
        double[][] shipCoords = {
                {24.8, 36.2},   // Girit–Ege
                {31.4, 34.4},   // Doğu Akdeniz
                {33.2, 43.2},   // Karadeniz
                {18.2, 35.6}    // Orta Akdeniz
        };
        PhongMaterial hullMat = new PhongMaterial(Color.web("#5a3b24"));
        PhongMaterial sailMat = new PhongMaterial(Color.web("#f2e6cc"));
        for (int i = 0; i < shipCoords.length; i++) {
            double nx = ((shipCoords[i][0] - DigitalTwinTerrainLoader.OTTOMAN_MIN_LON)
                    / (DigitalTwinTerrainLoader.OTTOMAN_MAX_LON - DigitalTwinTerrainLoader.OTTOMAN_MIN_LON)) * 2.0 - 1.0;
            double nz = ((DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - shipCoords[i][1])
                    / (DigitalTwinTerrainLoader.OTTOMAN_MAX_LAT - DigitalTwinTerrainLoader.OTTOMAN_MIN_LAT)) * 2.0 - 1.0;

            Group ship = new Group();
            Box hull = new Box(16, 4.5, 6);
            hull.setMaterial(hullMat);
            Cylinder mast = new Cylinder(0.7, 14);
            mast.setMaterial(new PhongMaterial(Color.web("#d4a843")));
            mast.setTranslateY(-8);
            Box sail = new Box(1.2, 9, 9);
            sail.setMaterial(sailMat);
            sail.setTranslateY(-9);
            ship.getChildren().addAll(hull, mast, sail);
            double bx = nx * (MAP_WIDTH * 0.5);
            double bz = -nz * (MAP_DEPTH * 0.5);
            ship.setTranslateX(bx);
            ship.setTranslateY(-6);
            ship.setTranslateZ(bz);
            ship.setRotationAxis(Rotate.Z_AXIS);
            fleetGroup.getChildren().add(ship);
            ships.add(new Ship3D(ship, bx, bz, i * 1.7));
        }
    }

    private void buildParticles() {
        Random rnd = new Random(1923L);
        for (int i = 0; i < 40; i++) {
            Sphere s = new Sphere(0.55 + rnd.nextDouble() * 0.65);
            s.setMaterial(particleMaterial);
            double x = (rnd.nextDouble() - 0.5) * MAP_WIDTH;
            double z = (rnd.nextDouble() - 0.5) * MAP_DEPTH;
            double y = -35 - rnd.nextDouble() * 185;
            s.setTranslateX(x);
            s.setTranslateY(y);
            s.setTranslateZ(z);
            particleGroup.getChildren().add(s);
            particles.add(new Particle3D(s, 7 + rnd.nextDouble() * 18, rnd.nextDouble() * Math.PI * 2));
        }
    }

    private void updateLighting(EraTheme theme, double crisisLevel) {
        double c = Math.max(0.0, Math.min(1.0, crisisLevel));
        this.lastCrisisLevel = c;
        if (glActive && glBackend != null) {
            glBackend.setAtmosphere(c, seasonOverride, currentTimeOfDay);
        }
        ambientLight.setColor(Color.web(theme.getLightHex()).interpolate(Color.rgb(120, 112, 108), 0.62));
        keyLight.setColor(Color.web(theme.getLightHex()));
        crisisLight.setLightOn(c >= 0.35);
        crisisLight.setColor(Color.web("#ff3b30").interpolate(Color.web(theme.getAccentHex()), 1.0 - c * 0.78));

        String season = WeatherMode.fromString(debugWeather).snowSeason(seasonOverride);
        if (!java.util.Objects.equals(season, fxSnowSeason)) {
            fxSnowSeason = season;
            if (!glActive && currentGrid != null) {
                for (var node : propGroup.getChildren()) {
                    if (node instanceof MeshView tree) tree.setMaterial(treeMaterial());
                }
                fortRoofs.forEach(this::updateFortRoof);
            }
        }
        Color particleColor = fxSnowSeason != null
                ? Color.web("#eaf6ff", 0.72)
                : switch (theme.getParticleKind()) {
                    case GOLD_DUST -> Color.web("#f5d77f", 0.55);
                    case EMBERS -> Color.web("#ff7a33", 0.68);
                    case SNOW -> Color.web("#eaf6ff", 0.72);
                };
        particleMaterial.setDiffuseColor(particleColor);
    }

    private void updatePins(Map<String, HudSnapshot.RegionSnapshot> regions, String focusRegion) {
        activeSeaMat = null;
        pinGroup.getChildren().clear();
        labelOverlay.getChildren().clear();
        pins.clear();
        fortRoofs.clear();
        if (regions == null || currentGrid == null) {
            return;
        }
        double maxH = currentMaxHeight();

        for (Map.Entry<String, HudSnapshot.RegionSnapshot> e : regions.entrySet()) {
            String name = e.getKey();
            HudSnapshot.RegionSnapshot snap = e.getValue();
            WarMapLayout.RegionCoord coord = WarMapLayout.coordFor(currentProfile, name);
            if (coord == null) {
                continue;
            }
            HistoricalGazetteer.GeoPlace place = HistoricalGazetteer.find(currentProfile, name);
            double wx = coord.nx() * (MAP_WIDTH * 0.5);
            double wz = -coord.nz() * (MAP_DEPTH * 0.5);
            double terrainY = -Math.pow(Math.max(0.0, currentGrid.sampleHeightNormalized(coord.nx(), coord.nz())), 0.90) * maxH;
            boolean focused = name.equalsIgnoreCase(focusRegion);

            Color statusColor = snap.ratio() >= 0.66
                    ? Color.web("#3fb97a")
                    : (snap.ratio() >= 0.34 ? Color.web("#d8a948") : Color.web("#c8463e"));
            Color ringColor = focused ? Color.web("#f7de91") : statusColor;
            boolean criticalFront = !atlasMode && snap.value() <= 8;

            boolean isImperialCapital = coord.capital();
            boolean isActiveHq = !isImperialCapital && coord.commandHq() && WarMapLayout.isChapterHq(currentChapterId, name);

            Group marker = new Group();
            double topOffset;
            double baseR = focused ? 17 : (isImperialCapital ? 15 : (isActiveHq ? 13 : 10.5));
            // Zemin temas gölgesi diski — yapıları araziye gerçekçi oturtur
            Cylinder shadowDisc = new Cylinder(baseR + 3.5, 0.8);
            shadowDisc.setMaterial(pooledMaterial("shadowDisc", Color.rgb(6, 5, 4, 0.56), null, 0));
            shadowDisc.setTranslateY(-0.4);
            marker.getChildren().add(shadowDisc);

            Cylinder baseRing = new Cylinder(baseR, 2.2);
            baseRing.setMaterial(pooledMaterial("ring:" + ringColor, ringColor, null, 0));
            baseRing.setTranslateY(-1.3);
            marker.getChildren().add(baseRing);

            Cylinder siegeRing = null;
            if (criticalFront) {
                siegeRing = new Cylinder(baseR + 9.0, 1.4);
                siegeRing.setMaterial(pooledMaterial("siegeRing", Color.web("#e04138", 0.52), null, 0));
                siegeRing.setTranslateY(-0.9);
                marker.getChildren().add(siegeRing);
            }

            Sphere beacon;
            if (isImperialCapital) {
                // Çok katmanlı Süleymaniye / Topkapı Payitaht silueti (merkez kubbe, 2 yarım kubbe, 4 ince minare, sur)
                PhongMaterial stone = pooledMaterial("capStone", Color.web("#dfd0b3"), Color.web("#5e4d3a"), 18);
                PhongMaterial lead = pooledMaterial("capLead", Color.web("#5c6368"), Color.web("#a8b2b8"), 42);
                PhongMaterial gold = pooledMaterial("capGold", Color.web("#cca44c"), Color.WHITE, 58);
                Box outerWall = new Box(26, 5.5, 24);
                outerWall.setMaterial(pooledMaterial("capWall", Color.web("#b5a384"), null, 0));
                outerWall.setTranslateY(-2.75);
                Box hall = new Box(17, 14, 17);
                hall.setMaterial(stone);
                hall.setTranslateY(-9.5);
                Sphere dome = new Sphere(8.8);
                dome.setMaterial(lead);
                dome.setTranslateY(-17.8);
                Sphere halfW = new Sphere(5.4);
                halfW.setMaterial(lead);
                halfW.setTranslateX(-7.2);
                halfW.setTranslateY(-13.8);
                Sphere halfE = new Sphere(5.4);
                halfE.setMaterial(lead);
                halfE.setTranslateX(7.2);
                halfE.setTranslateY(-13.8);
                Cylinder alem = new Cylinder(0.7, 7.0);
                alem.setMaterial(gold);
                alem.setTranslateY(-28.0);
                marker.getChildren().addAll(outerWall, hall, dome, halfW, halfE, alem);
                double[][] mins = {{-10.5, -9.5}, {10.5, -9.5}, {-10.5, 9.5}, {10.5, 9.5}};
                for (double[] mp : mins) {
                    Cylinder min = new Cylinder(1.25, 27);
                    min.setMaterial(stone);
                    min.setTranslateX(mp[0]);
                    min.setTranslateZ(mp[1]);
                    min.setTranslateY(-14);
                    Cylinder cap = new Cylinder(0.6, 5.5);
                    cap.setMaterial(lead);
                    cap.setTranslateX(mp[0]);
                    cap.setTranslateZ(mp[1]);
                    cap.setTranslateY(-29.5);
                    marker.getChildren().addAll(min, cap);
                }
                Cylinder pole = new Cylinder(0.75, 13);
                pole.setMaterial(gold);
                pole.setTranslateX(0);
                pole.setTranslateZ(-9.5);
                pole.setTranslateY(-19);
                Box flag = new Box(11.5, 6.2, 0.7);
                flag.setMaterial(pooledMaterial("capFlag", Color.web("#a82c26"), null, 0));
                flag.setTranslateX(5.8);
                flag.setTranslateZ(-9.5);
                flag.setTranslateY(-22.5);
                beacon = new Sphere(1.6);
                beacon.setMaterial(pooledMaterial("capFinial", Color.web("#f2d07a"), Color.WHITE, 60));
                beacon.setTranslateY(-32.2);
                marker.getChildren().addAll(pole, flag, beacon);
                topOffset = 52;
            } else if (isActiveHq) {
                // Avlulu taş konak / karargâh (Ch5 için beton korugan + radom + helipad!)
                if ("ch5".equalsIgnoreCase(currentChapterId)) {
                    PhongMaterial concrete = pooledMaterial("ch5HqConc", Color.web("#5e6960"), Color.web("#2f3831"), 12);
                    PhongMaterial sandbag = pooledMaterial("ch5Berm", Color.web("#7a7059"), null, 0);
                    PhongMaterial radomeMat = pooledMaterial("ch5Radome", Color.web("#c7cfd1"), Color.WHITE, 30);
                    Box berm = new Box(24, 3.2, 20);
                    berm.setMaterial(sandbag);
                    berm.setTranslateY(-1.6);
                    Box hqBlock = new Box(16, 8.8, 12);
                    hqBlock.setMaterial(concrete);
                    hqBlock.setTranslateY(-5.8);
                    Sphere radome = new Sphere(3.8);
                    radome.setMaterial(radomeMat);
                    radome.setTranslateX(-4.5);
                    radome.setTranslateY(-12.2);
                    Cylinder helipad = new Cylinder(7.2, 1.3);
                    helipad.setMaterial(pooledMaterial("ch5Pad", Color.web("#3a443c"), null, 0));
                    helipad.setTranslateX(9.2);
                    helipad.setTranslateY(-0.7);
                    Cylinder pole = new Cylinder(0.7, 16);
                    pole.setMaterial(pooledMaterial("ch5Mast", Color.web("#b9c9be"), Color.WHITE, 30));
                    pole.setTranslateX(4.8);
                    pole.setTranslateY(-12.5);
                    beacon = new Sphere(1.6);
                    beacon.setMaterial(pooledMaterial("st:" + statusColor, statusColor, Color.WHITE, 45));
                    beacon.setTranslateX(4.8);
                    beacon.setTranslateY(-20.8);
                    marker.getChildren().addAll(berm, hqBlock, radome, helipad, pole, beacon);
                    topOffset = 40;
                } else {
                    PhongMaterial wallMat = pooledMaterial("hqWall", Color.web("#c4b69f"), Color.web("#504436"), 14);
                    PhongMaterial roofMat = pooledMaterial("hqRoof", Color.web("#4c3224"), null, 0);
                    PhongMaterial trimMat = pooledMaterial("hqBronze", Color.web("#b89146"), Color.WHITE, 40);
                    Box court = new Box(22, 3.4, 18);
                    court.setMaterial(pooledMaterial("hqCourt", Color.web("#998b73"), null, 0));
                    court.setTranslateY(-1.7);
                    Box hqBody = new Box(15, 10.5, 12.5);
                    hqBody.setMaterial(wallMat);
                    hqBody.setTranslateY(-6.2);
                    Box roof = new Box(17.5, 2.6, 15);
                    roof.setMaterial(roofMat);
                    roof.setTranslateY(-12.5);
                    Cylinder watchL = new Cylinder(2.8, 19);
                    watchL.setMaterial(wallMat);
                    watchL.setTranslateX(-8.2);
                    watchL.setTranslateY(-9.5);
                    Box capL = new Box(6.6, 2.3, 6.6);
                    capL.setMaterial(roofMat);
                    capL.setTranslateX(-8.2);
                    capL.setTranslateY(-19.8);
                    if (quality == GraphicsQuality.HIGH) {
                        Cylinder watchR = new Cylinder(2.5, 15.5);
                        watchR.setMaterial(wallMat);
                        watchR.setTranslateX(8.4);
                        watchR.setTranslateZ(4.8);
                        watchR.setTranslateY(-7.75);
                        marker.getChildren().add(watchR);
                    }
                    Cylinder pole = new Cylinder(0.75, 13);
                    pole.setMaterial(trimMat);
                    pole.setTranslateY(-20);
                    Box flag = new Box(9.8, 4.8, 0.7);
                    flag.setMaterial(pooledMaterial("hqFlag", Color.web("#9e2e28"), null, 0));
                    flag.setTranslateX(4.9);
                    flag.setTranslateY(-23.8);
                    beacon = new Sphere(1.4);
                    beacon.setMaterial(pooledMaterial("st:" + statusColor, statusColor, Color.WHITE, 40));
                    beacon.setTranslateY(-26.8);
                    marker.getChildren().addAll(court, hqBody, roof, watchL, capL, pole, flag, beacon);
                    topOffset = 42;
                }
            } else if ("ch5".equalsIgnoreCase(currentChapterId)) {
                // 1993–1995 Modern alpin üs bölgesi (beton korugan + helipad + muhabere direği)
                PhongMaterial concrete = pooledMaterial("ch5Concrete", Color.web("#5b665d"), Color.web("#2f3831"), 10);
                PhongMaterial roofMat = pooledMaterial("ch5Pad", Color.web("#3a443c"), null, 0);
                PhongMaterial mastMat = pooledMaterial("ch5Mast", Color.web("#b9c9be"), Color.WHITE, 30);
                Box bunker = new Box(13, 6.5, 10.5);
                bunker.setMaterial(concrete);
                bunker.setTranslateY(-3.25);
                Cylinder helipad = new Cylinder(5.8, 1.3);
                helipad.setMaterial(roofMat);
                helipad.setTranslateX(7.2);
                helipad.setTranslateY(-0.65);
                Cylinder mast = new Cylinder(0.62, 18);
                mast.setMaterial(mastMat);
                mast.setTranslateX(-3.2);
                mast.setTranslateY(-11.5);
                beacon = new Sphere(1.3);
                beacon.setMaterial(pooledMaterial("st:" + statusColor, statusColor, Color.WHITE, 42));
                beacon.setTranslateX(-3.2);
                beacon.setTranslateY(-20.8);
                marker.getChildren().addAll(bunker, helipad, mast, beacon);
                topOffset = 31;
            } else {
                // Döneme özgü detaylı minyatürler (dev lolipop küreleri kaldırıldı!)
                boolean isCh2 = "ch2".equalsIgnoreCase(currentChapterId);
                boolean isCh3 = "ch3".equalsIgnoreCase(currentChapterId);
                boolean isCh4 = "ch4".equalsIgnoreCase(currentChapterId);
                double towerHeight = (isCh3 ? 8.0 : 10.5) + snap.ratio() * (isCh3 ? 9.0 : 14.0);
                String stoneKey = isCh4 ? "fortBasalt" : (isCh2 ? "fortYildiz" : (isCh3 ? "fortTabya" : "fortStone"));
                Color stoneCol = isCh4 ? Color.web("#4c5157") : (isCh2 ? Color.web("#c8b89d") : (isCh3 ? Color.web("#8a7968") : Color.web("#a99a82")));
                String roofKey = isCh2 ? "fortCopper" : "fortSlate";
                Color roofCol = isCh2 ? Color.web("#3b4d49") : Color.web("#3a322a");
                PhongMaterial stoneMat = pooledMaterial(stoneKey, stoneCol, Color.web("#4c4034"), 14);
                PhongMaterial roofMat = pooledMaterial(roofKey, roofCol, null, 0);
                PhongMaterial bronzeMat = pooledMaterial("fortBronze", Color.web("#a88644"), Color.WHITE, 38);
                Cylinder tower = new Cylinder(isCh3 ? 6.0 : 4.2, towerHeight);
                tower.setMaterial(stoneMat);
                tower.setTranslateY(-towerHeight * 0.5);
                Box crown = new Box(isCh3 ? 13.0 : 10.0, 2.8, isCh3 ? 13.0 : 10.0);
                crown.setMaterial(roofMat);
                if (isCh4 && !glActive) {
                    fortRoofs.put(crown, coord);
                    updateFortRoof(crown, coord);
                }
                crown.setTranslateY(-towerHeight - 1.0);
                if (quality == GraphicsQuality.HIGH) {
                    Box keep = new Box(isCh2 ? 9.4 : 6.8, isCh2 ? 6.2 : 4.6, isCh2 ? 7.2 : 6.8);
                    keep.setMaterial(stoneMat);
                    keep.setTranslateX(4.4);
                    keep.setTranslateY(isCh2 ? -3.1 : -2.3);
                    Box villageHut = new Box(4.2, 3.0, 3.8);
                    villageHut.setMaterial(pooledMaterial("hutWall", Color.web("#9e8b70"), null, 0));
                    villageHut.setTranslateX(-5.8);
                    villageHut.setTranslateZ(4.0);
                    villageHut.setTranslateY(-1.5);
                    marker.getChildren().addAll(keep, villageHut);
                }
                double poleH = isCh2 ? 12.5 : 10.0;
                Cylinder pole = new Cylinder(0.65, poleH);
                pole.setMaterial(bronzeMat);
                pole.setTranslateY(-towerHeight - 2.6 - poleH * 0.5);
                Box flag = new Box(7.8, 4.4, 0.7);
                flag.setMaterial(pooledMaterial("st:" + statusColor, statusColor, null, 0));
                flag.setTranslateX(3.9);
                flag.setTranslateY(-towerHeight - 2.6 - poleH + 2.1);
                beacon = new Sphere(1.1);
                beacon.setMaterial(bronzeMat);
                beacon.setTranslateY(-towerHeight - 2.6 - poleH - 0.8);
                marker.getChildren().addAll(tower, crown, pole, flag, beacon);
                topOffset = towerHeight + poleH + 15;
            }

            if (focused) {
                Cylinder haloOuter = new Cylinder(baseR + 7.5, 0.9);
                haloOuter.setMaterial(pooledMaterial("focusHalo", Color.web("#f7d87c", 0.34), null, 0));
                haloOuter.setTranslateY(-0.7);
                Cylinder beam = new Cylinder(1.15, 74);
                beam.setMaterial(pooledMaterial("focusBeam", Color.web("#ffe98a", 0.22), null, 0));
                beam.setTranslateY(-40);
                marker.getChildren().addAll(haloOuter, beam);
            }

            marker.setTranslateX(wx);
            marker.setTranslateY(terrainY);
            marker.setTranslateZ(wz);
            marker.setOnMouseClicked(ev -> {
                UiSoundEffects.playSealClick();
                flyToRegion(name, -600, -40);
                if (onRegionClicked != null) {
                    onRegionClicked.accept(name);
                }
            });
            String roleBadge = roleBadgeFor(currentChapterId, isImperialCapital, isActiveHq);
            String roleTitle = roleTitleFor(currentChapterId, isImperialCapital, isActiveHq);
            String tip;
            String labelText;
            boolean en = UiI18n.isEnglish();
            String pinName = StoryLocalization.translateDisplayTerm(coord.displayName());
            String tipName = place == null ? pinName : StoryLocalization.translateDisplayTerm(place.displayName());
            if (atlasMode && place != null) {
                String elevStr = String.format(en ? Locale.US : Locale.forLanguageTag("tr-TR"), "%,d m", place.elevationMeters());
                labelText = roleBadge + pinName + " • " + elevStr;
                tip = tipName + " — " + roleTitle
                        + (en ? "\nReal Elevation: " : "\nGerçek Rakım: ") + elevStr + "\n" + place.formattedCoords();
            } else {
                labelText = roleBadge + pinName + " • " + snap.value() + "/" + snap.max();
                tip = tipName + " — " + roleTitle
                        + (en ? "\nRegional Control: " : "\nBölge Hakimiyeti: ") + snap.value() + "/" + snap.max()
                        + (place == null ? "" : "\n" + place.formattedCoords());
            }
            Tooltip.install(marker, new Tooltip(tip));

            Label tag = new Label(labelText);
            tag.getStyleClass().add(focused ? "map-pin-label-focus" : "map-pin-label");
            tag.setMouseTransparent(true);

            pinGroup.getChildren().add(marker);
            labelOverlay.getChildren().add(tag);
            pins.put(name, new RegionPin3D(name, -topOffset, marker, baseRing, siegeRing, beacon, tag));
        }
        orderedPins.clear();
        orderedPins.addAll(pins.values());
        orderedPins.sort((a, b) -> {
            int pa = a.name.equalsIgnoreCase(focusRegion) ? 0 : (a.name.equalsIgnoreCase(currentCapital) ? 1 : 2);
            int pb = b.name.equalsIgnoreCase(focusRegion) ? 0 : (b.name.equalsIgnoreCase(currentCapital) ? 1 : 2);
            return Integer.compare(pa, pb);
        });
        lastRegionStates.clear();
        if (regions != null) lastRegionStates.putAll(regions);
        if (glActive && glBackend != null) {
            glBackend.setRegionStates(lastRegionStates, focusRegion);
        }
        labelsDirty = true;
    }

    private String roleBadgeFor(String chapterId, boolean isImperialCapital, boolean isActiveHq) {
        boolean en = UiI18n.isEnglish();
        if (isImperialCapital) return en ? "[CAPITAL] " : "[PAYİTAHT] ";
        if (isActiveHq) {
            if ("ch1".equalsIgnoreCase(chapterId)) return en ? "[SANJAK] " : "[SANCAK] ";
            if ("ch5".equalsIgnoreCase(chapterId)) return en ? "[BRIGADE] " : "[TUGAY] ";
            return en ? "[HQ] " : "[KARARGÂH] ";
        }
        return "";
    }

    private String roleTitleFor(String chapterId, boolean isImperialCapital, boolean isActiveHq) {
        boolean en = UiI18n.isEnglish();
        if (isImperialCapital) return en ? "Ottoman Imperial Capital" : "Osmanlı Payitahtı (Başkent)";
        if (isActiveHq) {
            if ("ch1".equalsIgnoreCase(chapterId)) return en ? "Princely Sanjak (1541–1553)" : "Şehzade Sancağı (1541–1553)";
            if ("ch5".equalsIgnoreCase(chapterId)) return en ? "Brigade Headquarters" : "Tugay Karargâhı";
            return en ? "Military Headquarters" : "Askerî Karargâh";
        }
        return en ? "Frontier / Fortress" : "Cephe / Sancak Kalesi";
    }

    private void rebuildCampaignArc(String fromRegion, String toRegion) {
        routeArcGroup.getChildren().clear();
        expeditionRegiment = null;
        arcStart = null;
        arcEnd = null;
        if (fromRegion == null || toRegion == null || fromRegion.equalsIgnoreCase(toRegion) || currentGrid == null) {
            return;
        }
        WarMapLayout.RegionCoord a = WarMapLayout.coordFor(currentProfile, fromRegion);
        WarMapLayout.RegionCoord b = WarMapLayout.coordFor(currentProfile, toRegion);
        if (a == null || b == null) {
            return;
        }
        double maxH = currentMaxHeight();
        double ax = a.nx() * (MAP_WIDTH * 0.5);
        double az = -a.nz() * (MAP_DEPTH * 0.5);
        double ay = -currentGrid.sampleHeightNormalized(a.nx(), a.nz()) * maxH - 20;

        double bx = b.nx() * (MAP_WIDTH * 0.5);
        double bz = -b.nz() * (MAP_DEPTH * 0.5);
        double by = -currentGrid.sampleHeightNormalized(b.nx(), b.nz()) * maxH - 20;

        arcStart = new double[]{ax, ay, az};
        arcEnd = new double[]{bx, by, bz};

        int steps = 20;
        PhongMaterial arcMat = pooledMaterial("arc:" + currentTheme.getHighlightHex(),
                Color.web(currentTheme.getHighlightHex(), 0.85), null, 0);
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            double x = ax + (bx - ax) * t;
            double z = az + (bz - az) * t;
            double lift = Math.sin(t * Math.PI) * 90.0;
            double y = ay + (by - ay) * t - lift;

            Sphere dot = new Sphere(i % 3 == 0 ? 3.5 : 2.1);
            dot.setMaterial(arcMat);
            dot.setTranslateX(x);
            dot.setTranslateY(y);
            dot.setTranslateZ(z);
            routeArcGroup.getChildren().add(dot);
        }

        // 3D sefer alayı (zemin kaidesi, öncü birlik, altın sancak direği, dalgalanan bayrak)
        Group reg = new Group();
        Cylinder base = new Cylinder(6.5, 2.0);
        base.setMaterial(pooledMaterial("regBase", Color.web("#f3d98f"), Color.WHITE, 45));
        Box vanguard = new Box(9.0, 5.5, 5.2);
        vanguard.setMaterial(pooledMaterial("regBody", Color.web("#3a2b1d"), Color.web("#8f714c"), 30));
        vanguard.setTranslateY(-3.8);
        Cylinder staff = new Cylinder(0.85, 20.0);
        staff.setMaterial(pooledMaterial("regStaff", Color.web("#e6c465"), Color.WHITE, 60));
        staff.setTranslateY(-13.0);
        Box banner = new Box(10.5, 6.2, 0.9);
        banner.setMaterial(pooledMaterial("regBanner:" + currentTheme.getAccentHex(),
                Color.web("#c83e37").interpolate(Color.web(currentTheme.getAccentHex()), 0.35), null, 0));
        banner.setTranslateX(5.3);
        banner.setTranslateY(-19.5);
        Sphere finial = new Sphere(2.0);
        finial.setMaterial(pooledMaterial("regFinial", Color.web("#fff2c2"), Color.WHITE, 70));
        finial.setTranslateY(-23.5);
        reg.getChildren().addAll(base, vanguard, staff, banner, finial);
        double headingDeg = Math.toDegrees(Math.atan2(bx - ax, bz - az));
        reg.setRotationAxis(Rotate.Y_AXIS);
        reg.setRotate(headingDeg);
        expeditionRegiment = reg;
        routeArcGroup.getChildren().add(expeditionRegiment);
    }

    private void updateAnimations(double dt) {
        if (idleOrbit && (cameraFlight == null || cameraFlight.getStatus() != Timeline.Status.RUNNING)) {
            camYaw.setAngle(Math.sin(elapsedSec * 0.16) * 18.0);
        }
        if (flashTimer > 0) {
            flashTimer = Math.max(0, flashTimer - dt);
        }
        if (glActive && glBackend != null) {
            syncGlCamera();
            // Only the hidden JavaFX world follows. Screen-space labels update in handle().
            if (!subScene.isVisible()) return;
        }
        compassRing.setRotate(elapsedSec * 14.0);

        boolean wantProps = quality != GraphicsQuality.LOW && quality != GraphicsQuality.POTATO && camDistance.getZ() > -1180;
        if (wantProps != lastPropsVisible) {
            propGroup.setVisible(wantProps);
            lastPropsVisible = wantProps;
        }

        if (expeditionRegiment != null && arcStart != null && arcEnd != null) {
            double t = (elapsedSec * 0.28) % 1.0;
            double x = arcStart[0] + (arcEnd[0] - arcStart[0]) * t;
            double z = arcStart[2] + (arcEnd[2] - arcStart[2]) * t;
            double lift = Math.sin(t * Math.PI) * 90.0;
            double bob = Math.sin(elapsedSec * 7.5) * 1.4;
            double y = arcStart[1] + (arcEnd[1] - arcStart[1]) * t - lift + bob;
            expeditionRegiment.setTranslateX(x);
            expeditionRegiment.setTranslateY(y);
            expeditionRegiment.setTranslateZ(z);
        }

        if (fleetGroup.isVisible()) {
            for (Ship3D s : ships) {
                s.node.setTranslateY(-6.0 + Math.sin(elapsedSec * 1.6 + s.phase) * 1.1);
                s.node.setTranslateX(s.baseX + Math.sin(elapsedSec * 0.25 + s.phase) * 14.0);
                s.node.setRotate(Math.sin(elapsedSec * 0.8 + s.phase) * 5.0);
            }
        }

        double pulse = 1.0 + Math.sin(elapsedSec * 3.8) * 0.14;
        double siegePulse = 1.0 + Math.sin(elapsedSec * 5.0) * 0.20;
        for (int i = 0; i < orderedPins.size(); i++) {
            RegionPin3D pin = orderedPins.get(i);
            if (pin.siegeRing != null) {
                pin.siegeRing.setScaleX(siegePulse);
                pin.siegeRing.setScaleZ(siegePulse);
            }
            boolean isFlashed = flashTimer > 0 && pin.name.equalsIgnoreCase(flashedRegion);
            boolean isFocus = pin.name.equalsIgnoreCase(activeFocusRegion);
            if (isFlashed) {
                double fScale = 1.32 + Math.sin(elapsedSec * 18.0) * 0.20;
                pin.ring.setScaleX(fScale);
                pin.ring.setScaleZ(fScale);
                pin.beacon.setScaleX(fScale);
                pin.beacon.setScaleY(fScale);
                pin.beacon.setScaleZ(fScale);
                pin.animatedLastFrame = true;
            } else if (isFocus) {
                pin.ring.setScaleX(pulse);
                pin.ring.setScaleZ(pulse);
                pin.beacon.setScaleX(pulse);
                pin.beacon.setScaleY(pulse);
                pin.beacon.setScaleZ(pulse);
                pin.animatedLastFrame = true;
            } else if (pin.animatedLastFrame) {
                pin.ring.setScaleX(1.0);
                pin.ring.setScaleZ(1.0);
                pin.beacon.setScaleX(1.0);
                pin.beacon.setScaleY(1.0);
                pin.beacon.setScaleZ(1.0);
                pin.animatedLastFrame = false;
            }
        }

        if (particleGroup.isVisible()) {
            int limit = Math.min(particles.size(), quality.getParticleCount());
            boolean fallDown = fxSnowSeason != null;
            boolean snowTheme = currentTheme.getParticleKind() == EraTheme.ParticleKind.SNOW;
            for (int i = 0; i < limit; i++) {
                Particle3D p = particles.get(i);
                double y = p.node.getTranslateY() + (fallDown ? p.speed * dt : -p.speed * dt * 0.5);
                double x = p.node.getTranslateX() + Math.sin(elapsedSec * 0.75 + p.phase) * dt * 7.0;
                if (fallDown && currentGrid != null) {
                    double nx = 2 * x / MAP_WIDTH;
                    double nz = -2 * p.node.getTranslateZ() / MAP_DEPTH;
                    p.node.setOpacity(MapSnow.coverage(nx, nz, currentGrid.sampleHeightNormalized(nx, nz),
                            currentProfile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS,
                            "HIGHLANDS".equals(fxSnowSeason)));
                } else {
                    p.node.setOpacity(snowTheme || fallDown ? 0 : 1);
                }
                if (fallDown && y > -10) y = -220;
                else if (!fallDown && y < -225) y = -22;
                p.node.setTranslateY(y);
                p.node.setTranslateX(x);
            }
        }
    }

    private void updateFloatingLabels() {
        int placedCount = 0;
        int maxBuf = labelBoxBuf.length / 4;
        double effectiveBottomInset = bottomOverlayInset >= 0.0
                ? bottomOverlayInset
                : (atlasMode ? 0.0 : Math.min(340.0, getHeight() * 0.29));
        double maxVisibleY = Math.max(40.0, getHeight() - effectiveBottomInset - 14.0);
        double top = atlasMode ? 62 : Math.max(62, topOverlayHeight + 5);
        for (int idx = 0; idx < orderedPins.size(); idx++) {
            RegionPin3D pin = orderedPins.get(idx);
            Point2D localPt = null;
            if (glActive && glBackend != null) {
                WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(currentProfile, pin.name);
                if (rc != null) {
                    float wx = EraWorldBuilder.worldXFromNx(rc.nx());
                    float wz = EraWorldBuilder.worldZFromNz(rc.nz());
                    float yOff = (rc.capital() && !"ch5".equalsIgnoreCase(currentChapterId)) ? 4.2f
                            : (WarMapLayout.isChapterHq(currentChapterId, pin.name) ? 3.1f : 2.3f);
                    float wy = EraWorldBuilder.worldYAt(currentGrid, currentProfile, rc.nx(), rc.nz()) + yOff;
                    double[] proj = glBackend.projectWorldPoint(wx, wy, wz, getWidth(), getHeight());
                    if (proj != null) localPt = new Point2D(proj[0], proj[1]);
                }
            } else {
                Point3D rootPt = pin.marker.localToScene(0, pin.labelLocalY, 0, true);
                if (rootPt != null) localPt = labelOverlay.sceneToLocal(rootPt.getX(), rootPt.getY());
            }
            if (localPt == null) {
                pin.rawValid = false;
                pin.label.setVisible(false);
                continue;
            }
            pin.rawScreenX = localPt.getX();
            pin.rawScreenY = localPt.getY();
            pin.rawValid = true;
            double w = pin.label.getWidth() > 10 ? pin.label.getWidth() : Math.max(72, pin.label.getText().length() * 6.3);
            double h = Math.max(20.0, pin.label.getHeight());
            double x = localPt.getX() - w * 0.5;
            double y = localPt.getY() - 10;
            double minX = leftOverlayInset > 0 ? (leftOverlayInset + 18.0) : 18.0;
            boolean isFocused = activeFocusRegion != null && activeFocusRegion.equalsIgnoreCase(pin.name);
            boolean inside = localPt.getX() > minX && localPt.getX() < getWidth() - 18
                    && localPt.getY() > (isFocused ? 62 : top) && localPt.getY() < maxVisibleY;
            if (declutterNonFocusLabels && activeFocusRegion != null && !activeFocusRegion.isBlank() && !isFocused) {
                inside = false;
            }
            pin.label.setVisible(inside);
            if (inside) {
                double baseStepY = Math.max(26.0, h + 6.0);
                double origX = x;
                boolean placed = false;
                for (int attempt = 0; attempt < 16; attempt++) {
                    // Reserve the visible HUD before testing collisions, including after a retry.
                    y = Math.max(top, Math.min(maxVisibleY - h, y));
                    x = clampLabelXForRightOverlay(x, w, getWidth(), y, rightOverlayWidth, rightOverlayHeight);
                    if (!isFocused && (Math.abs(x - origX) > Math.max(72, w)
                            || Math.abs(y - localPt.getY()) > 94)) break;
                    boolean collides = false;
                    for (int j = 0; j < placedCount; j++) {
                        int off = j * 4;
                        double bx = labelBoxBuf[off];
                        double by = labelBoxBuf[off + 1];
                        double bw = labelBoxBuf[off + 2];
                        double bh = labelBoxBuf[off + 3];
                        if (x < bx + bw + 8 && x + w + 8 > bx && y < by + bh + 5 && y + h + 5 > by) {
                            collides = true;
                            if (attempt < 10) {
                                double step = baseStepY * (1 + attempt / 2);
                                y = (attempt % 2 == 0) ? (localPt.getY() - 10 - step) : (localPt.getY() - 10 + step);
                                y = Math.max(66.0, Math.min(maxVisibleY - h, y));
                            } else {
                                int hs = (attempt - 10) / 2 + 1;
                                x = (attempt % 2 == 0) ? (origX - hs * (w * 0.72 + 10)) : (origX + hs * (w * 0.72 + 10));
                                x = Math.max(12.0, Math.min(getWidth() - w - 12.0, x));
                                y = Math.max(66.0, Math.min(maxVisibleY - h, localPt.getY() - 10));
                            }
                            break;
                        }
                    }
                    if (!collides) {
                        placed = true;
                        break;
                    }
                }
                if (!placed || y + h > maxVisibleY || x < leftOverlayInset) {
                    pin.label.setVisible(false);
                    continue;
                }
                pin.label.setLayoutX(x);
                pin.label.setLayoutY(y);
                if (placedCount < maxBuf) {
                    int off = placedCount * 4;
                    labelBoxBuf[off] = x;
                    labelBoxBuf[off + 1] = y;
                    labelBoxBuf[off + 2] = w;
                    labelBoxBuf[off + 3] = h;
                    placedCount++;
                }
            }
        }
    }

    private void installCameraControls() {
        setOnMousePressed(ev -> {
            idleOrbit = false;
            directCameraLock = false;
            if (isApproachActive()) skipApproach();
            if (cameraFlight != null) cameraFlight.stop();
            lastMouseX = ev.getSceneX();
            lastMouseY = ev.getSceneY();
        });
        setOnMouseDragged(ev -> {
            double dx = ev.getSceneX() - lastMouseX;
            double dy = ev.getSceneY() - lastMouseY;
            lastMouseX = ev.getSceneX();
            lastMouseY = ev.getSceneY();

            if (ev.getButton() == MouseButton.PRIMARY) {
                camYaw.setAngle(camYaw.getAngle() + dx * 0.35);
                double nextPitch = Math.max(-82, Math.min(-18, camPitch.getAngle() + dy * 0.25));
                camPitch.setAngle(nextPitch);
            } else if (ev.getButton() == MouseButton.SECONDARY || ev.getButton() == MouseButton.MIDDLE) {
                double rad = Math.toRadians(camYaw.getAngle());
                double scale = Math.abs(camDistance.getZ()) / 700.0;
                double nextX = camPivot.getX() - (dx * Math.cos(rad) + dy * Math.sin(rad)) * scale * 0.8;
                double nextZ = camPivot.getZ() + (-dx * Math.sin(rad) + dy * Math.cos(rad)) * scale * 0.8;
                camPivot.setX(Math.max(-MAP_WIDTH * 0.55, Math.min(MAP_WIDTH * 0.55, nextX)));
                camPivot.setZ(Math.max(-MAP_DEPTH * 0.55, Math.min(MAP_DEPTH * 0.55, nextZ)));
            }
        });
        addEventHandler(ScrollEvent.SCROLL, ev -> {
            directCameraLock = false;
            double next = camDistance.getZ() + ev.getDeltaY() * 1.4;
            camDistance.setZ(Math.max(-1600, Math.min(-320, next)));
        });
        setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2 && ev.getButton() == MouseButton.PRIMARY) {
                resetCamera();
            } else if (glActive && glBackend != null && ev.getClickCount() == 1 && ev.getButton() == MouseButton.PRIMARY) {
                // Click picking against unshifted raw GL projection (falls back to label center)
                String hit = null;
                double bestD = 38.0;
                for (RegionPin3D pin : orderedPins) {
                    if (!pin.label.isVisible()) continue;
                    double cx = pin.rawValid ? pin.rawScreenX : (pin.label.getLayoutX() + pin.label.getWidth() * 0.5);
                    double cy = pin.rawValid ? pin.rawScreenY : (pin.label.getLayoutY() + 14.0);
                    double d = Math.hypot(ev.getX() - cx, ev.getY() - cy);
                    if (d < bestD) { bestD = d; hit = pin.name; }
                }
                if (hit != null) {
                    UiSoundEffects.playSealClick();
                    flyToRegion(hit, -600, -40);
                    if (onRegionClicked != null) onRegionClicked.accept(hit);
                }
            }
        });
    }

    private record Particle3D(Sphere node, double speed, double phase) {}
    private record Ship3D(Group node, double baseX, double baseZ, double phase) {}
    private static final class RegionPin3D {
        final String name;
        final double labelLocalY;
        final Group marker;
        final Cylinder ring;
        final Cylinder siegeRing;
        final Sphere beacon;
        final Label label;
        boolean animatedLastFrame = true;
        double rawScreenX = 0.0;
        double rawScreenY = 0.0;
        boolean rawValid = false;

        RegionPin3D(String name, double labelLocalY, Group marker, Cylinder ring, Cylinder siegeRing, Sphere beacon, Label label) {
            this.name = name;
            this.labelLocalY = labelLocalY;
            this.marker = marker;
            this.ring = ring;
            this.siegeRing = siegeRing;
            this.beacon = beacon;
            this.label = label;
        }
    }
}
