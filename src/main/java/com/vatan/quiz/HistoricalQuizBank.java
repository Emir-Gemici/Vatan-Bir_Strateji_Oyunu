package com.vatan.quiz;

import java.util.List;

/**
 * 5 tarihî dönemi kapsayan 25 doğrulanmış tarih ve coğrafya soruluk bilgi meydan okuması.
 */
public final class HistoricalQuizBank {
    private static final List<QuizQuestion> QUESTIONS = List.of(
            // Chapter 1: Şehzade Mustafa (5)
            new QuizQuestion("ch1", "Chapter 1 • 1541",
                    "Şehzade Mustafa 1541 yılında hangi sancaktan Amasya Sancağı'na nakledildi?",
                    List.of("Manisa (Saruhan)", "Trabzon", "Konya", "Kefe"), 0,
                    "Şehzade Mustafa 1533–1541 yılları arasında tahta en yakın sancak sayılan Manisa'da sancakbeyliği yaptı."),
            new QuizQuestion("ch1", "Chapter 1 • 1553",
                    "Şehzade Mustafa'nın 6 Ekim 1553'te hayatını kaybettiği yer neresidir?",
                    List.of("Konya Ereğlisi – Aköyük Ovası", "Edirne Sarayı", "Amasya Kalesi", "Bursa Ovası"), 0,
                    "III. İran (Nahçıvan) Seferi sırasında ordugâh Konya Ereğlisi yakınındaki Aköyük mevkiinde kurulmuştu."),
            new QuizQuestion("ch1", "Chapter 1 • Edebiyat",
                    "Ünlü 'Şehzade Mustafa Mersiyesi' hangi divan şairi tarafından kaleme alınmıştır?",
                    List.of("Bâkî", "Taşlıcalı Yahya Bey", "Fuzûlî", "Nef'î"), 1,
                    "Şehzade Mustafa'nın yakın çevresinde bulunan Taşlıcalı Yahya Bey mersiyeyi hemen olayın ardından yazdı."),
            new QuizQuestion("ch1", "Chapter 1 • 1544",
                    "1544 yılında sadrazamlığa getirilen ve dönemin en etkili devlet adamı olan paşa kimdir?",
                    List.of("Pargalı İbrahim Paşa", "Damat Rüstem Paşa", "Sokollu Mehmed Paşa", "Lütfi Paşa"), 1,
                    "Damat Rüstem Paşa 28 Kasım 1544'te sadrazam oldu ve mali disipliniyle tanındı."),
            new QuizQuestion("ch1", "Chapter 1 • Kabri",
                    "Şehzade Mustafa'nın naaşı hangi şehirdeki Muradiye Külliyesi'ne defnedilmiştir?",
                    List.of("İstanbul", "Amasya", "Bursa", "Konya"), 2,
                    "Şehzade Mustafa'nın türbesi Bursa Muradiye Külliyesi'nde yer almaktadır."),

            // Chapter 2: II. Abdülhamid (5)
            new QuizQuestion("ch2", "Chapter 2 • 1876",
                    "İlk Osmanlı Anayasası olan Kanun-ı Esasi hangi tarihte ilan edildi?",
                    List.of("23 Aralık 1876", "31 Ağustos 1876", "23 Temmuz 1908", "19 Mayıs 1881"), 0,
                    "Kanun-ı Esasi, 23 Aralık 1876'da ilan edilerek I. Meşrutiyet dönemini başlattı."),
            new QuizQuestion("ch2", "Chapter 2 • 1877–1878",
                    "93 Harbi'nde Plevne'yi 145 gün savunarak dünya harp tarihine geçen komutan kimdir?",
                    List.of("Gazi Ahmed Muhtar Paşa", "Gazi Osman Paşa", "Müşir Edhem Paşa", "Nuri Paşa"), 1,
                    "Gazi Osman Paşa'nın Plevne Müdafaası 19. yüzyılın en ünlü savunma savaşlarından biridir."),
            new QuizQuestion("ch2", "Chapter 2 • 1897",
                    "1897 Osmanlı–Yunan Savaşı'nda kesin zafer kazanılan meydan muharebesi hangisidir?",
                    List.of("Kumanova", "Dömeke", "Çatalca", "Lüleburgaz"), 1,
                    "17 Mayıs 1897'de Müşir Edhem Paşa komutasındaki Osmanlı ordusu Dömeke'de zafer kazandı."),
            new QuizQuestion("ch2", "Chapter 2 • 1900–1908",
                    "Yabancı borç alınmadan, tamamen bağışlarla inşa edilen dev demiryolu hattı hangisidir?",
                    List.of("Şark Demiryolu", "Hicaz Demiryolu", "Haydarpaşa–İzmit Hattı", "Süveyş Hattı"), 1,
                    "Hicaz Demiryolu Şam'dan Medine'ye kadar Osmanlı mühendisleri ve İslam dünyası bağışlarıyla yapıldı."),
            new QuizQuestion("ch2", "Chapter 2 • 1881",
                    "Osmanlı dış borçlarının yapılandırılmasını sağlayan 1881 tarihli kararname hangisidir?",
                    List.of("Gülhane Hatt-ı Hümayunu", "Muharrem Kararnamesi", "Islahat Fermanı", "Berlin Protokolü"), 1,
                    "20 Aralık 1881'deki Muharrem Kararnamesi ile Düyun-ı Umumiye İdaresi kuruldu."),

            // Chapter 3: Enver Paşa (5)
            new QuizQuestion("ch3", "Chapter 3 • 1913",
                    "II. Balkan Savaşı sırasında Bulgaristan'dan geri alınan tarihî payitaht hangisidir?",
                    List.of("Selanik", "Manastır", "Edirne", "Üsküp"), 2,
                    "21 Temmuz 1913'te Enver Bey komutasındaki birlikler Edirne'yi geri aldı; sınır 29 Eylül 1913 İstanbul Antlaşması'yla kesinleşti."),
            new QuizQuestion("ch3", "Chapter 3 • 1916",
                    "I. Dünya Savaşı'nda Irak Cephesi'nde General Townshend'in esir alındığı zafer hangisidir?",
                    List.of("Kut'ül Amâre", "Nablus", "Şuaybe", "Gazze"), 0,
                    "29 Nisan 1916'da Kut'ül Amâre'de yaklaşık 13.000 kişilik İngiliz birliği teslim oldu."),
            new QuizQuestion("ch3", "Chapter 3 • 1918",
                    "Eylül 1918'de Kafkas İslam Ordusu tarafından kurtarılan kardeş şehir hangisidir?",
                    List.of("Tiflis", "Bakü", "Tebriz", "Gümrü"), 1,
                    "Nuri Paşa komutasındaki Kafkas İslam Ordusu 15 Eylül 1918'de Bakü'yü kurtardı."),
            new QuizQuestion("ch3", "Chapter 3 • 1922",
                    "Enver Paşa 4 Ağustos 1922'de nerede şehit düşmüştür?",
                    List.of("Çegan Tepesi (Tacikistan)", "Buhara Kalesi", "Taşkent", "Merv"), 0,
                    "Kurban Bayramı sabahı Pamir eteklerindeki Çegan Tepesi'nde şehit düştü."),
            new QuizQuestion("ch3", "Chapter 3 • 1916",
                    "Muş ve Bitlis'i Ağustos 1916'da Ruslardan karşı taarruzla geri alan komutan kimdir?",
                    List.of("Mustafa Kemal Paşa", "Liman von Sanders", "Hafız Hakkı Paşa", "Fevzi Paşa"), 0,
                    "16. Kolordu Komutanı Mustafa Kemal Paşa 7–8 Ağustos 1916'da Muş ve Bitlis'i kurtardı."),

            // Chapter 4: Kazım Karabekir (5)
            new QuizQuestion("ch4", "Chapter 4 • 1919",
                    "Kazım Karabekir Paşa'nın Erzurum'da dağıtmadığı düzenli kolordu hangisidir?",
                    List.of("3. Kolordu", "9. Kolordu", "15. Kolordu", "20. Kolordu"), 2,
                    "15. Kolordu Millî Mücadele'nin ilk ve en düzenli askerî çekirdeğini oluşturdu."),
            new QuizQuestion("ch4", "Chapter 4 • 1920",
                    "30 Ekim 1920'de Kazım Karabekir tarafından kurtarılan serhat kalemiz hangisidir?",
                    List.of("Van", "Kars", "Ardahan", "Batum"), 1,
                    "Kars Kalesi 1878'den beri süren 42 yıllık ayrılığın ardından 30 Ekim 1920'de yeniden ay yıldızlı sancağa kavuştu."),
            new QuizQuestion("ch4", "Chapter 4 • Diplomasi",
                    "TBMM'nin uluslararası alanda imzaladığı İLK antlaşma hangisidir?",
                    List.of("Ankara Antlaşması", "Gümrü Antlaşması", "Kars Antlaşması", "Lozan Antlaşması"), 1,
                    "2–3 Aralık 1920'de imzalanan Gümrü Antlaşması TBMM'nin ilk uluslararası başarısıdır."),
            new QuizQuestion("ch4", "Chapter 4 • 1921",
                    "Türkiye'nin bugünkü doğu sınırını kesinleştiren 13 Ekim 1921 tarihli antlaşma hangisidir?",
                    List.of("Moskova Antlaşması", "Kars Antlaşması", "Mudanya Mütarekesi", "Batum Antlaşması"), 1,
                    "Kars Antlaşması Sakarya Zaferi'nin ardından imzalanarak doğu sınırımızı güvenceye aldı."),
            new QuizQuestion("ch4", "Chapter 4 • Eğitim",
                    "Kazım Karabekir Paşa'nın binlerce savaş yetimini okuttuğu yapılanmaya ne ad verilir?",
                    List.of("Gürbüz Çocuklar Ordusu", "Darüşşafaka Birliği", "Asakir-i Mansure", "İzci Alayı"), 0,
                    "Paşa, Doğu Anadolu'da yetim çocukları eğiterek 'Yetimlerin Babası' olarak anıldı."),

            // Chapter 5: Osman Pamukoğlu & Coğrafya (5)
            new QuizQuestion("ch5", "Chapter 5 • Coğrafya",
                    "Hakkari'deki Cilo / Uludoruk zirvesinin yaklaşık gerçek rakımı kaç metredir?",
                    List.of("2.543 m", "3.210 m", "4.135 m", "5.137 m"), 2,
                    "Cilo / Uludoruk 4.135 m rakımıyla Ağrı Dağı'ndan sonra Türkiye'nin en yüksek ikinci dağıdır."),
            new QuizQuestion("ch5", "Chapter 5 • Görev",
                    "Osman Pamukoğlu 1993–1995 yıllarında hangi birliğin komutanlığını yaptı?",
                    List.of("Hakkari Dağ ve Komando Tugayı", "Kayseri Hava İndirme Tugayı", "Eğirdir Okulu", "Bolu Tugayı"), 0,
                    "Hakkari Dağ ve Komando Tugayı yüksek rakımlı arazi operasyonlarıyla tanınmıştır."),
            new QuizQuestion("ch5", "Chapter 5 • Coğrafya",
                    "Hakkari–Çukurca üzerinden Kuzey Irak'a uzanan derin nehir vadisi hangisidir?",
                    List.of("Aras Vadisi", "Zap Suyu Vadisi", "Yeşilırmak Vadisi", "Sakarya Vadisi"), 1,
                    "Zap Suyu vadisi bölgenin en sarp ve stratejik doğal geçitlerinden biridir."),
            new QuizQuestion("ch5", "Chapter 5 • Coğrafya",
                    "Yüksekova Ovası'nın deniz seviyesinden ortalama rakımı yaklaşık kaç metredir?",
                    List.of("450 m", "950 m", "1.950 m", "3.100 m"), 2,
                    "Yüksekova yaklaşık 1.875–1.950 m rakımıyla Türkiye'nin en yüksek ovalarından biridir."),
            new QuizQuestion("ch5", "Chapter 5 • Coğrafya",
                    "Türkiye'nin doğusundaki en yüksek zirve olan Ağrı Dağı'nın rakımı kaç metredir?",
                    List.of("3.917 m", "4.135 m", "4.450 m", "5.137 m"), 3,
                    "Büyük Ağrı Dağı 5.137 m rakımıyla Türkiye'nin en yüksek zirvesi ve Doğu Anadolu'nun dev volkanik dağıdır.")
    );

    private HistoricalQuizBank() {
    }

    public static List<QuizQuestion> allQuestions() {
        return QUESTIONS;
    }

    public static String rankForScore(int correct, int total) {
        if (total <= 0) return "Mülazım";
        double pct = (100.0 * correct) / total;
        if (pct >= 90.0) return "Baş Müverrih & Tarih Üstadı";
        if (pct >= 70.0) return "Müverrih";
        if (pct >= 40.0) return "Kıdemli Kurmay";
        return "Mülazım";
    }
}
