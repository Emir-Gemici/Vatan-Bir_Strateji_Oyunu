package com.vatan.graphics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vatan.core.KararKaydi;
import com.vatan.engine.ChoiceIdentity;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioLoader;
import com.vatan.engine.ScenarioState;
import com.vatan.ui.model.DigitalTwinTerrainLoader;
import com.vatan.ui.model.EraTheme;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.vatan.graphics.WorldDecisionVisualState.AmasyaSupplyVisual.*;
import static org.junit.jupiter.api.Assertions.*;

class WorldDecisionVisualStateTest {
    private static final String FAMINE = "ch1_04_amasya_kitlik";
    private static final WarMapLayout.MapProfile MAP = WarMapLayout.MapProfile.OTTOMAN_GRAND;

    private static HudSnapshot hud(String chapter, String route, List<HudSnapshot.StatSnapshot> stats,
                                   Set<String> flags, Set<String> ids) {
        return new HudSnapshot(chapter, chapter, "", route, 22, 65, EraTheme.forChapter(chapter),
                WarMapLayout.profileForChapter(chapter), null, 0.3, stats, Map.of(), flags, ids);
    }

    private static WorldDecisionVisualState state(String chapter, String id, int value) {
        var stat = new HudSnapshot.StatSnapshot(id, "Translated", value, 0, 30, false);
        return WorldDecisionVisualState.fromHud(hud(chapter, "Route", List.of(stat), Set.of(), Set.of()));
    }

    @Test
    void realFamineChoicesKeepTheirIdentityAcrossShuffledSlotsAndSerializedHistory() throws Exception {
        var def = new ScenarioLoader().loadFromResource("/scenarios/chapter1_mustafa.json");
        var event = def.getEvents().get(21);
        assertEquals(FAMINE, event.getId());
        assertTrue(event.getChoices().get(0).getText().contains("kervan"));
        assertTrue(event.getChoices().get(1).getText().contains("ambar"));
        var mapper = new ObjectMapper();
        var grid = DigitalTwinTerrainLoader.load(MAP);
        var valley = LivingWorldSceneBuilder.build("ch1", MAP, grid, 0).amasyaRiverPatch();
        assertNotNull(valley);
        var visibleForFirst = new HashSet<Integer>();
        for (int seed = 1; seed < 33; seed++) {
            var initial = ScenarioState.baslat(def, seed);
            var slots = ChoiceIdentity.resolveGuiSlots("ch1", event, initial, null);
            assertEquals(2, slots.size());
            for (var slot : slots) {
                if (slot.rawIndex() == 0) visibleForFirst.add(slot.visibleIndex());
                var entry = new KararKaydi(22, event.getTitle(), slot.visibleIndex(), slot.displayText(),
                        initial.getRoute(), FAMINE, slot.choiceId());
                var restored = mapper.readValue(mapper.writeValueAsBytes(entry), KararKaydi.class);
                var choices = HudSnapshot.recordedChoices("ch1", 22, List.of(restored));
                var world = WorldDecisionVisualState.fromHud(hud("ch1", "", List.of(), initial.getFlags(), choices));
                boolean caravan = slot.rawIndex() == 0;
                assertEquals(caravan ? CARAVAN : OPEN_GRANARY, world.amasyaSupplyVisual());
                var props = SettlementLayerBuilder.buildReactiveProps(world, valley, MAP, grid);
                assertEquals(caravan, props.movingCartMesh().triangleCount() > 0);
                assertTrue(props.staticPropsMesh().triangleCount() > 0);
                assertFalse(props.extraLights().isEmpty());
            }
            assertTrue(initial.getFlags().isEmpty());
        }
        assertEquals(Set.of(1, 2), visibleForFirst);
    }

    @Test
    void missingConflictingForeignAndFutureRecordsDoNotRevealOutcomes() {
        var history = List.of(new KararKaydi(22, "", 1, "first", ""),
                new KararKaydi(22, "", 1, "", "", "ch2_other", "ch2_other#1"),
                new KararKaydi(22, "", 1, "", "", "ch1_other", FAMINE + "#1"),
                new KararKaydi(23, "", 1, "", "", FAMINE, FAMINE + "#1"));
        assertTrue(HudSnapshot.recordedChoices("ch1", 22, history).isEmpty());
        var world = new WorldDecisionVisualState("ch1", Set.of("kitlik_sevkiyat"), Map.of(),
                Set.of(FAMINE + "#1", FAMINE + "#2"));
        assertEquals(NONE, world.amasyaSupplyVisual());
        assertEquals(NONE, WorldDecisionVisualState.EMPTY.amasyaSupplyVisual());
    }

    @Test
    void changesInRealScenarioStatsAndReformsReachTheRightMeshes() {
        var grid = DigitalTwinTerrainLoader.load(MAP);
        for (String path : List.of("/scenarios/chapter2_abdulhamid.json", "/scenarios/chapter4_karabekir.json")) {
            var def = new ScenarioLoader().loadFromResource(path);
            var s = ScenarioState.baslat(def, 91);
            String chapter = def.getId();
            String stat = chapter.equals("ch2") ? "hazineDurumu" : "cepheIkmal";
            var before = state(chapter, stat, s.getStat(stat));
            new ScenarioEngine(false).applyChoice(def, s, def.getEvents().getFirst().getChoices().getFirst(), 1, true);
            var after = state(chapter, stat, s.getStat(stat));
            assertNotEquals(before.visualKey(), after.visualKey());
            var a = SettlementLayerBuilder.buildReactiveProps(before, null, MAP, grid);
            var b = SettlementLayerBuilder.buildReactiveProps(after, null, MAP, grid);
            if (chapter.equals("ch2")) {
                assertNotEquals(a.extraLights(), b.extraLights());
                assertFalse(after.ch2TelegraphActive());
            } else {
                assertTrue(a.staticPropsMesh().triangleCount() > b.staticPropsMesh().triangleCount());
                assertFalse(after.ch4WinterConvoyActive());
            }
            String flag = chapter.equals("ch2") ? "modern_telgraf" : "baku_ikmal_acildi";
            var choice = def.getEvents().stream().flatMap(e -> e.getChoices().stream())
                    .filter(c -> c.getSetFlags() != null && c.getSetFlags().contains(flag)).findFirst().orElseThrow();
            new ScenarioEngine(false).applyChoice(def, s, choice, true);
            var changed = new WorldDecisionVisualState(chapter, s.getFlags(), s.getStats(), Set.of());
            assertTrue(chapter.equals("ch2") ? changed.ch2TelegraphActive() : changed.ch4WinterConvoyActive());
        }
    }

    @Test
    void classicHudKeysUpdateUniformsWithoutRebuildingMeshes() {
        for (String id : List.of("savas", "moral", "ordu")) {
            var low = state("ch3", id, 1);
            var high = state("ch3", id, 5);
            assertNotEquals(low.ch3FrontSmokeIntensity(), high.ch3FrontSmokeIntensity());
            assertEquals(low.visualKey(), high.visualKey());
        }
        for (String id : List.of("pkk", "tsk")) {
            var low = state("ch5", id, 3);
            var high = state("ch5", id, 13);
            assertNotEquals(low.ch5AlertLevel(), high.ch5AlertLevel());
            assertEquals(low.visualKey(), high.visualKey());
        }
    }

    @Test
    void queuedSnapshotsAreImmutableAndLanguageIndependent() {
        var flags = new HashSet<>(Set.of("modern_telgraf"));
        var stats = new ArrayList<>(List.of(new HudSnapshot.StatSnapshot("hazineDurumu", "Treasury", 14, 0, 30, false)));
        var regions = new LinkedHashMap<String, HudSnapshot.RegionSnapshot>();
        regions.put("Istanbul", new HudSnapshot.RegionSnapshot("Istanbul", 12, 25));
        var snapshot = new HudSnapshot("ch2", "", "", "Balance", 34, 65, EraTheme.forChapter("ch2"),
                MAP, "Istanbul", 0.3, stats, regions, flags, Set.of());
        stats.clear();
        regions.clear();
        flags.clear();
        var english = WorldDecisionVisualState.fromHud(snapshot);
        assertEquals(1, snapshot.regions().size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.flags().clear());
        var turkish = WorldDecisionVisualState.fromHud(hud("ch2", "Denge",
                List.of(new HudSnapshot.StatSnapshot("hazineDurumu", "Hazine", 14, 0, 30, false)),
                Set.of("modern_telgraf"), Set.of()));
        assertEquals(turkish, english);
    }
}
