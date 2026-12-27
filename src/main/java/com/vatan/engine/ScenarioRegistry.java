package com.vatan.engine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ScenarioRegistry {
    private static final Map<String, String> RESOURCES = new LinkedHashMap<>();

    static {
        RESOURCES.put("ch1", "scenarios/chapter1_mustafa.json");
        if (!com.vatan.core.GameVersion.isDemoBuild()) {
            RESOURCES.put("ch2", "scenarios/chapter2_abdulhamid.json");
            RESOURCES.put("ch4", "scenarios/chapter4_karabekir.json");
        }
    }

    private ScenarioRegistry() {
    }

    public static Optional<String> resourceFor(String chapterId) {
        return Optional.ofNullable(RESOURCES.get(chapterId));
    }

    public static ScenarioDefinition load(String chapterId) {
        String path = RESOURCES.get(chapterId);
        if (path == null) {
            throw new IllegalArgumentException("Kayıtlı JSON senaryosu bulunamadı: " + chapterId);
        }
        return new ScenarioLoader().loadFromResource(path);
    }

    public static Map<String, String> allResources() {
        return Map.copyOf(RESOURCES);
    }
}
