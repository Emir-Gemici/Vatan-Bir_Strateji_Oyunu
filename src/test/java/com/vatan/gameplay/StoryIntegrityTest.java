package com.vatan.gameplay;

import com.vatan.chapters.ch3.Chapter3_01;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.*;
import com.vatan.engine.*;
import com.vatan.main.Vatan;
import com.vatan.profile.ProfileManager;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.GraphicsQuality;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 5 bölümün tamamında erişilebilirlik, çıkmaz kontrolü, tüm finallerin ulaşılabilirliği,
 * Save/Load geçmiş bütünlüğü, keşif yüzdesi doğruluğu ve locale bağımsızlığı testleri.
 */
class StoryIntegrityTest {
    @TempDir
    Path tempDir;

    @BeforeEach
    void setup() {
        MuzikKutusu.setSesEtkin(false);
        GameUI.resetCli();
    }

    @AfterEach
    void tearDown() {
        InputHandler.resetDefault();
        GameUI.resetCli();
        MuzikKutusu.setSesEtkin(true);
    }

    @Test
    void tumJsonBolumlerindeCikmazYokVeTumSonlarVeKosulluSeceneklerErisilebilir() {
        for (String chId : List.of("ch1", "ch2", "ch4")) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            ScenarioEngine engine = new ScenarioEngine(false);

            Set<String> reachedEndings = new LinkedHashSet<>();
            Set<String> unlockedChoices = new LinkedHashSet<>();
            // Yalnızca koşul ve finallerde gerçekten okunan bayrakları grupla; 65-olaylı bölümlerde 2^20 patlamayı önler.
            Set<String> relevantFlags = new HashSet<>();
            for (ScenarioEvent ev : def.getEvents()) {
                collectConditionFlags(ev.getCondition(), relevantFlags);
                for (ScenarioChoice c : ev.getChoices()) {
                    collectConditionFlags(c.getCondition(), relevantFlags);
                }
            }
            for (ScenarioEnding end : def.getEndings()) {
                collectConditionFlags(end.getCondition(), relevantFlags);
            }
            List<ScenarioState> frontier = List.of(ScenarioState.baslat(def));
            final int MAX_FRONTIER_PER_TURN = 2400;

            for (int i = 0; i < def.getEvents().size(); i++) {
                ScenarioEvent ev = def.getEvents().get(i);
                Map<String, Map<String, ScenarioState>> buckets = new LinkedHashMap<>();

                for (ScenarioState st : frontier) {
                    if (st.isEnded()) {
                        reachedEndings.add(engine.resolveEnding(def, st).getId());
                        continue;
                    }
                    if (ev.getCondition() != null && !ev.getCondition().matches(st)) {
                        addExtremeState(buckets, st, def, relevantFlags);
                        continue;
                    }
                    List<ScenarioChoice> available = engine.filterChoices(ev, st);
                    assertFalse(available.isEmpty(), chId + " çıkmaz olay (sıfır geçerli seçenek): " + ev.getId());
                    for (ScenarioChoice c : available) {
                        unlockedChoices.add(ev.getId() + "#" + (ev.getChoices().indexOf(c) + 1));
                        ScenarioState next = st.copy();
                        engine.applyChoice(def, next, c, true);
                        if (next.isEnded()) {
                            reachedEndings.add(engine.resolveEnding(def, next).getId());
                        } else {
                            addExtremeState(buckets, next, def, relevantFlags);
                        }
                    }
                }
                Set<ScenarioState> unique = Collections.newSetFromMap(new IdentityHashMap<>());
                for (Map<String, ScenarioState> grp : buckets.values()) {
                    unique.addAll(grp.values());
                }
                List<ScenarioState> nextFrontier = new ArrayList<>(unique);
                if (nextFrontier.size() > MAX_FRONTIER_PER_TURN) {
                    // Her (rota, bayrak) grubunu kaybetmeden yalnızca en yüksek/en düşük stat temsilcisini koru
                    Map<String, List<ScenarioState>> byBucket = new LinkedHashMap<>();
                    for (ScenarioState st : nextFrontier) {
                        List<String> flags = new ArrayList<>();
                        for (String f : st.getFlags()) {
                            if (relevantFlags.contains(f)) flags.add(f);
                        }
                        Collections.sort(flags);
                        String bKey = st.getRoute() + '|' + flags;
                        byBucket.computeIfAbsent(bKey, k -> new ArrayList<>()).add(st);
                    }
                    List<ScenarioState> pruned = new ArrayList<>(MAX_FRONTIER_PER_TURN);
                    for (List<ScenarioState> group : byBucket.values()) {
                        group.sort(Comparator.comparingInt(s -> totalStatScore(s, def)));
                        pruned.add(group.get(0));
                        if (group.size() > 1) {
                            pruned.add(group.get(group.size() - 1));
                        }
                    }
                    if (pruned.size() > MAX_FRONTIER_PER_TURN) {
                        pruned.sort(Comparator.comparingInt(s -> totalStatScore(s, def)));
                        // Route-balanced extreme sampling keeping top/bottom per route
                        Map<String, List<ScenarioState>> byRoute = new LinkedHashMap<>();
                        for (ScenarioState st : pruned) {
                            byRoute.computeIfAbsent(String.valueOf(st.getRoute()), k -> new ArrayList<>()).add(st);
                        }
                        List<ScenarioState> balanced = new ArrayList<>(MAX_FRONTIER_PER_TURN);
                        int perRoute = Math.max(2, MAX_FRONTIER_PER_TURN / Math.max(1, byRoute.size()));
                        for (List<ScenarioState> group : byRoute.values()) {
                            int step = Math.max(1, group.size() / perRoute);
                            for (int idx = 0; idx < group.size() && balanced.size() < MAX_FRONTIER_PER_TURN; idx += step) {
                                balanced.add(group.get(idx));
                            }
                            if (!group.isEmpty()) {
                                ScenarioState hi = group.get(group.size() - 1);
                                if (!balanced.contains(hi)) balanced.add(hi);
                            }
                        }
                        frontier = balanced;
                    } else {
                        frontier = pruned;
                    }
                } else {
                    frontier = nextFrontier;
                }
            }

            for (ScenarioState st : frontier) {
                reachedEndings.add(engine.resolveEnding(def, st).getId());
            }

            // Her koşullu seçenek en az bir geçerli oynanışta açılmalı
            for (ScenarioEvent ev : def.getEvents()) {
                for (int k = 0; k < ev.getChoices().size(); k++) {
                    String cid = ev.getId() + "#" + (k + 1);
                    if (ev.getChoices().get(k).getCondition() != null) {
                        assertTrue(unlockedChoices.contains(cid), chId + " ulaşılamayan koşullu seçenek: " + cid);
                    }
                }
            }

            // Tüm finaller gerçek oyun akışıyla ulaşılabilir olmalı
            for (ScenarioEnding ending : def.getEndings()) {
                assertTrue(reachedEndings.contains(ending.getId()),
                        chId + " ulaşılamayan final: " + ending.getId() + " (bulunanlar: " + reachedEndings + ")");
            }
        }
    }

    @Test
    void chapter3ErkenSonVeTam65TurOynanisSorunsuzCalisir() {
        List<Olay<IndikatorlerCh3>> events = Vatan.chapter3OlaylariniOlustur();
        assertEquals(66, events.size()); // 65 olay + Chapter3StatHesapla

        // 1) Erken son testi (Tur 2'de 1. şık artık kör zar yerine stat tabanlı: Padişah & Subay <= 8 ise tetiklenir)
        boolean earlyTriggered = false;
        for (int attempt = 0; attempt < 40 && !earlyTriggered; attempt++) {
            IndikatorlerCh3 earlyInd = new IndikatorlerCh3();
            earlyInd.setSessizMod(true);
            silent(() -> {
                Chapter3_01.baslangic(earlyInd);
                earlyInd.setOyunYolu("TARIHSEL");
                InputHandler.setInstance(new InputHandler(new ByteArrayInputStream("1\n1\n".getBytes(StandardCharsets.UTF_8))));
                events.get(0).oynat(earlyInd);
                earlyInd.setPadisahDestegi(8);
                earlyInd.setSubayDestegi(8);
                events.get(1).oynat(earlyInd);
            });
            if (!earlyInd.isOyunDevamEdiyor()) {
                earlyTriggered = true;
            }
        }
        assertTrue(earlyTriggered, "Tur 2'de kritik destek düşüklüğünde erken son en az bir denemede tetiklenmeli");

        // 2) Tam 65 olaylık oynanış testi (mümkünse 2. şık → İttifak / Tarihsel, tek şıklı olaylarda 1)
        IndikatorlerCh3 fullInd = new IndikatorlerCh3();
        fullInd.setSessizMod(true);
        GameUI.setActive(new GameUI() {
            @Override public void showEvent(String t, String s, String x, String[] c) {}
            @Override public int awaitChoice(int min, int max) { return Math.min(max, Math.max(min, 2)); }
            @Override public void showOutcome(String t, String x) {}
            @Override public void showError(String message) {}
            @Override public void awaitContinue(String p) {}
        });
        try {
            silent(() -> {
                Chapter3_01.baslangic(fullInd);
                fullInd.setOyunYolu("TARIHSEL");
                for (int i = 0; i < events.size(); i++) {
                    if (!fullInd.isOyunDevamEdiyor()) break;
                    if (fullInd.getAtlanacakSoruIndex() == i) {
                        fullInd.setAtlanacakSoruIndex(-1);
                        continue;
                    }
                    events.get(i).oynat(fullInd);
                }
            });
        } finally {
            GameUI.resetCli();
        }
        assertNotNull(fullInd.getOyunYolu());
        assertFalse(fullInd.getOyunYolu().isBlank());
    }

    @Test
    void chapter5Tam17TurOynanisGecerliFinalUretir() {
        List<Olay<IndikatorlerCh5>> events = Vatan.chapter5OlaylariniOlustur();
        assertEquals(18, events.size()); // 17 olay + Chapter5StatHesapla

        IndikatorlerCh5 ind = new IndikatorlerCh5();
        ind.setSessizMod(true);
        StringBuilder answers = new StringBuilder();
        for (int i = 0; i < 30; i++) answers.append("1\n");
        InputHandler.setInstance(new InputHandler(new ByteArrayInputStream(answers.toString().getBytes(StandardCharsets.UTF_8))));

        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        PrintStream old = System.out;
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            Chapter5_01.baslangic(ind);
            for (Olay<IndikatorlerCh5> ev : events) {
                ev.oynat(ind);
            }
        } finally {
            System.setOut(old);
        }
        String out = baos.toString(StandardCharsets.UTF_8);
        assertTrue(FlowchartModel.ch5Ending(out).isPresent(), "Chapter 5 geçerli bir final başlığı üretmeli");
    }

    @Test
    void tumBesBolumdeKaydetYukleKararGecmisiniKaybetmez() {
        SaveManager sm = new SaveManager(tempDir);

        for (String chId : List.of("ch1", "ch2", "ch4")) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            ScenarioState st = ScenarioState.baslat(def);
            ScenarioEngine eng = new ScenarioEngine(false);
            List<KararKaydi> history = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                ScenarioEvent ev = def.getEvents().get(i);
                ScenarioChoice c = ev.getChoices().get(0);
                eng.applyChoice(def, st, c, true);
                history.add(new KararKaydi(i + 1, ev.getTitle(), 1, c.getText(), st.getRoute()));
            }
            SaveData save = new SaveData();
            save.setChapterId(chId);
            save.setChapterTitle(def.getTitle());
            save.setCurrentQuestionIndex(5);
            save.setCommandPoints(2);
            save.setHistoricalChoiceCount(4);
            save.setHistoricalDecisionTotal(5);
            save.setKararGecmisi(history);
            save.setScenarioState(st.copy());

            sm.kaydet("test_" + chId, save);
            SaveData loaded = sm.yukle("test_" + chId).orElseThrow();
            assertEquals(chId, loaded.getChapterId());
            assertEquals(5, loaded.getCurrentQuestionIndex());
            assertEquals(2, loaded.getCommandPoints());
            assertEquals(4, loaded.getHistoricalChoiceCount());
            assertEquals(5, loaded.getHistoricalDecisionTotal());
            assertEquals(5, loaded.getKararGecmisi().size());
            assertEquals(st.getFlags(), loaded.getScenarioState().getFlags());
            assertEquals(st.getRoute(), loaded.getScenarioState().getRoute());
            assertEquals(st.getRegions(), loaded.getScenarioState().getRegions());
        }
    }

    @Test
    void kesifYuzdesiGecersizEskiDugumlerdenEtkilenmezVeYuzdeYuzTutarlidir() {
        ProfileManager pm = new ProfileManager(tempDir.resolve("profile.json"));
        assertEquals(0, pm.discoveryPercent("ch1", 0));

        // Bilinmeyen / eski düğümler yüzdeyi şişirmemeli
        pm.recordNodeVisited("ch1", "eski_silinmis_olay_999");
        pm.recordEndingReached("ch1", "eski_silinmis_final_999");
        assertEquals(0, pm.discoveryPercent("ch1", 999), "Geçersiz/eski ID'ler keşif yüzdesini şişirmemeli");

        // Tüm gerçek düğümleri keşfet -> %100
        var empty = FlowchartModel.build("ch1", Set.of(), Set.of(), Set.of());
        for (var n : empty.nodes()) {
            if (n.kind() == FlowchartModel.NodeKind.ENDING) {
                pm.recordEndingReached("ch1", n.id().substring(4));
            } else {
                pm.recordNodeVisited("ch1", n.id());
            }
        }
        assertEquals(100, pm.discoveryPercent("ch1", empty.totalDiscoverable()));

        // Grafik kalite, SFX ve telemetri tercihleri kalıcı kaydedilmeli
        pm.setGraphicsQuality(GraphicsQuality.LOW);
        pm.setSfxEnabled(false);
        pm.setTelemetryOverlay(true);
        ProfileManager pm2 = new ProfileManager(tempDir.resolve("profile.json"));
        assertEquals(GraphicsQuality.LOW, pm2.getGraphicsQuality());
        assertFalse(pm2.isSfxEnabled());
        assertTrue(pm2.isTelemetryOverlay());
        assertEquals(60, GraphicsQuality.MEDIUM.getTargetFps());
        assertEquals(30, GraphicsQuality.LOW.getTargetFps());
    }

    @Test
    void tumYerelAyarlardaSenaryoYukleyiciDanismanVeEmirMotoruTutarlidir() {
        Locale prev = Locale.getDefault();
        try {
            for (Locale locale : List.of(Locale.US, Locale.ROOT, Locale.forLanguageTag("tr-TR"))) {
                Locale.setDefault(locale);
                ScenarioDefinition ch2 = ScenarioRegistry.load("ch2");
                assertEquals(65, ch2.getEvents().size());
                ScenarioState st = ScenarioState.baslat(ch2);
                var r = CommandActionEngine.applyToScenario(CommandActionEngine.ActionType.COUNTER_INTELLIGENCE, ch2, st, "Istanbul");
                assertTrue(r.applied());

                HudSnapshot snap = new HudSnapshot("ch2", ch2.getTitle(), "1876-1908", "DENGE_SIYASETI", 10, 15,
                        EraTheme.YILDIZ_PALACE, WarMapLayout.MapProfile.OTTOMAN_GRAND, "Istanbul", 0.5, List.of(), Map.of());
                var opinions = AdvisorCouncil.consult(snap, "İstihbarat", new String[]{"a", "b"}, List.of("ISTIHBARAT", "DIPLOMASI"));
                assertEquals(3, opinions.size());
                assertEquals(GraphicsQuality.LOW, GraphicsQuality.fromString("düşük"));
                assertEquals(GraphicsQuality.MEDIUM, GraphicsQuality.fromString("orta"));
            }
        } finally {
            Locale.setDefault(prev);
        }
    }

    private void collectConditionFlags(ScenarioCondition cond, Set<String> out) {
        if (cond == null) return;
        if (cond.getRequiredFlags() != null) out.addAll(cond.getRequiredFlags());
        if (cond.getForbiddenFlags() != null) out.addAll(cond.getForbiddenFlags());
    }

    private int totalStatScore(ScenarioState st, ScenarioDefinition def) {
        int sum = 0;
        for (StatDefinition s : def.getStats()) {
            int val = st.getStat(s.getId());
            sum += s.isInverted() ? -val : val;
        }
        return sum;
    }

    private void addExtremeState(Map<String, Map<String, ScenarioState>> buckets, ScenarioState st,
                                 ScenarioDefinition def, Set<String> relevantFlags) {
        List<String> sortedFlags = new ArrayList<>();
        for (String f : st.getFlags()) {
            if (relevantFlags.contains(f)) {
                sortedFlags.add(f);
            }
        }
        Collections.sort(sortedFlags);
        String key = st.getRoute() + '|' + sortedFlags;
        Map<String, ScenarioState> grp = buckets.computeIfAbsent(key, k -> new LinkedHashMap<>());
        // Aynı (rota, bayrak) grubunda her statın en düşük ve en yüksek değerini tutarak hiçbir uç kombinasyonu kaybetme
        for (StatDefinition s : def.getStats()) {
            String minKey = "min:" + s.getId();
            String maxKey = "max:" + s.getId();
            int val = st.getStat(s.getId());
            ScenarioState curMin = grp.get(minKey);
            if (curMin == null || val < curMin.getStat(s.getId())) {
                grp.put(minKey, st);
            }
            ScenarioState curMax = grp.get(maxKey);
            if (curMax == null || val > curMax.getStat(s.getId())) {
                grp.put(maxKey, st);
            }
        }
    }

    private void silent(Runnable r) {
        PrintStream old = System.out;
        try {
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            r.run();
        } finally {
            System.setOut(old);
        }
    }
}
