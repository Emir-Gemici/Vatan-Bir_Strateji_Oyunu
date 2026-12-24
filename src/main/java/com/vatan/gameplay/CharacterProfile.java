package com.vatan.gameplay;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Kalıcı tarihsel karakter kişilik, motivasyon, korku, çelişki ve bilgi sınırı modeli.
 */
public record CharacterProfile(
        String id,
        String name,
        String role,
        String chapterId,
        String personality,
        String ideals,
        String personalGoal,
        String coreFear,
        String innerContradiction,
        Map<String, String> interCharacterBonds,
        Set<String> witnessedEventIds,
        Set<String> secretFlagKnowledge
) {
    public CharacterProfile {
        interCharacterBonds = interCharacterBonds == null
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(interCharacterBonds));
        witnessedEventIds = witnessedEventIds == null
                ? Set.of()
                : Collections.unmodifiableSet(new LinkedHashSet<>(witnessedEventIds));
        secretFlagKnowledge = secretFlagKnowledge == null
                ? Set.of()
                : Collections.unmodifiableSet(new LinkedHashSet<>(secretFlagKnowledge));
    }
}
