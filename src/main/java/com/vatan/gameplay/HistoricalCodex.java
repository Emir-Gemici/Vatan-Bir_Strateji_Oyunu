package com.vatan.gameplay;

import com.vatan.ui.UiI18n;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Beş dönem için doğrulanmış klasik tarih literatürüne dayanan 25 maddelik Tarihî Arşiv (Codex) koleksiyonu.
 * Her madde gerçek, denetlenebilir klasik kaynaklara atıf yapar; kurgu ile tarihî gerçek birbirinden ayrılır.
 * TR / EN dilleri dinamik olarak UiI18n üzerinden sunulur.
 */
public final class HistoricalCodex {

    public record CodexEntry(
            String id,
            String chapterId,
            int unlockTurn,
            String title,
            String period,
            String summary,
            String primarySource
    ) {}

    private static final List<CodexEntry> ENTRIES_TR = List.of(
            // === CHAPTER 1: ŞEHZADE MUSTAFA (1541–1553) ===
            new CodexEntry("ch1_01", "ch1", 1,
                    "Sancak-ı Şerif ve Amasya Tayini",
                    "1533–1541",
                    "Şehzade Mustafa, 1533–1541 arasında tahta en yakın sancak sayılan Manisa'da sancakbeyliği yaptı. 16 Haziran 1541'de Amasya Sancağı'na nakledilmesi, Payitaht'a uzaklık nedeniyle Osmanlı saray dengelerinde kritik bir kırılma kabul edilir.",
                    "Halil İnalcık, Osmanlı İmparatorluğu Klasik Çağ; TDV İslâm Ansiklopedisi, 'Mustafa, Şehzade'."),
            new CodexEntry("ch1_02", "ch1", 3,
                    "Estergon Kalesi ve Batı Seferi",
                    "1543",
                    "Kanuni Sultan Süleyman'ın 1543 Macaristan seferi sırasında Estergon Kalesi 10 Ağustos 1543'te fethedildi. Bu zafer, Tuna hattındaki Osmanlı tahkimatını güçlendirirken doğu sancaklarından merkeze gelen haber akışını da ağırlaştırdı.",
                    "İsmail Hakkı Uzunçarşılı, Osmanlı Tarihi, Cilt II."),
            new CodexEntry("ch1_03", "ch1", 6,
                    "Rüstem Paşa ve Divan Dengesi",
                    "1544–1553",
                    "28 Kasım 1544'te sadrazamlığa getirilen Rüstem Paşa, mali disiplini sıkılaştıran ve saray içi nüfuzu yüksek bir devlet adamıydı. Şehzade Mustafa etrafındaki ordu teveccühü ile Divan'ın merkezî kaygıları bu dönemde belirgin biçimde gerildi.",
                    "Şerafettin Turan, Kanuni Süleyman Dönemi Taht Kavgaları; TDV İslâm Ansiklopedisi, 'Rüstem Paşa'."),
            new CodexEntry("ch1_04", "ch1", 10,
                    "Taşlıcalı Yahya ve Şairler Meclisi",
                    "1552–1553",
                    "1549'da Amasya'dan Konya (Karaman) Sancağı'na atanan Şehzade Mustafa'nın çevresinde toplanan ilim ve edebiyat ehli arasında Taşlıcalı Yahya Bey öne çıkar. Onun Aköyük sonrasında kaleme aldığı Şehzade Mustafa Mersiyesi, olayın ordu ve halk vicdanındaki derin izini yansıtır.",
                    "TDV İslâm Ansiklopedisi, 'Taşlıcalı Yahya'; 'Mustafa, Şehzade'."),
            new CodexEntry("ch1_05", "ch1", 14,
                    "Aköyük Ovası ve 1553 Nahçıvan Seferi",
                    "6 Ekim 1553",
                    "1553 Nahçıvan Seferi sırasında ordugâhta şehzade lehine seslerin yükselmesi üzerine yaşanan gerilim, 6 Ekim 1553'te Konya Ereğlisi yakınındaki Aköyük Ovası'nda trajik infazla sonuçlandı. Safevî mektubu iddiasının niteliği tarihçiler arasında hâlâ tartışmalıdır.",
                    "Şerafettin Turan, Kanuni Süleyman Dönemi Taht Kavgaları; Uzunçarşılı, Osmanlı Tarihi II."),

            // === CHAPTER 2: SULTAN II. ABDÜLHAMİD (1876–1908) ===
            new CodexEntry("ch2_01", "ch2", 1,
                    "Kanun-ı Esasi ve I. Meşrutiyet",
                    "23 Aralık 1876",
                    "23 Aralık 1876'da ilan edilen Kanun-ı Esasi, Osmanlı Devleti'nin ilk anayasasıdır. Meclis-i Mebusan'ın açılması büyük bir siyasî yenilik getirdiyse de 93 Harbi'nin ağır baskısı altında 1878'de süresiz tatil edildi.",
                    "İlber Ortaylı, İmparatorluğun En Uzun Yüzyılı; Erik J. Zürcher, Modernleşen Türkiye'nin Tarihi."),
            new CodexEntry("ch2_02", "ch2", 3,
                    "Berlin Kongresi ve Kıbrıs Sözleşmesi",
                    "Haziran–Temmuz 1878",
                    "93 Harbi sonrası 4 Haziran 1878 Kıbrıs Sözleşmesi ile adanın geçici idaresi İngiltere'ye bırakıldı; 13 Temmuz 1878 Berlin Antlaşması ise Balkanlar ve Doğu Anadolu'da uzun sürecek yeni bir diplomatik denge kurdu.",
                    "François Georgeon, Sultan Abdülhamid; TDV İslâm Ansiklopedisi, 'Kıbrıs Sözleşmesi'."),
            new CodexEntry("ch2_03", "ch2", 6,
                    "Muharrem Kararnamesi ve Düyun-ı Umumiye",
                    "20 Aralık 1881",
                    "1875'te ödenemez hâle gelen dış borçlar, 20 Aralık 1881 Muharrem Kararnamesi ile yeniden yapılandırıldı. Düyun-ı Umumiye İdaresi devlet maliyesinde ağır bir dış denetim yaratmakla birlikte kredi güvenilirliğini kısmen toparladı.",
                    "TDV İslâm Ansiklopedisi, 'Düyûn-ı Umûmiyye'; Zürcher, Modernleşen Türkiye'nin Tarihi."),
            new CodexEntry("ch2_04", "ch2", 10,
                    "Hicaz Demiryolu ve Maarif Seferberliği",
                    "1890–1908",
                    "1 Eylül 1900'de başlayan Hicaz Demiryolu, dış borç alınmadan bağışlarla ve yerli mühendislik katkısıyla Medine'ye kadar ulaştırıldı. Aynı dönemde telgraf ağları, idadîler ve Darülfünun modernleşmenin altyapısını oluşturdu.",
                    "Kemal H. Karpat, İslam'ın Siyasallaşması; TDV İslâm Ansiklopedisi, 'Hicaz Demiryolu'."),
            new CodexEntry("ch2_05", "ch2", 14,
                    "Reval Görüşmesi ve II. Meşrutiyet",
                    "Haziran–Temmuz 1908",
                    "9–10 Haziran 1908'de İngiltere ve Rusya arasındaki Reval görüşmeleri, Makedonya'da görevli subaylar nezdinde bölünme kaygısını büyüttü. İttihatçı hareketin baskısıyla 23 Temmuz 1908'de Kanun-ı Esasi yeniden yürürlüğe girdi.",
                    "François Georgeon, Sultan Abdülhamid; Feroz Ahmad, The Young Turks."),

            // === CHAPTER 3: ENVER PAŞA (1912–1922) ===
            new CodexEntry("ch3_01", "ch3", 1,
                    "Trablusgarp'tan Balkan Harbi'ne",
                    "1911–1912",
                    "1911'de İtalyan işgaline karşı Trablusgarp'ta yerel halkla direnen Enver Bey ve genç subaylar, 1912 sonbaharında patlayan Balkan Harbi üzerine Rumeli savunmasına çağrıldı.",
                    "ATASE Arşivi; Edward J. Erickson, Defeat in Detail."),
            new CodexEntry("ch3_02", "ch3", 5,
                    "Harbiye Nezareti ve Ordunun Yenilenmesi",
                    "1914",
                    "Ocak 1914'te Harbiye Nazırı olan Enver Paşa, Balkan felaketi sonrasında ordu komuta kademesini gençleştirdi ve seferberlik planlarını Alman askerî heyetiyle yeniden düzenledi.",
                    "Edward J. Erickson, Ordered to Die; Feroz Ahmad, The Young Turks."),
            new CodexEntry("ch3_03", "ch3", 15,
                    "Çanakkale ve Kut'ül Amâre Cepheleri",
                    "1915–1916",
                    "1915 Çanakkale savunması Boğazları ve İstanbul'u kurtarırken, 29 Nisan 1916'da Kut'ül Amâre'de yaklaşık 13.000 kişilik İngiliz birliği teslim alındı. İki zafer de ağır lojistik ve insani yük altında kazanıldı.",
                    "ATASE, Birinci Dünya Harbinde Türk Harbi; Erickson, Ordered to Die."),
            new CodexEntry("ch3_04", "ch3", 30,
                    "Kafkas İslam Ordusu ve Bakü",
                    "1918",
                    "1918 yazında Kafkas İslam Ordusu, Nuri Paşa komutasında Azerbaycan'da harekât yürüterek 15 Eylül 1918'de Bakü'ye girdi; ancak Batı ve Güney cephelerindeki çözülme Mondros Mütarekesi'ni kaçınılmaz kıldı.",
                    "ATASE Arşivi; Tadeusz Swietochowski, Russian Azerbaijan 1905–1920."),
            new CodexEntry("ch3_05", "ch3", 50,
                    "Mondros Sonrası Sürgün Yılları",
                    "1918–1922",
                    "Mondros Mütarekesi'nin ardından ülkeden ayrılan İttihat ve Terakki önderlerinden Talat Paşa 1921'de, Cemal Paşa 1922'de suikasta uğradı. Enver Paşa ise 4 Ağustos 1922'de Türkistan'da Çeğan Tepesi'nde hayatını kaybetti.",
                    "Şevket Süreyya Aydemir, Makedonya'dan Ortaasya'ya Enver Paşa."),

            // === CHAPTER 4: KAZIM KARABEKİR (1919–1921) ===
            new CodexEntry("ch4_01", "ch4", 1,
                    "15. Kolordu'nun Dağıtılmaması",
                    "Mayıs 1919",
                    "Kazım Karabekir Paşa, 3 Mayıs 1919'da Erzurum'da 15. Kolordu komutasını devraldığında Mondros hükümlerine rağmen birliğini ve silah depolarını koruyarak Millî Mücadele'nin ilk düzenli askerî çekirdeğini ayakta tuttu.",
                    "Kazım Karabekir, İstiklal Harbimiz; ATASE, Türk İstiklal Harbi III. Cilt — Doğu Cephesi."),
            new CodexEntry("ch4_02", "ch4", 3,
                    "Erzurum Kongresi ve Güvenlik Çemberi",
                    "Temmuz–Ağustos 1919",
                    "8–9 Temmuz 1919'da Mustafa Kemal Paşa'ya 'Emrinizdeyiz Paşam!' diyerek tarihî bağlılığını bildiren Karabekir, Erzurum Kongresi'nin (23 Temmuz–7 Ağustos 1919) güvenli biçimde toplanmasını sağladı.",
                    "Kazım Karabekir, İstiklal Harbimiz; Sabahattin Selek, Anadolu İhtilali."),
            new CodexEntry("ch4_03", "ch4", 7,
                    "Gürbüz Çocuklar Ordusu ve Yetimhaneler",
                    "1919–1922",
                    "Doğu Anadolu'daki savaş ve kıtlık koşullarında binlerce kimsesiz çocuğa barınak, meslek eğitimi ve sağlık hizmeti sağlayan Karabekir, 'Yetimlerin Babası' olarak anılan özgün bir sosyal kurtarma ağı kurdu.",
                    "Kazım Karabekir, İstiklal Harbimiz; TDV İslâm Ansiklopedisi, 'Karabekir, Kazım'."),
            new CodexEntry("ch4_04", "ch4", 11,
                    "Sarıkamış ve Kars'ın Kurtuluşu",
                    "Eylül–Ekim 1920",
                    "Sevr sonrası başlayan doğu harekâtında 15. Kolordu 29 Eylül 1920'de Sarıkamış'ı, 30 Ekim 1920'de ise 42 yıllık ayrılığın ardından Kars Kalesi'ni geri aldı; 2–3 Aralık 1920'de Gümrü Antlaşması imzalandı.",
                    "ATASE, Türk İstiklal Harbi III. Cilt; TDV İslâm Ansiklopedisi, 'Gümrü Antlaşması'."),
            new CodexEntry("ch4_05", "ch4", 14,
                    "Batı'ya Sevkiyat ve Kars Antlaşması",
                    "1921",
                    "16 Mart 1921 Moskova Antlaşması ve 13 Ekim 1921 Kars Antlaşması ile Doğu sınırı güvence altına alındı; böylece Doğu Cephesi'ndeki silah, cephane ve birliklerin büyük bölümü Sakarya ve Büyük Taarruz için Batı'ya sevk edildi.",
                    "TDV İslâm Ansiklopedisi, 'Kars Antlaşması'; Kazım Karabekir, İstiklal Harbimiz."),

            // === CHAPTER 5: OSMAN PAMUKOĞLU (1993–1995) ===
            new CodexEntry("ch5_01", "ch5", 1,
                    "Hakkari Dağ ve Komando Tugayı",
                    "1993",
                    "Zap Vadisi yamacında 1.720 m rakımda konuşlanan Hakkari Dağ ve Komando Tugayı, Türkiye'nin en sarp sınır hatlarından birinde yüksek irtifa intikali ve gece harekâtı sorumluluğunu üstlendi.",
                    "Osman Pamukoğlu, Unutulanlar Dışında Yeni Bir Şey Yok; WGS84 Türkiye Topografya verileri."),
            new CodexEntry("ch5_02", "ch5", 3,
                    "Cilo / Uludoruk Coğrafyası",
                    "4.135 m",
                    "Cilo (Uludoruk) zirvesi 4.135 m rakımıyla Türkiye'nin ikinci en yüksek dağıdır. Buzul vadileri, ani tipi ve keskin kaya duvarları hava desteği ve ikmal planlamasını doğrudan belirler.",
                    "Harita Genel Müdürlüğü / NASA SRTM DEM yükseklik verileri."),
            new CodexEntry("ch5_03", "ch5", 7,
                    "İkiyaka Sıradağları ve Kış İkmali",
                    "1993–1994",
                    "Yüksekova–Şemdinli hattında 3.450 m'ye ulaşan İkiyaka Dağları, kış aylarında helikopter inişini kısıtlayan sis ve kar fırtınalarıyla en zorlu harekât sahalarından biridir.",
                    "Osman Pamukoğlu, Unutulanlar Dışında Yeni Bir Şey Yok; SRTM DEM verileri."),
            new CodexEntry("ch5_04", "ch5", 11,
                    "Balkaya Dağı (2.487 m)",
                    "1994",
                    "Derecik güneyinde Türkiye–Irak sınırındaki 2.487 m rakımlı Balkaya kütlesi, sarp yamaçları ve derin vadi geçitleriyle 1994 dağ harekâtının stratejik düğüm noktalarından birini oluşturdu.",
                    "SRTM DEM / Osman Pamukoğlu, Unutulanlar Dışında Yeni Bir Şey Yok."),
            new CodexEntry("ch5_05", "ch5", 15,
                    "Sınır Hattı, Sivil Güvenlik ve İnsanî Boyut",
                    "1993–1995",
                    "Yüksek dağ operasyonları yalnızca askerî arazi kontrolü değil; aynı zamanda sınır köylerinin güvenliği, ağır iklim şartlarına dayanan ikmal yükü ve hem asker hem sivil kayıpların ağır insanî sorumluluğunu taşır.",
                    "Osman Pamukoğlu, Unutulanlar Dışında Yeni Bir Şey Yok; genel dönem kronolojisi.")
    );

    private static final List<CodexEntry> ENTRIES_EN = List.of(
            // === CHAPTER 1: PRINCE MUSTAFA (1533–1553) ===
            new CodexEntry("ch1_01", "ch1", 1,
                    "The Princely Banner & Transfer to Amasya",
                    "1533–1541",
                    "From 1533 to 1541 Prince Mustafa governed Manisa (Saruhan), traditionally viewed as the post closest to the throne. His transfer to Amasya on 16 June 1541 marked a decisive shift in Ottoman palace politics due to its distance from the capital.",
                    "Halil İnalcık, The Ottoman Empire: The Classical Age; TDV Encyclopedia of Islam, 'Mustafa, Şehzade'."),
            new CodexEntry("ch1_02", "ch1", 3,
                    "Esztergom Castle & the Western Campaign",
                    "1543",
                    "During Sultan Süleyman's 1543 Hungarian campaign, Esztergom Castle fell on 10 August 1543. While the victory secured the Danube frontier, it also slowed dispatches between the eastern princely provinces and the center.",
                    "İsmail Hakkı Uzunçarşılı, Ottoman History, Vol. II."),
            new CodexEntry("ch1_03", "ch1", 6,
                    "Rüstem Pasha & the Imperial Divan",
                    "1544–1553",
                    "Appointed Grand Vizier on 28 November 1544, Rüstem Pasha enforced tight fiscal discipline and wielded great influence at court. Growing army affection for Prince Mustafa increasingly clashed with the Divan's centralizing concerns.",
                    "Şerafettin Turan, Succession Struggles Under Sultan Süleyman; TDV Encyclopedia of Islam, 'Rüstem Paşa'."),
            new CodexEntry("ch1_04", "ch1", 10,
                    "Taşlıcalı Yahya & the Poets' Circle",
                    "1552–1553",
                    "Transferred from Amasya to the Konya (Karaman) Sanjak in 1549, Prince Mustafa kept scholars and poets around him — chief among them Taşlıcalı Yahya Bey. His famed elegy after Aköyük captures the deep shock felt by soldiers and townsfolk alike.",
                    "TDV Encyclopedia of Islam, 'Taşlıcalı Yahya'; 'Mustafa, Şehzade'."),
            new CodexEntry("ch1_05", "ch1", 14,
                    "Aköyük Plain & the 1553 Nakhchivan Campaign",
                    "6 October 1553",
                    "As voices in the army camp rose in Mustafa's favor during the 1553 Nakhchivan campaign, tensions ended in his execution on 6 October 1553 at Aköyük near Konya Ereğli. Historians still debate the authenticity of the alleged Safavid letter.",
                    "Şerafettin Turan, Succession Struggles Under Sultan Süleyman; Uzunçarşılı, Ottoman History II."),

            // === CHAPTER 2: SULTAN ABDÜLHAMİD II (1876–1908) ===
            new CodexEntry("ch2_01", "ch2", 1,
                    "Kanun-ı Esasi & First Constitutional Era",
                    "23 December 1876",
                    "Promulgated on 23 December 1876, the Kanun-ı Esasi was the Ottoman Empire's first constitution. The opening of parliament brought major political change, though under the strain of the Russo-Ottoman War it was suspended indefinitely in 1878.",
                    "İlber Ortaylı, The Longest Century of the Empire; Erik J. Zürcher, Turkey: A Modern History."),
            new CodexEntry("ch2_02", "ch2", 3,
                    "Congress of Berlin & Cyprus Convention",
                    "June–July 1878",
                    "Following the 1877–78 war, the Cyprus Convention (4 June 1878) transferred temporary administration of Cyprus to Britain, while the Treaty of Berlin (13 July 1878) reshaped diplomatic balances across the Balkans and Eastern Anatolia.",
                    "François Georgeon, Sultan Abdülhamid; TDV Encyclopedia of Islam, 'Kıbrıs Sözleşmesi'."),
            new CodexEntry("ch2_03", "ch2", 6,
                    "Muharrem Decree & Public Debt Administration",
                    "20 December 1881",
                    "Foreign debts defaulted in 1875 were restructured by the Muharrem Decree of 20 December 1881. The Public Debt Administration imposed heavy foreign oversight on state revenues yet gradually restored international credit.",
                    "TDV Encyclopedia of Islam, 'Düyûn-ı Umûmiyye'; Zürcher, Turkey: A Modern History."),
            new CodexEntry("ch2_04", "ch2", 10,
                    "Hejaz Railway & Educational Mobilization",
                    "1890–1908",
                    "Begun on 1 September 1900 without foreign loans, the Hejaz Railway reached Medina through public donations and Ottoman engineering. Parallel investments in telegraph lines, high schools, and Darülfünun built a modern administrative spine.",
                    "Kemal H. Karpat, The Politicization of Islam; TDV Encyclopedia of Islam, 'Hicaz Demiryolu'."),
            new CodexEntry("ch2_05", "ch2", 14,
                    "Reval Meeting & Second Constitutional Era",
                    "June–July 1908",
                    "The Anglo-Russian meeting at Reval (9–10 June 1908) intensified fears of imperial partition among young officers in Macedonia. Under mounting pressure from the Unionist movement, the constitution was restored on 23 July 1908.",
                    "François Georgeon, Sultan Abdülhamid; Feroz Ahmad, The Young Turks."),

            // === CHAPTER 3: ENVER PASHA (1912–1922) ===
            new CodexEntry("ch3_01", "ch3", 1,
                    "From Tripolitania to the Balkan Wars",
                    "1911–1912",
                    "Having organized local resistance against the Italian invasion of Tripolitania in 1911, Enver Bey and fellow young officers were recalled to defend Rumelia when the Balkan War erupted in autumn 1912.",
                    "ATASE Archives; Edward J. Erickson, Defeat in Detail."),
            new CodexEntry("ch3_02", "ch3", 5,
                    "Ministry of War & Army Reorganization",
                    "1914",
                    "Named Minister of War in January 1914, Enver Pasha promoted a younger officer corps after the Balkan defeat and restructured mobilization plans alongside the German military mission.",
                    "Edward J. Erickson, Ordered to Die; Feroz Ahmad, The Young Turks."),
            new CodexEntry("ch3_03", "ch3", 15,
                    "Gallipoli & Kut al-Amara Fronts",
                    "1915–1916",
                    "The 1915 defense of Gallipoli saved the Straits and Istanbul, while on 29 April 1916 roughly 13,000 British troops surrendered at Kut al-Amara. Both victories came at severe logistical and human cost.",
                    "ATASE, Turkish Campaigns in WWI; Erickson, Ordered to Die."),
            new CodexEntry("ch3_04", "ch3", 30,
                    "Islamic Army of the Caucasus & Baku",
                    "1918",
                    "In summer 1918 the Islamic Army of the Caucasus under Nuri Pasha advanced through Azerbaijan and entered Baku on 15 September 1918, yet collapses on the Western and Southern fronts made the Armistice of Mudros inevitable.",
                    "ATASE Archives; Tadeusz Swietochowski, Russian Azerbaijan 1905–1920."),
            new CodexEntry("ch3_05", "ch3", 50,
                    "Exile Years After Mudros",
                    "1918–1922",
                    "After the Armistice of Mudros, exiled Unionist leaders Talat Pasha (1921) and Cemal Pasha (1922) were assassinated. Enver Pasha was killed on 4 August 1922 at Chaghan Hill in Turkestan.",
                    "Şevket Süreyya Aydemir, Enver Pasha: From Macedonia to Central Asia."),

            // === CHAPTER 4: KAZIM KARABEKİR (1919–1921) ===
            new CodexEntry("ch4_01", "ch4", 1,
                    "Preserving the 15th Corps",
                    "May 1919",
                    "When Kazım Karabekir took command of the 15th Corps in Erzurum on 3 May 1919, he refused to disband his troops or surrender depots under Mudros terms, preserving the core regular force of the National Struggle.",
                    "Kazım Karabekir, Our War of Independence; ATASE, Turkish War of Independence Vol. III — Eastern Front."),
            new CodexEntry("ch4_02", "ch4", 3,
                    "The Erzurum Congress Security Ring",
                    "July–August 1919",
                    "On 8–9 July 1919 Karabekir pledged his historic loyalty to Mustafa Kemal Pasha ('We are at your command, Pasha!') and safeguarded the Erzurum Congress (23 July–7 August 1919).",
                    "Kazım Karabekir, Our War of Independence; Sabahattin Selek, The Anatolian Revolution."),
            new CodexEntry("ch4_03", "ch4", 7,
                    "Robust Children's Army & Orphanages",
                    "1919–1922",
                    "Amid war and famine in Eastern Anatolia, Karabekir sheltered, educated, and trained thousands of orphaned children, earning enduring renown as the 'Father of Orphans.'",
                    "Kazım Karabekir, Our War of Independence; TDV Encyclopedia of Islam, 'Karabekir, Kazım'."),
            new CodexEntry("ch4_04", "ch4", 11,
                    "Liberation of Sarıkamış & Kars",
                    "September–October 1920",
                    "Following the Treaty of Sèvres, the 15th Corps recaptured Sarıkamış on 29 September 1920 and Kars Castle on 30 October 1920 after 42 years apart. The Treaty of Alexandropol (Gümrü) followed on 2–3 December 1920.",
                    "ATASE, Turkish War of Independence Vol. III; TDV Encyclopedia of Islam, 'Gümrü Antlaşması'."),
            new CodexEntry("ch4_05", "ch4", 14,
                    "Shipments West & the Treaty of Kars",
                    "1921",
                    "The Treaty of Moscow (16 March 1921) and Treaty of Kars (13 October 1921) secured the eastern frontier, allowing troops, rifles, and ammunition to reinforce the Western Front for Sakarya and the Great Offensive.",
                    "TDV Encyclopedia of Islam, 'Kars Antlaşması'; Kazım Karabekir, Our War of Independence."),

            // === CHAPTER 5: OSMAN PAMUKOĞLU (1993–1995) ===
            new CodexEntry("ch5_01", "ch5", 1,
                    "Hakkari Mountain & Commando Brigade",
                    "1993",
                    "Stationed above the Zap Valley at 1,720 m elevation, the Hakkari Mountain and Commando Brigade carried responsibility for high-altitude marches and night operations along rugged border ridges.",
                    "Osman Pamukoğlu, Nothing New Except the Forgotten; WGS84 topographic records."),
            new CodexEntry("ch5_02", "ch5", 3,
                    "Cilo / Uludoruk Geography",
                    "4,135 m",
                    "Rising to 4,135 m, Cilo (Uludoruk) is Turkey's second-highest peak. Glacial valleys, sudden blizzards, and sheer rock faces dictate air support and logistics windows.",
                    "General Directorate of Mapping / NASA SRTM DEM elevation data."),
            new CodexEntry("ch5_03", "ch5", 7,
                    "İkiyaka Range & Winter Supply",
                    "1993–1994",
                    "Reaching 3,450 m along the Yüksekova–Şemdinli corridor, the İkiyaka mountains remain one of the harshest operational zones, where fog and heavy snow routinely ground helicopters.",
                    "Osman Pamukoğlu, Nothing New Except the Forgotten; SRTM DEM data."),
            new CodexEntry("ch5_04", "ch5", 11,
                    "Mount Balkaya (2,487 m)",
                    "1994",
                    "On the Turkey–Iraq border south of Derecik, the 2,487 m Balkaya massif formed a strategic choke point of steep gorges and deep valleys during 1994 mountain operations.",
                    "SRTM DEM / Osman Pamukoğlu, Nothing New Except the Forgotten."),
            new CodexEntry("ch5_05", "ch5", 15,
                    "Border Line, Civilian Safety & Human Cost",
                    "1993–1995",
                    "High-altitude campaigns entail far more than terrain control: they bear the heavy human responsibility of protecting border villages, enduring extreme winter supply strain, and weighing military and civilian losses.",
                    "Osman Pamukoğlu, Nothing New Except the Forgotten; period chronology.")
    );

    private HistoricalCodex() {
    }

    public static List<CodexEntry> all() {
        return UiI18n.isEnglish() ? ENTRIES_EN : ENTRIES_TR;
    }

    public static List<CodexEntry> forChapter(String chapterId) {
        if (chapterId == null || chapterId.isBlank()) {
            return Collections.emptyList();
        }
        String norm = chapterId.trim().toLowerCase(Locale.ROOT);
        List<CodexEntry> out = new ArrayList<>();
        for (CodexEntry e : all()) {
            if (e.chapterId.equals(norm)) {
                out.add(e);
            }
        }
        return Collections.unmodifiableList(out);
    }

    public static CodexEntry findById(String id) {
        if (id == null) return null;
        for (CodexEntry e : all()) {
            if (e.id.equals(id)) return e;
        }
        return null;
    }

    public static List<CodexEntry> unlockableFor(String chapterId, int turn) {
        if (chapterId == null || chapterId.isBlank()) return Collections.emptyList();
        String norm = chapterId.trim().toLowerCase(Locale.ROOT);
        List<CodexEntry> out = new ArrayList<>();
        for (CodexEntry e : all()) {
            if (e.chapterId.equals(norm) && e.unlockTurn <= turn) {
                out.add(e);
            }
        }
        return Collections.unmodifiableList(out);
    }
}
