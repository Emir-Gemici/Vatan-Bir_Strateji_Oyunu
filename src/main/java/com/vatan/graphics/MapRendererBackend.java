package com.vatan.graphics;

import com.vatan.gpu.ActiveGpuContextReport;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.GraphicsSettings;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;
import javafx.scene.image.ImageView;

import java.util.Map;

/**
 * Oyun mantığını ve JavaFX arayüzünü belirli bir 3B grafik API'sinden ayıran
 * bağımsız render motoru arayüzü (LWJGL OpenGL 3.3 Core veya JavaFX 3D fallback).
 */
public interface MapRendererBackend {
    String name();

    boolean initialize(int width, int height, GraphicsSettings settings);

    ImageView getOutputView();

    void resize(int width, int height);

    void loadEra(String chapterId, WarMapLayout.MapProfile profile, EraTheme theme, TerrainGrid grid, String textureResource);

    void setCamera(float pivotX, float pivotY, float pivotZ, float yawDeg, float pitchDeg, float distance);

    void setRegionStates(Map<String, HudSnapshot.RegionSnapshot> regions, String focusRegion);

    default void setAtlasMode(boolean atlasMode) {}

    void setAtmosphere(double crisisLevel, String seasonOverride, float timeOfDayNormalized);

    default void resetSessionState() {}

    void applySettings(GraphicsSettings settings);

    void setPaused(boolean paused);

    void resetStats();

    boolean isInitialized();

    String getInitFailureReason();

    ActiveGpuContextReport getGpuContextReport();

    RenderStats getRenderStats();

    /**
     * Mevcut kamera VP matrisiyle bir 3B dünya noktasını [0..w, 0..h] ekran koordinatına izdüşürür.
     * Görünmeyen / kamera arkasındaki noktalar için {@code null} döndürür.
     */
    double[] projectWorldPoint(double wx, double wy, double wz, double viewW, double viewH);

    void dispose();
}
