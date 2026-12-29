package com.vatan.ui;

import com.vatan.core.RenkliYazici;

public class BitisEkrani implements RenkliYazici {
    private void bekle(int milisaniye) {
        try {
            Thread.sleep(milisaniye);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public void Chapter1Bitis() {
        if (UiI18n.isEnglish()) {
            senaryoBitis(com.vatan.core.ChapterMetadataCatalog.get("ch1").title(),
                    "From Manisa to Amasya and the plain of Aköyük, you weighed justice, loyalty and the survival of the state. We remember Prince Mustafa, whose memory lives on in Taşlıcalı Yahya’s elegy.");
            return;
        }
        senaryoBitis(
                "CHAPTER 1: ŞEHZADE MUSTAFA - TARİHİN ŞAHADETİ",
                "Manisa'nın aydınlık bahçelerinden Amasya'nın ilim ve irfan ocağına, Aköyük Ovası'nın ağır imtihanından\n" +
                        "Osmanlı'nın altın çağındaki devlet aklına uzanan bu bölümde verdiğiniz her karar;\n" +
                        "adalet, sadakat ve devletin bekası terazisinde tartıldı.\n" +
                        "Taşlıcalı Yahya Bey'in mersiyelerinde yankılanan Şehzade Mustafa'nın aziz hatırasına saygıyla..."
        );
    }

    public void Chapter2Bitis() {
        if (UiI18n.isEnglish()) {
            senaryoBitis(com.vatan.core.ChapterMetadataCatalog.get("ch2").title(),
                    "You carried the burdens of government through years of change under Abdülhamid II. We remember the people whose lives were shaped by these decisions.");
            return;
        }
        senaryoBitis(
                "CHAPTER 2: SULTAN II. ABDÜLHAMİD - YILDIZ'IN NÖBETİ",
                "93 Harbi'nin ateşinden Hicaz Demiryolu'na, telgraf hatlarından Berlin ve Reval koridorlarına kadar\n" +
                        "yıkılmak istenen bir imparatorluğu akıl, sabır ve denge siyasetiyle ayakta tutma mücadelesini yönettiniz.\n" +
                        "Devlet-i Ebed Müddet için verilen tüm emeklerin hatırasına saygıyla..."
        );
    }

    public void Chapter4Bitis() {
        if (UiI18n.isEnglish()) {
            senaryoBitis(com.vatan.core.ChapterMetadataCatalog.get("ch4").title(),
                    "We remember Kâzım Karabekir Pasha, the children who found shelter after the war, and all who fell during the struggle for independence.");
            return;
        }
        senaryoBitis(
                "CHAPTER 4: KAZIM KARABEKİR - ŞARK CEPHESİ'NİN ZAFERİ",
                "15. Kolordu'nun sarsılmaz disiplini, Gürbüz Çocuklar Ordusu'nun umut dolu gözleri ve\n" +
                        "Erzurum'dan Kars Kalesi'ne, Gümrü'den Batı Cephesi'ne uzanan çelik irade...\n" +
                        "İstiklal Harbi'nin Şark Fatihi Kazım Karabekir Paşa'yı ve tüm şehitlerimizi rahmet ve minnetle anıyoruz."
        );
    }

    public void senaryoBitis(String baslik, String metin) {
        fenerYaz("\n=== " + baslik + " ===");
        sariYaz(metin + UiI18n.t("\n\nSaygılarımızla.", "\n\nThank you for playing."));
    }

    public void Chapter3Bitis() {
        if (UiI18n.isEnglish()) {
            senaryoBitis(com.vatan.core.ChapterMetadataCatalog.get("ch3").title(),
                    "From Tripoli and the Balkans to the Caucasus and the Pamirs, you followed the choices of Enver Pasha. We remember those who lost their lives in these wars.");
            return;
        }
        fenerYaz("\n=== CHAPTER 3: ENVER PAŞA - TARİHİN ŞAHADETİ ===");
        sariYaz("Trablusgarp'ın kızgın çöllerinden Balkanlar'ın sisli geçitlerine, Çanakkale siperlerinden Kafkas dağlarına ve\n" +
                "Pamir yaylalarındaki Çegan Tepesi'ne kadar uzanan çetin bir ömrün kararlarını omuzladınız.\n" +
                "İmparatorluğun en buhranlı yıllarında verilen her karar; milletin haysiyeti, istiklali ve istikbali için\n" +
                "tarihin terazisine konuldu. Bu bölüm, Balkan Harbi, Cihan Harbi ve Türkistan mücadelesinde\n" +
                "vatan uğruna şehit düşen tüm Mehmetçiklere ve kahraman subaylarımıza ithaf edilmiştir.\n\n" +
                "Ruhları şad, mekanları cennet olsun.\n" +
                "Saygılarımızla.");
    }
    public void Chapter5Bitis() {
        if (UiI18n.isEnglish()) {
            senaryoBitis(com.vatan.core.ChapterMetadataCatalog.get("ch5").title(),
                    "We remember the soldiers and civilians who lost their lives in the mountains of Hakkari and the families who carried the cost of conflict.");
            return;
        }
        fenerYaz("Siz sevgili oyuncular bu oyunu oynarken neredeydiniz, zaman neydi, ne düşünüyordunuz ve oynarken sizi memnun edebildik mi bilmiyoruz fakat biz birkaç Türk genci bunu yaparken\n" +
                "aziz vatanımız bölücü eşkıya PKK ve onun siyasi kuklalarının tehdidini hissediyor ve vatansever duyguları perçinleyici bir içerik üretmek istiyorduk.\n" +
                "Bunun için de kararımızı memleketimizin üzerindeki terör gölgesinin en kesif olduğu dönemde Hakkari Dağ ve Komando Tugayı komutanı emekli General Osman Pamukoğlu'nun\n" +
                "görev süresince vatanı müdafaa ederken yaşadıkları üzerinden yapmak istedik. \n" +
                "Ulu Önder Mustafa Kemal Atatürk'ün emaneti Türkiye Cumhuriyeti'nin bölünmez bütünlüğü için mücadele ederken hayatlarını feda eden\n" +
                "asker, öğretmen, doktor, hemşire, savcı, kaymakam, polis, köy korucusu ve sivil şehitlerimize sesleniyoruz! Mukaddes hatıranızı unutturmayacağız.\n" +
                "İsmini hatırladığımız Aybüke öğretmenimiz ve Necmettin öğretmenimiz, Şehit Savcımız Mehmet Selim Kiraz, kundakta bebekken katledilen Bedirhan Karakaya ve annesi Nurcan Karakaya,\n" +
                "şehadetinden önce içimizi parçalayan görüntülerdeki Semih Özbey, Bingöl-Elazığ yolu üzerinde katledilen 33 neferimiz, Aktütün'de çevreleri sarılmasına rağmen \n" +
                "kendilerinden sayıca fazla olan hain eşkıyaya karşı bu vatan için göğsünü siper ederken şehit düşen 17 neferimiz, Diyarbakır'ın Bismil ilçesinde atandıktan 25 gün sonra\n" +
                "babası ile beraber şehit edilen Neşe öğretmenimiz, TUSAŞ'a yapılan hain saldırıda şehit düşen mühendislerimiz ve burada ismini yazamadığımız ama Türk Milleti'nin\n" +
                "bu vatan için hayatlarını feda ederek şehitler silsilesine altın harflerle geçen aziz şehitlerimiz, size söz veriyoruz! \n" +
                "Bu vatanın her bir karışı şehit kanları ile vatan kılınmıştır. 783 bin 562 kilometrekare üzerinde bir ve bölünmez \n" +
                "Türkiye Cumhuriyeti'nin yetiştirdiği vatanperver birkaç genç olarak\n" +
                "bütün Türk milleti adına size müteşekkir olduğumuzu belirtmek isteriz.\n" +
                "Alparslan'ın bizlere yurt kıldığı, bu iman dolu göğsü olan milletimizin de düşman işgalinden kurtardığı vatanımız için yaptığınız fedakarlık, Aziz Türk Milleti'nin dimağında daima yankılanacaktır. \n" +
                "\n" +
                "Ruhunuz şad, mekanınız cennet olsun.\n" +
                "Saygılarımızla.");
    }
    public void EmegiGecenlerBitis(){
        if (UiI18n.isEnglish()) {
            var credits = com.vatan.ui.fx.ModalOverlayController.creditsContent(true);
            senaryoBitis(credits.title(), credits.body());
            return;
        }
        System.out.println("\n\n");
        maviYaz("===================================");
        sariYaz("      VATAN - YAPIM EKİBİ          ");
        maviYaz("===================================");
        bekle(1000);

        // --- PROJE SAHİBİ ---
        vurguluYaz("\nPROJE YÖNETİCİSİ VE BAŞ YAZILIMCI");
        bekle(1000);
        yesilYaz("Yunus Emir Gemici\n");
        bekle(1000);

        vurguluYaz("\nOYUN TASARIMI VE MEKANİKLER");
        bekle(1000);
        yesilYaz("Yunus Emir Gemici\n");
        bekle(1500);

        // --- SENARYO ---
        vurguluYaz("\nSENARYO VE KURGU");
        bekle(1000);
        yesilYaz("Emir Yiğit Ünleyen\n");
        bekle(1000);
        yesilYaz("Kaan Öztürk\n");
        bekle(1500);

        // --- CAST (SESLENDİRME) ---
        maviYaz("\n===================================");
        vurguluYaz("    SESLENDİRME KADROSU (CAST)     ");
        maviYaz("===================================");
        bekle(1000);

        morYaz("\nEvent Anlatıcısı");
        bekle(800);
        yesilYaz("-> Yunus Emir Gemici\n");
        bekle(1200);

        morYaz("\nEnver Paşa");
        bekle(800);
        yesilYaz("-> Yunus Emir Gemici\n");
        bekle(1200);

        morYaz("\nMustafa Kamal Atatürk");
        bekle(800);
        yesilYaz("-> Yunus Emir Gemici\n");
        bekle(1200);

        morYaz("\nTansu Çiller");
        bekle(800);
        yesilYaz("-> Yunus Emir Gemici\n");
        bekle(1200);

        morYaz("\nVeli Küçük");
        bekle(800);
        yesilYaz("-> Yunus Emir Gemici\n");
        bekle(1200);

        morYaz("\nKara Kuvvetleri Komutanı İsmail Hakkı Karadayı");
        bekle(800);
        yesilYaz("-> Yunus Emir Gemici\n");
        bekle(1200);

        morYaz("\nZiya Gökalp Bey");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nMaarif Vekili");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nKültür Bakanlığı Müşteşarlığı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nMilli Eğitim Bakanı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nİstiklal Mahkemesi Reisi");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nGenel Kurmay Başkanı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nAdalet Bakanı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nKarakol Cemiyeti Reisi");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nKuşçubaşı Eşref");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nCavit Paşa");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nSovyet Politik Komiseri");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nNurettin Paşa");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nStalin");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nMahmut Kemal Paşa");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nLenin");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nMaaliye Nazırı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nAhlak Zabıtı Reisi");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nAhlak Zabıtası");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nBelediye Reisi");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nLojistik Subayı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nTuran Ordusu Komutanı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nDirenişçi Lideri");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nİran Sınırı Komutanı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nBeyaz Rus Generali");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nJapon Ateşesi");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nKurmay Yüzbaşı");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nVali Mehmet Lütfullah Bilgin:");
        bekle(800);
        yesilYaz("-> Emir Yiğit Ünleyen\n");
        bekle(1200);

        morYaz("\nGenelkurmay Başkanı Doğan Güreş");
        bekle(800);
        yesilYaz("-> Yahya Dayıoğlu\n");
        bekle(1200);

        morYaz("\n\"Yeşil\" Mahmut Yıldırım");
        bekle(800);
        yesilYaz("-> Yunus Emre Mergen\n");
        bekle(1200);

        morYaz("\n İstihbaratçı Teğmen");
        bekle(800);
        yesilYaz("-> Barış Eroğlu\n");
        bekle(1200);

        morYaz("\nJandarma Asayiş Komutan Yardımcısı İlker Başbuğ");
        bekle(800);
        yesilYaz("-> Eren Dede\n");
        bekle(1200);

        morYaz("\n Hain Terörist Elebaşı Abdullah Öcalan");
        bekle(800);
        yesilYaz("-> Kaan Öztürk\n");
        bekle(1200);

        // --- TEŞEKKÜR ---
        maviYaz("\n===================================");
        vurguluYaz("         ÖZEL TEŞEKKÜRLER          ");
        maviYaz("===================================");
        bekle(1000);

        yesilYaz("\nEfsane Komutan Osman Pamukoğlu\n");
        bekle(1000);
        yesilYaz("Şanlı Türk Silahlı Kuvvetleri\n");
        bekle(2000);

        // --- KAPANIŞ ---
        System.out.println("\n");
        maviYaz("===================================");
        kirmiziYaz("          COPYRIGHT 2026           \n");
        kirmiziYaz("         OYUN SONA ERDİ            \n");
        maviYaz("===================================");

        // Son bir selam duruşu için uzun bekleme
        bekle(3000);
    }
}
