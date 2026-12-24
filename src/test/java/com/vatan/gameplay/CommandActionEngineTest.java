package com.vatan.gameplay;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioRegistry;
import com.vatan.engine.ScenarioState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandActionEngineTest {

    @Test
    void senaryoUzerindeTumHarekatEmirleriCalisir() {
        ScenarioDefinition def = ScenarioRegistry.load("ch1");
        ScenarioState state = ScenarioState.baslat(def);
        int amasyaBefore = state.getRegion("Amasya");

        var r1 = CommandActionEngine.applyToScenario(CommandActionEngine.ActionType.FORTIFY_REGION, def, state, "Amasya");
        assertTrue(r1.applied());
        assertEquals(Math.min(25, amasyaBefore + 4), state.getRegion("Amasya"));

        assertTrue(CommandActionEngine.applyToScenario(CommandActionEngine.ActionType.MOBILIZE, def, state, null).applied());
        assertTrue(CommandActionEngine.applyToScenario(CommandActionEngine.ActionType.COUNTER_INTELLIGENCE, def, state, null).applied());
        assertTrue(CommandActionEngine.applyToScenario(CommandActionEngine.ActionType.PUBLIC_RELIEF, def, state, null).applied());
    }

    @Test
    void ch3VeCh5UzerindeHarekatEmirleriStatlariGunceller() {
        IndikatorlerCh3 ch3 = new IndikatorlerCh3();
        IndikatorlerCh3.baslangic(ch3);
        int ordu = ch3.getOrduGucu();
        CommandActionEngine.applyToCh3(CommandActionEngine.ActionType.MOBILIZE, ch3, "Edirne");
        assertEquals(ordu + 2, ch3.getOrduGucu());

        int edirne = ch3.getBolgePuan("Edirne");
        CommandActionEngine.applyToCh3(CommandActionEngine.ActionType.FORTIFY_REGION, ch3, "Edirne");
        assertEquals(Math.min(25, edirne + 4), ch3.getBolgePuan("Edirne"));

        IndikatorlerCh5 ch5 = new IndikatorlerCh5();
        Chapter5_01.baslangic(ch5);
        int pkk = ch5.getPkkGucu();
        CommandActionEngine.applyToCh5(CommandActionEngine.ActionType.COUNTER_INTELLIGENCE, ch5, "Hakkari");
        assertEquals(pkk - 2, ch5.getPkkGucu());
    }
}
