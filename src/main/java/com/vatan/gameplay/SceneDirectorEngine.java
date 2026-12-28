package com.vatan.gameplay;

import com.vatan.ui.UiI18n;
import com.vatan.ui.fx.CharacterPortraitCanvas;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * VATAN v6.0.0 tam kapsamlı sinematik sahne yönetmeni:
 * Beş bölümün tamamı için çok-vuruşlu kamera koreografileri, döneme özgü sahne aydınlatması,
 * çok karakterli karşılıklı konuşmalar, önceki karar geri çağırmaları ve otonom tepki vuruşu.
 */
public final class SceneDirectorEngine {

    public enum CameraPreset {
        WIDE_ESTABLISHING("Geniş Kuruluş Planı", "Wide Establishing Shot", 1.00, 0.0),
        TWO_SHOT("İkili Diyalog Planı", "Two-Shot Dialogue", 1.05, 0.0),
        SPEAKER_CLOSEUP("Konuşmacı Yakın Plan", "Speaker Close-Up", 1.12, -18.0),
        COUNTER_SHOT("Karşı Açı Tepki Planı", "Counter-Shot Reaction", 1.11, 18.0),
        DRAMATIC_PUSH_IN("Gerilimli İlerleme", "Dramatic Push-In", 1.17, 0.0),
        LOW_ANGLE_CRISIS("Alçak Açı Kriz Planı", "Low-Angle Crisis Shot", 1.20, -10.0);

        private final String label;
        private final String labelEn;
        private final double zoom;
        private final double panX;

        CameraPreset(String label, String labelEn, double zoom, double panX) {
            this.label = label;
            this.labelEn = labelEn;
            this.zoom = zoom;
            this.panX = panX;
        }

        public String getLabel() { return com.vatan.ui.UiI18n.isEnglish() ? labelEn : label; }
        public double getZoom() { return zoom; }
        public double getPanX() { return panX; }
    }

    public record SceneBeat(
            String speaker,
            String secondarySpeaker,
            CameraPreset cameraPreset,
            CharacterPortraitCanvas.Mood mood,
            String dialogueLine,
            String subtitleCue,
            int durationMs
    ) {}

    public record DirectedScene(
            String eventId,
            String chapterId,
            DramaticArcEngine.ActPhase actPhase,
            String backdropResource,
            List<SceneBeat> beats,
            String callbackSummary
    ) {
        public String lightingTintHex() {
            return switch (chapterId == null ? "ch1" : chapterId) {
                case "ch2" -> "#3a2b1d";
                case "ch3" -> "#3d1b16";
                case "ch4" -> "#1d3142";
                case "ch5" -> "#112422";
                default -> "#382716";
            };
        }
    }

    private SceneDirectorEngine() {
    }

    public static DirectedScene directEvent(String chapterId, String eventId, String eventTitle,
                                            String speaker, String resolvedText, int turn, int totalTurns,
                                            double crisisLevel, Integer trust, Set<String> activeFlags,
                                            List<String> recentMemories) {
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        DramaticArcEngine.ActPhase phase = DramaticArcEngine.phaseForTurn(turn, totalTurns);
        String backdrop = "/art/chapters/" + (ch.matches("ch[1-5]") ? ch : "ch1") + "_banner.jpg";
        Set<String> flags = activeFlags == null ? Set.of() : activeFlags;
        String callback = (recentMemories == null || recentMemories.isEmpty())
                ? ""
                : UiI18n.t("Önceki Anı: ", "Earlier memory: ") + recentMemories.get(recentMemories.size() - 1);

        // Chapter 1 el işçiliği 3-beat koreografiler
        if ("ch1".equals(ch) && eventId != null) {
            DirectedScene handcrafted = switch (eventId) {
                case "ch1_01_amasya_nakil" -> new DirectedScene(eventId, ch, DramaticArcEngine.ActPhase.OPENING, backdrop,
                        List.of(
                                new SceneBeat(UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), "Taşlıcalı Yahya Bey", CameraPreset.WIDE_ESTABLISHING,
                                        CharacterPortraitCanvas.Mood.SOLEMN,
                                        UiI18n.t("Manisa Sarayı'nın bahçesinde rüzgâr dinmiştir. Divan ulakları mühürlü bir fermanla avluya girdiğinde tüm şehir susar.", "The wind falls still in the palace garden in Manisa. The city falls silent as messengers enter the courtyard with a sealed decree."),
                                        UiI18n.t("16 Haziran 1541 • Manisa'dan Amasya'ya tayin fermanı ulaştı.", "16 June 1541 • The decree transferring you from Manisa to Amasya arrives."), 3800),
                                new SceneBeat("Taşlıcalı Yahya Bey", UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), CameraPreset.COUNTER_SHOT,
                                        CharacterPortraitCanvas.Mood.TENSE,
                                        UiI18n.t("\"Lala, bu mühür yalnız bir sancak değişimi değildir... Halkın gözyaşını ve payitahttaki fısıltıları duymuyor musunuz?\"", "“Lala, this seal means more than a change of post. Can you not hear the people weeping and the whispers from the capital?”"),
                                        UiI18n.t("Taşlıcalı Yahya Bey saraydaki sessiz gerilime dikkat çeker.", "Taşlıcalı Yahya Bey points to the tension at court."), 3600),
                                new SceneBeat(UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), "Taşlıcalı Yahya Bey", CameraPreset.SPEAKER_CLOSEUP,
                                        CharacterPortraitCanvas.Mood.CALM,
                                        resolvedText,
                                        UiI18n.t("Lala Cafer Paşa kararınızı bekliyor.", "Lala Cafer Pasha awaits your decision."), 4200)
                        ),
                        UiI18n.t("Açılış Sahnesi • Manisa'daki 8 yıllık sancakbeyliği sona eriyor.", "Your eight years as governor of Manisa are ending."));
                case "ch1_02_yeniceri_mektup" -> {
                    String opener = (recentMemories != null && !recentMemories.isEmpty())
                            ? UiI18n.t("Amasya yolundaki ilk tavrınız hâlâ konuşulurken kışlada sular durulmamıştır.", "The barracks are still restless. They speak of how you acted on the road to Amasya.")
                            : UiI18n.t("Amasya yolunda yeniçerilerin coşkusu Payitaht'ta çoktan konuşulmaya başlamıştır.", "The capital has already heard how the Janissaries cheered you on the road to Amasya.");
                    yield new DirectedScene(eventId, ch, DramaticArcEngine.ActPhase.RISING_TENSION, backdrop,
                            List.of(
                                    new SceneBeat(UiI18n.t("Ocak Çorbacısı", "Janissary Officer"), UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), CameraPreset.LOW_ANGLE_CRISIS,
                                            CharacterPortraitCanvas.Mood.TENSE,
                                            UiI18n.t("Gece yarısı mum ışığında mühürsüz bir name masaya bırakılır. ", "At midnight, by candlelight, someone lays an unsealed letter on the table. ") + opener,
                                            UiI18n.t("1542 • Gizli ulak Amasya kapısına dayandı.", "1542 • A secret courier reaches the gates of Amasya."), 3600),
                                    new SceneBeat(UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), UiI18n.t("Ocak Çorbacısı", "Janissary Officer"), CameraPreset.COUNTER_SHOT,
                                            CharacterPortraitCanvas.Mood.CRISIS,
                                            UiI18n.t("\"Ateşle oynar gibiyiz Çorbacı! Bu kâğıdın tek bir satırı Payitaht'a sızarsa hepimizin boynu kıl inceliğindedir.\"", "“We are playing with fire! If a single line of this letter reaches the capital, every one of us risks the noose.”"),
                                            UiI18n.t("Lala, mektubun yaratacağı şüphe dalgasından endişeli.", "Your tutor fears the suspicions this letter could raise."), 3600),
                                    new SceneBeat(UiI18n.t("Ocak Çorbacısı", "Janissary Officer"), UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), CameraPreset.DRAMATIC_PUSH_IN,
                                            CharacterPortraitCanvas.Mood.TENSE,
                                            resolvedText,
                                            UiI18n.t("Ocağın nabzı sizin cevabınıza kilitlendi.", "The corps awaits your answer."), 4200)
                            ),
                            callback.isBlank() ? UiI18n.t("Amasya fermanına verdiğiniz ilk karşılık hâlâ hatırlanıyor.", "Your response to the Amasya decree is still remembered.") : callback);
                }
                case "ch1_06_sahte_muhur" -> {
                    String intelLine = CharacterPsychologyEngine.canCharacterKnow("ch1_lala_cafer", "gizli_ocak_agi", flags, 60)
                            && flags.contains("gizli_ocak_agi")
                            ? UiI18n.t("\"Şehzadem, gizli ulak hattımız nedeniyle hafiyeler zaten peşimizdedir; bu mühür tuzağı iki kat tehlikelidir!\"", "“My Prince, spies are already on our trail because of the secret couriers. This forged seal puts us in even greater danger!”")
                            : UiI18n.t("\"Şehzadem, bu iftiranın mürekkebi kurumadan gerçeği açığa çıkarmazsak Sultan'ın kalbindeki güven yaralanır.\"", "“My Prince, we must expose the lie before the ink dries, or the Sultan will lose faith in you.”");
                    yield new DirectedScene(eventId, ch, DramaticArcEngine.ActPhase.TURNING_POINT, backdrop,
                            List.of(
                                    new SceneBeat(UiI18n.t("Sır Kâtibi", "Privy Secretary"), UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), CameraPreset.TWO_SHOT,
                                            CharacterPortraitCanvas.Mood.CRISIS,
                                            UiI18n.t("\"Masada Safevî şahına yazılmış gibi gösterilen sahte bir mektup var... Mühür ustalıkla taklit edilmiş!\"", "“This letter is made to look as though you wrote to the Safavid Shah. Someone has copied the seal with great skill!”"),
                                            UiI18n.t("Kırılma Noktası • Sahte mühür ve ihanet iftirası.", "A forged seal and an accusation of treason."), 3800),
                                    new SceneBeat(UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), UiI18n.t("Sır Kâtibi", "Privy Secretary"), CameraPreset.COUNTER_SHOT,
                                            CharacterPortraitCanvas.Mood.SOLEMN,
                                            intelLine,
                                            UiI18n.t("Lala Cafer Paşa bildiği kanıtlarla tehlikeyi tartıyor.", "Lala Cafer Pasha weighs the evidence he knows."), 3800),
                                    new SceneBeat(UiI18n.t("Sır Kâtibi", "Privy Secretary"), UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"), CameraPreset.LOW_ANGLE_CRISIS,
                                            CharacterPortraitCanvas.Mood.CRISIS,
                                            resolvedText,
                                            UiI18n.t("Tek bir yanlış hamle 12 yıllık sadakati silebilir.", "One misstep could erase twelve years of loyalty."), 4200)
                            ),
                            callback.isBlank() ? UiI18n.t("Saraydaki fısıltılar artık açık iftiraya dönüştü.", "Whispers at court have become an open accusation.") : callback);
                }
                case "ch1_10_nahcivan_yol_ayrimi" -> new DirectedScene(eventId, ch, DramaticArcEngine.ActPhase.CLIMAX, backdrop,
                        List.of(
                                new SceneBeat(UiI18n.t("Kapıkulu Sipahi Ağası", "Captain of the Household Cavalry"), "Taşlıcalı Yahya Bey", CameraPreset.WIDE_ESTABLISHING,
                                        CharacterPortraitCanvas.Mood.CRISIS,
                                        UiI18n.t("Ordugâhta binlerce meşale yanarken fısıltı bir çığa dönüşüyor: 'Sultan yaşlandı, devletin başına Mustafa geçsin!'", "Thousands of torches burn in the camp. Whispers rise to a shout. “The Sultan has grown old! Let Mustafa rule in his place!”"),
                                        UiI18n.t("1553 • Nahçıvan Seferi ordugâhında büyük yol ayrımı.", "1553 • A crossroads at the Nahçıvan encampment."), 3900),
                                new SceneBeat("Taşlıcalı Yahya Bey", UiI18n.t("Kapıkulu Sipahi Ağası", "Captain of the Household Cavalry"), CameraPreset.COUNTER_SHOT,
                                        CharacterPortraitCanvas.Mood.SOLEMN,
                                        UiI18n.t("\"On iki yıl sabrettiniz Şehzadem... Kılıç çekerseniz devleti yakarsınız; susarsanız fırtına doğrudan otağa iner.\"", "“You have waited twelve years, my Prince. Draw your sword and the realm will burn. Stay silent and the storm will break over your tent.”"),
                                        UiI18n.t("Tarihin en ağır ahlaki ve siyasi ikilemi.", "The moral and political stakes are at their highest."), 3900),
                                new SceneBeat(UiI18n.t("Kapıkulu Sipahi Ağası", "Captain of the Household Cavalry"), "Taşlıcalı Yahya Bey", CameraPreset.DRAMATIC_PUSH_IN,
                                        CharacterPortraitCanvas.Mood.CRISIS,
                                        resolvedText,
                                        UiI18n.t("Son kararınız Osmanlı'nın ve kendi kaderinizin yönünü çizecek.", "Your decision will shape both the empire’s future and your own."), 4400)
                        ),
                        callback.isBlank() ? UiI18n.t("1541–1553 arasındaki tüm sadakat ve şüphe izleri burada birleşiyor.", "The loyalties and suspicions of 1541–1553 converge here.") : callback);
                default -> null;
            };
            if (handcrafted != null) return handcrafted;
        }

        // Chapter 2, 3, 4, 5 kritik açılış & kırılma sahneleri (3-beat sinematik koreografi!)
        if (turn == 1 || ("ch3".equals(ch) && (turn == 11 || turn == 22)) || ("ch5".equals(ch) && turn == 3)
                || ("ch4".equals(ch) && eventId != null && (eventId.contains("sarikamis") || eventId.contains("kars_kalesi")))
                || ("ch2".equals(ch) && eventId != null && (eventId.contains("berlin") || eventId.contains("yildiz_suikasti")))) {
            boolean en = com.vatan.ui.UiI18n.isEnglish();
            String second = switch (ch) {
                case "ch2" -> turn == 1 ? "Mehmed Said Pasha" : (turn >= 10 ? "Serasker Mehmed Riza Pasha" : "Chief Scribe Tahsin Pasha");
                case "ch3" -> turn == 1 ? (en ? "Mustafa Kemal Bey (Tripoli)" : "Mustafa Kemal Bey (Trablusgarp)") : (en ? "Talat Pasha" : "Talat Paşa");
                case "ch4" -> (eventId != null && (eventId.contains("sarikamis") || eventId.contains("kars_kalesi")))
                        ? (en ? "Staff Colonel" : "Kurmay Albay") : (en ? "Orphanage Headmaster" : "Yetimhane Başöğretmeni");
                case "ch5" -> en ? "Commando Company Commander" : "Komando Bölük Komutanı";
                default -> en ? "Lala Cafer Pasha" : "Lala Cafer Paşa";
            };
            String lead = (speaker == null || speaker.isBlank()) ? (en ? "Chief Advisor" : "Baş Müşavir") : speaker;
            String sceneIntro = switch (ch) {
                case "ch2" -> turn == 1
                        ? (en ? "A cold December night at Yıldız before the Constitution; scribes review the final clause."
                              : "Kanun-ı Esasi'nin ilanı öncesi Yıldız'da soğuk Aralık gecesi; kâtipler son maddeyi gözden geçiriyor.")
                        : (en ? "Rain streaks the windows of Yıldız Pavilion; telegraph ribbons clatter without pause."
                              : "Yıldız Köşkü'nün camlarında yağmur izleri; telgraf odasında şerit durmadan tıklıyor.");
                case "ch3" -> turn == 1
                        ? (en ? "Wind sweeps the desert tent between Derna and Tobruk; an urgent cable from Istanbul announces war."
                              : "Derne ve Tobruk arasındaki çöl çadırında rüzgâr dinmiyor; İstanbul'dan gelen acil çağrı Balkan harbini bildiriyor.")
                        : (en ? "Oil lamps flicker over the War Ministry map table; dispatches from the fronts weigh heavy."
                              : "Harbiye Nezareti harita masasında gaz lambası titriyor; cephelerden gelen raporlar ağır.");
                case "ch4" -> (eventId != null && (eventId.contains("sarikamis") || eventId.contains("kars_kalesi")))
                        ? (en ? "Autumn mist blankets the pine ridges; binoculars lock onto the forward line awaiting the order."
                              : "Güz sisinin örttüğü çamlık sırtlarda dürbünler ileri hatta kilitlenmiş; taarruz emri bekleniyor.")
                        : (en ? "Early frost settles over Erzurum; inside 15th Corps HQ a quiet counsel gathers by the stove."
                              : "Erzurum'da ilk güz ayazı çökerken 15. Kolordu karargâhında sobanın başında sessiz bir istişare var.");
                case "ch5" -> en ? "Radio static crackles across the dark ridges of Hakkari; zero hour nears through the storm."
                                 : "Hakkari'nin karanlık zirvelerinde telsiz cızırtısı; fırtına arasında harekât saati yaklaşıyor.";
                default -> en ? "An autumn wind crosses the palace courtyard in Manisa. The steward waits with the accounts."
                              : "Manisa’da sonbahar rüzgârı saray avlusundan geçiyor. Kâhya, hesap defterleriyle bekliyor.";
            };
            return new DirectedScene(eventId == null ? (ch + "_t" + turn) : eventId, ch, phase, backdrop,
                    List.of(
                            new SceneBeat(lead, second, CameraPreset.WIDE_ESTABLISHING,
                                    turn == 1 ? CharacterPortraitCanvas.Mood.SOLEMN : CharacterPortraitCanvas.Mood.CRISIS,
                                    sceneIntro,
                                    "", 3400),
                            new SceneBeat(second, lead, CameraPreset.COUNTER_SHOT,
                                    CharacterPortraitCanvas.Mood.TENSE,
                                    "\"" + (callback.isBlank()
                                            ? (en ? "The weight of this decision will be remembered for years; weigh every detail."
                                                  : "Bu kararın ağırlığı yıllarca hatırlanacak; her ayrıntıyı tartalım.")
                                            : callback) + "\"",
                                    second + (en ? " reminds you of the field and human risk." : " sahadaki ve vicdani riski hatırlatıyor."), 3300),
                            new SceneBeat(lead, second, CameraPreset.DRAMATIC_PUSH_IN,
                                    crisisLevel >= 0.60 ? CharacterPortraitCanvas.Mood.CRISIS : CharacterPortraitCanvas.Mood.TENSE,
                                    resolvedText,
                                    en ? "Awaiting your decision." : "Kararınız bekleniyor.", 4200)
                    ),
                    callback.isBlank() ? (ch.toUpperCase(Locale.ROOT) + (en ? " • Critical Turning Point" : " • Kritik Dönüm Noktası")) : callback);
        }

        // Diğer olaylar için dinamik 2-beat sahne koreografisi
        CharacterPortraitCanvas.Mood mood = CharacterPsychologyEngine.computeMood(
                crisisLevel, trust, crisisLevel >= 0.62, crisisLevel < 0.25 && trust != null && trust >= 25);
        String establishing = UiI18n.t("Kararınızı vermeden önce talebi dinleyin.", "Hear the request before you decide.");
        List<SceneBeat> autoBeats = new ArrayList<>();
        autoBeats.add(new SceneBeat(
                speaker == null || speaker.isBlank() ? UiI18n.t("Anlatıcı", "Narrator") : speaker,
                "",
                phase == DramaticArcEngine.ActPhase.CLIMAX ? CameraPreset.LOW_ANGLE_CRISIS : CameraPreset.WIDE_ESTABLISHING,
                mood,
                establishing,
                "",
                2600
        ));
        autoBeats.add(new SceneBeat(
                speaker == null || speaker.isBlank() ? UiI18n.t("Anlatıcı", "Narrator") : speaker,
                "",
                crisisLevel >= 0.55 ? CameraPreset.DRAMATIC_PUSH_IN : CameraPreset.SPEAKER_CLOSEUP,
                mood,
                resolvedText,
                UiI18n.t("Karar bekleniyor.", "Awaiting your decision."),
                4200
        ));
        return new DirectedScene(eventId == null ? "auto" : eventId, ch, phase, backdrop, autoBeats, callback);
    }

    public static SceneBeat buildPostDecisionReactionBeat(String chapterId, String eventId, String speaker,
                                                        String chosenPosture, int trustDelta, Integer currentTrust,
                                                        double crisisLevel, Set<String> activeFlags) {
        CharacterPsychologyEngine.CharacterReaction rx = CharacterPsychologyEngine.evaluateReaction(
                chapterId, speaker, eventId, chosenPosture, trustDelta, currentTrust, crisisLevel, activeFlags);
        CameraPreset cam = rx.mood() == CharacterPortraitCanvas.Mood.CRISIS
                ? CameraPreset.LOW_ANGLE_CRISIS
                : (rx.mood() == CharacterPortraitCanvas.Mood.TRIUMPH
                ? CameraPreset.WIDE_ESTABLISHING
                : CameraPreset.COUNTER_SHOT);
        return new SceneBeat(rx.speaker(), "", cam, rx.mood(), rx.reactionLine(),
                rx.emotionalShiftNote() + "  •  " + rx.knowledgeNote(), 3200);
    }
}
