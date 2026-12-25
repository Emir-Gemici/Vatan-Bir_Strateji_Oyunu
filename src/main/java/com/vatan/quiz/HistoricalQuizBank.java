package com.vatan.quiz;

import com.vatan.ui.UiI18n;

import java.util.List;

/**
 * 5 tarihî dönemi kapsayan 25 doğrulanmış tarih ve coğrafya soruluk bilgi meydan okuması.
 * TR / EN dilleri dinamik olarak UiI18n üzerinden sunulur.
 */
public final class HistoricalQuizBank {
    private static final List<QuizQuestion> QUESTIONS_TR = List.of(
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

    private static final List<QuizQuestion> QUESTIONS_EN = List.of(
            // Chapter 1: Prince Mustafa (5)
            new QuizQuestion("ch1", "Chapter 1 • 1541",
                    "From which province was Prince Mustafa transferred to the Amasya Sanjak in 1541?",
                    List.of("Manisa (Saruhan)", "Trabzon", "Konya", "Kaffa"), 0,
                    "From 1533 to 1541 Prince Mustafa governed Manisa, traditionally regarded as the sanjak closest to the throne."),
            new QuizQuestion("ch1", "Chapter 1 • 1553",
                    "Where did Prince Mustafa lose his life on 6 October 1553?",
                    List.of("Aköyük Plain near Konya Ereğli", "Edirne Palace", "Amasya Castle", "Bursa Plain"), 0,
                    "During the 3rd Persian (Nakhchivan) campaign, the imperial camp was pitched at Aköyük near Konya Ereğli."),
            new QuizQuestion("ch1", "Chapter 1 • Literature",
                    "Which classical Ottoman poet composed the famed 'Elegy for Prince Mustafa'?",
                    List.of("Bâkî", "Taşlıcalı Yahya Bey", "Fuzûlî", "Nef'î"), 1,
                    "Taşlıcalı Yahya Bey, a member of Mustafa's inner circle, wrote the elegy shortly after the execution."),
            new QuizQuestion("ch1", "Chapter 1 • 1544",
                    "Which pasha became Grand Vizier in 1544 and dominated imperial administration?",
                    List.of("Pargalı İbrahim Pasha", "Damat Rüstem Pasha", "Sokollu Mehmed Pasha", "Lütfi Pasha"), 1,
                    "Damat Rüstem Pasha took office on 28 November 1544 and became known for strict treasury discipline."),
            new QuizQuestion("ch1", "Chapter 1 • Tomb",
                    "In which city's Muradiye Complex was Prince Mustafa buried?",
                    List.of("Istanbul", "Amasya", "Bursa", "Konya"), 2,
                    "Prince Mustafa's mausoleum stands in the Muradiye Complex in Bursa."),

            // Chapter 2: Sultan Abdülhamid II (5)
            new QuizQuestion("ch2", "Chapter 2 • 1876",
                    "On what date was the first Ottoman constitution (Kanun-ı Esasi) promulgated?",
                    List.of("23 December 1876", "31 August 1876", "23 July 1908", "19 May 1881"), 0,
                    "The Kanun-ı Esasi was promulgated on 23 December 1876, opening the First Constitutional Era."),
            new QuizQuestion("ch2", "Chapter 2 • 1877–1878",
                    "Which commander defended Plevna for 145 days during the Russo-Ottoman War?",
                    List.of("Gazi Ahmed Muhtar Pasha", "Gazi Osman Pasha", "Marshal Edhem Pasha", "Nuri Pasha"), 1,
                    "Gazi Osman Pasha's defense of Plevna remains one of the 19th century's most studied sieges."),
            new QuizQuestion("ch2", "Chapter 2 • 1897",
                    "Which decisive pitched battle was won in the 1897 Greco-Ottoman War?",
                    List.of("Kumanovo", "Domokos", "Çatalca", "Lüleburgaz"), 1,
                    "On 17 May 1897 Ottoman forces under Marshal Edhem Pasha secured victory at Domokos."),
            new QuizQuestion("ch2", "Chapter 2 • 1900–1908",
                    "Which major railway was funded entirely by donations rather than foreign loans?",
                    List.of("Orient Railway", "Hejaz Railway", "Haydarpaşa–İzmit Line", "Suez Line"), 1,
                    "The Hejaz Railway ran from Damascus to Medina via Ottoman engineers and public contributions."),
            new QuizQuestion("ch2", "Chapter 2 • 1881",
                    "Which 1881 decree restructured the Ottoman Empire's foreign debt?",
                    List.of("Edict of Gülhane", "Muharrem Decree", "Reform Edict", "Berlin Protocol"), 1,
                    "The Muharrem Decree of 20 December 1881 established the Ottoman Public Debt Administration."),

            // Chapter 3: Enver Pasha (5)
            new QuizQuestion("ch3", "Chapter 3 • 1913",
                    "Which historic former capital was retaken from Bulgaria in the Second Balkan War?",
                    List.of("Salonica", "Monastir", "Edirne", "Skopje"), 2,
                    "Troops under Enver Bey recaptured Edirne on 21 July 1913; the Treaty of Constantinople confirmed it on 29 September 1913."),
            new QuizQuestion("ch3", "Chapter 3 • 1916",
                    "At which 1916 Mesopotamian siege did General Townshend surrender?",
                    List.of("Kut al-Amara", "Nablus", "Shaiba", "Gaza"), 0,
                    "On 29 April 1916 roughly 13,000 British and Indian troops surrendered at Kut al-Amara."),
            new QuizQuestion("ch3", "Chapter 3 • 1918",
                    "Which city was entered by the Islamic Army of the Caucasus in September 1918?",
                    List.of("Tbilisi", "Baku", "Tabriz", "Gyumri"), 1,
                    "Under Nuri Pasha, the Islamic Army of the Caucasus entered Baku on 15 September 1918."),
            new QuizQuestion("ch3", "Chapter 3 • 1922",
                    "Where was Enver Pasha killed on 4 August 1922?",
                    List.of("Chaghan Hill (Tajikistan)", "Bukhara Citadel", "Tashkent", "Merv"), 0,
                    "He fell on the morning of Eid al-Adha at Chaghan Hill in the Pamir foothills."),
            new QuizQuestion("ch3", "Chapter 3 • 1916",
                    "Who recaptured Muş and Bitlis from Russian forces in August 1916?",
                    List.of("Mustafa Kemal Pasha", "Liman von Sanders", "Hafız Hakkı Pasha", "Fevzi Pasha"), 0,
                    "Leading the 16th Corps, Mustafa Kemal Pasha retook Muş and Bitlis on 7–8 August 1916."),

            // Chapter 4: Kazım Karabekir (5)
            new QuizQuestion("ch4", "Chapter 4 • 1919",
                    "Which regular Ottoman army corps did Kazım Karabekir refuse to disband in Erzurum?",
                    List.of("3rd Corps", "9th Corps", "15th Corps", "20th Corps"), 2,
                    "The 15th Corps formed the first disciplined military backbone of the National Struggle."),
            new QuizQuestion("ch4", "Chapter 4 • 1920",
                    "Which frontier fortress did Kazım Karabekir recapture on 30 October 1920?",
                    List.of("Van", "Kars", "Ardahan", "Batum"), 1,
                    "Kars Castle returned to Turkish control on 30 October 1920 after 42 years apart."),
            new QuizQuestion("ch4", "Chapter 4 • Diplomacy",
                    "Which was the FIRST international treaty signed by the Grand National Assembly?",
                    List.of("Treaty of Ankara", "Treaty of Alexandropol (Gümrü)", "Treaty of Kars", "Treaty of Lausanne"), 1,
                    "Signed on 2–3 December 1920, the Treaty of Alexandropol was Ankara's first foreign treaty."),
            new QuizQuestion("ch4", "Chapter 4 • 1921",
                    "Which 13 October 1921 treaty finalized Turkey's present-day eastern border?",
                    List.of("Treaty of Moscow", "Treaty of Kars", "Armistice of Mudanya", "Treaty of Batum"), 1,
                    "Signed after the Battle of Sakarya, the Treaty of Kars secured the eastern frontier."),
            new QuizQuestion("ch4", "Chapter 4 • Education",
                    "What was the name of Karabekir's organization educating thousands of war orphans?",
                    List.of("Robust Children's Army", "Darüşşafaka Union", "Asakir-i Mansure", "Scout Regiment"), 0,
                    "His orphan schools across Eastern Anatolia earned him the title 'Father of Orphans.'"),

            // Chapter 5: Osman Pamukoğlu & Geography (5)
            new QuizQuestion("ch5", "Chapter 5 • Geography",
                    "What is the approximate real elevation of Mount Cilo / Uludoruk in Hakkari?",
                    List.of("2,543 m", "3,210 m", "4,135 m", "5,137 m"), 2,
                    "At 4,135 m, Cilo / Uludoruk is Turkey's second-highest peak after Mount Ararat."),
            new QuizQuestion("ch5", "Chapter 5 • Command",
                    "Which unit did Osman Pamukoğlu command between 1993 and 1995?",
                    List.of("Hakkari Mountain & Commando Brigade", "Kayseri Airborne Brigade", "Eğirdir School", "Bolu Brigade"), 0,
                    "The Hakkari Mountain and Commando Brigade operated in extreme high-altitude terrain."),
            new QuizQuestion("ch5", "Chapter 5 • Geography",
                    "Which deep river valley runs from Hakkari and Çukurca into northern Iraq?",
                    List.of("Aras Valley", "Zap River Valley", "Yeşilırmak Valley", "Sakarya Valley"), 1,
                    "The Zap River valley is one of the region's steepest natural mountain corridors."),
            new QuizQuestion("ch5", "Chapter 5 • Geography",
                    "What is the average elevation of the Yüksekova Plain above sea level?",
                    List.of("450 m", "950 m", "1,950 m", "3,100 m"), 2,
                    "At roughly 1,875–1,950 m, Yüksekova is one of Turkey's highest inhabited plains."),
            new QuizQuestion("ch5", "Chapter 5 • Geography",
                    "What is the elevation of Mount Ararat (Ağrı Dağı), Turkey's highest peak?",
                    List.of("3,917 m", "4,135 m", "4,450 m", "5,137 m"), 3,
                    "Greater Ararat rises to 5,137 m in Eastern Anatolia as Turkey's highest volcanic summit.")
    );

    private HistoricalQuizBank() {
    }

    public static List<QuizQuestion> allQuestions() {
        return UiI18n.isEnglish() ? QUESTIONS_EN : QUESTIONS_TR;
    }

    public static String rankForScore(int correct, int total) {
        if (total <= 0) return UiI18n.t("Mülazım", "Lieutenant");
        double pct = (100.0 * correct) / total;
        if (pct >= 90.0) return UiI18n.t("Baş Müverrih & Tarih Üstadı", "Chief Chronicler & Master of History");
        if (pct >= 70.0) return UiI18n.t("Müverrih", "Chronicler");
        if (pct >= 40.0) return UiI18n.t("Kıdemli Kurmay", "Senior Staff Officer");
        return UiI18n.t("Mülazım", "Lieutenant");
    }
}
