package com.vatan.gameplay;

import com.vatan.ui.UiI18n;

import java.util.List;
import java.util.Locale;

/**
 * Her dönemin kendi tarihî ruhuna uygun, kısa ve anlamlı etkileşimli taktik/kurmay
 * mini oyunu (Dispatch Challenge). Oyuncunun metin okuma ritmini kırıp kaynak,
 * zaman ve itibar arasında gerçek tercih yaptırır.
 */
public final class EraDispatchChallengeEngine {

    public record Option(String label, String detail, int cpDelta, int trustDelta, int regionDelta, int resourceCost, String resultText) {}

    public record Challenge(String chapterId, String title, String briefing, List<Option> options) {}

    private EraDispatchChallengeEngine() {
    }

    public static Challenge forChapter(String chapterId) {
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        boolean en = UiI18n.isEnglish();
        return switch (ch) {
            case "ch1" -> new Challenge("ch1",
                    en ? "Forged Seal & Cipher Audit" : "Sahte Mühür & Ulak Denetimi",
                    en ? "An unsealed letter bearing an imitation imperial tugra reached the Amasya posthouse. How do you audit the wax and ink?"
                       : "Amasya menzilhanesine taklit tuğra taşıyan şüpheli bir mektup ulaştı. Mührü ve mürekkebi nasıl denetlersiniz?",
                    List.of(
                            new Option(en ? "Call Master Calligrapher" : "Hattat & Nişancı Bilirkişi Çağır",
                                    en ? "Slow, transparent verification (+trust, +1 CP, -1 resource cost)" : "Şeffaf teknik inceleme (+güven, +1 Emir, 1 kaynak maliyeti)",
                                    1, 7, 1, 1,
                                    en ? "The master spots a forged ink blend; your fairness calms the council despite delay costs."
                                       : "Hattat, sahte mürekkep karışımını tespit etti; gecikme maliyetine rağmen divanda güven arttı."),
                            new Option(en ? "Detain Couriers Quietly" : "Ulakları Sessizce Sorguya Al",
                                    en ? "Fast intel (+region), slight trust strain" : "Hızlı istihbarat (+bölge), güven riski",
                                    0, -5, 4, 0,
                                    en ? "You trace the relay house quickly, though palace whispers grow wary."
                                       : "Menzil ağındaki iz hızlıca bulundu; ancak saraydaki fısıltılar tedirginleşti."),
                            new Option(en ? "Seal & Forward to Istanbul" : "Mühürleyip Payitaht'a İlet",
                                    en ? "High legitimacy (+10 trust), loses tactical initiative" : "Yüksek meşruiyet (+10 güven), saha inisiyatifi azalır",
                                    0, 10, 0, 1,
                                    en ? "The Sultan notes your candor, though rivals gain time to prepare."
                                       : "Padişah açıklığınızı takdir etti; fakat rakipleriniz zaman kazandı.")
                    ));
            case "ch2" -> new Challenge("ch2",
                    en ? "Yıldız Telegraph Triage" : "Yıldız Telgraf Odası Önceliklendirme",
                    en ? "Three urgent coded dispatches arrive simultaneously from Balkans, Yemen, and London. Which line gets priority bandwidth?"
                       : "Aynı anda Balkanlar, Yemen ve Londra sefaretinden üç şifreli telgraf geldi. Öncelik hangi hatta verilsin?",
                    List.of(
                            new Option(en ? "London Debt & Press Desk" : "Londra Sefareti & Maliye Hattı",
                                    en ? "+trust, +1 CP (front alert delayed, -1 resource)" : "+güven, +1 Emir (cephe alarmı gecikir, 1 kaynak)",
                                    1, 6, -1, 1,
                                    en ? "A timely rebuttal cools foreign bond pressure overnight while border lines wait."
                                       : "Zamanında gönderilen telgraf dış mali baskıyı yatıştırdı; serhat hattı kısa süre bekledi."),
                            new Option(en ? "Balkan Garrison Alert" : "Balkan Garnizon Alarmı",
                                    en ? "+region defense, slight treasury strain" : "+bölge savunması, sınırlı maliyet",
                                    0, 2, 4, 1,
                                    en ? "Frontier units reposition before rumors can spread."
                                       : "Serhat birlikleri söylentiler yayılmadan mevzilendi."),
                            new Option(en ? "Red Sea Supply Relay" : "Kızıldeniz İkmal & Telgraf Hattı",
                                    en ? "Balanced endurance (+trust, +region)" : "Dengeli dayanıklılık (+güven, +bölge)",
                                    0, 5, 2, 0,
                                    en ? "Southern garrisons stay linked through the storm."
                                       : "Güney hatlarının haberleşme bağı kesilmeden korundu.")
                    ));
            case "ch3" -> new Challenge("ch3",
                    en ? "Single-Track Rail & Tunnel Transfer" : "Tek Hat Demiryolu & Tünel Aktarması",
                    en ? "Only one freight train can clear the Taurus mountain transfer before dawn (continuous tunnel line opened Oct 1918). Choose its cargo priority."
                       : "Şafaktan önce Toros geçidi aktarma hattından yalnızca tek bir katar geçebilecek (kesintisiz tünel Ekim 1918'de açıldı). Önceliği seçin.",
                    List.of(
                            new Option(en ? "Artillery Shells" : "Topçu Mühimmatı & Cephane",
                                    en ? "+region control, slight morale strain" : "+bölge hâkimiyeti, sivil yük artar",
                                    0, -4, 4, 0,
                                    en ? "Front batteries regain firepower for the next engagement."
                                       : "Cephe bataryaları kritik ateş gücüne kavuştu."),
                            new Option(en ? "Grain & Medical Coats" : "Tahıl, Kaput & Sıhhiye",
                                    en ? "+trust & morale, +1 CP (1 resource cost, delayed shells)" : "+güven ve moral, +1 Emir (1 kaynak, cephane gecikir)",
                                    1, 8, -1, 1,
                                    en ? "Sickbay supplies and bread lift morale across the line while guns ration shells."
                                       : "Sıhhiye ve ekmek ikmali cephede moral yükseltti; bataryalar mermi tasarrufuna gitti."),
                            new Option(en ? "Mixed Reserve Convoy" : "Karma İhtiyat Katarı",
                                    en ? "Steady balanced supply" : "Dengeli karma dağıtım",
                                    0, 4, 2, 0,
                                    en ? "Both guns and rations stay above critical shortage."
                                       : "Hem cephane hem iaşe kritik eşiğin üzerinde tutuldu.")
                    ));
            case "ch4" -> new Challenge("ch4",
                    en ? "Erzurum Winter Coal & Orphanage Ledger" : "Erzurum Kışı: Kömür & Yetimhane Dengesi",
                    en ? "Sub-zero wind sweeps Erzurum. Allocate the week's limited coal shipment between depot rails and orphanage stoves."
                       : "Erzurum'da sıfırın altında ayaz başladı. Haftalık sınırlı kömürü demiryolu deposu ile yetimhane sobaları arasında paylaştırın.",
                    List.of(
                            new Option(en ? "Prioritize Orphanage Stoves" : "Yetimhane & Okul Sobalarına Öncelik",
                                    en ? "+10 trust, +1 CP via volunteers (1 rail cost)" : "+10 güven, gönüllü halk desteğiyle +1 Emir (1 ikmal maliyeti)",
                                    1, 10, -1, 1,
                                    en ? "Warm classrooms unite the city; volunteers haul timber though rail departures slow briefly."
                                       : "Sıcak sınıflar şehri kenetledi; gönüllüler destek verdi ancak tren kalkışları kısa süre yavaşladı."),
                            new Option(en ? "Prioritize Rail Locomotives" : "Tren Lokomotiflerine Öncelik",
                                    en ? "+4 region logistics, slight civic strain" : "+4 bölge lojistiği, sivil tepki riski",
                                    0, -5, 4, 0,
                                    en ? "Munitions reach Kars on schedule despite freezing gusts."
                                       : "Mühimmat dondurucu rüzgâra rağmen Kars'a tam vaktinde ulaştı."),
                            new Option(en ? "Strict 50/50 Rationing" : "Eşit Yarı Yarıya Paylaşım",
                                    en ? "Fair steady outcome" : "Adil ve dengeli çözüm",
                                    0, 4, 2, 0,
                                    en ? "No school freezes and the supply train departs at reduced speed."
                                       : "Okullar soğukta kalmadı; ikmal treni kontrollü hızla yola çıktı.")
                    ));
            default -> new Challenge("ch5",
                    en ? "Alpine Weather & Helipad Window" : "Yüksek İrtifa Hava & Helipad Penceresi",
                    en ? "Fog is closing over Cilo ridges. Decide when to launch the Sikorsky supply & medevac flight."
                       : "Cilo sırtlarında sis hızla çöküyor. İkmal ve tahliye helikopteri penceresine karar verin.",
                    List.of(
                            new Option(en ? "Hold for 45-Minute Clear Gap" : "45 Dakikalık Görüş Açıklığını Bekle",
                                    en ? "Safe flight (+trust, +1 CP, -1 momentum/cost)" : "Emniyetli uçuş (+güven, +1 Emir, 1 kaynak/zaman bedeli)",
                                    1, 7, -1, 1,
                                    en ? "The ridge clears briefly; crew completes drop cleanly though forward tempo waits."
                                       : "Sis kısa süreliğine dağıldı; ikmal emniyetle tamamlandı fakat ileri tempo kısa süre bekledi."),
                            new Option(en ? "Launch Immediate Night Sortie" : "Hemen Gece İntikalini Başlat",
                                    en ? "High tactical tempo (+region), high crew risk" : "Yüksek tempo (+bölge), yüksek risk",
                                    0, -6, 4, 0,
                                    en ? "Cargo drops on target, though pilots report severe wind shear."
                                       : "İkmal hedefe indi; ancak ekip sert türbülans ve risk raporladı."),
                            new Option(en ? "Switch to Ground Mule Convoy" : "Karanlıkta Yaya/Katar İkmalini Seç",
                                    en ? "Zero air risk, balanced patience" : "Sıfır hava riski, sabırlı çözüm",
                                    0, 3, 2, 0,
                                    en ? "Ground teams reach the pass safely before dawn."
                                       : "Yaya timleri şafaktan önce geçide emniyetle ulaştı.")
                    ));
        };
    }
}
