package com.vatan.ui.fx;

import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.TerrainMeshBuilder;
import com.vatan.ui.model.WarMapLayout;
import javafx.animation.AnimationTimer;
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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

public class WarMap3DView extends StackPane {
    private static final double MAP_WIDTH = 980;
    private static final double MAP_DEPTH = 640;
    private static final double MAX_HEIGHT = 96;

    private final Group worldRoot = new Group();
    private final Group mapGroup = new Group();
    private final Group pinGroup = new Group();
    private final Group routeArcGroup = new Group();
    private final Group particleGroup = new Group();
    private final Group compassGroup = new Group();
    private final Pane labelOverlay = new Pane();

    private final PerspectiveCamera camera = new PerspectiveCamera(true);
    private final Translate camPivot = new Translate(0, 0, 0);
    private final Rotate camYaw = new Rotate(0, Rotate.Y_AXIS);
    private final Rotate camPitch = new Rotate(-44, Rotate.X_AXIS);
    private final Translate camDistance = new Translate(0, 0, -960);

    private final AmbientLight ambientLight = new AmbientLight();
    private final PointLight keyLight = new PointLight();
    private final PointLight crisisLight = new PointLight();

    private final SubScene subScene;
    private MeshView terrainView;
    private Box seaPlane;
    private TerrainGrid currentGrid;
    private WarMapLayout.MapProfile currentProfile = WarMapLayout.MapProfile.OTTOMAN_GRAND;
    private EraTheme currentTheme = EraTheme.OTTOMAN_GOLDEN;
    private String currentCapital = "Istanbul";
    private String activeFocusRegion;

    private final Map<String, RegionPin3D> pins = new LinkedHashMap<>();
    private final List<Particle3D> particles = new ArrayList<>();
    private final AnimationTimer animTimer;
    private double elapsedSec = 0;
    private boolean idleOrbit = true;
    private Consumer<String> onRegionClicked;

    private double lastMouseX;
    private double lastMouseY;
    private Timeline cameraFlight;

    public WarMap3DView() {
        setStyle("-fx-background-color: #100d0b;");
        labelOverlay.setPickOnBounds(false);
        labelOverlay.setMouseTransparent(true);

        camera.setNearClip(10);
        camera.setFarClip(4000);
        camera.setFieldOfView(42);
        camera.getTransforms().addAll(camPivot, camYaw, camPitch, camDistance);

        keyLight.setTranslateX(-320);
        keyLight.setTranslateY(-520);
        keyLight.setTranslateZ(-360);

        crisisLight.setTranslateX(260);
        crisisLight.setTranslateY(-240);
        crisisLight.setTranslateZ(180);

        worldRoot.getChildren().addAll(mapGroup, pinGroup, routeArcGroup, particleGroup, compassGroup,
                ambientLight, keyLight, crisisLight);

        subScene = new SubScene(worldRoot, 1100, 620, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.web("#0f0c0a"));
        subScene.setCamera(camera);
        subScene.widthProperty().bind(widthProperty());
        subScene.heightProperty().bind(heightProperty());

        buildWarTableFrame();
        buildCompassRose();
        buildParticles();
        rebuildTerrain(WarMapLayout.MapProfile.OTTOMAN_GRAND, EraTheme.OTTOMAN_GOLDEN);

        getChildren().addAll(subScene, labelOverlay);

        installCameraControls();

        animTimer = new AnimationTimer() {
            private long lastNs = 0;

            @Override
            public void handle(long now) {
                if (lastNs == 0) {
                    lastNs = now;
                    return;
                }
                double dt = Math.min(0.05, (now - lastNs) / 1_000_000_000.0);
                lastNs = now;
                elapsedSec += dt;
                updateAnimations(dt);
                updateFloatingLabels();
            }
        };
        animTimer.start();
    }

    public void setOnRegionClicked(Consumer<String> handler) {
        this.onRegionClicked = handler;
    }

    public void setIdleOrbit(boolean idleOrbit) {
        this.idleOrbit = idleOrbit;
    }

    public void dispose() {
        animTimer.stop();
        if (cameraFlight != null) {
            cameraFlight.stop();
        }
    }

    public void previewChapter(String chapterId, EraTheme theme) {
        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(chapterId);
        if (profile != currentProfile || theme != currentTheme) {
            rebuildTerrain(profile, theme);
        }
        currentCapital = WarMapLayout.capitalFor(chapterId);
        updateLighting(theme, 0.25);
        String target = WarMapLayout.capitalFor(chapterId);
        flyToRegion(target, -720, -40);
    }

    public void applySnapshot(HudSnapshot snapshot) {
        if (snapshot == null) {
            return;
        }
        if (snapshot.mapProfile() != currentProfile || snapshot.theme() != currentTheme) {
            rebuildTerrain(snapshot.mapProfile(), snapshot.theme());
        }
        currentCapital = WarMapLayout.capitalFor(snapshot.chapterId());
        updateLighting(snapshot.theme(), snapshot.crisisLevel());
        updatePins(snapshot.regions(), snapshot.focusRegion());
        rebuildCampaignArc(currentCapital, snapshot.focusRegion());
        if (snapshot.focusRegion() != null && !snapshot.focusRegion().equals(activeFocusRegion)) {
            activeFocusRegion = snapshot.focusRegion();
            flyToRegion(snapshot.focusRegion(), -760, -42);
        }
    }

    public void resetCamera() {
        if (cameraFlight != null) {
            cameraFlight.stop();
        }
        cameraFlight = new Timeline(new KeyFrame(Duration.millis(650),
                new KeyValue(camPivot.xProperty(), 0),
                new KeyValue(camPivot.yProperty(), 0),
                new KeyValue(camPivot.zProperty(), 0),
                new KeyValue(camYaw.angleProperty(), 0),
                new KeyValue(camPitch.angleProperty(), -44),
                new KeyValue(camDistance.zProperty(), -960)
        ));
        cameraFlight.play();
    }

    public void flyToRegion(String regionName, double targetDist, double targetPitch) {
        WarMapLayout.RegionCoord coord = WarMapLayout.coordFor(currentProfile, regionName);
        if (coord == null || currentGrid == null) {
            return;
        }
        double wx = coord.nx() * (MAP_WIDTH * 0.48);
        double wz = -coord.nz() * (MAP_DEPTH * 0.48); // Kuzey (+Z = üstte)
        double wy = -currentGrid.sampleHeightNormalized(coord.nx(), coord.nz()) * MAX_HEIGHT * 0.6;
        double yawHint = -coord.nx() * 14.0;

        if (cameraFlight != null) {
            cameraFlight.stop();
        }
        cameraFlight = new Timeline(new KeyFrame(Duration.millis(850),
                new KeyValue(camPivot.xProperty(), wx),
                new KeyValue(camPivot.yProperty(), wy),
                new KeyValue(camPivot.zProperty(), wz),
                new KeyValue(camYaw.angleProperty(), yawHint),
                new KeyValue(camPitch.angleProperty(), targetPitch),
                new KeyValue(camDistance.zProperty(), targetDist)
        ));
        cameraFlight.play();
    }

    private void rebuildTerrain(WarMapLayout.MapProfile profile, EraTheme theme) {
        currentProfile = profile;
        currentTheme = theme;
        mapGroup.getChildren().removeIf(n -> n == terrainView || n == seaPlane);

        currentGrid = TerrainMeshBuilder.buildHeightmap(profile, 72, 48);
        TriangleMesh mesh = TerrainMeshBuilder.toTriangleMesh(currentGrid, MAP_WIDTH, MAP_DEPTH, MAX_HEIGHT);
        WritableImage texture = TerrainMeshBuilder.buildReliefTexture(currentGrid, theme, 512, 340);

        PhongMaterial mat = new PhongMaterial();
        mat.setDiffuseMap(texture);
        mat.setSpecularColor(Color.web(theme.getAccentHex(), 0.25));
        mat.setSpecularPower(26);

        terrainView = new MeshView(mesh);
        terrainView.setMaterial(mat);
        terrainView.setDrawMode(DrawMode.FILL);
        terrainView.setCullFace(CullFace.NONE);

        // Yarı saydam 3D deniz düzlemi
        PhongMaterial seaMat = new PhongMaterial(Color.web(theme.getSeaHex(), profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? 0.0 : 0.62));
        seaMat.setSpecularColor(Color.web(theme.getHighlightHex(), 0.35));
        seaMat.setSpecularPower(48);
        seaPlane = new Box(MAP_WIDTH - 4, 4, MAP_DEPTH - 4);
        seaPlane.setMaterial(seaMat);
        seaPlane.setTranslateY(-2.0);
        seaPlane.setVisible(profile != WarMapLayout.MapProfile.HAKKARI_MOUNTAINS);

        mapGroup.getChildren().addAll(terrainView, seaPlane);
        if (subScene != null) {
            subScene.setFill(Color.web(theme.getBackgroundHex()));
        }
        updateLighting(theme, 0.2);
    }

    private void buildWarTableFrame() {
        PhongMaterial wood = new PhongMaterial(Color.web("#2b1e14"));
        wood.setSpecularColor(Color.web("#5c4028"));
        PhongMaterial brass = new PhongMaterial(Color.web("#c69c46"));
        brass.setSpecularColor(Color.web("#fff0b8"));
        brass.setSpecularPower(50);

        double thick = 34;
        double h = 42;
        Box north = new Box(MAP_WIDTH + thick * 2, h, thick);
        north.setTranslateZ(-(MAP_DEPTH * 0.5 + thick * 0.5));
        north.setTranslateY(14);
        north.setMaterial(wood);

        Box south = new Box(MAP_WIDTH + thick * 2, h, thick);
        south.setTranslateZ(MAP_DEPTH * 0.5 + thick * 0.5);
        south.setTranslateY(14);
        south.setMaterial(wood);

        Box west = new Box(thick, h, MAP_DEPTH);
        west.setTranslateX(-(MAP_WIDTH * 0.5 + thick * 0.5));
        west.setTranslateY(14);
        west.setMaterial(wood);

        Box east = new Box(thick, h, MAP_DEPTH);
        east.setTranslateX(MAP_WIDTH * 0.5 + thick * 0.5);
        east.setTranslateY(14);
        east.setMaterial(wood);

        // Pirinç köşe rozetleri
        double[] xs = {-MAP_WIDTH * 0.5 - thick * 0.5, MAP_WIDTH * 0.5 + thick * 0.5};
        double[] zs = {-MAP_DEPTH * 0.5 - thick * 0.5, MAP_DEPTH * 0.5 + thick * 0.5};
        for (double cx : xs) {
            for (double cz : zs) {
                Cylinder finial = new Cylinder(14, 52);
                finial.setMaterial(brass);
                finial.setTranslateX(cx);
                finial.setTranslateY(10);
                finial.setTranslateZ(cz);
                mapGroup.getChildren().add(finial);
            }
        }

        // Alt masa tablası
        Box tableBase = new Box(MAP_WIDTH + thick * 2 + 12, 16, MAP_DEPTH + thick * 2 + 12);
        tableBase.setMaterial(new PhongMaterial(Color.web("#17100b")));
        tableBase.setTranslateY(36);

        mapGroup.getChildren().addAll(north, south, west, east, tableBase);
    }

    private void buildCompassRose() {
        PhongMaterial brass = new PhongMaterial(Color.web("#d4a843"));
        brass.setSpecularColor(Color.web("#fff3c4"));
        Cylinder ring = new Cylinder(36, 4);
        ring.setMaterial(brass);
        Box nsNeedle = new Box(6, 6, 84);
        nsNeedle.setMaterial(new PhongMaterial(Color.web("#c83e37")));
        Box ewNeedle = new Box(84, 5, 6);
        ewNeedle.setMaterial(brass);
        Sphere center = new Sphere(8);
        center.setMaterial(new PhongMaterial(Color.web("#f7e3a1")));
        center.setTranslateY(-5);

        compassGroup.getChildren().addAll(ring, nsNeedle, ewNeedle, center);
        compassGroup.setTranslateX(-MAP_WIDTH * 0.41);
        compassGroup.setTranslateZ(-MAP_DEPTH * 0.38);
        compassGroup.setTranslateY(-22);
    }

    private void buildParticles() {
        Random rnd = new Random(1923L);
        for (int i = 0; i < 42; i++) {
            Sphere s = new Sphere(1.6 + rnd.nextDouble() * 1.8);
            s.setMaterial(new PhongMaterial(Color.web("#f3d98f", 0.65)));
            double x = (rnd.nextDouble() - 0.5) * MAP_WIDTH;
            double z = (rnd.nextDouble() - 0.5) * MAP_DEPTH;
            double y = -30 - rnd.nextDouble() * 180;
            s.setTranslateX(x);
            s.setTranslateY(y);
            s.setTranslateZ(z);
            particleGroup.getChildren().add(s);
            particles.add(new Particle3D(s, 8 + rnd.nextDouble() * 20, rnd.nextDouble() * Math.PI * 2));
        }
    }

    private void updateLighting(EraTheme theme, double crisisLevel) {
        double clampedCrisis = Math.max(0.0, Math.min(1.0, crisisLevel));
        ambientLight.setColor(Color.web(theme.getLightHex()).interpolate(Color.rgb(95, 85, 80), 0.55));
        keyLight.setColor(Color.web(theme.getLightHex()));
        crisisLight.setColor(Color.web("#ff3b30").interpolate(Color.web(theme.getAccentHex()), 1.0 - clampedCrisis));

        Color particleColor = switch (theme.getParticleKind()) {
            case GOLD_DUST -> Color.web("#f5d77f", 0.72);
            case EMBERS -> Color.web("#ff7a33", 0.85);
            case SNOW -> Color.web("#eaf6ff", 0.78);
        };
        for (Particle3D p : particles) {
            ((PhongMaterial) p.node.getMaterial()).setDiffuseColor(particleColor);
        }
    }

    private void updatePins(Map<String, HudSnapshot.RegionSnapshot> regions, String focusRegion) {
        pinGroup.getChildren().clear();
        labelOverlay.getChildren().clear();
        pins.clear();

        if (regions == null || currentGrid == null) {
            return;
        }
        for (Map.Entry<String, HudSnapshot.RegionSnapshot> e : regions.entrySet()) {
            String name = e.getKey();
            HudSnapshot.RegionSnapshot snap = e.getValue();
            WarMapLayout.RegionCoord coord = WarMapLayout.coordFor(currentProfile, name);
            if (coord == null) {
                continue;
            }
            double wx = coord.nx() * (MAP_WIDTH * 0.48);
            double wz = -coord.nz() * (MAP_DEPTH * 0.48);
            double terrainY = -currentGrid.sampleHeightNormalized(coord.nx(), coord.nz()) * MAX_HEIGHT;
            boolean focused = name.equalsIgnoreCase(focusRegion);

            Color statusColor = snap.ratio() >= 0.66
                    ? Color.web("#2ecc71")
                    : (snap.ratio() >= 0.34 ? Color.web("#f1c40f") : Color.web("#e74c3c"));
            if (focused) {
                statusColor = Color.web("#fff09c");
            }

            Group marker = new Group();
            double towerHeight = 14 + snap.ratio() * 28 + (coord.capital() ? 14 : 0);

            Cylinder baseRing = new Cylinder(focused ? 16 : 11, 3);
            baseRing.setMaterial(new PhongMaterial(statusColor));
            baseRing.setTranslateY(-1.5);

            Cylinder tower = new Cylinder(coord.capital() ? 6.5 : 4.5, towerHeight);
            PhongMaterial towerMat = new PhongMaterial(coord.capital() ? Color.web("#e0b958") : statusColor.darker());
            towerMat.setSpecularColor(Color.WHITE);
            tower.setMaterial(towerMat);
            tower.setTranslateY(-towerHeight * 0.5);

            // Kale burcu / taç başlık
            Box crown = new Box(coord.capital() ? 15 : 10, 4, coord.capital() ? 15 : 10);
            crown.setMaterial(towerMat);
            crown.setTranslateY(-towerHeight - 1);

            // Bayrak direği ve sancak flaması
            double poleH = coord.capital() ? 18 : 11;
            Cylinder flagPole = new Cylinder(0.9, poleH);
            flagPole.setMaterial(new PhongMaterial(Color.web("#f3e3b8")));
            flagPole.setTranslateY(-towerHeight - 3 - poleH * 0.5);

            Box pennant = new Box(coord.capital() ? 12 : 8, coord.capital() ? 6.5 : 4.5, 0.8);
            pennant.setMaterial(new PhongMaterial(coord.capital() ? Color.web("#c83e37") : statusColor));
            pennant.setTranslateX(coord.capital() ? 6.2 : 4.2);
            pennant.setTranslateY(-towerHeight - 3 - poleH + 3.2);

            Sphere beacon = new Sphere(focused ? 5.8 : (coord.capital() ? 4.4 : 3.2));
            beacon.setMaterial(new PhongMaterial(statusColor));
            beacon.setTranslateY(-towerHeight - 3 - poleH - 2.5);

            marker.getChildren().addAll(baseRing, tower, crown, flagPole, pennant, beacon);
            marker.setTranslateX(wx);
            marker.setTranslateY(terrainY);
            marker.setTranslateZ(wz);
            marker.setOnMouseClicked(ev -> {
                flyToRegion(name, -680, -40);
                if (onRegionClicked != null) {
                    onRegionClicked.accept(name);
                }
            });
            Tooltip.install(marker, new Tooltip(coord.displayName() + " (" + snap.value() + "/" + snap.max() + ")"));

            Label tag = new Label(coord.displayName() + " " + snap.value());
            tag.getStyleClass().add(focused ? "map-pin-label-focus" : "map-pin-label");
            tag.setMouseTransparent(true);

            pinGroup.getChildren().add(marker);
            labelOverlay.getChildren().add(tag);
            pins.put(name, new RegionPin3D(name, wx, terrainY - towerHeight - poleH - 18, wz, marker, baseRing, beacon, tag));
        }
    }

    private void rebuildCampaignArc(String fromRegion, String toRegion) {
        routeArcGroup.getChildren().clear();
        if (fromRegion == null || toRegion == null || fromRegion.equalsIgnoreCase(toRegion) || currentGrid == null) {
            return;
        }
        WarMapLayout.RegionCoord a = WarMapLayout.coordFor(currentProfile, fromRegion);
        WarMapLayout.RegionCoord b = WarMapLayout.coordFor(currentProfile, toRegion);
        if (a == null || b == null) {
            return;
        }
        double ax = a.nx() * (MAP_WIDTH * 0.48);
        double az = -a.nz() * (MAP_DEPTH * 0.48);
        double ay = -currentGrid.sampleHeightNormalized(a.nx(), a.nz()) * MAX_HEIGHT - 16;

        double bx = b.nx() * (MAP_WIDTH * 0.48);
        double bz = -b.nz() * (MAP_DEPTH * 0.48);
        double by = -currentGrid.sampleHeightNormalized(b.nx(), b.nz()) * MAX_HEIGHT - 16;

        int steps = 18;
        PhongMaterial arcMat = new PhongMaterial(Color.web(currentTheme.getHighlightHex()));
        arcMat.setSpecularColor(Color.WHITE);
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            double x = ax + (bx - ax) * t;
            double z = az + (bz - az) * t;
            double lift = Math.sin(t * Math.PI) * 95.0;
            double y = ay + (by - ay) * t - lift;

            Sphere dot = new Sphere(i % 3 == 0 ? 4.2 : 2.8);
            dot.setMaterial(arcMat);
            dot.setTranslateX(x);
            dot.setTranslateY(y);
            dot.setTranslateZ(z);
            routeArcGroup.getChildren().add(dot);
        }
    }

    private void updateAnimations(double dt) {
        if (idleOrbit && (cameraFlight == null || cameraFlight.getStatus() != Timeline.Status.RUNNING)) {
            camYaw.setAngle(camYaw.getAngle() + dt * 6.5);
        }
        compassGroup.setRotate(elapsedSec * 12.0);
        compassGroup.setRotationAxis(Rotate.Y_AXIS);

        double pulse = 1.0 + Math.sin(elapsedSec * 3.8) * 0.14;
        for (RegionPin3D pin : pins.values()) {
            if (pin.name.equalsIgnoreCase(activeFocusRegion)) {
                pin.ring.setScaleX(pulse);
                pin.ring.setScaleZ(pulse);
                pin.beacon.setScaleX(pulse);
                pin.beacon.setScaleY(pulse);
                pin.beacon.setScaleZ(pulse);
            }
        }

        boolean fallDown = currentTheme.getParticleKind() == EraTheme.ParticleKind.SNOW;
        for (Particle3D p : particles) {
            double y = p.node.getTranslateY() + (fallDown ? p.speed * dt : -p.speed * dt * 0.55);
            double x = p.node.getTranslateX() + Math.sin(elapsedSec * 0.8 + p.phase) * dt * 8.0;
            if (fallDown && y > -8) {
                y = -210;
            } else if (!fallDown && y < -220) {
                y = -18;
            }
            p.node.setTranslateY(y);
            p.node.setTranslateX(x);
        }
    }

    private void updateFloatingLabels() {
        for (RegionPin3D pin : pins.values()) {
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
            double x = localPt.getX();
            double y = localPt.getY();
            boolean inside = x > 16 && x < getWidth() - 16 && y > 10 && y < getHeight() - 10;
            pin.label.setVisible(inside);
            if (inside) {
                pin.label.setLayoutX(x - pin.label.getWidth() * 0.5);
                pin.label.setLayoutY(y - 10);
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
                double nextPitch = Math.max(-80, Math.min(-16, camPitch.getAngle() + dy * 0.25));
                camPitch.setAngle(nextPitch);
            } else if (ev.getButton() == MouseButton.SECONDARY || ev.getButton() == MouseButton.MIDDLE) {
                double rad = Math.toRadians(camYaw.getAngle());
                double scale = Math.abs(camDistance.getZ()) / 700.0;
                camPivot.setX(camPivot.getX() - (dx * Math.cos(rad) + dy * Math.sin(rad)) * scale * 0.8);
                camPivot.setZ(camPivot.getZ() - (-dx * Math.sin(rad) + dy * Math.cos(rad)) * scale * 0.8);
            }
        });
        subScene.addEventHandler(ScrollEvent.SCROLL, ev -> {
            double next = camDistance.getZ() + ev.getDeltaY() * 1.4;
            camDistance.setZ(Math.max(-1550, Math.min(-340, next)));
        });
        subScene.setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2 && ev.getButton() == MouseButton.PRIMARY) {
                resetCamera();
            }
        });
    }

    private record Particle3D(Sphere node, double speed, double phase) {
    }

    private static class RegionPin3D {
        final String name;
        final double wx;
        final double labelLocalY;
        final double wz;
        final Group marker;
        final Cylinder ring;
        final Sphere beacon;
        final Label label;

        RegionPin3D(String name, double wx, double topY, double wz, Group marker, Cylinder ring, Sphere beacon, Label label) {
            this.name = name;
            this.wx = wx;
            this.labelLocalY = topY - marker.getTranslateY();
            this.wz = wz;
            this.marker = marker;
            this.ring = ring;
            this.beacon = beacon;
            this.label = label;
        }
    }
}
