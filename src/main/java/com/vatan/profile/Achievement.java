package com.vatan.profile;

public enum Achievement {
    CH1_COMPLETE("Amasya'nın Bilge Şehzadesi", "Chapter 1: Şehzade Mustafa'yı tamamladınız."),
    CH2_COMPLETE("Yıldız'ın Denge Ustası", "Chapter 2: Sultan II. Abdülhamid'i tamamladınız."),
    CH3_COMPLETE("Harbiye Kurmayı", "Chapter 3: Enver Paşa'yı tamamladınız."),
    CH4_COMPLETE("Şark Fatihi", "Chapter 4: Kazım Karabekir'i tamamladınız."),
    CH5_COMPLETE("Dağların Kartalı", "Chapter 5: Osman Pamukoğlu'nu tamamladınız."),
    ALL_CHAPTERS("Vatan Başkomutanı", "Tüm 5 tarihî bölümü başarıyla tamamladınız!"),
    GOLDEN_ENDING("Altın Çağ Mimarı", "Bir bölümde olumlu (GOOD) finale ulaştınız."),
    HISTORICAL_PURIST("Tarihin İzinde", "Bir bölümü %75+ tarihsel uyumla bitirdiniz."),
    ALT_HISTORY("Kaderi Değiştiren", "Bir bölümü %45 altı tarihsel uyumla alternatif yoldan bitirdiniz."),
    MAP_COMMANDER("3D Harekât Uzmanı", "3D harita üzerinden stratejik harekât emri uyguladınız."),
    COUNCIL_LISTENER("Divan İstişarecisi", "Divan / Kurmay Heyeti ile istişare ettiniz."),
    QUIZ_MASTER("Baş Müverrih", "Tarihî Bilgi Sınavı'nda %80 ve üzeri başarı gösterdiniz.");

    private final String title;
    private final String description;

    Achievement(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
