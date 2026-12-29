package com.vatan.gameplay;

import com.vatan.ui.UiI18n;
import com.vatan.ui.model.HudSnapshot;
import com.vatan.ui.model.WarMapLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 5 dönem için 3'er gerçek tarihî danışmandan oluşan, dönem anakronizmi korumalı Divan / Kurmay İstişare motoru.
 * Tavsiyeler canlı statlara, aktif rotaya, kriz seviyesine, karakter güvenine ve önceki karar bayraklarına göre üretilir.
 */
public final class AdvisorCouncil {
    public record AdvisorOpinion(String name, String role, String stance, String advice) {
    }

    private record AdvisorDef(String name, String role, String lens, String matchKeys) {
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
        String route = (snapshot == null || snapshot.route() == null) ? "" : snapshot.route().toUpperCase(Locale.ROOT);
        List<AdvisorDef> defs = advisorsFor(chapterId, turn);
        double crisis = snapshot == null ? 0.25 : snapshot.crisisLevel();
        HudSnapshot.StatSnapshot weakest = findWeakestStat(snapshot);
        int choiceCount = choices == null ? 1 : Math.max(1, choices.length);
        boolean isClassicChapter = "ch3".equals(chapterId) || "ch5".equals(chapterId);

        List<AdvisorOpinion> opinions = new ArrayList<>();
        for (int i = 0; i < defs.size(); i++) {
            AdvisorDef d = defs.get(i);
            Integer suggested = pickContextualChoice(d.lens, postures, choiceCount, i, isClassicChapter);
            String stance = switch (d.lens) {
                case "MILITARY" -> crisis >= 0.55
                        ? UiI18n.t("Teyakkuz", "High Alert")
                        : UiI18n.t("Kararlılık", "Resolve");
                case "DIPLOMACY" -> UiI18n.t("İtidal & Denge", "Restraint & Balance");
                case "INTELLIGENCE" -> UiI18n.t("Teyakkuz & Sır", "Vigilance & Secrecy");
                case "PEOPLE" -> UiI18n.t("Halk & Vicdan", "People & Conscience");
                default -> UiI18n.t("Devlet Aklı", "Statecraft");
            };
            String advice = isClassicChapter
                    ? buildClassicRouteAwareAdvice(chapterId, route, d, weakest, crisis, eventTitle)
                    : buildAdvice(d, weakest, crisis, eventTitle, suggested);
            if (relationships != null && !relationships.isEmpty()) {
                String advisorHaystack = WarMapLayout.normalize(d.name + " " + d.role + " " + d.matchKeys);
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
                        String tone = trust >= 40
                                ? UiI18n.t("Size duyduğu güven tam: ", "Speaking with full trust: ")
                                : (trust < 0 ? UiI18n.t("Temkinli mesafeyle ekliyor: ", "Adding cautiously: ") : "");
                        advice = tone + advice;
                        break;
                    }
                }
            }
            if (flags != null && !flags.isEmpty() && i == 0) {
                advice += UiI18n.t(
                        " (Geçmiş kararlarınız masadaki ağırlığınızı şekillendiriyor.)",
                        " (Your past decisions shape your weight at this table.)");
            }
            opinions.add(new AdvisorOpinion(d.name, d.role, stance, advice));
        }
        return opinions;
    }

    private static Integer pickContextualChoice(String lens, List<String> postures, int choiceCount, int fallbackIdx, boolean suppressBlindFallback) {
        if (postures != null && !postures.isEmpty()) {
            for (int i = 0; i < Math.min(choiceCount, postures.size()); i++) {
                String p = postures.get(i) == null ? "" : postures.get(i).toUpperCase(Locale.ROOT);
                if ("MILITARY".equals(lens) && p.contains("ASKERI")) return i + 1;
                if ("DIPLOMACY".equals(lens) && (p.contains("DIPLOMASI") || p.contains("EKONOMI"))) return i + 1;
                if ("INTELLIGENCE".equals(lens) && p.contains("ISTIHBARAT")) return i + 1;
                if ("PEOPLE".equals(lens) && (p.contains("ADALET") || p.contains("EKONOMI"))) return i + 1;
            }
        }
        if (suppressBlindFallback) {
            return null;
        }
        return Math.min(choiceCount, (fallbackIdx % choiceCount) + 1);
    }

    private static List<AdvisorDef> advisorsFor(String chapterId, int turn) {
        return switch (chapterId) {
            case "ch1" -> List.of(
                    new AdvisorDef(
                            UiI18n.t("Lala Cafer Paşa", "Lala Cafer Pasha"),
                            UiI18n.t("Şehzade Lalası & Devlet Aklı", "Prince's Tutor & Statecraft"),
                            "DIPLOMACY", "Lala Cafer Pasa Sehzade Lalasi"),
                    new AdvisorDef(
                            UiI18n.t("Taşlıcalı Yahya Bey", "Taşlıcalı Yahya Bey"),
                            UiI18n.t("Şair & Halkın Vicdanı", "Poet & Voice of the People"),
                            "PEOPLE", "Taslicali Yahya Bey"),
                    new AdvisorDef(
                            UiI18n.t("Yeniçeri Çorbacısı", "Janissary Commander"),
                            UiI18n.t("Ocak Temsilcisi", "Representative of the Corps"),
                            "MILITARY", "Yeniceri Corbacisi Ocak")
            );
            case "ch2" -> List.of(
                    // Tahsin Paşa 26 Kasım 1894'te Mâbeyn Başkâtibi oldu; erken dönemde Süreyya Paşa görevdeydi.
                    turn >= 9
                            ? new AdvisorDef(
                                    UiI18n.t("Başkâtip Tahsin Paşa", "Chief Secretary Tahsin Pasha"),
                                    UiI18n.t("Mâbeyn Başkâtibi (1894–1908)", "Palace Chief Secretary (1894–1908)"),
                                    "INTELLIGENCE", "Baskatip Tahsin Pasa Mabeyn Kitabeti")
                            : (turn >= 4
                                ? new AdvisorDef(
                                        UiI18n.t("Mâbeyn Başkâtibi", "Palace Chief Secretary"),
                                        UiI18n.t("Süreyya Paşa Dönemi (1884–1893)", "Süreyya Pasha Era (1884–1893)"),
                                        "INTELLIGENCE", "Mabeyn Baskatibi Sureyya Pasa Kitabeti")
                                : new AdvisorDef(
                                        UiI18n.t("Mâbeyn Kitâbeti", "Palace Secretariat"),
                                        UiI18n.t("Erken Dönem (1876–1883)", "Early Era (1876–1883)"),
                                        "INTELLIGENCE", "Mabeyn Kitabeti")),
                    // Gazi Osman Paşa 5 Nisan 1900'de vefat etti; 1900 sonrası (turn >= 10) Serasker Mehmed Rıza Paşa!
                    turn >= 10
                            ? new AdvisorDef(
                                    UiI18n.t("Serasker Mehmed Rıza Paşa", "Serasker Mehmed Rıza Pasha"),
                                    UiI18n.t("Serasker (1891–1908)", "Minister of War (1891–1908)"),
                                    "MILITARY", "Serasker Mehmed Riza Pasa")
                            : new AdvisorDef(
                                    UiI18n.t("Gazi Osman Paşa", "Gazi Osman Pasha"),
                                    UiI18n.t("Plevne Kahramanı • Mâbeyn Müşiri", "Hero of Plevna • Palace Marshal"),
                                    "MILITARY", "Gazi Osman Pasa Plevne Mabeyn"),
                    turn <= 3
                            ? new AdvisorDef(
                                    UiI18n.t("Mehmed Said Paşa", "Mehmed Said Pasha"),
                                    UiI18n.t("Mâbeyn Başkâtibi / Saray Müşaviri", "Palace Chief Secretary / Advisor"),
                                    "DIPLOMACY", "Mehmed Said Pasa Mabeyn")
                            : new AdvisorDef(
                                    UiI18n.t("Mehmed Said Paşa", "Mehmed Said Pasha"),
                                    UiI18n.t("Sadrazam / Denge Müşaviri", "Grand Vizier / Balance Advisor"),
                                    "DIPLOMACY", "Mehmed Said Pasa Sadrazam")
            );
            case "ch3" -> turn >= 49
                    // 1918 sonrası sürgün & Türkistan safhasında Talat (ö. 1921) ve Cemal Paşa (ö. 1922) yerine cephe kurmayları!
                    ? List.of(
                            new AdvisorDef(
                                    UiI18n.t("Türkistan Kurmay Heyeti", "Turkestan Staff Delegation"),
                                    UiI18n.t("Basmacı & Cephe Temsilcisi", "Basmachi & Front Representative"),
                                    "MILITARY", "Turkistan Kurmay Basmaci"),
                            new AdvisorDef(
                                    UiI18n.t("Teşkilat-ı Mahsusa Temsilcisi", "Special Organization Envoy"),
                                    UiI18n.t("Gizli Haberleşme & Sır", "Covert Signals & Intelligence"),
                                    "INTELLIGENCE", "Teskilat-i Mahsusa"),
                            new AdvisorDef(
                                    UiI18n.t("Anadolu İrtibat Subayı", "Anatolian Liaison Officer"),
                                    UiI18n.t("Kafkas & Batı Gözlemcisi", "Caucasus & Western Observer"),
                                    "DIPLOMACY", "Anadolu Irtibat Subayi")
                    )
                    : List.of(
                            new AdvisorDef(
                                    UiI18n.t("Talat Paşa", "Talat Pasha"),
                                    UiI18n.t("Dahiliye Nazırı / Sadrazam", "Interior Minister / Grand Vizier"),
                                    "DIPLOMACY", "Talat Pasa Dahiliye"),
                            new AdvisorDef(
                                    UiI18n.t("Cemal Paşa", "Cemal Pasha"),
                                    UiI18n.t("Bahriye Nazırı", "Navy Minister"),
                                    "MILITARY", "Cemal Pasa Bahriye"),
                            new AdvisorDef(
                                    UiI18n.t("Erkân-ı Harbiye Kurmayı", "General Staff Officer"),
                                    UiI18n.t("Cephe İstihbarat Şubesi", "Front Intelligence Section"),
                                    "INTELLIGENCE", "Erkan-i Harbiye Kurmayi")
                    );
            case "ch4" -> List.of(
                    new AdvisorDef(
                            UiI18n.t("Albay Rüştü Bey", "Colonel Rüştü Bey"),
                            UiI18n.t("9. Kafkas Tümeni Komutanı", "Commander, 9th Caucasus Division"),
                            "MILITARY", "Albay Rustu Bey"),
                    new AdvisorDef(
                            UiI18n.t("Dr. İbrahim Tali Bey", "Dr. İbrahim Tali Bey"),
                            UiI18n.t("9./3. Ordu Sıhhiye Müfettişi & Siyasi Müşavir", "9th/3rd Army Medical Inspector & Political Advisor"),
                            "PEOPLE", "Ibrahim Tali Bey"),
                    new AdvisorDef(
                            UiI18n.t("Müdafaa-i Hukuk Heyeti", "Defense of Rights Committee"),
                            UiI18n.t("Erzurum Delegasyonu", "Erzurum Delegation"),
                            "DIPLOMACY", "Mudafaa-i Hukuk Erzurum")
            );
            case "ch5" -> List.of(
                    new AdvisorDef(
                            UiI18n.t("Kurmay Yüzbaşı", "Staff Captain"),
                            UiI18n.t("Harekât Plan Subayı", "Operations Planning Officer"),
                            "MILITARY", "Kurmay Yuzbasi"),
                    new AdvisorDef(
                            UiI18n.t("İstihbaratçı Teğmen", "Intelligence Lieutenant"),
                            UiI18n.t("Sınır & Sızma Gözlemcisi", "Border & Infiltration Observer"),
                            "INTELLIGENCE", "Istihbaratci Tegmen"),
                    new AdvisorDef(
                            UiI18n.t("Bölük Astsubayı", "Company Sergeant"),
                            UiI18n.t("Saha & Asker Morali", "Field & Troop Morale"),
                            "PEOPLE", "Boluk Astsubayi")
            );
            default -> List.of(
                    new AdvisorDef(
                            UiI18n.t("Divan Kâtibi", "Divan Clerk"),
                            UiI18n.t("Devlet Arşivi", "State Archive"),
                            "DIPLOMACY", "Divan Katibi"),
                    new AdvisorDef(
                            UiI18n.t("Başkomutan Yaveri", "Aide-de-Camp"),
                            UiI18n.t("Ordu Temsilcisi", "Army Representative"),
                            "MILITARY", "Baskomutan Yaveri"),
                    new AdvisorDef(
                            UiI18n.t("Kadı Efendi", "Chief Qadi"),
                            UiI18n.t("Adalet & Halk", "Justice & People"),
                            "PEOPLE", "Kadi Efendi")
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

    private static String buildClassicRouteAwareAdvice(String chapterId, String route, AdvisorDef d,
                                                       HudSnapshot.StatSnapshot weakest, double crisis, String eventTitle) {
        String weakHint = weakest != null
                ? UiI18n.t(
                        weakest.label() + " (" + weakest.value() + "/" + weakest.max() + ") göstergemiz hassas durumda. ",
                        weakest.label() + " (" + weakest.value() + "/" + weakest.max() + ") is currently fragile. ")
                : "";
        String ev = (eventTitle == null || eventTitle.isBlank())
                ? UiI18n.t("bu meselede", "on this matter")
                : UiI18n.t("'" + eventTitle + "' meselesinde", "on '" + eventTitle + "'");
        String routeGuidance = classicRouteGuidance(chapterId, route);
        String criticalNote = (weakest != null && weakest.ratio() <= 0.35)
                ? UiI18n.t(
                        "Önceliği " + weakest.label() + " dengesini toparlamaya verin; ağır risk almayın.",
                        "Prioritize stabilizing " + weakest.label() + " before taking heavy risks.")
                : (crisis >= 0.55
                        ? UiI18n.t("Kriz eşiği yüksek; ölçülü ama kararlı bir adım atın.", "Crisis level is high; take a measured yet firm step.")
                        : UiI18n.t("Lojistik ve moral üstünlüğünü koruyarak ilerleyin.", "Advance while preserving logistics and morale."));

        return switch (d.lens) {
            case "MILITARY" -> weakHint + routeGuidance + " " + UiI18n.t(
                    "Cephe disiplini ve ikmal hattı belirleyicidir; " + ev + " " + criticalNote,
                    "Frontline discipline and supply lines decide the field; " + ev + " " + criticalNote);
            case "DIPLOMACY" -> weakHint + routeGuidance + " " + UiI18n.t(
                    "Kısa vadeli öfke yerine devlet meşruiyetini koruyan dengeyi gözetin; " + criticalNote,
                    "Favor balance that preserves state legitimacy over impulse; " + criticalNote);
            case "INTELLIGENCE" -> weakHint + routeGuidance + " " + UiI18n.t(
                    "Görünenin ardındaki elin hesabını unutmayın; " + ev + " tedbirli bilgi üstünlüğü en güvenli kalkandır.",
                    "Do not overlook hidden hands; " + ev + " cautious intelligence superiority is the surest shield.");
            case "PEOPLE" -> weakHint + routeGuidance + " " + UiI18n.t(
                    "Halkın ve neferin güveni olmadan kazanılan başarı kalıcı olmaz; " + criticalNote,
                    "No success endures without the trust of soldiers and civilians; " + criticalNote);
            default -> weakHint + routeGuidance + " " + criticalNote;
        };
    }

    private static String classicRouteGuidance(String chapterId, String route) {
        if ("ch5".equals(chapterId)) {
            if (route.contains("YALNIZ") || route.contains("LONE")) {
                return UiI18n.t(
                        "Merkezle mesafeli hat üzerindeyiz; tugay içi disiplini ve halk bağını sıkı tutun.",
                        "We operate far from Ankara's backing; keep brigade discipline and local trust tight.");
            }
            if (route.contains("ANKARA") || route.contains("DIPLOMA")) {
                return UiI18n.t(
                        "Siyasi eşgüdüm hattındayız; emir-komuta ile sivil idare arasındaki uyumu koruyun.",
                        "We hold the political coordination line; preserve harmony between command and civil authority.");
            }
            return UiI18n.t(
                    "Hakkâri dağ hattında sızma ve pusu riski daimidir; arazi hâkimiyetini elden bırakmayın.",
                    "Across the Hakkari ridges, ambush risk is constant; hold the high ground and terrain control.");
        }
        return switch (route) {
            case "TURAN" -> UiI18n.t(
                    "Turan hattında Kafkas ve Türkistan ikmal köprüleri hayati önemde.",
                    "On the Turan route, Caucasus and Turkestan supply bridges are vital.");
            case "CUMHURIYET" -> UiI18n.t(
                    "Meşruti-cumhuriyetçi rotada orduyu siyasetten ayrı ve kurumsal desteği diri tutun.",
                    "On the constitutional-republican path, keep civil legitimacy and institutional support steady.");
            case "SERIAT" -> UiI18n.t(
                    "Muhafazakâr/hilafet ekseninde saray meşruiyeti ile halkın itimadını dengede tutun.",
                    "On the traditionalist caliphate path, balance palace legitimacy with public confidence.");
            case "KOMUNIST" -> UiI18n.t(
                    "Doğu devrimci ittifakında Moskova'ya tam teslimiyetten kaçının; askerî bağımsızlığı koruyun.",
                    "In the eastern revolutionary pact, avoid total dependence on Moscow; keep military autonomy.");
            case "TARIHSEL" -> UiI18n.t(
                    "Tarihsel hatta cephelerin aynı anda tükenmemesi için ihtiyatı ve ikmali gözetin.",
                    "On the historical path, guard reserves and supplies so multiple fronts do not collapse together.");
            default -> UiI18n.t(
                    "Büyük blok dengesi henüz netleşmedi; devletin manevra alanını açık tutun.",
                    "Great-power alignment is not yet sealed; keep the empire's room for maneuver open.");
        };
    }

    private static String buildAdvice(AdvisorDef d, HudSnapshot.StatSnapshot weakest, double crisis, String eventTitle, Integer suggested) {
        String weakHint = weakest != null
                ? UiI18n.t(
                        weakest.label() + " (" + weakest.value() + "/" + weakest.max() + ") göstergemiz hassas durumda. ",
                        weakest.label() + " (" + weakest.value() + "/" + weakest.max() + ") is currently fragile. ")
                : "";
        String ev = (eventTitle == null || eventTitle.isBlank())
                ? UiI18n.t("bu meselede", "on this matter")
                : UiI18n.t("'" + eventTitle + "' meselesinde", "on '" + eventTitle + "'");
        String hint = suggested == null ? "" : UiI18n.t(" (Öneri: [" + suggested + "])", " (Suggestion: [" + suggested + "])");

        return switch (d.lens) {
            case "MILITARY" -> crisis >= 0.55
                    ? UiI18n.t(
                            "Kriz eşiği yüksek! " + weakHint + "Ordu ve cephe caydırıcılığını koruyun; " + ev + " geri adım düşmanı cesaretlendirir." + hint,
                            "Crisis level is high! " + weakHint + "Maintain military deterrence; stepping back " + ev + " emboldens the foe." + hint)
                    : UiI18n.t(
                            weakHint + "Disiplin ve lojistik üstünlük savaşın yarısıdır. Harekât gücümüzü pekiştiren hamleye yönelin." + hint,
                            weakHint + "Discipline and logistics are half of war. Favor the move that strengthens operational readiness." + hint);
            case "DIPLOMACY" -> crisis >= 0.55
                    ? UiI18n.t(
                            "Ateşi büyütmeden zaman kazanmalıyız. " + weakHint + "Dengeyi ve devlet meşruiyetini koruyan sabırlı adımı seçin." + hint,
                            "We must buy time without fanning the flames. " + weakHint + "Choose the patient move that guards balance and legitimacy." + hint)
                    : UiI18n.t(
                            weakHint + "Kısa vadeli öfke yerine uzun vadeli ittifak ve düzen getiren seçeneği tartın." + hint,
                            weakHint + "Weigh the option that brings lasting alliances and order over short-term anger." + hint);
            case "INTELLIGENCE" -> UiI18n.t(
                    weakHint + "Görünenin ardındaki elin hesabını unutmayın. " + ev + " tedbir ve gizli bilgi üstünlüğü en güvenli kalkandır." + hint,
                    weakHint + "Do not forget the hidden hand behind events. " + ev + " caution and superior intelligence are the surest shield." + hint);
            case "PEOPLE" -> UiI18n.t(
                    weakHint + "Milletin ve askerin duası olmadan kazanılan zafer kalıcı olmaz. Halkın vicdanını gözeten kararı düşünün." + hint,
                    weakHint + "No victory lasts without the trust of the people and the ranks. Consider the choice that respects conscience." + hint);
            default -> UiI18n.t(
                    weakHint + "Devlet-i Ebed Müddet ilkesiyle karar verin." + hint,
                    weakHint + "Decide with the endurance of the state in mind." + hint);
        };
    }
}
