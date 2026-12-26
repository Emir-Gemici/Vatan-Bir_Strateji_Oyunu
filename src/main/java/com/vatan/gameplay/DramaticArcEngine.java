package com.vatan.gameplay;

import java.util.Locale;
import java.util.Optional;

/**
 * 6 perdeli dramatik yapı (Açılış -> Bağ Kurma -> Yükselen Gerilim -> Kırılma Noktası -> Doruk -> Epilog),
 * sakin karakter bağ anları ve "başarısızlıktan da anlamlı hikâye üretme" motoru.
 */
public final class DramaticArcEngine {

    public enum ActPhase {
        OPENING("1. Perde: Açılış", "Act 1: Opening", 0.28),
        BONDING("2. Perde: Bağ Kurma", "Act 2: Bonding", 0.42),
        RISING_TENSION("3. Perde: Yükselen Gerilim", "Act 3: Rising Tension", 0.62),
        TURNING_POINT("4. Perde: Kırılma Noktası", "Act 4: Turning Point", 0.80),
        CLIMAX("5. Perde: Doruk & Sonuç", "Act 5: Climax & Resolution", 0.96),
        EPILOGUE("6. Perde: Epilog", "Act 6: Epilogue", 0.50);

        private final String label;
        private final String labelEn;
        private final double baseTension;

        ActPhase(String label, String labelEn, double baseTension) {
            this.label = label;
            this.labelEn = labelEn;
            this.baseTension = baseTension;
        }

        public String getLabel() { return com.vatan.ui.UiI18n.isEnglish() ? labelEn : label; }
        public double getBaseTension() { return baseTension; }
    }

    public record BondingInterlude(int turn, String speaker, String title, String text) {}

    private DramaticArcEngine() {
    }

    public static ActPhase phaseForTurn(int turn, int totalTurns) {
        if (totalTurns <= 1) return ActPhase.OPENING;
        double p = Math.max(0.0, Math.min(1.0, (turn - 1) / (double) Math.max(1, totalTurns - 1)));
        if (turn == 1) return ActPhase.OPENING;
        if (turn >= totalTurns) return ActPhase.EPILOGUE;
        if (p < 0.22) return ActPhase.BONDING;
        if (p < 0.50) return ActPhase.RISING_TENSION;
        if (p < 0.78) return ActPhase.TURNING_POINT;
        return ActPhase.CLIMAX;
    }

    public static Optional<BondingInterlude> bondingInterludeFor(String chapterId, int turn) {
        if (chapterId == null) return Optional.empty();
        String ch = chapterId.trim().toLowerCase(Locale.ROOT);
        return switch (ch) {
            case "ch1" -> switch (turn) {
                case 5 -> Optional.of(new BondingInterlude(5, "Lala Cafer Paşa", "Amasya Akşamında Çay ve Sükûnet",
                        "Yeşilırmak'ın sesi avludan duyuluyor. Lala sessizce: \"Şehzadem, devlet büyük iştir ama bir insanın kalbini soğutmadan yaşamak daha da büyüktür. Bugün nefes alın.\""));
                case 11 -> Optional.of(new BondingInterlude(11, "Taşlıcalı Yahya Bey", "Şairin Defterinden Tek Bir Beyit",
                        "Mum ışığında defterini kapatırken Yahya Bey fısıldar: \"Taht geçer, ferman sararır Şehzadem; ancak insafınızla dokunduğunuz gönüller asırlarca susmaz.\""));
                default -> Optional.empty();
            };
            case "ch2" -> switch (turn) {
                case 6 -> Optional.of(new BondingInterlude(6, "Mâbeyn Başkâtibi Süreyya Paşa", "Yıldız Bahçesinde Sessiz Saat",
                        "Gece yarısı telgraf makinesi sustuğunda Süreyya Paşa bir fincan kahve bırakır: \"Hünkârım, bütün Avrupa'nın gözü bu pencerededir; yine de sabrınız bu sarayın en sağlam kalesidir.\""));
                default -> Optional.empty();
            };
            case "ch3" -> switch (turn) {
                case 8 -> Optional.of(new BondingInterlude(8, "Talat Paşa", "Harbiye'de Bir Nefeslik Sohbet",
                        "Masadaki haritaları kenara iterken: \"Enver, tarih bize hızlı yürü dedi; ama ara sıra durup ardımıza bakmayı da unutmayalım.\""));
                default -> Optional.empty();
            };
            case "ch4" -> switch (turn) {
                case 5 -> Optional.of(new BondingInterlude(5, "Yetimhane Başöğretmeni", "Sınıf Pencerelerinden Doğan Güneş",
                        "Çocukların keman ve okuma sesleri avluya yayılır. Başöğretmen gülümser: \"Paşam, düşmanın topu bu şarkıyı susturamadı.\""));
                default -> Optional.empty();
            };
            case "ch5" -> switch (turn) {
                case 6 -> Optional.of(new BondingInterlude(6, "Kurmay Başkanı", "Ateş Başında Sessiz Gece",
                        "Kar fırtınası hafiflerken: \"Komutanım, gençler yoruldu ama birbirine yaslandıkça bu dağları aşabileceklerini görüyorlar.\""));
                default -> Optional.empty();
            };
            default -> Optional.empty();
        };
    }

    /**
     * Oyuncunun bir göstergesi kritik düşüşe geçtiğinde ceza yağdırmak yerine
     * anlatıyı zenginleştiren "başarısızlıktan hikâye çıkarma" yankısı üretir.
     */
    public static String failureRecoveryEcho(String chapterId, String weakestStatLabel, double ratio) {
        if (ratio >= 0.25 || weakestStatLabel == null || weakestStatLabel.isBlank()) return "";
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        return switch (ch) {
            case "ch1" -> "Zorlu Sınav (" + weakestStatLabel + "): Amasya'da dengeler sarsıldı; ancak bu darboğaz sadık dostlarınızın gerçek yüzünü ortaya çıkarıyor.";
            case "ch2" -> "Zorlu Sınav (" + weakestStatLabel + "): Yıldız'da kaynaklar inceldi; şimdi incelikli diplomasiyle en ağır fırtınayı atlatma vakti.";
            case "ch3" -> "Zorlu Sınav (" + weakestStatLabel + "): Cephe gerisinde yük ağırlaştı; her fedakârlık tarihin kırılma notuna işleniyor.";
            case "ch4" -> "Zorlu Sınav (" + weakestStatLabel + "): Doğu'da şartlar çetinleşti; fakat imkânsızlık içindeki dirayet Millî Mücadele'nin özünü oluşturdu.";
            case "ch5" -> "Zorlu Sınav (" + weakestStatLabel + "): Yüksek rakımda baskı arttı; zor şartlarda alınan kararlar tugay hafızasını biçimlendiriyor.";
            default -> "Zorlu Sınav (" + weakestStatLabel + "): Kriz büyürken yeni ve beklenmedik yollar açılıyor.";
        };
    }
}
