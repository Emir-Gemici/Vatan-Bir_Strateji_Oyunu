package com.vatan.ui.fx;

import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.GraphicsQuality;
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
    private GraphicsQuality quality = GraphicsQuality.HIGH;
    private Consumer<String> onRegionClicked;
    private final List<RegionPin3D> orderedPins = new ArrayList<>();
    private final double[] labelBoxBuf = new double[48 * 4];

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

        worldRoot.getChildren().addAll(mapGroup, fleetGroup, pinGroup, routeArcGroup, particleGroup, compassGroup,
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
                    updateFloatingLabels();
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

    public void setGraphicsQuality(GraphicsQuality newQuality) {
        GraphicsQuality resolved = newQuality == null ? GraphicsQuality.HIGH : newQuality;
        if (this.quality == resolved) {
            return;
        }
        this.quality = resolved;
        applyQualityToSceneObjects();
        rebuildTerrain(currentChapterId, currentProfile, currentTheme);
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
    }

    public void applySeasonHint(String historicalDate) {
        if (historicalDate == null || historicalDate.isBlank()) {
            this.seasonOverride = null;
        } else {
            String low = WarMapLayout.normalize(historicalDate);
            if (low.contains("aralik") || low.contains("ocak") || low.contains("subat")
                    || low.contains("kasim") || low.contains("kis")) {
                this.seasonOverride = "WINTER";
            } else {
                this.seasonOverride = null;
            }
        }
        updateLighting(currentTheme, 0.25);
    }

    public void resetPerfStats() {
        renderedFrames = 0;
        frameDeltasMs.clear();
        perfWindowStartNs = System.nanoTime();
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
        int activeParticles = quality.getParticleCount();
        for (int i = 0; i < particles.size(); i++) {
            particles.get(i).node.setVisible(i < activeParticles);
        }
        particleGroup.setVisible(activeParticles > 0);
        fleetGroup.setVisible(quality.isShowFleet() && currentProfile == WarMapLayout.MapProfile.OTTOMAN_GRAND);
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
        pins.clear();
        orderedPins.clear();
        particles.clear();
        ships.clear();
        pinGroup.getChildren().clear();
        labelOverlay.getChildren().clear();
        routeArcGroup.getChildren().clear();
        fleetGroup.getChildren().clear();
        particleGroup.getChildren().clear();
        compassRing.getChildren().clear();
        compassGroup.getChildren().clear();
        mapGroup.getChildren().clear();
    }

    public void loadAtlasEra(String chapterId) {
        this.atlasMode = true;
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
        this.atlasMode = false;
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(chapterId);
        if (!chapterId.equalsIgnoreCase(currentChapterId) || profile != currentProfile || theme != currentTheme) {
            rebuildTerrain(chapterId, profile, theme);
        }
        currentCapital = WarMapLayout.primaryHqFor(chapterId);
        updateLighting(theme, 0.2);
        flyToRegion(currentCapital, -680, -44);
    }

    public void applySnapshot(HudSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        this.atlasMode = false;
        if (!snapshot.chapterId().equalsIgnoreCase(currentChapterId)
                || snapshot.mapProfile() != currentProfile
                || snapshot.theme() != currentTheme) {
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
            flyToRegion(snapshot.focusRegion(), snapshot.mapProfile() == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? -680 : -720, -44);
        }
    }

    public void resetCamera() {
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
                new KeyValue(camPitch.angleProperty(), -48, ease),
                new KeyValue(camDistance.zProperty(), -920, ease)
        ));
        cameraFlight.play();
    }

    public void playChapterIntroSwoop(String focusRegion) {
        idleOrbit = false;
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
        camPivot.setY(-22);
        camPivot.setZ(wz * 0.25 + 90);
        camYaw.setAngle(yawHint - 16);
        camPitch.setAngle(-60);
        camDistance.setZ(-1260);

        Interpolator ease = Interpolator.SPLINE(0.18, 0.08, 0.22, 1.0);
        cameraFlight = new Timeline(new KeyFrame(Duration.millis(1450),
                new KeyValue(camPivot.xProperty(), wx, ease),
                new KeyValue(camPivot.yProperty(), wy, ease),
                new KeyValue(camPivot.zProperty(), wz, ease),
                new KeyValue(camYaw.angleProperty(), yawHint, ease),
                new KeyValue(camPitch.angleProperty(), currentProfile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? -44 : -45, ease),
                new KeyValue(camDistance.zProperty(), currentProfile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? -680 : -720, ease)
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
            mat.setDiffuseMap(TerrainMeshBuilder.buildReliefTexture(currentGrid, theme, 512, 384));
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

        PhongMaterial seaMat = new PhongMaterial(Color.web(theme.getSeaHex(), profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? 0.0 : 0.42));
        seaMat.setSpecularColor(Color.web(theme.getHighlightHex(), 0.34));
        seaMat.setSpecularPower(50);
        seaPlane = new Box(MAP_WIDTH - 2, 3, MAP_DEPTH - 2);
        seaPlane.setMaterial(seaMat);
        seaPlane.setTranslateY(0.4);
        seaPlane.setVisible(profile != WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);

        mapGroup.getChildren().addAll(terrainView, seaPlane);
        applyQualityToSceneObjects();
        updateAtmosphereBackdrop(theme);
        updateLighting(theme, 0.2);
        lastTerrainBuildNs = System.nanoTime() - t0;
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
        PhongMaterial wood = new PhongMaterial(Color.web("#2a1c12"));
        wood.setSpecularColor(Color.web("#66472c"));
        PhongMaterial brass = new PhongMaterial(Color.web("#c9a049"));
        brass.setSpecularColor(Color.web("#fff2c2"));
        brass.setSpecularPower(55);

        double thick = 36;
        double h = 44;
        Box north = new Box(MAP_WIDTH + thick * 2, h, thick);
        north.setTranslateZ(MAP_DEPTH * 0.5 + thick * 0.5);
        north.setTranslateY(16);
        north.setMaterial(wood);

        Box south = new Box(MAP_WIDTH + thick * 2, h, thick);
        south.setTranslateZ(-(MAP_DEPTH * 0.5 + thick * 0.5));
        south.setTranslateY(16);
        south.setMaterial(wood);

        Box west = new Box(thick, h, MAP_DEPTH);
        west.setTranslateX(-(MAP_WIDTH * 0.5 + thick * 0.5));
        west.setTranslateY(16);
        west.setMaterial(wood);

        Box east = new Box(thick, h, MAP_DEPTH);
        east.setTranslateX(MAP_WIDTH * 0.5 + thick * 0.5);
        east.setTranslateY(16);
        east.setMaterial(wood);

        // İnce pirinç çerçeve çıtası
        Box trimN = new Box(MAP_WIDTH + 6, 4, 4);
        trimN.setTranslateZ(MAP_DEPTH * 0.5 + 1);
        trimN.setTranslateY(-6);
        trimN.setMaterial(brass);
        Box trimS = new Box(MAP_WIDTH + 6, 4, 4);
        trimS.setTranslateZ(-(MAP_DEPTH * 0.5 + 1));
        trimS.setTranslateY(-6);
        trimS.setMaterial(brass);

        double[] xs = {-MAP_WIDTH * 0.5 - thick * 0.5, MAP_WIDTH * 0.5 + thick * 0.5};
        double[] zs = {-MAP_DEPTH * 0.5 - thick * 0.5, MAP_DEPTH * 0.5 + thick * 0.5};
        for (double cx : xs) {
            for (double cz : zs) {
                Cylinder finial = new Cylinder(15, 56);
                finial.setMaterial(brass);
                finial.setTranslateX(cx);
                finial.setTranslateY(10);
                finial.setTranslateZ(cz);
                mapGroup.getChildren().add(finial);
            }
        }

        Box tableBase = new Box(MAP_WIDTH + thick * 2 + 16, 18, MAP_DEPTH + thick * 2 + 16);
        tableBase.setMaterial(new PhongMaterial(Color.web("#140d09")));
        tableBase.setTranslateY(39);

        mapGroup.getChildren().addAll(north, south, west, east, trimN, trimS, tableBase);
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
        ambientLight.setColor(Color.web(theme.getLightHex()).interpolate(Color.rgb(120, 112, 108), 0.62));
        keyLight.setColor(Color.web(theme.getLightHex()));
        crisisLight.setColor(Color.web("#ff3b30").interpolate(Color.web(theme.getAccentHex()), 1.0 - c * 0.78));

        Color particleColor = "WINTER".equals(seasonOverride)
                ? Color.web("#eaf6ff", 0.72)
                : switch (theme.getParticleKind()) {
                    case GOLD_DUST -> Color.web("#f5d77f", 0.55);
                    case EMBERS -> Color.web("#ff7a33", 0.68);
                    case SNOW -> Color.web("#eaf6ff", 0.72);
                };
        particleMaterial.setDiffuseColor(particleColor);
    }

    private void updatePins(Map<String, HudSnapshot.RegionSnapshot> regions, String focusRegion) {
        pinGroup.getChildren().clear();
        labelOverlay.getChildren().clear();
        pins.clear();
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
            double terrainY = -currentGrid.sampleHeightNormalized(coord.nx(), coord.nz()) * maxH;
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
                // Kubbeli Payitaht sarayı (yalnız İstanbul)
                PhongMaterial stone = pooledMaterial("capStone", Color.web("#e0cfb0"), Color.web("#5e4d3a"), 18);
                PhongMaterial gold = pooledMaterial("capGold", Color.web("#d9b154"), Color.WHITE, 55);
                Box hall = new Box(18, 15, 18);
                hall.setMaterial(stone);
                hall.setTranslateY(-9);
                Sphere dome = new Sphere(9.5);
                dome.setMaterial(gold);
                dome.setTranslateY(-18);
                Cylinder minL = new Cylinder(1.8, 30);
                minL.setMaterial(stone);
                minL.setTranslateX(-10);
                minL.setTranslateY(-15);
                Cylinder minR = new Cylinder(1.8, 30);
                minR.setMaterial(stone);
                minR.setTranslateX(10);
                minR.setTranslateY(-15);
                Cylinder pole = new Cylinder(0.9, 18);
                pole.setMaterial(gold);
                pole.setTranslateY(-34);
                Box flag = new Box(13, 7, 0.8);
                flag.setMaterial(pooledMaterial("capFlag", Color.web("#b5332d"), null, 0));
                flag.setTranslateX(6.5);
                flag.setTranslateY(-39);
                beacon = new Sphere(4.1);
                beacon.setMaterial(pooledMaterial("st:" + statusColor, statusColor, Color.WHITE, 40));
                beacon.setTranslateY(-44);
                marker.getChildren().addAll(hall, dome, minL, minR, pole, flag, beacon);
                topOffset = 58;
            } else if (isActiveHq) {
                // Sancak Konağı / Askerî Karargâh (kubbe ve minaresiz taş yapı + köşe burçları)
                PhongMaterial wallMat = pooledMaterial("hqWall", Color.web("#c4b69f"), Color.web("#504436"), 14);
                PhongMaterial roofMat = pooledMaterial("hqRoof", Color.web("#4c3224"), null, 0);
                PhongMaterial trimMat = pooledMaterial("hqBronze", Color.web("#b89146"), Color.WHITE, 40);
                Box hqBody = new Box(16, 11.5, 13.5);
                hqBody.setMaterial(wallMat);
                hqBody.setTranslateY(-5.75);
                Box roof = new Box(18, 2.8, 15.5);
                roof.setMaterial(roofMat);
                roof.setTranslateY(-12.6);
                Cylinder watchtower = new Cylinder(3.1, 20.5);
                watchtower.setMaterial(wallMat);
                watchtower.setTranslateX(-6.2);
                watchtower.setTranslateY(-10.2);
                Box watchCap = new Box(7.4, 2.6, 7.4);
                watchCap.setMaterial(roofMat);
                watchCap.setTranslateX(-6.2);
                watchCap.setTranslateY(-20.8);
                if (quality == GraphicsQuality.HIGH) {
                    Cylinder bastion = new Cylinder(2.5, 12);
                    bastion.setMaterial(wallMat);
                    bastion.setTranslateX(6.8);
                    bastion.setTranslateZ(4.5);
                    bastion.setTranslateY(-6);
                    marker.getChildren().add(bastion);
                }
                Cylinder pole = new Cylinder(0.85, 15);
                pole.setMaterial(trimMat);
                pole.setTranslateY(-21.5);
                Box flag = new Box(10.0, 5.0, 0.8);
                flag.setMaterial(pooledMaterial("hqFlag", Color.web("#a8322c"), null, 0));
                flag.setTranslateX(5.0);
                flag.setTranslateY(-26);
                beacon = new Sphere(3.8);
                beacon.setMaterial(pooledMaterial("st:" + statusColor, statusColor, Color.WHITE, 40));
                beacon.setTranslateY(-31);
                marker.getChildren().addAll(hqBody, roof, watchtower, watchCap, pole, flag, beacon);
                topOffset = 46;
            } else if ("ch5".equalsIgnoreCase(currentChapterId)) {
                // 1993–1995 Modern alpin üs bölgesi (beton korugan + helipad + muhabere direği — ortaçağ kulesi YOK)
                PhongMaterial concrete = pooledMaterial("ch5Concrete", Color.web("#5b665d"), Color.web("#2f3831"), 10);
                PhongMaterial roofMat = pooledMaterial("ch5Pad", Color.web("#3a443c"), null, 0);
                PhongMaterial mastMat = pooledMaterial("ch5Mast", Color.web("#b9c9be"), Color.WHITE, 30);
                Box bunker = new Box(14, 7.5, 11);
                bunker.setMaterial(concrete);
                bunker.setTranslateY(-3.75);
                Cylinder helipad = new Cylinder(6.2, 1.4);
                helipad.setMaterial(roofMat);
                helipad.setTranslateX(7.5);
                helipad.setTranslateY(-0.7);
                Cylinder mast = new Cylinder(0.7, 22);
                mast.setMaterial(mastMat);
                mast.setTranslateX(-3.5);
                mast.setTranslateY(-14);
                beacon = new Sphere(focused ? 4.0 : 2.8);
                beacon.setMaterial(pooledMaterial("st:" + statusColor, statusColor, Color.WHITE, 42));
                beacon.setTranslateX(-3.5);
                beacon.setTranslateY(-26);
                marker.getChildren().addAll(bunker, helipad, mast, beacon);
                topOffset = 34;
            } else {
                // Döneme özgü mimari: Ch1 taş kale • Ch2 telgraf konağı • Ch3 tabya • Ch4 bazalt kış kalesi
                boolean isCh2 = "ch2".equalsIgnoreCase(currentChapterId);
                boolean isCh3 = "ch3".equalsIgnoreCase(currentChapterId);
                boolean isCh4 = "ch4".equalsIgnoreCase(currentChapterId);
                double towerHeight = (isCh3 ? 9.5 : 11.5) + snap.ratio() * (isCh3 ? 11.0 : 17.5);
                String stoneKey = isCh4 ? "fortBasalt" : (isCh2 ? "fortYildiz" : (isCh3 ? "fortTabya" : "fortStone"));
                Color stoneCol = isCh4 ? Color.web("#4c5157") : (isCh2 ? Color.web("#c8b89d") : (isCh3 ? Color.web("#8a7968") : Color.web("#a99a82")));
                String roofKey = isCh4 ? "fortSnowCap" : (isCh2 ? "fortCopper" : "fortSlate");
                Color roofCol = isCh4 ? Color.web("#d9e3eb") : (isCh2 ? Color.web("#3b4d49") : Color.web("#3a322a"));
                PhongMaterial stoneMat = pooledMaterial(stoneKey, stoneCol, Color.web("#4c4034"), 14);
                PhongMaterial roofMat = pooledMaterial(roofKey, roofCol, null, 0);
                PhongMaterial bronzeMat = pooledMaterial("fortBronze", Color.web("#b9934c"), Color.WHITE, 42);
                Cylinder tower = new Cylinder(isCh3 ? 6.2 : 4.5, towerHeight);
                tower.setMaterial(stoneMat);
                tower.setTranslateY(-towerHeight * 0.5);
                Box crown = new Box(isCh3 ? 13.8 : 10.8, 3.2, isCh3 ? 13.8 : 10.8);
                crown.setMaterial(roofMat);
                crown.setTranslateY(-towerHeight - 1.1);
                if (quality == GraphicsQuality.HIGH) {
                    Box keep = new Box(isCh2 ? 10.2 : 7.8, isCh2 ? 7.2 : 5.5, isCh2 ? 8.0 : 7.8);
                    keep.setMaterial(stoneMat);
                    keep.setTranslateX(4.4);
                    keep.setTranslateY(isCh2 ? -3.6 : -2.75);
                    marker.getChildren().add(keep);
                }
                double poleH = isCh2 ? 15 : 12;
                Cylinder pole = new Cylinder(0.75, poleH);
                pole.setMaterial(bronzeMat);
                pole.setTranslateY(-towerHeight - 3 - poleH * 0.5);
                Box flag = new Box(9.0, 5.0, 0.8);
                flag.setMaterial(pooledMaterial("st:" + statusColor, statusColor, null, 0));
                flag.setTranslateX(4.5);
                flag.setTranslateY(-towerHeight - 3 - poleH + 2.4);
                beacon = new Sphere(focused ? 4.4 : 2.9);
                beacon.setMaterial(pooledMaterial("st:" + statusColor, statusColor, Color.WHITE, 42));
                beacon.setTranslateY(-towerHeight - 3 - poleH - 2.3);
                marker.getChildren().addAll(tower, crown, pole, flag, beacon);
                topOffset = towerHeight + poleH + 18;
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
            if (atlasMode && place != null) {
                String elevStr = String.format(Locale.forLanguageTag("tr-TR"), "%,d m", place.elevationMeters());
                labelText = roleBadge + coord.displayName() + " • " + elevStr;
                tip = place.displayName() + " — " + roleTitle + "\nGerçek Rakım: " + elevStr + "\n" + place.formattedCoords();
            } else {
                labelText = roleBadge + coord.displayName() + " • " + snap.value() + "/" + snap.max();
                tip = place != null
                        ? place.displayName() + " — " + roleTitle + "\nBölge Hakimiyeti: " + snap.value() + "/" + snap.max() + "\n" + place.formattedCoords()
                        : coord.displayName() + " — " + roleTitle + "\nBölge Hakimiyeti: " + snap.value() + "/" + snap.max();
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
    }

    private String roleBadgeFor(String chapterId, boolean isImperialCapital, boolean isActiveHq) {
        if (isImperialCapital) return "[PAYİTAHT] ";
        if (isActiveHq) {
            if ("ch1".equalsIgnoreCase(chapterId)) return "[SANCAK] ";
            if ("ch5".equalsIgnoreCase(chapterId)) return "[TUGAY] ";
            return "[KARARGÂH] ";
        }
        return "";
    }

    private String roleTitleFor(String chapterId, boolean isImperialCapital, boolean isActiveHq) {
        if (isImperialCapital) return "Osmanlı Payitahtı (Başkent)";
        if (isActiveHq) {
            if ("ch1".equalsIgnoreCase(chapterId)) return "Şehzade Sancağı (1541–1553)";
            if ("ch5".equalsIgnoreCase(chapterId)) return "Tugay Karargâhı";
            return "Askerî Karargâh";
        }
        return "Cephe / Sancak Kalesi";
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

        // Bannerlord tarzı 3D sefer alayı (zemin kaidesi, öncü birlik, altın sancak direği, dalgalanan bayrak)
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
        compassRing.setRotate(elapsedSec * 14.0);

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

        double pulse = 1.0 + Math.sin(elapsedSec * 3.8) * 0.15;
        if (flashTimer > 0) {
            flashTimer = Math.max(0, flashTimer - dt);
        }
        double siegePulse = 1.0 + Math.sin(elapsedSec * 5.2) * 0.24;
        for (RegionPin3D pin : pins.values()) {
            if (pin.siegeRing != null) {
                pin.siegeRing.setScaleX(siegePulse);
                pin.siegeRing.setScaleZ(siegePulse);
            }
            boolean isFlashed = flashTimer > 0 && pin.name.equalsIgnoreCase(flashedRegion);
            if (isFlashed) {
                double fScale = 1.35 + Math.sin(elapsedSec * 18.0) * 0.22;
                pin.ring.setScaleX(fScale);
                pin.ring.setScaleZ(fScale);
                pin.beacon.setScaleX(fScale);
                pin.beacon.setScaleY(fScale);
                pin.beacon.setScaleZ(fScale);
            } else if (pin.name.equalsIgnoreCase(activeFocusRegion)) {
                pin.ring.setScaleX(pulse);
                pin.ring.setScaleZ(pulse);
                pin.beacon.setScaleX(pulse);
                pin.beacon.setScaleY(pulse);
                pin.beacon.setScaleZ(pulse);
            } else {
                pin.ring.setScaleX(1.0);
                pin.ring.setScaleZ(1.0);
                pin.beacon.setScaleX(1.0);
                pin.beacon.setScaleY(1.0);
                pin.beacon.setScaleZ(1.0);
            }
        }

        if (particleGroup.isVisible()) {
            int limit = Math.min(particles.size(), quality.getParticleCount());
            boolean fallDown = "WINTER".equals(seasonOverride) || currentTheme.getParticleKind() == EraTheme.ParticleKind.SNOW;
            for (int i = 0; i < limit; i++) {
                Particle3D p = particles.get(i);
                double y = p.node.getTranslateY() + (fallDown ? p.speed * dt : -p.speed * dt * 0.5);
                double x = p.node.getTranslateX() + Math.sin(elapsedSec * 0.75 + p.phase) * dt * 7.0;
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
        for (int idx = 0; idx < orderedPins.size(); idx++) {
            RegionPin3D pin = orderedPins.get(idx);
            Point3D rootPt = pin.marker.localToScene(0, pin.labelLocalY, 0, true);
            if (rootPt == null) {
                pin.label.setVisible(false);
                continue;
            }
            Point2D localPt = labelOverlay.sceneToLocal(rootPt.getX(), rootPt.getY());
            if (localPt == null) {
                pin.label.setVisible(false);
                continue;
            }
            double w = pin.label.getWidth() > 10 ? pin.label.getWidth() : Math.max(72, pin.label.getText().length() * 6.3);
            double h = 20.0;
            double x = localPt.getX() - w * 0.5;
            double y = localPt.getY() - 10;
            boolean inside = localPt.getX() > 18 && localPt.getX() < getWidth() - 18
                    && localPt.getY() > 10 && localPt.getY() < getHeight() - 10;
            pin.label.setVisible(inside);
            if (inside) {
                for (int attempt = 0; attempt < 12; attempt++) {
                    boolean collides = false;
                    for (int j = 0; j < placedCount; j++) {
                        int off = j * 4;
                        double bx = labelBoxBuf[off];
                        double by = labelBoxBuf[off + 1];
                        double bw = labelBoxBuf[off + 2];
                        double bh = labelBoxBuf[off + 3];
                        if (x < bx + bw + 6 && x + w + 6 > bx && y < by + bh + 3 && y + h + 3 > by) {
                            collides = true;
                            double step = 22.0 * (1 + attempt / 2);
                            y = (attempt % 2 == 0) ? (localPt.getY() - 10 - step) : (localPt.getY() - 10 + step);
                            break;
                        }
                    }
                    if (!collides) break;
                }
                y = Math.max(12, Math.min(getHeight() - 28, y));
                x = Math.max(8, Math.min(getWidth() - w - 8, x));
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
        subScene.setOnMousePressed(ev -> {
            idleOrbit = false;
            if (cameraFlight != null) cameraFlight.stop();
            lastMouseX = ev.getSceneX();
            lastMouseY = ev.getSceneY();
        });
        subScene.setOnMouseDragged(ev -> {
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
        subScene.addEventHandler(ScrollEvent.SCROLL, ev -> {
            double next = camDistance.getZ() + ev.getDeltaY() * 1.4;
            camDistance.setZ(Math.max(-1600, Math.min(-320, next)));
        });
        subScene.setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2 && ev.getButton() == MouseButton.PRIMARY) {
                resetCamera();
            }
        });
    }

    private record Particle3D(Sphere node, double speed, double phase) {}
    private record Ship3D(Group node, double baseX, double baseZ, double phase) {}
    private record RegionPin3D(String name, double labelLocalY, Group marker, Cylinder ring, Cylinder siegeRing, Sphere beacon, Label label) {}
}
