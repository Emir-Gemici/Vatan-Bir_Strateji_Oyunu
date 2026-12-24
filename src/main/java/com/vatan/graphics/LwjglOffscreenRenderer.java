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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
 * VATAN v6.0.0 üretim seviyesi LWJGL 3.3.4 / OpenGL 3.3 Core offscreen PBR motoru.
 *
 * <p>Özellikler: Cook-Torrance GGX PBR, ACES HDR tone mapping (+ Sinematik bloom),
 * 512–4096 PCF gölge haritası, DEM türevli normal/roughness haritaları, animasyonlu
 * Fresnel yansımalı su, üstel yükseklik/mesafe sisi, 4×4 Frustum-Culled LOD arazi,
 * GPU-instanced ormanlar (0–3.200 ağaç), GPU-driven parçacıklar, 4 dinamik kriz ışığı,
 * SHA-256 shader önbelleği ve çift tamponlu asenkron PBO → JavaFX {@link PixelBuffer} aktarımı.</p>
 */
public final class LwjglOffscreenRenderer implements MapRendererBackend {
    private static final int CHUNK_GRID = 4;
    private static final int MAX_POINT_LIGHTS = 4;
    private static final int MAX_SAMPLES = 360;

    private final ImageView outputView = new ImageView();
    private final GpuResourceRegistry globalRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry targetRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry shadowRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry eraRegistry = new GpuResourceRegistry();
    private final GpuResourceRegistry forestRegistry = new GpuResourceRegistry();
    private final ShaderProgramCache shaderCache = new ShaderProgramCache();
    private final FrustumCuller frustum = new FrustumCuller();

    // Reusable per-frame buffers (zero heap churn inside render loop)
    private final FloatBuffer vpBuf = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer lsBuf = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer idBuf = BufferUtils.createFloatBuffer(16);
    private final double[] sortedFrameBuf = new double[MAX_SAMPLES];
    private final float[] curCamEye = new float[3];
    private final float[] curCamTarget = new float[3];
    private final float[] curUpVec = new float[]{0f, 1f, 0f};
    private final float[] curLightPos = new float[3];
    private final float[] curLightTarget = new float[]{0f, 2f, 0f};
    private final float[] curProj = new float[16];
    private final float[] curView = new float[16];
    private final float[] curVp = new float[16];
    private final float[] curLightProj = new float[16];
    private final float[] curLightView = new float[16];
    private final float[] curLightSpace = new float[16];
    private float smoothPivotX = 0f, smoothPivotY = 0f, smoothPivotZ = 0f;
    private float smoothYawDeg = 0f, smoothPitchDeg = -44f, smoothDist = 76f;
    private boolean camSnapped = false;
    private boolean pboAlreadyFlipped = false;

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean initialized = new AtomicBoolean(false);
    private final AtomicBoolean disposed = new AtomicBoolean(false);
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private final AtomicBoolean uploadPending = new AtomicBoolean(false);
    private final Object pauseLock = new Object();

    private final AtomicReference<ActiveGpuContextReport> gpuReportRef = new AtomicReference<>(ActiveGpuContextReport.empty());
    private final AtomicReference<RenderStats> statsRef = new AtomicReference<>(RenderStats.empty("LWJGL-OpenGL3.3"));
    private final AtomicReference<PendingEra> pendingEraRef = new AtomicReference<>();
    private final AtomicReference<GraphicsSettings> settingsRef = new AtomicReference<>(GraphicsSettings.defaults());

    private volatile String initFailureReason = "";
    private volatile int viewW = 1280;
    private volatile int viewH = 720;
    private volatile float renderScale = 1.0f;
    private volatile int targetW = 1280;
    private volatile int targetH = 720;
    private volatile boolean resizeRequested = false;

    // Camera state (volatile snapshot read by GL thread)
    private volatile float camPivotX = 0f, camPivotY = 0f, camPivotZ = 0f;
    private volatile float camYawDeg = 0f, camPitchDeg = -44f, camDist = 76f;
    private volatile float[] lastVpMatrix = identity();
    private volatile float[] lastEye = new float[]{0f, 45f, 66f};

    // Atmosphere & lights
    private volatile double crisisLevel = 0.2;
    private volatile String seasonOverride = null;
    private volatile float timeOfDay = 0.35f;
    private volatile String activeChapterId = "ch1";
    private volatile EraTheme activeTheme = EraTheme.OTTOMAN_GOLDEN;
    private volatile WarMapLayout.MapProfile activeProfile = WarMapLayout.MapProfile.OTTOMAN_GRAND;
    private volatile Map<String, HudSnapshot.RegionSnapshot> regions = Map.of();
    private volatile String focusRegion = "";

    private Thread glThread;
    private long window;
    private int skyProg, shadowProg, shadowInstProg, pbrProg, pbrInstProg, waterProg, particleProg;
    private SkyLocs skyLocs;
    private int uShadowLs, uShadowModel, uShadowInstLs;
    private PbrLocs pbrLocs, pbrInstLocs;
    private WaterLocs waterLocs;
    private ParticleLocs particleLocs;
    private record SkyLocs(int top, int mid, int hor, int sunColor, int exposure) {}
    private record PbrLocs(int vp, int model, int lightSpace, int camPos, int sunDir, int sunColor,
                           int ambientSky, int ambientGround, int fogColor, int fogDensity, int fogHeightFalloff,
                           int exposure, int bloom, int shadowEnabled, int pointLightCount, int pointLightPos,
                           int pointLightCol, int useTex, int useNormalMap, int roughness, int metallic,
                           int albedoTex, int shadowMap, int normalMap, int roughMap, int time, int isInstanced) {}
    private record WaterLocs(int vp, int camPos, int sunDir, int sunColor, int deep, int shallow,
                             int fogColor, int fogDensity, int time, int exposure, int terrainMap) {}
    private record ParticleLocs(int vp, int camRight, int camUp, int time, int kind) {}
    private int shadowFbo, shadowTex, activeShadowSize = 0;
    private int colorFbo, colorTex, depthRbo;
    private int msaaFbo, msaaColorRbo, msaaDepthRbo, activeMsaaSamples = 0;
    private int maxHardwareSamples = 0;
    private int pboWidth = 0, pboHeight = 0;
    private int[] pboIds = new int[2];
    private int pboIndex = 0;
    private boolean pboPrimed = false;
    private record FrameTarget(PixelBuffer<IntBuffer> pb, IntBuffer fxBuf, IntBuffer glBuf, int w, int h) {}
    private final AtomicReference<FrameTarget> frameTargetRef = new AtomicReference<>();
    private final Object pixelCopyLock = new Object();

    private int terrainTex = 0, terrainNormalTex = 0, terrainRoughTex = 0;
    private int skyVao = 0, particleVao = 0;
    private MeshGpu archMesh, waterMesh;
    private InstancedForestGpu forestMesh;
    private List<TerrainChunkGpu> terrainChunks = new ArrayList<>();
    private String loadedRendererHint = "gl";

    private volatile boolean resetStatsFlag = false;
    private volatile long lastLoadTimeMs = 0L;
    private volatile String activeRegionSnapshotKey = "";
    private float[] pointLightsPos = new float[MAX_POINT_LIGHTS * 3];
    private float[] pointLightsCol = new float[MAX_POINT_LIGHTS * 3];
    private int activePointLightCount = 0;
    private volatile GpuDiscoveryService.GpuSelectionPlan selectionPlan;
    private String actualVendor = "Unknown", actualRenderer = "Unknown", actualGlVersion = "Unknown";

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
            boolean done = latch.await(6, TimeUnit.SECONDS);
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
        this.camPivotX = pivotX;
        this.camPivotY = pivotY;
        this.camPivotZ = pivotZ;
        this.camYawDeg = yawDeg;
        this.camPitchDeg = pitchDeg;
        this.camDist = distance;
    }

    @Override
    public void setRegionStates(Map<String, HudSnapshot.RegionSnapshot> regions, String focusRegion) {
        this.regions = regions == null ? Map.of() : new LinkedHashMap<>(regions);
        this.focusRegion = focusRegion == null ? "" : focusRegion;
        this.activeRegionSnapshotKey = "";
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
        if (paused.getAndSet(p) != p) {
            wakeGl();
        }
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
        float[] vp = lastVpMatrix;
        if (vp == null || vp.length < 16 || vW <= 0 || vH <= 0) return null;
        double cx = vp[0] * wx + vp[4] * wy + vp[8] * wz + vp[12];
        double cy = vp[1] * wx + vp[5] * wy + vp[9] * wz + vp[13];
        double cw = vp[3] * wx + vp[7] * wy + vp[11] * wz + vp[15];
        if (cw <= 0.1) return null;
        double ndcX = cx / cw;
        double ndcY = cy / cw;
        if (ndcX < -1.15 || ndcX > 1.15 || ndcY < -1.15 || ndcY > 1.15) return null;
        double sx = (ndcX * 0.5 + 0.5) * vW;
        double sy = (1.0 - (ndcY * 0.5 + 0.5)) * vH;
        return new double[]{sx, sy};
    }

    @Override
    public void dispose() {
        if (!disposed.compareAndSet(false, true)) return;
        running.set(false);
        wakeGl();
        Thread t = glThread;
        if (t != null && t.isAlive() && t != Thread.currentThread()) {
            try {
                t.join(2500);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
        Platform.runLater(() -> outputView.setImage(null));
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
            loadedRendererHint = actualRenderer;

            glEnable(GL_DEPTH_TEST);
            glEnable(GL_CULL_FACE);
            try { maxHardwareSamples = Math.max(0, glGetInteger(GL_MAX_SAMPLES)); } catch (Throwable ignored) { maxHardwareSamples = 0; }
            idBuf.clear(); idBuf.put(identity()).flip();

            // Shaders (cached via SHA-256)
            skyProg = shaderCache.getOrCompile("sky", SKY_VS, SKY_FS, loadedRendererHint, globalRegistry);
            shadowProg = shaderCache.getOrCompile("shadow", SHADOW_VS, SHADOW_FS, loadedRendererHint, globalRegistry);
            shadowInstProg = shaderCache.getOrCompile("shadow_inst", SHADOW_INST_VS, SHADOW_FS, loadedRendererHint, globalRegistry);
            pbrProg = shaderCache.getOrCompile("pbr", PBR_VS, PBR_FS, loadedRendererHint, globalRegistry);
            pbrInstProg = shaderCache.getOrCompile("pbr_inst", PBR_INST_VS, PBR_FS, loadedRendererHint, globalRegistry);
            waterProg = shaderCache.getOrCompile("water", WATER_VS, WATER_FS, loadedRendererHint, globalRegistry);
            particleProg = shaderCache.getOrCompile("particle", PARTICLE_VS, PARTICLE_FS, loadedRendererHint, globalRegistry);

            // Cache ALL uniform locations once (zero glGetUniformLocation calls in render loop!)
            skyLocs = new SkyLocs(
                    glGetUniformLocation(skyProg, "uTop"),
                    glGetUniformLocation(skyProg, "uMid"),
                    glGetUniformLocation(skyProg, "uHor"),
                    glGetUniformLocation(skyProg, "uSunColor"),
                    glGetUniformLocation(skyProg, "uExposure"));
            uShadowLs = glGetUniformLocation(shadowProg, "uLightSpace");
            uShadowModel = glGetUniformLocation(shadowProg, "uModel");
            uShadowInstLs = glGetUniformLocation(shadowInstProg, "uLightSpace");
            pbrLocs = cachePbrLocs(pbrProg);
            pbrInstLocs = cachePbrLocs(pbrInstProg);
            waterLocs = new WaterLocs(
                    glGetUniformLocation(waterProg, "uVP"),
                    glGetUniformLocation(waterProg, "uCamPos"),
                    glGetUniformLocation(waterProg, "uSunDir"),
                    glGetUniformLocation(waterProg, "uSunColor"),
                    glGetUniformLocation(waterProg, "uDeep"),
                    glGetUniformLocation(waterProg, "uShallow"),
                    glGetUniformLocation(waterProg, "uFogColor"),
                    glGetUniformLocation(waterProg, "uFogDensity"),
                    glGetUniformLocation(waterProg, "uTime"),
                    glGetUniformLocation(waterProg, "uExposure"),
                    glGetUniformLocation(waterProg, "uTerrainMap"));
            particleLocs = new ParticleLocs(
                    glGetUniformLocation(particleProg, "uVP"),
                    glGetUniformLocation(particleProg, "uCamRight"),
                    glGetUniformLocation(particleProg, "uCamUp"),
                    glGetUniformLocation(particleProg, "uTime"),
                    glGetUniformLocation(particleProg, "uKind"));

            skyVao = globalRegistry.trackVao(glGenVertexArrays());
            particleVao = globalRegistry.trackVao(glGenVertexArrays());
            waterMesh = buildWaterGpu();

            activeMsaaSamples = clampMsaa(settingsRef.get().antiAliasing());
            rebuildRenderTargets(targetW, targetH);
            ensureShadowTarget(Math.max(0, settingsRef.get().shadowResolution()));
            updateGpuContextReport();

            initialized.set(true);
            com.vatan.ui.fx.GamepadBridge.setGlfwActive(true);
            initLatch.countDown();

            double[] frameTimes = new double[MAX_SAMPLES];
            int sampleIdx = 0;
            int sampleCount = 0;
            long animStartNs = System.nanoTime();
            long windowStartNs = animStartNs;
            long framesInWindow = 0;
            long lastTelemetryNs = 0L;
            long lastFrameNs = animStartNs;
            long nextFrameDeadlineNs = animStartNs;
            PendingEra currentLoadedEra = null;
            GraphicsQuality lastForestQuality = null;
            double lastForestDensity = -1.0;

            while (running.get()) {
                // Poll GLFW gamepads strictly on the owning GL thread!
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

                long frameStartNs = System.nanoTime();
                double dtSec = Math.min(0.1, Math.max(0.0005, (frameStartNs - lastFrameNs) / 1_000_000_000.0));
                if (resetStatsFlag) {
                    resetStatsFlag = false;
                    sampleIdx = 0;
                    sampleCount = 0;
                    framesInWindow = 0;
                    windowStartNs = frameStartNs;
                    nextFrameDeadlineNs = frameStartNs;
                    camSnapped = false;
                }

                GraphicsSettings gs = settingsRef.get();
                int wantedMsaa = clampMsaa(gs.antiAliasing());
                if (resizeRequested || wantedMsaa != activeMsaaSamples) {
                    resizeRequested = false;
                    activeMsaaSamples = wantedMsaa;
                    rebuildRenderTargets(targetW, targetH);
                }
                ensureShadowTarget(gs.shadowResolution());

                PendingEra nextEra = pendingEraRef.getAndSet(null);
                if (nextEra != null) {
                    long load0 = System.nanoTime();
                    uploadEraResources(nextEra, gs);
                    currentLoadedEra = nextEra;
                    lastForestQuality = gs.quality();
                    lastForestDensity = gs.foliageDensity();
                    lastLoadTimeMs = Math.round((System.nanoTime() - load0) / 1_000_000.0);
                    camSnapped = false;
                } else if (currentLoadedEra != null
                        && (lastForestQuality != gs.quality() || Math.abs(lastForestDensity - gs.foliageDensity()) > 0.05)) {
                    rebuildForestOnly(currentLoadedEra, gs);
                    lastForestQuality = gs.quality();
                    lastForestDensity = gs.foliageDensity();
                }

                if ("REBUILD_FOREST".equals(activeRegionSnapshotKey)) {
                    activeRegionSnapshotKey = "";
                    if (currentLoadedEra != null) {
                        rebuildForestOnly(currentLoadedEra, gs);
                    }
                }

                updateCrisisPointLights();
                int drawCalls = 0;
                int tris = 0;
                int culledChunks = 0;

                // Smooth monotonic animation clock (never jumps on resetStats!)
                float timeSec = (frameStartNs - animStartNs) / 1_000_000_000.0f;
                EraWorldBuilder.EraLighting lit = EraWorldBuilder.lightingFor(
                        activeChapterId, activeTheme, crisisLevel, seasonOverride, timeOfDay);

                // Smooth exponential camera damping (snaps on era load/reset)
                if (!camSnapped) {
                    smoothPivotX = camPivotX; smoothPivotY = camPivotY; smoothPivotZ = camPivotZ;
                    smoothYawDeg = camYawDeg; smoothPitchDeg = camPitchDeg; smoothDist = camDist;
                    camSnapped = true;
                } else {
                    float alpha = (float) (1.0 - Math.exp(-dtSec * 16.0));
                    smoothPivotX += (camPivotX - smoothPivotX) * alpha;
                    smoothPivotY += (camPivotY - smoothPivotY) * alpha;
                    smoothPivotZ += (camPivotZ - smoothPivotZ) * alpha;
                    smoothYawDeg += (camYawDeg - smoothYawDeg) * alpha;
                    smoothPitchDeg += (camPitchDeg - smoothPitchDeg) * alpha;
                    smoothDist += (camDist - smoothDist) * alpha;
                }

                // Compute camera eye & VP matrix (zero heap alloc!)
                double yawRad = Math.toRadians(smoothYawDeg);
                double pitchRad = Math.toRadians(Math.max(-80f, Math.min(-12f, smoothPitchDeg)));
                float horiz = (float) (Math.cos(pitchRad) * smoothDist);
                curCamEye[0] = smoothPivotX + (float) (Math.sin(yawRad) * horiz);
                curCamEye[1] = Math.max(4.5f, smoothPivotY + (float) (Math.sin(-pitchRad) * smoothDist));
                curCamEye[2] = smoothPivotZ + (float) (Math.cos(yawRad) * horiz);
                curCamTarget[0] = smoothPivotX; curCamTarget[1] = smoothPivotY; curCamTarget[2] = smoothPivotZ;
                perspectiveInto(curProj, (float) Math.toRadians(42.0), (float) pboWidth / Math.max(1, pboHeight), 0.5f, 450.0f);
                lookAtInto(curView, curCamEye, curCamTarget, curUpVec);
                multiplyInto(curVp, curProj, curView);
                System.arraycopy(curVp, 0, lastVpMatrix, 0, 16);
                System.arraycopy(curCamEye, 0, lastEye, 0, 3);
                frustum.extractFromColumnMajorVp(curVp);

                curLightPos[0] = lit.sunDir()[0] * 108f;
                curLightPos[1] = lit.sunDir()[1] * 108f;
                curLightPos[2] = lit.sunDir()[2] * 108f;
                orthoInto(curLightProj, -82f, 82f, -66f, 66f, 15f, 220f);
                lookAtInto(curLightView, curLightPos, curLightTarget, curUpVec);
                multiplyInto(curLightSpace, curLightProj, curLightView);

                vpBuf.clear(); vpBuf.put(curVp).flip();
                lsBuf.clear(); lsBuf.put(curLightSpace).flip();

                // Camera basis right/up vectors for true billboard particles (from view matrix rows 0 & 1)
                float camRightX = curView[0], camRightY = curView[4], camRightZ = curView[8];
                float camUpX = curView[1], camUpY = curView[5], camUpZ = curView[9];

                // PASS 1: Shadow Map
                if (activeShadowSize > 0 && !terrainChunks.isEmpty()) {
                    glViewport(0, 0, activeShadowSize, activeShadowSize);
                    glBindFramebuffer(GL_FRAMEBUFFER, shadowFbo);
                    glClear(GL_DEPTH_BUFFER_BIT);
                    glCullFace(GL_FRONT);

                    glUseProgram(shadowProg);
                    glUniformMatrix4fv(uShadowLs, false, lsBuf);
                    glUniformMatrix4fv(uShadowModel, false, idBuf);
                    for (TerrainChunkGpu ch : terrainChunks) {
                        glBindVertexArray(ch.vao);
                        glDrawElements(GL_TRIANGLES, ch.lodCounts[1], GL_UNSIGNED_INT, ch.lodOffsets[1] * 4L);
                        drawCalls++;
                    }
                    if (archMesh != null) {
                        glBindVertexArray(archMesh.vao);
                        glDrawElements(GL_TRIANGLES, archMesh.indexCount, GL_UNSIGNED_INT, 0);
                        drawCalls++;
                    }
                    if (forestMesh != null && forestMesh.instanceCount > 0) {
                        glUseProgram(shadowInstProg);
                        glUniformMatrix4fv(uShadowInstLs, false, lsBuf);
                        glBindVertexArray(forestMesh.vao);
                        glDrawElementsInstanced(GL_TRIANGLES, forestMesh.indexCount, GL_UNSIGNED_INT, 0, forestMesh.instanceCount);
                        drawCalls++;
                    }
                    glCullFace(GL_BACK);
                }

                // PASS 2: Main Offscreen HDR + PBR + Fresnel Water + Soft Billboard Particles
                glBindFramebuffer(GL_FRAMEBUFFER, msaaFbo != 0 ? msaaFbo : colorFbo);
                glViewport(0, 0, pboWidth, pboHeight);
                glClearColor(lit.fogColor()[0], lit.fogColor()[1], lit.fogColor()[2], 1.0f);
                glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

                // Sky dome (with matching ACES tone-map & gamma)
                glDisable(GL_DEPTH_TEST);
                glUseProgram(skyProg);
                glUniform3f(skyLocs.top, lit.skyTop()[0], lit.skyTop()[1], lit.skyTop()[2]);
                glUniform3f(skyLocs.mid, lit.skyMid()[0], lit.skyMid()[1], lit.skyMid()[2]);
                glUniform3f(skyLocs.hor, lit.skyHorizon()[0], lit.skyHorizon()[1], lit.skyHorizon()[2]);
                glUniform3f(skyLocs.sunColor, lit.sunColor()[0], lit.sunColor()[1], lit.sunColor()[2]);
                glUniform1f(skyLocs.exposure, lit.exposure());
                glBindVertexArray(skyVao);
                glDrawArrays(GL_TRIANGLES, 0, 3);
                drawCalls++;
                glEnable(GL_DEPTH_TEST);

                // Terrain chunks with frustum culling & distance LOD
                if (!terrainChunks.isEmpty()) {
                    glUseProgram(pbrProg);
                    uploadCommonPbrUniforms(pbrLocs, vpBuf, idBuf, lsBuf, curCamEye, lit, gs, timeSec, 0);
                    glUniform1i(pbrLocs.useTex, terrainTex > 0 ? 1 : 0);
                    glUniform1i(pbrLocs.useNormalMap, terrainNormalTex > 0 ? 1 : 0);
                    glUniform1f(pbrLocs.roughness, 0.80f);
                    glUniform1f(pbrLocs.metallic, 0.04f);
                    glActiveTexture(GL_TEXTURE0);
                    glBindTexture(GL_TEXTURE_2D, terrainTex);
                    glUniform1i(pbrLocs.albedoTex, 0);
                    glActiveTexture(GL_TEXTURE1);
                    glBindTexture(GL_TEXTURE_2D, activeShadowSize > 0 ? shadowTex : 0);
                    glUniform1i(pbrLocs.shadowMap, 1);
                    glActiveTexture(GL_TEXTURE2);
                    glBindTexture(GL_TEXTURE_2D, terrainNormalTex);
                    glUniform1i(pbrLocs.normalMap, 2);
                    glActiveTexture(GL_TEXTURE3);
                    glBindTexture(GL_TEXTURE_2D, terrainRoughTex);
                    glUniform1i(pbrLocs.roughMap, 3);

                    for (TerrainChunkGpu ch : terrainChunks) {
                        if (!frustum.intersectsAabb(ch.minX, ch.minY, ch.minZ, ch.maxX, ch.maxY, ch.maxZ)) {
                            culledChunks++;
                            continue;
                        }
                        float dx = curCamEye[0] - ch.centerX, dz = curCamEye[2] - ch.centerZ;
                        float dist = (float) Math.sqrt(dx * dx + dz * dz);
                        int lod = "COARSE".equals(gs.terrainLod()) ? 2
                                : (dist < 82f ? 0 : (dist < 130f ? 1 : 2));
                        glBindVertexArray(ch.vao);
                        glDrawElements(GL_TRIANGLES, ch.lodCounts[lod], GL_UNSIGNED_INT, ch.lodOffsets[lod] * 4L);
                        tris += ch.lodCounts[lod] / 3;
                        drawCalls++;
                    }
                }

                // Era architecture & roads
                if (archMesh != null) {
                    glUseProgram(pbrProg);
                    uploadCommonPbrUniforms(pbrLocs, vpBuf, idBuf, lsBuf, curCamEye, lit, gs, timeSec, 0);
                    glUniform1i(pbrLocs.useTex, 0);
                    glUniform1i(pbrLocs.useNormalMap, 0);
                    glUniform1f(pbrLocs.roughness, 0.44f);
                    glUniform1f(pbrLocs.metallic, 0.24f);
                    glActiveTexture(GL_TEXTURE1);
                    glBindTexture(GL_TEXTURE_2D, activeShadowSize > 0 ? shadowTex : 0);
                    glUniform1i(pbrLocs.shadowMap, 1);
                    glBindVertexArray(archMesh.vao);
                    glDrawElements(GL_TRIANGLES, archMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += archMesh.indexCount / 3;
                    drawCalls++;
                }

                // GPU-instanced 3-tier organic forest (per-instance yaw, wind sway, tint & base AO)
                int activeTrees = 0;
                if (forestMesh != null && forestMesh.instanceCount > 0) {
                    glUseProgram(pbrInstProg);
                    uploadCommonPbrUniforms(pbrInstLocs, vpBuf, idBuf, lsBuf, curCamEye, lit, gs, timeSec, 1);
                    glUniform1i(pbrInstLocs.useTex, 0);
                    glUniform1i(pbrInstLocs.useNormalMap, 0);
                    glUniform1f(pbrInstLocs.roughness, 0.78f);
                    glUniform1f(pbrInstLocs.metallic, 0.0f);
                    glActiveTexture(GL_TEXTURE1);
                    glBindTexture(GL_TEXTURE_2D, activeShadowSize > 0 ? shadowTex : 0);
                    glUniform1i(pbrInstLocs.shadowMap, 1);
                    glBindVertexArray(forestMesh.vao);
                    glDrawElementsInstanced(GL_TRIANGLES, forestMesh.indexCount, GL_UNSIGNED_INT, 0, forestMesh.instanceCount);
                    activeTrees = forestMesh.instanceCount;
                    tris += (forestMesh.indexCount / 3) * activeTrees;
                    drawCalls++;
                }

                // Animated Fresnel water (separate alpha preserves destination alpha=1.0 for IntArgbPre!)
                if (waterMesh != null && !"OFF".equals(gs.reflectionQuality())) {
                    glEnable(GL_BLEND);
                    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA, GL_ZERO, GL_ONE);
                    glUseProgram(waterProg);
                    glUniformMatrix4fv(waterLocs.vp, false, vpBuf);
                    glUniform3f(waterLocs.camPos, curCamEye[0], curCamEye[1], curCamEye[2]);
                    glUniform3f(waterLocs.sunDir, lit.sunDir()[0], lit.sunDir()[1], lit.sunDir()[2]);
                    glUniform3f(waterLocs.sunColor, lit.sunColor()[0], lit.sunColor()[1], lit.sunColor()[2]);
                    glUniform3f(waterLocs.deep, lit.waterDeep()[0], lit.waterDeep()[1], lit.waterDeep()[2]);
                    glUniform3f(waterLocs.shallow, lit.waterShallow()[0], lit.waterShallow()[1], lit.waterShallow()[2]);
                    glUniform3f(waterLocs.fogColor, lit.fogColor()[0], lit.fogColor()[1], lit.fogColor()[2]);
                    glUniform1f(waterLocs.fogDensity, lit.fogDensity());
                    glUniform1f(waterLocs.time, timeSec);
                    glUniform1f(waterLocs.exposure, lit.exposure());
                    glActiveTexture(GL_TEXTURE0);
                    glBindTexture(GL_TEXTURE_2D, terrainTex);
                    glUniform1i(waterLocs.terrainMap, 0);
                    glBindVertexArray(waterMesh.vao);
                    glDrawElements(GL_TRIANGLES, waterMesh.indexCount, GL_UNSIGNED_INT, 0);
                    tris += waterMesh.indexCount / 3;
                    drawCalls++;
                    glDisable(GL_BLEND);
                }

                // Soft camera-aligned billboard GPU particles (preserves destination alpha=1.0!)
                int activeParticles = gs.effectiveParticleCount();
                if (activeParticles > 0) {
                    glEnable(GL_BLEND);
                    glBlendFuncSeparate(GL_SRC_ALPHA, GL_ONE, GL_ZERO, GL_ONE);
                    glDepthMask(false);
                    glUseProgram(particleProg);
                    glUniformMatrix4fv(particleLocs.vp, false, vpBuf);
                    glUniform3f(particleLocs.camRight, camRightX, camRightY, camRightZ);
                    glUniform3f(particleLocs.camUp, camUpX, camUpY, camUpZ);
                    glUniform1f(particleLocs.time, timeSec);
                    glUniform1i(particleLocs.kind, lit.particleKind());
                    glBindVertexArray(particleVao);
                    glDrawArraysInstanced(GL_TRIANGLES, 0, 6, activeParticles);
                    glDepthMask(true);
                    glDisable(GL_BLEND);
                    drawCalls++;
                }

                // Resolve MSAA -> colorFbo (hardware Y-flip for zero-cost upright PBO readback!)
                pboAlreadyFlipped = false;
                if (msaaFbo != 0) {
                    glBindFramebuffer(GL_READ_FRAMEBUFFER, msaaFbo);
                    glBindFramebuffer(GL_DRAW_FRAMEBUFFER, colorFbo);
                    glBlitFramebuffer(0, pboHeight, pboWidth, 0, 0, 0, pboWidth, pboHeight, GL_COLOR_BUFFER_BIT, GL_NEAREST);
                    pboAlreadyFlipped = true;
                }

                // Double-buffered async PBO readback -> JavaFX PixelBuffer (native memCopy)
                performAsyncPboReadback();

                long frameEndNs = System.nanoTime();
                double frameMs = (frameEndNs - lastFrameNs) / 1_000_000.0;
                lastFrameNs = frameEndNs;

                // Precision hybrid frame pacer (sleep bulk + spin final ~1.8 ms for rock-steady 60/144 FPS)
                int limit = gs.fpsLimit();
                if (limit > 0) {
                    long targetNs = 1_000_000_000L / limit;
                    nextFrameDeadlineNs += targetNs;
                    long nowNs = System.nanoTime();
                    if (nextFrameDeadlineNs < nowNs - targetNs) {
                        nextFrameDeadlineNs = nowNs;
                    }
                    long remNs = nextFrameDeadlineNs - nowNs;
                    if (remNs > 2_500_000L) {
                        long sleepNs = remNs - 2_000_000L;
                        try { Thread.sleep(sleepNs / 1_000_000L, (int) (sleepNs % 1_000_000L)); } catch (InterruptedException ignored) { }
                    }
                    while (System.nanoTime() < nextFrameDeadlineNs) {
                        Thread.onSpinWait();
                    }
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
                            + forestRegistry.activeResourceCount();
                    statsRef.set(new RenderStats(
                            name(), framesInWindow, fps, low1, avg, p95, p99, lastLoadTimeMs,
                            drawCalls, tris, culledChunks, activeTrees, activeParticles,
                            shaderCache.getCacheHits(), activeHandles
                    ));
                    updateGpuContextReport();
                }
            }
        } catch (Throwable t) {
            initFailureReason = t.getClass().getSimpleName() + ": " + t.getMessage();
            t.printStackTrace(System.err);
            initLatch.countDown();
        } finally {
            com.vatan.ui.fx.GamepadBridge.setGlfwActive(false);
            try {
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
                glGetUniformLocation(prog, "uTime"),
                glGetUniformLocation(prog, "uIsInstanced"));
    }

    private void uploadCommonPbrUniforms(PbrLocs loc, FloatBuffer vpBuf, FloatBuffer modelBuf, FloatBuffer lsBuf,
                                         float[] eye, EraWorldBuilder.EraLighting lit, GraphicsSettings gs,
                                         float timeSec, int isInstanced) {
        glUniformMatrix4fv(loc.vp, false, vpBuf);
        glUniformMatrix4fv(loc.model, false, modelBuf);
        glUniformMatrix4fv(loc.lightSpace, false, lsBuf);
        glUniform3f(loc.camPos, eye[0], eye[1], eye[2]);
        glUniform3f(loc.sunDir, lit.sunDir()[0], lit.sunDir()[1], lit.sunDir()[2]);
        glUniform3f(loc.sunColor, lit.sunColor()[0], lit.sunColor()[1], lit.sunColor()[2]);
        glUniform3f(loc.ambientSky, lit.ambientSky()[0], lit.ambientSky()[1], lit.ambientSky()[2]);
        glUniform3f(loc.ambientGround, lit.ambientGround()[0], lit.ambientGround()[1], lit.ambientGround()[2]);
        glUniform3f(loc.fogColor, lit.fogColor()[0], lit.fogColor()[1], lit.fogColor()[2]);
        glUniform1f(loc.fogDensity, lit.fogDensity());
        glUniform1f(loc.fogHeightFalloff, lit.fogHeightFalloff());
        glUniform1f(loc.exposure, lit.exposure());
        glUniform1i(loc.bloom, gs.quality().isBloomEnabled() ? 1 : 0);
        glUniform1i(loc.shadowEnabled, activeShadowSize > 0 ? 1 : 0);
        glUniform1f(loc.time, timeSec);
        glUniform1i(loc.isInstanced, isInstanced);
        glUniform1i(loc.pointLightCount, activePointLightCount);
        if (activePointLightCount > 0) {
            glUniform3fv(loc.pointLightPos, pointLightsPos);
            glUniform3fv(loc.pointLightCol, pointLightsCol);
        }
    }

    private void updateCrisisPointLights() {
        int count = 0;
        if (focusRegion != null && !focusRegion.isBlank()) {
            WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(activeProfile, focusRegion);
            if (rc != null) {
                pointLightsPos[0] = EraWorldBuilder.worldXFromNx(rc.nx());
                pointLightsPos[1] = 4.4f;
                pointLightsPos[2] = EraWorldBuilder.worldZFromNz(rc.nz());
                // Dengeli altın odak ışığı (minyatürleri patlatmaz)
                pointLightsCol[0] = 1.75f; pointLightsCol[1] = 1.32f; pointLightsCol[2] = 0.56f;
                count = 1;
            }
        }
        for (Map.Entry<String, HudSnapshot.RegionSnapshot> e : regions.entrySet()) {
            if (count >= MAX_POINT_LIGHTS) break;
            if (e.getKey().equalsIgnoreCase(focusRegion)) continue;
            if (e.getValue().value() <= 8 || "ch5".equals(activeChapterId)) {
                WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(activeProfile, e.getKey());
                if (rc == null) continue;
                pointLightsPos[count * 3] = EraWorldBuilder.worldXFromNx(rc.nx());
                pointLightsPos[count * 3 + 1] = 3.8f;
                pointLightsPos[count * 3 + 2] = EraWorldBuilder.worldZFromNz(rc.nz());
                if ("ch5".equals(activeChapterId)) {
                    pointLightsCol[count * 3] = 0.55f; pointLightsCol[count * 3 + 1] = 1.85f; pointLightsCol[count * 3 + 2] = 1.45f;
                } else {
                    pointLightsCol[count * 3] = 1.65f; pointLightsCol[count * 3 + 1] = 0.48f; pointLightsCol[count * 3 + 2] = 0.30f;
                }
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

    private void rebuildRenderTargets(int w, int h) {
        pboWidth = clampDim(w);
        pboHeight = clampDim(h);
        disposeRegistry(targetRegistry);
        colorFbo = 0; colorTex = 0; depthRbo = 0;
        msaaFbo = 0; msaaColorRbo = 0; msaaDepthRbo = 0;
        pboIds[0] = 0; pboIds[1] = 0;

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
            msaaColorRbo = targetRegistry.trackRenderbuffer(glGenRenderbuffers());
            glBindRenderbuffer(GL_RENDERBUFFER, msaaColorRbo);
            glRenderbufferStorageMultisample(GL_RENDERBUFFER, activeMsaaSamples, GL_RGBA8, pboWidth, pboHeight);

            msaaDepthRbo = targetRegistry.trackRenderbuffer(glGenRenderbuffers());
            glBindRenderbuffer(GL_RENDERBUFFER, msaaDepthRbo);
            glRenderbufferStorageMultisample(GL_RENDERBUFFER, activeMsaaSamples, GL_DEPTH_COMPONENT24, pboWidth, pboHeight);

            msaaFbo = targetRegistry.trackFramebuffer(glGenFramebuffers());
            glBindFramebuffer(GL_FRAMEBUFFER, msaaFbo);
            glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, msaaColorRbo);
            glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, msaaDepthRbo);
            if (glCheckFramebufferStatus(GL_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                glDeleteFramebuffers(msaaFbo);
                glDeleteRenderbuffers(msaaColorRbo);
                glDeleteRenderbuffers(msaaDepthRbo);
                msaaFbo = 0; msaaColorRbo = 0; msaaDepthRbo = 0;
            }
        }
        glBindFramebuffer(GL_FRAMEBUFFER, 0);

        long byteSize = (long) pboWidth * pboHeight * 4L;
        pboIds[0] = targetRegistry.trackBuffer(glGenBuffers());
        pboIds[1] = targetRegistry.trackBuffer(glGenBuffers());
        for (int pbo : pboIds) {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, pbo);
            glBufferData(GL_PIXEL_PACK_BUFFER, byteSize, GL_STREAM_READ);
        }
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        pboIndex = 0;
        pboPrimed = false;

        final IntBuffer fxBuf = BufferUtils.createIntBuffer(pboWidth * pboHeight);
        final IntBuffer glBuf = BufferUtils.createIntBuffer(pboWidth * pboHeight);
        final int rw = pboWidth, rh = pboHeight;
        frameTargetRef.set(null);
        Platform.runLater(() -> {
            if (disposed.get()) return;
            PixelBuffer<IntBuffer> pb = new PixelBuffer<>(rw, rh, fxBuf, PixelFormat.getIntArgbPreInstance());
            outputView.setImage(new WritableImage(pb));
            frameTargetRef.set(new FrameTarget(pb, fxBuf, glBuf, rw, rh));
        });
    }

    private void ensureShadowTarget(int size) {
        int resolved = (size <= 0) ? 0 : Math.min(4096, Math.max(512, size));
        if (resolved == activeShadowSize) return;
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
        glTexParameterfv(GL_TEXTURE_2D, GL_TEXTURE_BORDER_COLOR, new float[]{1f, 1f, 1f, 1f});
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

    private void performAsyncPboReadback() {
        glBindFramebuffer(GL_FRAMEBUFFER, colorFbo);
        int writeIdx = pboIndex;
        int readIdx = (pboIndex + 1) & 1;

        glBindBuffer(GL_PIXEL_PACK_BUFFER, pboIds[writeIdx]);
        glReadPixels(0, 0, pboWidth, pboHeight, GL_BGRA, GL_UNSIGNED_INT_8_8_8_8_REV, 0L);

        final FrameTarget ft = frameTargetRef.get();
        if (pboPrimed && ft != null && ft.w() == pboWidth && ft.h() == pboHeight && !uploadPending.get()) {
            glBindBuffer(GL_PIXEL_PACK_BUFFER, pboIds[readIdx]);
            ByteBuffer mapped = glMapBuffer(GL_PIXEL_PACK_BUFFER, GL_READ_ONLY);
            if (mapped != null) {
                int w = ft.w(), h = ft.h();
                int expected = w * h;
                boolean copied = false;
                try {
                    long srcAddr = MemoryUtil.memAddress(mapped);
                    long dstAddr = MemoryUtil.memAddress(ft.glBuf());
                    long byteLen = (long) expected * 4L;
                    synchronized (pixelCopyLock) {
                        if (pboAlreadyFlipped) {
                            // Single native memcpy when MSAA hardware blit already flipped Y!
                            MemoryUtil.memCopy(srcAddr, dstAddr, byteLen);
                        } else {
                            long rowBytes = (long) w * 4L;
                            for (int y = 0; y < h; y++) {
                                MemoryUtil.memCopy(srcAddr + (long) (h - 1 - y) * rowBytes, dstAddr + (long) y * rowBytes, rowBytes);
                            }
                        }
                        ft.glBuf().position(0).limit(expected);
                    }
                    copied = true;
                } finally {
                    glUnmapBuffer(GL_PIXEL_PACK_BUFFER);
                }
                if (copied && uploadPending.compareAndSet(false, true)) {
                    Platform.runLater(() -> {
                        try {
                            if (!disposed.get() && frameTargetRef.get() == ft) {
                                ft.pb().updateBuffer(b -> {
                                    synchronized (pixelCopyLock) {
                                        MemoryUtil.memCopy(MemoryUtil.memAddress(ft.glBuf()), MemoryUtil.memAddress(ft.fxBuf()), (long) expected * 4L);
                                        ft.fxBuf().position(0).limit(expected);
                                        ft.glBuf().position(0).limit(expected);
                                    }
                                    return null;
                                });
                            }
                        } finally {
                            uploadPending.set(false);
                        }
                    });
                }
            }
        }
        glBindBuffer(GL_PIXEL_PACK_BUFFER, 0);
        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        pboIndex = readIdx;
        pboPrimed = true;
    }

    private void uploadEraResources(PendingEra era, GraphicsSettings gs) {
        disposeRegistry(forestRegistry);
        disposeRegistry(eraRegistry);
        terrainTex = 0; terrainNormalTex = 0; terrainRoughTex = 0;
        archMesh = null; forestMesh = null;
        terrainChunks.clear();

        if (era.textureResource != null) {
            terrainTex = loadResourceTexture(era.textureResource);
        }
        if (era.grid != null) {
            terrainNormalTex = buildNormalTextureFromGrid(era.grid, era.profile);
            terrainRoughTex = buildRoughnessTextureFromGrid(era.grid);
            terrainChunks = buildChunkedTerrain(era.grid, era.profile);
        }
        EraWorldBuilder.MeshCpuData archCpu = EraWorldBuilder.buildArchitectureAndRoads(era.chapterId, era.profile, era.grid);
        archMesh = uploadMesh(archCpu, eraRegistry);
        rebuildForestOnly(era, gs);
    }

    private void rebuildForestOnly(PendingEra era, GraphicsSettings gs) {
        disposeRegistry(forestRegistry);
        forestMesh = null;
        int trees = gs.effectiveTreeCount();
        if (era.grid == null || trees <= 0) {
            return;
        }
        EraWorldBuilder.EraLighting lit = EraWorldBuilder.lightingFor(era.chapterId, era.theme, crisisLevel, seasonOverride, timeOfDay);
        EraWorldBuilder.MeshCpuData pine = EraWorldBuilder.buildPineTreeMesh(lit.treeBaseColor(), lit.treeTipColor());
        float[] instances = EraWorldBuilder.buildForestInstances(era.chapterId, era.profile, era.grid, trees);
        int placed = instances.length / 4;
        if (placed <= 0) {
            return;
        }
        int vao = forestRegistry.trackVao(glGenVertexArrays());
        glBindVertexArray(vao);
        uploadAttrib(0, 3, pine.pos(), forestRegistry);
        uploadAttrib(1, 3, pine.nrm(), forestRegistry);
        uploadAttrib(2, 2, pine.uv(), forestRegistry);
        uploadAttrib(3, 3, pine.col(), forestRegistry);
        int ibo = forestRegistry.trackBuffer(glGenBuffers());
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, BufferUtils.createIntBuffer(pine.idx().length).put(pine.idx()).flip(), GL_STATIC_DRAW);

        int instVbo = forestRegistry.trackBuffer(glGenBuffers());
        glBindBuffer(GL_ARRAY_BUFFER, instVbo);
        glBufferData(GL_ARRAY_BUFFER, BufferUtils.createFloatBuffer(instances.length).put(instances).flip(), GL_STATIC_DRAW);
        glEnableVertexAttribArray(4);
        glVertexAttribPointer(4, 4, GL_FLOAT, false, 16, 0L);
        glVertexAttribDivisor(4, 1);
        glBindVertexArray(0);
        forestMesh = new InstancedForestGpu(vao, pine.idx().length, placed);
    }

    private List<TerrainChunkGpu> buildChunkedTerrain(TerrainGrid grid, WarMapLayout.MapProfile profile) {
        int rows = grid.getRows(), cols = grid.getCols();
        float maxH = EraWorldBuilder.maxHeightFor(profile);
        float mapW = EraWorldBuilder.MAP_W, mapD = EraWorldBuilder.MAP_D;

        List<TerrainChunkGpu> out = new ArrayList<>(CHUNK_GRID * CHUNK_GRID);
        for (int cy = 0; cy < CHUNK_GRID; cy++) {
            int rStart = (cy * (rows - 1)) / CHUNK_GRID;
            int rEnd = ((cy + 1) * (rows - 1)) / CHUNK_GRID;
            for (int cx = 0; cx < CHUNK_GRID; cx++) {
                int cStart = (cx * (cols - 1)) / CHUNK_GRID;
                int cEnd = ((cx + 1) * (cols - 1)) / CHUNK_GRID;
                int cw = cEnd - cStart + 1;
                int ch = rEnd - rStart + 1;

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
                        // Central-difference normal directly from full grid for seamless chunk borders!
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

                // 3 LOD index buffers packed into 1 IBO
                int[] lod0 = buildChunkIndices(cw, ch, 1);
                int[] lod1 = buildChunkIndices(cw, ch, 2);
                int[] lod2 = buildChunkIndices(cw, ch, 4);
                int[] allIdx = new int[lod0.length + lod1.length + lod2.length];
                int[] counts = {lod0.length, lod1.length, lod2.length};
                int[] offsets = {0, lod0.length, lod0.length + lod1.length};
                System.arraycopy(lod0, 0, allIdx, offsets[0], lod0.length);
                System.arraycopy(lod1, 0, allIdx, offsets[1], lod1.length);
                System.arraycopy(lod2, 0, allIdx, offsets[2], lod2.length);

                int vao = eraRegistry.trackVao(glGenVertexArrays());
                glBindVertexArray(vao);
                uploadAttrib(0, 3, pos, eraRegistry);
                uploadAttrib(1, 3, nrm, eraRegistry);
                uploadAttrib(2, 2, uv, eraRegistry);
                uploadAttrib(3, 3, col, eraRegistry);
                int ibo = eraRegistry.trackBuffer(glGenBuffers());
                glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
                glBufferData(GL_ELEMENT_ARRAY_BUFFER, BufferUtils.createIntBuffer(allIdx.length).put(allIdx).flip(), GL_STATIC_DRAW);
                glBindVertexArray(0);
                out.add(new TerrainChunkGpu(vao, counts, offsets, minX, minY - 0.5f, minZ, maxX, maxY + 0.5f, maxZ,
                        (minX + maxX) * 0.5f, (minZ + maxZ) * 0.5f));
            }
        }
        return out;
    }

    private static int[] buildChunkIndices(int cw, int ch, int stride) {
        List<Integer> list = new ArrayList<>();
        for (int r = 0; r < ch - 1; r += stride) {
            int r2 = Math.min(ch - 1, r + stride);
            for (int c = 0; c < cw - 1; c += stride) {
                int c2 = Math.min(cw - 1, c + stride);
                int a = r * cw + c;
                int b = r * cw + c2;
                int d = r2 * cw + c;
                int e = r2 * cw + c2;
                list.add(a); list.add(d); list.add(b);
                list.add(b); list.add(d); list.add(e);
            }
        }
        int[] out = new int[list.size()];
        for (int i = 0; i < list.size(); i++) out[i] = list.get(i);
        return out;
    }

    private int buildNormalTextureFromGrid(TerrainGrid grid, WarMapLayout.MapProfile profile) {
        int rows = grid.getRows(), cols = grid.getCols();
        ByteBuffer buf = BufferUtils.createByteBuffer(cols * rows * 3);
        float strength = EraWorldBuilder.maxHeightFor(profile) * 0.42f;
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
    }

    private int buildRoughnessTextureFromGrid(TerrainGrid grid) {
        int rows = grid.getRows(), cols = grid.getCols();
        ByteBuffer buf = BufferUtils.createByteBuffer(cols * rows);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                float rough = !grid.isLand(r, c) ? 0.14f : (float) (0.72 + Math.min(0.24, grid.getHeight(r, c) * 0.28));
                buf.put((byte) Math.round(rough * 255f));
            }
        }
        buf.flip();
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
    }

    private int loadResourceTexture(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) return 0;
            BufferedImage img = ImageIO.read(is);
            if (img == null) return 0;
            int w = img.getWidth(), h = img.getHeight();
            ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = img.getRGB(x, y);
                    buf.put((byte) ((argb >> 16) & 0xFF));
                    buf.put((byte) ((argb >> 8) & 0xFF));
                    buf.put((byte) (argb & 0xFF));
                    buf.put((byte) ((argb >> 24) & 0xFF));
                }
            }
            buf.flip();
            int tex = eraRegistry.trackTexture(glGenTextures());
            glBindTexture(GL_TEXTURE_2D, tex);
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, w, h, 0, GL_RGBA, GL_UNSIGNED_BYTE, buf);
            glGenerateMipmap(GL_TEXTURE_2D);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
            return tex;
        } catch (Exception e) {
            return 0;
        }
    }

    private MeshGpu buildWaterGpu() {
        float hw = EraWorldBuilder.MAP_W * 0.50f, hd = EraWorldBuilder.MAP_D * 0.50f;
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
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, BufferUtils.createIntBuffer(data.idx().length).put(data.idx()).flip(), GL_STATIC_DRAW);
        glBindVertexArray(0);
        return new MeshGpu(vao, data.triangleCount() * 3);
    }

    private void uploadAttrib(int loc, int size, float[] data, GpuResourceRegistry reg) {
        int vbo = reg.trackBuffer(glGenBuffers());
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, BufferUtils.createFloatBuffer(data.length).put(data).flip(), GL_STATIC_DRAW);
        glEnableVertexAttribArray(loc);
        glVertexAttribPointer(loc, size, GL_FLOAT, false, 0, 0L);
    }

    private void updateGpuContextReport() {
        NvmlTelemetryBridge.NvmlSample nvml = null;
        if (actualVendor.toUpperCase(Locale.ROOT).contains("NVIDIA") || actualRenderer.toUpperCase(Locale.ROOT).contains("NVIDIA")) {
            nvml = NvmlTelemetryBridge.poll();
        }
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

    // ---------- Matrix helpers ----------
    private static float[] identity() { return new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1}; }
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
    private static void perspectiveInto(float[] m, float fov, float aspect, float n, float f) {
        float t = (float) Math.tan(fov * 0.5f);
        Arrays.fill(m, 0f);
        m[0] = 1f / (aspect * t);
        m[5] = 1f / t;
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

    // ---------- GLSL 3.30 Core Shaders ----------
    private static final String SKY_VS = """
            #version 330 core
            out vec2 vUv;
            void main() {
                vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                vUv = p;
                gl_Position = vec4(p * 2.0 - 1.0, 0.9999, 1.0);
            }
            """;
    private static final String SKY_FS = """
            #version 330 core
            in vec2 vUv;
            out vec4 FragColor;
            uniform vec3 uTop, uMid, uHor, uSunColor;
            uniform float uExposure;
            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }
            void main() {
                float h = clamp(vUv.y, 0.0, 1.0);
                vec3 col = mix(uHor, uMid, smoothstep(0.0, 0.45, h));
                col = mix(col, uTop, smoothstep(0.35, 1.0, h));
                float sunGlow = pow(max(0.0, 1.0 - distance(vUv, vec2(0.76, 0.62)) * 2.2), 4.0);
                col += uSunColor * sunGlow * 0.42;
                col = pow(aces(pow(max(col, 0.0001), vec3(2.2)) * uExposure), vec3(1.0 / 2.2));
                FragColor = vec4(col, 1.0);
            }
            """;
    private static final String SHADOW_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            uniform mat4 uLightSpace, uModel;
            void main() { gl_Position = uLightSpace * uModel * vec4(aPos, 1.0); }
            """;
    private static final String SHADOW_INST_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=4) in vec4 aInst;
            uniform mat4 uLightSpace;
            float hash12(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }
            void main() {
                float ang = hash12(aInst.xz) * 6.2831853;
                float c = cos(ang), s = sin(ang);
                vec3 rp = vec3(aPos.x * c - aPos.z * s, aPos.y, aPos.x * s + aPos.z * c);
                gl_Position = uLightSpace * vec4(rp * aInst.w + aInst.xyz, 1.0);
            }
            """;
    private static final String SHADOW_FS = "#version 330 core\nvoid main() {}\n";

    private static final String PBR_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            uniform mat4 uVP, uModel, uLightSpace;
            out vec3 vWorldPos, vNrm, vCol;
            out vec2 vUv;
            out vec4 vLightPos;
            out float vInstAo;
            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                vWorldPos = wp.xyz;
                vNrm = normalize(mat3(uModel) * aNrm);
                vUv = aUv; vCol = aCol; vInstAo = 1.0;
                vLightPos = uLightSpace * wp;
                gl_Position = uVP * wp;
            }
            """;
    private static final String PBR_INST_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=1) in vec3 aNrm;
            layout(location=2) in vec2 aUv;
            layout(location=3) in vec3 aCol;
            layout(location=4) in vec4 aInst;
            uniform mat4 uVP, uLightSpace;
            uniform float uTime;
            out vec3 vWorldPos, vNrm, vCol;
            out vec2 vUv;
            out vec4 vLightPos;
            out float vInstAo;
            float hash12(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }
            void main() {
                float h = hash12(aInst.xz);
                float ang = h * 6.2831853;
                float c = cos(ang), s = sin(ang);
                vec3 rp = vec3(aPos.x * c - aPos.z * s, aPos.y, aPos.x * s + aPos.z * c);
                vec3 rn = vec3(aNrm.x * c - aNrm.z * s, aNrm.y, aNrm.x * s + aNrm.z * c);
                float sway = sin(uTime * 1.15 + aInst.x * 0.37 + h * 6.28) * max(0.0, aPos.y - 0.28) * 0.035;
                rp.x += sway;
                vec3 wp = rp * aInst.w + aInst.xyz;
                vWorldPos = wp;
                vNrm = normalize(rn);
                vUv = aUv;
                float tint = 0.89 + h * 0.22;
                vCol = clamp(aCol * vec3(tint * 0.96, tint, tint * 0.92), 0.0, 1.0);
                vInstAo = mix(0.74, 1.0, clamp(aPos.y / 1.05, 0.0, 1.0));
                vLightPos = uLightSpace * vec4(wp, 1.0);
                gl_Position = uVP * vec4(wp, 1.0);
            }
            """;
    private static final String PBR_FS = """
            #version 330 core
            in vec3 vWorldPos, vNrm, vCol;
            in vec2 vUv;
            in vec4 vLightPos;
            in float vInstAo;
            out vec4 FragColor;

            uniform sampler2D uAlbedoTex, uNormalMap, uRoughMap;
            uniform sampler2DShadow uShadowMap;
            uniform int uUseTex, uUseNormalMap, uShadowEnabled, uBloom, uPointLightCount, uIsInstanced;
            uniform vec3 uCamPos, uSunDir, uSunColor, uAmbientSky, uAmbientGround, uFogColor;
            uniform float uRoughness, uMetallic, uFogDensity, uFogHeightFalloff, uExposure;
            uniform vec3 uPointLightPos[4];
            uniform vec3 uPointLightCol[4];

            float ign(vec2 p) {
                return fract(52.9829189 * fract(dot(p, vec2(0.06711056, 0.00583715))));
            }
            float hash21(vec2 p) {
                return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
            }
            float vnoise(vec2 p) {
                vec2 i = floor(p);
                vec2 f = fract(p);
                vec2 u = f * f * (3.0 - 2.0 * f);
                return mix(mix(hash21(i), hash21(i + vec2(1, 0)), u.x),
                           mix(hash21(i + vec2(0, 1)), hash21(i + vec2(1, 1)), u.x), u.y);
            }
            float computeShadow(vec4 lp, vec3 N, vec3 L) {
                if (uShadowEnabled == 0) return 1.0;
                vec3 proj = lp.xyz / lp.w * 0.5 + 0.5;
                if (proj.z > 1.0 || proj.x < 0.0 || proj.x > 1.0 || proj.y < 0.0 || proj.y > 1.0) return 1.0;
                vec2 texel = 1.0 / vec2(textureSize(uShadowMap, 0));
                float bias = max(0.0026 * (1.0 - max(dot(N, L), 0.0)), max(texel.x * 1.4, 0.00065));
                float angle = ign(gl_FragCoord.xy) * 6.2831853;
                float ca = cos(angle), sa = sin(angle);
                mat2 rot = mat2(ca, -sa, sa, ca);
                const vec2 poisson[12] = vec2[](
                    vec2(-0.326, -0.406), vec2(-0.840, -0.074), vec2(-0.696,  0.457),
                    vec2(-0.203,  0.621), vec2( 0.962, -0.195), vec2( 0.473, -0.480),
                    vec2( 0.519,  0.767), vec2( 0.185, -0.893), vec2( 0.507,  0.064),
                    vec2( 0.896,  0.412), vec2(-0.322, -0.933), vec2(-0.792, -0.598)
                );
                float sum = 0.0;
                float rad = 1.65;
                for (int i = 0; i < 12; i++) {
                    vec2 ofs = (rot * poisson[i]) * texel * rad;
                    sum += texture(uShadowMap, vec3(proj.xy + ofs, proj.z - bias));
                }
                return sum / 12.0;
            }
            float ggx(float NdH, float r) {
                float a = r * r; float a2 = a * a;
                float d = (NdH * NdH * (a2 - 1.0) + 1.0);
                return a2 / max(3.14159265 * d * d, 0.0001);
            }
            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }
            void main() {
                vec3 base = uUseTex == 1 ? texture(uAlbedoTex, vUv).rgb : vCol;
                float dist = length(uCamPos - vWorldPos);
                // Close-up micro-detail breaks texture repetition without shimmering far away
                if (uUseTex == 1) {
                    float detail = (vnoise(vWorldPos.xz * 1.15) * 0.65 + vnoise(vWorldPos.xz * 3.1) * 0.35) - 0.5;
                    float detailFade = 1.0 - smoothstep(18.0, 62.0, dist);
                    base = clamp(base * (1.0 + detail * 0.095 * detailFade), 0.0, 1.0);
                }
                base = pow(max(base, 0.0001), vec3(2.2)) * vInstAo;
                vec3 N = normalize(vNrm);
                if (uUseNormalMap == 1) {
                    vec3 mn = texture(uNormalMap, vUv).rgb * 2.0 - 1.0;
                    // Proper Z/Y axis mapping retaining normal-map B (height slope) component
                    vec3 mapped = normalize(vec3(mn.x, max(0.15, mn.z), mn.y));
                    float nrmWeight = mix(0.62, 0.24, smoothstep(65.0, 155.0, dist));
                    N = normalize(mix(N, mapped, nrmWeight));
                }
                float rough = uUseNormalMap == 1 ? mix(uRoughness, texture(uRoughMap, vUv).r, 0.65) : uRoughness;
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 L = normalize(uSunDir);
                vec3 H = normalize(V + L);

                float NdL = max(dot(N, L), 0.0);
                float NdV = max(dot(N, V), 0.001);
                float NdH = max(dot(N, H), 0.0);
                vec3 F0 = mix(vec3(0.04), base, uMetallic);
                vec3 F = F0 + (1.0 - F0) * pow(1.0 - max(dot(H, V), 0.0), 5.0);
                float D = ggx(NdH, max(0.08, rough));
                vec3 spec = (D * F) / max(4.0 * NdV * NdL, 0.05);
                vec3 diff = (1.0 - F) * (1.0 - uMetallic) * base / 3.14159265;
                float shadow = computeShadow(vLightPos, N, L);

                vec3 col = (diff + spec * 0.44) * uSunColor * NdL * (0.22 + 0.78 * shadow);
                float hemi = N.y * 0.5 + 0.5;
                col += base * mix(uAmbientGround, uAmbientSky, hemi) * 0.85;

                // Balanced dynamic crisis & tactical beacon point lights
                for (int i = 0; i < 4; i++) {
                    if (i >= uPointLightCount) break;
                    vec3 toL = uPointLightPos[i] - vWorldPos;
                    float dist2 = dot(toL, toL) + 5.5;
                    vec3 pl = normalize(toL);
                    float atten = 1.0 / (1.0 + 0.022 * dist2);
                    float pNdL = max(dot(N, pl), 0.14);
                    col += base * uPointLightCol[i] * pNdL * atten;
                }

                // Linear-space distance + height fog + perimeter horizon fade (no hard map edge!)
                vec3 fogLin = pow(max(uFogColor, 0.0001), vec3(2.2));
                float hFactor = exp(-max(0.0, vWorldPos.y) * uFogHeightFalloff);
                float fog = clamp(1.0 - exp(-dist * uFogDensity * (0.45 + 0.55 * hFactor)), 0.0, 0.84);
                float edgeCoord = max(abs(vWorldPos.x) / 140.0, abs(vWorldPos.z) / 88.0);
                float edgeFade = smoothstep(0.455, 0.505, edgeCoord);
                col = mix(col, fogLin, max(fog, edgeFade * 0.90));

                if (uBloom == 1) {
                    float lum = dot(col, vec3(0.2126, 0.7152, 0.0722));
                    if (lum > 0.78) col += (col - 0.78) * 0.30;
                }
                col = aces(col * uExposure);
                col = pow(col, vec3(1.0 / 2.2));
                FragColor = vec4(col, 1.0);
            }
            """;
    private static final String WATER_VS = """
            #version 330 core
            layout(location=0) in vec3 aPos;
            layout(location=2) in vec2 aUv;
            uniform mat4 uVP;
            out vec3 vWorldPos;
            out vec2 vUv;
            void main() {
                vWorldPos = aPos;
                vUv = aUv;
                gl_Position = uVP * vec4(aPos, 1.0);
            }
            """;
    private static final String WATER_FS = """
            #version 330 core
            in vec3 vWorldPos;
            in vec2 vUv;
            out vec4 FragColor;
            uniform sampler2D uTerrainMap;
            uniform vec3 uCamPos, uSunDir, uSunColor, uDeep, uShallow, uFogColor;
            uniform float uFogDensity, uTime, uExposure;
            vec3 aces(vec3 x) {
                return clamp((x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14), 0.0, 1.0);
            }
            void main() {
                float w1 = sin(vWorldPos.x * 0.38 + uTime * 1.10) * cos(vWorldPos.z * 0.34 + uTime * 0.80);
                float w2 = sin(vWorldPos.x * 0.82 - vWorldPos.z * 0.61 - uTime * 1.45);
                float w3 = cos(vWorldPos.x * 1.65 + vWorldPos.z * 1.25 + uTime * 1.95) * 0.35;
                vec3 N = normalize(vec3((w1 + w2 + w3) * 0.038, 1.0, (w1 - w2 + w3) * 0.038));
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 L = normalize(uSunDir);
                vec3 H = normalize(V + L);
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 4.2);
                float spec = pow(max(dot(N, H), 0.0), 112.0);
                vec3 tCol = texture(uTerrainMap, vUv).rgb;
                float landProx = tCol.r + tCol.g * 0.55;
                float coastal = smoothstep(0.08, 0.28, landProx);
                float foam = smoothstep(0.24, 0.34, landProx) * (0.45 + 0.55 * sin(uTime * 2.2 + vWorldPos.x * 1.8));
                vec3 deepLin = pow(max(uDeep, 0.0001), vec3(2.2));
                vec3 shLin = pow(max(uShallow, 0.0001), vec3(2.2));
                vec3 fogLin = pow(max(uFogColor, 0.0001), vec3(2.2));
                vec3 col = mix(deepLin, shLin, coastal * 0.50 + fresnel * 0.52);
                col = mix(col, vec3(0.76, 0.84, 0.88), foam * 0.22);
                col += pow(max(uSunColor, 0.0001), vec3(2.2)) * spec * 1.15;
                float dist = length(uCamPos - vWorldPos);
                float fog = clamp(1.0 - exp(-dist * uFogDensity), 0.0, 0.82);
                float edgeCoord = max(abs(vWorldPos.x) / 140.0, abs(vWorldPos.z) / 88.0);
                float edgeFade = smoothstep(0.455, 0.505, edgeCoord);
                col = mix(col, fogLin, max(fog, edgeFade * 0.90));
                col = pow(aces(col * uExposure), vec3(1.0 / 2.2));
                float alpha = mix(0.86, 0.96, fresnel * 0.65);
                FragColor = vec4(col, alpha);
            }
            """;
    private static final String PARTICLE_VS = """
            #version 330 core
            uniform mat4 uVP;
            uniform vec3 uCamRight, uCamUp;
            uniform float uTime;
            uniform int uKind;
            out float vAlpha;
            out vec2 vQuadUv;
            float hash(float n) { return fract(sin(n) * 43758.5453123); }
            void main() {
                float id = float(gl_InstanceID);
                float rx = hash(id * 12.9898) * 136.0 - 68.0;
                float rz = hash(id * 78.233) * 84.0 - 42.0;
                float speed = (uKind == 1 ? 2.6 : (uKind == 3 ? 4.8 : 1.7)) * (0.6 + hash(id * 45.164));
                float ry = mod(hash(id * 93.989) * 28.0 + (uKind == 1 ? uTime * speed : -uTime * speed), 28.0) + 1.4;
                float sway = sin(uTime * 0.85 + id) * (uKind == 3 ? 2.0 : 0.9);
                vec3 center = vec3(rx + sway, ry, rz + cos(uTime * 0.65 + id) * 0.7);
                vec2 quad[6] = vec2[](vec2(-1,-1), vec2(1,-1), vec2(1,1), vec2(-1,-1), vec2(1,1), vec2(-1,1));
                vec2 uv = quad[gl_VertexID];
                vQuadUv = uv;
                float sz = (uKind == 3) ? 0.145 : (uKind == 2 ? 0.16 : 0.125);
                sz *= (0.72 + hash(id * 19.31) * 0.56);
                vec3 worldPt = center + uCamRight * (uv.x * sz) + uCamUp * (uv.y * sz);
                float hFade = smoothstep(1.4, 4.0, ry) * (1.0 - smoothstep(24.0, 29.4, ry));
                vAlpha = (0.42 + 0.30 * sin(uTime * 1.9 + id * 1.7)) * hFade;
                gl_Position = uVP * vec4(worldPt, 1.0);
            }
            """;
    private static final String PARTICLE_FS = """
            #version 330 core
            in float vAlpha;
            in vec2 vQuadUv;
            uniform int uKind;
            out vec4 FragColor;
            void main() {
                float r2 = dot(vQuadUv, vQuadUv);
                if (r2 > 1.0) discard;
                float soft = exp(-r2 * (uKind == 1 ? 4.2 : 3.2)) * (1.0 - r2);
                vec3 col = uKind == 1 ? vec3(1.0, 0.54, 0.20)
                         : (uKind == 2 || uKind == 3 ? vec3(0.84, 0.92, 1.0) : vec3(0.98, 0.85, 0.48));
                float gain = uKind == 3 ? 0.38 : (uKind == 2 ? 0.46 : 0.55);
                FragColor = vec4(col, vAlpha * soft * gain);
            }
            """;
}
