package com.vatan.gameplay;

import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioState;
import com.vatan.engine.StatDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 8 eksenli bağlantılı dinamik dünya sistemi:
 * Ekonomi, Halk, Kurumlar, Meşruiyet, Diplomasi, Bölgesel Koşullar, Karakter İlişkileri ve Takvim.
 * Hazine/ikmal kritik düzeydeyken sınırsız harcamayı engeller, alanlar arası taşma (spillover)
 * üretir ve çelişkili dünya durumlarını otomatik tespit eder.
 */
public final class WorldDynamicsEngine {

    public record WorldPulse(
            double economyRatio,
            double publicRatio,
            double institutionRatio,
            double legitimacyRatio,
            double diplomacyRatio,
            double regionAvgRatio,
            double avgTrustRatio,
            String seasonLabel
    ) {}

    public record AffordabilityCheck(boolean allowed, String reason) {}

    public record SpilloverReport(List<String> notes, int crisisDelta, int trustDelta) {}

    private WorldDynamicsEngine() {
    }

    public static WorldPulse computePulse(ScenarioDefinition def, ScenarioState state, String historicalDate) {
        if (def == null || state == null || def.getStats() == null) {
            return new WorldPulse(0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, seasonFromDate(historicalDate));
        }
        double econSum = 0; int econCnt = 0;
        double pubSum = 0; int pubCnt = 0;
        double instSum = 0; int instCnt = 0;
        double legSum = 0; int legCnt = 0;
        double dipSum = 0; int dipCnt = 0;

        for (StatDefinition s : def.getStats()) {
            double norm = s.getMax() <= s.getMin() ? 0.5
                    : (state.getStat(s.getId()) - s.getMin()) / (double) (s.getMax() - s.getMin());
            if (s.isInverted()) norm = 1.0 - norm;
            String id = (s.getId() == null ? "" : s.getId()).toLowerCase(Locale.ROOT);
            if (id.contains("hazine") || id.contains("ikmal") || id.contains("ekonom")) { econSum += norm; econCnt++; }
            if (id.contains("halk") || id.contains("yetim") || id.contains("moral")) { pubSum += norm; pubCnt++; }
            if (id.contains("ordu") || id.contains("kolordu") || id.contains("yeniceri") || id.contains("istihbarat")) { instSum += norm; instCnt++; }
            if (id.contains("kanuni") || id.contains("ankara") || id.contains("saray") || id.contains("fitne") || id.contains("huzur")) { legSum += norm; legCnt++; }
            if (id.contains("diplom") || id.contains("saray")) { dipSum += norm; dipCnt++; }
        }

        double regAvg = 0.5;
        if (state.getRegions() != null && !state.getRegions().isEmpty()) {
            double rs = 0;
            for (int v : state.getRegions().values()) rs += Math.max(0, Math.min(25, v)) / 25.0;
            regAvg = rs / state.getRegions().size();
        }
        double trustAvg = 0.5;
        if (state.getRelationships() != null && !state.getRelationships().isEmpty()) {
            double ts = 0;
            for (int v : state.getRelationships().values()) ts += (Math.max(-100, Math.min(100, v)) + 100.0) / 200.0;
            trustAvg = ts / state.getRelationships().size();
        }
        return new WorldPulse(
                econCnt > 0 ? econSum / econCnt : 0.5,
                pubCnt > 0 ? pubSum / pubCnt : 0.5,
                instCnt > 0 ? instSum / instCnt : 0.5,
                legCnt > 0 ? legSum / legCnt : 0.5,
                dipCnt > 0 ? dipSum / dipCnt : 0.5,
                regAvg,
                trustAvg,
                seasonFromDate(historicalDate)
        );
    }

    /**
     * Sert ekonomik kısıt: hazine veya ikmal göstergesi zorluk modunun rezerv sınırının
     * altındayken yüksek maliyetli seferberlik / iaşe emirleri engellenir.
     */
    public static AffordabilityCheck canAffordCommand(CommandActionEngine.ActionType action,
                                                      ScenarioDefinition def,
                                                      ScenarioState state,
                                                      DifficultyMode mode) {
        if (action == null || def == null || state == null) {
            return new AffordabilityCheck(false, "Geçersiz emir bağlamı.");
        }
        if (action != CommandActionEngine.ActionType.MOBILIZE && action != CommandActionEngine.ActionType.PUBLIC_RELIEF) {
            return new AffordabilityCheck(true, "");
        }
        DifficultyMode dm = mode == null ? DifficultyMode.BALANCED : mode;
        for (StatDefinition s : def.getStats()) {
            String id = (s.getId() == null ? "" : s.getId()).toLowerCase(Locale.ROOT);
            if (id.contains("hazine")) {
                int minReq = s.getMin() + dm.getTreasuryReserveBuffer();
                int cur = state.getStat(s.getId());
                if (cur < minReq) {
                    return new AffordabilityCheck(false,
                            s.getLabel() + " kritik eşiğin altında (" + cur + "/" + minReq + " gerekli). "
                                    + "Hazine boşken " + action.getLabel() + " emri verilemez.");
                }
            }
        }
        return new AffordabilityCheck(true, "");
    }

    /**
     * Alanlar arası taşma (cross-domain spillover):
     * - Ekonomi/ikmal %25 altındayken kriz yükselir ve kurumsal güven sarsılır.
     * - Bölgesel hâkimiyet %80 üstündeyken halk ve meşruiyet dengesi güçlenir.
     */
    public static SpilloverReport evaluateCrossDomainSpillover(ScenarioDefinition def, ScenarioState state,
                                                               DifficultyMode mode, String historicalDate) {
        WorldPulse pulse = computePulse(def, state, historicalDate);
        DifficultyMode dm = mode == null ? DifficultyMode.BALANCED : mode;
        List<String> notes = new ArrayList<>();
        int crisisDelta = 0;
        int trustDelta = 0;

        if (pulse.economyRatio() < 0.25) {
            crisisDelta += dm.isHarshSpillover() ? 2 : 1;
            trustDelta += dm.isHarshSpillover() ? -6 : -4;
            notes.add("Ekonomik/ikmal darlığı iç gerilimi artırdı ve kurumsal güveni sarstı.");
        }
        if (pulse.regionAvgRatio() >= 0.80) {
            crisisDelta -= 1;
            trustDelta += 3;
            notes.add("Yüksek bölgesel hâkimiyet meşruiyet ve halk moralini pekiştirdi.");
        }
        if (pulse.publicRatio() < 0.25 && pulse.legitimacyRatio() < 0.35) {
            crisisDelta += 1;
            notes.add("Halk desteğindeki düşüş saray/merkez meşruiyetini zorluyor.");
        }
        return new SpilloverReport(notes, crisisDelta, trustDelta);
    }

    /**
     * Çelişkili dünya durumlarını (imkânsız aynı anda aktif bayraklar, sınır dışı statlar vb.) tespit eder.
     */
    public static List<String> validateWorldConsistency(ScenarioDefinition def, ScenarioState state) {
        List<String> issues = new ArrayList<>();
        if (def == null || state == null) {
            issues.add("Senaryo veya durum boş.");
            return issues;
        }
        for (StatDefinition s : def.getStats()) {
            int v = state.getStat(s.getId());
            if (v < s.getMin() || v > s.getMax()) {
                issues.add("Sınır dışı stat: " + s.getId() + "=" + v);
            }
        }
        Set<String> flags = state.getFlags() == null ? Set.of() : state.getFlags();
        if (flags.contains("ocak_sadakat_emri") && flags.contains("gizli_ocak_agi")) {
            issues.add("Çelişkili bayraklar: ocak_sadakat_emri ile gizli_ocak_agi aynı anda aktif olamaz.");
        }
        for (Map.Entry<String, Integer> r : state.getRegions().entrySet()) {
            if (r.getValue() < ScenarioState.MIN_REGION || r.getValue() > ScenarioState.MAX_REGION) {
                issues.add("Sınır dışı bölge: " + r.getKey() + "=" + r.getValue());
            }
        }
        return issues;
    }

    public static String seasonFromDate(String historicalDate) {
        if (historicalDate == null || historicalDate.isBlank()) return "Mevsim Belirsiz";
        String d = historicalDate.toLowerCase(Locale.ROOT);
        if (d.contains("aralık") || d.contains("ocak") || d.contains("şubat") || d.contains("kış") || d.contains("winter")) return "Kış";
        if (d.contains("mart") || d.contains("nisan") || d.contains("mayıs") || d.contains("bahar") || d.contains("spring")) return "İlkbahar";
        if (d.contains("haziran") || d.contains("temmuz") || d.contains("ağustos") || d.contains("yaz") || d.contains("summer")) return "Yaz";
        if (d.contains("eylül") || d.contains("ekim") || d.contains("kasım") || d.contains("autumn")) return "Sonbahar";
        return "Dönem İklimi";
    }
}
