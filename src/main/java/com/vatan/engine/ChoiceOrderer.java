package com.vatan.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * JSON bölümlerde tarihî/optimal seçeneğin neredeyse her zaman ilk sırada ([1])
 * gelmesini önleyen, bölüm+olay kimliğine bağlı deterministik seçenek sıralayıcısı.
 * Aynı olayda daima aynı sırayı üretir; Kaydet/Yükle ve testler için kararlıdır.
 */
public final class ChoiceOrderer {

    private ChoiceOrderer() {
    }

    public static <T> List<T> orderDeterministically(String chapterId, String eventId, List<T> choices) {
        return orderDeterministically(chapterId, eventId, 0L, choices);
    }

    /**
     * Orders choices deterministically per (chapterId, eventId, runSeed).
     * {@code runSeed == 0L} preserves exact legacy hash ordering for old saves and tests;
     * non-zero per-save seeds permute the full choice list independently per save run.
     */
    public static <T> List<T> orderDeterministically(String chapterId, String eventId, long runSeed, List<T> choices) {
        if (choices == null || choices.isEmpty()) {
            return List.of();
        }
        List<T> copy = new ArrayList<>(choices);
        if (copy.size() <= 1) {
            return copy;
        }
        String key = (chapterId == null ? "" : chapterId) + "|" + (eventId == null ? "" : eventId);
        if (runSeed != 0L) {
            key = key + "|" + Long.toUnsignedString(runSeed);
        }
        long seed = fnv1a64(key);
        Collections.shuffle(copy, new Random(seed));
        return copy;
    }

    private static long fnv1a64(String text) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < text.length(); i++) {
            hash ^= text.charAt(i);
            hash *= 0x100000001b3L;
        }
        return hash;
    }
}
