package com.vatan.engine;

import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RelationshipAndConsequenceTest {

    @Test
    void relationshipsClampAndMemoriesRecordWithoutDuplicates() {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioState state = ScenarioState.baslat(def);

        assertFalse(state.getRelationships().isEmpty(), "Ch1 initialRelationships tanımlı olmalı");
        int d = state.changeRelationship("Lala Cafer Paşa", 999);
        assertEquals(100, state.getRelationship("Lala Cafer Paşa"));
        assertTrue(d > 0);
        state.changeRelationship("Lala Cafer Paşa", -999);
        assertEquals(-100, state.getRelationship("Lala Cafer Paşa"));

        state.recordMemory("Amasya fermanı unutulmadı.");
        state.recordMemory("Amasya fermanı unutulmadı.");
        assertEquals(1, state.getMemoryLog().size());
    }

    @Test
    void delayedConsequenceFiresOnExactTurnAndAppliesEffects() {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioState state = ScenarioState.baslat(def);
        ScenarioEngine engine = new ScenarioEngine(false);

        ScenarioChoice delayedChoice = def.getEvents().stream()
                .flatMap(e -> e.getChoices().stream())
                .filter(c -> c.getDelayedEffect() != null && !c.getDelayedEffect().getRelationshipChanges().isEmpty())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Ch1 içinde ilişki etkili gecikmeli yankı olmalı"));
        var relEntry = delayedChoice.getDelayedEffect().getRelationshipChanges().entrySet().iterator().next();
        int beforeTrust = state.getRelationship(relEntry.getKey());

        engine.applyChoice(def, state, delayedChoice, 1, true);
        assertEquals(1, state.getPendingConsequences().size());
        int expectedTrigger = 1 + delayedChoice.getDelayedEffect().getAfterTurns();
        assertEquals(expectedTrigger, state.getPendingConsequences().get(0).getTriggerTurn());

        assertTrue(engine.processDueConsequences(def, state, expectedTrigger - 1).isEmpty());
        List<DelayedConsequence> fired = engine.processDueConsequences(def, state, expectedTrigger);
        assertEquals(1, fired.size());
        assertTrue(state.getPendingConsequences().isEmpty());
        assertNotEquals(beforeTrust, state.getRelationship(relEntry.getKey()));
    }

    @Test
    void dialogueVariantsReactToFlagsAndCharacterTrust() {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioState state = ScenarioState.baslat(def);
        ScenarioEngine engine = new ScenarioEngine(false);

        ScenarioEvent famine = def.getEvents().stream()
                .filter(e -> "ch1_04_amasya_kitlik".equals(e.getId()))
                .findFirst().orElseThrow();
        String baseText = engine.resolveEventText(famine, state);
        state.addFlag("ocak_sadakat_emri");
        String reactiveText = engine.resolveEventText(famine, state);
        assertTrue(reactiveText.length() > baseText.length());
        assertTrue(reactiveText.contains("ocağa verdiğiniz kesin emrin"));
    }

    @Test
    void saveLoadRoundTripsV5FieldsAndAcceptsLegacyV4Json(@TempDir Path dir) throws Exception {
        ScenarioDefinition def = ScenarioRegistry.load("ch4");
        ScenarioState state = ScenarioState.baslat(def);
        state.changeRelationship("Albay Rüştü Bey", 25);
        state.recordMemory("Erzurum'da tarihi yemin.");
        DelayedConsequence eff = new DelayedConsequence();
        eff.setId("test_echo");
        eff.setAfterTurns(2);
        eff.setTitle("Yankı");
        eff.setText("Test");
        state.scheduleConsequence(eff, 3);

        SaveManager sm = new SaveManager(dir);
        SaveData data = new SaveData();
        data.setChapterId("ch4");
        data.setChapterTitle("Chapter 4");
        data.setCurrentQuestionIndex(3);
        data.setScenarioState(state);
        sm.kaydet("slot1", data);

        SaveData loaded = sm.yukle("slot1").orElseThrow();
        assertEquals(state.getRelationship("Albay Rüştü Bey"), loaded.getScenarioState().getRelationship("Albay Rüştü Bey"));
        assertEquals(1, loaded.getScenarioState().getMemoryLog().size());
        assertEquals(1, loaded.getScenarioState().getPendingConsequences().size());
        assertEquals(5, loaded.getScenarioState().getPendingConsequences().get(0).getTriggerTurn());

        // Legacy v4 JSON without relationships / memoryLog / pendingConsequences
        Path legacy = sm.slotPath("legacy");
        Files.writeString(legacy, "{\"chapterId\":\"ch1\",\"chapterTitle\":\"Ch1\",\"currentQuestionIndex\":0,\"scenarioState\":{\"stats\":{\"kanuniGuveni\":15},\"regions\":{\"Amasya\":18},\"flags\":[],\"route\":\"SADAKAT\"}}");
        SaveData oldLoaded = sm.yukle("legacy").orElseThrow();
        assertNotNull(oldLoaded.getScenarioState().getRelationships());
        assertNotNull(oldLoaded.getScenarioState().getMemoryLog());
        assertNotNull(oldLoaded.getScenarioState().getPendingConsequences());
    }

    @Test
    void allEnrichedChaptersHaveRelationshipsMemoriesEchoesAndVariants() {
        for (String id : List.of("ch1", "ch2", "ch4")) {
            ScenarioDefinition def = ScenarioRegistry.load(id);
            assertTrue(def.getInitialRelationships().size() >= 4, id + " en az 4 karakter ilişkisine sahip olmalı");
            long echoes = def.getEvents().stream()
                    .flatMap(e -> e.getChoices().stream())
                    .filter(c -> c.getDelayedEffect() != null)
                    .count();
            long memories = def.getEvents().stream()
                    .flatMap(e -> e.getChoices().stream())
                    .filter(c -> c.getMemoryNote() != null && !c.getMemoryNote().isBlank())
                    .count();
            long variants = def.getEvents().stream()
                    .mapToLong(e -> e.getDialogueVariants().size())
                    .sum();
            assertTrue(echoes >= 4, id + " en az 4 gecikmeli yankı içermeli (bulunan: " + echoes + ")");
            assertTrue(memories >= 4, id + " en az 4 hafıza notu içermeli (bulunan: " + memories + ")");
            assertTrue(variants >= 3, id + " en az 3 diyalog varyantı içermeli (bulunan: " + variants + ")");
        }
    }
}
