package com.vatan.gameplay;

import com.vatan.ui.UiI18n;

import java.util.List;
import java.util.Locale;

/**
 * 5 döneme uyarlanmış, kişilik sahibi rakipler, önceki güven etkisi,
 * uyarlanabilir spam-karşıtı karşı hamleler ve 4. stratejik taviz seçeneği içeren
 * etkileşimli Diplomatik Müzakere / Kurmay Konseyi motoru.
 * TR / EN dilleri dinamik olarak UiI18n üzerinden sunulur.
 */
public final class DiplomaticNegotiationEngine {
    public enum CounterpartPersonality {
        PRAGMATIC_BUREAUCRAT("Pragmatik Devlet Adamı", "Disiplin ve kanıt karşısında esner; sert tehditlere mesafelidir.",
                "Pragmatic Statesman", "Yields to discipline and evidence; wary of blunt threats."),
        IMPERIAL_DIPLOMAT("İmparatorluk Diplomatı", "Denge ve incelikli sözlere açıktır; aynı tavrı üst üste okur.",
                "Imperial Diplomat", "Responsive to poise and nuance; quickly reads repeated tactics."),
        MILITARY_HARDLINER("Sert Kurmay Heyeti", "Net irade bekler; arka arkaya tavizleri zayıflık sayar.",
                "Hardline Staff Council", "Expects firm resolve; treats repeated concessions as weakness."),
        CAUTIOUS_ENVOY("Temkinli Sınır Heyeti", "Güven inşa edilince anlaşır; belirsizlikte gerilim tırmanır.",
                "Cautious Frontier Envoy", "Settles once trust is built; ambiguity drives tension higher."),
        FIELD_COMMANDER("Saha Kurmayları", "Lojistik ve istihbarat verisine değer verir; ezber söylemi fark eder.",
                "Field Staff", "Values logistics and intel data; spots rehearsed rhetoric fast.");

        private final String labelTr;
        private final String traitTr;
        private final String labelEn;
        private final String traitEn;

        CounterpartPersonality(String labelTr, String traitTr, String labelEn, String traitEn) {
            this.labelTr = labelTr;
            this.traitTr = traitTr;
            this.labelEn = labelEn;
            this.traitEn = traitEn;
        }

        public String getLabel() { return UiI18n.t(labelTr, labelEn); }
        public String getTrait() { return UiI18n.t(traitTr, traitEn); }
    }

    public enum Stance {
        FIRM("Tavizsiz Duruş", "Yüksek koz (+22), ancak gerilim hızla artar (+22).",
                "Firm Stance", "High leverage (+22), though tension climbs rapidly (+22)."),
        DIPLOMATIC("İnce Diplomasi", "Ölçülü koz (+11) ve gerilimi yatıştırır (-10).",
                "Subtle Diplomacy", "Measured leverage (+11) and cools tension (-10)."),
        COVERT("Gizli Koz / İstihbarat", "Gizli belgelerle etki (+15) ve gerilim riski (+12).",
                "Covert Card / Intel", "Pressure via secret dossiers (+15), with tension risk (+12)."),
        CONCESSION_OFFER("Stratejik Taviz Sun", "Gerilimi hızla düşürür (-18), koz (+14); itibar/kaynak bedeli taşır.",
                "Offer Strategic Concession", "Cuts tension sharply (-18), adds leverage (+14); carries prestige/resource cost.");

        private final String labelTr;
        private final String descriptionTr;
        private final String labelEn;
        private final String descriptionEn;

        Stance(String labelTr, String descriptionTr, String labelEn, String descriptionEn) {
            this.labelTr = labelTr;
            this.descriptionTr = descriptionTr;
            this.labelEn = labelEn;
            this.descriptionEn = descriptionEn;
        }

        public String getLabel() { return UiI18n.t(labelTr, labelEn); }
        public String getDescription() { return UiI18n.t(descriptionTr, descriptionEn); }
    }

    public enum Outcome {
        TRIUMPH("TARİHÎ ZAFER", "Müzakere masasında üstünlük sağladınız; sivil ve askerî kayıplar en aza indi.",
                "HISTORIC TRIUMPH", "You commanded the table; civilian and military losses were kept to a minimum."),
        STRATEGIC_CONCESSION("STRATEJİK TAVİZLİ ANLAŞMA", "Masa kurtuldu ve çatışma önlendi; ancak verilen kaynak/itibar tavizi ileride hatırlanacaktır.",
                "STRATEGIC CONCESSION", "The talks held and conflict was averted, though the concession given will be remembered."),
        COMPROMISE("ONURLU UZLAŞI", "Ağır taviz vermeden dengeyi korudunuz; bazı talepler zamana yayıldı.",
                "HONORABLE COMPROMISE", "You held the balance without heavy surrender; several demands were deferred."),
        BREAKDOWN("MASA DAĞILDI", "Gerilim tırmandı; karşı taraf geri adım atmadı ve sivil-ekonomik baskı arttı.",
                "TALKS COLLAPSED", "Tension boiled over; the counterpart held firm and civic-economic strain rose.");

        private final String titleTr;
        private final String summaryTr;
        private final String titleEn;
        private final String summaryEn;

        Outcome(String titleTr, String summaryTr, String titleEn, String summaryEn) {
            this.titleTr = titleTr;
            this.summaryTr = summaryTr;
            this.titleEn = titleEn;
            this.summaryEn = summaryEn;
        }

        public String getTitle() { return UiI18n.t(titleTr, titleEn); }
        public String getSummary() { return UiI18n.t(summaryTr, summaryEn); }
    }

    public record RoundDef(String title, String counterpartLine, int tensionShift, String preferredHint) {}

    public record NegotiationDef(
            String chapterId,
            String title,
            String counterpartName,
            CounterpartPersonality personality,
            String counterpartAgenda,
            List<RoundDef> rounds
    ) {
        public NegotiationDef(String chapterId, String title, String counterpartName, List<RoundDef> rounds) {
            this(chapterId, title, counterpartName, CounterpartPersonality.PRAGMATIC_BUREAUCRAT,
                    UiI18n.t("Mevcut düzeni ve kendi çıkarlarını en az riskle korumak.",
                            "Preserve existing order and their own interests at minimal risk."), rounds);
        }
    }

    public static final class Session {
        private final NegotiationDef def;
        private int roundIndex = 0;
        private int leverage = 35;
        private int tension = 30;
        private int repeatCount = 0;
        private Stance lastStance = null;
        private boolean concessionUsed = false;
        private boolean preparedFrontBonus = false;
        private final DifficultyMode difficultyMode;
        private String lastFeedback = UiI18n.t("Masa açıldı. İlk hamlenizi seçin.", "The table is open. Choose your opening move.");
        private boolean finished = false;
        private Outcome outcome;

        public Session(NegotiationDef def) {
            this(def, 0, 1, 0.5, false, DifficultyMode.BALANCED);
        }

        public Session(NegotiationDef def, int initialTrust, int commandPoints, double resourceRatio, boolean preparedFrontBonus) {
            this(def, initialTrust, commandPoints, resourceRatio, preparedFrontBonus, DifficultyMode.BALANCED);
        }

        public Session(NegotiationDef def, int initialTrust, int commandPoints, double resourceRatio, boolean preparedFrontBonus, DifficultyMode difficultyMode) {
            this.def = def;
            this.difficultyMode = difficultyMode == null ? DifficultyMode.BALANCED : difficultyMode;
            this.preparedFrontBonus = preparedFrontBonus;
            int trustShift = Math.max(-12, Math.min(12, initialTrust / 5));
            int prepLev = preparedFrontBonus ? 6 : 0;
            int prepTen = preparedFrontBonus ? -5 : 0;
            int resBonus = resourceRatio >= 0.65 ? 4 : (resourceRatio <= 0.30 ? -4 : 0);
            this.leverage = clamp(35 + trustShift + prepLev + resBonus + this.difficultyMode.getNegotiationLeverageShift() + (commandPoints >= 2 ? 3 : 0), 10, 68);
            this.tension = clamp(30 - trustShift / 2 + prepTen, 10, 65);
            if (initialTrust >= 35) {
                this.lastFeedback = UiI18n.t(
                        def.counterpartName() + " önceki güveniniz nedeniyle masaya yapıcı oturuyor.",
                        def.counterpartName() + " enters the table constructively thanks to prior trust.");
            } else if (initialTrust <= -20) {
                this.lastFeedback = UiI18n.t(
                        def.counterpartName() + " önceki kararlarınızdan dolayı gergin ve kuşkulu.",
                        def.counterpartName() + " arrives tense and wary over your earlier decisions.");
            } else if (preparedFrontBonus) {
                this.lastFeedback = UiI18n.t(
                        "Önceden tahkim edilen cephe sayesinde eliniz masada daha güçlü!",
                        "Your fortified frontier gives you a stronger hand at the table!");
            }
        }

        public NegotiationDef getDef() { return def; }
        public int getRoundIndex() { return roundIndex; }
        public int getLeverage() { return leverage; }
        public int getTension() { return tension; }
        public String getLastFeedback() { return lastFeedback; }
        public boolean isFinished() { return finished; }
        public boolean isConcessionUsed() { return concessionUsed; }
        public boolean isPreparedFrontBonus() { return preparedFrontBonus; }
        public Outcome getOutcome() { return outcome; }

        public RoundDef currentRound() {
            if (finished || roundIndex >= def.rounds().size()) return null;
            return def.rounds().get(roundIndex);
        }

        public void playStance(Stance stance) {
            if (finished || stance == null) return;
            RoundDef round = currentRound();
            int baseLev = switch (stance) {
                case FIRM -> 22;
                case DIPLOMATIC -> 11;
                case COVERT -> 15;
                case CONCESSION_OFFER -> 14;
            };
            int baseTen = switch (stance) {
                case FIRM -> 22;
                case DIPLOMATIC -> -10;
                case COVERT -> 12;
                case CONCESSION_OFFER -> -18;
            };
            if (stance == Stance.CONCESSION_OFFER) {
                concessionUsed = true;
            }
            // Kişiliğe bağlı tepki katsayıları
            switch (def.personality()) {
                case PRAGMATIC_BUREAUCRAT -> {
                    if (stance == Stance.FIRM) baseTen += 4;
                    if (stance == Stance.DIPLOMATIC) baseLev += 2;
                }
                case IMPERIAL_DIPLOMAT -> {
                    if (stance == Stance.COVERT) baseLev += 2;
                    if (stance == Stance.FIRM) baseTen += 3;
                }
                case MILITARY_HARDLINER -> {
                    if (stance == Stance.CONCESSION_OFFER) baseTen += 4;
                    if (stance == Stance.FIRM) baseLev += 2;
                }
                case CAUTIOUS_ENVOY -> {
                    if (stance == Stance.DIPLOMATIC) baseTen -= 3;
                    if (stance == Stance.COVERT) baseTen += 3;
                }
                case FIELD_COMMANDER -> {
                    if (stance == Stance.COVERT) baseLev += 2;
                    if (stance == Stance.DIPLOMATIC) baseLev += 1;
                }
            }

            // Uyarlanabilir spam-karşıtı karşı hamle: aynı hamleyi üst üste yapmak etkisini yarıya indirir ve cezayı artırır!
            boolean adapted = (lastStance == stance);
            if (adapted) {
                repeatCount++;
                int penalty = difficultyMode.getNegotiationRepeatTension() * repeatCount;
                baseLev = Math.max(2, baseLev / 2);
                baseTen += penalty;
                lastFeedback = UiI18n.t(
                        def.counterpartName() + " aynı üslubu bekliyordu ve karşı hamle geliştirdi! (Etki yarıya indi, gerilim +" + penalty + ")",
                        def.counterpartName() + " anticipated the same approach and countered! (Leverage halved, tension +" + penalty + ")");
            } else {
                repeatCount = 0;
                if (round != null && round.preferredHint().toUpperCase(Locale.ROOT).equals(stance.name())) {
                    baseLev += 7;
                    baseTen -= 3;
                    lastFeedback = UiI18n.t(
                            "İsabetli hamle! " + def.counterpartName() + " bu argümana karşı hazırlıksız yakalandı.",
                            "Sharp move! " + def.counterpartName() + " was caught off guard by that argument.");
                } else {
                    lastFeedback = switch (stance) {
                        case FIRM -> UiI18n.t(
                                "Sert çıkışınız saygı uyandırdı fakat masadaki gerilimi yükseltti.",
                                "Your forceful line drew respect, though tension climbed across the table.");
                        case DIPLOMATIC -> UiI18n.t(
                                "Ölçülü üslubunuz tansiyonu düşürdü ve kapıyı açık tuttu.",
                                "Your measured tone eased tension and kept the door open.");
                        case COVERT -> UiI18n.t(
                                "İstihbarat notu masaya sessiz bir ağırlık koydu.",
                                "The intelligence dossier laid a quiet weight upon the table.");
                        case CONCESSION_OFFER -> UiI18n.t(
                                "Kaynak/itibar tavizi masadaki öfkeyi yatıştırdı ancak ileride hatırlanacaktır.",
                                "The concession calmed tempers for now, though it will not be forgotten later.");
                    };
                }
            }
            lastStance = stance;

            leverage = clamp(leverage + baseLev, 0, 100);
            tension = clamp(tension + baseTen + (round == null ? 0 : round.tensionShift()), 0, 100);
            roundIndex++;

            if (tension >= 95) {
                finished = true;
                outcome = Outcome.BREAKDOWN;
            } else if (roundIndex >= def.rounds().size()) {
                finished = true;
                if (leverage >= 84 && tension < 80 && !concessionUsed) {
                    outcome = Outcome.TRIUMPH;
                } else if (concessionUsed && leverage >= 64 && tension < 88) {
                    outcome = Outcome.STRATEGIC_CONCESSION;
                } else if (leverage >= 56 && tension < 92) {
                    outcome = Outcome.COMPROMISE;
                } else {
                    outcome = Outcome.BREAKDOWN;
                }
            }
        }

        private static int clamp(int v, int min, int max) {
            return Math.max(min, Math.min(max, v));
        }
    }

    private DiplomaticNegotiationEngine() {}

    public static NegotiationDef forChapter(String chapterId) {
        String id = chapterId == null ? "ch1" : chapterId.toLowerCase(Locale.ROOT);
        boolean en = UiI18n.isEnglish();
        return switch (id) {
            case "ch1" -> new NegotiationDef("ch1",
                    en ? "Imperial Divan Petition Talks" : "Divan Arzuhali Müzakeresi",
                    en ? "Steward & Divan Delegation" : "Kethüda & Divan Heyeti",
                    CounterpartPersonality.PRAGMATIC_BUREAUCRAT,
                    en ? "Preserve the capital's sealed authority while keeping order in the province."
                       : "Payitaht'ın mühür otoritesini korurken sancaktaki huzuru sağlamak.",
                    List.of(
                            new RoundDef(
                                    en ? "Round 1: Provincial Rule" : "1. Tur: Sancak İdaresi",
                                    en ? "\"What answer do you give to the petitions arriving from the capital?\""
                                       : "\"Payitaht'tan gelen şikâyet mektupları hakkında ne buyurursunuz?\"",
                                    6, "DIPLOMATIC"),
                            new RoundDef(
                                    en ? "Round 2: Janissary Discipline" : "2. Tur: Ocak Disiplini",
                                    en ? "\"Word spreads that the Janissaries cheer in your name...\""
                                       : "\"Yeniçerilerin adınıza tezahürat yaptığı konuşuluyor...\"",
                                    10, "COVERT"),
                            new RoundDef(
                                    en ? "Round 3: Oath to the Sultan" : "3. Tur: Padişaha Sadakat",
                                    en ? "\"If the Divan seal is to be trusted, what is your final word?\""
                                       : "\"Divan mührüne itimat edilecekse son sözünüz nedir?\"",
                                    4, "FIRM")
                    ));
            case "ch2" -> new NegotiationDef("ch2",
                    en ? "Great Powers Balance Table" : "Büyük Devletler Denge Masası",
                    en ? "European Ambassadors' Delegation" : "Avrupa Elçiler Heyeti",
                    CounterpartPersonality.IMPERIAL_DIPLOMAT,
                    en ? "Secure advantage for their own capitals via Ottoman debt and railway concessions."
                       : "Osmanlı dış borcu ve demiryolu imtiyazları üzerinden kendi başkentlerine avantaj elde etmek.",
                    List.of(
                            new RoundDef(
                                    en ? "Round 1: Debt & Customs" : "1. Tur: Dış Borç & Gümrük",
                                    en ? "\"We require additional guarantees under the Public Debt framework.\""
                                       : "\"Düyûn-ı Umûmiye şartlarında ek teminat talep ediyoruz.\"",
                                    8, "DIPLOMATIC"),
                            new RoundDef(
                                    en ? "Round 2: Railway Concession" : "2. Tur: Demiryolu İmtiyazı",
                                    en ? "\"The proposed alignment alarms rival capitals.\""
                                       : "\"Hattın geçiş güzergâhı başka başkentleri rahatsız ediyor.\"",
                                    10, "COVERT"),
                            new RoundDef(
                                    en ? "Round 3: Territorial Integrity" : "3. Tur: Toprak Bütünlüğü",
                                    en ? "\"Should talks stall, our squadrons remain in open waters.\""
                                       : "\"Müzakere tıkanırsa filolarımız açık denizde bekliyor.\"",
                                    8, "FIRM")
                    ));
            case "ch3" -> new NegotiationDef("ch3",
                    en ? "War Ministry Alliance & Logistics Council" : "Harbiye İttifak & Lojistik Konseyi",
                    en ? "Allied Military Mission" : "Müttefik Askerî Heyet",
                    CounterpartPersonality.MILITARY_HARDLINER,
                    en ? "Align rail priority and Straits command with shared front demands."
                       : "Demiryolu ve Boğaz komuta önceliğini ortak cephe ihtiyaçlarına göre biçimlendirmek.",
                    List.of(
                            new RoundDef(
                                    en ? "Round 1: Shells & Coal" : "1. Tur: Cephane & Kömür",
                                    en ? "\"Rail priority is requested for the Western theater.\""
                                       : "\"Demiryolu önceliğini Batı cephesine devretmemiz isteniyor.\"",
                                    8, "FIRM"),
                            new RoundDef(
                                    en ? "Round 2: Command of the Straits" : "2. Tur: Boğazlar Komutası",
                                    en ? "\"Joint decision-making is proposed for the Dardanelles forts.\""
                                       : "\"Çanakkale tahkimatında ortak karar mekanizması öneriliyor.\"",
                                    10, "COVERT"),
                            new RoundDef(
                                    en ? "Round 3: War Aims" : "3. Tur: Savaş Hedefleri",
                                    en ? "\"Grain reserves and army morale are nearing a breaking point.\""
                                       : "\"İaşe ve ordu morali kritik eşiğe yaklaştı.\"",
                                    6, "DIPLOMATIC")
                    ));
            case "ch4" -> new NegotiationDef("ch4",
                    en ? "Eastern Frontier Diplomacy Table" : "Doğu Hududu Diplomasi Masası",
                    en ? "Border Armistice Delegation" : "Sınır Ateşkes Heyeti",
                    CounterpartPersonality.CAUTIOUS_ENVOY,
                    en ? "Codify realities on the eastern border through a binding diplomatic settlement."
                       : "Doğu sınırında fiilî durumu diplomasi masasında tescil ettirmek.",
                    List.of(
                            new RoundDef(
                                    en ? "Round 1: Kars & Sarıkamış Line" : "1. Tur: Kars & Sarıkamış Hattı",
                                    en ? "\"We came to ask about the boundary line and neutral-zone terms.\""
                                       : "\"Fiilî sınır çizgisinin geri çekilip çekilmeyeceğini ve tarafsız bölge şartlarını sormaya geldik.\"",
                                    8, "FIRM"),
                            new RoundDef(
                                    en ? "Round 2: Rail & Orphanages" : "2. Tur: Demiryolu & Yetimhaneler",
                                    en ? "\"With winter coming, supply and civilian safety guarantees are vital.\""
                                       : "\"Kış yaklaşırken ikmal ve sivil güvenlik teminatı gerekiyor.\"",
                                    6, "DIPLOMATIC"),
                            new RoundDef(
                                    en ? "Round 3: Intelligence Reports" : "3. Tur: İstihbarat Raporları",
                                    en ? "\"Activity behind the line has been laid on the table as leverage.\""
                                       : "\"Cephe gerisindeki hareketlilik masada koz olarak açıldı.\"",
                                    10, "COVERT")
                    ));
            case "ch5" -> new NegotiationDef("ch5",
                    en ? "Brigade Night Operations Coordination" : "Tugay Gece Harekât Koordinasyonu",
                    en ? "Ankara & Regional Staff" : "Ankara & Bölge Kurmayları",
                    CounterpartPersonality.FIELD_COMMANDER,
                    en ? "Balance unit safety and operational tempo under high-altitude winter strain."
                       : "Yüksek rakım kış koşullarında birlik güvenliğini ve harekât temposunu dengelemek.",
                    List.of(
                            new RoundDef(
                                    en ? "Round 1: High-Altitude March" : "1. Tur: Yüksek Rakım İntikali",
                                    en ? "\"Air cover is limited in the storm; how will recon reports guide us?\""
                                       : "\"Kış fırtınasında hava desteği sınırlı; keşif ve istihbarat raporları nasıl değerlendirilecek?\"",
                                    8, "COVERT"),
                            new RoundDef(
                                    en ? "Round 2: Logistics & Medical" : "2. Tur: Lojistik & Sağlık",
                                    en ? "\"Uninterrupted ammunition flow to forward bases is essential.\""
                                       : "\"İleri üs bölgelerine kesintisiz mühimmat hattı şart.\"",
                                    6, "DIPLOMATIC"),
                            new RoundDef(
                                    en ? "Round 3: Operational Resolve" : "3. Tur: Operasyon İradesi",
                                    en ? "\"Pulling back before securing the ridge passes is out of the question.\""
                                       : "\"Kaya geçitlerini tutmadan geri çekilme düşünülemez.\"",
                                    8, "FIRM")
                    ));
            default -> forChapter("ch1");
        };
    }

    public static Session startSession(String chapterId) {
        return new Session(forChapter(chapterId));
    }

    public static Session startSession(String chapterId, int initialTrust, int commandPoints, double resourceRatio, boolean preparedFrontBonus) {
        return new Session(forChapter(chapterId), initialTrust, commandPoints, resourceRatio, preparedFrontBonus, DifficultyMode.BALANCED);
    }

    public static Session startSession(String chapterId, int initialTrust, int commandPoints, double resourceRatio, boolean preparedFrontBonus, DifficultyMode mode) {
        return new Session(forChapter(chapterId), initialTrust, commandPoints, resourceRatio, preparedFrontBonus, mode);
    }
}
