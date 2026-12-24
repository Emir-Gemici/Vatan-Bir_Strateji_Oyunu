package com.vatan.gameplay;

import java.util.List;
import java.util.Locale;

/**
 * 5 döneme uyarlanmış 3 turlu etkileşimli Diplomatik Müzakere / Kurmay Konseyi mini oyunu.
 * Oyuncu Koz (Leverage) ve Gerilim (Tension) dengesini yöneterek masa sonucunu belirler.
 */
public final class DiplomaticNegotiationEngine {
    public enum Stance {
        FIRM("Tavizsiz Duruş", "Yüksek koz (+22), ancak gerilim hızla artar (+22)."),
        DIPLOMATIC("İnce Diplomasi", "Ölçülü koz (+11) ve gerilimi yatıştırır (-10)."),
        COVERT("Gizli Koz / İstihbarat", "Gizli belgelerle etki (+15) ve gerilim riski (+12).");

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

    public record NegotiationDef(String chapterId, String title, String counterpartName, List<RoundDef> rounds) {}

    public static final class Session {
        private final NegotiationDef def;
        private int roundIndex = 0;
        private int leverage = 35;
        private int tension = 30;
        private String lastFeedback = "Masa açıldı. İlk hamlenizi seçin.";
        private boolean finished = false;
        private Outcome outcome;

        public Session(NegotiationDef def) {
            this.def = def;
        }

        public NegotiationDef getDef() { return def; }
        public int getRoundIndex() { return roundIndex; }
        public int getLeverage() { return leverage; }
        public int getTension() { return tension; }
        public String getLastFeedback() { return lastFeedback; }
        public boolean isFinished() { return finished; }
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
            };
            int baseTen = switch (stance) {
                case FIRM -> 22;
                case DIPLOMATIC -> -10;
                case COVERT -> 12;
            };
            if (round != null && round.preferredHint().equalsIgnoreCase(stance.name())) {
                baseLev += 12;
                baseTen -= 6;
                lastFeedback = "İsabetli hamle! " + def.counterpartName() + " bu argümana karşı hazırlıksız yakalandı.";
            } else {
                lastFeedback = switch (stance) {
                    case FIRM -> "Sert çıkışınız saygı uyandırdı fakat masadaki gerilimi yükseltti.";
                    case DIPLOMATIC -> "Ölçülü üslubunuz tansiyonu düşürdü ve kapıyı açık tuttu.";
                    case COVERT -> "İstihbarat notu masaya sessiz bir ağırlık koydu.";
                };
            }
            leverage = clamp(leverage + baseLev, 0, 100);
            tension = clamp(tension + baseTen + (round == null ? 0 : round.tensionShift()), 0, 100);
            roundIndex++;

            if (tension >= 95) {
                finished = true;
                outcome = Outcome.BREAKDOWN;
            } else if (roundIndex >= def.rounds().size()) {
                finished = true;
                if (leverage >= 84 && tension < 80) {
                    outcome = Outcome.TRIUMPH;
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
            case "ch1" -> new NegotiationDef("ch1", "Divan Arzuhali Müzakeresi", "Kethüda & Divan Heyeti", List.of(
                    new RoundDef("1. Tur: Sancak İdaresi", "\"Payitaht'tan gelen şikâyet mektupları hakkında ne buyurursunuz?\"", 6, "DIPLOMATIC"),
                    new RoundDef("2. Tur: Ocak Disiplini", "\"Yeniçerilerin adınıza tezahürat yaptığı konuşuluyor...\"", 10, "COVERT"),
                    new RoundDef("3. Tur: Padişaha Sadakat", "\"Divan mührüne itimat edilecekse son sözünüz nedir?\"", 4, "FIRM")
            ));
            case "ch2" -> new NegotiationDef("ch2", "Büyük Devletler Denge Masası", "Avrupa Elçiler Heyeti", List.of(
                    new RoundDef("1. Tur: Dış Borç & Gümrük", "\"Düyûn-ı Umûmiye şartlarında ek teminat talep ediyoruz.\"", 8, "DIPLOMATIC"),
                    new RoundDef("2. Tur: Demiryolu İmtiyazı", "\"Hattın geçiş güzergâhı başka başkentleri rahatsız ediyor.\"", 10, "COVERT"),
                    new RoundDef("3. Tur: Toprak Bütünlüğü", "\"Müzakere tıkanırsa filolarımız açık denizde bekliyor.\"", 8, "FIRM")
            ));
            case "ch3" -> new NegotiationDef("ch3", "Harbiye İttifak & Lojistik Konseyi", "Müttefik Askerî Heyet", List.of(
                    new RoundDef("1. Tur: Cephane & Kömür", "\"Demiryolu önceliğini Batı cephesine devretmemiz isteniyor.\"", 8, "FIRM"),
                    new RoundDef("2. Tur: Boğazlar Komutası", "\"Çanakkale tahkimatında ortak karar mekanizması öneriliyor.\"", 10, "COVERT"),
                    new RoundDef("3. Tur: Savaş Hedefleri", "\"İaşe ve ordu morali kritik eşiğe yaklaştı.\"", 6, "DIPLOMATIC")
            ));
            case "ch4" -> new NegotiationDef("ch4", "Doğu Hududu Diplomasi Masası", "Sınır Ateşkes Heyeti", List.of(
                    new RoundDef("1. Tur: Kars & Sarıkamış Hattı", "\"Silahların derhal teslim edilip sınır dışına çekilmeniz talep ediliyor.\"", 8, "FIRM"),
                    new RoundDef("2. Tur: Demiryolu & Yetimhaneler", "\"Kış yaklaşırken ikmal ve sivil güvenlik teminatı gerekiyor.\"", 6, "DIPLOMATIC"),
                    new RoundDef("3. Tur: İstihbarat Raporları", "\"Cephe gerisindeki hareketlilik masada koz olarak açıldı.\"", 10, "COVERT")
            ));
            case "ch5" -> new NegotiationDef("ch5", "Tugay Gece Harekât Koordinasyonu", "Ankara & Bölge Kurmayları", List.of(
                    new RoundDef("1. Tur: Yüksek Rakım İntikali", "\"Kış fırtınasında hava desteği sınırlı kalabilir.\"", 8, "COVERT"),
                    new RoundDef("2. Tur: Lojistik & Sağlık", "\"İleri üs bölgelerine kesintisiz mühimmat hattı şart.\"", 6, "DIPLOMATIC"),
                    new RoundDef("3. Tur: Operasyon İradesi", "\"Kaya geçitlerini tutmadan geri çekilme düşünülemez.\"", 8, "FIRM")
            ));
            default -> forChapter("ch1");
        };
    }

    public static Session startSession(String chapterId) {
        return new Session(forChapter(chapterId));
    }
}
