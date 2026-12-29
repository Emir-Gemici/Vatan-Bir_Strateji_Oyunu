package com.vatan.graphics;

import com.vatan.gpu.ActiveGpuContextReport;
import com.vatan.gpu.GpuAdapterInfo;
import com.vatan.gpu.GpuDiscoveryService;
import com.vatan.gpu.NvmlTelemetryBridge;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.GraphicsSettings;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelBuffer;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL12.GL_BGRA;
import static org.lwjgl.opengl.GL12.GL_UNSIGNED_INT_8_8_8_8_REV;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL21.GL_PIXEL_PACK_BUFFER;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL31.*;
import static org.lwjgl.opengl.GL33.*;

/**
 * VATAN v6.x Living-World LWJGL 3.3.4 / OpenGL 3.3 Core offscreen PBR renderer.
 *
 * <p>Features true camera-ray Rayleigh/Mie sky dome (with drifting clouds & Ch5 starfield),
 * seamless extended ocean & distant horizon mountain skirt (no floating slab), hero-scale
 * multi-part era architecture, arched inland stone bridges, draped road networks, animated
 * multi-part naval fleets with V-wakes & smoke plumes, military encampments with Otağ-ı Hümayun
 * and waving cloth banners, multi-species instanced forests, Ch5 watchtower searchlights,
 * hybrid DEM biome PBR + DEM-driven Fresnel water, and GL campaign march arcs.</p>
 */
public final class LwjglOffscreenRenderer implements MapRendererBackend {
    private static final int CHUNK_GRID = 4;
    private static final int MAX_POINT_LIGHTS = 8;
    private static final int MAX_SHIPS = 8;
    private static final int MAX_SAMPLES = 360;
    public static final float DEFAULT_FOV_DEG = 37.0f;
    public static final float DEFAULT_NEAR = 1.0f;
    public static final float DEFAULT_FAR = 1200.0f;
    public static final float GAMEPLAY_FRUSTUM_SHIFT_Y = -0.18f;

    private final ImageView outputView = new ImageView();
    private final GpuResourceRegistry globalRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry targetRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry shadowRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry eraRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry forestRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry arcRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry reactiveRegistry = new GpuResourceRegistry();
    private final PlanarReflectionPass planarReflection = new PlanarReflectionPass();
    private final PostProcessHdrPass hdrPass = new PostProcessHdrPass();
    private final CinematicApproachController approachController = new CinematicApproachController();
    private final ShaderProgramCache shaderCache = new ShaderProgramCache();
    private final FrustumCuller frustum = new FrustumCuller();
    private final FrustumCuller reflFrustum = new FrustumCuller();

    private static final float[] SHADOW_BORDER_WHITE = {1f, 1f, 1f, 1f};
    private static final AtmosphericSkyPass.SkyConfig RAIN_SKY_CONFIG = new AtmosphericSkyPass.SkyConfig(
            new float[]{0.14f, 0.19f, 0.26f},
            new float[]{0.28f, 0.34f, 0.42f},
            new float[]{0.44f, 0.50f, 0.58f},
            new float[]{0.68f, 0.74f, 0.82f},
            0.88f, 0.52f, 0.0f, 0.0f);

    // Reusable per-frame buffers (zero heap churn inside render loop)
    private final FloatBuffer vpBuf = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer invVpBuf = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer lsBuf = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer idBuf = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer modelBuf = BufferUtils.createFloatBuffer(16);
    private final double[] sortedFrameBuf = new double[MAX_SAMPLES];
    private final float[] curCamEye = new float[3];
    private final float[] curCamTarget = new float[3];
    private final float[] curUpVec = new float[]{0f, 1f, 0f};
    private final float[] curLightPos = new float[3];
    private final float[] curLightTarget = new float[]{0f, 1.5f, 0f};
    private final float[] curProj = new float[16];
    private final float[] curView = new float[16];
    private final float[] curVp = new float[16];
    private final float[] curInvVp = new float[16];
    private final float[] curModel = new float[16];
    private final float[] curLightProj = new float[16];
    private final float[] curLightView = new float[16];
    private final float[] curLightSpace = new float[16];
    private final float[] shipPosUniform = new float[MAX_SHIPS * 3];
    private final float[] pointLightsPos = new float[MAX_POINT_LIGHTS * 3];
    private final float[] pointLightsCol = new float[MAX_POINT_LIGHTS * 3];
    private final double[] curSunScr = new double[2];

    // Per-frame zero-alloc caches (GL thread only)
    private String cachedLitChapter = null;
    private EraTheme cachedLitTheme = null;
    private double cachedLitCrisis = Double.NaN;
    private String cachedLitSeason = null;
    private float cachedLitTod = Float.NaN;
    private EraWorldBuilder.EraLighting cachedLit = null;

    private String cachedSkyChapter = null;
    private double cachedSkyCrisis = Double.NaN;
    private String cachedSkySeason = null;
    private boolean cachedSkyRainHigh = false;
    private AtmosphericSkyPass.SkyConfig cachedSkyCfg = null;

    // World-locked shadow & planar reflection temporal reuse state (GL thread only)
    private boolean shadowMapDirty = true;
    private float lastShadowSunX = Float.NaN, lastShadowSunY = Float.NaN, lastShadowSunZ = Float.NaN;
    private long lastShadowRenderFrame = -1L;
    private boolean lastReflHasState = false;
    private float lastReflEyeX, lastReflEyeY, lastReflEyeZ;
    private float lastReflTargetX, lastReflTargetY, lastReflTargetZ;
    private float lastReflPlaneY, lastReflSunX, lastReflSunY, lastReflSunZ, lastReflCloudCov;
    private String lastReflSeason = null;
    private int lastReflGxMask = -1;
    private long lastReflRenderFrame = -1L;
    private double lastReflCrisis = Double.NaN;
    private final AtomicBoolean sessionResetRequested = new AtomicBoolean(false);
    private volatile long lastFxPulseNs = 0L;
    private volatile long fxPulsePeriodNs = 0L;

    private float smoothPivotX = 0f, smoothPivotY = 0f, smoothPivotZ = 0f;
    private float smoothYawDeg = 0f, smoothPitchDeg = -35f, smoothDist = 52f;
    private boolean camSnapped = false;
    private boolean pboAlreadyFlipped = false;
    private volatile boolean directCameraLock = false;
    private float prevWetness = 0f;
    private float prevCamYaw = 0f, prevCamPitch = 0f, prevCamDist = 52f;
    private boolean motionHistoryValid = false;

    // RC2 visual state & dev-only inspection toggles
    private volatile WorldDecisionVisualState decisionState = WorldDecisionVisualState.EMPTY;
    // GL thread only. The producer publishes complete snapshots through decisionState.
    private WorldDecisionVisualState uploadedDecision;
    private String lastReactiveKey;
    private volatile RenderDebugMode debugRenderMode = RenderDebugMode.FINAL;
    private volatile boolean neutralClayMode = false;
    private volatile int gxFeatureMask = 15; // bit0=terrain micro, bit1=shadows, bit2=water refl/caustics, bit3=HDR bloom/vol
    private long glFrameCounter = 0L;
    private boolean shadowMapRenderedOnce = false;

    public void setGxFeatureMask(int mask) {
        this.gxFeatureMask = mask & 15;
        wakeGl();
    }

    public record CameraPoseSnapshot(
            float pivotX, float pivotY, float pivotZ,
            float yawDeg, float pitchDeg, float distance,
            float eyeX, float eyeY, float eyeZ,
            float[] viewProjection,
            String seasonOverride, float timeOfDayNormalized, double crisisLevel,
            boolean neutralClayMode
    ) {}

    public void setNeutralClayMode(boolean enabled) {
        this.neutralClayMode = enabled;
        this.debugRenderMode = enabled ? RenderDebugMode.CLAY : RenderDebugMode.FINAL;
        this.motionHistoryValid = false;
        wakeGl();
    }

    public CameraPoseSnapshot getCameraPoseSnapshot() {
        float[] vp = lastVpMatrix == null ? identity() : lastVpMatrix.clone();
        float[] eye = curCamEye == null ? new float[]{0f, 0f, 0f} : curCamEye.clone();
        return new CameraPoseSnapshot(
                smoothPivotX, smoothPivotY, smoothPivotZ,
                smoothYawDeg, smoothPitchDeg, smoothDist,
                eye[0], eye[1], eye[2], vp,
                seasonOverride, timeOfDay, crisisLevel, neutralClayMode);
    }
    private volatile float debugSplitRatio = 0.5f;
    private volatile int debugEffectStage = 8;
    private volatile int debugCityStage = 8;
    private volatile VisualEnvironmentState.WeatherMode debugWeatherOverride = VisualEnvironmentState.WeatherMode.DEFAULT;
    private volatile float debugFixedTimeSec = -1f;
    private volatile int lastBuiltCityStage = 8;
    private final float[] reflView = new float[16];
    private final float[] reflVp = new float[16];
    private final float[] reflEye = new float[3];
    private final float[] reflTarget = new float[3];
    private final FloatBuffer reflVpBuf = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer reflInvVpBuf = BufferUtils.createFloatBuffer(16);
    private final float[] reflInvVp = new float[16];

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean initialized = new AtomicBoolean(false);
    private final AtomicBoolean disposed = new AtomicBoolean(false);
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private final Object pauseLock = new Object();

    private final AtomicReference<ActiveGpuContextReport> gpuReportRef = new AtomicReference<>(ActiveGpuContextReport.empty());
    private final AtomicReference<RenderStats> statsRef = new AtomicReference<>(RenderStats.empty("LWJGL-OpenGL3.3"));
    private final AtomicReference<PendingEra> pendingEraRef = new AtomicReference<>();
    private final AtomicReference<GraphicsSettings> settingsRef = new AtomicReference<>(GraphicsSettings.defaults());

    private volatile String initFailureReason = "";
    private volatile int viewW = 1280, viewH = 720;
    private volatile float renderScale = 1.0f;
    private volatile int targetW = 1280, targetH = 720;
    private volatile boolean resizeRequested = false;
    private volatile boolean atlasMode = false;

    // Camera state
    private volatile float camPivotX = 0f, camPivotY = 0f, camPivotZ = 0f;
    private volatile float camYawDeg = 0f, camPitchDeg = -35f, camDist = 52f;
    private volatile float[] lastVpMatrix = identity();
    private volatile float[] lastEye = new float[]{0f, 32f, 48f};

    // Atmosphere & scenario state
    private volatile double crisisLevel = 0.2;
    private volatile String seasonOverride = null;
    private volatile float timeOfDay = 0.35f;
    private volatile String activeChapterId = "ch1";
    private volatile EraTheme activeTheme = EraTheme.OTTOMAN_GOLDEN;
    private volatile WarMapLayout.MapProfile activeProfile = WarMapLayout.MapProfile.OTTOMAN_GRAND;
    private volatile Map<String, HudSnapshot.RegionSnapshot> regions = Map.of();
    private volatile String focusRegion = "";
    private String lastArcChapterId = null;
    private String lastArcFocusRegion = null;

    private Thread glThread;
    private long window;
    private int skyProg, shadowProg, shadowInstProg, pbrProg, pbrInstProg, bannerProg, waterProg, particleProg, smokeProg, searchlightProg;
    private SkyLocs skyLocs;
    private int uShadowLs, uShadowModel, uShadowInstLs;
    private PbrLocs pbrLocs, pbrInstLocs, bannerLocs;
    private int uBannerPhase, uBannerColor;
    private WaterLocs waterLocs;
    private ParticleLocs particleLocs;
    private SmokeLocs smokeLocs;
    private int uSearchVp, uSearchModel, uSearchHeightMap, uSearchMaxH;

    private record SkyLocs(int invVp, int camPos, int sunDir, int sunColor, int top, int mid, int hor,
                           int time, int exposure, int cloudCov, int cloudDark, int starInt, int moonMode,
                           int hdrPipeline, int renderMode, int splitRatio, int viewportW) {}
    private record PbrLocs(int vp, int model, int lightSpace, int camPos, int sunDir, int sunColor,
                           int ambientSky, int ambientGround, int fogColor, int fogDensity, int fogHeightFalloff,
                           int exposure, int bloom, int shadowEnabled, int pointLightCount, int pointLightPos,
                           int pointLightCol, int useTex, int useNormalMap, int roughness, int metallic,
                           int albedoTex, int shadowMap, int normalMap, int roughMap, int heightMap,
                           int time, int materialMode, int eraId,
                           int hdrPipeline, int renderMode, int splitRatio, int viewportW, int effectStage,
                           int cloudCov, int windDir, int windSpeed, int wetness, int rainInt, int snowInt, int highSnow,
                           int thinTrans, int clipEnabled, int clipPlane, int neutralClay, int gxFeatureMask) {}
    private record WaterLocs(int vp, int camPos, int sunDir, int sunColor, int deep, int shallow,
                             int fogColor, int skyHor, int fogDensity, int time, int exposure,
                             int heightMap, int planarReflTex, int hasPlanarRefl,
                             int viewportW, int viewportH, int splitRatio, int effectStage,
                             int cloudCov, int windDir, int windSpeed, int rainInt,
                             int hdrPipeline, int renderMode, int waterMode,
                             int neutralClay, int gxFeatureMask,
                             int shipCount, int shipPos) {}
    private record ParticleLocs(int vp, int camRight, int camUp, int time, int windDir, int windSpeed, int kind,
                                int heightMap, int eraId, int highSnow) {}
    private record SmokeLocs(int vp, int camRight, int camUp, int origin, int time, int windDir, int windSpeed, int scale, int speed, int darkness) {}

    private int shadowFbo, shadowTex, activeShadowSize = 0;
    private int colorFbo, colorTex, depthRbo;
    private int msaaFbo, msaaColorRbo, msaaDepthRbo, activeMsaaSamples = 0;
    private int maxHardwareSamples = 0;
    private int pboWidth = 0, pboHeight = 0;
    private int[] pboIds = new int[4];
    private final long[] pboFences = new long[4];
    private int pboIndex = 0;
    private final boolean[] pboFlipped = new boolean[pboIds.length];
    private long readbackTotalNs = 0L, readbackCount = 0L, maxFenceStallNs = 0L;
    private volatile long staleSkippedFrames = 0L;
    private final double[] fxFrameTimes = new double[MAX_SAMPLES];
    private final double[] sortedFxBuf = new double[MAX_SAMPLES];
    private int fxSampleIdx = 0, fxSampleCount = 0;
    private long fxPresentedFrames = 0L, lastFxPresentNs = 0L, fxWindowStartNs = 0L;
    private final Object fxStatsLock = new Object();

    public record FxPresentationStats(
            long fxPresentedFrames,
            double fxPresentedFps,
            double fxPresentedP95Ms,
            double fxPresentedP99Ms,
            long staleSkippedFrames,
            double avgReadbackMs,
            double maxFenceStallMs,
            String bottleneckDiagnosis
    ) {
        public static FxPresentationStats empty() {
            return new FxPresentationStats(0, 0, 0, 0, 0, 0, 0, "UNMEASURED");
        }
    }

    private final AtomicReference<FxPresentationStats> fxStatsRef = new AtomicReference<>(FxPresentationStats.empty());
    public FxPresentationStats getFxPresentationStats() { return fxStatsRef.get(); }

    private volatile FrameTrial currentTrial;
    private final FrameTrial.Timer trialTimer = new FrameTrial.Timer();

    public void beginFrameTrial() {
        currentTrial = new FrameTrial();
    }

    public FrameTrial.Result endFrameTrial() {
        FrameTrial trial = currentTrial;
        currentTrial = null;
        return trial == null ? null : trial.finish();
    }

    private record FrameTarget(PixelBuffer<IntBuffer> pb, IntBuffer fxBuf, FrameMailbox<IntBuffer> mailbox, int w, int h) {}
    private static final boolean HDR_DISABLED = Boolean.parseBoolean(System.getProperty("vatan.hdr.disable", "false"));
    private final AtomicReference<AnimationTimer> fxPresentTimerRef = new AtomicReference<>();
    private final AtomicReference<FrameTarget> frameTargetRef = new AtomicReference<>();
    private final Object pixelCopyLock = new Object();

    private int terrainTex = 0, terrainNormalTex = 0, terrainRoughTex = 0, terrainHeightTex = 0;
    private int skyVao = 0, particleVao = 0, smokeVao = 0;
    private MeshGpu archMesh, roadMesh, distantSkirtMesh, waterMesh, shipMesh, bannerMesh, searchlightMesh, campaignArcMesh;
    private MeshGpu amasyaRiverMesh, reactiveStaticMesh, reactiveCartMesh;
    private SettlementLayerBuilder.AmasyaRiverPatch amasyaPatch = null;
    private SettlementLayerBuilder.ReactiveProps reactiveProps = null;
    private final Map<Historical3DAssetBuilder.TreeSpecies, InstancedForestGpu> forestSpeciesMeshes =
            new EnumMap<>(Historical3DAssetBuilder.TreeSpecies.class);
    private List<LivingWorldSceneBuilder.ShipActor> ships = List.of();
    private List<LivingWorldSceneBuilder.BannerActor> banners = List.of();
    private List<LivingWorldSceneBuilder.CampfireGlow> campfires = List.of();
    private List<LivingWorldSceneBuilder.SmokeAnchor> smokeAnchors = List.of();
    private List<LivingWorldSceneBuilder.SearchlightCone> searchlights = List.of();
    private List<TerrainChunkGpu> terrainChunks = new ArrayList<>();
    private TerrainGrid activeGrid = null;
    private String loadedRendererHint = "gl";

    private volatile boolean resetStatsFlag = false;
    private volatile long lastLoadTimeMs = 0L;
    private volatile String activeRegionSnapshotKey = "";
    private int activePointLightCount = 0;
    private volatile GpuDiscoveryService.GpuSelectionPlan selectionPlan;
    private String actualVendor = "Unknown", actualRenderer = "Unknown", actualGlVersion = "Unknown";
    private volatile NvmlTelemetryBridge.NvmlSample cachedNvmlSample = null;
    private Thread nvmlThread;
    private final AtomicBoolean nvmlRunning = new AtomicBoolean(false);
    private boolean arbRobustnessSupported = false;
    private int glErrorLogCount = 0;
    private static final int MAX_GL_ERROR_LOGS = 16;
    private static final boolean GL_DEBUG_LOGS = Boolean.parseBoolean(System.getProperty("vatan.gl.debug", "false"));
    private static final boolean NVML_DISABLED = Boolean.parseBoolean(System.getProperty("vatan.nvml.disable", "false"));

    private record PendingEra(String chapterId, WarMapLayout.MapProfile profile, EraTheme theme,
                              TerrainGrid grid, String textureResource) {}
    private record MeshGpu(int vao, int indexCount) {}
    private record InstancedForestGpu(int vao, int indexCount, int instanceCount) {}
    private record TerrainChunkGpu(int vao, int[] lodCounts, int[] lodOffsets,
                                   float minX, float minY, float minZ, float maxX, float maxY, float maxZ,
                                   float centerX, float centerZ) {}

    public LwjglOffscreenRenderer() {
        outputView.setPreserveRatio(false);
        outputView.setSmooth(true);
        outputView.setMouseTransparent(true);
    }

    @Override
    public String name() {
        return "LWJGL-OpenGL3.3";
    }

    @Override
    public ImageView getOutputView() {
        return outputView;
    }

    @Override
    public void setAtlasMode(boolean atlasMode) {
        this.atlasMode = atlasMode;
    }

    @Override
    public boolean initialize(int width, int height, GraphicsSettings settings) {
        if (initialized.get()) return true;
        if (disposed.get()) return false;
        GraphicsSettings gs = settings == null ? GraphicsSettings.defaults() : settings;
        settingsRef.set(gs);
        viewW = Math.max(320, width);
        viewH = Math.max(200, height);
        renderScale = (float) gs.clampedRenderScale();
        targetW = clampDim(Math.round(viewW * renderScale));
        targetH = clampDim(Math.round(viewH * renderScale));
        outputView.setFitWidth(viewW);
        outputView.setFitHeight(viewH);

        List<GpuAdapterInfo> adapters = GpuDiscoveryService.enumerateAdapters();
        selectionPlan = GpuDiscoveryService.selectTargetAdapter(adapters, gs.gpuPreference(), gs.manualGpuId());

        CountDownLatch latch = new CountDownLatch(1);
        running.set(true);
        glThread = new Thread(() -> glLoop(latch), "vatan-gl-renderer");
        glThread.setDaemon(true);
        glThread.start();
        try {
            boolean done = latch.await(8, TimeUnit.SECONDS);
            if (!done) {
                initFailureReason = "OpenGL context başlatma zaman aşımına uğradı.";
                running.set(false);
                return false;
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            initFailureReason = "OpenGL context başlatma kesildi.";
            running.set(false);
            return false;
        }
        return initialized.get();
    }

    @Override
    public void resize(int width, int height) {
        int nw = Math.max(320, width);
        int nh = Math.max(200, height);
        if (nw == viewW && nh == viewH) return;
        viewW = nw;
        viewH = nh;
        outputView.setFitWidth(nw);
        outputView.setFitHeight(nh);
        targetW = clampDim(Math.round(nw * renderScale));
        targetH = clampDim(Math.round(nh * renderScale));
        resizeRequested = true;
    }

    @Override
    public void loadEra(String chapterId, WarMapLayout.MapProfile profile, EraTheme theme,
                        TerrainGrid grid, String textureResource) {
        activeChapterId = chapterId == null ? "ch1" : chapterId;
        activeProfile = profile == null ? WarMapLayout.MapProfile.OTTOMAN_GRAND : profile;
        activeTheme = theme == null ? EraTheme.OTTOMAN_GOLDEN : theme;
        pendingEraRef.set(new PendingEra(activeChapterId, activeProfile, activeTheme, grid, textureResource));
        wakeGl();
    }

    @Override
    public void setCamera(float pivotX, float pivotY, float pivotZ, float yawDeg, float pitchDeg, float distance) {
        if (approachController.isActive()) return;
        this.directCameraLock = false;
        this.camPivotX = pivotX;
        this.camPivotY = pivotY;
        this.camPivotZ = pivotZ;
        this.camYawDeg = yawDeg;
        this.camPitchDeg = pitchDeg;
        this.camDist = distance;
    }

    /** Zero-damping exact camera lock for deterministic RC1/RC2/split-screen captures. */
    public void setCameraDirect(float pivotX, float pivotY, float pivotZ, float yawDeg, float pitchDeg, float distance) {
        approachController.skip();
        this.camPivotX = pivotX;
        this.camPivotY = pivotY;
        this.camPivotZ = pivotZ;
        this.camYawDeg = yawDeg;
        this.camPitchDeg = pitchDeg;
        this.camDist = distance;
        this.directCameraLock = true;
        this.camSnapped = false;
        this.motionHistoryValid = false;
        wakeGl();
    }

    public float getCurrentCameraDistance() {
        return smoothDist;
    }

    /** Read-only world decision reactivity state (FAZ 9). Idempotent & never mutates gameplay. */
    public void setDecisionState(WorldDecisionVisualState next) {
        if (next.equals(decisionState)) return;
        this.decisionState = next;
        wakeGl();
    }

    /** Dev-only diagnostic toggles for Ref #1/#2/#3/#4 inspection & deterministic comparison captures. */
    public void setRenderDebugOptions(String mode, double splitRatio, int effectStage, int cityStage,
                                      String weatherOverride, double fixedTimeSec) {
        this.debugRenderMode = RenderDebugMode.fromString(mode);
        this.debugSplitRatio = (float) Math.max(0.0, Math.min(1.0, splitRatio));
        this.debugEffectStage = (effectStage <= 0 || effectStage > 8) ? 8 : effectStage;
        this.debugCityStage = (cityStage <= 0 || cityStage > 8) ? 8 : cityStage;
        this.debugWeatherOverride = VisualEnvironmentState.WeatherMode.fromString(weatherOverride);
        this.debugFixedTimeSec = (float) fixedTimeSec;
        this.motionHistoryValid = false;
        wakeGl();
    }

    public boolean triggerApproachIfFirst(String eventId, String regionName, boolean reduceMotion) {
        boolean started = approachController.triggerIfFirst(eventId, regionName, activeProfile, activeGrid, reduceMotion);
        CinematicApproachController.CameraPose target = approachController.targetPose();
        if (!started && reduceMotion && target != null) {
            setCameraDirect(target.pivotX(), target.pivotY(), target.pivotZ(), target.yawDeg(), target.pitchDeg(), target.dist());
        }
        this.motionHistoryValid = false;
        wakeGl();
        return started;
    }

    public void skipApproach() {
        CinematicApproachController.CameraPose target = approachController.skip();
        if (target != null) {
            setCameraDirect(target.pivotX(), target.pivotY(), target.pivotZ(), target.yawDeg(), target.pitchDeg(), target.dist());
        }
    }

    public boolean isApproachActive() {
        return approachController.isActive();
    }

    public void setApproachSkipListener(Runnable onSkipped) {
        approachController.setOnSkipCallback(onSkipped);
    }

    @Override
    public void setRegionStates(Map<String, HudSnapshot.RegionSnapshot> regions, String focusRegion) {
        this.regions = regions == null ? Map.of() : new LinkedHashMap<>(regions);
        this.focusRegion = focusRegion == null ? "" : focusRegion;
        this.activeRegionSnapshotKey = "";
    }

    @Override
    public void resetSessionState() {
        sessionResetRequested.set(true);
        wakeGl();
    }

    @Override
    public void setAtmosphere(double crisisLevel, String seasonOverride, float timeOfDayNormalized) {
        this.crisisLevel = Math.max(0.0, Math.min(1.0, crisisLevel));
        this.seasonOverride = seasonOverride;
        this.timeOfDay = Math.max(0f, Math.min(1f, timeOfDayNormalized));
    }

    @Override
    public void applySettings(GraphicsSettings settings) {
        if (settings == null) return;
        GraphicsSettings prev = settingsRef.getAndSet(settings);
        float newScale = (float) settings.clampedRenderScale();
        if (Math.abs(newScale - renderScale) > 0.01f) {
            renderScale = newScale;
            targetW = clampDim(Math.round(viewW * renderScale));
            targetH = clampDim(Math.round(viewH * renderScale));
            resizeRequested = true;
        }
        if (prev == null || prev.quality() != settings.quality() || Math.abs(prev.foliageDensity() - settings.foliageDensity()) > 0.05) {
            PendingEra cur = pendingEraRef.get();
            if (cur != null) wakeGl();
            else activeRegionSnapshotKey = "REBUILD_FOREST";
        }
        wakeGl();
    }

    @Override
    public void setPaused(boolean p) {
        if (paused.getAndSet(p) != p) wakeGl();
    }

    private void wakeGl() {
        synchronized (pauseLock) {
            pauseLock.notifyAll();
        }
    }

    @Override
    public void resetStats() {
        resetStatsFlag = true;
    }

    @Override
    public boolean isInitialized() {
        return initialized.get();
    }

    @Override
    public String getInitFailureReason() {
        return initFailureReason;
    }

    @Override
    public ActiveGpuContextReport getGpuContextReport() {
        return gpuReportRef.get();
    }

    @Override
    public RenderStats getRenderStats() {
        return statsRef.get();
    }

    @Override
    public double[] projectWorldPoint(double wx, double wy, double wz, double vW, double vH) {
        return computeProjectedPoint(lastVpMatrix, wx, wy, wz, vW, vH);
    }

    /** Pure math helper exposed for unit testing asymmetric frustum projection. */
    public static double[] computeProjectedPoint(float[] vp, double wx, double wy, double wz, double vW, double vH) {
        double[] out = new double[2];
        return projectPointInto(vp, wx, wy, wz, vW, vH, out) ? out : null;
    }

    /** Zero-allocation frustum projection into caller-provided {@code out[2]}. */
    static boolean projectPointInto(float[] vp, double wx, double wy, double wz, double vW, double vH, double[] out) {
        if (vp == null || vp.length < 16 || vW <= 0 || vH <= 0 || out == null || out.length < 2) return false;
        double cx = vp[0] * wx + vp[4] * wy + vp[8] * wz + vp[12];
        double cy = vp[1] * wx + vp[5] * wy + vp[9] * wz + vp[13];
        double cw = vp[3] * wx + vp[7] * wy + vp[11] * wz + vp[15];
        if (cw <= 0.1) return false;
        double ndcX = cx / cw;
        double ndcY = cy / cw;
        if (ndcX < -1.15 || ndcX > 1.15 || ndcY < -1.15 || ndcY > 1.15) return false;
        out[0] = (ndcX * 0.5 + 0.5) * vW;
        out[1] = (1.0 - (ndcY * 0.5 + 0.5)) * vH;
        return true;
    }

    /** Pure math helper exposed for unit testing gameplay vs atlas projection matrices. */
    public static float[] buildViewProjection(float pivotX, float pivotY, float pivotZ,
                                              float yawDeg, float pitchDeg, float dist,
                                              float aspect, boolean atlasMode) {
        float[] proj = new float[16], view = new float[16], vp = new float[16];
        double yawRad = Math.toRadians(yawDeg);
        double pitchRad = Math.toRadians(Math.max(-80f, Math.min(-12f, pitchDeg)));
        float horiz = (float) (Math.cos(pitchRad) * dist);
        float[] eye = {
                pivotX + (float) (Math.sin(yawRad) * horiz),
                Math.max(4.0f, pivotY + (float) (Math.sin(-pitchRad) * dist)),
                pivotZ + (float) (Math.cos(yawRad) * horiz)
        };
        perspectiveInto(proj, (float) Math.toRadians(DEFAULT_FOV_DEG), aspect, DEFAULT_NEAR, DEFAULT_FAR,
                atlasMode ? 0.0f : GAMEPLAY_FRUSTUM_SHIFT_Y);
        lookAtInto(view, eye, new float[]{pivotX, pivotY, pivotZ}, new float[]{0f, 1f, 0f});
        multiplyInto(vp, proj, view);
        return vp;
    }

    @Override
    public void dispose() {
        if (!disposed.compareAndSet(false, true)) return;
        running.set(false);
        wakeGl();
        Thread t = glThread;
        if (t != null && t.isAlive() && t != Thread.currentThread()) {
            try { t.join(2500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
        }
        Platform.runLater(() -> {
            stopFxPresentTimer();
            outputView.setImage(null);
        });
    }

    private void stopFxPresentTimer() {
        AnimationTimer prev = fxPresentTimerRef.getAndSet(null);
        if (prev != null) prev.stop();
    }

    private void glLoop(CountDownLatch initLatch) {
        GLFWErrorCallback errCb = null;
        try {
            errCb = GLFWErrorCallback.createPrint(System.err);
            errCb.set();
            if (!glfwInit()) {
                initFailureReason = "GLFW başlatılamadı.";
                initLatch.countDown();
                return;
            }
            glfwDefaultWindowHints();
            glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
            glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
            glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
            glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 3);
            glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
            glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

            window = glfwCreateWindow(16, 16, "VATAN-GL", MemoryUtil.NULL, MemoryUtil.NULL);
            if (window == MemoryUtil.NULL) {
                initFailureReason = "OpenGL 3.3 Core bağlamı oluşturulamadı.";
                glfwTerminate();
                initLatch.countDown();
                return;
            }
            glfwMakeContextCurrent(window);
            glfwSwapInterval(0);
            GL.createCapabilities();

            actualVendor = safeStr(glGetString(GL_VENDOR));
            actualRenderer = safeStr(glGetString(GL_RENDERER));
            actualGlVersion = safeStr(glGetString(GL_VERSION));
            // Include driver/GL version so shader binaries are invalidated on driver upgrades or rollbacks.
            loadedRendererHint = actualRenderer + "|" + actualGlVersion;
            try {
                arbRobustnessSupported = GL.getCapabilities().GL_ARB_robustness;
            } catch (Throwable ignored) {
                arbRobustnessSupported = false;
            }
            System.err.println("[VATAN-GL] Context initialized: " + actualRenderer + " | " + actualGlVersion
                    + " | arbRobustness=" + arbRobustnessSupported);
            startNvmlSamplerIfNvidia();

            glEnable(GL_DEPTH_TEST);
            glEnable(GL_CULL_FACE);
            try { maxHardwareSamples = Math.max(0, glGetInteger(GL_MAX_SAMPLES)); } catch (Throwable ignored) { maxHardwareSamples = 0; }
            idBuf.clear(); idBuf.put(identity()).flip();

            // Compile & cache shaders (SHA-256)
            skyProg = shaderCache.getOrCompile("sky_rc2", AtmosphericSkyPass.SKY_VS, AtmosphericSkyPass.SKY_FS, loadedRendererHint, globalRegistry);
            shadowProg = shaderCache.getOrCompile("shadow_rc2", LivingWorldShaders.SHADOW_VS, LivingWorldShaders.SHADOW_FS, loadedRendererHint, globalRegistry);
            shadowInstProg = shaderCache.getOrCompile("shadow_inst_rc2", LivingWorldShaders.SHADOW_INST_VS, LivingWorldShaders.SHADOW_FS, loadedRendererHint, globalRegistry);
            pbrProg = shaderCache.getOrCompile("pbr_rc2", LivingWorldShaders.PBR_VS, LivingWorldShaders.PBR_FS, loadedRendererHint, globalRegistry);
            pbrInstProg = shaderCache.getOrCompile("pbr_inst_rc2", LivingWorldShaders.PBR_INST_VS, LivingWorldShaders.PBR_FS, loadedRendererHint, globalRegistry);
            bannerProg = shaderCache.getOrCompile("banner_rc2", LivingWorldShaders.BANNER_VS, LivingWorldShaders.PBR_FS, loadedRendererHint, globalRegistry);
            waterProg = shaderCache.getOrCompile("water_rc2", LivingWorldShaders.WATER_VS, LivingWorldShaders.WATER_FS, loadedRendererHint, globalRegistry);
            particleProg = shaderCache.getOrCompile("particle_rc2", LivingWorldShaders.PARTICLE_VS, LivingWorldShaders.PARTICLE_FS, loadedRendererHint, globalRegistry);
            smokeProg = shaderCache.getOrCompile("smoke_rc2", LivingWorldShaders.SMOKE_VS, LivingWorldShaders.SMOKE_FS, loadedRendererHint, globalRegistry);
            searchlightProg = shaderCache.getOrCompile("searchlight_rc2", LivingWorldShaders.SEARCHLIGHT_VS, LivingWorldShaders.SEARCHLIGHT_FS, loadedRendererHint, globalRegistry);
            hdrPass.initShaders(shaderCache, loadedRendererHint);

            // Cache all uniform locations once
            skyLocs = new SkyLocs(
                    glGetUniformLocation(skyProg, "uInvVP"),
                    glGetUniformLocation(skyProg, "uCamPos"),
                    glGetUniformLocation(skyProg, "uSunDir"),
                    glGetUniformLocation(skyProg, "uSunColor"),
                    glGetUniformLocation(skyProg, "uTop"),
                    glGetUniformLocation(skyProg, "uMid"),
                    glGetUniformLocation(skyProg, "uHor"),
                    glGetUniformLocation(skyProg, "uTime"),
                    glGetUniformLocation(skyProg, "uExposure"),
                    glGetUniformLocation(skyProg, "uCloudCov"),
                    glGetUniformLocation(skyProg, "uCloudDark"),
                    glGetUniformLocation(skyProg, "uStarInt"),
                    glGetUniformLocation(skyProg, "uMoonMode"),
                    glGetUniformLocation(skyProg, "uHdrPipeline"),
                    glGetUniformLocation(skyProg, "uRenderMode"),
                    glGetUniformLocation(skyProg, "uSplitRatio"),
                    glGetUniformLocation(skyProg, "uViewportW"));
            uShadowLs = glGetUniformLocation(shadowProg, "uLightSpace");
            uShadowModel = glGetUniformLocation(shadowProg, "uModel");
            uShadowInstLs = glGetUniformLocation(shadowInstProg, "uLightSpace");
            pbrLocs = cachePbrLocs(pbrProg);
            pbrInstLocs = cachePbrLocs(pbrInstProg);
            bannerLocs = cachePbrLocs(bannerProg);
            uBannerPhase = glGetUniformLocation(bannerProg, "uPhase");
            uBannerColor = glGetUniformLocation(bannerProg, "uBannerColor");
            waterLocs = new WaterLocs(
                    glGetUniformLocation(waterProg, "uVP"),
                    glGetUniformLocation(waterProg, "uCamPos"),
                    glGetUniformLocation(waterProg, "uSunDir"),
                    glGetUniformLocation(waterProg, "uSunColor"),
                    glGetUniformLocation(waterProg, "uDeep"),
                    glGetUniformLocation(waterProg, "uShallow"),
                    glGetUniformLocation(waterProg, "uFogColor"),
                    glGetUniformLocation(waterProg, "uSkyHor"),
                    glGetUniformLocation(waterProg, "uFogDensity"),
                    glGetUniformLocation(waterProg, "uTime"),
                    glGetUniformLocation(waterProg, "uExposure"),
                    glGetUniformLocation(waterProg, "uHeightMap"),
                    glGetUniformLocation(waterProg, "uPlanarReflTex"),
                    glGetUniformLocation(waterProg, "uHasPlanarRefl"),
                    glGetUniformLocation(waterProg, "uViewportW"),
                    glGetUniformLocation(waterProg, "uViewportH"),
                    glGetUniformLocation(waterProg, "uSplitRatio"),
                    glGetUniformLocation(waterProg, "uEffectStage"),
                    glGetUniformLocation(waterProg, "uCloudCov"),
                    glGetUniformLocation(waterProg, "uWindDir"),
                    glGetUniformLocation(waterProg, "uWindSpeed"),
                    glGetUniformLocation(waterProg, "uRainIntensity"),
                    glGetUniformLocation(waterProg, "uHdrPipeline"),
                    glGetUniformLocation(waterProg, "uRenderMode"),
                    glGetUniformLocation(waterProg, "uWaterMode"),
                    glGetUniformLocation(waterProg, "uNeutralClay"),
                    glGetUniformLocation(waterProg, "uGxFeatureMask"),
                    glGetUniformLocation(waterProg, "uShipCount"),
                    glGetUniformLocation(waterProg, "uShipPos"));
            particleLocs = new ParticleLocs(
                    glGetUniformLocation(particleProg, "uVP"),
                    glGetUniformLocation(particleProg, "uCamRight"),
                    glGetUniformLocation(particleProg, "uCamUp"),
                    glGetUniformLocation(particleProg, "uTime"),
                    glGetUniformLocation(particleProg, "uWindDir"),
                    glGetUniformLocation(particleProg, "uWindSpeed"),
                    glGetUniformLocation(particleProg, "uKind"),
                    glGetUniformLocation(particleProg, "uHeightMap"),
                    glGetUniformLocation(particleProg, "uEraId"),
                    glGetUniformLocation(particleProg, "uHighSnow"));
            smokeLocs = new SmokeLocs(
                    glGetUniformLocation(smokeProg, "uVP"),
                    glGetUniformLocation(smokeProg, "uCamRight"),
                    glGetUniformLocation(smokeProg, "uCamUp"),
                    glGetUniformLocation(smokeProg, "uOrigin"),
                    glGetUniformLocation(smokeProg, "uTime"),
                    glGetUniformLocation(smokeProg, "uWindDir"),
                    glGetUniformLocation(smokeProg, "uWindSpeed"),
                    glGetUniformLocation(smokeProg, "uScale"),
                    glGetUniformLocation(smokeProg, "uSpeed"),
                    glGetUniformLocation(smokeProg, "uDarkness"));
            uSearchVp = glGetUniformLocation(searchlightProg, "uVP");
            uSearchModel = glGetUniformLocation(searchlightProg, "uModel");
            uSearchHeightMap = glGetUniformLocation(searchlightProg, "uHeightMap");
            uSearchMaxH = glGetUniformLocation(searchlightProg, "uMaxTerrainH");

            skyVao = globalRegistry.trackVao(glGenVertexArrays());
            particleVao = globalRegistry.trackVao(glGenVertexArrays());
            smokeVao = globalRegistry.trackVao(glGenVertexArrays());
            waterMesh = buildExtendedOceanGpu();
            bannerMesh = uploadMesh(Historical3DAssetBuilder.buildBannerClothMesh(1.35f, 0.72f, 8, 0.80f, 0.14f, 0.14f), globalRegistry);

            activeMsaaSamples = clampMsaa(settingsRef.get().antiAliasing());
            rebuildRenderTargets(targetW, targetH);
            ensureShadowTarget(Math.max(0, settingsRef.get().shadowResolution()));
            updateGpuContextReport();

            initialized.set(true);
            com.vatan.ui.fx.GamepadBridge.setGlfwActive(true);
            initLatch.countDown();

            double[] frameTimes = new double[MAX_SAMPLES];
            int sampleIdx = 0, sampleCount = 0;
            long animStartNs = System.nanoTime();
            long windowStartNs = animStartNs;
            long framesInWindow = 0, lastTelemetryNs = 0L, lastFrameNs = animStartNs, nextFrameDeadlineNs = animStartNs;
            PendingEra currentLoadedEra = null;
            GraphicsQuality lastForestQuality = null;
            double lastForestDensity = -1.0;

            java.util.function.LongToIntFunction waitForReadback = this::waitForOldestReadback;
            while (running.get()) {
                com.vatan.ui.fx.GamepadBridge.pollOnGlThread();

                if (paused.get() && pendingEraRef.get() == null) {
                    synchronized (pauseLock) {
                        if (paused.get() && running.get() && pendingEraRef.get() == null) {
                            try { pauseLock.wait(120); } catch (InterruptedException ignored) { }
                        }
                    }
                    long wakeNs = System.nanoTime();
                    lastFrameNs = wakeNs;
                    nextFrameDeadlineNs = wakeNs;
                    continue;
                }

                if (!readbackAvailable(pboFences, pboIndex, waitForReadback)) continue;
                long frameStartNs = System.nanoTime();
                double dtSec = Math.min(0.1, Math.max(0.0005, (frameStartNs - lastFrameNs) / 1_000_000_000.0));
                if (resetStatsFlag) {
                    resetStatsFlag = false;
                    sampleIdx = 0; sampleCount = 0; framesInWindow = 0;
                    windowStartNs = frameStartNs; nextFrameDeadlineNs = frameStartNs;
                    readbackTotalNs = 0L; readbackCount = 0L; maxFenceStallNs = 0L; staleSkippedFrames = 0L;
                    synchronized (fxStatsLock) {
                        fxSampleIdx = 0; fxSampleCount = 0; fxPresentedFrames = 0L;
                        lastFxPresentNs = 0L; fxWindowStartNs = frameStartNs;
                    }
                    camSnapped = false;
                }

                FrameTrial trial = currentTrial;
                long cpuStart = trial == null ? -1 : trial.cpuNow();
                long gpuNs = trialTimer.begin(trial);
                GraphicsSettings gs = settingsRef.get();
                int wantedMsaa = clampMsaa(gs.antiAliasing());
                if (resizeRequested || wantedMsaa != activeMsaaSamples) {
                    resizeRequested = false;
                    activeMsaaSamples = wantedMsaa;
                    rebuildRenderTargets(targetW, targetH);
                }
                ensureShadowTarget(gs.shadowResolution());

                PendingEra nextEra = pendingEraRef.getAndSet(null);
                boolean resetSession = sessionResetRequested.getAndSet(false);
                if (nextEra != null) {
                    boolean chapterChanged = currentLoadedEra != null
                            && !Objects.equals(currentLoadedEra.chapterId, nextEra.chapterId);
                    if (resetSession || chapterChanged) {
                        approachController.resetHistory();
                        prevWetness = 0f;
                        lastReflHasState = false;
                        lastReflCrisis = Double.NaN;
                        planarReflection.markInvalid();
                    }
                    long load0 = System.nanoTime();
                    uploadEraResources(nextEra, gs);
                    currentLoadedEra = nextEra;
                    lastForestQuality = gs.quality();
                    lastForestDensity = gs.foliageDensity();
                    lastArcChapterId = null;
                    lastArcFocusRegion = null;
                    lastLoadTimeMs = Math.round((System.nanoTime() - load0) / 1_000_000.0);
                    camSnapped = false;
                } else if (resetSession) {
                    approachController.resetHistory();
                    prevWetness = 0f;
                    lastReflHasState = false;
                    lastReflCrisis = Double.NaN;
                    planarReflection.markInvalid();
                } else if (currentLoadedEra != null
                        && (lastForestQuality != gs.quality() || Math.abs(lastForestDensity - gs.foliageDensity()) > 0.05)) {
                    rebuildForestOnly(currentLoadedEra, gs);
                    lastForestQuality = gs.quality();
                    lastForestDensity = gs.foliageDensity();
                }

                if ("REBUILD_FOREST".equals(activeRegionSnapshotKey)) {
                    activeRegionSnapshotKey = "";
                    if (currentLoadedEra != null) rebuildForestOnly(currentLoadedEra, gs);
                }

                // Rebuild GL campaign march arc only when chapter or focus changes (zero per-frame String alloc)
                String curChapterId = activeChapterId;
                String curFocus = focusRegion == null ? "" : focusRegion;
                if (!atlasMode && activeGrid != null
                        && (!Objects.equals(curChapterId, lastArcChapterId) || !Objects.equals(curFocus, lastArcFocusRegion))) {
                    lastArcChapterId = curChapterId;
                    lastArcFocusRegion = curFocus;
                    disposeRegistry(arcRegistry);
                    campaignArcMesh = null;
                    String hq = WarMapLayout.primaryHqFor(curChapterId);
                    EraWorldBuilder.MeshCpuData arcData = LivingWorldSceneBuilder.buildCampaignArcMesh(hq, curFocus, activeProfile, activeGrid);
                    if (arcData != null && arcData.triangleCount() > 0) {
                        campaignArcMesh = uploadMesh(arcData, arcRegistry);
                    }
                }

                // Rebuild city geometry cleanly when dev --rc2-city-stage changes
                if (currentLoadedEra != null && debugCityStage != lastBuiltCityStage) {
                    lastBuiltCityStage = debugCityStage;
                    uploadEraResources(currentLoadedEra, gs);
                }

                WorldDecisionVisualState frameDecision = decisionState;
                if (currentLoadedEra == null || !frameDecision.chapterId().equals(currentLoadedEra.chapterId)) {
                    frameDecision = WorldDecisionVisualState.EMPTY;
                }
                if (frameDecision != uploadedDecision && currentLoadedEra != null && activeGrid != null) {
                    String wantedReactKey = frameDecision.visualKey();
                    if (!wantedReactKey.equals(lastReactiveKey)) {
                        rebuildReactiveProps(frameDecision, currentLoadedEra.profile);
                        lastReactiveKey = wantedReactKey;
                    }
                    uploadedDecision = frameDecision;
                }

                float liveTimeSec = (frameStartNs - animStartNs) / 1_000_000_000.0f;
                int eraId = eraIdFor(activeChapterId);
                VisualEnvironmentState env = VisualEnvironmentState.compute(
                        activeChapterId, crisisLevel, seasonOverride, timeOfDay,
                        debugWeatherOverride, liveTimeSec, debugFixedTimeSec,
                        prevWetness, (float) dtSec, debugRenderMode, debugSplitRatio,
                        debugEffectStage, debugCityStage);
                prevWetness = env.wetness();
                float timeSec = env.effectiveTimeSec();

                String envSeason = env.season();
                float envTod = env.timeOfDay();
                if (cachedLit == null
                        || !Objects.equals(curChapterId, cachedLitChapter)
                        || activeTheme != cachedLitTheme
                        || Double.compare(crisisLevel, cachedLitCrisis) != 0
                        || !Objects.equals(envSeason, cachedLitSeason)
                        || Float.compare(envTod, cachedLitTod) != 0) {
                    cachedLit = EraWorldBuilder.lightingFor(curChapterId, activeTheme, crisisLevel, envSeason, envTod);
                    cachedLitChapter = curChapterId;
                    cachedLitTheme = activeTheme;
                    cachedLitCrisis = crisisLevel;
                    cachedLitSeason = envSeason;
                    cachedLitTod = envTod;
                }
                EraWorldBuilder.EraLighting lit = cachedLit;

                boolean rainHigh = env.rainIntensity() > 0.35f;
                if (cachedSkyCfg == null
                        || !Objects.equals(curChapterId, cachedSkyChapter)
                        || Double.compare(crisisLevel, cachedSkyCrisis) != 0
                        || !Objects.equals(envSeason, cachedSkySeason)
                        || rainHigh != cachedSkyRainHigh) {
                    cachedSkyCfg = rainHigh
                            ? RAIN_SKY_CONFIG
                            : AtmosphericSkyPass.configForChapter(curChapterId, crisisLevel, envSeason);
                    cachedSkyChapter = curChapterId;
                    cachedSkyCrisis = crisisLevel;
                    cachedSkySeason = envSeason;
                    cachedSkyRainHigh = rainHigh;
                }
                AtmosphericSkyPass.SkyConfig skyCfg = cachedSkyCfg;

                updatePointLights(timeSec);
                int drawCalls = 0, tris = 0, culledChunks = 0;

                // Cinematic Amasya first-approach spline (6-9s skippable; plays once per event!)
                float approachBlurStrength = 0f;
                CinematicApproachController.CameraPose appPose = approachController.update((float) dtSec);
                if (appPose != null) {
                    smoothPivotX = appPose.pivotX(); smoothPivotY = appPose.pivotY(); smoothPivotZ = appPose.pivotZ();
                    smoothYawDeg = appPose.yawDeg(); smoothPitchDeg = appPose.pitchDeg(); smoothDist = appPose.dist();
                    camPivotX = smoothPivotX; camPivotY = smoothPivotY; camPivotZ = smoothPivotZ;
                    camYawDeg = smoothYawDeg; camPitchDeg = smoothPitchDeg; camDist = smoothDist;
                    camSnapped = true;
                    approachBlurStrength = appPose.blurStrength();
                } else if (directCameraLock || !camSnapped) {
                    smoothPivotX = camPivotX; smoothPivotY = camPivotY; smoothPivotZ = camPivotZ;
                    smoothYawDeg = camYawDeg; smoothPitchDeg = camPitchDeg; smoothDist = camDist;
                    camSnapped = true;
                } else {
                    float alpha = (float) (1.0 - Math.exp(-dtSec * 14.0));
                    smoothPivotX += (camPivotX - smoothPivotX) * alpha;
                    smoothPivotY += (camPivotY - smoothPivotY) * alpha;
                    smoothPivotZ += (camPivotZ - smoothPivotZ) * alpha;
                    smoothYawDeg += (camYawDeg - smoothYawDeg) * alpha;
                    smoothPitchDeg += (camPitchDeg - smoothPitchDeg) * alpha;
                    smoothDist += (camDist - smoothDist) * alpha;
                }

                // Compute optional camera-velocity blur ONLY during cinematic approach (0 in pan/reading!)
                float motionVelX = 0f, motionVelY = 0f;
                if (motionHistoryValid && approachBlurStrength > 0.002f) {
                    motionVelX = (smoothYawDeg - prevCamYaw) * 0.008f;
                    motionVelY = (smoothPitchDeg - prevCamPitch) * 0.008f + (smoothDist - prevCamDist) * 0.003f;
                } else {
                    approachBlurStrength = 0f;
                }
                prevCamYaw = smoothYawDeg; prevCamPitch = smoothPitchDeg; prevCamDist = smoothDist;
                motionHistoryValid = true;

                // True 3D camera VP with asymmetric vertical frustum shift (lifts hero to screenY = 41%!)
                double yawRad = Math.toRadians(smoothYawDeg);
                double pitchRad = Math.toRadians(Math.max(-80f, Math.min(-12f, smoothPitchDeg)));
                float horiz = (float) (Math.cos(pitchRad) * smoothDist);
                curCamEye[0] = smoothPivotX + (float) (Math.sin(yawRad) * horiz);
                curCamEye[1] = Math.max(4.0f, smoothPivotY + (float) (Math.sin(-pitchRad) * smoothDist));
                curCamEye[2] = smoothPivotZ + (float) (Math.cos(yawRad) * horiz);
                curCamTarget[0] = smoothPivotX; curCamTarget[1] = smoothPivotY; curCamTarget[2] = smoothPivotZ;
                float shiftY = atlasMode ? 0.0f : GAMEPLAY_FRUSTUM_SHIFT_Y;
                perspectiveInto(curProj, (float) Math.toRadians(DEFAULT_FOV_DEG),
                        (float) pboWidth / Math.max(1, pboHeight), DEFAULT_NEAR, DEFAULT_FAR, shiftY);
                lookAtInto(curView, curCamEye, curCamTarget, curUpVec);
                multiplyInto(curVp, curProj, curView);
                invertInto(curInvVp, curVp);
                System.arraycopy(curVp, 0, lastVpMatrix, 0, 16);
                System.arraycopy(curCamEye, 0, lastEye, 0, 3);
                frustum.extractFromColumnMajorVp(curVp);

                // Texel-snapped directional shadow map matrix (eliminates pan shimmer!)
                curLightPos[0] = lit.sunDir()[0] * 112f;
                curLightPos[1] = lit.sunDir()[1] * 112f;
                curLightPos[2] = lit.sunDir()[2] * 112f;
                float orthoHalfW = 82f, orthoHalfH = 66f;
                orthoInto(curLightProj, -orthoHalfW, orthoHalfW, -orthoHalfH, orthoHalfH, 15f, 230f);
                lookAtInto(curLightView, curLightPos, curLightTarget, curUpVec);
                multiplyInto(curLightSpace, curLightProj, curLightView);
                if (activeShadowSize > 0) {
                    float texelWorld = (orthoHalfW * 2.0f) / activeShadowSize;
                    float tx = (float) (Math.round(curLightSpace[12] / texelWorld) * texelWorld);
                    float ty = (float) (Math.round(curLightSpace[13] / texelWorld) * texelWorld);
                    curLightSpace[12] = tx;
                    curLightSpace[13] = ty;
                }

                vpBuf.clear(); vpBuf.put(curVp).flip();
                invVpBuf.clear(); invVpBuf.put(curInvVp).flip();
                lsBuf.clear(); lsBuf.put(curLightSpace).flip();

                boolean needBloomTarget = shouldEnableHdrBloom(gs.quality());
                boolean useHdr = !HDR_DISABLED
                        && gs.quality().ordinal() >= GraphicsQuality.LOW.ordinal()
                        && hdrPass.isShaderReady()
                        && hdrPass.ensureTargets(pboWidth, pboHeight, needBloomTarget);
                int hdrFlag = useHdr ? 1 : 0;

                float camRightX = curView[0], camRightY = curView[4], camRightZ = curView[8];
                float camUpX = curView[1], camUpY = curView[5], camUpZ = curView[9];

                // Update animated naval ships positions (zero heap alloc!)
                int activeShipCount = Math.min(ships.size(), MAX_SHIPS);
                for (int i = 0; i < activeShipCount; i++) {
                    LivingWorldSceneBuilder.ShipActor s = ships.get(i);
                    float ang = timeSec * s.speed() + s.phase();
                    float sx = s.baseX() + (float) Math.cos(ang) * s.radiusX();
                    float sz = s.baseZ() + (float) Math.sin(ang) * s.radiusZ();
                    float vx = -(float) Math.sin(ang) * s.radiusX();
                    float vz = (float) Math.cos(ang) * s.radiusZ();
                    float heading = (float) Math.atan2(-vz, vx);
                    shipPosUniform[i * 3] = sx;
                    shipPosUniform[i * 3 + 1] = heading;
                    shipPosUniform[i * 3 + 2] = sz;
                }

                // PASS 1: World-Locked Shadow Map (cached across static/orbit frames; refreshes immediately on sun/scene change, slowly for naval ships!)
                glFrameCounter++;
                if ((glFrameCounter % 60L) == 0L) {
                    checkContextResetOrThrow("frame-start");
                    drainGlErrors("frame-" + glFrameCounter);
                }
                boolean fixedTimeMode = debugFixedTimeSec >= 0f;
                boolean renderedShadowThisFrame = false;
                if (activeShadowSize > 0 && (gxFeatureMask & 2) != 0 && !terrainChunks.isEmpty()) {
                    float sx = lit.sunDir()[0], sy = lit.sunDir()[1], sz = lit.sunDir()[2];
                    boolean sunChanged = Float.isNaN(lastShadowSunX)
                            || Math.abs(sx - lastShadowSunX) + Math.abs(sy - lastShadowSunY) + Math.abs(sz - lastShadowSunZ) > 1e-4f;
                    boolean hasDynamicCasters = shipMesh != null && activeShipCount > 0;
                    long sinceShadow = lastShadowRenderFrame < 0L ? Long.MAX_VALUE : (glFrameCounter - lastShadowRenderFrame);
                    if (shouldUpdateShadowMap(shadowMapDirty || !shadowMapRenderedOnce,
                            hasDynamicCasters, fixedTimeMode, sunChanged, sinceShadow, gs.quality())) {
                        shadowMapRenderedOnce = true;
                        shadowMapDirty = false;
                        lastShadowSunX = sx; lastShadowSunY = sy; lastShadowSunZ = sz;
                        lastShadowRenderFrame = glFrameCounter;
                        renderedShadowThisFrame = true;

                        glViewport(0, 0, activeShadowSize, activeShadowSize);
                        glBindFramebuffer(GL_FRAMEBUFFER, shadowFbo);
                        glClear(GL_DEPTH_BUFFER_BIT);
                        glCullFace(GL_FRONT);

                        glUseProgram(shadowProg);
                        glUniformMatrix4fv(uShadowLs, false, lsBuf);
                        glUniformMatrix4fv(uShadowModel, false, idBuf);
                        for (TerrainChunkGpu ch : terrainChunks) {
                            glBindVertexArray(ch.vao);
                            glDrawElements(GL_TRIANGLES, ch.lodCounts[2], GL_UNSIGNED_INT, ch.lodOffsets[2] * 4L);
                            drawCalls++;
                        }
                        if (archMesh != null) {
                            glBindVertexArray(archMesh.vao);
                            glDrawElements(GL_TRIANGLES, archMesh.indexCount, GL_UNSIGNED_INT, 0);
                            drawCalls++;
                        }
                        if (hasDynamicCasters) {
                            for (int i = 0; i < activeShipCount; i++) {
                                modelTransformInto(curModel, shipPosUniform[i * 3], 0.08f, shipPosUniform[i * 3 + 2],
                                        shipPosUniform[i * 3 + 1], 0.86f);
                                modelBuf.clear(); modelBuf.put(curModel).flip();
                                glUniformMatrix4fv(uShadowModel, false, modelBuf);
                                glBindVertexArray(shipMesh.vao);
                                glDrawElements(GL_TRIANGLES, shipMesh.indexCount, GL_UNSIGNED_INT, 0);
                                drawCalls++;
                            }
                        }
                        if (!forestSpeciesMeshes.isEmpty()) {
                            glUseProgram(shadowInstProg);
                            glUniformMatrix4fv(uShadowInstLs, false, lsBuf);
                            for (InstancedForestGpu fg : forestSpeciesMeshes.values()) {
                                glBindVertexArray(fg.vao);
                                glDrawElementsInstanced(GL_TRIANGLES, fg.indexCount, GL_UNSIGNED_INT, 0, fg.instanceCount);
                                drawCalls++;
                            }
                        }
                        glCullFace(GL_BACK);
                    }
                }

                // PASS 1.5: Planar Reflection FBO (R11F_G11F_B10F; frustum-culled; opaque-before-sky Early-Z; temporal reuse + staggered off shadow frames)
                boolean wantPlanar = eraId != 5
                        && env.effectEnabled(5)
                        && (gxFeatureMask & 4) != 0
                        && !env.renderMode().isClayCompare()
                        && !neutralClayMode
                        && gs.quality().ordinal() >= GraphicsQuality.MEDIUM.ordinal()
                        && !"OFF".equals(gs.reflectionQuality())
                        && !"LOW".equals(gs.reflectionQuality())
                        && !terrainChunks.isEmpty();
                if (!wantPlanar) {
                    planarReflection.markInvalid();
                    lastReflHasState = false;
                } else {
                    if (planarReflection.ensureSize(pboWidth, pboHeight, reflectionDivisorFor(gs.quality()))) {
                        lastReflHasState = false;
                    }
                    if (planarReflection.framebuffer() == 0) {
                        planarReflection.markInvalid();
                        lastReflHasState = false;
                    } else {
                    float planeY = (eraId == 1 && amasyaPatch != null && smoothDist < 42f)
                            ? amasyaPatch.riverSurfaceY() : 0.08f;
                    float camDelta = lastReflHasState
                            ? Math.abs(curCamEye[0] - lastReflEyeX) + Math.abs(curCamEye[1] - lastReflEyeY) + Math.abs(curCamEye[2] - lastReflEyeZ)
                              + Math.abs(curCamTarget[0] - lastReflTargetX) + Math.abs(curCamTarget[1] - lastReflTargetY) + Math.abs(curCamTarget[2] - lastReflTargetZ)
                            : Float.MAX_VALUE;
                    boolean camMoved = camDelta > 1e-4f;
                    boolean camJumped = camDelta > 0.35f || ((directCameraLock || fixedTimeMode) && camMoved);
                    boolean reflStateChanged = !lastReflHasState
                            || camJumped
                            || Math.abs(planeY - lastReflPlaneY) > 1e-3f
                            || Math.abs(lit.sunDir()[0] - lastReflSunX) + Math.abs(lit.sunDir()[1] - lastReflSunY) + Math.abs(lit.sunDir()[2] - lastReflSunZ) > 1e-4f
                            || Math.abs(env.cloudCoverage() - lastReflCloudCov) > 0.01f
                            || Math.abs(crisisLevel - lastReflCrisis) > 0.01
                            || !Objects.equals(envSeason, lastReflSeason)
                            || gxFeatureMask != lastReflGxMask;
                    long sinceRefl = lastReflRenderFrame < 0L ? Long.MAX_VALUE : (glFrameCounter - lastReflRenderFrame);
                    boolean validRefl = planarReflection.isValidThisFrame();
                    boolean staggerDefer = renderedShadowThisFrame && validRefl && !reflStateChanged;
                    if (!staggerDefer && shouldUpdatePlanarReflection(
                            validRefl, reflStateChanged, camMoved, fixedTimeMode, sinceRefl, gs.quality())) {
                        reflEye[0] = curCamEye[0]; reflEye[1] = 2f * planeY - curCamEye[1]; reflEye[2] = curCamEye[2];
                        reflTarget[0] = curCamTarget[0]; reflTarget[1] = 2f * planeY - curCamTarget[1]; reflTarget[2] = curCamTarget[2];
                        lookAtInto(reflView, reflEye, reflTarget, curUpVec);
                        multiplyInto(reflVp, curProj, reflView);
                        invertInto(reflInvVp, reflVp);
                        reflFrustum.extractFromColumnMajorVp(reflVp);
                        reflVpBuf.clear(); reflVpBuf.put(reflVp).flip();
                        reflInvVpBuf.clear(); reflInvVpBuf.put(reflInvVp).flip();

                        glBindFramebuffer(GL_FRAMEBUFFER, planarReflection.framebuffer());
                        glViewport(0, 0, planarReflection.width(), planarReflection.height());
                        glClearColor(skyCfg.horizonColor()[0], skyCfg.horizonColor()[1], skyCfg.horizonColor()[2], 1.0f);
                        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

                        // Opaque reflected terrain & architecture FIRST so Early-Z skips occluded sky pixels
                        glUseProgram(pbrProg);
                        uploadCommonPbrUniforms(pbrLocs, reflVpBuf, idBuf, lsBuf, reflEye, lit, skyCfg, gs, env, eraId, 1, 0f,
                                1, 0f, 1f, 0f, -planeY + 0.05f, planarReflection.width());
                        glActiveTexture(GL_TEXTURE0); glBindTexture(GL_TEXTURE_2D, terrainTex); glUniform1i(pbrLocs.albedoTex, 0);
                        glActiveTexture(GL_TEXTURE1); glBindTexture(GL_TEXTURE_2D, activeShadowSize > 0 ? shadowTex : 0); glUniform1i(pbrLocs.shadowMap, 1);
                        glActiveTexture(GL_TEXTURE2); glBindTexture(GL_TEXTURE_2D, terrainNormalTex); glUniform1i(pbrLocs.normalMap, 2);
                        glActiveTexture(GL_TEXTURE3); glBindTexture(GL_TEXTURE_2D, terrainRoughTex); glUniform1i(pbrLocs.roughMap, 3);
                        glActiveTexture(GL_TEXTURE4); glBindTexture(GL_TEXTURE_2D, terrainHeightTex); glUniform1i(pbrLocs.heightMap, 4);
                        glUniform1i(pbrLocs.materialMode, 1);
                        glUniform1i(pbrLocs.useTex, terrainTex > 0 ? 1 : 0);
                        glUniform1i(pbrLocs.useNormalMap, 0);
                        glUniform1i(pbrLocs.shadowEnabled, 0);
                        glUniform1i(pbrLocs.pointLightCount, 0);
                        glUniform1i(pbrLocs.gxFeatureMask, gxFeatureMask & ~3);
                        for (TerrainChunkGpu ch : terrainChunks) {
                            if (ch.maxY < planeY - 0.1f) continue;
                            if (!reflFrustum.intersectsAabb(ch.minX, ch.minY, ch.minZ, ch.maxX, ch.maxY, ch.maxZ)) continue;
                            glBindVertexArray(ch.vao);
                            glDrawElements(GL_TRIANGLES, ch.lodCounts[2], GL_UNSIGNED_INT, ch.lodOffsets[2] * 4L);
                            drawCalls++;
                        }
                        if (archMesh != null) {
                            glUniform1i(pbrLocs.materialMode, 0);
                            glUniform1i(pbrLocs.useTex, 0);
                            glBindVertexArray(archMesh.vao);
                            glDrawElements(GL_TRIANGLES, archMesh.indexCount, GL_UNSIGNED_INT, 0);
                            drawCalls++;
                        }

                        // Reflected sky dome LAST with GL_LEQUAL (Early-Z rejects pixels occluded by reflected terrain/arch)
                        glDepthFunc(GL_LEQUAL);
                        glDepthMask(false);
                        glUseProgram(skyProg);
                        glUniformMatrix4fv(skyLocs.invVp, false, reflInvVpBuf);
                        glUniform3f(skyLocs.camPos, reflEye[0], reflEye[1], reflEye[2]);
                        glUniform3f(skyLocs.sunDir, lit.sunDir()[0], lit.sunDir()[1], lit.sunDir()[2]);
                        glUniform3f(skyLocs.sunColor, skyCfg.sunColor()[0], skyCfg.sunColor()[1], skyCfg.sunColor()[2]);
                        glUniform3f(skyLocs.top, skyCfg.zenithColor()[0], skyCfg.zenithColor()[1], skyCfg.zenithColor()[2]);
                        glUniform3f(skyLocs.mid, skyCfg.midColor()[0], skyCfg.midColor()[1], skyCfg.midColor()[2]);
                        glUniform3f(skyLocs.hor, skyCfg.horizonColor()[0], skyCfg.horizonColor()[1], skyCfg.horizonColor()[2]);
                        glUniform1f(skyLocs.time, timeSec);
                        glUniform1f(skyLocs.exposure, lit.exposure());
                        glUniform1f(skyLocs.cloudCov, env.cloudCoverage());
                        glUniform1f(skyLocs.cloudDark, skyCfg.cloudDarkness());
                        glUniform1f(skyLocs.starInt, skyCfg.starIntensity());
                        glUniform1f(skyLocs.moonMode, skyCfg.moonMode());
                        glUniform1i(skyLocs.hdrPipeline, 1);
                        glUniform1i(skyLocs.renderMode, 0);
                        glUniform1f(skyLocs.splitRatio, env.splitRatio());
                        glUniform1f(skyLocs.viewportW, planarReflection.width());
                        glBindVertexArray(skyVao);
                        glDrawArrays(GL_TRIANGLES, 0, 3);
                        drawCalls++;
                        glDepthMask(true);
                        glDepthFunc(GL_LESS);

                        planarReflection.markValid();
                        lastReflHasState = true;
                        lastReflEyeX = curCamEye[0]; lastReflEyeY = curCamEye[1]; lastReflEyeZ = curCamEye[2];
                        lastReflTargetX = curCamTarget[0]; lastReflTargetY = curCamTarget[1]; lastReflTargetZ = curCamTarget[2];
                        lastReflPlaneY = planeY;
                        lastReflSunX = lit.sunDir()[0]; lastReflSunY = lit.sunDir()[1]; lastReflSunZ = lit.sunDir()[2];
                        lastReflCloudCov = env.cloudCoverage();
                        lastReflCrisis = crisisLevel;
                        lastReflSeason = envSeason;
                        lastReflGxMask = gxFeatureMask;
                        lastReflRenderFrame = glFrameCounter;
                    }
                    }
                }

                // PASS 2: Main Offscreen Scene (linear HDR FBO when available, else fallback colorFbo)
                glBindFramebuffer(GL_FRAMEBUFFER, useHdr ? hdrPass.hdrFramebuffer() : (msaaFbo != 0 ? msaaFbo : colorFbo));
                glViewport(0, 0, pboWidth, pboHeight);
                glClearColor(skyCfg.horizonColor()[0], skyCfg.horizonColor()[1], skyCfg.horizonColor()[2], 1.0f);
                glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

                // Bind common PBR textures (all opaque geometry renders BEFORE sky dome for Early-Z sky rejection!)
                glUseProgram(pbrProg);
                uploadCommonPbrUniforms(pbrLocs, vpBuf, idBuf, lsBuf, curCamEye, lit, skyCfg, gs, env, eraId, hdrFlag, 0f,
                        0, 0f, 1f, 0f, 0f, pboWidth);
                glActiveTexture(GL_TEXTURE0); glBindTexture(GL_TEXTURE_2D, terrainTex); glUniform1i(pbrLocs.albedoTex, 0);
                glActiveTexture(GL_TEXTURE1); glBindTexture(GL_TEXTURE_2D, activeShadowSize > 0 ? shadowTex : 0); glUniform1i(pbrLocs.shadowMap, 1);
                glActiveTexture(GL_TEXTURE2); glBindTexture(GL_TEXTURE_2D, terrainNormalTex); glUniform1i(pbrLocs.normalMap, 2);
                glActiveTexture(GL_TEXTURE3); glBindTexture(GL_TEXTURE_2D, terrainRoughTex); glUniform1i(pbrLocs.roughMap, 3);
                glActiveTexture(GL_TEXTURE4); glBindTexture(GL_TEXTURE_2D, terrainHeightTex); glUniform1i(pbrLocs.heightMap, 4);

                // Distant horizon mountain/coast skirt (mode 2 — kills floating slab!)
                if (distantSkirtMesh != null) {
                    glUniform1i(pbrLocs.materialMode, 2);
                    glUniform1i(pbrLocs.useTex, 0);
                    glUniform1i(pbrLocs.useNormalMap, 0);
                    glUniform1f(pbrLocs.roughness, 0.94f);
                    glUniform1f(pbrLocs.metallic, 0.0f);
                    glBindVertexArray(distantSkirtMesh.vao);
                    glDrawElements(GL_TRIANGLES, distantSkirtMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += distantSkirtMesh.indexCount / 3;
                    drawCalls++;
                }

                // DEM terrain chunks with hybrid procedural biome PBR (mode 1)
                if (!terrainChunks.isEmpty()) {
                    glUniform1i(pbrLocs.materialMode, 1);
                    glUniform1i(pbrLocs.useTex, terrainTex > 0 ? 1 : 0);
                    glUniform1i(pbrLocs.useNormalMap, terrainNormalTex > 0 ? 1 : 0);
                    glUniform1f(pbrLocs.roughness, 0.84f);
                    glUniform1f(pbrLocs.metallic, 0.02f);
                    for (TerrainChunkGpu ch : terrainChunks) {
                        if (!frustum.intersectsAabb(ch.minX, ch.minY, ch.minZ, ch.maxX, ch.maxY, ch.maxZ)) {
                            culledChunks++;
                            continue;
                        }
                        float dx = curCamEye[0] - ch.centerX, dz = curCamEye[2] - ch.centerZ;
                        float dist = (float) Math.sqrt(dx * dx + dz * dz);
                        int lod = "COARSE".equals(gs.terrainLod()) ? 2
                                : (dist < 76f ? 0 : (dist < 126f ? 1 : 2));
                        glBindVertexArray(ch.vao);
                        glDrawElements(GL_TRIANGLES, ch.lodCounts[lod], GL_UNSIGNED_INT, ch.lodOffsets[lod] * 4L);
                        tris += ch.lodCounts[lod] / 3;
                        drawCalls++;
                    }
                }

                // Draped imperial road network (mode 3, polygon offset prevents Z-fighting)
                if (roadMesh != null) {
                    glEnable(GL_POLYGON_OFFSET_FILL);
                    glPolygonOffset(-2.0f, -2.5f);
                    glUniform1i(pbrLocs.materialMode, 3);
                    glUniform1i(pbrLocs.useTex, 0);
                    glUniform1i(pbrLocs.useNormalMap, 0);
                    glUniform1f(pbrLocs.roughness, 0.90f);
                    glUniform1f(pbrLocs.metallic, 0.0f);
                    glBindVertexArray(roadMesh.vao);
                    glDrawElements(GL_TRIANGLES, roadMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += roadMesh.indexCount / 3;
                    drawCalls++;
                    glDisable(GL_POLYGON_OFFSET_FILL);
                }

                // Era architecture, walls, mosques, bridges, karakols, tents & Otağ-ı Hümayun (mode 0)
                if (archMesh != null) {
                    glUniform1i(pbrLocs.materialMode, 0);
                    glUniform1i(pbrLocs.useTex, 0);
                    glUniform1i(pbrLocs.useNormalMap, 0);
                    glUniform1f(pbrLocs.roughness, 0.48f);
                    glUniform1f(pbrLocs.metallic, eraId == 5 ? 0.30f : 0.16f);
                    glBindVertexArray(archMesh.vao);
                    glDrawElements(GL_TRIANGLES, archMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += archMesh.indexCount / 3;
                    drawCalls++;
                }

                // Animated multi-part naval ships sailing gentle patrol loops (realistic scale, Ch1-Ch4 only!)
                if (shipMesh != null && activeShipCount > 0) {
                    glUniform1i(pbrLocs.materialMode, 0);
                    glUniform1f(pbrLocs.roughness, eraId == 1 ? 0.62f : 0.38f);
                    glUniform1f(pbrLocs.metallic, eraId == 1 ? 0.08f : 0.52f);
                    glBindVertexArray(shipMesh.vao);
                    for (int i = 0; i < activeShipCount; i++) {
                        LivingWorldSceneBuilder.ShipActor s = ships.get(i);
                        float bob = (float) Math.sin(timeSec * 1.9 + s.phase()) * 0.05f;
                        modelTransformInto(curModel, shipPosUniform[i * 3], 0.08f + bob, shipPosUniform[i * 3 + 2],
                                shipPosUniform[i * 3 + 1], 0.86f);
                        modelBuf.clear(); modelBuf.put(curModel).flip();
                        glUniformMatrix4fv(pbrLocs.model, false, modelBuf);
                        glDrawElements(GL_TRIANGLES, shipMesh.indexCount, GL_UNSIGNED_INT, 0);
                        tris += shipMesh.indexCount / 3;
                        drawCalls++;
                    }
                    glUniformMatrix4fv(pbrLocs.model, false, idBuf);
                }

                // FAZ 9: Read-only decision consequence props (Ch1 Route A moving supply cart / Route B stacked crates!)
                if (reactiveStaticMesh != null) {
                    glUniform1i(pbrLocs.materialMode, 0);
                    glUniform1i(pbrLocs.useTex, 0);
                    glUniform1i(pbrLocs.useNormalMap, 0);
                    glUniform1f(pbrLocs.roughness, 0.80f);
                    glUniform1f(pbrLocs.metallic, 0.0f);
                    glUniformMatrix4fv(pbrLocs.model, false, idBuf);
                    glBindVertexArray(reactiveStaticMesh.vao);
                    glDrawElements(GL_TRIANGLES, reactiveStaticMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += reactiveStaticMesh.indexCount / 3;
                    drawCalls++;
                }
                if (reactiveCartMesh != null && reactiveProps != null) {
                    float tCart = debugFixedTimeSec >= 0f ? 0.5f : ((timeSec * 0.14f) % 1.0f);
                    float cx = reactiveProps.cartStartX() + (reactiveProps.cartEndX() - reactiveProps.cartStartX()) * tCart;
                    float cz = reactiveProps.cartStartZ() + (reactiveProps.cartEndZ() - reactiveProps.cartStartZ()) * tCart;
                    float cy = reactiveProps.cartStartY() + (float) Math.abs(Math.sin(tCart * Math.PI)) * 0.10f;
                    modelTransformInto(curModel, cx, cy, cz, reactiveProps.cartYawRad(), 1.18f);
                    modelBuf.clear(); modelBuf.put(curModel).flip();
                    glUniformMatrix4fv(pbrLocs.model, false, modelBuf);
                    glBindVertexArray(reactiveCartMesh.vao);
                    glDrawElements(GL_TRIANGLES, reactiveCartMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += reactiveCartMesh.indexCount / 3;
                    drawCalls++;
                    glUniformMatrix4fv(pbrLocs.model, false, idBuf);
                }

                // Shader-animated waving cloth war banners (two-sided + backlit thin translucency!)
                if (bannerMesh != null && !banners.isEmpty()) {
                    glDisable(GL_CULL_FACE);
                    glUseProgram(bannerProg);
                    uploadCommonPbrUniforms(bannerLocs, vpBuf, idBuf, lsBuf, curCamEye, lit, skyCfg, gs, env, eraId, hdrFlag, 0.58f,
                            0, 0f, 1f, 0f, 0f, pboWidth);
                    glUniform1i(bannerLocs.materialMode, 0);
                    glUniform1i(bannerLocs.useTex, 0);
                    glUniform1i(bannerLocs.useNormalMap, 0);
                    glUniform1f(bannerLocs.roughness, 0.85f);
                    glUniform1f(bannerLocs.metallic, 0.0f);
                    glActiveTexture(GL_TEXTURE1); glBindTexture(GL_TEXTURE_2D, activeShadowSize > 0 ? shadowTex : 0);
                    glUniform1i(bannerLocs.shadowMap, 1);
                    glBindVertexArray(bannerMesh.vao);
                    for (LivingWorldSceneBuilder.BannerActor b : banners) {
                        modelTransformInto(curModel, b.x(), b.y(), b.z(), 0.25f, b.scale());
                        modelBuf.clear(); modelBuf.put(curModel).flip();
                        glUniformMatrix4fv(bannerLocs.model, false, modelBuf);
                        glUniform1f(uBannerPhase, b.phase());
                        glUniform3f(uBannerColor, b.r(), b.g(), b.b());
                        glDrawElements(GL_TRIANGLES, bannerMesh.indexCount, GL_UNSIGNED_INT, 0);
                        tris += bannerMesh.indexCount / 3;
                        drawCalls++;
                    }
                    glEnable(GL_CULL_FACE);
                }

                // Glowing campaign march arc dots (emissive mode 4)
                if (!atlasMode && campaignArcMesh != null) {
                    glUseProgram(pbrProg);
                    glUniformMatrix4fv(pbrLocs.model, false, idBuf);
                    glUniform1i(pbrLocs.materialMode, 4);
                    glBindVertexArray(campaignArcMesh.vao);
                    glDrawElements(GL_TRIANGLES, campaignArcMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += campaignArcMesh.indexCount / 3;
                    drawCalls++;
                }

                // Multi-species GPU-instanced forests (upright wind sway + backlit foliage translucency!)
                int activeTrees = 0;
                if (!forestSpeciesMeshes.isEmpty()) {
                    glUseProgram(pbrInstProg);
                    uploadCommonPbrUniforms(pbrInstLocs, vpBuf, idBuf, lsBuf, curCamEye, lit, skyCfg, gs, env, eraId, hdrFlag, 0.44f,
                            0, 0f, 1f, 0f, 0f, pboWidth);
                    glUniform1i(pbrInstLocs.materialMode, 0);
                    glUniform1i(pbrInstLocs.useTex, 0);
                    glUniform1i(pbrInstLocs.useNormalMap, 0);
                    glUniform1f(pbrInstLocs.roughness, 0.78f);
                    glUniform1f(pbrInstLocs.metallic, 0.0f);
                    glActiveTexture(GL_TEXTURE1); glBindTexture(GL_TEXTURE_2D, activeShadowSize > 0 ? shadowTex : 0);
                    glUniform1i(pbrInstLocs.shadowMap, 1);
                    glActiveTexture(GL_TEXTURE4);
                    glBindTexture(GL_TEXTURE_2D, terrainHeightTex);
                    glUniform1i(pbrInstLocs.heightMap, 4);
                    for (InstancedForestGpu fg : forestSpeciesMeshes.values()) {
                        glBindVertexArray(fg.vao);
                        glDrawElementsInstanced(GL_TRIANGLES, fg.indexCount, GL_UNSIGNED_INT, 0, fg.instanceCount);
                        activeTrees += fg.instanceCount;
                        tris += (fg.indexCount / 3) * fg.instanceCount;
                        drawCalls++;
                    }
                }

                // Sky dome AFTER all opaque geometry and BEFORE transparent water/smoke/particles:
                // Hardware Early-Z rejects ~80-90% of fullscreen SKY_FS fragments with bit-exact visual output!
                glDepthFunc(GL_LEQUAL);
                glDepthMask(false);
                glUseProgram(skyProg);
                glUniformMatrix4fv(skyLocs.invVp, false, invVpBuf);
                glUniform3f(skyLocs.camPos, curCamEye[0], curCamEye[1], curCamEye[2]);
                glUniform3f(skyLocs.sunDir, lit.sunDir()[0], lit.sunDir()[1], lit.sunDir()[2]);
                glUniform3f(skyLocs.sunColor, skyCfg.sunColor()[0], skyCfg.sunColor()[1], skyCfg.sunColor()[2]);
                glUniform3f(skyLocs.top, skyCfg.zenithColor()[0], skyCfg.zenithColor()[1], skyCfg.zenithColor()[2]);
                glUniform3f(skyLocs.mid, skyCfg.midColor()[0], skyCfg.midColor()[1], skyCfg.midColor()[2]);
                glUniform3f(skyLocs.hor, skyCfg.horizonColor()[0], skyCfg.horizonColor()[1], skyCfg.horizonColor()[2]);
                glUniform1f(skyLocs.time, timeSec);
                glUniform1f(skyLocs.exposure, lit.exposure());
                glUniform1f(skyLocs.cloudCov, env.cloudCoverage());
                glUniform1f(skyLocs.cloudDark, skyCfg.cloudDarkness());
                glUniform1f(skyLocs.starInt, skyCfg.starIntensity());
                glUniform1f(skyLocs.moonMode, skyCfg.moonMode());
                glUniform1i(skyLocs.hdrPipeline, hdrFlag);
                glUniform1i(skyLocs.renderMode, env.renderMode().shaderId());
                glUniform1f(skyLocs.splitRatio, env.splitRatio());
                glUniform1f(skyLocs.viewportW, pboWidth);
                glBindVertexArray(skyVao);
                glDrawArrays(GL_TRIANGLES, 0, 3);
                drawCalls++;
                glDepthMask(true);
                glDepthFunc(GL_LESS);

                // Seamless extended DEM-driven Fresnel ocean + Amasya Yeşilırmak river (0 ocean in Ch5 Hakkari!)
                if ((eraId != 5 && waterMesh != null && !"OFF".equals(gs.reflectionQuality()))
                        || amasyaRiverMesh != null) {
                    glEnable(GL_BLEND);
                    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ZERO, GL_ONE);
                    glUseProgram(waterProg);
                    glUniformMatrix4fv(waterLocs.vp, false, vpBuf);
                    glUniform3f(waterLocs.camPos, curCamEye[0], curCamEye[1], curCamEye[2]);
                    glUniform3f(waterLocs.sunDir, lit.sunDir()[0], lit.sunDir()[1], lit.sunDir()[2]);
                    glUniform3f(waterLocs.sunColor, skyCfg.sunColor()[0], skyCfg.sunColor()[1], skyCfg.sunColor()[2]);
                    glUniform3f(waterLocs.deep, lit.waterDeep()[0], lit.waterDeep()[1], lit.waterDeep()[2]);
                    glUniform3f(waterLocs.shallow, lit.waterShallow()[0], lit.waterShallow()[1], lit.waterShallow()[2]);
                    glUniform3f(waterLocs.fogColor, skyCfg.horizonColor()[0], skyCfg.horizonColor()[1], skyCfg.horizonColor()[2]);
                    glUniform3f(waterLocs.skyHor, skyCfg.horizonColor()[0], skyCfg.horizonColor()[1], skyCfg.horizonColor()[2]);
                    glUniform1f(waterLocs.fogDensity, lit.fogDensity());
                    glUniform1f(waterLocs.time, timeSec);
                    glUniform1f(waterLocs.exposure, lit.exposure());
                    glUniform1i(waterLocs.hasPlanarRefl, planarReflection.isValidThisFrame() ? 1 : 0);
                    glUniform1f(waterLocs.viewportW, pboWidth);
                    glUniform1f(waterLocs.viewportH, pboHeight);
                    glUniform1f(waterLocs.splitRatio, env.splitRatio());
                    glUniform1i(waterLocs.effectStage, env.effectStage());
                    glUniform1f(waterLocs.cloudCov, env.cloudCoverage());
                    glUniform2f(waterLocs.windDir, env.windDirX(), env.windDirZ());
                    glUniform1f(waterLocs.windSpeed, env.windSpeed());
                    glUniform1f(waterLocs.rainInt, env.rainIntensity());
                    glUniform1i(waterLocs.hdrPipeline, hdrFlag);
                    glUniform1i(waterLocs.renderMode, env.renderMode().shaderId());
                    glUniform1i(waterLocs.neutralClay, neutralClayMode ? 1 : 0);
                    glUniform1i(waterLocs.gxFeatureMask, gxFeatureMask);
                    glUniform1i(waterLocs.shipCount, activeShipCount);
                    if (activeShipCount > 0) glUniform3fv(waterLocs.shipPos, shipPosUniform);
                    glActiveTexture(GL_TEXTURE4); glBindTexture(GL_TEXTURE_2D, terrainHeightTex);
                    glUniform1i(waterLocs.heightMap, 4);
                    glActiveTexture(GL_TEXTURE5); glBindTexture(GL_TEXTURE_2D, planarReflection.isValidThisFrame() ? planarReflection.colorTexture() : 0);
                    glUniform1i(waterLocs.planarReflTex, 5);

                    if (eraId != 5 && waterMesh != null && !"OFF".equals(gs.reflectionQuality())) {
                        glUniform1i(waterLocs.waterMode, 0);
                        glBindVertexArray(waterMesh.vao);
                        glDrawElements(GL_TRIANGLES, waterMesh.indexCount, GL_UNSIGNED_INT, 0);
                        tris += waterMesh.indexCount / 3;
                        drawCalls++;
                    }
                    if (amasyaRiverMesh != null && eraId == 1) {
                        glUniform1i(waterLocs.waterMode, 1);
                        glUniform3f(waterLocs.deep, 0.05f, 0.19f, 0.21f);
                        glUniform3f(waterLocs.shallow, 0.12f, 0.30f, 0.31f);
                        glBindVertexArray(amasyaRiverMesh.vao);
                        glDrawElements(GL_TRIANGLES, amasyaRiverMesh.indexCount, GL_UNSIGNED_INT, 0);
                        tris += amasyaRiverMesh.indexCount / 3;
                        drawCalls++;
                    }
                    glDisable(GL_BLEND);
                }

                // Rising hearth, depot, campfire & ironclad funnel smoke wisps (unified wind!)
                List<LivingWorldSceneBuilder.SmokeAnchor> extraSmoke =
                        reactiveProps == null ? List.of() : reactiveProps.extraSmoke();
                if (!smokeAnchors.isEmpty() || !extraSmoke.isEmpty() || activeShipCount > 0) {
                    glEnable(GL_BLEND);
                    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ZERO, GL_ONE);
                    glDepthMask(false);
                    glUseProgram(smokeProg);
                    glUniformMatrix4fv(smokeLocs.vp, false, vpBuf);
                    glUniform3f(smokeLocs.camRight, camRightX, camRightY, camRightZ);
                    glUniform3f(smokeLocs.camUp, camUpX, camUpY, camUpZ);
                    glUniform1f(smokeLocs.time, timeSec);
                    glUniform2f(smokeLocs.windDir, env.windDirX(), env.windDirZ());
                    glUniform1f(smokeLocs.windSpeed, env.windSpeed());
                    glBindVertexArray(smokeVao);
                    float ch3SmokeMult = eraId == 3 ? frameDecision.ch3FrontSmokeIntensity() : 1.0f;
                    for (LivingWorldSceneBuilder.SmokeAnchor sa : smokeAnchors) {
                        glUniform3f(smokeLocs.origin, sa.x(), sa.y(), sa.z());
                        glUniform1f(smokeLocs.scale, sa.scale() * (eraId == 3 ? (0.75f + ch3SmokeMult * 0.5f) : 1.0f));
                        glUniform1f(smokeLocs.speed, sa.speed());
                        glUniform1f(smokeLocs.darkness, sa.darkness());
                        glDrawArraysInstanced(GL_TRIANGLES, 0, 6, 5);
                        drawCalls++;
                    }
                    for (LivingWorldSceneBuilder.SmokeAnchor sa : extraSmoke) {
                        glUniform3f(smokeLocs.origin, sa.x(), sa.y(), sa.z());
                        glUniform1f(smokeLocs.scale, sa.scale());
                        glUniform1f(smokeLocs.speed, sa.speed());
                        glUniform1f(smokeLocs.darkness, sa.darkness());
                        glDrawArraysInstanced(GL_TRIANGLES, 0, 6, 5);
                        drawCalls++;
                    }
                    for (int i = 0; i < activeShipCount; i++) {
                        LivingWorldSceneBuilder.ShipActor s = ships.get(i);
                        if (!s.hasSmoke()) continue;
                        glUniform3f(smokeLocs.origin, shipPosUniform[i * 3], 1.35f, shipPosUniform[i * 3 + 2]);
                        glUniform1f(smokeLocs.scale, 0.52f);
                        glUniform1f(smokeLocs.speed, 1.15f);
                        glUniform1f(smokeLocs.darkness, 0.65f);
                        glDrawArraysInstanced(GL_TRIANGLES, 0, 6, 4);
                        drawCalls++;
                    }
                    glDepthMask(true);
                    glDisable(GL_BLEND);
                }

                // Ch5 Hakkari watchtower translucent sweeping searchlight cones (speed reacts to IndikatorlerCh5 alert!)
                if (eraId == 5 && searchlightMesh != null && !searchlights.isEmpty() && !env.renderMode().isClayCompare()) {
                    glEnable(GL_BLEND);
                    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE, GL_ZERO, GL_ONE);
                    glDisable(GL_CULL_FACE);
                    glDepthMask(false);
                    glUseProgram(searchlightProg);
                    glUniformMatrix4fv(uSearchVp, false, vpBuf);
                    glActiveTexture(GL_TEXTURE4);
                    glBindTexture(GL_TEXTURE_2D, terrainHeightTex);
                    glUniform1i(uSearchHeightMap, 4);
                    glUniform1f(uSearchMaxH, EraWorldBuilder.MAX_H_HAKKARI);
                    glBindVertexArray(searchlightMesh.vao);
                    for (LivingWorldSceneBuilder.SearchlightCone sl : searchlights) {
                        float yaw = sl.yawAt(timeSec, frameDecision.ch5AlertLevel());
                        modelTransformInto(curModel, sl.x(), sl.y(), sl.z(), yaw, 1.0f);
                        modelBuf.clear(); modelBuf.put(curModel).flip();
                        glUniformMatrix4fv(uSearchModel, false, modelBuf);
                        glDrawElements(GL_TRIANGLES, searchlightMesh.indexCount, GL_UNSIGNED_INT, 0);
                        drawCalls++;
                    }
                    glActiveTexture(GL_TEXTURE0);
                    glDepthMask(true);
                    glEnable(GL_CULL_FACE);
                    glDisable(GL_BLEND);
                }

                // Soft atmospheric billboard particles (gold dust / embers / varied snow; unified wind!)
                int activeParticles = env.renderMode().isClayCompare() ? 0 : gs.effectiveParticleCount();
                boolean snowfall = env.snowIntensity() > 0.0f;
                if (!snowfall && lit.particleKind() >= 2) activeParticles = 0;
                if (activeParticles > 0 && env.rainIntensity() < 0.3f) {
                    glEnable(GL_BLEND);
                    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE, GL_ZERO, GL_ONE);
                    glDepthMask(false);
                    glUseProgram(particleProg);
                    glUniformMatrix4fv(particleLocs.vp, false, vpBuf);
                    glUniform3f(particleLocs.camRight, camRightX, camRightY, camRightZ);
                    glUniform3f(particleLocs.camUp, camUpX, camUpY, camUpZ);
                    glUniform1f(particleLocs.time, timeSec);
                    glUniform2f(particleLocs.windDir, env.windDirX(), env.windDirZ());
                    glUniform1f(particleLocs.windSpeed, env.windSpeed());
                    glUniform1i(particleLocs.kind, snowfall ? (eraId == 5 ? 3 : 2) : lit.particleKind());
                    if (snowfall) {
                        glActiveTexture(GL_TEXTURE4);
                        glBindTexture(GL_TEXTURE_2D, terrainHeightTex);
                        glUniform1i(particleLocs.heightMap, 4);
                        glUniform1i(particleLocs.eraId, eraId);
                        glUniform1i(particleLocs.highSnow, "HIGHLANDS".equals(env.season()) ? 1 : 0);
                    }
                    glBindVertexArray(particleVao);
                    glDrawArraysInstanced(GL_TRIANGLES, 0, 6, activeParticles);
                    glDepthMask(true);
                    glDisable(GL_BLEND);
                    drawCalls++;
                }

                // PASS 3: Single-pass HDR Post-Process (Bloom + Volumetric God-Rays + Cinematic Blur + ACES + Split Hairline!)
                pboAlreadyFlipped = false;
                if (useHdr) {
                    boolean allowVol = env.effectEnabled(7)
                            && (gxFeatureMask & 8) != 0
                            && !env.renderMode().isClayCompare()
                            && !neutralClayMode
                            && shouldEnableVolumetricRays(gs.quality())
                            && eraId != 5
                            && lit.sunDir()[1] > 0.08f;
                    float sunU = 0.5f;
                    float sunV = 0.72f;
                    float sunVis = 0.0f;
                    if (allowVol) {
                        boolean sunOnScreen = projectPointInto(curVp,
                                curCamEye[0] + lit.sunDir()[0] * 180f,
                                curCamEye[1] + lit.sunDir()[1] * 180f,
                                curCamEye[2] + lit.sunDir()[2] * 180f,
                                1.0, 1.0, curSunScr);
                        if (sunOnScreen) {
                            sunU = (float) Math.max(0.0, Math.min(1.0, curSunScr[0]));
                            sunV = (float) Math.max(0.0, Math.min(1.0, 1.0 - curSunScr[1]));
                            sunVis = 0.72f;
                        } else {
                            sunVis = 0.25f;
                        }
                    }
                    boolean allowBloom = env.effectEnabled(8)
                            && (gxFeatureMask & 8) != 0
                            && !env.renderMode().isClayCompare()
                            && !neutralClayMode
                            && shouldEnableHdrBloom(gs.quality());
                    float bloomStr = gs.quality().isBloomEnabled() ? 0.22f : 0.12f;

                    hdrPass.renderComposite(
                            colorFbo, pboWidth, pboHeight,
                            lit.exposure(),
                            allowBloom, 0.95f, bloomStr,
                            allowVol, sunU, sunV, sunVis, skyCfg.sunColor(),
                            approachBlurStrength, motionVelX, motionVelY,
                            env.renderMode() == RenderDebugMode.CLAY_SPLIT, env.splitRatio(),
                            env.renderMode().isClayCompare() ? 0f : env.rainIntensity(),
                            timeSec, true
                    );
                    pboAlreadyFlipped = true;
                    drawCalls += allowBloom ? 4 : 1;
                } else if (msaaFbo != 0) {
                    glBindFramebuffer(GL_READ_FRAMEBUFFER, msaaFbo);
                    glBindFramebuffer(GL_DRAW_FRAMEBUFFER, colorFbo);
                    glBlitFramebuffer(0, pboHeight, pboWidth, 0, 0, 0, pboWidth, pboHeight, GL_COLOR_BUFFER_BIT, GL_NEAREST);
                    pboAlreadyFlipped = true;
                }

                performAsyncPboReadback();

                long frameEndNs = System.nanoTime();
                if (trial != null) trial.rendered(frameEndNs, cpuStart, gpuNs, gs, pboWidth, pboHeight,
                        useHdr ? 0 : activeMsaaSamples, activeShadowSize, useHdr);
                double frameMs = (frameEndNs - lastFrameNs) / 1_000_000.0;
                lastFrameNs = frameEndNs;

                int limit = gs.fpsLimit();
                if (limit > 0) {
                    long targetNs = 1_000_000_000L / limit;
                    nextFrameDeadlineNs += targetNs;
                    long nowNs = System.nanoTime();
                    if (nextFrameDeadlineNs < nowNs - targetNs) nextFrameDeadlineNs = nowNs;
                    nextFrameDeadlineNs = phaseAlignedDeadlineNs(nextFrameDeadlineNs, lastFxPulseNs, fxPulsePeriodNs, targetNs);
                    long remNs = nextFrameDeadlineNs - nowNs;
                    if (remNs > 2_500_000L) {
                        long sleepNs = remNs - 2_000_000L;
                        try { Thread.sleep(sleepNs / 1_000_000L, (int) (sleepNs % 1_000_000L)); } catch (InterruptedException ignored) { }
                    }
                    while (System.nanoTime() < nextFrameDeadlineNs) Thread.onSpinWait();
                } else {
                    nextFrameDeadlineNs = frameEndNs;
                }

                framesInWindow++;
                if (framesInWindow > 2) {
                    frameTimes[sampleIdx] = frameMs;
                    sampleIdx = (sampleIdx + 1) % MAX_SAMPLES;
                    if (sampleCount < MAX_SAMPLES) sampleCount++;
                }

                if (frameEndNs - lastTelemetryNs > 400_000_000L) {
                    lastTelemetryNs = frameEndNs;
                    double elapsedS = Math.max(0.05, (frameEndNs - windowStartNs) / 1_000_000_000.0);
                    double fps = framesInWindow / elapsedS;
                    double avg = 0, p95 = 0, p99 = 0, low1 = 0;
                    if (sampleCount > 0) {
                        System.arraycopy(frameTimes, 0, sortedFrameBuf, 0, sampleCount);
                        Arrays.sort(sortedFrameBuf, 0, sampleCount);
                        for (int i = 0; i < sampleCount; i++) avg += sortedFrameBuf[i];
                        avg /= sampleCount;
                        p95 = sortedFrameBuf[Math.min(sampleCount - 1, (int) Math.floor(sampleCount * 0.95))];
                        p99 = sortedFrameBuf[Math.min(sampleCount - 1, (int) Math.floor(sampleCount * 0.99))];
                        low1 = p99 > 0.01 ? (1000.0 / p99) : fps;
                    }
                    int activeHandles = globalRegistry.activeResourceCount()
                            + targetRegistry.activeResourceCount()
                            + shadowRegistry.activeResourceCount()
                            + eraRegistry.activeResourceCount()
                            + forestRegistry.activeResourceCount()
                            + arcRegistry.activeResourceCount()
                            + reactiveRegistry.activeResourceCount()
                            + planarReflection.activeResourceCount()
                            + hdrPass.activeResourceCount();
                    statsRef.set(new RenderStats(
                            name(), framesInWindow, fps, low1, avg, p95, p99, lastLoadTimeMs,
                            drawCalls, tris, culledChunks, activeTrees, activeParticles,
                            shaderCache.getCacheHits(), activeHandles
                    ));
                    double avgRbMs = readbackCount > 0 ? (readbackTotalNs / (double) readbackCount) / 1_000_000.0 : 0.0;
                    double maxStallMs = maxFenceStallNs / 1_000_000.0;
                    long fxFrames;
                    double fxFps = 0.0, fxP95 = 0.0, fxP99 = 0.0;
                    synchronized (fxStatsLock) {
                        fxFrames = fxPresentedFrames;
                        double fxElap = Math.max(0.05, (frameEndNs - (fxWindowStartNs > 0 ? fxWindowStartNs : windowStartNs)) / 1_000_000_000.0);
                        fxFps = fxFrames / fxElap;
                        if (fxSampleCount > 0) {
                            System.arraycopy(fxFrameTimes, 0, sortedFxBuf, 0, fxSampleCount);
                            Arrays.sort(sortedFxBuf, 0, fxSampleCount);
                            fxP95 = sortedFxBuf[Math.min(fxSampleCount - 1, (int) Math.floor(fxSampleCount * 0.95))];
                            fxP99 = sortedFxBuf[Math.min(fxSampleCount - 1, (int) Math.floor(fxSampleCount * 0.99))];
                        }
                    }
                    String diag = (staleSkippedFrames > framesInWindow / 10 || maxStallMs > 18.0) ? "READBACK_FENCE_STALL"
                            : (avgRbMs > 4.0 || fxP95 > p95 + 4.0 || fxFps < fps * 0.90) ? "FX_COMPOSITE_OR_PRESENT"
                            : (limit > 0 && fps >= limit - 1.0 && p95 <= 1500.0 / limit) ? "FPS_CAPPED_OK"
                            : (avg > 17.5) ? "GPU_BOUND" : "FX_READBACK_TAIL_SPIKE";
                    fxStatsRef.set(new FxPresentationStats(fxFrames, fxFps, fxP95, fxP99,
                            staleSkippedFrames, avgRbMs, maxStallMs, diag));
                    updateGpuContextReport();
                }
            }
        } catch (Throwable t) {
            initFailureReason = t.getClass().getSimpleName() + ": " + t.getMessage();
            System.err.println("[VATAN-GL] Renderer stopped, falling back to JavaFX 3D: " + initFailureReason);
            t.printStackTrace(System.err);
            initLatch.countDown();
        } finally {
            stopNvmlSampler();
            com.vatan.ui.fx.GamepadBridge.setGlfwActive(false);
            try {
                trialTimer.dispose();
                deletePboFences();
                disposeRegistry(reactiveRegistry);
                planarReflection.dispose();
                hdrPass.dispose();
                disposeRegistry(arcRegistry);
                disposeRegistry(forestRegistry);
                disposeRegistry(eraRegistry);
                disposeRegistry(shadowRegistry);
                disposeRegistry(targetRegistry);
                disposeRegistry(globalRegistry);
                shaderCache.clearMemoryMap();
                if (window != MemoryUtil.NULL) {
                    glfwDestroyWindow(window);
                    window = MemoryUtil.NULL;
                }
                glfwTerminate();
            } catch (Throwable ignored) { }
            if (errCb != null) {
                GLFWErrorCallback old = glfwSetErrorCallback(null);
                if (old != null) old.free();
            }
            initialized.set(false);
        }
    }

    static boolean shouldEnableVolumetricRays(GraphicsQuality quality) {
        return quality != null && quality.ordinal() >= GraphicsQuality.ULTRA.ordinal();
    }

    static boolean shouldEnableHdrBloom(GraphicsQuality quality) {
        return quality != null && (quality.isBloomEnabled() || quality == GraphicsQuality.ULTRA);
    }

    static boolean shouldUpdateShadowMap(boolean dirty, boolean hasDynamicShadowCasters,
                                         boolean fixedTimeMode, boolean sunChanged,
                                         long framesSinceLastRender, GraphicsQuality quality) {
        if (dirty || sunChanged) return true;
        if (!hasDynamicShadowCasters || fixedTimeMode) return false;
        long interval = (quality != null && quality.ordinal() >= GraphicsQuality.ULTRA.ordinal()) ? 6L : 15L;
        return framesSinceLastRender >= interval;
    }

    static int reflectionDivisorFor(GraphicsQuality quality) {
        return (quality != null && quality.ordinal() >= GraphicsQuality.ULTRA.ordinal()) ? 2 : 3;
    }

    static boolean shouldUpdatePlanarReflection(boolean valid, boolean stateChanged,
                                                boolean cameraMoved, boolean fixedTimeMode,
                                                long framesSinceLastRender, GraphicsQuality quality) {
        if (!valid || stateChanged) return true;
        if (fixedTimeMode) return false;
        boolean ultraPlus = quality != null && quality.ordinal() >= GraphicsQuality.ULTRA.ordinal();
        if (cameraMoved) {
            return framesSinceLastRender >= (ultraPlus ? 2L : 3L);
        }
        return framesSinceLastRender >= (ultraPlus ? 4L : 8L);
    }

    private static int eraIdFor(String chapterId) {
        if (chapterId == null) return 1;
        return switch (chapterId.toLowerCase(Locale.ROOT)) {
            case "ch2" -> 2;
            case "ch3" -> 3;
            case "ch4" -> 4;
            case "ch5" -> 5;
            default -> 1;
        };
    }

    private PbrLocs cachePbrLocs(int prog) {
        return new PbrLocs(
                glGetUniformLocation(prog, "uVP"),
                glGetUniformLocation(prog, "uModel"),
                glGetUniformLocation(prog, "uLightSpace"),
                glGetUniformLocation(prog, "uCamPos"),
                glGetUniformLocation(prog, "uSunDir"),
                glGetUniformLocation(prog, "uSunColor"),
                glGetUniformLocation(prog, "uAmbientSky"),
                glGetUniformLocation(prog, "uAmbientGround"),
                glGetUniformLocation(prog, "uFogColor"),
                glGetUniformLocation(prog, "uFogDensity"),
                glGetUniformLocation(prog, "uFogHeightFalloff"),
                glGetUniformLocation(prog, "uExposure"),
                glGetUniformLocation(prog, "uBloom"),
                glGetUniformLocation(prog, "uShadowEnabled"),
                glGetUniformLocation(prog, "uPointLightCount"),
                glGetUniformLocation(prog, "uPointLightPos"),
                glGetUniformLocation(prog, "uPointLightCol"),
                glGetUniformLocation(prog, "uUseTex"),
                glGetUniformLocation(prog, "uUseNormalMap"),
                glGetUniformLocation(prog, "uRoughness"),
                glGetUniformLocation(prog, "uMetallic"),
                glGetUniformLocation(prog, "uAlbedoTex"),
                glGetUniformLocation(prog, "uShadowMap"),
                glGetUniformLocation(prog, "uNormalMap"),
                glGetUniformLocation(prog, "uRoughMap"),
                glGetUniformLocation(prog, "uHeightMap"),
                glGetUniformLocation(prog, "uTime"),
                glGetUniformLocation(prog, "uMaterialMode"),
                glGetUniformLocation(prog, "uEraId"),
                glGetUniformLocation(prog, "uHdrPipeline"),
                glGetUniformLocation(prog, "uRenderMode"),
                glGetUniformLocation(prog, "uSplitRatio"),
                glGetUniformLocation(prog, "uViewportW"),
                glGetUniformLocation(prog, "uEffectStage"),
                glGetUniformLocation(prog, "uCloudCov"),
                glGetUniformLocation(prog, "uWindDir"),
                glGetUniformLocation(prog, "uWindSpeed"),
                glGetUniformLocation(prog, "uWetness"),
                glGetUniformLocation(prog, "uRainIntensity"),
                glGetUniformLocation(prog, "uSnowIntensity"),
                glGetUniformLocation(prog, "uHighSnow"),
                glGetUniformLocation(prog, "uThinTranslucency"),
                glGetUniformLocation(prog, "uClipEnabled"),
                glGetUniformLocation(prog, "uClipPlane"),
                glGetUniformLocation(prog, "uNeutralClay"),
                glGetUniformLocation(prog, "uGxFeatureMask"));
    }

    private void uploadCommonPbrUniforms(PbrLocs loc, FloatBuffer vpBuf, FloatBuffer modelBuf, FloatBuffer lsBuf,
                                         float[] eye, EraWorldBuilder.EraLighting lit, AtmosphericSkyPass.SkyConfig skyCfg,
                                         GraphicsSettings gs, VisualEnvironmentState env, int eraId,
                                         int hdrPipeline, float thinTranslucency,
                                         int clipEnabled, float clipNx, float clipNy, float clipNz, float clipD,
                                         float viewportW) {
        glUniformMatrix4fv(loc.vp, false, vpBuf);
        glUniformMatrix4fv(loc.model, false, modelBuf);
        glUniformMatrix4fv(loc.lightSpace, false, lsBuf);
        glUniform3f(loc.camPos, eye[0], eye[1], eye[2]);
        glUniform3f(loc.sunDir, lit.sunDir()[0], lit.sunDir()[1], lit.sunDir()[2]);
        glUniform3f(loc.sunColor, skyCfg.sunColor()[0], skyCfg.sunColor()[1], skyCfg.sunColor()[2]);
        glUniform3f(loc.ambientSky, lit.ambientSky()[0], lit.ambientSky()[1], lit.ambientSky()[2]);
        glUniform3f(loc.ambientGround, lit.ambientGround()[0], lit.ambientGround()[1], lit.ambientGround()[2]);
        glUniform3f(loc.fogColor, skyCfg.horizonColor()[0], skyCfg.horizonColor()[1], skyCfg.horizonColor()[2]);
        glUniform1f(loc.fogDensity, lit.fogDensity());
        glUniform1f(loc.fogHeightFalloff, lit.fogHeightFalloff());
        glUniform1f(loc.exposure, lit.exposure());
        glUniform1i(loc.bloom, gs.quality().isBloomEnabled() ? 1 : 0);
        glUniform1i(loc.shadowEnabled, activeShadowSize > 0 ? 1 : 0);
        glUniform1f(loc.time, env.effectiveTimeSec());
        glUniform1i(loc.eraId, eraId);
        glUniform1i(loc.hdrPipeline, hdrPipeline);
        glUniform1i(loc.renderMode, env.renderMode().shaderId());
        glUniform1f(loc.splitRatio, env.splitRatio());
        glUniform1f(loc.viewportW, viewportW);
        glUniform1i(loc.effectStage, env.effectStage());
        glUniform1f(loc.cloudCov, env.cloudCoverage());
        glUniform2f(loc.windDir, env.windDirX(), env.windDirZ());
        glUniform1f(loc.windSpeed, env.windSpeed());
        glUniform1f(loc.wetness, env.wetness());
        glUniform1f(loc.rainInt, env.rainIntensity());
        glUniform1f(loc.snowInt, env.snowIntensity());
        glUniform1i(loc.highSnow, "HIGHLANDS".equals(env.season()) ? 1 : 0);
        glUniform1f(loc.thinTrans, thinTranslucency);
        glUniform1i(loc.clipEnabled, clipEnabled);
        glUniform4f(loc.clipPlane, clipNx, clipNy, clipNz, clipD);
        glUniform1i(loc.neutralClay, neutralClayMode ? 1 : 0);
        glUniform1i(loc.gxFeatureMask, gxFeatureMask);
        glUniform1i(loc.pointLightCount, activePointLightCount);
        if (activePointLightCount > 0) {
            glUniform3fv(loc.pointLightPos, pointLightsPos);
            glUniform3fv(loc.pointLightCol, pointLightsCol);
        }
    }

    private void updatePointLights(float timeSec) {
        int count = 0;
        if (focusRegion != null && !focusRegion.isBlank()) {
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(activeProfile, focusRegion);
            if (rc != null) {
                pointLightsPos[0] = EraWorldBuilder.worldXFromNx(rc.nx());
                pointLightsPos[1] = EraWorldBuilder.worldYAt(activeGrid, activeProfile, rc.nx(), rc.nz()) + 5.2f;
                pointLightsPos[2] = EraWorldBuilder.worldZFromNz(rc.nz());
                pointLightsCol[0] = 2.0f; pointLightsCol[1] = 1.48f; pointLightsCol[2] = 0.62f;
                count = 1;
            }
        }
        // Flickering campfires, lighthouses, reactive depot lanterns & Ch5 Hakkari tactical beacons
        List<LivingWorldSceneBuilder.CampfireGlow> extraLights =
                reactiveProps == null ? List.of() : reactiveProps.extraLights();
        for (LivingWorldSceneBuilder.CampfireGlow cg : extraLights) {
            if (count >= MAX_POINT_LIGHTS) break;
            float flicker = 0.88f + 0.22f * (float) Math.sin(timeSec * 6.0 + cg.phase());
            pointLightsPos[count * 3] = cg.x();
            pointLightsPos[count * 3 + 1] = cg.y();
            pointLightsPos[count * 3 + 2] = cg.z();
            pointLightsCol[count * 3] = cg.r() * flicker;
            pointLightsCol[count * 3 + 1] = cg.g() * flicker;
            pointLightsCol[count * 3 + 2] = cg.b() * flicker;
            count++;
        }
        for (LivingWorldSceneBuilder.CampfireGlow cg : campfires) {
            if (count >= MAX_POINT_LIGHTS) break;
            float flicker = cg.modernBeacon()
                    ? (0.85f + 0.30f * (float) Math.sin(timeSec * 3.1 + cg.phase()))
                    : (0.82f + 0.28f * (float) Math.sin(timeSec * 7.2 + cg.phase()));
            pointLightsPos[count * 3] = cg.x();
            pointLightsPos[count * 3 + 1] = cg.y();
            pointLightsPos[count * 3 + 2] = cg.z();
            pointLightsCol[count * 3] = cg.r() * flicker;
            pointLightsCol[count * 3 + 1] = cg.g() * flicker;
            pointLightsCol[count * 3 + 2] = cg.b() * flicker;
            count++;
        }
        for (Map.Entry<String, HudSnapshot.RegionSnapshot> e : regions.entrySet()) {
            if (count >= MAX_POINT_LIGHTS) break;
            if (e.getKey().equalsIgnoreCase(focusRegion)) continue;
            if (e.getValue().value() <= 8) {
                WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(activeProfile, e.getKey());
                if (rc == null) continue;
                pointLightsPos[count * 3] = EraWorldBuilder.worldXFromNx(rc.nx());
                pointLightsPos[count * 3 + 1] = EraWorldBuilder.worldYAt(activeGrid, activeProfile, rc.nx(), rc.nz()) + 4.0f;
                pointLightsPos[count * 3 + 2] = EraWorldBuilder.worldZFromNz(rc.nz());
                pointLightsCol[count * 3] = 1.85f; pointLightsCol[count * 3 + 1] = 0.50f; pointLightsCol[count * 3 + 2] = 0.26f;
                count++;
            }
        }
        activePointLightCount = count;
    }

    private void disposeRegistry(GpuResourceRegistry reg) {
        reg.disposeAll(
                id -> glDeleteVertexArrays(id),
                id -> glDeleteBuffers(id),
                id -> glDeleteTextures(id),
                id -> glDeleteFramebuffers(id),
                id -> glDeleteRenderbuffers(id),
                id -> glDeleteProgram(id)
        );
    }

    private int clampMsaa(int requested) {
        if (requested < 2 || maxHardwareSamples < 2) return 0;
        int capped = Math.min(requested, Math.min(8, maxHardwareSamples));
        return capped >= 4 ? 4 : 2;
    }

    private void deletePboFences() {
        for (int i = 0; i < pboFences.length; i++) {
            if (pboFences[i] != 0L) {
                try { org.lwjgl.opengl.GL32.glDeleteSync(pboFences[i]); } catch (Throwable ignored) { }
                pboFences[i] = 0L;
            }
        }
    }

    private void rebuildRenderTargets(int w, int h) {
        pboWidth = clampDim(w);
        pboHeight = clampDim(h);
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        // Drain in-flight reads before deleting PBO/FBO handles on resize or MSAA change.
        try { glFinish(); } catch (Throwable ignored) { }
        checkContextResetOrThrow("rebuildRenderTargets:glFinish");
        deletePboFences();
        disposeRegistry(targetRegistry);
        glActiveTexture(GL_TEXTURE0);
        colorFbo = 0; colorTex = 0; depthRbo = 0;
        msaaFbo = 0; msaaColorRbo = 0; msaaDepthRbo = 0;
        java.util.Arrays.fill(pboIds, 0);

        colorTex = targetRegistry.trackTexture(glGenTextures());
        glBindTexture(GL_TEXTURE_2D, colorTex);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, pboWidth, pboHeight, 0, GL_RGBA, GL_UNSIGNED_BYTE, (ByteBuffer) null);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);

        depthRbo = targetRegistry.trackRenderbuffer(glGenRenderbuffers());
        glBindRenderbuffer(GL_RENDERBUFFER, depthRbo);
        glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, pboWidth, pboHeight);

        colorFbo = targetRegistry.trackFramebuffer(glGenFramebuffers());
        glBindFramebuffer(GL_FRAMEBUFFER, colorFbo);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, colorTex, 0);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depthRbo);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("Offscreen color FBO eksik!");
        }

        if (activeMsaaSamples >= 2) {
            int candColorRbo = 0;
            int candDepthRbo = 0;
            int candFbo = 0;
            boolean msaaComplete = false;
            try {
                candColorRbo = glGenRenderbuffers();
                glBindRenderbuffer(GL_RENDERBUFFER, candColorRbo);
                glRenderbufferStorageMultisample(GL_RENDERBUFFER, activeMsaaSamples, GL_RGBA8, pboWidth, pboHeight);

                candDepthRbo = glGenRenderbuffers();
                glBindRenderbuffer(GL_RENDERBUFFER, candDepthRbo);
                glRenderbufferStorageMultisample(GL_RENDERBUFFER, activeMsaaSamples, GL_DEPTH_COMPONENT24, pboWidth, pboHeight);

                candFbo = glGenFramebuffers();
                glBindFramebuffer(GL_FRAMEBUFFER, candFbo);
                glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, candColorRbo);
                glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, candDepthRbo);
                if (glCheckFramebufferStatus(GL_FRAMEBUFFER) == GL_FRAMEBUFFER_COMPLETE) {
                    msaaColorRbo = targetRegistry.trackRenderbuffer(candColorRbo);
                    msaaDepthRbo = targetRegistry.trackRenderbuffer(candDepthRbo);
                    msaaFbo = targetRegistry.trackFramebuffer(candFbo);
                    msaaComplete = true;
                }
            } finally {
                if (!msaaComplete) {
                    if (candFbo != 0) glDeleteFramebuffers(candFbo);
                    if (candColorRbo != 0) glDeleteRenderbuffers(candColorRbo);
                    if (candDepthRbo != 0) glDeleteRenderbuffers(candDepthRbo);
                    msaaFbo = 0; msaaColorRbo = 0; msaaDepthRbo = 0;
                }
            }
        }
        glBindFramebuffer(GL_FRAMEBUFFER, 0);

        long byteSize = (long) pboWidth * pboHeight * 4L;
        for (int i = 0; i < pboIds.length; i++) {
            pboIds[i] = targetRegistry.trackBuffer(glGenBuffers());
            glBindBuffer(GL_PIXEL_PACK_BUFFER, pboIds[i]);
            glBufferData(GL_PIXEL_PACK_BUFFER, byteSize, GL_STREAM_READ);
        }
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        pboIndex = 0;

        final IntBuffer fxBuf = BufferUtils.createIntBuffer(pboWidth * pboHeight);
        final FrameMailbox<IntBuffer> buffers = new FrameMailbox<>(BufferUtils.createIntBuffer(pboWidth * pboHeight),
                BufferUtils.createIntBuffer(pboWidth * pboHeight));
        final int rw = pboWidth, rh = pboHeight;
        frameTargetRef.set(null);
        Platform.runLater(() -> {
            stopFxPresentTimer();
            if (disposed.get()) return;
            PixelBuffer<IntBuffer> pb = new PixelBuffer<>(rw, rh, fxBuf, PixelFormat.getIntArgbPreInstance());
            outputView.setImage(new WritableImage(pb));
            FrameTarget ft = new FrameTarget(pb, fxBuf, buffers, rw, rh);
            frameTargetRef.set(ft);
            AnimationTimer timer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    long pulseNow = System.nanoTime();
                    long prevPulse = lastFxPulseNs;
                    if (prevPulse > 0L) {
                        long dt = pulseNow - prevPulse;
                        if (dt >= 5_000_000L && dt <= 50_000_000L) {
                            long cur = fxPulsePeriodNs;
                            fxPulsePeriodNs = (cur == 0L) ? dt : (cur * 7L + dt) / 8L;
                        }
                    }
                    lastFxPulseNs = pulseNow;
                    if (disposed.get() || frameTargetRef.get() != ft) {
                        stop();
                        return;
                    }
                    presentFrame(ft);
                }
            };
            fxPresentTimerRef.set(timer);
            timer.start();
        });
    }

    private void ensureShadowTarget(int size) {
        int resolved = (size <= 0) ? 0 : Math.min(4096, Math.max(512, size));
        if (resolved == activeShadowSize) return;
        shadowMapRenderedOnce = false;
        shadowMapDirty = true;
        disposeRegistry(shadowRegistry);
        shadowFbo = 0; shadowTex = 0;
        activeShadowSize = resolved;
        if (resolved == 0) return;

        shadowTex = shadowRegistry.trackTexture(glGenTextures());
        glBindTexture(GL_TEXTURE_2D, shadowTex);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_DEPTH_COMPONENT, resolved, resolved, 0, GL_DEPTH_COMPONENT, GL_FLOAT, (ByteBuffer) null);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_BORDER);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_BORDER);
        glTexParameterfv(GL_TEXTURE_2D, GL_TEXTURE_BORDER_COLOR, SHADOW_BORDER_WHITE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_FUNC, GL_LEQUAL);

        shadowFbo = shadowRegistry.trackFramebuffer(glGenFramebuffers());
        glBindFramebuffer(GL_FRAMEBUFFER, shadowFbo);
        glFramebufferTexture2D(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_TEXTURE_2D, shadowTex, 0);
        glDrawBuffer(GL_NONE);
        glReadBuffer(GL_NONE);
        if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("Shadow FBO eksik!");
        }
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    // A full ring has no destination for another draw. Wait only on the GL
    // thread and return to the outer loop on timeout so pause/stop still work.
    // Every read is flushed at the end of performAsyncPboReadback.
    static boolean readbackAvailable(long[] fences, int oldest, java.util.function.LongToIntFunction wait) {
        for (long fence : fences) if (fence == 0L) return true;
        return switch (wait.applyAsInt(fences[oldest])) {
            case GL_ALREADY_SIGNALED, GL_CONDITION_SATISFIED -> true;
            case GL_TIMEOUT_EXPIRED -> false;
            default -> throw new IllegalStateException("OpenGL readback fence failed");
        };
    }

    private int waitForOldestReadback(long fence) {
        long start = System.nanoTime();
        int result = glClientWaitSync(fence, 0, 2_000_000L);
        maxFenceStallNs = Math.max(maxFenceStallNs, System.nanoTime() - start);
        return result;
    }

    static long phaseAlignedDeadlineNs(long nextDeadlineNs, long lastFxPulseNs, long fxPulsePeriodNs, long targetNs) {
        if (lastFxPulseNs <= 0L || fxPulsePeriodNs <= 0L || targetNs < 10_000_000L || targetNs > 40_000_000L) {
            return nextDeadlineNs;
        }
        if (Math.abs(fxPulsePeriodNs - targetNs) > 350_000L) {
            return nextDeadlineNs;
        }
        if (Math.abs(nextDeadlineNs - lastFxPulseNs) >= 250_000_000L) {
            return nextDeadlineNs;
        }
        long desiredLeadNs = Math.min(4_500_000L, targetNs / 3L);
        long targetPhase = lastFxPulseNs - desiredLeadNs;
        long rawErr = Math.floorMod(nextDeadlineNs - targetPhase, targetNs);
        if (rawErr > targetNs / 2L) rawErr -= targetNs;
        if (Math.abs(rawErr) <= 1_500_000L) {
            return nextDeadlineNs;
        }
        long clampedErr = rawErr < 0L ? -Math.min(200_000L, -rawErr) : Math.min(120_000L, rawErr);
        return nextDeadlineNs - clampedErr;
    }

    private void performAsyncPboReadback() {
        // Poll from newest to oldest. A later signalled fence on this GL stream
        // also completes all earlier reads. Never overwrite a busy PBO.
        int ring = pboIds.length;
        int ready = -1;
        int free = -1;
        boolean waiting = false;
        for (int age = 1; age <= ring; age++) {
            int index = (pboIndex + ring - age) % ring;
            long fence = pboFences[index];
            if (fence == 0L) {
                free = index;
                continue;
            }
            if (ready < 0) {
                long start = System.nanoTime();
                int status = org.lwjgl.opengl.GL32.glClientWaitSync(fence, 0, 0L);
                maxFenceStallNs = Math.max(maxFenceStallNs, System.nanoTime() - start);
                if (status == org.lwjgl.opengl.GL32.GL_TIMEOUT_EXPIRED) {
                    waiting = true;
                    continue;
                }
                if (status == org.lwjgl.opengl.GL32.GL_WAIT_FAILED)
                    throw new IllegalStateException("OpenGL readback fence failed");
                ready = index;
            } else {
                free = index;
            }
            org.lwjgl.opengl.GL32.glDeleteSync(fence);
            pboFences[index] = 0L;
        }
        if (ready < 0 && waiting) staleSkippedFrames++;
        if (free < 0 && ready >= 0) {
            copyPbo(ready);
            free = ready;
            ready = -1;
        }
        if (free >= 0) {
            glBindFramebuffer(GL_FRAMEBUFFER, colorFbo);
            glBindBuffer(GL_PIXEL_PACK_BUFFER, pboIds[free]);
            glReadPixels(0, 0, pboWidth, pboHeight, GL_BGRA, GL_UNSIGNED_INT_8_8_8_8_REV, 0L);
            pboFlipped[free] = pboAlreadyFlipped;
            long fence = org.lwjgl.opengl.GL32.glFenceSync(org.lwjgl.opengl.GL32.GL_SYNC_GPU_COMMANDS_COMPLETE, 0);
            if (fence == 0L) {
                checkContextResetOrThrow("glFenceSync");
                drainGlErrors("glFenceSync");
                throw new IllegalStateException("OpenGL glFenceSync returned 0 (context/driver error)");
            }
            pboFences[free] = fence;
            pboIndex = (free + 1) % ring;
        }
        trialTimer.end();
        glFlush();
        if (ready >= 0) copyPbo(ready);
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
    }

    private void copyPbo(int index) {
        FrameTarget ft = frameTargetRef.get();
        if (ft == null || ft.w() != pboWidth || ft.h() != pboHeight) return;
        IntBuffer target = ft.mailbox().acquire();
        if (target == null) return;
        long start = System.nanoTime();
        glBindBuffer(GL_PIXEL_PACK_BUFFER, pboIds[index]);
        long rowBytes = ft.w() * 4L;
        long byteLen = rowBytes * ft.h();
        ByteBuffer mapped = org.lwjgl.opengl.GL30.glMapBufferRange(
                GL_PIXEL_PACK_BUFFER, 0L, byteLen, org.lwjgl.opengl.GL30.GL_MAP_READ_BIT);
        if (mapped == null) {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
            ft.mailbox().release(target);
            return;
        }
        boolean valid;
        try {
            long src = MemoryUtil.memAddress(mapped);
            long dst = MemoryUtil.memAddress(target);
            if (pboFlipped[index]) {
                MemoryUtil.memCopy(src, dst, byteLen);
            } else {
                for (int y = 0; y < ft.h(); y++) {
                    MemoryUtil.memCopy(src + (ft.h() - 1 - y) * rowBytes, dst + y * rowBytes, rowBytes);
                }
            }
        } finally {
            valid = glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
        }
        readbackTotalNs += System.nanoTime() - start;
        readbackCount++;
        if (!valid) ft.mailbox().release(target);
        else ft.mailbox().publish(target);
    }

    private void presentFrame(FrameTarget ft) {
        IntBuffer source = ft.mailbox().take();
        if (source == null) return;
        try {
            if (disposed.get() || frameTargetRef.get() != ft) return;
            ft.pb().updateBuffer(buffer -> {
                ft.fxBuf().clear();
                MemoryUtil.memCopy(MemoryUtil.memAddress(source), MemoryUtil.memAddress(ft.fxBuf()),
                        (long) ft.w() * ft.h() * 4L);
                return null;
            });
            long nowNs = System.nanoTime();
            FrameTrial shown = currentTrial;
            if (shown != null) shown.uploaded(nowNs);
            synchronized (fxStatsLock) {
                if (fxWindowStartNs == 0L) fxWindowStartNs = nowNs;
                if (lastFxPresentNs > 0L) {
                    fxFrameTimes[fxSampleIdx] = (nowNs - lastFxPresentNs) / 1_000_000.0;
                    fxSampleIdx = (fxSampleIdx + 1) % MAX_SAMPLES;
                    if (fxSampleCount < MAX_SAMPLES) fxSampleCount++;
                }
                lastFxPresentNs = nowNs;
                fxPresentedFrames++;
            }
        } finally {
            ft.mailbox().consumed(source);
        }
    }

    private void uploadEraResources(PendingEra era, GraphicsSettings gs) {
        shadowMapRenderedOnce = false;
        shadowMapDirty = true;
        planarReflection.markInvalid();
        lastReflHasState = false;
        disposeRegistry(arcRegistry);
        disposeRegistry(forestRegistry);
        disposeRegistry(eraRegistry);
        terrainTex = 0; terrainNormalTex = 0; terrainRoughTex = 0; terrainHeightTex = 0;
        archMesh = null; roadMesh = null; distantSkirtMesh = null; shipMesh = null;
        searchlightMesh = null; campaignArcMesh = null;
        amasyaRiverMesh = null; amasyaPatch = null;
        forestSpeciesMeshes.clear();
        terrainChunks.clear();
        activeGrid = era.grid;

        glActiveTexture(GL_TEXTURE0);
        if (era.textureResource != null) {
            terrainTex = loadResourceTexture(era.textureResource);
        }
        if (era.grid != null) {
            terrainNormalTex = buildNormalTextureFromGrid(era.grid, era.profile);
            terrainRoughTex = buildRoughnessTextureFromGrid(era.grid);
            terrainHeightTex = buildHeightLandMaskTexture(era.grid);
            terrainChunks = buildChunkedTerrain(era.grid, era.profile);
        }

        LivingWorldSceneBuilder.SceneData scene = LivingWorldSceneBuilder.build(
                era.chapterId, era.profile, era.grid, gs.effectiveTreeCount(), debugCityStage);
        lastBuiltCityStage = debugCityStage;
        archMesh = uploadMesh(scene.architectureMesh(), eraRegistry);
        roadMesh = scene.roadMesh().triangleCount() > 0 ? uploadMesh(scene.roadMesh(), eraRegistry) : null;
        distantSkirtMesh = uploadMesh(scene.distantSkirtMesh(), eraRegistry);
        searchlightMesh = scene.searchlightMesh().triangleCount() > 0 ? uploadMesh(scene.searchlightMesh(), eraRegistry) : null;
        amasyaPatch = scene.amasyaRiverPatch();
        amasyaRiverMesh = (amasyaPatch != null && amasyaPatch.riverWaterMesh().triangleCount() > 0)
                ? uploadMesh(amasyaPatch.riverWaterMesh(), eraRegistry) : null;
        ships = scene.ships();
        banners = scene.banners();
        campfires = scene.campfires();
        smokeAnchors = scene.smokeAnchors();
        searchlights = scene.searchlights();

        if (!ships.isEmpty()) {
            shipMesh = uploadMesh(Historical3DAssetBuilder.buildShipMesh(ships.get(0).kind()), eraRegistry);
        }
        uploadForestSpecies(era, scene.forestInstancesBySpecies());
        lastReactiveKey = null;
        uploadedDecision = null;
        drainGlErrors("uploadEra:" + era.chapterId);
    }

    private void rebuildReactiveProps(WorldDecisionVisualState frameDecision, WarMapLayout.MapProfile profile) {
        disposeRegistry(reactiveRegistry);
        reactiveStaticMesh = null;
        reactiveCartMesh = null;
        reactiveProps = null;
        if (activeGrid == null) return;
        reactiveProps = SettlementLayerBuilder.buildReactiveProps(
                frameDecision, amasyaPatch, profile, activeGrid);
        if (reactiveProps.staticPropsMesh().triangleCount() > 0) {
            reactiveStaticMesh = uploadMesh(reactiveProps.staticPropsMesh(), reactiveRegistry);
        }
        if (reactiveProps.movingCartMesh().triangleCount() > 0) {
            reactiveCartMesh = uploadMesh(reactiveProps.movingCartMesh(), reactiveRegistry);
        }
    }

    private void rebuildForestOnly(PendingEra era, GraphicsSettings gs) {
        shadowMapDirty = true;
        disposeRegistry(forestRegistry);
        forestSpeciesMeshes.clear();
        int trees = gs.effectiveTreeCount();
        if (era.grid == null || trees <= 0) return;
        Map<Historical3DAssetBuilder.TreeSpecies, float[]> speciesMap =
                LivingWorldSceneBuilder.buildMultiSpeciesForest(era.chapterId, era.profile, era.grid, trees);
        uploadForestSpecies(era, speciesMap);
    }

    private void uploadForestSpecies(PendingEra era, Map<Historical3DAssetBuilder.TreeSpecies, float[]> speciesMap) {
        if (speciesMap == null || speciesMap.isEmpty()) return;
        // The mesh persists across event dates. The shader applies the current weather per tree.
        EraWorldBuilder.EraLighting lit = EraWorldBuilder.lightingFor(era.chapterId, era.theme, crisisLevel, null, timeOfDay);
        for (Map.Entry<Historical3DAssetBuilder.TreeSpecies, float[]> e : speciesMap.entrySet()) {
            float[] instances = e.getValue();
            int placed = instances == null ? 0 : instances.length / 4;
            if (placed <= 0) continue;
            EraWorldBuilder.MeshCpuData treeMesh = Historical3DAssetBuilder.buildTreeSpeciesMesh(
                    e.getKey(), lit.treeBaseColor(), lit.treeTipColor());
            int vao = forestRegistry.trackVao(glGenVertexArrays());
            glBindVertexArray(vao);
            uploadAttrib(0, 3, treeMesh.pos(), forestRegistry);
            uploadAttrib(1, 3, treeMesh.nrm(), forestRegistry);
            uploadAttrib(2, 2, treeMesh.uv(), forestRegistry);
            uploadAttrib(3, 3, treeMesh.col(), forestRegistry);
            int ibo = forestRegistry.trackBuffer(glGenBuffers());
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
            glBufferData(GL_ELEMENT_ARRAY_BUFFER, treeMesh.idx(), GL_STATIC_DRAW);

            int instVbo = forestRegistry.trackBuffer(glGenBuffers());
            glBindBuffer(GL_ARRAY_BUFFER, instVbo);
            glBufferData(GL_ARRAY_BUFFER, instances, GL_STATIC_DRAW);
            glEnableVertexAttribArray(4);
            glVertexAttribPointer(4, 4, GL_FLOAT, false, 16, 0L);
            glVertexAttribDivisor(4, 1);
            glBindVertexArray(0);
            forestSpeciesMeshes.put(e.getKey(), new InstancedForestGpu(vao, treeMesh.idx().length, placed));
        }
    }

    private List<TerrainChunkGpu> buildChunkedTerrain(TerrainGrid grid, WarMapLayout.MapProfile profile) {
        int rows = grid.getRows(), cols = grid.getCols();
        float maxH = EraWorldBuilder.maxHeightFor(profile);
        float mapW = EraWorldBuilder.MAP_W, mapD = EraWorldBuilder.MAP_D;

        // Chunks of the same dimensions have identical local indices, regardless of height.
        // VAOs retain the element-buffer binding. Its sole owner is this era's registry.
        record Shape(int columns, int rows) {}
        record Elements(int id, int[] counts, int[] offsets) {}
        Map<Shape, Elements> byShape = new HashMap<>();
        List<TerrainChunkGpu> out = new ArrayList<>(CHUNK_GRID * CHUNK_GRID);
        for (int cy = 0; cy < CHUNK_GRID; cy++) {
            int rStart = (cy * (rows - 1)) / CHUNK_GRID;
            int rEnd = ((cy + 1) * (rows - 1)) / CHUNK_GRID;
            for (int cx = 0; cx < CHUNK_GRID; cx++) {
                int cStart = (cx * (cols - 1)) / CHUNK_GRID;
                int cEnd = ((cx + 1) * (cols - 1)) / CHUNK_GRID;
                int cw = cEnd - cStart + 1, ch = rEnd - rStart + 1;

                float[] pos = new float[cw * ch * 3];
                float[] nrm = new float[cw * ch * 3];
                float[] uv = new float[cw * ch * 2];
                float[] col = new float[cw * ch * 3];
                float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
                float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;

                for (int lr = 0; lr < ch; lr++) {
                    int r = rStart + lr;
                    float v = r / (float) (rows - 1);
                    float z = (v - 0.5f) * mapD;
                    for (int lc = 0; lc < cw; lc++) {
                        int c = cStart + lc;
                        float u = c / (float) (cols - 1);
                        float x = (u - 0.5f) * mapW;
                        double hn = grid.getHeight(r, c);
                        float y = grid.isLand(r, c) ? (float) (Math.pow(Math.max(0.0, hn), 0.90) * maxH) : -0.35f;
                        int vi = lr * cw + lc;
                        pos[vi * 3] = x; pos[vi * 3 + 1] = y; pos[vi * 3 + 2] = z;
                        uv[vi * 2] = u; uv[vi * 2 + 1] = v;
                        col[vi * 3] = 1f; col[vi * 3 + 1] = 1f; col[vi * 3 + 2] = 1f;
                        float hL = (float) grid.getHeight(r, Math.max(0, c - 1)) * maxH;
                        float hR = (float) grid.getHeight(r, Math.min(cols - 1, c + 1)) * maxH;
                        float hU = (float) grid.getHeight(Math.max(0, r - 1), c) * maxH;
                        float hD = (float) grid.getHeight(Math.min(rows - 1, r + 1), c) * maxH;
                        float stepX = mapW / Math.max(1, cols - 1) * 2f;
                        float stepZ = mapD / Math.max(1, rows - 1) * 2f;
                        float nx = (hL - hR) / stepX, ny = 1f, nz = (hU - hD) / stepZ;
                        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                        nrm[vi * 3] = nx / len; nrm[vi * 3 + 1] = ny / len; nrm[vi * 3 + 2] = nz / len;

                        if (x < minX) minX = x; if (x > maxX) maxX = x;
                        if (y < minY) minY = y; if (y > maxY) maxY = y;
                        if (z < minZ) minZ = z; if (z > maxZ) maxZ = z;
                    }
                }

                int vao = eraRegistry.trackVao(glGenVertexArrays());
                glBindVertexArray(vao);
                uploadAttrib(0, 3, pos, eraRegistry);
                uploadAttrib(1, 3, nrm, eraRegistry);
                uploadAttrib(2, 2, uv, eraRegistry);
                uploadAttrib(3, 3, col, eraRegistry);
                Shape shape = new Shape(cw, ch);
                Elements elements = byShape.get(shape);
                if (elements == null) {
                    TerrainIndices mesh = TerrainIndices.build(cw, ch);
                    int id = eraRegistry.trackBuffer(glGenBuffers());
                    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, id);
                    glBufferData(GL_ELEMENT_ARRAY_BUFFER, mesh.indices(), GL_STATIC_DRAW);
                    elements = new Elements(id, mesh.counts(), mesh.offsets());
                    byShape.put(shape, elements);
                } else {
                    glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, elements.id());
                }
                glBindVertexArray(0);
                out.add(new TerrainChunkGpu(vao, elements.counts(), elements.offsets(),
                        minX, minY - 0.5f, minZ, maxX, maxY + 0.5f, maxZ,
                        (minX + maxX) * 0.5f, (minZ + maxZ) * 0.5f));
            }
        }
        return out;
    }

    /**
     * CPU-baked 2x-upsampled RGBA8 topographic map (zero per-frame GPU cost!):
     * R = bilinearly smoothed DEM height, G = topological Chamfer SDF shoreline mask
     * (0=deep sea, 0.5=smooth coast, 1=inland), B = local valley/cavity AO, A = carved slope hatching.
     */
    private int buildHeightLandMaskTexture(TerrainGrid grid) {
        int rows = grid.getRows(), cols = grid.getCols();
        int sw = cols * 2, sh = rows * 2;
        float[] hMap = new float[sw * sh];
        float[] landD = new float[sw * sh];
        float[] seaD = new float[sw * sh];
        float inf = 1000f;
        for (int y = 0; y < sh; y++) {
            float v = (y + 0.5f) / sh;
            double nz = v * 2.0 - 1.0;
            for (int x = 0; x < sw; x++) {
                float u = (x + 0.5f) / sw;
                double nx = u * 2.0 - 1.0;
                float h = (float) Math.max(0.0, Math.min(1.0, grid.sampleHeightNormalized(nx, nz)));
                int i = y * sw + x;
                hMap[i] = h;
                boolean isLand = grid.isLand(Math.min(rows - 1, y / 2), Math.min(cols - 1, x / 2)) || h > 0.012f;
                landD[i] = isLand ? 0f : inf;
                seaD[i] = isLand ? inf : 0f;
            }
        }
        // Two-pass 3-4 Chamfer distance transform for smooth organic shoreline SDF
        chamferPass(landD, sw, sh);
        chamferPass(seaD, sw, sh);

        ByteBuffer buf = MemoryUtil.memAlloc(sw * sh * 4);
        try {
            for (int y = 0; y < sh; y++) {
                int y0 = Math.max(0, y - 3), y1 = Math.min(sh - 1, y + 3);
                int ym = Math.max(0, y - 1), yp = Math.min(sh - 1, y + 1);
                for (int x = 0; x < sw; x++) {
                    int i = y * sw + x;
                    float h = hMap[i];
                    float sdf = (seaD[i] - landD[i]) / 14.0f; // positive inland, negative offshore
                    float gMask = Math.max(0f, Math.min(1f, 0.5f + sdf * 0.5f));

                    // Local valley/cavity horizon AO (4-direction 3px + 1px ring)
                    float x0 = hMap[y * sw + Math.max(0, x - 3)];
                    float x1 = hMap[y * sw + Math.min(sw - 1, x + 3)];
                    float hN = hMap[y0 * sw + x];
                    float hS = hMap[y1 * sw + x];
                    float avgNb = (x0 + x1 + hN + hS) * 0.25f;
                    float cavity = Math.max(0f, (avgNb - h) * 8.5f);
                    float ao = Math.max(0.55f, Math.min(1.0f, 1.0f - cavity));

                    // Subtle carved topographic relief contour + slope hatching
                    float gx = hMap[y * sw + Math.min(sw - 1, x + 1)] - hMap[y * sw + Math.max(0, x - 1)];
                    float gy = hMap[yp * sw + x] - hMap[ym * sw + x];
                    float slope = (float) Math.sqrt(gx * gx + gy * gy) * 18.0f;
                    float contour = (float) Math.abs(Math.sin(h * 52.0));
                    float hatch = (slope > 0.25f && contour < 0.14f) ? Math.max(0.68f, 1.0f - Math.min(0.28f, slope * 0.24f)) : 1.0f;

                    buf.put((byte) Math.round(h * 255f));
                    buf.put((byte) Math.round(gMask * 255f));
                    buf.put((byte) Math.round(ao * 255f));
                    buf.put((byte) Math.round(hatch * 255f));
                }
            }
            buf.flip();
            glActiveTexture(GL_TEXTURE0);
            int tex = eraRegistry.trackTexture(glGenTextures());
            glBindTexture(GL_TEXTURE_2D, tex);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, sw, sh, 0, GL_RGBA, GL_UNSIGNED_BYTE, buf);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            return tex;
        } finally {
            MemoryUtil.memFree(buf);
        }
    }

    private static void chamferPass(float[] d, int w, int h) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                float v = d[i];
                if (x > 0) v = Math.min(v, d[i - 1] + 1.0f);
                if (y > 0) {
                    v = Math.min(v, d[i - w] + 1.0f);
                    if (x > 0) v = Math.min(v, d[i - w - 1] + 1.414f);
                    if (x + 1 < w) v = Math.min(v, d[i - w + 1] + 1.414f);
                }
                d[i] = v;
            }
        }
        for (int y = h - 1; y >= 0; y--) {
            for (int x = w - 1; x >= 0; x--) {
                int i = y * w + x;
                float v = d[i];
                if (x + 1 < w) v = Math.min(v, d[i + 1] + 1.0f);
                if (y + 1 < h) {
                    v = Math.min(v, d[i + w] + 1.0f);
                    if (x + 1 < w) v = Math.min(v, d[i + w + 1] + 1.414f);
                    if (x > 0) v = Math.min(v, d[i + w - 1] + 1.414f);
                }
                d[i] = v;
            }
        }
    }

    private int buildNormalTextureFromGrid(TerrainGrid grid, WarMapLayout.MapProfile profile) {
        int rows = grid.getRows(), cols = grid.getCols();
        ByteBuffer buf = MemoryUtil.memAlloc(cols * rows * 3);
        try {
            float strength = EraWorldBuilder.maxHeightFor(profile) * 0.36f;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    float hL = (float) grid.getHeight(r, Math.max(0, c - 1));
                    float hR = (float) grid.getHeight(r, Math.min(cols - 1, c + 1));
                    float hU = (float) grid.getHeight(Math.max(0, r - 1), c);
                    float hD = (float) grid.getHeight(Math.min(rows - 1, r + 1), c);
                    float nx = (hL - hR) * strength, ny = (hU - hD) * strength, nz = 1.0f;
                    float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                    buf.put((byte) Math.round(((nx / l) * 0.5f + 0.5f) * 255f));
                    buf.put((byte) Math.round(((ny / l) * 0.5f + 0.5f) * 255f));
                    buf.put((byte) Math.round(((nz / l) * 0.5f + 0.5f) * 255f));
                }
            }
            buf.flip();
            glActiveTexture(GL_TEXTURE0);
            int tex = eraRegistry.trackTexture(glGenTextures());
            glBindTexture(GL_TEXTURE_2D, tex);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGB8, cols, rows, 0, GL_RGB, GL_UNSIGNED_BYTE, buf);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            return tex;
        } finally {
            MemoryUtil.memFree(buf);
        }
    }

    private int buildRoughnessTextureFromGrid(TerrainGrid grid) {
        int rows = grid.getRows(), cols = grid.getCols();
        ByteBuffer buf = MemoryUtil.memAlloc(cols * rows);
        try {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    float rough = !grid.isLand(r, c) ? 0.16f : (float) (0.76 + Math.min(0.20, grid.getHeight(r, c) * 0.24));
                    buf.put((byte) Math.round(rough * 255f));
                }
            }
            buf.flip();
            glActiveTexture(GL_TEXTURE0);
            int tex = eraRegistry.trackTexture(glGenTextures());
            glBindTexture(GL_TEXTURE_2D, tex);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_R8, cols, rows, 0, GL_RED, GL_UNSIGNED_BYTE, buf);
            glPixelStorei(GL_UNPACK_ALIGNMENT, 4);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            return tex;
        } finally {
            MemoryUtil.memFree(buf);
        }
    }

    private int loadResourceTexture(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) return 0;
            BufferedImage img = ImageIO.read(is);
            if (img == null) return 0;
            int w = img.getWidth(), h = img.getHeight();
            ByteBuffer buf = MemoryUtil.memAlloc(w * h * 4);
            try {
                int[] row = new int[w];
                for (int y = 0; y < h; y++) {
                    img.getRGB(0, y, w, 1, row, 0, w);
                    for (int x = 0; x < w; x++) {
                        int argb = row[x];
                        buf.put((byte) ((argb >> 16) & 0xFF));
                        buf.put((byte) ((argb >> 8) & 0xFF));
                        buf.put((byte) (argb & 0xFF));
                        buf.put((byte) ((argb >> 24) & 0xFF));
                    }
                }
                buf.flip();
                glActiveTexture(GL_TEXTURE0);
                int tex = eraRegistry.trackTexture(glGenTextures());
                glBindTexture(GL_TEXTURE_2D, tex);
                glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, buf);
                glGenerateMipmap(GL_TEXTURE_2D);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
                glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
                return tex;
            } finally {
                MemoryUtil.memFree(buf);
            }
        } catch (Exception e) {
            return 0;
        }
    }

    /** Seamless 580x440 ocean skirt fading into atmospheric horizon haze (kills rectangular slab!). */
    private MeshGpu buildExtendedOceanGpu() {
        float hw = LivingWorldSceneBuilder.SKIRT_HALF_W;
        float hd = LivingWorldSceneBuilder.SKIRT_HALF_D;
        return uploadMesh(new EraWorldBuilder.MeshCpuData(
                new float[]{-hw, 0.08f, -hd, hw, 0.08f, -hd, hw, 0.08f, hd, -hw, 0.08f, hd},
                new float[]{0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0},
                new float[]{0, 0, 1, 0, 1, 1, 0, 1},
                new float[]{0.06f, 0.19f, 0.25f, 0.06f, 0.19f, 0.25f, 0.06f, 0.19f, 0.25f, 0.06f, 0.19f, 0.25f},
                new int[]{0, 2, 1, 0, 3, 2}
        ), globalRegistry);
    }

    private MeshGpu uploadMesh(EraWorldBuilder.MeshCpuData data, GpuResourceRegistry reg) {
        int vao = reg.trackVao(glGenVertexArrays());
        glBindVertexArray(vao);
        uploadAttrib(0, 3, data.pos(), reg);
        uploadAttrib(1, 3, data.nrm(), reg);
        uploadAttrib(2, 2, data.uv(), reg);
        uploadAttrib(3, 3, data.col(), reg);
        int ibo = reg.trackBuffer(glGenBuffers());
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, data.idx(), GL_STATIC_DRAW);
        glBindVertexArray(0);
        return new MeshGpu(vao, data.triangleCount() * 3);
    }

    private void uploadAttrib(int loc, int size, float[] data, GpuResourceRegistry reg) {
        int vbo = reg.trackBuffer(glGenBuffers());
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, data, GL_STATIC_DRAW);
        glEnableVertexAttribArray(loc);
        glVertexAttribPointer(loc, size, GL_FLOAT, false, 0, 0L);
    }

    private void checkContextResetOrThrow(String stage) {
        if (!arbRobustnessSupported) return;
        try {
            int status = org.lwjgl.opengl.ARBRobustness.glGetGraphicsResetStatusARB();
            if (status != GL_NO_ERROR) {
                throw new IllegalStateException("OpenGL graphics context lost at " + stage + " (status=0x"
                        + Integer.toHexString(status) + ")");
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Throwable ignored) {
            arbRobustnessSupported = false;
        }
    }

    private void drainGlErrors(String stage) {
        for (int i = 0; i < 8; i++) {
            int err = glGetError();
            if (err == GL_NO_ERROR) return;
            if (GL_DEBUG_LOGS || glErrorLogCount < MAX_GL_ERROR_LOGS) {
                glErrorLogCount++;
                System.err.println("[VATAN-GL] glGetError=0x" + Integer.toHexString(err) + " at " + stage);
            }
        }
    }

    private void startNvmlSamplerIfNvidia() {
        if (NVML_DISABLED || nvmlThread != null) return;
        boolean isNvidia = actualVendor.toUpperCase(Locale.ROOT).contains("NVIDIA")
                || actualRenderer.toUpperCase(Locale.ROOT).contains("NVIDIA");
        if (!isNvidia) return;
        nvmlRunning.set(true);
        // Poll NVML off the GL render thread so nvml.dll calls never stall or lock GL command submission.
        Thread t = new Thread(() -> {
            while (nvmlRunning.get() && running.get()) {
                try {
                    // poll and isAvailable both initialize the native library. Check the
                    // owner's lifetime under the same monitor as shutdown, even after a GL timeout.
                    synchronized (NvmlTelemetryBridge.class) {
                        if (!running.get() || !nvmlRunning.get()) return;
                        cachedNvmlSample = NvmlTelemetryBridge.poll();
                        if (cachedNvmlSample == null && !NvmlTelemetryBridge.isAvailable()) return;
                    }
                    Thread.sleep(1000L);
                } catch (InterruptedException ie) {
                    return;
                } catch (Throwable ignored) {
                    return;
                }
            }
        }, "vatan-nvml-telemetry");
        t.setDaemon(true);
        nvmlThread = t;
        t.start();
    }

    private void stopNvmlSampler() {
        nvmlRunning.set(false);
        Thread t = nvmlThread;
        nvmlThread = null;
        if (t != null && t.isAlive()) {
            t.interrupt();
        }
    }

    private void updateGpuContextReport() {
        NvmlTelemetryBridge.NvmlSample nvml = cachedNvmlSample;
        GpuDiscoveryService.GpuSelectionPlan plan = selectionPlan;
        String reqName = plan == null ? "Auto" : plan.targetAdapter().name();
        String reqPref = plan == null ? "AUTO_DGPU" : plan.preference().name();
        String arUp = actualRenderer.toUpperCase(Locale.ROOT);
        boolean match = plan == null
                || arUp.contains(plan.targetAdapter().vendor().toUpperCase(Locale.ROOT))
                || (plan.targetAdapter().isDiscrete() && (arUp.contains("RTX") || arUp.contains("GTX") || arUp.contains("RX ")));
        String fallback = match ? (plan == null ? "" : plan.fallbackReason())
                : ("İstenen adaptör (" + reqName + ") yerine '" + actualRenderer + "' bağlandı. Optimus/sürücü tercihi kontrol edilebilir.");
        if (plan != null && !plan.manualPinLimitationNote().isBlank()) {
            fallback = fallback.isBlank() ? plan.manualPinLimitationNote() : fallback + " | " + plan.manualPinLimitationNote();
        }
        gpuReportRef.set(new ActiveGpuContextReport(
                name(), actualVendor, actualRenderer, "OpenGL " + actualGlVersion,
                nvml != null ? nvml.driverVersion() : actualGlVersion,
                reqName, reqPref, match, fallback,
                nvml != null ? nvml.gpuUtilPct() : -1,
                nvml != null ? nvml.vramUsedMb() : -1,
                nvml != null ? nvml.vramTotalMb() : -1,
                nvml != null ? nvml.powerWatts() : -1.0,
                "PE .vgpu export + GLFW 3.3 Core",
                nvml != null ? nvml.tempCelsius() : -1
        ));
    }

    private static int clampDim(int d) {
        return Math.max(320, Math.min(3840, d));
    }

    private static String safeStr(String s) {
        return s == null ? "Unknown" : s;
    }

    // ---------- Matrix helpers (zero heap alloc in hot loop) ----------
    private static float[] identity() {
        return new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    }

    private static void modelTransformInto(float[] m, float tx, float ty, float tz, float yawRad, float scale) {
        float c = (float) Math.cos(yawRad) * scale;
        float s = (float) Math.sin(yawRad) * scale;
        Arrays.fill(m, 0f);
        m[0] = c;  m[2] = -s;
        m[5] = scale;
        m[8] = s;  m[10] = c;
        m[12] = tx; m[13] = ty; m[14] = tz; m[15] = 1f;
    }

    private static void lookAtInto(float[] m, float[] eye, float[] center, float[] up) {
        float fx = center[0] - eye[0], fy = center[1] - eye[1], fz = center[2] - eye[2];
        float fl = (float) Math.sqrt(fx * fx + fy * fy + fz * fz);
        if (fl > 1e-6f) { fx /= fl; fy /= fl; fz /= fl; }
        float sx = fy * up[2] - fz * up[1];
        float sy = fz * up[0] - fx * up[2];
        float sz = fx * up[1] - fy * up[0];
        float sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl > 1e-6f) { sx /= sl; sy /= sl; sz /= sl; }
        float ux = sy * fz - sz * fy;
        float uy = sz * fx - sx * fz;
        float uz = sx * fy - sy * fx;
        m[0] = sx; m[1] = ux; m[2] = -fx; m[3] = 0;
        m[4] = sy; m[5] = uy; m[6] = -fy; m[7] = 0;
        m[8] = sz; m[9] = uz; m[10] = -fz; m[11] = 0;
        m[12] = -(sx * eye[0] + sy * eye[1] + sz * eye[2]);
        m[13] = -(ux * eye[0] + uy * eye[1] + uz * eye[2]);
        m[14] = (fx * eye[0] + fy * eye[1] + fz * eye[2]);
        m[15] = 1;
    }

    private static void perspectiveInto(float[] m, float fov, float aspect, float n, float f, float shiftY) {
        float t = (float) Math.tan(fov * 0.5f);
        Arrays.fill(m, 0f);
        m[0] = 1f / (aspect * t);
        m[5] = 1f / t;
        m[9] = shiftY;
        m[10] = -(f + n) / (f - n);
        m[11] = -1f;
        m[14] = -(2f * f * n) / (f - n);
    }

    private static void orthoInto(float[] m, float l, float r, float b, float t, float n, float f) {
        Arrays.fill(m, 0f);
        m[0] = 2f / (r - l);
        m[5] = 2f / (t - b);
        m[10] = -2f / (f - n);
        m[12] = -(r + l) / (r - l);
        m[13] = -(t + b) / (t - b);
        m[14] = -(f + n) / (f - n);
        m[15] = 1f;
    }

    private static void multiplyInto(float[] m, float[] a, float[] b) {
        for (int c = 0; c < 4; c++) {
            for (int r = 0; r < 4; r++) {
                float sum = 0;
                for (int k = 0; k < 4; k++) sum += a[k * 4 + r] * b[c * 4 + k];
                m[c * 4 + r] = sum;
            }
        }
    }

    /** Fast zero-allocation 4x4 column-major matrix inversion for true sky-ray unprojection. */
    private static void invertInto(float[] invOut, float[] m) {
        float a00 = m[0], a01 = m[1], a02 = m[2], a03 = m[3];
        float a10 = m[4], a11 = m[5], a12 = m[6], a13 = m[7];
        float a20 = m[8], a21 = m[9], a22 = m[10], a23 = m[11];
        float a30 = m[12], a31 = m[13], a32 = m[14], a33 = m[15];

        float b00 = a00 * a11 - a01 * a10;
        float b01 = a00 * a12 - a02 * a10;
        float b02 = a00 * a13 - a03 * a10;
        float b03 = a01 * a12 - a02 * a11;
        float b04 = a01 * a13 - a03 * a11;
        float b05 = a02 * a13 - a03 * a12;
        float b06 = a20 * a31 - a21 * a30;
        float b07 = a20 * a32 - a22 * a30;
        float b08 = a20 * a33 - a23 * a30;
        float b09 = a21 * a32 - a22 * a31;
        float b10 = a21 * a33 - a23 * a31;
        float b11 = a22 * a33 - a23 * a32;

        float det = b00 * b11 - b01 * b10 + b02 * b09 + b03 * b08 - b04 * b07 + b05 * b06;
        if (Math.abs(det) < 1e-10f) {
            Arrays.fill(invOut, 0f);
            invOut[0] = invOut[5] = invOut[10] = invOut[15] = 1f;
            return;
        }
        float invDet = 1.0f / det;
        invOut[0] = (a11 * b11 - a12 * b10 + a13 * b09) * invDet;
        invOut[1] = (a02 * b10 - a01 * b11 - a03 * b09) * invDet;
        invOut[2] = (a31 * b05 - a32 * b04 + a33 * b03) * invDet;
        invOut[3] = (a22 * b04 - a21 * b05 - a23 * b03) * invDet;
        invOut[4] = (a12 * b08 - a10 * b11 - a13 * b07) * invDet;
        invOut[5] = (a00 * b11 - a02 * b08 + a03 * b07) * invDet;
        invOut[6] = (a32 * b02 - a30 * b05 - a33 * b01) * invDet;
        invOut[7] = (a20 * b05 - a22 * b02 + a23 * b01) * invDet;
        invOut[8] = (a10 * b10 - a11 * b08 + a13 * b06) * invDet;
        invOut[9] = (a01 * b08 - a00 * b10 - a03 * b06) * invDet;
        invOut[10] = (a30 * b04 - a31 * b02 + a33 * b00) * invDet;
        invOut[11] = (a21 * b02 - a20 * b04 - a23 * b00) * invDet;
        invOut[12] = (a11 * b07 - a10 * b09 - a12 * b06) * invDet;
        invOut[13] = (a00 * b09 - a01 * b07 + a02 * b06) * invDet;
        invOut[14] = (a31 * b01 - a30 * b03 - a32 * b00) * invDet;
        invOut[15] = (a20 * b03 - a21 * b01 + a22 * b00) * invDet;
    }
}
