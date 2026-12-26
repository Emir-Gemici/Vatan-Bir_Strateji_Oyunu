package com.vatan.profile;

import com.vatan.ui.UiI18n;

public enum Achievement {
    CH1_COMPLETE("Amasya'nın Bilge Şehzadesi", "Chapter 1: Şehzade Mustafa'yı tamamladınız.",
            "Sage Prince of Amasya", "Completed Chapter 1: Prince Mustafa."),
    CH2_COMPLETE("Yıldız'ın Denge Ustası", "Chapter 2: Sultan II. Abdülhamid'i tamamladınız.",
            "Master of Balance at Yıldız", "Completed Chapter 2: Sultan Abdülhamid II."),
    CH3_COMPLETE("Harbiye Kurmayı", "Chapter 3: Enver Paşa'yı tamamladınız.",
            "War Ministry Strategist", "Completed Chapter 3: Enver Pasha."),
    CH4_COMPLETE("Şark Fatihi", "Chapter 4: Kazım Karabekir'i tamamladınız.",
            "Vanguard of the East", "Completed Chapter 4: Kazım Karabekir."),
    CH5_COMPLETE("Dağların Kartalı", "Chapter 5: Osman Pamukoğlu'nu tamamladınız.",
            "Eagle of the Peaks", "Completed Chapter 5: Osman Pamukoğlu."),
    ALL_CHAPTERS("Vatan Başkomutanı", "Tüm 5 tarihî bölümü başarıyla tamamladınız!",
            "Supreme Commander", "Completed all 5 historical chapters!"),
    GOLDEN_ENDING("Altın Çağ Mimarı", "Bir bölümde olumlu (GOOD) finale ulaştınız.",
            "Architect of a Golden Age", "Reached a positive (GOOD) ending in any chapter."),
    HISTORICAL_PURIST("Tarihin İzinde", "Bir bölümü %75+ tarihsel uyumla bitirdiniz.",
            "Faithful to History", "Finished a chapter with 75%+ historical alignment."),
    ALT_HISTORY("Kaderi Değiştiren", "Bir bölümü %45 altı tarihsel uyumla alternatif yoldan bitirdiniz.",
            "Shaper of Fate", "Finished an alternate-history path under 45% alignment."),
    MAP_COMMANDER("3D Harekât Uzmanı", "3D harita üzerinden stratejik harekât emri uyguladınız.",
            "3D Operations Expert", "Issued a strategic field order on the 3D map."),
    COUNCIL_LISTENER("Divan İstişarecisi", "Divan / Kurmay Heyeti ile istişare ettiniz.",
            "Council Advisor", "Consulted the Divan or General Staff council."),
    QUIZ_MASTER("Baş Müverrih", "Tarihî Bilgi Sınavı'nda %80 ve üzeri başarı gösterdiniz.",
            "Chief Chronicler", "Scored 80% or higher on the Historical Quiz."),
    DIPLOMAT_MASTER("Masa Ustası", "Bir Diplomatik Müzakere'de Tarihî Zafer kazandınız.",
            "Master Negotiator", "Won a Historical Victory in a Diplomatic Negotiation."),
    TRUSTED_LEADER("Gönüllerin Lideri", "Bir karakterin güvenini +60 üzerine çıkardınız.",
            "Trusted Leader", "Raised a character's trust above +60."),
    ECHO_SURVIVOR("Geçmişin Yankısı", "Bir kararınızın gecikmeli sonucuna tanık oldunuz.",
            "Witness to Echoes", "Experienced a delayed consequence of an earlier decision."),
    FLOWCHART_EXPLORER("Zaman Kâşifi", "Bir bölümün Karar Akış Şeması'nda %40+ keşfe ulaştınız.",
            "Explorer of Time", "Discovered 40%+ of a chapter's Decision Flowchart."),
    CHECKPOINT_REPLAY("Tarihi Yeniden Yazan", "Akış Şeması üzerindeki bir kayıt noktasından yeniden oynadınız.",
            "Rewriter of History", "Replayed from a Decision Flowchart checkpoint.");

    private final String title;
    private final String description;
    private final String titleEn;
    private final String descriptionEn;

    Achievement(String title, String description, String titleEn, String descriptionEn) {
        this.title = title;
        this.description = description;
        this.titleEn = titleEn;
        this.descriptionEn = descriptionEn;
    }

    public String getTitle() { return UiI18n.t(title, titleEn); }
    public String getDescription() { return UiI18n.t(description, descriptionEn); }
    public String getTitleTr() { return title; }
    public String getTitleEn() { return titleEn; }
    public String getDescriptionTr() { return description; }
    public String getDescriptionEn() { return descriptionEn; }
}
