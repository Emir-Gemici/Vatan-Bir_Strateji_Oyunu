package com.vatan.gameplay;

import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 5 dönem için 3'er gerçek tarihî danışmandan oluşan, dönem anakronizmi korumalı Divan / Kurmay İstişare motoru.
 * Tavsiyeler canlı statlara, kriz seviyesine, karakter güvenine ve önceki karar bayraklarına göre üretilir.
 */
public final class AdvisorCouncil {
    public record AdvisorOpinion(String name, String role, String stance, String advice) {
    }

    private record AdvisorDef(String name, String role, String lens) {
    }

    private AdvisorCouncil() {
    }

    public static List<AdvisorOpinion> consult(HudSnapshot snapshot, String eventTitle, String[] choices) {
        return consult(snapshot, eventTitle, choices, List.of(), Map.of(), Set.of());
    }

    public static List<AdvisorOpinion> consult(HudSnapshot snapshot, String eventTitle, String[] choices, List<String> postures) {
        return consult(snapshot, eventTitle, choices, postures, Map.of(), Set.of());
    }

    public static List<AdvisorOpinion> consult(HudSnapshot snapshot, String eventTitle, String[] choices, List<String> postures,
                                                 Map<String, Integer> relationships, Set<String> flags) {
        String chapterId = (snapshot == null || snapshot.chapterId() == null) ? "ch1" : snapshot.chapterId().toLowerCase(Locale.ROOT);
        int turn = snapshot == null ? 1 : snapshot.turn();
        List<AdvisorDef> defs = advisorsFor(chapterId, turn);
        double crisis = snapshot == null ? 0.25 : snapshot.crisisLevel();
        HudSnapshot.StatSnapshot weakest = findWeakestStat(snapshot);
        int choiceCount = choices == null ? 1 : Math.max(1, choices.length);

        List<AdvisorOpinion> opinions = new ArrayList<>();
        for (int i = 0; i < defs.size(); i++) {
            AdvisorDef d = defs.get(i);
            int suggested = pickContextualChoice(d.lens, postures, choiceCount, i);
            String stance = switch (d.lens) {
                case "MILITARY" -> crisis >= 0.55 ? "Teyakkuz" : "Kararlılık";
                case "DIPLOMACY" -> "İtidal & Denge";
                case "INTELLIGENCE" -> "Teyakkuz & Sır";
                case "PEOPLE" -> "Halk & Vicdan";
                default -> "Devlet Aklı";
            };
            String advice = buildAdvice(d, weakest, crisis, eventTitle, suggested);
            if (relationships != null && !relationships.isEmpty()) {
                String advisorHaystack = WarMapLayout.normalize(d.name + " " + d.role);
                for (Map.Entry<String, Integer> e : relationships.entrySet()) {
                    if (e.getKey() == null) continue;
                    String keyNorm = WarMapLayout.normalize(e.getKey());
                    boolean matched = false;
                    for (String token : keyNorm.split("[^a-z0-9]+")) {
                        if (token.length() >= 4 && advisorHaystack.contains(token)) {
                            matched = true;
                            break;
                        }
                    }
                    if (matched) {
                        int trust = e.getValue();
                        String tone = trust >= 40 ? "Size duyduğu güven tam: " : (trust < 0 ? "Temkinli mesafeyle ekliyor: " : "");
                        advice = tone + advice;
                        break;
                    }
                }
            }
            if (flags != null && !flags.isEmpty() && i == 0) {
                advice += " (Geçmiş kararlarınız masadaki ağırlığınızı şekillendiriyor.)";
            }
            opinions.add(new AdvisorOpinion(d.name, d.role, stance, advice));
        }
        return opinions;
    }

    private static int pickContextualChoice(String lens, List<String> postures, int choiceCount, int fallbackIdx) {
        if (postures != null && !postures.isEmpty()) {
            for (int i = 0; i < Math.min(choiceCount, postures.size()); i++) {
                String p = postures.get(i) == null ? "" : postures.get(i).toUpperCase(Locale.ROOT);
                if ("MILITARY".equals(lens) && p.contains("ASKERI")) return i + 1;
                if ("DIPLOMACY".equals(lens) && (p.contains("DIPLOMASI") || p.contains("EKONOMI"))) return i + 1;
                if ("INTELLIGENCE".equals(lens) && p.contains("ISTIHBARAT")) return i + 1;
                if ("PEOPLE".equals(lens) && (p.contains("ADALET") || p.contains("EKONOMI"))) return i + 1;
            }
        }
        return Math.min(choiceCount, (fallbackIdx % choiceCount) + 1);
    }

    private static List<AdvisorDef> advisorsFor(String chapterId, int turn) {
        return switch (chapterId) {
            case "ch1" -> List.of(
                    new AdvisorDef("Lala Cafer Paşa", "Şehzade Lalası & Devlet Aklı", "DIPLOMACY"),
                    new AdvisorDef("Taşlıcalı Yahya Bey", "Şair & Halkın Vicdanı", "PEOPLE"),
                    new AdvisorDef("Yeniçeri Çorbacısı", "Ocak Temsilcisi", "MILITARY")
            );
            case "ch2" -> List.of(
                    // Tahsin Paşa 26 Kasım 1894'te Mâbeyn Başkâtibi oldu; erken dönemde Süreyya Paşa görevdeydi.
                    turn >= 9
                            ? new AdvisorDef("Başkâtip Tahsin Paşa", "Mâbeyn Başkâtibi (1894–1908)", "INTELLIGENCE")
                            : (turn >= 4
                                ? new AdvisorDef("Mâbeyn Başkâtibi", "Süreyya Paşa Dönemi (1884–1893)", "INTELLIGENCE")
                                : new AdvisorDef("Mâbeyn Kitâbeti", "Erken Dönem (1876–1883)", "INTELLIGENCE")),
                    // Gazi Osman Paşa 5 Nisan 1900'de vefat etti; 1900 sonrası (turn >= 10) Serasker Mehmed Rıza Paşa!
                    turn >= 10
                            ? new AdvisorDef("Serasker Mehmed Rıza Paşa", "Serasker (1891–1908)", "MILITARY")
                            : new AdvisorDef("Gazi Osman Paşa", "Plevne Kahramanı • Mâbeyn Müşiri", "MILITARY"),
                    turn <= 3
                            ? new AdvisorDef("Mehmed Said Paşa", "Mâbeyn Başkâtibi / Saray Müşaviri", "DIPLOMACY")
                            : new AdvisorDef("Mehmed Said Paşa", "Sadrazam / Denge Müşaviri", "DIPLOMACY")
            );
            case "ch3" -> turn >= 49
                    // 1918 sonrası sürgün & Türkistan safhasında Talat (ö. 1921) ve Cemal Paşa (ö. 1922) yerine cephe kurmayları!
                    ? List.of(
                            new AdvisorDef("Türkistan Kurmay Heyeti", "Basmacı & Cephe Temsilcisi", "MILITARY"),
                            new AdvisorDef("Teşkilat-ı Mahsusa Temsilcisi", "Gizli Haberleşme & Sır", "INTELLIGENCE"),
                            new AdvisorDef("Anadolu İrtibat Subayı", "Kafkas & Batı Gözlemcisi", "DIPLOMACY")
                    )
                    : List.of(
                            new AdvisorDef("Talat Paşa", "Dahiliye Nazırı / Sadrazam", "DIPLOMACY"),
                            new AdvisorDef("Cemal Paşa", "Bahriye Nazırı", "MILITARY"),
                            new AdvisorDef("Erkân-ı Harbiye Kurmayı", "Cephe İstihbarat Şubesi", "INTELLIGENCE")
                    );
            case "ch4" -> List.of(
                    new AdvisorDef("Albay Rüştü Bey", "9. Kafkas Tümeni Komutanı", "MILITARY"),
                    new AdvisorDef("Dr. İbrahim Tali Bey", "9./3. Ordu Sıhhiye Müfettişi & Siyasi Müşavir", "PEOPLE"),
                    new AdvisorDef("Müdafaa-i Hukuk Heyeti", "Erzurum Delegasyonu", "DIPLOMACY")
            );
            case "ch5" -> List.of(
                    new AdvisorDef("Kurmay Yüzbaşı", "Harekât Plan Subayı", "MILITARY"),
                    new AdvisorDef("İstihbaratçı Teğmen", "Sınır & Sızma Gözlemcisi", "INTELLIGENCE"),
                    new AdvisorDef("Bölük Astsubayı", "Saha & Asker Morali", "PEOPLE")
            );
            default -> List.of(
                    new AdvisorDef("Divan Kâtibi", "Devlet Arşivi", "DIPLOMACY"),
                    new AdvisorDef("Başkomutan Yaveri", "Ordu Temsilcisi", "MILITARY"),
                    new AdvisorDef("Kadı Efendi", "Adalet & Halk", "PEOPLE")
            );
        };
    }

    private static HudSnapshot.StatSnapshot findWeakestStat(HudSnapshot snapshot) {
        if (snapshot == null || snapshot.stats() == null || snapshot.stats().isEmpty()) {
            return null;
        }
        HudSnapshot.StatSnapshot weakest = null;
        for (HudSnapshot.StatSnapshot s : snapshot.stats()) {
            if (weakest == null || s.ratio() < weakest.ratio()) {
                weakest = s;
            }
        }
        return weakest;
    }

    private static String buildAdvice(AdvisorDef d, HudSnapshot.StatSnapshot weakest, double crisis, String eventTitle, int suggested) {
        String weakHint = weakest != null
                ? weakest.label() + " (" + weakest.value() + "/" + weakest.max() + ") göstergemiz hassas durumda. "
                : "";
        String ev = (eventTitle == null || eventTitle.isBlank()) ? "bu meselede" : "'" + eventTitle + "' meselesinde";

        return switch (d.lens) {
            case "MILITARY" -> crisis >= 0.55
                    ? "Kriz eşiği yüksek! " + weakHint + "Ordu ve cephe caydırıcılığını koruyun; " + ev + " geri adım düşmanı cesaretlendirir. (Öneri: [" + suggested + "])"
                    : weakHint + "Disiplin ve lojistik üstünlük savaşın yarısıdır. Harekat gücümüzü pekiştiren hamleye yönelin. (Öneri: [" + suggested + "])";
            case "DIPLOMACY" -> crisis >= 0.55
                    ? "Ateşi büyütmeden zaman kazanmalıyız. " + weakHint + "Dengeyi ve devlet meşruiyetini koruyan sabırlı adımı seçin. (Öneri: [" + suggested + "])"
                    : weakHint + "Kısa vadeli öfke yerine uzun vadeli ittifak ve düzen getiren seçeneği tartın. (Öneri: [" + suggested + "])";
            case "INTELLIGENCE" -> weakHint + "Görünenin ardındaki elin hesabını unutmayın. " + ev + " tedbir ve gizli bilgi üstünlüğü en güvenli kalkandır. (Öneri: [" + suggested + "])";
            case "PEOPLE" -> weakHint + "Milletin ve askerin duası olmadan kazanılan zafer kalıcı olmaz. Halkın vicdanını gözeten kararı düşünün. (Öneri: [" + suggested + "])";
            default -> weakHint + "Devlet-i Ebed Müddet ilkesiyle karar verin. (Öneri: [" + suggested + "])";
        };
    }
}
