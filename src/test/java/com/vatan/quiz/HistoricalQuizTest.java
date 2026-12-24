package com.vatan.quiz;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class HistoricalQuizTest {

    @Test
    void yirmiBesSoruEksiksizVeTumBolumleriKapsar() {
        List<QuizQuestion> qs = HistoricalQuizBank.allQuestions();
        assertEquals(25, qs.size());
        Set<String> chapters = new HashSet<>();
        for (QuizQuestion q : qs) {
            chapters.add(q.chapterId());
            assertEquals(4, q.options().size());
            assertTrue(q.correctIndex() >= 0 && q.correctIndex() < 4);
            assertFalse(q.question().isBlank());
            assertFalse(q.explanation().isBlank());
        }
        assertEquals(Set.of("ch1", "ch2", "ch3", "ch4", "ch5"), chapters);
    }

    @Test
    void sinavRutbeleriDogruHesaplanir() {
        assertEquals("Baş Müverrih & Tarih Üstadı", HistoricalQuizBank.rankForScore(24, 25));
        assertEquals("Müverrih", HistoricalQuizBank.rankForScore(19, 25));
        assertEquals("Kıdemli Kurmay", HistoricalQuizBank.rankForScore(12, 25));
        assertEquals("Mülazım", HistoricalQuizBank.rankForScore(5, 25));
    }
}
