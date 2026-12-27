package com.vatan.core;

import com.vatan.ui.UiI18n;

import java.util.List;
import java.util.Map;

/**
 * Authoritative single source of truth for VATAN's five chapters, event counts,
 * canonical ending counts, historical bibliography, fiction markers, and approved
 * English proper-noun exceptions (M4 — N1/N4/N5).
 */
public final class ChapterMetadataCatalog {

    public static final int TOTAL_EVENTS = 277;
    public static final int TOTAL_CANONICAL_ENDINGS = 42;

    public record ChapterMeta(
            String id,
            String titleTr,
            String titleEn,
            String periodTr,
            String periodEn,
            String locationTr,
            String locationEn,
            int eventCount,
            int canonicalEndingCount,
            boolean classicHeritage,
            String fictionPolicyTr,
            String fictionPolicyEn,
            List<String> historicalSources
    ) {
        public String title() {
            return UiI18n.t(titleTr, titleEn);
        }

        public String cardTitle() {
            String name = title();
            return name.substring(name.indexOf(':') + 1).strip();
        }

        public String menuBadge() {
            String total = eventCount + UiI18n.t(" olay", " events");
            // Keep the canonical count for audits. The last chapter still has
            // an unproven path, so the player-facing badge makes no promise.
            if ("ch5".equals(id)) return total + UiI18n.t(" • Dağ harekâtı", " • Mountain operations");
            return total + " • " + canonicalEndingCount + UiI18n.t(" son", " endings");
        }

        public String period() {
            return UiI18n.t(periodTr, periodEn);
        }

        public String location() {
            return UiI18n.t(locationTr, locationEn);
        }

        public String fictionPolicy() {
            return UiI18n.t(fictionPolicyTr, fictionPolicyEn);
        }
    }

    public record ApprovedException(String term, String surfaceScope, String rationale) {
    }

    private static final List<ChapterMeta> ALL_CHAPTERS = List.of(
            new ChapterMeta(
                    "ch1",
                    "Bölüm 1: Şehzade Mustafa",
                    "Chapter 1: Prince Mustafa",
                    "1533–1556",
                    "1533–1556",
                    "Manisa / Amasya / Konya (Aköyük)",
                    "Manisa / Amasya / Konya (Aköyük)",
                    65,
                    6,
                    false,
                    "1533–1556 tarihî çerçevesi korunur (1533–1541 Manisa, 1541–1553 Amasya/Konya, 1555–1556 epilog); alternatif taht, ıslahat ve mühür ispatı dalları kurgusal tarih simülasyonu olarak işaretlidir.",
                    "The 1533–1556 historical frame is preserved (Manisa 1533–1541, Amasya/Konya 1541–1553, epilogue 1555–1556); alternate succession, reform, and forged-seal proof branches are marked as counterfactual fiction.",
                    List.of(
                            "Halil İnalcık, Devlet-i 'Aliyye, Cilt I (İş Bankası Kültür Yayınları)",
                            "Feridun Emecen, Kanunî Sultan Süleyman ve Zamanı (Timaş)",
                            "Taşlıcalı Yahya Bey, Şehzade Mustafa Mersiyesi (1553)"
                    )
            ),
            new ChapterMeta(
                    "ch2",
                    "Bölüm 2: II. Abdülhamid",
                    "Chapter 2: Sultan Abdülhamid II",
                    "1876–1909",
                    "1876–1909",
                    "İstanbul (Yıldız Sarayı) / Rumeli",
                    "Istanbul (Yıldız Palace) / Rumelia",
                    65,
                    6,
                    false,
                    "1876–1909 mali, diplomatik ve anayasal olayları tarihsel temele dayanır; uzun ömürlü denge ve erken çöküş sonları alternatif tarih kurgusudur.",
                    "Fiscal, diplomatic, and constitutional events from 1876–1909 follow the record; extended equilibrium and early collapse endings are counterfactual branches.",
                    List.of(
                            "İlber Ortaylı, İmparatorluğun En Uzun Yüzyılı (Timaş)",
                            "Erik-Jan Zürcher, Turkey: A Modern History (I.B. Tauris)",
                            "François Georgeon, Sultan Abdülhamid (İletişim)"
                    )
            ),
            new ChapterMeta(
                    "ch3",
                    "Bölüm 3: Enver Paşa",
                    "Chapter 3: Enver Pasha",
                    "1912–1922",
                    "1912–1922",
                    "İstanbul / Sarıkamış / Türkistan",
                    "Istanbul / Sarıkamış / Turkestan",
                    65,
                    17,
                    true,
                    "Orijinal Beta V3.0 el emeği anlatısı korunur; Turan, Cumhuriyet, Şeriat, Komünist ve erken bitiş rotaları klasik alternatif tarih kurgusudur.",
                    "Original Beta V3.0 heritage narrative is preserved verbatim; Turan, Republic, Sharia, Communist, and early exit routes are classic counterfactual fiction.",
                    List.of(
                            "Şevket Süreyya Aydemir, Makedonya'dan Ortaasya'ya Enver Paşa (Remzi)",
                            "Edward J. Erickson, Ordered to Die (Greenwood Press)",
                            "Stanford J. Shaw, The Ottoman Empire in World War I (TTK)"
                    )
            ),
            new ChapterMeta(
                    "ch4",
                    "Bölüm 4: Kazım Karabekir",
                    "Chapter 4: Kazım Karabekir",
                    "1918–1923",
                    "1918–1923",
                    "Erzincan / Erzurum / Kars / Gümrü",
                    "Erzincan / Erzurum / Kars / Gyumri",
                    65,
                    6,
                    false,
                    "1918–1923 Doğu Cephesi (13 Şubat 1918 Erzincan, 15. Kolordu, Sarıkamış/Kars, Gümrü/Kars antlaşmaları ve 1923 şafağı) tarihseldir; Kafkas dengesi ve sarsılan cephe rotaları alternatif olasılık kurgusudur.",
                    "The 1918–1923 Eastern Front frame (Erzincan Feb 1918, 15th Corps, Sarıkamış/Kars, Treaties of Gümrü/Kars, and Oct 1923) is historical; Caucasus deterrence and strained-front endings are counterfactual branches.",
                    List.of(
                            "Kâzım Karabekir, İstiklâl Harbimiz (Yapı Kredi Yayınları)",
                            "ATASE Arşivi, Türk İstiklâl Harbi III. Cilt Doğu Cephesi",
                            "Salâhi R. Sonyel, Türk Kurtuluş Savaşı ve Dış Politika (TTK)"
                    )
            ),
            new ChapterMeta(
                    "ch5",
                    "Bölüm 5: Osman Pamukoğlu",
                    "Chapter 5: Osman Pamukoğlu",
                    "1993–1995",
                    "1993–1995",
                    "Hakkari (Cilo / İkiyaka / Balkaya)",
                    "Hakkari (Cilo / İkiyaka / Balkaya)",
                    17,
                    7,
                    true,
                    "Orijinal Beta V3.0 klasik anlatısı korunur; alternatif final dalları oyun içi simülasyon kurgusudur ve gerçek şahıs hakları ayrı onaya tabidir.",
                    "Original Beta V3.0 heritage narrative is preserved verbatim; alternate ending branches are simulation fiction and likeness/person rights require separate approval.",
                    List.of(
                            "Osman Pamukoğlu, Unutulanlar Dışında Yeni Bir Şey Yok (İnkılâp)",
                            "1993–1995 Hakkari Dağ ve Komando Tugayı açık dönem kayıtları"
                    )
            )
    );

    private static final Map<String, ChapterMeta> BY_ID = Map.of(
            "ch1", ALL_CHAPTERS.get(0),
            "ch2", ALL_CHAPTERS.get(1),
            "ch3", ALL_CHAPTERS.get(2),
            "ch4", ALL_CHAPTERS.get(3),
            "ch5", ALL_CHAPTERS.get(4)
    );

    private static final List<ApprovedException> APPROVED_EN_EXCEPTIONS = List.of(
            new ApprovedException("VATAN", "Global", "Proper game brand title"),
            new ApprovedException("Şehzade / Paşa / Tuğgeneral", "Character titles", "Authentic Ottoman/Turkish historical titles"),
            new ApprovedException("Kazım / Kâzım Karabekir", "Ch4/Menu", "Proper historical name"),
            new ApprovedException("Abdülhamid / Enver / Osman Pamukoğlu", "Menu/HUD", "Proper historical names"),
            new ApprovedException("Hürrem / Rüstem / Şemsi / Taşlıcalı / İshak Efendi", "Ch1/Ch2/Ch3", "Proper historical character names"),
            new ApprovedException("İstanbul / Çanakkale / Hakkari / Hakkâri / İkiyaka / Balkaya / Cilo", "Geography/Atlas", "Authentic Turkish place names"),
            new ApprovedException("Sarıkamış / Aköyük / Çegan / Selânik / Mürzsteg / Yıldız", "Ch1–Ch4", "Historical campaign and treaty locations"),
            new ApprovedException("Kanun-ı Esasi / Meclis-i Mebusan / Otağ-ı Hümayun", "Ch1/Ch2", "Historical Ottoman institutional terms"),
            new ApprovedException("Divan (in EN phrases: Divan Influence, Divan Herald, Divan Council)", "Ch1/HUD/Ticker", "Adopted English historical term for Ottoman imperial council"),
            new ApprovedException("Gürbüz / Çiller / Güreş", "Ch4/Ch5", "Historical project and person names")
    );

    private ChapterMetadataCatalog() {
    }

    public static List<ChapterMeta> all() {
        return ALL_CHAPTERS;
    }

    public static ChapterMeta get(String chapterId) {
        if (chapterId == null) {
            return ALL_CHAPTERS.get(0);
        }
        return BY_ID.getOrDefault(chapterId.trim().toLowerCase(java.util.Locale.ROOT), ALL_CHAPTERS.get(0));
    }

    public static List<ApprovedException> approvedEnExceptions() {
        return APPROVED_EN_EXCEPTIONS;
    }

    public static String cliChapterLine(String chapterId, int menuIndex, boolean english) {
        ChapterMeta m = get(chapterId);
        String name = english ? m.titleEn() : m.titleTr();
        String status = english
                ? "Active - " + m.eventCount() + " Events"
                : "Aktif - " + m.eventCount() + " Olay";
        return "[" + menuIndex + "] " + name + " (" + status + ")";
    }
}
