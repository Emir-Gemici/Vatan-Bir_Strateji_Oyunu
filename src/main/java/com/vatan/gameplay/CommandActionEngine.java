package com.vatan.gameplay;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioState;
import com.vatan.engine.StatDefinition;

import java.util.Locale;
import java.util.Map;

/**
 * 3D Harekat Masası üzerinde Emir Puanı harcayarak uygulanan stratejik harekât emirleri.
 * Hiçbir gösterge gerçekten değişmiyorsa (zaten sınır değerindeyse) applied=false döner ve Emir Puanı harcanmaz.
 */
public final class CommandActionEngine {
    public enum ActionType {
        FORTIFY_REGION("Bölgeyi Tahkim Et", "Seçili bölgenin hakimiyetini +4 güçlendirir.", 1),
        MOBILIZE("Seferberlik & İkmal", "Askerî güç ve ikmali +2 takviye eder (sınırlı fırsat maliyeti: hazine/halk -1).", 1),
        COUNTER_INTELLIGENCE("Karşı İstihbarat & Huzur", "Kriz/risk göstergesini düşürür, güvenlik/istihbaratı güçlendirir.", 1),
        PUBLIC_RELIEF("İaşe & Halk Desteği", "Halk desteği ve morali +2 iyileştirir (sınırlı fırsat maliyeti: hazine/ikmal -1).", 1);

        private final String label;
        private final String description;
        private final int cost;

        ActionType(String label, String description, int cost) {
            this.label = label;
            this.description = description;
            this.cost = cost;
        }

        public String getLabel() { return label; }
        public String getDescription() { return description; }
        public int getCost() { return cost; }
    }

    public record ActionResult(boolean applied, String title, String summary) {
    }

    private CommandActionEngine() {
    }

    public static ActionResult applyToScenario(ActionType action, ScenarioDefinition def, ScenarioState state, String targetRegion) {
        return applyToScenario(action, def, state, targetRegion, DifficultyMode.BALANCED);
    }

    public static ActionResult applyToScenario(ActionType action, ScenarioDefinition def, ScenarioState state, String targetRegion, DifficultyMode mode) {
        if (action == null || def == null || state == null) {
            return new ActionResult(false, "Geçersiz Emir", "Harekât emri uygulanamadı.");
        }
        WorldDynamicsEngine.AffordabilityCheck afford = WorldDynamicsEngine.canAffordCommand(action, def, state, mode);
        if (!afford.allowed()) {
            return new ActionResult(false, "Yetersiz Kaynak", afford.reason());
        }
        return switch (action) {
            case FORTIFY_REGION -> {
                String reg = (targetRegion != null && state.getRegions().containsKey(targetRegion))
                        ? targetRegion
                        : state.getRegions().keySet().stream().findFirst().orElse(null);
                if (reg == null) {
                    yield new ActionResult(false, "Bölge Yok", "Tahkim edilecek bölge bulunamadı.");
                }
                int delta = state.bolgeDegistir(reg, 4, true);
                if (delta == 0) {
                    yield new ActionResult(false, "Tahkimat Dolu", reg + " zaten azami hakimiyette (25/25); Emir Puanı harcanmadı.");
                }
                yield new ActionResult(true, "Tahkimat Tamamlandı", reg + " hakimiyeti +" + delta + " arttı (" + state.getRegion(reg) + "/25).");
            }
            case MOBILIZE -> {
                int totalDelta = 0;
                int matched = 0;
                for (StatDefinition s : def.getStats()) {
                    String id = s.getId().toLowerCase(Locale.ROOT);
                    if (id.contains("ordu") || id.contains("kolordu") || id.contains("yeniceri") || id.contains("ikmal")) {
                        totalDelta += Math.abs(state.statDegistir(s, 2, true));
                        matched++;
                    }
                }
                if (matched == 0 && !def.getStats().isEmpty()) {
                    totalDelta += Math.abs(state.statDegistir(def.getStats().get(0), 2, true));
                }
                if (totalDelta == 0) {
                    yield new ActionResult(false, "Sınır Değerde", "Ordu ve ikmal göstergeleri zaten zirvede; Emir Puanı harcanmadı.");
                }
                int costApplied = 0;
                for (StatDefinition s : def.getStats()) {
                    String id = s.getId().toLowerCase(Locale.ROOT);
                    if (id.contains("hazine") && state.getStat(s.getId()) > s.getMin()) {
                        costApplied += Math.abs(state.statDegistir(s, -1, true));
                        break;
                    }
                }
                yield new ActionResult(true, "Seferberlik Emri Verildi",
                        "Ordu ve ikmal hatları +2 güçlendirildi" + (costApplied > 0 ? " (hazine maliyeti -1)." : "."));
            }
            case COUNTER_INTELLIGENCE -> {
                int totalDelta = 0;
                for (StatDefinition s : def.getStats()) {
                    String id = s.getId().toLowerCase(Locale.ROOT);
                    if (s.isInverted()) {
                        totalDelta += Math.abs(state.statDegistir(s, -2, true));
                    } else if (id.contains("istihbarat") || id.contains("saray") || id.contains("diplomasi") || id.contains("hafiye")) {
                        totalDelta += Math.abs(state.statDegistir(s, 2, true));
                    }
                }
                if (totalDelta == 0) {
                    yield new ActionResult(false, "Sınır Değerde", "Kriz ve istihbarat göstergeleri zaten en iyi durumda; Emir Puanı harcanmadı.");
                }
                yield new ActionResult(true, "Karşı İstihbarat Başarılı", "Tehdit/fitne -2 düşürüldü, güvenlik ve istihbarat +2 arttı.");
            }
            case PUBLIC_RELIEF -> {
                int totalDelta = 0;
                int matched = 0;
                for (StatDefinition s : def.getStats()) {
                    String id = s.getId().toLowerCase(Locale.ROOT);
                    if (id.contains("halk") || id.contains("moral") || id.contains("yetim")) {
                        totalDelta += Math.abs(state.statDegistir(s, 2, true));
                        matched++;
                    }
                }
                // Chapter 2 gibi halk/moral statı olmayan senaryolarda iç huzursuzluğu düşürür ve sınırlı kaynak maliyeti uygular.
                if (matched == 0) {
                    for (StatDefinition s : def.getStats()) {
                        if (s.isInverted()) {
                            totalDelta += Math.abs(state.statDegistir(s, -2, true));
                        }
                    }
                }
                if (totalDelta == 0) {
                    yield new ActionResult(false, "Sınır Değerde", "Halk ve iç huzur göstergeleri zaten en iyi durumda; Emir Puanı harcanmadı.");
                }
                int costApplied = 0;
                for (StatDefinition s : def.getStats()) {
                    String id = s.getId().toLowerCase(Locale.ROOT);
                    if ((id.contains("hazine") || id.contains("ikmal")) && state.getStat(s.getId()) > s.getMin()) {
                        costApplied += Math.abs(state.statDegistir(s, -1, true));
                        break;
                    }
                }
                yield new ActionResult(true, "İaşe ve Yardım Dağıtıldı",
                        (matched > 0 ? "Halk desteği ve moral +2 iyileşti" : "İç huzursuzluk -2 yatıştırıldı")
                                + (costApplied > 0 ? " (kaynak/ikmal maliyeti -1)." : "."));
            }
        };
    }

    public static ActionResult applyToCh3(ActionType action, IndikatorlerCh3 ind, String targetRegion) {
        if (action == null || ind == null) {
            return new ActionResult(false, "Geçersiz Emir", "Harekât emri uygulanamadı.");
        }
        ind.setSessizMod(true);
        try {
            return switch (action) {
                case FORTIFY_REGION -> {
                    Map<String, Integer> b = ind.getBolgeler();
                    String reg = (targetRegion != null && b.containsKey(targetRegion))
                            ? targetRegion
                            : b.keySet().stream().findFirst().orElse(null);
                    if (reg == null) {
                        yield new ActionResult(false, "Bölge Yok", "Tahkim edilecek bölge bulunamadı.");
                    }
                    int eski = ind.getBolgePuan(reg);
                    ind.bolgeGuncelle(reg, 4);
                    int yeni = ind.getBolgePuan(reg);
                    if (yeni == eski) {
                        yield new ActionResult(false, "Tahkimat Dolu", reg + " zaten azami hakimiyette (25/25); Emir Puanı harcanmadı.");
                    }
                    yield new ActionResult(true, "Cephe Tahkim Edildi", reg + " hakimiyeti +" + (yeni - eski) + " arttı (" + yeni + "/25).");
                }
                case MOBILIZE -> {
                    int d = changeCh3(ind::getOrduGucu, ind::setOrduGucu, 2)
                            + changeCh3(ind::getIkmalDurumu, ind::setIkmalDurumu, 2);
                    if (d == 0) {
                        yield new ActionResult(false, "Sınır Değerde", "Ordu ve İkmal zaten zirvede; Emir Puanı harcanmadı.");
                    }
                    yield new ActionResult(true, "Seferberlik Tamam", "Ordu Gücü ve İkmal Durumu takviye edildi.");
                }
                case COUNTER_INTELLIGENCE -> {
                    int d = changeCh3(ind::getSavasTehlikesi, ind::setSavasTehlikesi, -1)
                            + changeCh3(ind::getSubayDestegi, ind::setSubayDestegi, 2)
                            + changeCh3(ind::getPadisahDestegi, ind::setPadisahDestegi, 1);
                    if (d == 0) {
                        yield new ActionResult(false, "Sınır Değerde", "Risk ve destekler zaten sınır değerde; Emir Puanı harcanmadı.");
                    }
                    yield new ActionResult(true, "Teşkilat-ı Mahsusa Devrede", "Savaş Riski -1 azaltıldı, Subay +2 ve Padişah +1 desteklendi.");
                }
                case PUBLIC_RELIEF -> {
                    int d = changeCh3(ind::getHalkDestegi, ind::setHalkDestegi, 2)
                            + changeCh3(ind::getAskerMorali, ind::setAskerMorali, 2);
                    if (d == 0) {
                        yield new ActionResult(false, "Sınır Değerde", "Halk Desteği ve Moral zaten zirvede; Emir Puanı harcanmadı.");
                    }
                    yield new ActionResult(true, "İaşe Dağıtımı", "Halk Desteği ve Asker Morali iyileştirildi.");
                }
            };
        } finally {
            ind.setSessizMod(false);
        }
    }

    public static ActionResult applyToCh5(ActionType action, IndikatorlerCh5 ind, String targetRegion) {
        if (action == null || ind == null) {
            return new ActionResult(false, "Geçersiz Emir", "Harekât emri uygulanamadı.");
        }
        boolean prevSilent = ind.isSessizMod();
        ind.setSessizMod(true);
        try {
            return switch (action) {
                case FORTIFY_REGION -> {
                    int eski = ind.getBolgeHakimiyeti();
                    ind.setBolgeHakimiyeti(eski + 4);
                    int yeni = ind.getBolgeHakimiyeti();
                    if (yeni == eski) {
                        yield new ActionResult(false, "Tahkimat Dolu", "Bölge Hakimiyeti zaten 50/50; Emir Puanı harcanmadı.");
                    }
                    String r = targetRegion == null ? "Hakkari" : targetRegion;
                    yield new ActionResult(true, "Üs Bölgesi Tahkim Edildi", r + " hattı güçlendirildi. Bölge Hakimiyeti: " + yeni + "/50.");
                }
                case MOBILIZE -> {
                    int d = changeCh5(ind::getTskGucu, ind::setTskGucu, 2)
                            + changeCh5(ind::getKurmayDestegi, ind::setKurmayDestegi, 1);
                    if (d == 0) {
                        yield new ActionResult(false, "Sınır Değerde", "TSK ve Kurmay zaten zirvede; Emir Puanı harcanmadı.");
                    }
                    yield new ActionResult(true, "Takviye Birlik İntikali", "TSK Gücü +2 ve Kurmay Desteği +1 arttı.");
                }
                case COUNTER_INTELLIGENCE -> {
                    int d = changeCh5(ind::getPkkGucu, ind::setPkkGucu, -2)
                            + changeCh5(ind::getAnkaraDestegi, ind::setAnkaraDestegi, 1);
                    if (d == 0) {
                        yield new ActionResult(false, "Sınır Değerde", "PKK Gücü ve Ankara Desteği zaten sınırda; Emir Puanı harcanmadı.");
                    }
                    yield new ActionResult(true, "İstihbarat Baskını", "PKK Gücü -2 düştü, Ankara Desteği +1 arttı.");
                }
                case PUBLIC_RELIEF -> {
                    int d = changeCh5(ind::getHalkDestegi, ind::setHalkDestegi, 2)
                            + changeCh5(ind::getAskerMorali, ind::setAskerMorali, 2);
                    if (d == 0) {
                        yield new ActionResult(false, "Sınır Değerde", "Halk Desteği ve Moral zaten zirvede; Emir Puanı harcanmadı.");
                    }
                    yield new ActionResult(true, "Sivil Destek & Moral", "Halk Desteği +2 ve Asker Morali +2 arttı.");
                }
            };
        } finally {
            ind.setSessizMod(prevSilent);
        }
    }

    private static int changeCh3(java.util.function.IntSupplier get, java.util.function.IntConsumer set, int delta) {
        int before = get.getAsInt();
        set.accept(before + delta);
        return Math.abs(get.getAsInt() - before);
    }

    private static int changeCh5(java.util.function.IntSupplier get, java.util.function.IntConsumer set, int delta) {
        int before = get.getAsInt();
        set.accept(before + delta);
        return Math.abs(get.getAsInt() - before);
    }
}
