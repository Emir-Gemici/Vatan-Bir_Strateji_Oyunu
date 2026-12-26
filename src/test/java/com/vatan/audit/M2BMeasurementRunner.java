package com.vatan.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.vatan.core.GameUI;
import com.vatan.core.MuzikKutusu;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Standalone CLI runner for VATAN v7 M2-B measurements.
 * Writes zero-personal-data artifacts:
 *   - m2b_metrics.json
 *   - m2b_endings_42.json
 *   - m2b_endings_42.md
 *   - m2b_ch2_recall_audit.json
 */
public final class M2BMeasurementRunner {

    private M2BMeasurementRunner() {
    }

    public static void main(String[] args) throws Exception {
        String outDirArg = "final/kanit/M2/B";
        int jsonRuns = 10_000;
        long seed = 20261226L;
        int ch3Trials = 40;
        int ch5Trials = 2_000;
        int parityRuns = 25;

        for (String arg : args) {
            if (arg.startsWith("--out=")) {
                outDirArg = arg.substring("--out=".length()).trim();
            } else if (arg.startsWith("--json-runs=")) {
                jsonRuns = Integer.parseInt(arg.substring("--json-runs=".length()).trim());
            } else if (arg.startsWith("--seed=")) {
                seed = Long.parseLong(arg.substring("--seed=".length()).trim());
            } else if (arg.startsWith("--ch3-trials=")) {
                ch3Trials = Integer.parseInt(arg.substring("--ch3-trials=".length()).trim());
            } else if (arg.startsWith("--ch5-trials=")) {
                ch5Trials = Integer.parseInt(arg.substring("--ch5-trials=".length()).trim());
            } else if (arg.startsWith("--parity-runs=")) {
                parityRuns = Integer.parseInt(arg.substring("--parity-runs=".length()).trim());
            }
        }

        Path outDir = Path.of(outDirArg);
        Files.createDirectories(outDir);

        MuzikKutusu.setSesEtkin(false);
        MuzikKutusu.setCleanAudioOnly(true);
        long t0 = System.nanoTime();

        try {
            Map<String, M2BJsonChapterSampler.ChapterReport> chapterReports = new LinkedHashMap<>();
            for (String chId : M2BJsonChapterSampler.JSON_CHAPTERS) {
                chapterReports.put(chId, M2BJsonChapterSampler.sampleChapter(chId, jsonRuns, seed, parityRuns));
            }

            M2BEndingPathFinder.Full42InventoryReport endings42 = M2BEndingPathFinder.findAll42(seed, ch3Trials, ch5Trials);
            M2BCh2RecallAudit.AuditReport ch2Audit = M2BCh2RecallAudit.runAudit();

            double elapsedSeconds = (System.nanoTime() - t0) / 1e9;

            Map<String, Object> metrics = new LinkedHashMap<>();
            metrics.put("task", "M2-B");
            metrics.put("baseSeed", seed);
            metrics.put("jsonRunsPerPolicy", jsonRuns);
            metrics.put("ch3Trials", ch3Trials);
            metrics.put("ch5Trials", ch5Trials);
            metrics.put("parityRuns", parityRuns);
            metrics.put("elapsedSeconds", round2(elapsedSeconds));
            metrics.put("jsonChapters", chapterReports);

            Map<String, Object> endingsSummary = new LinkedHashMap<>();
            endingsSummary.put("totalCanonical", endings42.totalCanonical());
            endingsSummary.put("totalVerifiedLegalPaths", endings42.totalVerifiedLegalPaths());
            endingsSummary.put("totalMathematicallyUnreachable", endings42.totalMathematicallyUnreachable());
            endingsSummary.put("totalUnverified", endings42.totalUnverified());
            endingsSummary.put("ch3M0RawTitlesCount", endings42.ch3M0RawTitlesCount());
            endingsSummary.put("ch5TransitionTableMatchesLive", endings42.ch5TransitionTableMatchesLive());
            metrics.put("endings42Summary", endingsSummary);

            Map<String, Object> ch2Summary = new LinkedHashMap<>();
            ch2Summary.put("totalPairs", ch2Audit.totalPairs());
            ch2Summary.put("defectPresentCount", ch2Audit.defectPresentCount());
            ch2Summary.put("fixedCleanCount", ch2Audit.fixedCleanCount());
            metrics.put("ch2RecallSummary", ch2Summary);

            ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
            writeCleanJson(mapper, outDir.resolve("m2b_metrics.json"), metrics);
            writeCleanJson(mapper, outDir.resolve("m2b_endings_42.json"), endings42);
            writeCleanJson(mapper, outDir.resolve("m2b_ch2_recall_audit.json"), ch2Audit);
            Files.writeString(outDir.resolve("m2b_endings_42.md"), renderEndingsMarkdown(endings42), StandardCharsets.UTF_8);

            System.out.printf(Locale.US,
                    "M2B_DONE out=%s jsonRuns=%d elapsed=%.2fs endings=%d verified=%d unreach=%d unverified=%d ch2Defects=%d%n",
                    outDirArg, jsonRuns, elapsedSeconds,
                    endings42.totalCanonical(),
                    endings42.totalVerifiedLegalPaths(),
                    endings42.totalMathematicallyUnreachable(),
                    endings42.totalUnverified(),
                    ch2Audit.defectPresentCount());
        } finally {
            GameUI.resetCli();
            MuzikKutusu.shutdown();
        }
    }

    private static void writeCleanJson(ObjectMapper mapper, Path path, Object value) throws Exception {
        String json = mapper.writeValueAsString(value);
        // Strip/guard against accidental personal paths or usernames.
        String lower = json.toLowerCase(Locale.ROOT);
        if (lower.contains("c:\\users\\") || lower.contains("c:/users/")) {
            throw new IllegalStateException("Personal path leaked into JSON output: " + path.getFileName());
        }
        Files.writeString(path, json + "\n", StandardCharsets.UTF_8);
    }

    private static String renderEndingsMarkdown(M2BEndingPathFinder.Full42InventoryReport r) {
        StringBuilder sb = new StringBuilder();
        sb.append("# M2-B — 42 Kanonik Son Erişim ve Yol Raporu\n\n");
        sb.append(String.format(Locale.US,
                "- **Toplam kanonik son:** `%d` | **Doğrulanan yasal yol:** `%d` | **Matematiksel olarak ulaşılamaz:** `%d` | **Doğrulanmadı:** `%d`\n",
                r.totalCanonical(), r.totalVerifiedLegalPaths(), r.totalMathematicallyUnreachable(), r.totalUnverified()));
        sb.append(String.format(Locale.US, "- **Ch3 taksonomi:** %s\n", r.ch3TaxonomyNote()));
        sb.append(String.format(Locale.US, "- **Ch5 geçiş tablosu canlı sınıf doğrulaması:** `%s`\n\n", r.ch5TransitionTableMatchesLive()));

        sb.append("## 42 Kanonik Son Tablosu\n\n");
        sb.append("| # | Bölüm | Rota | Kimlik | Başlık | Sınıf | Durum | Tur | İsabet/Deneme |\n");
        sb.append("|---:|---|---|---|---|---|---|---:|---:|\n");
        int idx = 1;
        for (M2BEndingPathFinder.EndingEntry e : r.endings42()) {
            sb.append(String.format(Locale.US,
                    "| %d | `%s` | `%s` | `%s` | %s | `%s` | `%s` | %d | %d/%d |\n",
                    idx++, e.chapterId(), e.route(), e.canonicalId(), e.title(), e.expectedClass(),
                    e.status(), e.turns(), e.hits(), e.trials()));
        }

        sb.append("\n## Ch3 Erken Bitiş Dalları\n\n");
        sb.append("| Kimlik | Tur | Rota | StatHesapla | Durum | İsabet/Deneme | Örnek Başlık | Not |\n");
        sb.append("|---|---:|---|:---:|---|---:|---|---|\n");
        for (M2BEndingPathFinder.Ch3EarlyExitEntry ex : r.ch3EarlyExits()) {
            sb.append(String.format(Locale.US,
                    "| `%s` | %d | `%s` | %s | `%s` | %d/%d | %s | %s |\n",
                    ex.exitId(), ex.turn(), ex.route(), ex.callsStatHesapla() ? "Evet" : "Hayır",
                    ex.status(), ex.hits(), ex.trials(), ex.sampleEndingTitle(), ex.proofNote()));
        }

        sb.append("\n## Ch3 Tur 2 (Chapter3_02:47) Ulaşılamazlık İspatı\n\n");
        sb.append("- ").append(r.ch3Turn2Proof().proofSummary()).append("\n");

        sb.append("\n## Ch5 Kesin Erişim Sınırları (Rastgele Olay Yokken)\n\n");
        sb.append("| Hat (T3) | Yaprak Yol | `bolge` | `ankara` | `kurmay` | `maxMin(A,K)` | `maxK\\|A>=18` | `tsk` | `halk` | `pkk` | `moral` | Olay Yokken Sonlar |\n");
        sb.append("|---:|---:|---|---|---|---:|---:|---|---|---|---|---|\n");
        for (M2BEndingPathFinder.Ch5TrackBounds tb : r.ch5TrackBounds()) {
            sb.append(String.format(Locale.US,
                    "| %d | %d | %d..%d | %d..%d | %d..%d | %d | %d | %d..%d | %d..%d | %d..%d | %d..%d | %s |\n",
                    tb.track(), tb.leafPathsNoEvents(),
                    tb.minStatsNoEvents().get("bolgeHakimiyeti"), tb.maxStatsNoEvents().get("bolgeHakimiyeti"),
                    tb.minStatsNoEvents().get("ankaraDestegi"), tb.maxStatsNoEvents().get("ankaraDestegi"),
                    tb.minStatsNoEvents().get("kurmayDestegi"), tb.maxStatsNoEvents().get("kurmayDestegi"),
                    tb.maxMinAnkaraKurmay(), tb.maxKurmayWhenAnkaraGe18(),
                    tb.minStatsNoEvents().get("tskGucu"), tb.maxStatsNoEvents().get("tskGucu"),
                    tb.minStatsNoEvents().get("halkDestegi"), tb.maxStatsNoEvents().get("halkDestegi"),
                    tb.minStatsNoEvents().get("pkkGucu"), tb.maxStatsNoEvents().get("pkkGucu"),
                    tb.minStatsNoEvents().get("askerMorali"), tb.maxStatsNoEvents().get("askerMorali"),
                    String.join(", ", tb.reachableEndingsNoEvents())));
        }

        sb.append("\n## Ch5 7 Son Detayı\n\n");
        sb.append("| Kimlik | Olay Yok | Zarf (Events) | Canlı Doğrulama | İsabet/Deneme | Not / Engel |\n");
        sb.append("|---|:---:|:---:|:---:|---:|---|\n");
        for (M2BEndingPathFinder.Ch5EndingReachability cr : r.ch5Reachability()) {
            String note = !cr.blockingCondition().isEmpty() ? cr.blockingCondition()
                    : (cr.sampleEventNote().isEmpty() ? "Olay gerekmiyor" : cr.sampleEventNote());
            sb.append(String.format(Locale.US,
                    "| `%s` | %s | %s | %s | %d/%d | %s |\n",
                    cr.endingId(), cr.reachableNoEvents(), cr.reachableWithEventsEnvelope(),
                    cr.liveVerified(), cr.liveHits(), cr.liveTrials(), note));
        }
        return sb.toString();
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
