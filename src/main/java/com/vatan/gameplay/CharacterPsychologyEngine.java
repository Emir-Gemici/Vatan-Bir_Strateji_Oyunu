package com.vatan.gameplay;

import com.vatan.ui.UiI18n;
import com.vatan.ui.fx.CharacterPortraitCanvas;
import com.vatan.ui.model.WarMapLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Beş bölüm için 20 derin karakter profili, çok eksenli durum modeli
 * (güven, sadakat, itibar, ruh hâli, hatıralar), ahlaki sınır &amp; otonom itiraz
 * (pushback) değerlendirmesi ve sıkı fail-closed bilgi sınırı denetimi.
 * TR / EN dilleri dinamik olarak UiI18n üzerinden sunulur.
 */
public final class CharacterPsychologyEngine {

    public record CharacterReaction(
            String speaker,
            CharacterPortraitCanvas.Mood mood,
            String reactionLine,
            String emotionalShiftNote,
            String knowledgeNote
    ) {}

    /**
     * Tek bir güven puanına indirgenmeyen çok eksenli canlı karakter durumu.
     */
    public record CharacterState(
            String characterId,
            int trust,
            int loyalty,
            int reputation,
            CharacterPortraitCanvas.Mood mood,
            List<String> memories
    ) {}

    /**
     * Oyuncunun kararı karakterin ahlaki sınırına veya kişisel hedefine aykırıysa
     * karakterin körü körüne itaat etmeyip bağımsız uyarı/itiraz vermesini modeller.
     */
    public record AutonomyResponse(
            boolean pushedBack,
            String stanceLabel,
            String dialogueLine,
            int loyaltyDelta,
            int reputationDelta
    ) {}

    private static final Map<String, CharacterProfile> PROFILES_TR = buildProfilesTr();
    private static final Map<String, CharacterProfile> PROFILES_EN = buildProfilesEn();
    private static final Set<String> SECRET_FLAGS = Set.of(
            "gizli_ocak_agi", "ocak_sadakat_emri", "gizli_antlasma", "hafiye_agi", "sir_belge", "gizli_ittifak", "sahte_mektup_bozuldu"
    );

    private CharacterPsychologyEngine() {
    }

    private static Map<String, CharacterProfile> activeProfiles() {
        return UiI18n.isEnglish() ? PROFILES_EN : PROFILES_TR;
    }

    private static Map<String, CharacterProfile> buildProfilesTr() {
        Map<String, CharacterProfile> m = new LinkedHashMap<>();

        // --- Chapter 1: Şehzade Mustafa (6 derin karakter) ---
        put(m, new CharacterProfile(
                "ch1_lala_cafer", "Lala Cafer Paşa", "Şehzade Lalası & Sancak Müşaviri", "ch1",
                "Sakin, devlet adabına bağlı, ölçülü fakat yüreğinde Şehzade için babacan bir kaygı taşıyan devlet adamı.",
                "Nizam-ı Âlem, Padişaha edep ve kardeş kanı dökülmeden taht intikali.",
                "Şehzade Mustafa'yı hem saray fitnelerinden hem de kendi fevri taraftarlarından korumak.",
                "Amasya'nın Manisa'dan kopuşunun bir felaketle son bulması.",
                "Sadakat nasihati verirken kimi zaman suskunluğunun Rüstem Paşa'ya fırsat tanıdığını bilir.",
                "Payitaht'a karşı açık isyan ve meşruiyetin zorla yıkılması.",
                "Amasya Sancak Divanı Kıdemli Müşaviri",
                "Sancak içi danışmanlık, ulak denetimi ve protokol", 76, 72,
                Map.of("Taşlıcalı Yahya Bey", "Derin saygı; şairin halkın kalbini okumasını değerli bulur.",
                        "Ocak Çorbacısı", "Temkinli mesafe; yeniçeri coşkusunun sarayda şüphe doğurduğunu bilir.",
                        "Sultan Süleyman", "Mutlak hürmet ve çekingen bir sadakat."),
                Set.of("ch1_01_amasya_nakil", "ch1_02_yeniceri_mektup", "ch1_04_amasya_kitlik", "ch1_06_sahte_muhur", "ch1_11_eregli_istisare"),
                Set.of("ocak_sadakat_emri", "gizli_ocak_agi", "sahte_mektup_bozuldu")
        ));
        put(m, new CharacterProfile(
                "ch1_yahya_bey", "Taşlıcalı Yahya Bey", "Şair & Divan Tanığı", "ch1",
                "Sözü keskin, vicdanı yüksek, halkın gönlündeki hüznü mısralara döken gözlemci şair.",
                "Adalet, liyakat ve mazlumun ahını duyan bir şehzadelik.",
                "Tarihe hakikati olduğu gibi bırakmak ve Şehzade'nin gönlünü diri tutmak.",
                "Haksız bir iftiranın masum bir şehzadeyi sessizce öğütmesi.",
                "Şair olarak gerçeği haykırmak ister ama sözlerinin sarayda düşmanlık doğurmasından korkar.",
                "Halkın ekmeğine ve masumların vicdanına dokunan zulüm veya gizli tertip.",
                "Sancak Kültür Çevresi ve Bağımsız Tanık",
                "Edebî kayıt, halk nabzı ve ahlaki tavsiye (askerî emir yetkisi yok)", 80, 74,
                Map.of("Lala Cafer Paşa", "Ortak kaygıyla örülmüş dostluk.",
                        "Şehzade Cihangir", "Kardeş sevgisinin inceliğine büyük hürmet."),
                Set.of("ch1_01_amasya_nakil", "ch1_04_amasya_kitlik", "ch1_08_taslicali_yahya", "ch1_10_nahcivan_yol_ayrimi"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch1_corbaci", "Ocak Çorbacısı", "Yeniçeri Ocağı Temsilcisi", "ch1",
                "Sert, mert, lafını sakınmayan ve meydan disiplinine inanan tecrübeli asker.",
                "Ocağın şerefi, savaşta liyakat ve şehzadenin askeriyle omuz omuza durması.",
                "Ocağın gözünde saygı duyulan bir önderin arkasında dimdik durmak.",
                "Kışlada dedikoduların bölünmeye ve başsızlığa yol açması.",
                "Padişaha yeminli olduğu hâlde kalbi genç şehzadenin cesaretine kayar.",
                "Savaştan veya askerin hakkından kaçan korkakça tavizler.",
                "Kapıkulu Kışla İradesi Temsilcisi",
                "Bölük disiplini ve kışla nabzı (divan fermanı çıkarma yetkisi yok)", 62, 68,
                Map.of("Lala Cafer Paşa", "Fazla ihtiyatlı bulur ama devlet tecrübesine saygı duyar.",
                        "Sultan Süleyman", "Uzaklaşmış bir haşmet; seferlerde eski yakınlık aranıyor."),
                Set.of("ch1_02_yeniceri_mektup", "ch1_02b_estergon_seferi", "ch1_10_nahcivan_yol_ayrimi"),
                Set.of("gizli_ocak_agi", "ocak_sadakat_emri")
        ));
        put(m, new CharacterProfile(
                "ch1_suleyman", "Sultan Süleyman", "Osmanlı Padişahı", "ch1",
                "Haşmetli, adaletçi fakat ileri yaşta taht güvenliği konusunda giderek kuşkulu hâle gelen hükümdar.",
                "İmparatorluğun birliği, kanun ve sarsılmaz devlet otoritesi.",
                "Ömrünün son demlerinde devleti iç savaştan ve bölünmeden korumak.",
                "Gençliğinde kendi babasının yaşadığı taht krizinin tekrar etmesi.",
                "Oğlunu derinden severken kulağına gelen mühürlü raporlar kalbini taşlaştırır.",
                "Saltanat otoritesini gölgeleyen gizli ittifak ve dış yazışmalar.",
                "Devletin En Üst Meşruiyet Makamı",
                "Mutlak ferman, sefer ve azil yetkisi", 50, 96,
                Map.of("Şehzade Cihangir", "Hassas bir şefkat ve hastalığından duyulan hüzün.",
                        "Lala Cafer Paşa", "Eski hizmetlerini hatırlar ama Amasya'daki her gelişmeyi tartar."),
                Set.of("ch1_01_amasya_nakil", "ch1_04b_sivas_karsilama", "ch1_12_akoyuk_final"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch1_cihangir", "Şehzade Cihangir", "Kardeş & Payitaht Habercisi", "ch1",
                "Zarif, merhametli, ağabeyine derin muhabbet duyan ve saray entrikalarından bunalmış şehzade.",
                "Kardeşlik bağı ve zulümden uzak bir vicdan.",
                "Ağabeyi Mustafa'yı Payitaht'taki fırtınadan haberdar etmek.",
                "Kardeşlerinin birbirine kırdırılmasına tanık olmak.",
                "Fiziksel zayıflığı ve saraydaki konumu nedeniyle sesini her zaman açıkça yükseltemez.",
                "Ağabeylerinin birbirine kılıç çekmesi.",
                "Payitaht Hanedan Mensubu",
                "Özel kardeşlik mektupları ve saray içi gözlem", 88, 66,
                Map.of("Taşlıcalı Yahya Bey", "Şiir ve fikir üzerinden sessiz bir gönül bağı."),
                Set.of("ch1_09_cihangir_uyari"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch1_rustem", "Vezîriâzam Rüstem Paşa", "Sadrazam & Saray Dengesinin Mimarı", "ch1",
                "Hesapçı, maliye disiplinine düşkün, duygudan ziyade denge ve güç hesabıyla hareket eden devlet adamı.",
                "Hazine düzeni, merkezî otorite ve hanedan sürekliliği.",
                "Payitaht'ın iktidar dengesini kendi hizbinin ve merkezî düzenin lehine sabit tutmak.",
                "Yeniçeri ocağının kontrolü ele alıp divanı devre dışı bırakması.",
                "Mustafa'nın liyakatini gizliden bilse de siyasal rakibinin güçlenmesini tehdit olarak görür.",
                "Hazineyi boşaltan kontrolsüz harcama ve ocak gücüyle saraya meydan okuma.",
                "Divân-ı Hümâyûn Başveziri (1544–1553)",
                "Merkezî hazine, mühürlü yazışma ve azil önerisi", 28, 78,
                Map.of("Sultan Süleyman", "Mutlak bürokratik bağlılık; Sultan'ın kuşkularını dikkatle tartar.",
                        "Lala Cafer Paşa", "Amasya'nın ölçülü tutumunu yakından izleyen soğuk rakip."),
                Set.of("ch1_03_rustem_pasa", "ch1_06_sahte_muhur"),
                Set.of("hafiye_agi", "sahte_mektup_bozuldu")
        ));

        // --- Chapter 2: Sultan II. Abdülhamid (4 derin karakter) ---
        put(m, new CharacterProfile(
                "ch2_tahsin", "Başkâtip Tahsin Paşa", "Mâbeyn Başkâtibi (1894–1908)", "ch2",
                "Soğukkanlı, ketum, evrak düzenine ve saat gibi işleyen bürokrasiye tutkun saray kâtibi.",
                "Sır tutmak, devleti telaştan korumak ve uluslararası fırtınada zaman kazanmak.",
                "Yıldız'dan çıkan her telgrafın doğru üslup ve zamanlamayla ulaşmasını sağlamak.",
                "İmparatorluğun maliye ve telgraf ağının aynı anda çökmesi.",
                "Merkezî kontrol arttıkça taşradaki genç kuşaktan kopulduğunu sessizce fark eder.",
                "Devlet sırlarının aceleci veya dikkatsizce dışarı sızdırılması.",
                "Yıldız Sarayı Mâbeyn-i Hümâyûn Başkâtibi",
                "Resmî irade ve şifreli telgraf koordinasyonu", 82, 74,
                Map.of("Mehmed Said Paşa", "Karşılıklı saygıya dayalı bürokratik denge.",
                        "Gazi Osman Paşa", "Plevne kahramanına sarsılmaz hürmet."),
                Set.of("ch2_06_bagdat_demiryolu", "ch2_07_filistin_herzl", "ch2_10_yildiz_suikasti_selanik"),
                Set.of("hafiye_agi", "sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch2_sureyya", "Mâbeyn Başkâtibi Süreyya Paşa", "Mâbeyn Başkâtibi (1885–1894; İkinci Kâtip 1884–1885)", "ch2",
                "Vakur, ihtiyatlı, erken ve orta saltanat yıllarında saray yazışmalarını incelikle yürüten devlet adamı.",
                "Ölçülü diplomasi, devlet sırrı ve sabırlı devlet yönetimi.",
                "Sultan'ın kararlarını kargaşa çıkarmadan vilayetlere ve sefaretlere ulaştırmak.",
                "Mali kriz ve dış müdahalenin aynı dönemde patlak vermesi.",
                "Sarayın içine kapanmasıyla toplumun nabzının zayıfladığını zaman zaman hisseder.",
                "Devlet ciddiyetini zedeleyen fevri çıkışlar.",
                "Yıldız Sarayı Orta Dönem Başkâtibi (1885–1894)",
                "1884–1894 arası saray evrak ve telgraf trafiği", 78, 70,
                Map.of("Mehmed Said Paşa", "Bâb-ı Âli ile Yıldız arasında köprü kurmaya çalışan dostane ilişki."),
                Set.of("ch2_05_maarif_telgraf", "ch2_05b_ertugrul_darulaceze", "ch2_06b_hamidiye_alaylari"),
                Set.of("sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch2_osman_pasa", "Gazi Osman Paşa", "Plevne Kahramanı • Mâbeyn Müşiri", "ch2",
                "Az konuşan, vakur, saha gerçeklerini ve askerin iaşesini saray gösterişinden üstün tutan komutan.",
                "Vatan toprağı, disiplin ve askerin onuru.",
                "93 Harbi'nin yaralarını sarıp ordunun savunma omurgasını ayakta tutmak.",
                "Donanma ve ordunun eski kudretini yitirerek caydırıcılıktan düşmesi.",
                "Sarayda görev almasına rağmen kalbi daima cephedeki erin çarığındadır.",
                "Askerin onurunu zedeleyen teslimiyetçi veya dış baskıya boyun eğen kararlar.",
                "Mâbeyn Müşiri ve Askerî Otorite Simgesi",
                "Askerî ıslahat, savunma planlaması ve moral temsili", 84, 92,
                Map.of("Mehmed Said Paşa", "Diplomatik manevranın gereğini kabul eder ama silahlı caydırıcılıktan vazgeçmez."),
                Set.of("ch2_02_93_harbi", "ch2_08_domeke_zaferi"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch2_said_pasa", "Mehmed Said Paşa", "Devlet Adamı & Denge Müşaviri", "ch2",
                "Keskin zekâlı, Avrupa dengelerini yakından okuyan ve ihtiyatlı reform yanlısı devlet adamı.",
                "Büyük devletler arasındaki çıkar çatışmasını Osmanlı lehine dengelemek.",
                "Hem devletin egemenliğini hem de ıslahat ivmesini korumak.",
                "Borç ve imtiyazların ülkeyi sessiz bir yarı-sömürgeye sürüklemesi.",
                "Sarayın mutlak otoritesiyle meşrutiyet beklentisi arasında sürekli sıkışır.",
                "Egemenlikten kalıcı ödün veren mali ve siyasi imtiyazlar.",
                "Defalarca Sadrazamlık yapmış Bâb-ı Âli Devlet Adamı",
                "Kabine yürütmesi ve dış denge müzakereleri", 60, 76,
                Map.of("Başkâtip Tahsin Paşa", "Evrak ve üslup disiplini üzerinden iş birliği."),
                Set.of("ch2_01_culus_kanun", "ch2_03_berlin_kibris", "ch2_04_duyun_umumiye", "ch2_11_reval_gorusmesi"),
                Set.of("gizli_antlasma")
        ));

        // --- Chapter 3: Enver Paşa (3 derin karakter) ---
        put(m, new CharacterProfile(
                "ch3_talat", "Talat Paşa", "Dahiliye Nazırı (1917'den itibaren Sadrazam)", "ch3",
                "Sıcakkanlı ama kararlı, teşkilatçı ve pratik zekâlı sivil siyasetçi.",
                "Devletin bekası ve İttihat kabinesinin krizlerde dağılmaması.",
                "Cephedeki hızlı kararlar ile payitahttaki diplomatik-sivil dengeyi ayakta tutmak.",
                "Savaşın yorgunluğuyla iç düzenin ve iaşenin çökmesi.",
                "Enver'in cesaretine hayran olsa da zaman zaman ihtiyat çağrıları yanıtsız kalır.",
                "İç güvenliği tamamen çökertecek sorumsuz serüvenler.",
                "İttihat Kabinesi Sivil Lideri",
                "Dahiliye idaresi, sivil iaşe ve diplomatik temas", 72, 74,
                Map.of("Cemal Paşa", "Uzun yıllara dayalı yoldaşlık ve görev paylaşımı.",
                        "Mustafa Kemal Bey", "Askerî liyakatine saygı duyar, siyasi gerilimden endişelenir."),
                Set.of("ch3_01", "ch3_06", "ch3_11", "ch3_22"),
                Set.of("gizli_ittifak")
        ));
        put(m, new CharacterProfile(
                "ch3_cemal", "Cemal Paşa", "Bahriye Nazırı & 4. Ordu Komutanı", "ch3",
                "Otoriter, gururlu, uzak cephelerin lojistiğine ve idaresine odaklanan komutan.",
                "Uzak vilayetlerde düzen ve devlet haşmeti.",
                "Suriye–Filistin hattını ikmalsiz bırakmadan korumak.",
                "Payitahtın tüm kaynakları tek bir cepheye yöneltmesi.",
                "Disiplin sertliğiyle yerel halkın gönlünü kazanma hedefi sık sık çatışır.",
                "Güney cephesinin tamamen ikmalsiz terk edilmesi.",
                "Bahriye Nazırı & 4. Ordu Komutanı",
                "Donanma ve Suriye–Filistin harekât alanı", 64, 70,
                Map.of("Talat Paşa", "Sivil-askerî koordinasyon ortağı."),
                Set.of("ch3_24", "ch3_33", "ch3_36", "ch3_40", "ch3_41", "ch3_45"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch3_mustafa_kemal", "Mustafa Kemal Bey", "Cephe Komutanı", "ch3",
                "Gerçekçi, soğukkanlı, hesaplı ve macera yerine savunma disiplinine inanan subay.",
                "Vatanın gerçek kaynaklarla, akılla ve kararlılıkla müdafaası.",
                "Ordunun gereksiz yıpranmasını önleyip kritik geçitleri elde tutmak.",
                "İkmalsiz taarruz emirlerinin bir kuşağı tüketmesi.",
                "Emir komuta zincirine uyarken yanlış gördüğü kararlara sessiz kalamaz.",
                "Hesapsız ve ikmalsiz askerî taarruzlarla ordunun eritilmesi.",
                "Saha Komutanı / Kurmay Muhalefet Sesi",
                "Taktik cephe komutası ve kurmay itiraz hakkı", 48, 86,
                Map.of("Talat Paşa", "Sivil yönetimle gerçekçi bir mesafe."),
                Set.of("ch3_35", "ch3_37", "ch3_38"),
                Set.of()
        ));

        // --- Chapter 4: Kazım Karabekir (4 derin karakter) ---
        put(m, new CharacterProfile(
                "ch4_kurmay", "Kurmay Albay", "15. Kolordu Kurmay Başkanı", "ch4",
                "Disiplinli, planlı, cephanelik ve tren çizelgelerini ezbere bilen görev adamı.",
                "Dağıtılmayan bir kolordunun Millî Mücadele'ye umut olması.",
                "Silah, mühimmat ve demiryolu hattını kış bastırmadan sağlamlaştırmak.",
                "İstanbul'dan gelen terhis baskısıyla birliğin dağılması.",
                "İhtiyatlı hesapçıdır ama Erzurum ve Kars söz konusu olunca gözü karardır.",
                "15. Kolordu silahlarının denetimsiz teslim edilmesi.",
                "Doğu Cephesi Karargâh Kurmay Başkanı",
                "Lojistik, ikmal çizelgesi ve birlik intikali", 80, 76,
                Map.of("Yetimhane Başöğretmeni", "Ordunun geleceğinin çocukların eğitiminde olduğunu bilir."),
                Set.of("ch4_01_kolordu_dagitma", "ch4_08_sarikamis_harekati", "ch4_09_kars_kalesi", "ch4_11_batiya_sevkiyat"),
                Set.of("gizli_ittifak")
        ));
        put(m, new CharacterProfile(
                "ch4_ogretmen", "Yetimhane Başöğretmeni", "Gürbüz Çocuklar Okulu Mürebbisi", "ch4",
                "Şefkatli, sabırlı ve cephe kadar okul sırasını da vatan savunması gören eğitimci.",
                "Savaş yetimlerinin onurlu, eğitimli ve umutlu bireyler olarak yetişmesi.",
                "Kış şartlarında tek bir çocuğun dahi aç ve sahipsiz kalmaması.",
                "Askerî önceliklerin yetimhanelerin iaşesini gölgelemesi.",
                "Cephedeki zaferlere sevinir ama her yeni şehit haberi okul sıralarını sessizliğe boğar.",
                "Kışın yetim çocukların yakacak ve gıdasının kesilmesi.",
                "Doğu Cephesi Eğitim ve Sosyal Destek Temsilcisi",
                "Yetimhane idaresi, atölyeler ve sivil moral", 86, 78,
                Map.of("Kurmay Albay", "Kıt kaynaklarda eğitim payı için nezaketle direnir."),
                Set.of("ch4_04_gurbuz_cocuklar", "ch4_09_kars_kalesi"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch4_rawlinson", "Yarbay Alfred Rawlinson", "İtilaf Denetim Subayı", "ch4",
                "Resmî, soğuk, Londra'nın talimatlarıyla Doğu'daki fiilî güç arasında sıkışmış subay.",
                "Antlaşma şartlarının ve denetim görevinin eksiksiz uygulanması.",
                "15. Kolordu'nun silah bırakmasını raporlamak ve kendi itibarını korumak.",
                "Sahadaki kararlı irade karşısında diplomatik nüfuzunu yitirmek.",
                "Talimatları serttir fakat Karabekir'in düzenine gizli bir mesleki saygı duyar.",
                "Denetim güvenliğinin açık tehditle bozulması.",
                "İtilaf Devletleri Doğu Denetim Temsilcisi",
                "Gözlem, raporlama ve Londra ile yazışma", 35, 64,
                Map.of("Kurmay Albay", "Sert müzakere muhatabı."),
                Set.of("ch4_05_rawlinson_baski"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch4_heyet_baskani", "TBMM Doğu Heyeti Temsilcisi", "Ateşkes & Antlaşma Heyeti", "ch4",
                "Soğukkanlı, hukuki metinlere hâkim ve Ankara ile Doğu Cephesi arasında denge kuran diplomat.",
                "Misak-ı Millî sınırlarının uluslararası antlaşmalarla kalıcı tescili.",
                "Savaş kazanımını masa başında sağlam ve adil bir barışa dönüştürmek.",
                "Kafkasya'da diplomatik boşluk doğması ve yeni cephe açılması.",
                "Sert askerî talepler ile esnek diplomatik formüller arasında ince çizgide yürür.",
                "Sınır güvenliğini belirsiz bırakan aceleci antlaşmalar.",
                "TBMM Hükûmeti Doğu Antlaşma Temsilcisi",
                "Gümrü ve Kars antlaşma metni hazırlığı", 66, 72,
                Map.of("Kurmay Albay", "Askerî gücü diplomatik koz olarak kullanır."),
                Set.of("ch4_10_gumru_yol_ayrimi", "ch4_12_kars_antlasmasi_final"),
                Set.of("gizli_antlasma")
        ));

        // --- Chapter 5: Osman Pamukoğlu (3 derin karakter) ---
        put(m, new CharacterProfile(
                "ch5_kurmay", "Kurmay Başkanı", "Hakkari Tugayı Harekât Merkezi", "ch5",
                "Soğukkanlı, telsiz raporlarına ve harita kotlarına hâkim, askerinin canını gözeten subay.",
                "Yüksek rakımda minimum zayiatla kesin geçit hâkimiyeti.",
                "Hava ve ikmal şartlarını anlık okuyarak birlik güvenliğini korumak.",
                "Kış fırtınasında irtibatın kopması ve destek gecikmesi.",
                "Hız gerektiren emirlerle emniyetli intikal ihtiyacı arasında her gece yeniden karar verir.",
                "Hava desteği ve ikmal olmadan yüksek irtifa birliklerinin riske atılması.",
                "Tugay Harekât Merkezi İkinci Sorumlusu",
                "Taktik koordinasyon, telsiz ve lojistik izleme", 78, 76,
                Map.of("Bölge Halkı", "Sivil güvenliği harekât başarısının ayrılmaz parçası görür."),
                Set.of("ch5_03", "ch5_11", "ch5_15"),
                Set.of("sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch5_boluk", "Komando Bölük Komutanı", "İleri Harekât Unsuru", "ch5",
                "Cesur, saha koşullarına alışkın, genç erlerin moralini her şeyin önüne koyan subay.",
                "Silah arkadaşlığı, görev bilinci ve sıfır ihmal.",
                "Sarp sırtlardan tüm bölüğü eksiksiz ve görevi tamamlamış şekilde indirmek.",
                "Siste yön kaybı veya ağır tipide tahliye gecikmesi.",
                "Komutanının her emrine saygılıdır ama erlerin tükenmişliğini gizleyemez.",
                "İstihbaratsız ve hazırlıksız gece intikali.",
                "Saha Taktik Bölük Komutanı",
                "Saha timleri, üs güvenliği ve tahliye", 74, 72,
                Map.of("Kurmay Başkanı", "Telsizdeki sesini tüm ekibin güvencesi sayar."),
                Set.of("ch5_03", "ch5_11", "ch5_14"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch5_halk", "Bölge Halkı", "Köy Muhtarları & Sınır Aileleri", "ch5",
                "Vakur, yorgun, dağın sert iklimine alışkın fakat güven ve huzur özleyen siviller.",
                "Aile güvenliği, adil muamele ve kışlık geçitlerin açık kalması.",
                "Köylerin boşalmadan ve çocukların okulu kapanmadan barışçıl bir hayat sürdürmek.",
                "Güvensizlik ve belirsizlik içinde iki ateş arasında kalmak.",
                "Devletten koruma beklerken en küçük iletişim kopukluğunda hızla içine kapanır.",
                "Sivil halka haksızlık veya geçitlerin uzun süre kapalı kalması.",
                "Sivil Toplum & Sınır Köyleri Temsili",
                "Yerel güven, kışlık erzak ve gönüllü iletişim", 52, 65,
                Map.of("Kurmay Başkanı", "Sözünün arkasında duran komutanla güven bağı kurar."),
                Set.of("ch5_07", "ch5_11"),
                Set.of()
        ));
        return Collections.unmodifiableMap(m);
    }

    private static Map<String, CharacterProfile> buildProfilesEn() {
        Map<String, CharacterProfile> m = new LinkedHashMap<>();

        // --- Chapter 1: Prince Mustafa (6) ---
        put(m, new CharacterProfile(
                "ch1_lala_cafer", "Lala Cafer Pasha", "Princely Tutor & Provincial Counselor", "ch1",
                "Calm, bound to state decorum, measured, yet carrying a fatherly anxiety for the Prince.",
                "Imperial order, reverence for the Sultan, and succession without fratricidal bloodshed.",
                "Shield Prince Mustafa from both palace intrigue and reckless partisans.",
                "That the transfer from Manisa to Amasya ends in catastrophe.",
                "Knows his counsels of caution sometimes leave space for Rüstem Pasha.",
                "Open rebellion against the capital and violent destruction of legitimacy.",
                "Senior Advisor of the Amasya Sanjak Council",
                "Provincial counsel, courier inspection, and protocol", 76, 72,
                Map.of("Taşlıcalı Yahya Bey", "Deep respect; values the poet's insight into public feeling.",
                        "Janissary Commander", "Cautious distance; knows Janissary fervor sparks suspicion at court.",
                        "Sultan Süleyman", "Unconditional reverence and hesitant loyalty."),
                Set.of("ch1_01_amasya_nakil", "ch1_02_yeniceri_mektup", "ch1_04_amasya_kitlik", "ch1_06_sahte_muhur", "ch1_11_eregli_istisare"),
                Set.of("ocak_sadakat_emri", "gizli_ocak_agi", "sahte_mektup_bozuldu")
        ));
        put(m, new CharacterProfile(
                "ch1_yahya_bey", "Taşlıcalı Yahya Bey", "Poet & Divan Witness", "ch1",
                "Sharp-tongued, conscientious poet who turns the sorrow of the common folk into verse.",
                "Justice, merit, and a princely ear attuned to the oppressed.",
                "Record the truth for posterity and keep the Prince's conscience steady.",
                "That false slander quietly crushes an innocent heir.",
                "Wants to cry out the truth yet fears his verses will invite palace wrath.",
                "Cruelty or covert plots striking ordinary bread and innocent conscience.",
                "Provincial Literary Circle & Independent Witness",
                "Literary record, public pulse, and moral counsel (no military command)", 80, 74,
                Map.of("Lala Cafer Pasha", "Friendship forged by shared dread.",
                        "Prince Cihangir", "Warm reverence for his brotherly delicacy."),
                Set.of("ch1_01_amasya_nakil", "ch1_04_amasya_kitlik", "ch1_08_taslicali_yahya", "ch1_10_nahcivan_yol_ayrimi"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch1_corbaci", "Janissary Çorbacı", "Janissary Hearth Representative", "ch1",
                "Blunt, steadfast, plain-spoken veteran who believes in discipline on the field.",
                "Honor of the Corps, merit in battle, and a prince who stands beside his troops.",
                "Stand firm behind a leader respected by the ranks.",
                "Barracks rumors splitting the corps into leaderless factions.",
                "Sworn to the Sultan, yet his heart warms to the young prince's nerve.",
                "Timid concessions that abandon the soldiers' rights or honor.",
                "Voice of the Imperial Barracks",
                "Company discipline and troop morale (no imperial decree authority)", 62, 68,
                Map.of("Lala Cafer Pasha", "Finds him overly cautious but respects his long state service.",
                        "Sultan Süleyman", "A distant majesty; veterans miss his former closeness on campaign."),
                Set.of("ch1_02_yeniceri_mektup", "ch1_02b_estergon_seferi", "ch1_10_nahcivan_yol_ayrimi"),
                Set.of("gizli_ocak_agi", "ocak_sadakat_emri")
        ));
        put(m, new CharacterProfile(
                "ch1_suleyman", "Sultan Süleyman", "Ottoman Sultan", "ch1",
                "Majestic and law-minded, yet increasingly wary of threats to the throne in his later years.",
                "Imperial unity, law, and unshakeable state authority.",
                "Preserve the realm from civil war and fragmentation in his twilight years.",
                "A repeat of the succession crisis he witnessed under his own father.",
                "Loves his son deeply, yet sealed reports steadily harden his heart.",
                "Secret alliances and foreign correspondence shadowing imperial sovereignty.",
                "Supreme Seat of Imperial Legitimacy",
                "Absolute decree, campaign, and dismissal power", 50, 96,
                Map.of("Prince Cihangir", "Tender affection and sorrow over his frail health.",
                        "Lala Cafer Pasha", "Remembers past service while weighing every dispatch from the east."),
                Set.of("ch1_01_amasya_nakil", "ch1_04b_sivas_karsilama", "ch1_12_akoyuk_final"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch1_cihangir", "Prince Cihangir", "Brother & Palace Messenger", "ch1",
                "Gentle, compassionate, devoted to his elder brother and weary of court intrigues.",
                "Brotherly loyalty and a conscience free of cruelty.",
                "Warn Mustafa of the gathering storm in Istanbul.",
                "Watching his brothers driven to destroy one another.",
                "Frailty and court isolation keep him from raising his voice openly.",
                "Brothers drawing steel against one another.",
                "Member of the Imperial Household",
                "Private correspondence and quiet court observation", 88, 66,
                Map.of("Taşlıcalı Yahya Bey", "Quiet kinship through poetry and principle."),
                Set.of("ch1_09_cihangir_uyari"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch1_rustem", "Grand Vizier Rüstem Pasha", "Grand Vizier & Architect of Court Balance", "ch1",
                "Calculating, devoted to fiscal order, guided by power balances over sentiment.",
                "Treasury discipline, central authority, and dynastic continuity.",
                "Keep the capital's balance tilted toward his faction and central order.",
                "The Janissaries seizing the initiative and sidelining the Divan.",
                "Privately acknowledges Mustafa's competence yet treats his popularity as a threat.",
                "Reckless spending and barracks pressure defying the palace.",
                "Chief Vizier of the Imperial Divan (1544–1553)",
                "Central treasury, sealed dispatches, and dismissal recommendations", 28, 78,
                Map.of("Sultan Süleyman", "Total bureaucratic loyalty; carefully weighs the Sultan's doubts.",
                        "Lala Cafer Pasha", "A cool rival monitoring the prince's measured conduct."),
                Set.of("ch1_03_rustem_pasa", "ch1_06_sahte_muhur"),
                Set.of("hafiye_agi", "sahte_mektup_bozuldu")
        ));

        // --- Chapter 2: Sultan Abdülhamid II (4) ---
        put(m, new CharacterProfile(
                "ch2_tahsin", "Chief Secretary Tahsin Pasha", "First Secretary of the Mabeyn (1894–1908)", "ch2",
                "Composed, discreet palace secretary devoted to paperwork order and clockwork bureaucracy.",
                "Secrecy, calm governance, and buying time amid great-power storms.",
                "Ensure every telegram from Yıldız arrives with exact phrasing and timing.",
                "Simultaneous collapse of imperial finances and telegraph networks.",
                "Quietly senses that tighter central control distances the palace from younger officers.",
                "State secrets leaked through haste or carelessness.",
                "First Secretary of Yıldız Palace",
                "Official decrees and encrypted telegraph coordination", 82, 74,
                Map.of("Mehmed Said Pasha", "Bureaucratic balance built on mutual respect.",
                        "Gazi Osman Pasha", "Unshakeable reverence for the hero of Plevna."),
                Set.of("ch2_06_bagdat_demiryolu", "ch2_07_filistin_herzl", "ch2_10_yildiz_suikasti_selanik"),
                Set.of("hafiye_agi", "sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch2_sureyya", "First Secretary Süreyya Pasha", "First Secretary of the Mabeyn (1885–1894; Second Secretary 1884–1885)", "ch2",
                "Dignified, prudent statesman managing palace correspondence across the early-middle reign.",
                "Measured diplomacy, discretion, and patient statecraft.",
                "Relay imperial decisions to provinces and embassies without sparking panic.",
                "Fiscal crisis and foreign intervention erupting at the same time.",
                "Feels at times that palace seclusion dulls awareness of the public mood.",
                "Impulsive outbursts that damage the dignity of the state.",
                "Mid-Reign First Secretary of Yıldız Palace (1885–1894)",
                "Palace correspondence and telegraph traffic (1884–1894)", 78, 70,
                Map.of("Mehmed Said Pasha", "Cordial link bridging the Sublime Porte and Yıldız."),
                Set.of("ch2_05_maarif_telgraf", "ch2_05b_ertugrul_darulaceze", "ch2_06b_hamidiye_alaylari"),
                Set.of("sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch2_osman_pasa", "Gazi Osman Pasha", "Hero of Plevna • Marshal of the Palace", "ch2",
                "Quiet, austere soldier who values field realities and troop rations above palace pomp.",
                "Homeland soil, discipline, and the soldier's honor.",
                "Heal the wounds of 1877–78 and preserve the army's defensive backbone.",
                "Army and fleet losing deterrence altogether.",
                "Serves inside the palace, yet his heart remains with the infantryman at the front.",
                "Submissive concessions that wound military honor under foreign pressure.",
                "Marshal of the Palace & Symbol of Military Resolve",
                "Army reform, defense planning, and morale", 84, 92,
                Map.of("Mehmed Said Pasha", "Accepts diplomatic maneuvering but refuses to abandon deterrence."),
                Set.of("ch2_02_93_harbi", "ch2_08_domeke_zaferi"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch2_said_pasa", "Mehmed Said Pasha", "Statesman & Balance Counselor", "ch2",
                "Sharp-minded, cautious reformer deeply versed in European power politics.",
                "Turning rivalries among great powers into breathing room for the Empire.",
                "Safeguard both imperial sovereignty and reform momentum.",
                "Debt and concessions quietly turning the realm into a semi-colony.",
                "Perpetually caught between palace absolutism and constitutional demands.",
                "Permanent financial or political concessions surrendering sovereignty.",
                "Multi-Term Grand Vizier of the Sublime Porte",
                "Cabinet execution and foreign-balance talks", 60, 76,
                Map.of("Chief Secretary Tahsin Pasha", "Working partnership built on administrative rigor."),
                Set.of("ch2_01_culus_kanun", "ch2_03_berlin_kibris", "ch2_04_duyun_umumiye", "ch2_11_reval_gorusmesi"),
                Set.of("gizli_antlasma")
        ));

        // --- Chapter 3: Enver Pasha (3) ---
        put(m, new CharacterProfile(
                "ch3_talat", "Talat Pasha", "Minister of the Interior (Grand Vizier from 1917)", "ch3",
                "Warm yet resolute civilian organizer with sharp practical instincts.",
                "Survival of the state and keeping the Unionist cabinet intact under crisis.",
                "Balance swift front decisions with diplomatic and civilian stability in Istanbul.",
                "War exhaustion collapsing internal order and bread supply.",
                "Admires Enver's boldness, though his calls for restraint sometimes go unheeded.",
                "Reckless gambles that wreck domestic security.",
                "Civilian Leader of the Unionist Cabinet",
                "Interior administration, rations, and diplomatic channels", 72, 74,
                Map.of("Cemal Pasha", "Longstanding comrade and partner in command.",
                        "Mustafa Kemal Bey", "Respects his military skill while worrying over political friction."),
                Set.of("ch3_01", "ch3_06", "ch3_11", "ch3_22"),
                Set.of("gizli_ittifak")
        ));
        put(m, new CharacterProfile(
                "ch3_cemal", "Cemal Pasha", "Minister of the Navy & 4th Army Commander", "ch3",
                "Authoritative, proud commander focused on logistics across distant southern fronts.",
                "Order and imperial prestige across outer provinces.",
                "Hold the Syria–Palestine line without starving it of supplies.",
                "The capital pouring every resource into a single front.",
                "Harsh discipline often clashes with his wish to win local loyalty.",
                "Leaving the southern front completely unresupplied.",
                "Minister of the Navy & 4th Army Commander",
                "Fleet and Syria–Palestine theater", 64, 70,
                Map.of("Talat Pasha", "Civil-military coordination partner."),
                Set.of("ch3_24", "ch3_33", "ch3_36", "ch3_40", "ch3_41", "ch3_45"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch3_mustafa_kemal", "Mustafa Kemal Bey", "Frontline Commander", "ch3",
                "Realistic, cool-headed officer trusting calculated defense over adventurism.",
                "Defending the homeland with real resources, reason, and resolve.",
                "Prevent needless attrition and hold decisive terrain passes.",
                "Unsupplied offensives consuming an entire generation.",
                "Honors the chain of command yet refuses silence when orders defy reality.",
                "Squandering the army in reckless, unprovisioned offensives.",
                "Field Commander / Voice of Staff Dissent",
                "Tactical command and formal staff objection", 48, 86,
                Map.of("Talat Pasha", "Pragmatic distance from civilian leadership."),
                Set.of("ch3_35", "ch3_37", "ch3_38"),
                Set.of()
        ));

        // --- Chapter 4: Kazım Karabekir (4) ---
        put(m, new CharacterProfile(
                "ch4_kurmay", "Chief of Staff Colonel", "15th Corps Chief of Staff", "ch4",
                "Disciplined planner who knows every depot tally and train timetable by heart.",
                "Keeping an intact corps alive as the hope of the National Struggle.",
                "Secure rifles, shells, and rail corridors before winter hits.",
                "Demobilization orders from Istanbul dissolving the unit.",
                "Cautious on paper, fearless when Erzurum and Kars are at stake.",
                "Surrendering 15th Corps weapons without oversight.",
                "Eastern Front Headquarters Chief of Staff",
                "Logistics, supply timetables, and troop movement", 80, 76,
                Map.of("Orphanage Headmaster", "Knows the army's future lies in the children's classrooms."),
                Set.of("ch4_01_kolordu_dagitma", "ch4_08_sarikamis_harekati", "ch4_09_kars_kalesi", "ch4_11_batiya_sevkiyat"),
                Set.of("gizli_ittifak")
        ));
        put(m, new CharacterProfile(
                "ch4_ogretmen", "Orphanage Headmaster", "Robust Children's School Director", "ch4",
                "Compassionate educator who treats the classroom as a vital front line.",
                "Raising war orphans with dignity, education, and hope.",
                "Ensuring no child freezes or goes hungry through winter.",
                "Military demands starving the orphanages of fuel and grain.",
                "Welcomes victories at the front, yet every casualty report hushes the desks.",
                "Cutting firewood and food for orphans in midwinter.",
                "Eastern Front Education & Social Care Representative",
                "Orphanage management, workshops, and civic morale", 86, 78,
                Map.of("Chief of Staff Colonel", "Gently pushes back to protect school rations."),
                Set.of("ch4_04_gurbuz_cocuklar", "ch4_09_kars_kalesi"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch4_rawlinson", "Lt. Col. Alfred Rawlinson", "Allied Control Officer", "ch4",
                "Formal, clipped officer caught between London's orders and realities in the east.",
                "Full execution of armistice terms and inspection duties.",
                "Report the 15th Corps' disarmament and protect his mission's credibility.",
                "Losing diplomatic leverage before determined local command.",
                "Carries stern instructions yet quietly respects Karabekir's discipline.",
                "Open threats breaking inspection security.",
                "Allied Eastern Inspection Delegate",
                "Observation, reporting, and dispatches to London", 35, 64,
                Map.of("Chief of Staff Colonel", "Tough negotiating counterpart."),
                Set.of("ch4_05_rawlinson_baski"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch4_heyet_baskani", "GNA Eastern Delegate", "Armistice & Treaty Commission", "ch4",
                "Composed jurist balancing Ankara's directives with Eastern Front realities.",
                "Securing National Pact borders through durable international treaties.",
                "Turn battlefield gains into a lasting, fair settlement at the table.",
                "A diplomatic vacuum in the Caucasus reopening a new front.",
                "Walks a tightrope between firm military terms and flexible diplomacy.",
                "Hasty treaties leaving frontier security ambiguous.",
                "Grand National Assembly Eastern Treaty Representative",
                "Drafting the Treaties of Alexandropol and Kars", 66, 72,
                Map.of("Chief of Staff Colonel", "Uses military strength as diplomatic leverage."),
                Set.of("ch4_10_gumru_yol_ayrimi", "ch4_12_kars_antlasmasi_final"),
                Set.of("gizli_antlasma")
        ));

        // --- Chapter 5: Osman Pamukoğlu (3) ---
        put(m, new CharacterProfile(
                "ch5_kurmay", "Chief of Staff", "Hakkari Brigade Operations Center", "ch5",
                "Calm, radio-minded officer fluent in contour lines and protective of his troops.",
                "Holding high passes with minimal casualties.",
                "Read weather and supply windows continuously to safeguard units.",
                "Winter blizzards severing communications and delaying air support.",
                "Balances urgent orders against safe movement every single night.",
                "Sending high-altitude units out without air cover or resupply.",
                "Deputy Commander of the Brigade Ops Center",
                "Tactical coordination, radio traffic, and logistics tracking", 78, 76,
                Map.of("Local Residents", "Sees civilian safety as inseparable from operational success."),
                Set.of("ch5_03", "ch5_11", "ch5_15"),
                Set.of("sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch5_boluk", "Commando Company Commander", "Forward Operations Element", "ch5",
                "Resolute, terrain-hardened officer putting young soldiers' morale first.",
                "Comradeship, duty, and zero negligence.",
                "Bring every soldier down from the ridges with the mission completed.",
                "Fog disorientation or blizzards delaying medevac.",
                "Respects every order yet cannot hide his company's exhaustion.",
                "Unprepared night marches without reconnaissance.",
                "Field Tactical Company Commander",
                "Forward teams, base security, and evacuation", 74, 72,
                Map.of("Chief of Staff", "Treats his voice on the radio as the whole team's lifeline."),
                Set.of("ch5_03", "ch5_11", "ch5_14"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch5_halk", "Local Residents", "Village Elders & Frontier Families", "ch5",
                "Dignified, weary civilians accustomed to harsh mountains, longing for safety and calm.",
                "Family security, fair treatment, and open winter roads.",
                "Keep villages intact and schools open through peaceful seasons.",
                "Being caught between crossfire and deep uncertainty.",
                "Seeks protection yet quickly withdraws if trust or communication frays.",
                "Unfair treatment of civilians or prolonged closure of valley passes.",
                "Civic & Border Village Representation",
                "Local trust, winter staples, and voluntary liaison", 52, 65,
                Map.of("Chief of Staff", "Builds trust with commanders who keep their word."),
                Set.of("ch5_07", "ch5_11"),
                Set.of()
        ));
        return Collections.unmodifiableMap(m);
    }

    private static void put(Map<String, CharacterProfile> m, CharacterProfile p) {
        m.put(p.id(), p);
    }

    public static List<CharacterProfile> profilesForChapter(String chapterId) {
        if (chapterId == null) return List.of();
        String ch = chapterId.trim().toLowerCase(Locale.ROOT);
        List<CharacterProfile> list = new ArrayList<>();
        for (CharacterProfile p : activeProfiles().values()) {
            if (p.chapterId().equals(ch)) list.add(p);
        }
        return list;
    }

    public static Optional<CharacterProfile> findBySpeaker(String chapterId, String speaker) {
        if (speaker == null || speaker.isBlank()) return Optional.empty();
        String norm = WarMapLayout.normalize(speaker);
        String ch = chapterId == null ? "" : chapterId.trim().toLowerCase(Locale.ROOT);
        String matchedId = findMatchingId(PROFILES_TR, ch, norm);
        if (matchedId == null) {
            matchedId = findMatchingId(PROFILES_EN, ch, norm);
        }
        return matchedId == null ? Optional.empty() : Optional.ofNullable(activeProfiles().get(matchedId));
    }

    private static String findMatchingId(Map<String, CharacterProfile> pool, String ch, String norm) {
        String best = null;
        for (CharacterProfile p : pool.values()) {
            if (!ch.isEmpty() && !p.chapterId().equals(ch)) continue;
            String pn = WarMapLayout.normalize(p.name());
            String pr = WarMapLayout.normalize(p.role());
            if (pn.equals(norm) || pn.contains(norm) || norm.contains(pn)) return p.id();
            for (String tok : norm.split("[^a-z0-9]+")) {
                if (tok.length() >= 5 && (pn.contains(tok) || pr.contains(tok))) {
                    best = p.id();
                }
            }
        }
        return best;
    }

    public static Optional<CharacterProfile> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(activeProfiles().get(id));
    }

    public static CharacterState buildLiveState(CharacterProfile profile, Integer trust, double crisisLevel, List<String> memories) {
        int t = trust == null ? 0 : Math.max(-100, Math.min(100, trust));
        int loyalty = Math.max(0, Math.min(100, profile.defaultLoyalty() + t / 3 - (int) Math.round(crisisLevel * 10.0)));
        int rep = Math.max(0, Math.min(100, profile.defaultReputation() + t / 4));
        CharacterPortraitCanvas.Mood mood = computeMood(crisisLevel, t, t <= -20 || crisisLevel >= 0.65, t >= 30 && crisisLevel < 0.35);
        return new CharacterState(profile.id(), t, loyalty, rep, mood,
                memories == null ? List.of() : List.copyOf(memories));
    }

    /**
     * Bağımsız karakter tepkisi / ahlaki sınır itirazı (pushback):
     * Karakterler oyuncunun her kararına koşulsuz itaat etmez.
     */
    public static AutonomyResponse evaluateAutonomyPushback(CharacterProfile p, String chosenPosture,
                                                            int trust, int loyalty, double crisisLevel) {
        if (p == null) {
            return new AutonomyResponse(false, UiI18n.t("Uyumlu", "Aligned"), "", 0, 0);
        }
        String norm = WarMapLayout.normalize(chosenPosture);
        boolean covert = norm.contains("istihbarat") || norm.contains("intel");
        boolean aggressive = norm.contains("askeri") || norm.contains("military");
        boolean diplomatic = norm.contains("diplomasi") || norm.contains("diplomacy");
        boolean boundaryCrossed = false;
        String line = "";
        int loyDelta = 0;
        int repDelta = 0;

        if ("ch1_yahya_bey".equals(p.id()) && covert) {
            boundaryCrossed = true;
            line = UiI18n.t(
                    "\"Şehzadem, şair vicdanımla susamam: gölgede kurulan tertip halkın güvenini içeriden kemirir.\"",
                    "\"My Prince, my conscience as a poet cannot stay silent: plots laid in shadow rot public trust from within.\"");
            loyDelta = -6; repDelta = -4;
        } else if ("ch1_lala_cafer".equals(p.id()) && aggressive && crisisLevel >= 0.45) {
            boundaryCrossed = true;
            line = UiI18n.t(
                    "\"Evladım, bu şartlarda kılıç göstermek ferman değil fitne doğurur; lütfen ihtiyatı elden bırakmayın!\"",
                    "\"My boy, drawing steel in this hour breeds sedition, not order — hold fast to restraint!\"");
            loyDelta = -5; repDelta = -3;
        } else if ("ch2_osman_pasa".equals(p.id()) && diplomatic && crisisLevel >= 0.55) {
            boundaryCrossed = true;
            line = UiI18n.t(
                    "\"Hünkârım, kalem masayı uzatır ama arkasında caydırıcı süngü olmazsa sözün ağırlığı kalmaz.\"",
                    "\"Your Majesty, the pen may stretch out talks, yet words carry no weight without a bayonet behind them.\"");
            loyDelta = -4; repDelta = 0;
        } else if ("ch3_mustafa_kemal".equals(p.id()) && aggressive && crisisLevel >= 0.50) {
            boundaryCrossed = true;
            line = UiI18n.t(
                    "\"Paşam, ikmalsiz ve hesapsız taarruz emri zafer değil, ordunun tükenişidir. Bu sorumluluğu uyarmadan alamam.\"",
                    "\"Pasha, an unprovisioned offensive without calculation brings exhaustion, not victory. I cannot bear that charge silently.\"");
            loyDelta = -7; repDelta = -2;
        } else if ("ch4_ogretmen".equals(p.id()) && aggressive && crisisLevel >= 0.50) {
            boundaryCrossed = true;
            line = UiI18n.t(
                    "\"Paşam, cephe kadar bu çocukların ocağı da vatan toprağıdır; kışlık erzakı tamamen kısmayın.\"",
                    "\"Pasha, these children's hearths are homeland soil as much as the front; do not strip their winter rations bare.\"");
            loyDelta = -6; repDelta = -3;
        } else if ("ch5_halk".equals(p.id()) && aggressive && trust < 10) {
            boundaryCrossed = true;
            line = UiI18n.t(
                    "\"Köy yolları ve sivil güvenliği göz ardı edilirse dağda kazanılan sükûnet uzun sürmez.\"",
                    "\"If village roads and civilian safety are brushed aside, any calm won on the ridges will not last.\"");
            loyDelta = -8; repDelta = -5;
        } else if (loyalty < 35 && trust < -15) {
            boundaryCrossed = true;
            line = UiI18n.t(
                    p.name() + " mesafeli bir sesle karşılık verir: \"Artık bu yolda ne kadar güvenle yürüyebileceğimizden emin değilim.\"",
                    p.name() + " replies coldly: \"I am no longer certain we can walk this road in trust.\"");
            loyDelta = -4; repDelta = -2;
        }

        if (boundaryCrossed) {
            return new AutonomyResponse(true,
                    UiI18n.t("İtiraz / Ahlaki Sınır Uyarısı", "Objection / Moral Boundary Warning"),
                    line, loyDelta, repDelta);
        }
        return new AutonomyResponse(false,
                UiI18n.t("Uyumlu / Görev Başında", "Aligned / On Duty"),
                "", trust >= 20 ? 3 : 0, trust >= 25 ? 2 : 0);
    }

    /**
     * Bilgi sınırı (epistemic boundary) kontrolü — fail-closed.
     */
    public static boolean canCharacterKnow(String characterId, String eventOrFlagId, Set<String> activeFlags, int intrigueLevel) {
        CharacterProfile p = activeProfiles().get(characterId);
        if (p == null || eventOrFlagId == null || eventOrFlagId.isBlank()) return false;
        if (SECRET_FLAGS.contains(eventOrFlagId)) {
            boolean flagActive = activeFlags != null && activeFlags.contains(eventOrFlagId);
            if (!flagActive) return false;
            return p.secretFlagKnowledge().contains(eventOrFlagId) || intrigueLevel >= 75;
        }
        return p.witnessedEventIds().contains(eventOrFlagId);
    }

    public static CharacterPortraitCanvas.Mood computeMood(double crisisLevel, Integer trust,
                                                           boolean isTragicOrLoss, boolean isTriumphOrGain) {
        if (crisisLevel >= 0.72) return CharacterPortraitCanvas.Mood.CRISIS;
        if (isTragicOrLoss) return CharacterPortraitCanvas.Mood.SOLEMN;
        if (isTriumphOrGain && (trust == null || trust >= 10)) return CharacterPortraitCanvas.Mood.TRIUMPH;
        if (trust != null && trust >= 38 && crisisLevel < 0.50) return CharacterPortraitCanvas.Mood.TRUSTED;
        if (crisisLevel >= 0.45 || (trust != null && trust <= -15)) return CharacterPortraitCanvas.Mood.TENSE;
        return CharacterPortraitCanvas.Mood.CALM;
    }

    public static CharacterReaction evaluateReaction(String chapterId, String speaker, String eventId,
                                                     String chosenPosture, int trustDelta, Integer currentTrust,
                                                     double crisisLevel, Set<String> activeFlags) {
        Optional<CharacterProfile> opt = findBySpeaker(chapterId, speaker);
        boolean loss = trustDelta < -5 || crisisLevel >= 0.65;
        boolean gain = trustDelta >= 8 && crisisLevel < 0.45;
        CharacterPortraitCanvas.Mood mood = computeMood(crisisLevel, currentTrust, loss, gain);
        String resolvedName = (speaker == null || speaker.isBlank())
                ? UiI18n.t("Divan Heyeti", "Divan Council")
                : speaker;

        if (opt.isEmpty()) {
            String line = gain
                    ? UiI18n.t("Bu kararınız mecliste güven ve kararlılık uyandırdı.",
                            "Your decision inspired confidence and resolve in the council.")
                    : (loss ? UiI18n.t("Mecliste ağır bir sessizlik çöktü; bu adımın bedeli konuşuluyor.",
                            "A heavy silence fell across the chamber; the price of this step is being weighed.")
                    : UiI18n.t("Kararınız kayda geçirildi; gözler bir sonraki gelişmeye çevrildi.",
                            "Your decision has been logged; all eyes turn to what comes next."));
            String shift = trustDelta == 0
                    ? UiI18n.t("Dengeli", "Steady")
                    : UiI18n.t("Güven ", "Trust ") + (trustDelta > 0 ? "+" + trustDelta : trustDelta);
            return new CharacterReaction(resolvedName, mood, line, shift,
                    UiI18n.t("Kamusal bağlam", "Public context"));
        }

        CharacterProfile p = opt.get();
        int curT = currentTrust == null ? 0 : currentTrust;
        CharacterState state = buildLiveState(p, curT, crisisLevel, List.of());
        AutonomyResponse auto = evaluateAutonomyPushback(p, chosenPosture, curT, state.loyalty(), crisisLevel);

        String normPosture = WarMapLayout.normalize(chosenPosture);
        String roleNorm = WarMapLayout.normalize(p.role() + " " + p.politicalStanding());
        boolean isForeign = p.id().contains("rawlinson") || roleNorm.contains("ingiliz") || roleNorm.contains("alman")
                || roleNorm.contains("elci") || roleNorm.contains("allied") || roleNorm.contains("delegate");
        boolean isPoet = roleNorm.contains("sair") || roleNorm.contains("edeb") || roleNorm.contains("poet") || p.id().contains("yahya");
        boolean isMilitary = roleNorm.contains("pasa") || roleNorm.contains("komutan") || roleNorm.contains("albay")
                || roleNorm.contains("serasker") || roleNorm.contains("ocak") || roleNorm.contains("tugay")
                || roleNorm.contains("kolordu") || roleNorm.contains("corps") || roleNorm.contains("brigade")
                || roleNorm.contains("marshal") || roleNorm.contains("commander");
        boolean isCivilian = roleNorm.contains("halk") || roleNorm.contains("sivil") || roleNorm.contains("ogretmen")
                || roleNorm.contains("yetim") || roleNorm.contains("orphan") || roleNorm.contains("village") || roleNorm.contains("civic");

        String line;
        if (auto.pushedBack()) {
            mood = CharacterPortraitCanvas.Mood.TENSE;
            line = p.name() + UiI18n.t(" açıkça itiraz etti: ", " openly objected: ") + auto.dialogueLine();
        } else if (trustDelta >= 10) {
            line = isForeign
                    ? UiI18n.t(p.name() + " resmî bir not düştü: \"Bu ölçülü tutumunuz raporlarımızda olumlu karşılık buldu.\"",
                            p.name() + " entered an official note: \"This measured stance will be reflected favorably in our reports.\"")
                    : (isPoet ? UiI18n.t(p.name() + " tebessümle divitini kaldırdı: \"Bu adalet mısralara layık; gönlümüzdeki nizam budur.\"",
                            p.name() + " lifted his reed pen with a smile: \"Such justice deserves verse; this is the order we hoped for.\"")
                    : (isMilitary ? UiI18n.t(p.name() + " topuk vurup selam verdi: \"Kararınız cephede sarsılmaz bir düzen ve moral kazandırdı!\"",
                            p.name() + " snapped to attention: \"Your order restored discipline and fighting spirit along the line!\"")
                    : (isCivilian ? UiI18n.t(p.name() + " içten bir rahatlamayla konuştu: \"Bu şefkatli karar ocaklarımızı yeniden ısıttı.\"",
                            p.name() + " spoke with quiet relief: \"That merciful decree has warmed our hearths again.\"")
                    : UiI18n.t(p.name() + " hürmetle eğildi: \"Evrak ve divan aklı adına tam da gereken ölçüyü korudunuz.\"",
                            p.name() + " bowed in respect: \"You struck exactly the balance demanded by statecraft.\""))));
        } else if (trustDelta <= -10) {
            line = isForeign
                    ? UiI18n.t(p.name() + " soğuk biçimde başını salladı: \"Bu adım, masadaki güveni ve antlaşma zeminini zedeliyor.\"",
                            p.name() + " shook his head coldly: \"This move erodes trust at the table and threatens our accord.\"")
                    : (isPoet ? UiI18n.t(p.name() + " mahzun biçimde sustu: \"Korkarım halkın vicdanında ince bir yara açıldı.\"",
                            p.name() + " fell mournfully silent: \"I fear a quiet wound has opened in the people's conscience.\"")
                    : (isMilitary ? UiI18n.t(p.name() + " sert bir bakış attı: \"Disiplin ve güven sarsılırsa en sağlam mevzi bile çözülür!\"",
                            p.name() + " glared sharply: \"Once discipline and trust crack, even the strongest line unravels!\"")
                    : (isCivilian ? UiI18n.t(p.name() + " kaygıyla geri çekildi: \"Ağır yük yine sivilin omzuna bindi.\"",
                            p.name() + " stepped back in worry: \"Once more the heaviest burden falls on ordinary folk.\"")
                    : UiI18n.t(p.name() + " kaşlarını çattı: \"Devlet hafızasındaki en eski endişem yeniden uyanıyor.\"",
                            p.name() + " frowned: \"My oldest fear in the memory of the state is waking again.\""))));
        } else if (normPosture.contains("istihbarat") || normPosture.contains("intel")) {
            line = isForeign
                    ? UiI18n.t(p.name() + " dosyasını kapattı: \"Sessiz kanallardan yürütülen hamleleri yakından izleyeceğiz.\"",
                            p.name() + " shut his dossier: \"We will watch any quiet maneuvers very closely.\"")
                    : (isMilitary ? UiI18n.t(p.name() + " haritaya eğildi: \"Gözümüz sahada kalsın; gölgedeki bilgi doğru anda altın değerindedir.\"",
                            p.name() + " leaned over the map: \"Keep eyes on the field; quiet intel pays in gold at the right hour.\"")
                    : UiI18n.t(p.name() + " sesini alçalttı: \"Gölgede atılan her adımın yankısı koridorlarda beklenmedik yere ulaşır.\"",
                            p.name() + " lowered his voice: \"Every step taken in shadow echoes unexpectedly down the corridors.\""));
        } else if (crisisLevel >= 0.65) {
            line = isMilitary
                    ? UiI18n.t(p.name() + " kısaca rapor verdi: \"Fırtına şiddetleniyor; şimdi birlik ve net emir vakti!\"",
                            p.name() + " reported briskly: \"The storm is worsening — now is the hour for unity and clear orders!\"")
                    : UiI18n.t(p.name() + " derin bir nefes aldı: \"Zaman daralıyor; metanetimizi ve soğukkanlılığımızı korumalıyız.\"",
                            p.name() + " drew a deep breath: \"Time is running short; we must hold our nerve and composure.\"");
        } else {
            line = isPoet
                    ? UiI18n.t(p.name() + " düşünceli mırıldandı: \"Her hükmün defterde görünmeyen bir yankısı vardır.\"",
                            p.name() + " murmured thoughtfully: \"Every decree carries an echo unseen on the ledger.\"")
                    : (isMilitary ? UiI18n.t(p.name() + " harita kenarını düzeltti: \"Emriniz anlaşıldı; sahadaki karşılığını dikkatle izleyeceğiz.\"",
                            p.name() + " squared the map edge: \"Understood. We will watch how it holds in the field.\"")
                    : UiI18n.t(p.name() + " düşünceli biçimde başını salladı: \"Her kararın görünenden uzun bir gölgesi vardır.\"",
                            p.name() + " nodded thoughtfully: \"Every decision casts a longer shadow than it first shows.\""));
        }

        String knowNote = canCharacterKnow(p.id(), eventId, activeFlags, 0)
                ? UiI18n.t("Bu olaya doğrudan tanık / bilgisi var", "Direct witness / informed of this event")
                : UiI18n.t("Sınırlı bilgi: yalnız kendisine ulaşan raporlarla konuşuyor", "Limited knowledge: speaking only from reports received");
        String shift = (auto.pushedBack() ? UiI18n.t("[OTONOM İTİRAZ] ", "[AUTONOMOUS OBJECTION] ") : "")
                + p.name() + " • " + UiI18n.t("Güven ", "Trust ") + (trustDelta >= 0 ? "+" + trustDelta : trustDelta)
                + " • " + UiI18n.t("Sadakat ", "Loyalty ") + Math.max(0, Math.min(100, state.loyalty() + auto.loyaltyDelta())) + "%"
                + " • " + UiI18n.t("İtibar ", "Reputation ") + Math.max(0, Math.min(100, state.reputation() + auto.reputationDelta())) + "%";
        return new CharacterReaction(p.name(), mood, line, shift, knowNote);
    }

    public static int totalProfileCount() {
        return PROFILES_TR.size();
    }
}
