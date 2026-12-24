package com.vatan.engine;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.vatan.ui.model.HistoricalGazetteer;
import com.vatan.ui.model.WarMapLayout;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ScenarioLoader {
    private static final Set<String> VALID_POSTURES = Set.of(
            "DIPLOMASI", "ASKERI", "ISTIHBARAT", "ADALET", "EKONOMI"
    );
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public ScenarioDefinition loadFromResource(String resourcePath) {
        String normalized = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        try (InputStream in = ScenarioLoader.class.getResourceAsStream(normalized)) {
            if (in == null) {
                throw new IllegalArgumentException("Senaryo dosyası bulunamadı: " + normalized);
            }
            return load(in);
        } catch (IOException e) {
            throw new IllegalArgumentException("Senaryo okunamadı (" + normalized + "): " + e.getMessage(), e);
        }
    }

    public ScenarioDefinition load(InputStream in) {
        if (in == null) {
            throw new IllegalArgumentException("Senaryo InputStream null olamaz.");
        }
        try {
            ScenarioDefinition def = MAPPER.readValue(in, ScenarioDefinition.class);
            validate(def);
            return def;
        } catch (IOException e) {
            throw new IllegalArgumentException("Senaryo JSON ayrıştırılamadı: " + e.getMessage(), e);
        }
    }

    public void validate(ScenarioDefinition def) {
        if (def == null) {
            throw new IllegalArgumentException("Senaryo tanımı null.");
        }
        requireNonBlank(def.getId(), "id");
        requireNonBlank(def.getTitle(), "title");
        if (def.getStats() == null || def.getStats().isEmpty()) {
            throw new IllegalArgumentException("Senaryoda en az 1 stat tanımlanmalıdır: " + def.getId());
        }
        if (def.getEvents() == null || def.getEvents().isEmpty()) {
            throw new IllegalArgumentException("Senaryoda en az 1 olay tanımlanmalıdır: " + def.getId());
        }
        if (def.getEndings() == null || def.getEndings().isEmpty()) {
            throw new IllegalArgumentException("Senaryoda en az 1 son (ending) tanımlanmalıdır: " + def.getId());
        }

        Set<String> statIds = new HashSet<>();
        for (StatDefinition s : def.getStats()) {
            requireNonBlank(s.getId(), "stat.id");
            requireNonBlank(s.getLabel(), "stat.label");
            if (s.getMin() > s.getMax() || s.getInitial() < s.getMin() || s.getInitial() > s.getMax()) {
                throw new IllegalArgumentException("Geçersiz stat aralığı: " + s.getId());
            }
            if (!statIds.add(s.getId())) {
                throw new IllegalArgumentException("Tekrar eden stat id: " + s.getId());
            }
        }

        Set<String> endingIds = new HashSet<>();
        for (int ei = 0; ei < def.getEndings().size(); ei++) {
            ScenarioEnding ending = def.getEndings().get(ei);
            requireNonBlank(ending.getId(), "ending.id");
            requireNonBlank(ending.getTitle(), "ending.title");
            if (!endingIds.add(ending.getId())) {
                throw new IllegalArgumentException("Tekrar eden ending id: " + ending.getId());
            }
            validateCondition(ending.getCondition(), statIds, "ending:" + ending.getId());
            if (ei == def.getEndings().size() - 1 && ending.getCondition() != null) {
                throw new IllegalArgumentException("Son (fallback) ending koşulsuz olmalıdır: " + ending.getId());
            }
        }

        WarMapLayout.MapProfile profile = WarMapLayout.profileForChapter(def.getId());
        Set<String> knownRegions = def.getInitialRegions() != null ? def.getInitialRegions().keySet() : Set.of();
        for (Map.Entry<String, Integer> re : (def.getInitialRegions() != null ? def.getInitialRegions() : Map.<String, Integer>of()).entrySet()) {
            if (re.getValue() < 0 || re.getValue() > ScenarioState.MAX_REGION) {
                throw new IllegalArgumentException("Geçersiz initialRegions puanı: " + re.getKey() + "=" + re.getValue());
            }
        }
        Set<String> eventIds = new HashSet<>();
        for (ScenarioEvent ev : def.getEvents()) {
            requireNonBlank(ev.getId(), "event.id");
            requireNonBlank(ev.getTitle(), "event.title");
            requireNonBlank(ev.getText(), "event.text");
            if (!eventIds.add(ev.getId())) {
                throw new IllegalArgumentException("Tekrar eden event id: " + ev.getId());
            }
            if (ev.getFocusRegion() != null && !ev.getFocusRegion().isBlank()
                    && HistoricalGazetteer.find(profile, ev.getFocusRegion()) == null) {
                throw new IllegalArgumentException("Tanımsız focusRegion '" + ev.getFocusRegion() + "' (event: " + ev.getId() + ")");
            }
            validateCondition(ev.getCondition(), statIds, "event:" + ev.getId());
            if (ev.getChoices() == null || ev.getChoices().isEmpty()) {
                throw new IllegalArgumentException("Olayda en az 1 seçenek olmalıdır: " + ev.getId());
            }
            for (ScenarioChoice ch : ev.getChoices()) {
                requireNonBlank(ch.getText(), "choice.text in " + ev.getId());
                if (ch.getPosture() != null && !ch.getPosture().isBlank()
                        && !VALID_POSTURES.contains(ch.getPosture().toUpperCase(Locale.ROOT))) {
                    throw new IllegalArgumentException("Geçersiz posture '" + ch.getPosture() + "' (event: " + ev.getId() + ")");
                }
                validateCondition(ch.getCondition(), statIds, "choice:" + ev.getId());
                if (ch.getStatChanges() != null) {
                    for (String statKey : ch.getStatChanges().keySet()) {
                        if (!statIds.contains(statKey)) {
                            throw new IllegalArgumentException("Tanımsız statChanges anahtarı '" + statKey + "' (event: " + ev.getId() + ")");
                        }
                    }
                }
                if (!knownRegions.isEmpty() && ch.getRegionChanges() != null) {
                    for (String regKey : ch.getRegionChanges().keySet()) {
                        if (!knownRegions.contains(regKey)) {
                            throw new IllegalArgumentException("Tanımsız regionChanges anahtarı '" + regKey + "' (event: " + ev.getId() + ")");
                        }
                    }
                }
                if (ch.getEndingId() != null && !ch.getEndingId().isBlank() && !endingIds.contains(ch.getEndingId())) {
                    throw new IllegalArgumentException("Tanımsız endingId '" + ch.getEndingId() + "' (event: " + ev.getId() + ")");
                }
            }
        }
    }

    private void validateCondition(ScenarioCondition cond, Set<String> statIds, String context) {
        if (cond == null) {
            return;
        }
        if (cond.getMinStats() != null) {
            for (String k : cond.getMinStats().keySet()) {
                if (!statIds.contains(k)) {
                    throw new IllegalArgumentException("Tanımsız minStats anahtarı '" + k + "' (" + context + ")");
                }
            }
        }
        if (cond.getMaxStats() != null) {
            for (String k : cond.getMaxStats().keySet()) {
                if (!statIds.contains(k)) {
                    throw new IllegalArgumentException("Tanımsız maxStats anahtarı '" + k + "' (" + context + ")");
                }
            }
        }
        if (cond.getMinStats() != null && cond.getMaxStats() != null) {
            for (Map.Entry<String, Integer> e : cond.getMinStats().entrySet()) {
                Integer maxV = cond.getMaxStats().get(e.getKey());
                if (maxV != null && e.getValue() > maxV) {
                    throw new IllegalArgumentException("minStats > maxStats çelişkisi '" + e.getKey() + "' (" + context + ")");
                }
            }
        }
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Zorunlu senaryo alanı eksik: " + fieldName);
        }
    }
}
