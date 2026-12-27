package com.vatan.engine;

import com.vatan.core.*;
import com.vatan.gameplay.EndingDecisionSummary;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ScenarioEngine implements RenkliYazici {
    private boolean interactivePrompts = true;

    public ScenarioEngine() {
    }

    public ScenarioEngine(boolean interactivePrompts) {
        this.interactivePrompts = interactivePrompts;
    }

    public ScenarioEnding run(
            ScenarioDefinition def,
            ScenarioState state,
            int startIndex,
            List<KararKaydi> kararGecmisi,
            SaveManager saveManager
    ) {
        MuzikKutusu bgMusic = new MuzikKutusu();
        MuzikKutusu eventMusic = new MuzikKutusu();
        HileKonsolu hileKonsolu = new HileKonsolu();
        InputHandler input = InputHandler.getInstance();
        String activeRouteMusic = null;

        try {
            if (startIndex == 0 && def.getIntroText() != null && !def.getIntroText().isBlank()) {
                boolean en = UiI18n.isEnglish();
                String chapTitle = ChapterMetadataCatalog.get(def.getId()).title();
                fenerYaz("\n=== " + chapTitle.toUpperCase(en ? Locale.ROOT : Locale.forLanguageTag("tr-TR")) + " ===");
                if (en) {
                    sariYaz(ChapterMetadataCatalog.get(def.getId()).period() + " • " + ChapterMetadataCatalog.get(def.getId()).location());
                    System.out.println("\n" + ChapterMetadataCatalog.get(def.getId()).fictionPolicy() + "\n");
                } else {
                    if (def.getSubtitle() != null && !def.getSubtitle().isBlank()) {
                        sariYaz(def.getSubtitle());
                    }
                    System.out.println("\n" + def.getIntroText() + "\n");
                }
                if (interactivePrompts) {
                    GameUI.getActive().awaitContinue(UiI18n.t("Başlamak için Enter'a basın...", "Press Enter to begin..."));
                }
            }

            activeRouteMusic = updateBackgroundMusic(def, state, bgMusic, activeRouteMusic);

            List<ScenarioEvent> events = def.getEvents();
            for (int i = Math.max(0, startIndex); i < events.size(); i++) {
                if (state.isEnded()) {
                    break;
                }
                ScenarioEvent ev = events.get(i);
                if (ev.getCondition() != null && !ev.getCondition().matches(state)) {
                    continue;
                }

                List<DelayedConsequence> echoes = processDueConsequences(def, state, i + 1);
                for (DelayedConsequence echo : echoes) {
                    String[] echoTr = StoryLocalization.translateEcho(def.getId(), echo.getId(), echo.getTitle(), echo.getText());
                    String originSuffix = echo.getOriginTurn() > 0
                            ? UiI18n.t(" (Tur " + echo.getOriginTurn() + " kararının yankısı)",
                                    " (Echo of your Turn " + echo.getOriginTurn() + " decision)")
                            : "";
                    sariYaz(UiI18n.t("\n  [Geçmişin Yankısı] ", "\n  [Echo of the Past] ") + echoTr[0] + originSuffix);
                    System.out.println("  " + echoTr[1] + "\n");
                }

                List<ChoiceIdentity.PresentationSlot> cliSlots = ChoiceIdentity.resolveCliAvailable(def.getId(), ev, state);
                if (cliSlots.isEmpty()) {
                    continue;
                }

                durumYazdir(def, state, i + 1, events.size());

                if (interactivePrompts && GameUI.getActive() == CliGameUI.INSTANCE) {
                    System.out.println(UiI18n.t(
                            "Sıradaki karar için Enter'a basın  |  [k] Kaydet  [g] Geçmiş  [m] Menü",
                            "Press Enter for next decision  |  [k] Save  [g] History  [m] Menu"));
                    String cmd = input.satirOku().trim();
                    if (cmd.equals("Osman") && DevAccessPolicy.isCliCheatAllowed()) {
                        int jump = hileKonsolu.senaryoHileEkrani(def, state, i);
                        if (jump != i) {
                            i = Math.max(0, Math.min(jump, events.size() - 1)) - 1;
                            continue;
                        }
                        i--;
                        continue;
                    } else if (cmd.equalsIgnoreCase("k") || cmd.equalsIgnoreCase("kaydet")) {
                        saveScenario(def, state, i, kararGecmisi, saveManager, input);
                        i--;
                        continue;
                    } else if (cmd.equalsIgnoreCase("g") || cmd.equalsIgnoreCase("gecmis")) {
                        printHistory(def.getId(), kararGecmisi);
                        i--;
                        continue;
                    } else if (cmd.equalsIgnoreCase("m") || cmd.equalsIgnoreCase("menu")) {
                        int action = showScenarioMenu(input);
                        if (action == 2) {
                            saveScenario(def, state, i, kararGecmisi, saveManager, input);
                        } else if (action == 3) {
                            printHistory(def.getId(), kararGecmisi);
                        } else if (action == 5) {
                            saveScenario(def, state, i, kararGecmisi, saveManager, input);
                            return null;
                        } else if (action == 6) {
                            return null;
                        }
                        i--;
                        continue;
                    }
                }

                if (ev.getAudio() != null && !ev.getAudio().isBlank()) {
                    eventMusic.oynatTekSefer(ev.getAudio());
                }

                String[] choiceTexts = new String[cliSlots.size()];
                StoryLocalization.EventTranslation evTr = StoryLocalization.translateEvent(def.getId(), ev.getId());
                for (int c = 0; c < cliSlots.size(); c++) {
                    ChoiceIdentity.PresentationSlot slot = cliSlots.get(c);
                    String baseChoice = (evTr != null && slot.rawIndex() >= 0 && slot.rawIndex() < evTr.choices().length
                            && !evTr.choices()[slot.rawIndex()].isBlank())
                            ? evTr.choices()[slot.rawIndex()]
                            : slot.displayText();
                    choiceTexts[c] = baseChoice + ChoiceSignalFormatter.formatCliSuffix(def, slot.choice());
                }

                String dispTitle = (evTr != null && !evTr.title().isBlank()) ? evTr.title() : ev.getTitle();
                String dispSpeaker = (evTr != null && !evTr.speaker().isBlank()) ? evTr.speaker() : ev.getSpeaker();
                String dispBody = StoryLocalization.resolveLocalizedEventText(def.getId(), ev, state, this);
                GameUI.getActive().showEvent(dispTitle, dispSpeaker, dispBody, choiceTexts);
                int picked = GameUI.getActive().awaitChoice(1, cliSlots.size());
                eventMusic.durdur();

                ChoiceIdentity.PresentationSlot pickedSlot = cliSlots.get(picked - 1);
                ScenarioChoice choice = pickedSlot.choice();
                String outTitle = (evTr != null && pickedSlot.rawIndex() >= 0 && pickedSlot.rawIndex() < evTr.resultTitles().length
                        && !evTr.resultTitles()[pickedSlot.rawIndex()].isBlank())
                        ? evTr.resultTitles()[pickedSlot.rawIndex()]
                        : choice.getResultTitle();
                String outText = (evTr != null && pickedSlot.rawIndex() >= 0 && pickedSlot.rawIndex() < evTr.resultTexts().length
                        && !evTr.resultTexts()[pickedSlot.rawIndex()].isBlank())
                        ? evTr.resultTexts()[pickedSlot.rawIndex()]
                        : choice.getResultText();
                applyChoiceLocalized(def, state, choice, i + 1, false, outTitle, outText);

                if (kararGecmisi != null) {
                    kararGecmisi.add(new KararKaydi(i + 1, ev.getTitle(), picked, choice.getText(), state.getRoute(), ev.getId(), pickedSlot.choiceId()));
                }

                activeRouteMusic = updateBackgroundMusic(def, state, bgMusic, activeRouteMusic);
            }

            ScenarioEnding ending = resolveEnding(def, state);
            printEnding(def, state, ending, kararGecmisi);
            return ending;
        } finally {
            eventMusic.durdur();
            bgMusic.durdur();
        }
    }

    public List<ScenarioChoice> filterChoices(ScenarioEvent ev, ScenarioState state) {
        List<ScenarioChoice> result = new ArrayList<>();
        for (ScenarioChoice ch : ev.getChoices()) {
            if (ch.getCondition() == null || ch.getCondition().matches(state)) {
                result.add(ch);
            }
        }
        return result;
    }

    public void applyChoice(ScenarioDefinition def, ScenarioState state, ScenarioChoice choice, boolean sessiz) {
        applyChoice(def, state, choice, 0, sessiz);
    }

    public void applyChoice(ScenarioDefinition def, ScenarioState state, ScenarioChoice choice, int currentTurn, boolean sessiz) {
        applyChoiceLocalized(def, state, choice, currentTurn, sessiz, choice.getResultTitle(), choice.getResultText());
    }

    private void applyChoiceLocalized(ScenarioDefinition def, ScenarioState state, ScenarioChoice choice,
                                      int currentTurn, boolean sessiz, String outcomeTitle, String outcomeText) {
        if (!sessiz) {
            GameUI.getActive().showOutcome(outcomeTitle, outcomeText);
        }
        if (choice.getStatChanges() != null) {
            for (Map.Entry<String, Integer> e : choice.getStatChanges().entrySet()) {
                StatDefinition statDef = def.findStat(e.getKey());
                if (statDef != null) {
                    state.statDegistir(statDef, e.getValue(), sessiz);
                }
            }
        }
        if (choice.getRegionChanges() != null) {
            for (Map.Entry<String, Integer> e : choice.getRegionChanges().entrySet()) {
                state.bolgeDegistir(e.getKey(), e.getValue(), sessiz);
            }
        }
        if (choice.getRelationshipChanges() != null) {
            for (Map.Entry<String, Integer> e : choice.getRelationshipChanges().entrySet()) {
                state.changeRelationship(e.getKey(), e.getValue());
            }
        }
        if (choice.getMemoryNote() != null && !choice.getMemoryNote().isBlank()) {
            state.recordMemory(choice.getMemoryNote());
        }
        if (choice.getDelayedEffect() != null && currentTurn > 0) {
            state.scheduleConsequence(choice.getDelayedEffect(), currentTurn);
        }
        if (choice.getSetFlags() != null) {
            for (String f : choice.getSetFlags()) {
                state.addFlag(f);
            }
        }
        if (choice.getClearFlags() != null) {
            for (String f : choice.getClearFlags()) {
                state.removeFlag(f);
            }
        }
        if (choice.getSetRoute() != null && !choice.getSetRoute().isBlank()) {
            state.setRoute(choice.getSetRoute());
            if (!sessiz) {
                sariYaz(UiI18n.t("  [Rota] Yeni gidişat: ", "  [Route] New course: ") + RouteLabelCatalog.format(choice.getSetRoute()));
            }
        }
        if (choice.getEndingId() != null && !choice.getEndingId().isBlank()) {
            state.setForcedEndingId(choice.getEndingId());
        }
        if (choice.isEndGame()) {
            state.setEnded(true);
        }
    }

    /** Belirli tura ulaşmış gecikmeli sonuçları ("Geçmişin Yankısı") uygular ve döndürür. */
    public List<DelayedConsequence> processDueConsequences(ScenarioDefinition def, ScenarioState state, int currentTurn) {
        List<DelayedConsequence> triggered = new ArrayList<>();
        if (state == null || state.getPendingConsequences().isEmpty()) {
            return triggered;
        }
        List<DelayedConsequence> remaining = new ArrayList<>();
        for (DelayedConsequence d : state.getPendingConsequences()) {
            String did = (d.getId() == null) ? "" : d.getId().trim();
            if (!did.isEmpty() && state.getResolvedConsequenceIds().contains(did)) {
                continue;
            }
            if (d.getTriggerTurn() <= currentTurn) {
                if (!did.isEmpty()) {
                    state.getResolvedConsequenceIds().add(did);
                }
                triggered.add(d);
                if (d.getStatChanges() != null) {
                    for (Map.Entry<String, Integer> e : d.getStatChanges().entrySet()) {
                        StatDefinition sd = def.findStat(e.getKey());
                        if (sd != null) state.statDegistir(sd, e.getValue(), true);
                    }
                }
                if (d.getRegionChanges() != null) {
                    for (Map.Entry<String, Integer> e : d.getRegionChanges().entrySet()) {
                        state.bolgeDegistir(e.getKey(), e.getValue(), true);
                    }
                }
                if (d.getRelationshipChanges() != null) {
                    for (Map.Entry<String, Integer> e : d.getRelationshipChanges().entrySet()) {
                        state.changeRelationship(e.getKey(), e.getValue());
                    }
                }
                if (d.getSetFlags() != null) {
                    for (String f : d.getSetFlags()) {
                        state.addFlag(f);
                    }
                }
            } else {
                remaining.add(d);
            }
        }
        state.setPendingConsequences(remaining);
        return triggered;
    }

    /** Olay metnine oyuncunun geçmişine ve karakter güvenine göre değişen diyalog satırlarını ekler. */
    public String resolveEventText(ScenarioEvent ev, ScenarioState state) {
        if (ev == null) return "";
        String base = ev.getText() == null ? "" : ev.getText();
        if (state == null || ev.getDialogueVariants() == null || ev.getDialogueVariants().isEmpty()) {
            return base;
        }
        StringBuilder sb = new StringBuilder(base);
        for (DialogueVariant v : ev.getDialogueVariants()) {
            if (v != null && v.matches(state)) {
                sb.append("\n\n").append(v.getExtraText().strip());
            }
        }
        return sb.toString();
    }

    public ScenarioEnding resolveEnding(ScenarioDefinition def, ScenarioState state) {
        if (state.getForcedEndingId() != null && !state.getForcedEndingId().isBlank()) {
            ScenarioEnding forced = def.findEnding(state.getForcedEndingId());
            if (forced != null) {
                return forced;
            }
        }
        for (ScenarioEnding ending : def.getEndings()) {
            if (ending.getCondition() == null || ending.getCondition().matches(state)) {
                return ending;
            }
        }
        return def.getEndings().get(def.getEndings().size() - 1);
    }

    public void durumYazdir(ScenarioDefinition def, ScenarioState state, int currentTurn, int totalTurns) {
        maviYaz("==========================================================================");
        sariYaz(String.format(Locale.ROOT,
                UiI18n.isEnglish()
                        ? "  %s  |  Turn: %d/%d  |  Route: %s"
                        : "  %s  |  Tur: %d/%d  |  Rota: %s",
                ChapterMetadataCatalog.get(def.getId()).title(),
                currentTurn,
                totalTurns,
                RouteLabelCatalog.format(state.getRoute())));
        maviYaz("--------------------------------------------------------------------------");
        StringBuilder sb = new StringBuilder("  ");
        int count = 0;
        boolean en = UiI18n.isEnglish();
        for (StatDefinition s : def.getStats()) {
            int val = state.getStat(s.getId());
            String color = statColor(val, s);
            String statLabel = en ? ChoiceSignalFormatter.shortLabel(def, s.getId(), true) : s.getLabel();
            sb.append(statLabel).append(": ").append(color).append(val).append("/").append(s.getMax()).append(RESET);
            count++;
            if (count % 3 == 0 && count < def.getStats().size()) {
                sb.append("\n  ");
            } else if (count < def.getStats().size()) {
                sb.append("   |   ");
            }
        }
        System.out.println(sb);
        if (!state.getRegions().isEmpty()) {
            maviYaz("--------------------------------------------------------------------------");
            StringBuilder reg = new StringBuilder("  ");
            int ri = 0;
            for (Map.Entry<String, Integer> e : state.getRegions().entrySet()) {
                int v = e.getValue();
                String rc = v <= 8 ? KIRMIZI : (v <= 16 ? SARI : YESIL);
                reg.append(StoryLocalization.translateDisplayTerm(e.getKey()))
                        .append(": ").append(rc).append(v).append(RESET);
                ri++;
                if (ri < state.getRegions().size()) {
                    reg.append(ri % 4 == 0 ? "\n  " : "  |  ");
                }
            }
            System.out.println(reg);
        }
        maviYaz("==========================================================================");
    }

    private void printEnding(ScenarioDefinition def, ScenarioState state, ScenarioEnding ending, List<KararKaydi> kararGecmisi) {
        System.out.println();
        maviYaz("==========================================================================");
        String toneColor = "GOOD".equalsIgnoreCase(ending.getTone()) ? YESIL
                : ("BAD".equalsIgnoreCase(ending.getTone()) ? KIRMIZI : SARI);
        StoryLocalization.EndingTranslation endTr = StoryLocalization.translateEnding(def.getId(), ending.getId());
        String endTitle = (endTr != null && !endTr.title().isBlank()) ? endTr.title() : ending.getTitle();
        String endRank = (endTr != null && !endTr.rank().isBlank()) ? endTr.rank() : ending.getRank();
        String endText = (endTr != null && !endTr.text().isBlank()) ? endTr.text() : ending.getText();
        System.out.println(toneColor + BOLD + "  >>> " + endTitle + " <<<" + RESET);
        if (endRank != null && !endRank.isBlank()) {
            System.out.println(UiI18n.t("  TARİHİN SİZE LAYIK GÖRDÜĞÜ SIFAT: ", "  HISTORICAL TITLE: ") + SARI + endRank + RESET);
        }
        System.out.println(UiI18n.t("  Rota: ", "  Route: ") + RouteLabelCatalog.format(state.getRoute()));
        maviYaz("--------------------------------------------------------------------------");
        System.out.println(endText);
        EndingDecisionSummary.Summary decSum = EndingDecisionSummary.build(
                def.getId(), state, kararGecmisi, UiI18n.isEnglish());
        if (!decSum.decisiveChoices().isEmpty() || !decSum.unmetConditionNote().isBlank()) {
            maviYaz("--------------------------------------------------------------------------");
            sariYaz("  " + decSum.header());
            for (String line : decSum.decisiveChoices()) {
                System.out.println("  • " + line);
            }
            if (!decSum.unmetConditionNote().isBlank()) {
                System.out.println("  → " + decSum.unmetConditionNote());
            }
        }
        maviYaz("==========================================================================\n");
    }

    private String updateBackgroundMusic(ScenarioDefinition def, ScenarioState state, MuzikKutusu bgMusic, String currentTrack) {
        String desired = def.getBackgroundMusic();
        if (def.getRouteMusic() != null && def.getRouteMusic().containsKey(state.getRoute())) {
            desired = def.getRouteMusic().get(state.getRoute());
        }
        if (desired == null || desired.isBlank() || Objects.equals(desired, currentTrack)) {
            return currentTrack;
        }
        bgMusic.oynatOpsiyonel(desired, -22.0f);
        return desired;
    }

    private String statColor(int val, StatDefinition s) {
        double ratio = (s.getMax() == s.getMin()) ? 1.0 : (double) (val - s.getMin()) / (s.getMax() - s.getMin());
        if (s.isInverted()) {
            ratio = 1.0 - ratio;
        }
        if (ratio <= 0.33) return KIRMIZI;
        if (ratio <= 0.66) return SARI;
        return YESIL;
    }

    private void saveScenario(ScenarioDefinition def, ScenarioState state, int index, List<KararKaydi> gecmis, SaveManager saveManager, InputHandler input) {
        if (saveManager == null) {
            return;
        }
        System.out.println(UiI18n.t("\nKayıt slotu seçiniz:", "\nSelect a save slot:"));
        for (int s = 0; s < SaveManager.DEFAULT_SLOTS.size(); s++) {
            System.out.println("[" + (s + 1) + "] " + SaveManager.DEFAULT_SLOTS.get(s));
        }
        int chosen = input.secimAl(1, SaveManager.DEFAULT_SLOTS.size());
        String slot = SaveManager.DEFAULT_SLOTS.get(chosen - 1);

        SaveData data = new SaveData();
        data.setChapterId(def.getId());
        data.setChapterTitle(def.getTitle());
        data.setCurrentQuestionIndex(index);
        data.setKararGecmisi(gecmis == null ? new ArrayList<>() : new ArrayList<>(gecmis));
        data.setScenarioState(state.copy());
        saveManager.kaydet(slot, data);
        yesilYaz(UiI18n.t("Oyun '" + slot + "' slotuna kaydedildi.\n", "Game saved to slot '" + slot + "'.\n"));
    }

    private int showScenarioMenu(InputHandler input) {
        System.out.println("\n" + ARKA_MAVI + SARI + UiI18n.t("=== OYUN İÇİ MENÜ ===", "=== IN-GAME MENU ===") + RESET);
        System.out.println(UiI18n.t("[1] Oyuna Devam Et", "[1] Resume Game"));
        System.out.println(UiI18n.t("[2] Oyunu Kaydet", "[2] Save Game"));
        System.out.println(UiI18n.t("[3] Karar Geçmişini Göster", "[3] Show Decision History"));
        System.out.println(UiI18n.t("[4] Durum Raporunu Yeniden Göster", "[4] Reprint Status Report"));
        System.out.println(UiI18n.t("[5] Kaydet ve Ana Menüye Dön", "[5] Save and Return to Main Menu"));
        System.out.println(UiI18n.t("[6] Kaydetmeden Ana Menüye Dön", "[6] Return to Main Menu Without Saving"));
        return input.secimAl(1, 6);
    }

    private void printHistory(String chapter, List<KararKaydi> gecmis) {
        maviYaz(UiI18n.t("\n=== KARAR GEÇMİŞİ (VEKAYİNAME) ===", "\n=== DECISION HISTORY (CHRONICLE) ==="));
        if (gecmis == null || gecmis.isEmpty()) {
            sariYaz(UiI18n.t("Henüz kaydedilmiş bir karar yok.\n", "No decisions recorded yet.\n"));
            return;
        }
        for (KararKaydi k : gecmis) {
            System.out.println("  • " + com.vatan.gameplay.EndingDecisionSummary.decisionLine(
                    chapter, k, UiI18n.isEnglish()));
        }
        maviYaz("==================================\n");
    }
}
