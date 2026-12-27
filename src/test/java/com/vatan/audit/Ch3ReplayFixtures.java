package com.vatan.audit;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.Predicate;

/** Inputs for the unseeded legacy engine. Only the live outcome can satisfy the audit. */
final class Ch3ReplayFixtures {
    private static final String SOURCE = "/fixtures/endings/ch3-choices.properties";

    private Ch3ReplayFixtures() {}

    static <T> T findLiveMatch(String id, int turns, Function<int[], T> play, Predicate<T> matches) {
        Properties choices = new Properties();
        try (var in = Ch3ReplayFixtures.class.getResourceAsStream(SOURCE)) {
            if (in == null) throw new IllegalStateException("Missing " + SOURCE);
            choices.load(in);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        String sequence = choices.getProperty(id, "");
        if (sequence.length() != turns || !sequence.matches("[1-3]+")) {
            throw new IllegalStateException("Invalid Ch3 choice fixture for " + id);
        }
        int[] script = Arrays.copyOf(sequence.chars().map(c -> c - '0').toArray(), 65);
        for (int replay = 0; replay < 120; replay++) {
            T result = play.apply(script.clone());
            if (matches.test(result)) return result;
        }
        return null;
    }
}
