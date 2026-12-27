package com.vatan.profile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

/**
 * Enforces strict profile isolation for automated tests, CI, CLI probes,
 * screenshots, and benchmarks so real {@code %USERPROFILE%\.vatan} player data
 * is never read, written, or overwritten outside normal interactive play.
 */
public final class VatanProfileGuard {

    public static final String PROFILE_DIR_PROP = "vatan.profile.dir";
    public static final String PROFILE_DIR_ENV = "VATAN_PROFILE_DIR";
    public static final String REQUIRE_ISOLATED_PROP = "vatan.require.isolated.profile";
    public static final String REQUIRE_ISOLATED_ENV = "VATAN_REQUIRE_ISOLATED_PROFILE";

    private static final List<String> PROBE_ARGS = List.of(
            "--screenshot", "--screen-probe", "--perf-probe", "--perf-probe-v6",
            "--go-bench", "--soak-minutes", "--capture-meta", "--gpu-probe-out",
            "--post-screenshot", "--next-screenshot", "--auto-choice", "--gx-fx-mask",
            "--gy-input-probe", "--bench-keep-hud"
    );

    private VatanProfileGuard() {
    }

    public static Path resolveVatanDir() {
        Path dir = rawTargetVatanDir();
        if (isIsolationRequired()) {
            assertIsolated(dir);
        }
        return dir;
    }

    public static Path rawTargetVatanDir() {
        String prop = System.getProperty(PROFILE_DIR_PROP);
        if (prop != null && !prop.isBlank()) {
            return Paths.get(prop.trim()).toAbsolutePath().normalize();
        }
        String env = System.getenv(PROFILE_DIR_ENV);
        if (env != null && !env.isBlank()) {
            return Paths.get(env.trim()).toAbsolutePath().normalize();
        }
        String home = System.getProperty("user.home", ".");
        return Paths.get(home, com.vatan.core.GameVersion.isDemoBuild() ? ".vatan-demo" : ".vatan")
                .toAbsolutePath().normalize();
    }

    public static Path realOsVatanDir() {
        String osHome = System.getenv("USERPROFILE");
        if (osHome == null || osHome.isBlank()) {
            osHome = System.getenv("HOME");
        }
        if (osHome == null || osHome.isBlank()) {
            return null;
        }
        return Paths.get(osHome.trim(), ".vatan").toAbsolutePath().normalize();
    }

    public static boolean isIsolationRequired() {
        if (Boolean.parseBoolean(System.getProperty(REQUIRE_ISOLATED_PROP, "false"))) {
            return true;
        }
        return Boolean.parseBoolean(System.getenv(REQUIRE_ISOLATED_ENV));
    }

    /**
     * Resolves symlinks and Windows NTFS junctions by walking up to the longest existing
     * ancestor, calling {@code toRealPath()}, and re-appending non-existent trailing segments.
     */
    public static Path resolveCanonicalPath(Path raw) {
        Path norm = raw.toAbsolutePath().normalize();
        Path cur = norm;
        java.util.Deque<Path> suffix = new java.util.ArrayDeque<>();
        while (cur != null && !java.nio.file.Files.exists(cur, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
            Path fileName = cur.getFileName();
            if (fileName != null) {
                suffix.push(fileName);
            }
            cur = cur.getParent();
        }
        if (cur == null) {
            return norm;
        }
        Path resolved;
        try {
            resolved = cur.toRealPath();
        } catch (java.io.IOException e) {
            resolved = cur.toAbsolutePath().normalize();
        }
        while (!suffix.isEmpty()) {
            resolved = resolved.resolve(suffix.pop());
        }
        return resolved.toAbsolutePath().normalize();
    }

    public static boolean hasProbeCliArgs(List<String> rawArgs) {
        if (rawArgs == null || rawArgs.isEmpty()) {
            return false;
        }
        for (String arg : rawArgs) {
            if (arg == null) continue;
            String low = arg.trim().toLowerCase(Locale.ROOT);
            // Keep future QA surfaces isolated even before they have individual entries.
            if (low.startsWith("--gq1-") || low.startsWith("--gq2-")) return true;
            for (String flag : PROBE_ARGS) {
                if (low.equals(flag) || low.startsWith(flag + "=")) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void assertIsolated(Path targetDir) {
        Path rawTarget = targetDir == null ? rawTargetVatanDir() : targetDir.toAbsolutePath().normalize();
        Path canonTarget = resolveCanonicalPath(rawTarget);
        Path realVatan = realOsVatanDir();
        if (realVatan != null) {
            Path canonReal = resolveCanonicalPath(realVatan);
            Path canonDemo = resolveCanonicalPath(realVatan.resolveSibling(".vatan-demo"));
            if (canonTarget.startsWith(canonDemo) || canonTarget.startsWith(canonReal)
                    || rawTarget.equals(realVatan) || rawTarget.startsWith(realVatan)) {
                throw new IllegalStateException(
                        "Isolated profile required; refusing to access real user .vatan directory (canonical): " + canonTarget);
            }
        }
        // Also block default user.home/.vatan when OS home matches or no explicit override was set
        String explicitProp = System.getProperty(PROFILE_DIR_PROP);
        String explicitEnv = System.getenv(PROFILE_DIR_ENV);
        if ((explicitProp == null || explicitProp.isBlank()) && (explicitEnv == null || explicitEnv.isBlank())) {
            Path defaultHomeVatan = resolveCanonicalPath(Paths.get(System.getProperty("user.home", "."), ".vatan"));
            if (realVatan != null && defaultHomeVatan.equals(resolveCanonicalPath(realVatan))) {
                throw new IllegalStateException(
                        "Isolated profile required; default user.home/.vatan points to real OS profile: " + defaultHomeVatan);
            }
        }
    }

    public static void assertIsolatedNow() {
        assertIsolated(rawTargetVatanDir());
    }
}
