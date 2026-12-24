package com.vatan.gameplay;

import java.util.List;
import java.util.Locale;

/**
 * 5 döneme uyarlanmış, kişilik sahibi rakipler, önceki güven etkisi,
 * uyarlanabilir spam-karşıtı karşı hamleler ve 4. stratejik taviz seçeneği içeren
 * etkileşimli Diplomatik Müzakere / Kurmay Konseyi motoru.
 */
public final class DiplomaticNegotiationEngine {
    public enum CounterpartPersonality {
        PRAGMATIC_BUREAUCRAT("Pragmatik Devlet Adamı", "Disiplin ve kanıt karşısında esner; sert tehditlere mesafelidir."),
        IMPERIAL_DIPLOMAT("İmparatorluk Diplomatı", "Denge ve incelikli sözlere açıktır; aynı tavrı üst üste okur."),
        MILITARY_HARDLINER("Sert Kurmay Heyeti", "Net irade bekler; arka arkaya tavizleri zayıflık sayar."),
        CAUTIOUS_ENVOY("Temkinli Sınır Heyeti", "Güven inşa edilince anlaşır; belirsizlikte gerilim tırmanır."),
        FIELD_COMMANDER("Saha Kurmayları", "Lojistik ve istihbarat verisine değer verir; ezber söylemi fark eder.");

        private final String label;
        private final String trait;

        CounterpartPersonality(String label, String trait) {
            this.label = label;
            this.trait = trait;
        }

        public String getLabel() { return label; }
        public String getTrait() { return trait; }
    }

    public enum Stance {
        FIRM("Tavizsiz Duruş", "Yüksek koz (+22), ancak gerilim hızla artar (+22)."),
        DIPLOMATIC("İnce Diplomasi", "Ölçülü koz (+11) ve gerilimi yatıştırır (-10)."),
        COVERT("Gizli Koz / İstihbarat", "Gizli belgelerle etki (+15) ve gerilim riski (+12)."),
        CONCESSION_OFFER("Stratejik Taviz Sun", "Gerilimi hızla düşürür (-18), koz (+14); itibar/kaynak bedeli taşır.");

        private final String label;
        private final String description;

        Stance(String label, String description) {
            this.label = label;
            this.description = description;
        }

        public String getLabel() { return label; }
        public String getDescription() { return description; }
    }

    public enum Outcome {
        TRIUMPH("TARİHÎ ZAFER", "Müzakere masasında üstünlük sağladınız; sivil ve askerî kayıplar en aza indi."),
        STRATEGIC_CONCESSION("STRATEJİK TAVİZLİ ANLAŞMA", "Masa kurtuldu ve çatışma önlendi; ancak verilen kaynak/itibar tavizi ileride hatırlanacaktır."),
        COMPROMISE("ONURLU UZLAŞI", "Ağır taviz vermeden dengeyi korudunuz; bazı talepler zamana yayıldı."),
        BREAKDOWN("MASA DAĞILDI", "Gerilim tırmandı; karşı taraf geri adım atmadı ve sivil-ekonomik baskı arttı.");

        private final String title;
        private final String summary;

        Outcome(String title, String summary) {
            this.title = title;
            this.summary = summary;
        }

        public String getTitle() { return title; }
        public String getSummary() { return summary; }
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
                    "Mevcut düzeni ve kendi çıkarlarını en az riskle korumak.", rounds);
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
        private String lastFeedback = "Masa açıldı. İlk hamlenizi seçin.";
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
                this.lastFeedback = def.counterpartName() + " önceki güveniniz nedeniyle masaya yapıcı oturuyor.";
            } else if (initialTrust <= -20) {
                this.lastFeedback = def.counterpartName() + " önceki kararlarınızdan dolayı gergin ve kuşkulu.";
            } else if (preparedFrontBonus) {
                this.lastFeedback = "Önceden tahkim edilen cephe sayesinde eliniz masada daha güçlü!";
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
                lastFeedback = def.counterpartName() + " aynı üslubu bekliyordu ve karşı hamle geliştirdi! (Etki yarıya indi, gerilim +" + penalty + ")";
            } else {
                repeatCount = 0;
                if (round != null && round.preferredHint().toUpperCase(Locale.ROOT).equals(stance.name())) {
                    baseLev += 12;
                    baseTen -= 6;
                    lastFeedback = "İsabetli hamle! " + def.counterpartName() + " bu argümana karşı hazırlıksız yakalandı.";
                } else {
                    lastFeedback = switch (stance) {
                        case FIRM -> "Sert çıkışınız saygı uyandırdı fakat masadaki gerilimi yükseltti.";
                        case DIPLOMATIC -> "Ölçülü üslubunuz tansiyonu düşürdü ve kapıyı açık tuttu.";
                        case COVERT -> "İstihbarat notu masaya sessiz bir ağırlık koydu.";
                        case CONCESSION_OFFER -> "Kaynak/itibar tavizi masadaki öfkeyi yatıştırdı ancak ileride hatırlanacaktır.";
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
        return switch (id) {
            case "ch1" -> new NegotiationDef("ch1", "Divan Arzuhali Müzakeresi", "Kethüda & Divan Heyeti",
                    CounterpartPersonality.PRAGMATIC_BUREAUCRAT,
                    "Payitaht'ın mühür otoritesini korurken sancaktaki huzuru sağlamak.",
                    List.of(
                            new RoundDef("1. Tur: Sancak İdaresi", "\"Payitaht'tan gelen şikâyet mektupları hakkında ne buyurursunuz?\"", 6, "DIPLOMATIC"),
                            new RoundDef("2. Tur: Ocak Disiplini", "\"Yeniçerilerin adınıza tezahürat yaptığı konuşuluyor...\"", 10, "COVERT"),
                            new RoundDef("3. Tur: Padişaha Sadakat", "\"Divan mührüne itimat edilecekse son sözünüz nedir?\"", 4, "FIRM")
                    ));
            case "ch2" -> new NegotiationDef("ch2", "Büyük Devletler Denge Masası", "Avrupa Elçiler Heyeti",
                    CounterpartPersonality.IMPERIAL_DIPLOMAT,
                    "Osmanlı dış borcu ve demiryolu imtiyazları üzerinden kendi başkentlerine avantaj elde etmek.",
                    List.of(
                            new RoundDef("1. Tur: Dış Borç & Gümrük", "\"Düyûn-ı Umûmiye şartlarında ek teminat talep ediyoruz.\"", 8, "DIPLOMATIC"),
                            new RoundDef("2. Tur: Demiryolu İmtiyazı", "\"Hattın geçiş güzergâhı başka başkentleri rahatsız ediyor.\"", 10, "COVERT"),
                            new RoundDef("3. Tur: Toprak Bütünlüğü", "\"Müzakere tıkanırsa filolarımız açık denizde bekliyor.\"", 8, "FIRM")
                    ));
            case "ch3" -> new NegotiationDef("ch3", "Harbiye İttifak & Lojistik Konseyi", "Müttefik Askerî Heyet",
                    CounterpartPersonality.MILITARY_HARDLINER,
                    "Demiryolu ve Boğaz komuta önceliğini ortak cephe ihtiyaçlarına göre biçimlendirmek.",
                    List.of(
                            new RoundDef("1. Tur: Cephane & Kömür", "\"Demiryolu önceliğini Batı cephesine devretmemiz isteniyor.\"", 8, "FIRM"),
                            new RoundDef("2. Tur: Boğazlar Komutası", "\"Çanakkale tahkimatında ortak karar mekanizması öneriliyor.\"", 10, "COVERT"),
                            new RoundDef("3. Tur: Savaş Hedefleri", "\"İaşe ve ordu morali kritik eşiğe yaklaştı.\"", 6, "DIPLOMATIC")
                    ));
            case "ch4" -> new NegotiationDef("ch4", "Doğu Hududu Diplomasi Masası", "Sınır Ateşkes Heyeti",
                    CounterpartPersonality.CAUTIOUS_ENVOY,
                    "Doğu sınırında fiilî durumu diplomasi masasında tescil ettirmek.",
                    List.of(
                            new RoundDef("1. Tur: Kars & Sarıkamış Hattı", "\"Fiilî sınır çizgisinin geri çekilip çekilmeyeceğini ve tarafsız bölge şartlarını sormaya geldik.\"", 8, "FIRM"),
                            new RoundDef("2. Tur: Demiryolu & Yetimhaneler", "\"Kış yaklaşırken ikmal ve sivil güvenlik teminatı gerekiyor.\"", 6, "DIPLOMATIC"),
                            new RoundDef("3. Tur: İstihbarat Raporları", "\"Cephe gerisindeki hareketlilik masada koz olarak açıldı.\"", 10, "COVERT")
                    ));
            case "ch5" -> new NegotiationDef("ch5", "Tugay Gece Harekât Koordinasyonu", "Ankara & Bölge Kurmayları",
                    CounterpartPersonality.FIELD_COMMANDER,
                    "Yüksek rakım kış koşullarında birlik güvenliğini ve harekât temposunu dengelemek.",
                    List.of(
                            new RoundDef("1. Tur: Yüksek Rakım İntikali", "\"Kış fırtınasında hava desteği sınırlı; keşif ve istihbarat raporları nasıl değerlendirilecek?\"", 8, "COVERT"),
                            new RoundDef("2. Tur: Lojistik & Sağlık", "\"İleri üs bölgelerine kesintisiz mühimmat hattı şart.\"", 6, "DIPLOMATIC"),
                            new RoundDef("3. Tur: Operasyon İradesi", "\"Kaya geçitlerini tutmadan geri çekilme düşünülemez.\"", 8, "FIRM")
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
