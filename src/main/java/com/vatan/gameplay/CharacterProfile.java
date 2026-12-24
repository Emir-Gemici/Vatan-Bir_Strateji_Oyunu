package com.vatan.gameplay;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Kalıcı tarihsel karakter kişilik, motivasyon, korku, çelişki, ahlaki sınır,
 * siyasi konum, yetki alanı, sadakat/itibar tabanı ve bilgi sınırı modeli.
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
        String moralBoundary,
        String politicalStanding,
        String authorityScope,
        int defaultLoyalty,
        int defaultReputation,
        Map<String, String> interCharacterBonds,
        Set<String> witnessedEventIds,
        Set<String> secretFlagKnowledge
) {
    /**
     * v5.2 geriye dönük uyumluluk kurucusu.
     */
    public CharacterProfile(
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
        this(id, name, role, chapterId, personality, ideals, personalGoal, coreFear, innerContradiction,
                "Masum sivillere zarar verilmesi ve devlet adabının açıkça çiğnenmesi.",
                "Dönemin resmî devlet/ordu kadrosu",
                "Yalnız kendi görev ve raporlama alanı",
                58, 62,
                interCharacterBonds, witnessedEventIds, secretFlagKnowledge);
    }

    public CharacterProfile {
        moralBoundary = (moralBoundary == null || moralBoundary.isBlank())
                ? "Devlet adabı ve adalet ilkesinin çiğnenmesi." : moralBoundary;
        politicalStanding = (politicalStanding == null || politicalStanding.isBlank())
                ? "Dönemin resmî kadrosu" : politicalStanding;
        authorityScope = (authorityScope == null || authorityScope.isBlank())
                ? "Kendi görev alanı" : authorityScope;
        defaultLoyalty = Math.max(0, Math.min(100, defaultLoyalty));
        defaultReputation = Math.max(0, Math.min(100, defaultReputation));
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
