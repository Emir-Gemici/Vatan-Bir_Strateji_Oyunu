package com.vatan.audit;

import com.vatan.chapters.ch3.Chapter3_01;
import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.Chapter5_01;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.InputHandler;
import com.vatan.core.MuzikKutusu;
import com.vatan.core.Olay;
import com.vatan.engine.ScenarioChoice;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioEnding;
import com.vatan.engine.ScenarioEngine;
import com.vatan.engine.ScenarioEvent;
import com.vatan.engine.ScenarioLoader;
import com.vatan.engine.ScenarioState;
import com.vatan.main.Vatan;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FullPlaythroughAuditTest {

    @BeforeEach
    void setup() {
        MuzikKutusu.setSesEtkin(false);
    }

    @AfterEach
    void tearDown() {
        InputHandler.resetDefault();
        MuzikKutusu.setSesEtkin(true);
    }

    private static ScenarioEnding playJsonChapter(String resourcePath, boolean preferFirstChoice) {
        ScenarioDefinition def = new ScenarioLoader().loadFromResource(resourcePath);
        ScenarioState state = ScenarioState.baslat(def);
        ScenarioEngine engine = new ScenarioEngine(true);

        int prevTurn = 0;
        int visitedEvents = 0;
        for (int i = 0; i < def.getEvents().size(); i++) {
            if (state.isEnded()) break;
            ScenarioEvent ev = def.getEvents().get(i);
            if (ev.getCondition() != null && !ev.getCondition().matches(state)) continue;
            List<ScenarioChoice> available = engine.filterChoices(ev, state);
            if (available.isEmpty()) continue;

            int turn = i + 1;
            assertTrue(turn > prevTurn, "Tur sırası monoton artmalı: " + resourcePath);
            prevTurn = turn;
            visitedEvents++;

            engine.processDueConsequences(def, state, turn);
            ScenarioChoice pick = preferFirstChoice ? available.get(0) : available.get(available.size() - 1);
            engine.applyChoice(def, state, pick, turn, true);
        }
        assertTrue(visitedEvents >= 10, resourcePath + " en az 10 olay oynatabilmeli, oynatılan: " + visitedEvents);
        ScenarioEnding ending = engine.resolveEnding(def, state);
        assertNotNull(ending, resourcePath + " geçerli bir final döndürmeli");
        assertFalse(ending.getId().isBlank());
        assertFalse(ending.getTitle().isBlank());
        return ending;
    }

    @Test
    void ch1TwoRoutesReachValidEndings() {
        ScenarioEnding e1 = playJsonChapter("/scenarios/chapter1_mustafa.json", true);
        ScenarioEnding e2 = playJsonChapter("/scenarios/chapter1_mustafa.json", false);
        assertNotNull(e1);
        assertNotNull(e2);
    }

    @Test
    void ch2TwoRoutesReachValidEndings() {
        ScenarioEnding e1 = playJsonChapter("/scenarios/chapter2_abdulhamid.json", true);
        ScenarioEnding e2 = playJsonChapter("/scenarios/chapter2_abdulhamid.json", false);
        assertNotNull(e1);
        assertNotNull(e2);
    }

    @Test
    void ch4TwoRoutesReachValidEndings() {
        ScenarioEnding e1 = playJsonChapter("/scenarios/chapter4_karabekir.json", true);
        ScenarioEnding e2 = playJsonChapter("/scenarios/chapter4_karabekir.json", false);
        assertNotNull(e1);
        assertNotNull(e2);
    }

    @Test
    void classicChapter3PlaysFromStartToEndingWithoutCrash() {
        List<Olay<IndikatorlerCh3>> events = Vatan.chapter3OlaylariniOlustur();
        assertTrue(events.size() >= 60);
        IndikatorlerCh3 ind = new IndikatorlerCh3();
        PrintStream origOut = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            Chapter3_01.baslangic(ind);
            ind.setOyunYolu("TARIHSEL");
            InputHandler.setInstance(new InputHandler(repeatingChoiceStream("1\n")));
            Set<Integer> played = new HashSet<>();
            for (int i = 0; i < events.size(); i++) {
                if (ind.getAtlanacakSoruIndex() == i) {
                    ind.setAtlanacakSoruIndex(-1);
                    continue;
                }
                played.add(i);
                events.get(i).oynat(ind);
                if (!ind.isOyunDevamEdiyor()) break;
            }
            assertTrue(played.size() >= 2, "Chapter 3 en az 2 olay ilerlemeli");
        } finally {
            System.setOut(origOut);
        }
    }

    @Test
    void classicChapter5PlaysAllEventsWithoutCrash() {
        List<Olay<IndikatorlerCh5>> events = Vatan.chapter5OlaylariniOlustur();
        assertTrue(events.size() >= 15);
        IndikatorlerCh5 ind = new IndikatorlerCh5();
        PrintStream origOut = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            Chapter5_01.baslangic(ind);
            InputHandler.setInstance(new InputHandler(repeatingChoiceStream("1\n")));
            int played = 0;
            for (int i = 0; i < events.size(); i++) {
                if (ind.getAtlanacakSoruIndex() == i) {
                    ind.setAtlanacakSoruIndex(-1);
                    continue;
                }
                played++;
                events.get(i).oynat(ind);
            }
            assertTrue(played >= 10, "Chapter 5 en az 10 olay oynatabilmeli, oynatılan: " + played);
        } finally {
            System.setOut(origOut);
        }
    }

    private static InputStream repeatingChoiceStream(String line) {
        final byte[] data = line.getBytes(StandardCharsets.UTF_8);
        return new InputStream() {
            int pos = 0;
            int total = 0;
            @Override
            public int read() {
                if (total++ > 50_000) return -1;
                byte b = data[pos];
                pos = (pos + 1) % data.length;
                return b & 0xFF;
            }
        };
    }
}
