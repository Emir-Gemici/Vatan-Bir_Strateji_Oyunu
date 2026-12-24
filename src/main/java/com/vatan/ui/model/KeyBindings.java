package com.vatan.ui.model;

import javafx.scene.input.KeyCode;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Yeniden atanabilir klavye kısayolları ve çakışma önleme yöneticisi.
 */
public final class KeyBindings {

    public enum Action {
        CINEMATIC("Sinematik Mod", "Cinematic Mode", KeyCode.C),
        SETTINGS("Ayarlar", "Settings", KeyCode.F10),
        TELEMETRY("Telemetri (GPU/FPS)", "Telemetry (GPU/FPS)", KeyCode.F3),
        FULLSCREEN("Tam Ekran", "Fullscreen", KeyCode.F11),
        FLOWCHART("Karar Akış Şeması", "Decision Flowchart", KeyCode.G),
        DOSSIER("Karakter Dosyaları", "Character Dossiers", KeyCode.K),
        MAP_RESET("Kamerayı Sıfırla", "Reset Camera", KeyCode.R),
        MAP_FOCUS("Aktif Bölgeye Odaklan", "Focus Active Region", KeyCode.F),
        CONFIRM("Devam / Onayla", "Continue / Confirm", KeyCode.ENTER),
        BACK("Geri / Kapat", "Back / Close", KeyCode.ESCAPE);

        private final String labelTr;
        private final String labelEn;
        private final KeyCode defaultKey;

        Action(String labelTr, String labelEn, KeyCode defaultKey) {
            this.labelTr = labelTr;
            this.labelEn = labelEn;
            this.defaultKey = defaultKey;
        }

        public String getLabel(boolean english) { return english ? labelEn : labelTr; }
        public KeyCode getDefaultKey() { return defaultKey; }
    }

    private final EnumMap<Action, KeyCode> bindings = new EnumMap<>(Action.class);

    public KeyBindings() {
        resetDefaults();
    }

    public void resetDefaults() {
        bindings.clear();
        for (Action a : Action.values()) {
            bindings.put(a, a.getDefaultKey());
        }
    }

    public KeyCode get(Action action) {
        return bindings.getOrDefault(action, action.getDefaultKey());
    }

    public boolean matches(Action action, KeyCode pressed) {
        return pressed != null && pressed == get(action);
    }

    /**
     * Bir eyleme yeni tuş atar; başka bir eylem aynı tuşu kullanıyorsa
     * eski eylemi varsayılana değil, takas edilen tuşa taşır (sıfır çakışma).
     */
    public void rebind(Action action, KeyCode newKey) {
        if (action == null || newKey == null) return;
        KeyCode oldKey = get(action);
        for (Map.Entry<Action, KeyCode> e : bindings.entrySet()) {
            if (e.getKey() != action && e.getValue() == newKey) {
                e.setValue(oldKey);
                break;
            }
        }
        bindings.put(action, newKey);
    }

    public Map<String, String> toMap() {
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<Action, KeyCode> e : bindings.entrySet()) {
            out.put(e.getKey().name(), e.getValue().name());
        }
        return out;
    }

    public void loadFromMap(Map<String, String> raw) {
        resetDefaults();
        if (raw == null) return;
        for (Map.Entry<String, String> e : raw.entrySet()) {
            try {
                Action act = Action.valueOf(e.getKey().trim().toUpperCase(Locale.ROOT));
                KeyCode kc = KeyCode.valueOf(e.getValue().trim().toUpperCase(Locale.ROOT));
                rebind(act, kc);
            } catch (IllegalArgumentException ignored) {
                // Ignore unknown persisted entries safely
            }
        }
    }

    public Map<Action, KeyCode> snapshot() {
        return Collections.unmodifiableMap(new EnumMap<>(bindings));
    }
}
