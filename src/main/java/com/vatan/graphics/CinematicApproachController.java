package com.vatan.graphics;

import com.vatan.ui.model.TerrainGrid;
import com.vatan.ui.model.WarMapLayout;

import java.util.HashSet;
import java.util.Set;

/**
 * 6–9 second skippable cinematic first-approach spline for Amasya (FAZ 8).
 *
 * <p>Guides the player's eye across 3 spatial readability beats:
 * (1) Valley & Yeşilırmak river bend direction ->
 * (2) Arched stone bridge & terraced hillside houses ->
 * (3) Active decision landmark (riverfront depot & Harşena citadel).</p>
 *
 * <p>Plays at most once per eventId, snaps cleanly on skip without draining decision timers
 * or double-triggering events, and honors {@code reduceMotion}.</p>
 */
public final class CinematicApproachController {
    public static final float DEFAULT_DURATION_SEC = 7.2f;

    public record CameraPose(float pivotX, float pivotY, float pivotZ,
                             float yawDeg, float pitchDeg, float dist,
                             float blurStrength) {}

    private final Set<String> playedEventIds = new HashSet<>();
    private boolean active = false;
    private float elapsedSec = 0f;
    private float durationSec = DEFAULT_DURATION_SEC;
    private String activeEventId = "";
    private CameraPose startPose, midPose, targetPose;
    private Runnable onSkipCallback;

    public void setOnSkipCallback(Runnable cb) {
        this.onSkipCallback = cb;
    }

    public boolean isActive() {
        return active;
    }

    public String activeEventId() {
        return activeEventId;
    }

    public void resetHistory() {
        playedEventIds.clear();
        active = false;
        elapsedSec = 0f;
        activeEventId = "";
    }

    /**
     * Triggers the Amasya first-approach spline if this event has not played yet.
     *
     * @return true if animated approach started; false if skipped due to replay or reduceMotion
     */
    public boolean triggerIfFirst(String eventId, String regionName,
                                  WarMapLayout.MapProfile profile, TerrainGrid grid,
                                  boolean reduceMotion) {
        String key = (eventId == null || eventId.isBlank()) ? "amasya_default" : eventId.trim();
        if (playedEventIds.contains(key)) {
            return false;
        }
        playedEventIds.add(key);

        String targetReg = (regionName == null || regionName.isBlank()) ? "Amasya" : regionName;
        WarMapLayout.RegionCoord rc = WarMapLayout.coordFor(profile, targetReg);
        if (rc == null) {
            return false;
        }
        float tx = EraWorldBuilder.worldXFromNx(rc.nx());
        float tz = EraWorldBuilder.worldZFromNz(rc.nz());
        float ty = EraWorldBuilder.worldYAt(grid, profile, rc.nx(), rc.nz());

        // Safe close-up distance so terrain & modular houses remain sharp and legible
        this.targetPose = new CameraPose(tx, ty + 0.35f, tz + 0.25f, -14f, -29f, 24.5f, 0f);
        if (reduceMotion) {
            this.active = false;
            this.elapsedSec = durationSec;
            return false;
        }

        // Beat 1: wide valley & river bend orientation
        this.startPose = new CameraPose(tx - 6.8f, ty + 1.4f, tz + 5.5f, -44f, -42f, 54.0f, 0f);
        // Beat 2: arched stone bridge & terraced shoreline sweep
        this.midPose = new CameraPose(tx - 2.6f, ty + 0.6f, tz + 2.4f, -26f, -31f, 32.0f, 0.14f);
        this.activeEventId = key;
        this.elapsedSec = 0f;
        this.durationSec = DEFAULT_DURATION_SEC;
        this.active = true;
        return true;
    }

    /** Immediately snaps to final landmark pose without affecting timers or re-firing events. */
    public CameraPose skip() {
        if (!active) return targetPose;
        active = false;
        elapsedSec = durationSec;
        Runnable cb = onSkipCallback;
        if (cb != null) {
            cb.run();
        }
        return targetPose;
    }

    public CameraPose update(float dtSec) {
        if (!active || startPose == null || midPose == null || targetPose == null) {
            return null;
        }
        elapsedSec += Math.max(0f, Math.min(0.1f, dtSec));
        float t = Math.min(1f, elapsedSec / durationSec);
        if (t >= 1f) {
            active = false;
            return targetPose;
        }
        // Smooth cubic ease in-out over quadratic Bezier path
        float e = t < 0.5f ? 4f * t * t * t : 1f - (float) Math.pow(-2f * t + 2f, 3) * 0.5f;
        float px = qBez(startPose.pivotX, midPose.pivotX, targetPose.pivotX, e);
        float py = qBez(startPose.pivotY, midPose.pivotY, targetPose.pivotY, e);
        float pz = qBez(startPose.pivotZ, midPose.pivotZ, targetPose.pivotZ, e);
        float yaw = qBez(startPose.yawDeg, midPose.yawDeg, targetPose.yawDeg, e);
        float pitch = qBez(startPose.pitchDeg, midPose.pitchDeg, targetPose.pitchDeg, e);
        float dist = qBez(startPose.dist, midPose.dist, targetPose.dist, e);
        // Optional subtle cinematic motion blur ONLY mid-approach (0 during pan/reading!)
        float blur = (float) Math.sin(t * Math.PI) * 0.14f;
        return new CameraPose(px, py, pz, yaw, pitch, dist, blur);
    }

    public CameraPose targetPose() {
        return targetPose;
    }

    private static float qBez(float p0, float p1, float p2, float t) {
        float omt = 1f - t;
        return omt * omt * p0 + 2f * omt * t * p1 + t * t * p2;
    }
}
