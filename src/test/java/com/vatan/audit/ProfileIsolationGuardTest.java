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
            assertFalse(VatanProfileGuard.hasProbeCliArgs(List.of("--lang=tr", "--gui")));
        } finally {
            if (prevReq == null) System.clearProperty(VatanProfileGuard.REQUIRE_ISOLATED_PROP);
            else System.setProperty(VatanProfileGuard.REQUIRE_ISOLATED_PROP, prevReq);
            if (prevDir == null) System.clearProperty(VatanProfileGuard.PROFILE_DIR_PROP);
            else System.setProperty(VatanProfileGuard.PROFILE_DIR_PROP, prevDir);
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
