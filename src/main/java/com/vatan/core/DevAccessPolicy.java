package com.vatan.core;

/**
 * Central release-profile gate for developer, cheat ("Osman"), and automated probe flags.
 * Pure JDK class with zero JavaFX dependency so CLI, headless engine, and GUI share one rule.
 *
 * <p>When a release profile is active ({@code commercial-clean} build metadata,
 * {@code -Dvatan.release=true}, or {@code --release}), developer tools, cheat consoles,
 * and automated CLI probes are unconditionally blocked even if {@code --dev} is passed.</p>
 */
public final class DevAccessPolicy {
    public static final String RELEASE_PROPERTY = "vatan.release";
    private static volatile boolean cliReleaseArg = false;

    private DevAccessPolicy() {
    }

    public static void registerCliArgs(String[] args) {
        if (args == null) {
            return;
        }
        for (String arg : args) {
            if (arg == null) {
                continue;
            }
            String trimmed = arg.trim();
            if ("--release".equalsIgnoreCase(trimmed)
                    || "--release=true".equalsIgnoreCase(trimmed)) {
                cliReleaseArg = true;
            }
        }
    }

    public static void resetCliArgsForTest() {
        cliReleaseArg = false;
    }

    public static boolean isReleaseProfile() {
        return isReleaseProfile(
                MuzikKutusu.isCommercialCleanBuild() || GameVersion.isDemoBuild(),
                Boolean.parseBoolean(System.getProperty(RELEASE_PROPERTY, "false")),
                cliReleaseArg
        );
    }

    public static boolean isReleaseProfile(boolean commercialCleanBuild, boolean releaseProp, boolean releaseArg) {
        return commercialCleanBuild || releaseProp || releaseArg;
    }

    public static boolean isDevToolsAllowed() {
        return false;
    }

    public static boolean isDevToolsAllowed(boolean releaseProfile, boolean devArg) {
        return !releaseProfile && devArg;
    }

    public static boolean isDevToolsAllowed(boolean releaseProfile, boolean demoMode, boolean devArg) {
        return !releaseProfile && !demoMode && devArg;
    }

    public static boolean isCliCheatAllowed() {
        return isCliCheatAllowed(isReleaseProfile());
    }

    public static boolean isCliCheatAllowed(boolean releaseProfile) {
        return !releaseProfile;
    }

    public static boolean isDevProbeCliAllowed() {
        return isDevProbeCliAllowed(isReleaseProfile());
    }

    public static boolean isDevProbeCliAllowed(boolean releaseProfile) {
        return !releaseProfile;
    }

    public static boolean isDevProbeCliAllowed(boolean releaseProfile, boolean demoMode) {
        return !releaseProfile && !demoMode;
    }
}
