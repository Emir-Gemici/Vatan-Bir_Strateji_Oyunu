package com.vatan.audit;

import com.vatan.core.ChapterMetadataCatalog;
import com.vatan.profile.VatanProfileGuard;
import com.vatan.ui.UiI18n;
import com.vatan.ui.fx.VatanFxApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies GX mandatory profile isolation guard, EN delta/pulse localization,
 * and clean Turkish "Bölüm" titles without touching real %USERPROFILE%\.vatan.
 */
class ProfileIsolationGuardTest {

    @Test
    void rejectsRealUserVatanDirWhenIsolationRequired() {
        Path real = VatanProfileGuard.realOsVatanDir();
        if (real == null) {
            return;
        }
        assertThrows(IllegalStateException.class, () -> VatanProfileGuard.assertIsolated(real));
        assertThrows(IllegalStateException.class,
                () -> VatanProfileGuard.assertIsolated(real.resolve("saves")));
    }

    @Test
    void allowsExplicitIsolatedTempDirAndDetectsProbeFlags(@TempDir Path tempDir) {
        String prevReq = System.getProperty(VatanProfileGuard.REQUIRE_ISOLATED_PROP);
        String prevDir = System.getProperty(VatanProfileGuard.PROFILE_DIR_PROP);
        try {
            Path iso = tempDir.resolve("iso_vatan");
            System.setProperty(VatanProfileGuard.REQUIRE_ISOLATED_PROP, "true");
            System.setProperty(VatanProfileGuard.PROFILE_DIR_PROP, iso.toString());
            assertEquals(iso.toAbsolutePath().normalize(), VatanProfileGuard.resolveVatanDir());
            assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of("--screenshot=out.png")));
            assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of("--go-bench=bench.csv")));
            assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of("--gy-input-probe=in.txt")));
            assertTrue(VatanProfileGuard.hasProbeCliArgs(List.of("--bench-keep-hud")));
            assertFalse(VatanProfileGuard.hasProbeCliArgs(List.of("--lang=tr", "--gui")));
        } finally {
            if (prevReq == null) System.clearProperty(VatanProfileGuard.REQUIRE_ISOLATED_PROP);
            else System.setProperty(VatanProfileGuard.REQUIRE_ISOLATED_PROP, prevReq);
            if (prevDir == null) System.clearProperty(VatanProfileGuard.PROFILE_DIR_PROP);
            else System.setProperty(VatanProfileGuard.PROFILE_DIR_PROP, prevDir);
        }
    }

    @Test
    void resolvesCanonicalPathAcrossTempJunctionAndVerifiesPomIsolation(@TempDir Path tempDir) throws Exception {
        Path target = tempDir.resolve("real_target");
        java.nio.file.Files.createDirectories(target);
        Path link = tempDir.resolve("junction_link");
        if (java.io.File.separatorChar == '\\') {
            Process p = new ProcessBuilder("cmd.exe", "/d", "/c", "mklink", "/J", link.toString(), target.toString())
                    .redirectErrorStream(true).start();
            assertEquals(0, p.waitFor(), "Cannot create test junction");
        } else {
            java.nio.file.Files.createSymbolicLink(link, target.toAbsolutePath());
        }
        try {
            assertTrue(java.nio.file.Files.isSameFile(target, link));
            assertEquals(
                    VatanProfileGuard.resolveCanonicalPath(target.resolve("nested_missing")),
                    VatanProfileGuard.resolveCanonicalPath(link.resolve("nested_missing")),
                    "Canonical path must collapse directory link before comparing isolated dirs");
            assertEquals(target.toRealPath().resolve("nested_missing"),
                    VatanProfileGuard.resolveCanonicalPath(link.resolve("nested_missing")));
        } finally {
            java.nio.file.Files.deleteIfExists(link);
        }
        String pom = java.nio.file.Files.readString(Path.of("pom.xml"), java.nio.charset.StandardCharsets.UTF_8);
        assertTrue(pom.contains("<vatan.require.isolated.profile>true</vatan.require.isolated.profile>"),
                "pom.xml Surefire must propagate vatan.require.isolated.profile=true");
        assertTrue(pom.contains("<vatan.profile.dir>${project.build.directory}/isolated-test-home/.vatan</vatan.profile.dir>"),
                "pom.xml Surefire must isolate test profile directory under target/");
    }

    @Test
    void rejectsDefaultUserHomeWhenItPointsToRealProfile() {
        Path real = VatanProfileGuard.realOsVatanDir();
        if (real == null) return;
        String prevProp = System.getProperty(VatanProfileGuard.PROFILE_DIR_PROP);
        try {
            System.clearProperty(VatanProfileGuard.PROFILE_DIR_PROP);
            Path defaultHomeVatan = Path.of(System.getProperty("user.home", "."), ".vatan");
            if (VatanProfileGuard.resolveCanonicalPath(defaultHomeVatan)
                    .equals(VatanProfileGuard.resolveCanonicalPath(real))) {
                assertThrows(IllegalStateException.class, () -> VatanProfileGuard.assertIsolated(defaultHomeVatan));
            }
        } finally {
            if (prevProp != null) System.setProperty(VatanProfileGuard.PROFILE_DIR_PROP, prevProp);
        }
    }

    @Test
    void turkishCatalogUsesBolumAndEnglishUsesLocalizedImpactLabels() {
        String prevLang = UiI18n.getLanguage();
        try {
            UiI18n.setLanguage("tr");
            for (ChapterMetadataCatalog.ChapterMeta m : ChapterMetadataCatalog.all()) {
                assertTrue(m.title().startsWith("Bölüm "), "TR title leaked English: " + m.title());
                assertFalse(m.title().contains("Chapter"), "TR title contains Chapter: " + m.title());
            }
            UiI18n.setLanguage("en");
            assertEquals("Invasion Threat", VatanFxApplication.localizeStatLabelPublic("isgalTehdidi", "İşgal & Baskı Tehdidi"));
            assertEquals("Internal Unrest", VatanFxApplication.localizeStatLabelPublic("icHuzursuzluk", "İç Huzursuzluk"));
            assertEquals("Supply", VatanFxApplication.localizeStatLabelPublic("cepheIkmal", "Cephe İkmali & Silah"));
            assertEquals("Treasury", VatanFxApplication.localizeStatLabelPublic("hazineDurumu", "Hazine & Altyapı"));
            assertEquals("Janissary Support", VatanFxApplication.localizeStatLabelPublic("yeniceriDestegi", "Yeniçeri Desteği"));
            assertEquals("Public & Orphans", VatanFxApplication.localizeStatLabelPublic("halkVeYetimler", "Halk & Yetim Desteği"));
        } finally {
            UiI18n.setLanguage(prevLang);
        }
    }
}
