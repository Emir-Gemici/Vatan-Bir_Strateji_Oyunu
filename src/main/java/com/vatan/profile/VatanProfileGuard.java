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

    private static final List<String> PROBE_ARGS = List.of(
            "--screenshot", "--screen-probe", "--perf-probe", "--perf-probe-v6",
            "--go-bench", "--soak-minutes", "--capture-meta", "--gpu-probe-out",
            "--post-screenshot", "--next-screenshot", "--auto-choice", "--gx-fx-mask"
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
        return Paths.get(home, ".vatan").toAbsolutePath().normalize();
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
        return Boolean.parseBoolean(System.getProperty(REQUIRE_ISOLATED_PROP, "false"));
    }

    public static boolean hasProbeCliArgs(List<String> rawArgs) {
        if (rawArgs == null || rawArgs.isEmpty()) {
            return false;
        }
        for (String arg : rawArgs) {
            if (arg == null) continue;
            String low = arg.trim().toLowerCase(Locale.ROOT);
            for (String flag : PROBE_ARGS) {
                if (low.equals(flag) || low.startsWith(flag + "=")) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void assertIsolated(Path targetDir) {
        Path norm = targetDir == null ? rawTargetVatanDir() : targetDir.toAbsolutePath().normalize();
        Path realVatan = realOsVatanDir();
        if (realVatan != null && (norm.equals(realVatan) || norm.startsWith(realVatan))) {
            throw new IllegalStateException(
                    "Isolated profile required; refusing to access real user .vatan directory: " + norm);
        }
    }

    public static void assertIsolatedNow() {
        assertIsolated(rawTargetVatanDir());
    }
}
