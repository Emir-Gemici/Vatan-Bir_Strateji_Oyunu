package com.vatan.gameplay;

import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioLoader;
import com.vatan.engine.ScenarioState;
import com.vatan.engine.StatDefinition;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorldDynamicsAndDifficultyTest {

    @Test
    void emptyTreasuryBlocksMobilizeAndReliefInStrictModes() {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("/scenarios/chapter2_abdulhamid.json");
        ScenarioState state = ScenarioState.baslat(def);
        StatDefinition hazine = def.findStat("hazineDurumu");
        assertNotNull(hazine);
        state.setStat(hazine, hazine.getMin());

        WorldDynamicsEngine.AffordabilityCheck cHard = WorldDynamicsEngine.canAffordCommand(
                CommandActionEngine.ActionType.MOBILIZE, def, state, DifficultyMode.HARDCORE_STRATEGY);
        assertFalse(cHard.allowed(), "Boş hazinede MOBILIZE engellenmeli");
        CommandActionEngine.ActionResult r = CommandActionEngine.applyToScenario(
                CommandActionEngine.ActionType.MOBILIZE, def, state, "Istanbul", DifficultyMode.HARDCORE_STRATEGY);
        assertFalse(r.applied());
        assertEquals("Yetersiz Kaynak", r.title());
    }

    @Test
    void difficultyModesDifferMechanicallyNotOnlyByStats() {
        assertTrue(DifficultyMode.STORY.getStartingCommandPoints() > DifficultyMode.BALANCED.getStartingCommandPoints());
        assertTrue(DifficultyMode.STORY.isShowPostureHints());
        assertFalse(DifficultyMode.HARDCORE_STRATEGY.isShowPostureHints());
        assertTrue(DifficultyMode.HARDCORE_STRATEGY.getTreasuryReserveBuffer() > DifficultyMode.STORY.getTreasuryReserveBuffer());
        assertTrue(DifficultyMode.HARDCORE_STRATEGY.isHarshSpillover());

        DiplomaticNegotiationEngine.Session easy = DiplomaticNegotiationEngine.startSession(
                "ch1", 0, 1, 0.5, false, DifficultyMode.STORY);
        DiplomaticNegotiationEngine.Session hard = DiplomaticNegotiationEngine.startSession(
                "ch1", 0, 1, 0.5, false, DifficultyMode.HARDCORE_STRATEGY);
        assertTrue(easy.getLeverage() > hard.getLeverage());

        easy.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        hard.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        int eTen1 = easy.getTension(), hTen1 = hard.getTension();
        easy.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        hard.playStance(DiplomaticNegotiationEngine.Stance.DIPLOMATIC);
        assertTrue((hard.getTension() - hTen1) > (easy.getTension() - eTen1));
    }

    @Test
    void worldDynamicsComputesEightAxisPulseSpilloverAndConsistency() {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("/scenarios/chapter1_mustafa.json");
        ScenarioState state = ScenarioState.baslat(def);
        WorldDynamicsEngine.WorldPulse pulse = WorldDynamicsEngine.computePulse(def, state, "16 Haziran 1541");
        assertEquals("Yaz", pulse.seasonLabel());
        assertTrue(pulse.regionAvgRatio() >= 0.0 && pulse.regionAvgRatio() <= 1.0);
        assertTrue(WorldDynamicsEngine.validateWorldConsistency(def, state).isEmpty());

        state.addFlag("ocak_sadakat_emri");
        state.addFlag("gizli_ocak_agi");
        List<String> issues = WorldDynamicsEngine.validateWorldConsistency(def, state);
        assertFalse(issues.isEmpty(), "Çelişkili bayraklar tespit edilmeli");
    }

    @Test
    void seasonParserHandlesTurkishAndEnglishDates() {
        assertEquals("Kış", WorldDynamicsEngine.seasonFromDate("Ocak 1920"));
        assertEquals("İlkbahar", WorldDynamicsEngine.seasonFromDate("April 1920"));
        assertEquals("Yaz", WorldDynamicsEngine.seasonFromDate("Temmuz 1553"));
        assertEquals("Sonbahar", WorldDynamicsEngine.seasonFromDate("October 1920"));
    }

    @Test
    void harshSpilloverEscalatesWhenEconomyIsLow() {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("/scenarios/chapter2_abdulhamid.json");
        ScenarioState state = ScenarioState.baslat(def);
        StatDefinition hazine = def.findStat("hazineDurumu");
        state.setStat(hazine, hazine.getMin() + 1);
        WorldDynamicsEngine.SpilloverReport bal = WorldDynamicsEngine.evaluateCrossDomainSpillover(def, state, DifficultyMode.BALANCED, "1881");
        WorldDynamicsEngine.SpilloverReport hard = WorldDynamicsEngine.evaluateCrossDomainSpillover(def, state, DifficultyMode.HARDCORE_STRATEGY, "1881");
        assertTrue(hard.crisisDelta() >= bal.crisisDelta());
        assertTrue(hard.trustDelta() <= bal.trustDelta());
        assertFalse(hard.notes().isEmpty());
    }

    @Test
    void highRegionalDominanceGrantsStabilityBonus() {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("/scenarios/chapter1_mustafa.json");
        ScenarioState state = ScenarioState.baslat(def);
        for (String r : List.copyOf(state.getRegions().keySet())) {
            state.bolgeDegistir(r, 25, true);
        }
        WorldDynamicsEngine.SpilloverReport report = WorldDynamicsEngine.evaluateCrossDomainSpillover(
                def, state, DifficultyMode.BALANCED, "16 Haziran 1541");
        assertTrue(report.crisisDelta() < 0);
        assertTrue(report.trustDelta() > 0);
    }

    @Test
    void difficultyModeParserHandlesNullAliasesAndTurkishNames() {
        assertEquals(DifficultyMode.BALANCED, DifficultyMode.fromString(null));
        assertEquals(DifficultyMode.BALANCED, DifficultyMode.fromString("unknown"));
        assertEquals(DifficultyMode.STORY, DifficultyMode.fromString("hikaye"));
        assertEquals(DifficultyMode.HARDCORE_STRATEGY, DifficultyMode.fromString("zorlu"));
    }

    @Test
    void storyModeAllowsLowerTreasuryThanHardcoreMode() {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("/scenarios/chapter2_abdulhamid.json");
        ScenarioState state = ScenarioState.baslat(def);
        StatDefinition hazine = def.findStat("hazineDurumu");
        state.setStat(hazine, hazine.getMin() + 2);
        assertTrue(WorldDynamicsEngine.canAffordCommand(CommandActionEngine.ActionType.MOBILIZE, def, state, DifficultyMode.STORY).allowed());
        assertFalse(WorldDynamicsEngine.canAffordCommand(CommandActionEngine.ActionType.MOBILIZE, def, state, DifficultyMode.HARDCORE_STRATEGY).allowed());
    }

    @Test
    void worldConsistencyFlagsOutOfRangeRegions() {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource("/scenarios/chapter1_mustafa.json");
        ScenarioState state = ScenarioState.baslat(def);
        state.getRegions().put("Amasya", 99);
        List<String> issues = WorldDynamicsEngine.validateWorldConsistency(def, state);
        assertTrue(issues.stream().anyMatch(s -> s.contains("Sınır dışı bölge")));
    }
}
