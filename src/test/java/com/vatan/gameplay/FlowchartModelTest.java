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
}
