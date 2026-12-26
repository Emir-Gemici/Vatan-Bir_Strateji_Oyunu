package com.vatan.engine;

import com.vatan.core.KararKaydi;
import com.vatan.ui.StoryLocalization;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Pure JDK / headless compatibility layer mapping presentation slots (GUI shuffled
 * vs CLI unshuffled, TR vs EN, locked vs unlocked) to canonical choice IDs of the
 * form {@code "<eventId>#<raw1Based>"}.
 *
 * <p>Never guesses an unknown legacy choice ID from {@link KararKaydi#getSecilenSik()}.</p>
 */
public final class ChoiceIdentity {

    public record PresentationSlot(
            int visibleIndex,
            int rawIndex,
            String choiceId,
            String displayText,
            boolean locked,
            ScenarioChoice choice
    ) {
    }

    private ChoiceIdentity() {
    }

    public static String canonicalId(String eventId, int rawZeroBasedIndex) {
        if (eventId == null || eventId.isBlank()) {
            throw new IllegalArgumentException("eventId boş olamaz.");
        }
        if (rawZeroBasedIndex < 0) {
            throw new IllegalArgumentException("rawZeroBasedIndex negatif olamaz: " + rawZeroBasedIndex);
        }
        return eventId.trim() + "#" + (rawZeroBasedIndex + 1);
    }

    /**
     * Preserves the exact {@link ChoiceOrderer#orderDeterministically} order used by GUI,
     * tagging each slot with its canonical {@code rawIndex}, {@code choiceId}, TR/EN text,
     * lock state, and 1-based clickable {@code visibleIndex} ({@code -1} when locked).
     */
    public static List<PresentationSlot> resolveGuiSlots(
            String chapterId,
            ScenarioEvent ev,
            ScenarioState state,
            StoryLocalization.EventTranslation evTr
    ) {
        if (ev == null || ev.getChoices() == null || ev.getChoices().isEmpty()) {
            return List.of();
        }
        List<ScenarioChoice> rawChoices = ev.getChoices();
        List<Integer> rawIndices = new ArrayList<>(rawChoices.size());
        for (int i = 0; i < rawChoices.size(); i++) {
            rawIndices.add(i);
        }
        long runSeed = state == null ? 0L : state.getRunSeed();
        List<Integer> orderedRawIndices = ChoiceOrderer.orderDeterministically(chapterId, ev.getId(), runSeed, rawIndices);
        List<PresentationSlot> slots = new ArrayList<>(orderedRawIndices.size());
        int nextVisible = 1;
        for (int rawIdx : orderedRawIndices) {
            ScenarioChoice choice = rawChoices.get(rawIdx);
            boolean unlocked = state == null || choice.getCondition() == null || choice.getCondition().matches(state);
            int visibleIdx = unlocked ? nextVisible++ : -1;
            String cid = (ev.getId() == null || ev.getId().isBlank()) ? "" : canonicalId(ev.getId(), rawIdx);
            String display = resolveDisplayText(choice, rawIdx, evTr);
            slots.add(new PresentationSlot(visibleIdx, rawIdx, cid, display, !unlocked, choice));
        }
        return slots;
    }

    /**
     * Returns only unlocked GUI slots in exact presentation order; each slot's
     * {@code visibleIndex} is 1-based and matches the GUI click index.
     */
    public static List<PresentationSlot> resolveGuiAvailable(
            String chapterId,
            ScenarioEvent ev,
            ScenarioState state,
            StoryLocalization.EventTranslation evTr
    ) {
        List<PresentationSlot> all = resolveGuiSlots(chapterId, ev, state, evTr);
        List<PresentationSlot> available = new ArrayList<>(all.size());
        for (PresentationSlot slot : all) {
            if (!slot.locked()) {
                available.add(slot);
            }
        }
        return available;
    }

    /**
     * Preserves the exact unshuffled CLI {@code filterChoices} order, tagged with
     * canonical {@code rawIndex}, {@code choiceId}, and 1-based CLI {@code visibleIndex}.
     */
    public static List<PresentationSlot> resolveCliAvailable(ScenarioEvent ev, ScenarioState state) {
        if (ev == null || ev.getChoices() == null || ev.getChoices().isEmpty()) {
            return List.of();
        }
        List<ScenarioChoice> rawChoices = ev.getChoices();
        List<PresentationSlot> available = new ArrayList<>(rawChoices.size());
        int nextVisible = 1;
        for (int rawIdx = 0; rawIdx < rawChoices.size(); rawIdx++) {
            ScenarioChoice choice = rawChoices.get(rawIdx);
            boolean unlocked = state == null || choice.getCondition() == null || choice.getCondition().matches(state);
            if (!unlocked) {
                continue;
            }
            String cid = (ev.getId() == null || ev.getId().isBlank()) ? "" : canonicalId(ev.getId(), rawIdx);
            String display = choice.getText() == null ? "" : choice.getText();
            available.add(new PresentationSlot(nextVisible++, rawIdx, cid, display, false, choice));
        }
        return available;
    }

    /**
     * Resolves unlocked CLI slots using the same full-list permutation as GUI when
     * {@code state.getRunSeed() != 0L}. For legacy {@code runSeed == 0L}, delegates
     * to raw order for backward compatibility.
     */
    public static List<PresentationSlot> resolveCliAvailable(String chapterId, ScenarioEvent ev, ScenarioState state) {
        if (ev == null || ev.getChoices() == null || ev.getChoices().isEmpty()) {
            return List.of();
        }
        if (state == null || state.getRunSeed() == 0L) {
            return resolveCliAvailable(ev, state);
        }
        List<ScenarioChoice> rawChoices = ev.getChoices();
        List<Integer> rawIndices = new ArrayList<>(rawChoices.size());
        for (int i = 0; i < rawChoices.size(); i++) {
            rawIndices.add(i);
        }
        List<Integer> orderedRawIndices = ChoiceOrderer.orderDeterministically(chapterId, ev.getId(), state.getRunSeed(), rawIndices);
        List<PresentationSlot> available = new ArrayList<>(orderedRawIndices.size());
        int nextVisible = 1;
        for (int rawIdx : orderedRawIndices) {
            ScenarioChoice choice = rawChoices.get(rawIdx);
            boolean unlocked = choice.getCondition() == null || choice.getCondition().matches(state);
            if (!unlocked) {
                continue;
            }
            String cid = (ev.getId() == null || ev.getId().isBlank()) ? "" : canonicalId(ev.getId(), rawIdx);
            String display = choice.getText() == null ? "" : choice.getText();
            available.add(new PresentationSlot(nextVisible++, rawIdx, cid, display, false, choice));
        }
        return available;
    }

    /**
     * Resolves a canonical choice ID from a {@link KararKaydi} record without ever guessing
     * from {@link KararKaydi#getSecilenSik()}.
     *
     * <ol>
     *   <li>If {@code record.getChoiceId()} matches {@code "<eventId>#<1..N>"} strictly, return it.</li>
     *   <li>Otherwise, if {@code record.getSecilenCevap()} uniquely matches exactly one choice's
     *       TR text (or EN {@code evTr} choice text when non-null), return its canonical ID.</li>
     *   <li>Otherwise return {@link Optional#empty()}.</li>
     * </ol>
     */
    public static Optional<String> resolveLegacyChoiceId(
            ScenarioEvent ev,
            KararKaydi record,
            StoryLocalization.EventTranslation evTr
    ) {
        if (ev == null || ev.getId() == null || ev.getId().isBlank() || record == null) {
            return Optional.empty();
        }
        String evId = ev.getId().trim();
        String recEventId = record.getEventId();
        if (recEventId != null && !recEventId.isBlank() && !recEventId.trim().equals(evId)) {
            return Optional.empty();
        }
        List<ScenarioChoice> choices = ev.getChoices();
        if (choices == null || choices.isEmpty()) {
            return Optional.empty();
        }

        String recChoiceId = record.getChoiceId();
        if (recChoiceId != null && !recChoiceId.isBlank()) {
            String trimmed = recChoiceId.trim();
            String prefix = evId + "#";
            if (trimmed.startsWith(prefix)) {
                String suffix = trimmed.substring(prefix.length());
                try {
                    int oneBased = Integer.parseInt(suffix);
                    if (oneBased >= 1 && oneBased <= choices.size()
                            && String.format(Locale.ROOT, "%s#%d", evId, oneBased).equals(trimmed)) {
                        return Optional.of(trimmed);
                    }
                } catch (NumberFormatException ignored) {
                    // Fall through strictly as invalid explicit choiceId -> do not guess.
                }
            }
            return Optional.empty();
        }

        String answer = record.getSecilenCevap();
        if (answer == null || answer.isBlank()) {
            return Optional.empty();
        }
        Set<Integer> matchedRawIndices = new LinkedHashSet<>();
        for (int rawIdx = 0; rawIdx < choices.size(); rawIdx++) {
            ScenarioChoice ch = choices.get(rawIdx);
            if (ch != null && Objects.equals(ch.getText(), answer)) {
                matchedRawIndices.add(rawIdx);
            }
            if (evTr != null && evTr.choices() != null && rawIdx < evTr.choices().length) {
                String enText = evTr.choices()[rawIdx];
                if (enText != null && !enText.isBlank() && Objects.equals(enText, answer)) {
                    matchedRawIndices.add(rawIdx);
                }
            }
        }
        if (matchedRawIndices.size() == 1) {
            int onlyRaw = matchedRawIndices.iterator().next();
            return Optional.of(canonicalId(evId, onlyRaw));
        }
        return Optional.empty();
    }

    private static String resolveDisplayText(
            ScenarioChoice choice,
            int rawIndex,
            StoryLocalization.EventTranslation evTr
    ) {
        if (evTr != null && evTr.choices() != null && rawIndex >= 0 && rawIndex < evTr.choices().length) {
            String translated = evTr.choices()[rawIndex];
            if (translated != null && !translated.isBlank()) {
                return translated;
            }
        }
        return (choice == null || choice.getText() == null) ? "" : choice.getText();
    }
}
