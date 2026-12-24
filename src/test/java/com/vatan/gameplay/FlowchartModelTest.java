package com.vatan.gameplay;

import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.profile.ProfileManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FlowchartModelTest {
    @TempDir
    Path tempDir;

    @Test
    void tumBesBolumIcinAkisSemasiUretilirVeKesifYuzdesiTakipEdilir() {
        ProfileManager pm = new ProfileManager(tempDir.resolve("profile.json"));
        for (String chId : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            var g = FlowchartModel.build(chId, Set.of(), Set.of(), Set.of());
            assertNotNull(g);
            assertFalse(g.nodes().isEmpty(), chId + " düğümler boş olmamalı");
            assertFalse(g.edges().isEmpty(), chId + " kenarlar boş olmamalı");
            assertEquals(0, g.completionPercent());
        }

        pm.recordNodeVisited("ch1", "ch1_01_amasya_nakil");
        pm.recordChoicePicked("ch1", "ch1_01_amasya_nakil", 1);
        pm.recordEndingReached("ch1", "altin_cag");

        var after = FlowchartModel.build(
                "ch1",
                pm.discoveredNodesFor("ch1"),
                pm.discoveredEndingsFor("ch1"),
                Set.of("ch1_01_amasya_nakil", "ch1_01_amasya_nakil#1")
        );
        assertEquals(3, after.discoveredCount());
        assertTrue(after.completionPercent() > 0);
        assertTrue(after.nodes().stream().anyMatch(n -> n.id().equals("END:altin_cag") && n.discovered()));
    }

    @Test
    void tumBayraklarVeKosulluSeceneklerTurkceIpucuUretir() {
        for (String chId : List.of("ch1", "ch2", "ch4")) {
            ScenarioDefinition def = ScenarioRegistry.load(chId);
            for (ScenarioEvent ev : def.getEvents()) {
                for (ScenarioChoice c : ev.getChoices()) {
                    if (c.getSetFlags() != null) {
                        for (String f : c.getSetFlags()) {
                            String label = FlowchartModel.flagLabel(f);
                            assertFalse(label.isBlank());
                            assertFalse(label.contains("_"), "Bayrak Türkçe etikete dönüşmeli: " + f);
                        }
                    }
                    if (c.getCondition() != null) {
                        assertFalse(FlowchartModel.conditionHint(c.getCondition()).isBlank(),
                                "Koşullu seçenek ipucu boş olmamalı: " + ev.getId());
                    }
                }
            }
        }
    }

    @Test
    void ittifakTarihselVeKomunistDaliniBaglar() {
        var path = Set.of("ch3_trablus", "ch3_q11#2", "22:TARIHSEL", "55:KOMUNIST", "END:KAPAN");
        var graph = FlowchartModel.build("ch3", Set.of(), Set.of(), path);
        assertEquals(5, graph.discoveredCount());
        assertEquals(4, graph.edges().stream().filter(FlowchartModel.FlowEdge::activeRun).count());
        assertFalse(graph.edges().stream().anyMatch(e -> e.fromId().equals("22:TURAN")
                && e.toId().equals("55:KOMUNIST")));
        assertFalse(graph.edges().stream().anyMatch(e -> e.fromId().equals("ch3_q11#2")
                && e.toId().equals("22:PARCALANMA")));
    }

    @Test
    void erkenSonVeTaktiklerAyriKaydedilir() {
        var early = FlowchartModel.build("ch3", Set.of("ch3_trablus"), Set.of("ERKEN"), Set.of());
        assertEquals(2, early.discoveredCount());
        assertTrue(early.nodes().stream().noneMatch(n -> n.id().equals("END:TARIHSEL") && n.discovered()));
        var end = FlowchartModel.ch5Ending("*** SONUÇ: YALNIZ KURT - DESTEKSİZ MÜCADELE ***").orElseThrow();
        var graph = FlowchartModel.build("ch5", Set.of(), Set.of(),
                Set.of("ch5_start", "ch5_q3#2", "ch5_end", "END:" + end));
        assertEquals(3, graph.edges().stream().filter(FlowchartModel.FlowEdge::activeRun).count());
    }

    @Test
    void herKararBirSonrakiOlayaVeyaFinaleBaglanir() {
        for (String id : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            var graph = FlowchartModel.build(id, Set.of(), Set.of(), Set.of());
            for (var node : graph.nodes()) {
                if (node.kind() != FlowchartModel.NodeKind.ENDING)
                    assertTrue(graph.edges().stream().anyMatch(e -> e.fromId().equals(node.id())), node.id());
                if (node.column() > 0)
                    assertTrue(graph.edges().stream().anyMatch(e -> e.toId().equals(node.id())), node.id());
            }
        }
    }

    @Test
    void dugumInceleyiciTumBolumlerdeAciklamaUretir() {
        for (String id : List.of("ch1", "ch2", "ch3", "ch4", "ch5")) {
            var graph = FlowchartModel.build(id, Set.of(), Set.of(), Set.of());
            var locked = graph.nodes().stream().filter(n -> !n.discovered()).findFirst().orElseThrow();
            String lockedText = FlowchartModel.describeNode(id, locked);
            assertTrue(lockedText.contains("Kilitli"), id + " kilitli düğüm açıklaması eksik");

            var discoveredGraph = FlowchartModel.build(id, Set.of(graph.nodes().get(0).id()), Set.of(), Set.of());
            String discText = FlowchartModel.describeNode(id, discoveredGraph.nodes().get(0));
            assertFalse(discText.isBlank(), id + " keşfedilen düğüm açıklaması boş olmamalı");
        }
    }
}
