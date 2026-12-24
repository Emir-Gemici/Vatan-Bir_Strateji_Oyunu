package com.vatan.gameplay;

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

    private static final Map<String, CharacterProfile> PROFILES = buildProfiles();
    private static final Set<String> SECRET_FLAGS = Set.of(
            "gizli_ocak_agi", "ocak_sadakat_emri", "gizli_antlasma", "hafiye_agi", "sir_belge", "gizli_ittifak", "sahte_mektup_bozuldu"
    );

    private CharacterPsychologyEngine() {
    }

    private static Map<String, CharacterProfile> buildProfiles() {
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
                "ch2_sureyya", "Mâbeyn Başkâtibi Süreyya Paşa", "Mâbeyn Başkâtibi (1886–1893; İkinci Kâtip 1884–1886)", "ch2",
                "Vakur, ihtiyatlı, erken ve orta saltanat yıllarında saray yazışmalarını incelikle yürüten devlet adamı.",
                "Ölçülü diplomasi, devlet sırrı ve sabırlı devlet yönetimi.",
                "Sultan'ın kararlarını kargaşa çıkarmadan vilayetlere ve sefaretlere ulaştırmak.",
                "Mali kriz ve dış müdahalenin aynı dönemde patlak vermesi.",
                "Sarayın içine kapanmasıyla toplumun nabzının zayıfladığını zaman zaman hisseder.",
                "Devlet ciddiyetini zedeleyen fevri çıkışlar.",
                "Yıldız Sarayı Orta Dönem Başkâtibi (1886–1893)",
                "1884–1893 arası saray evrak ve telgraf trafiği", 78, 70,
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

    private static void put(Map<String, CharacterProfile> m, CharacterProfile p) {
        m.put(p.id(), p);
    }

    public static List<CharacterProfile> profilesForChapter(String chapterId) {
        if (chapterId == null) return List.of();
        String ch = chapterId.trim().toLowerCase(Locale.ROOT);
        List<CharacterProfile> list = new ArrayList<>();
        for (CharacterProfile p : PROFILES.values()) {
            if (p.chapterId().equals(ch)) list.add(p);
        }
        return list;
    }

    public static Optional<CharacterProfile> findBySpeaker(String chapterId, String speaker) {
        if (speaker == null || speaker.isBlank()) return Optional.empty();
        String norm = WarMapLayout.normalize(speaker);
        String ch = chapterId == null ? "" : chapterId.trim().toLowerCase(Locale.ROOT);
        CharacterProfile best = null;
        for (CharacterProfile p : PROFILES.values()) {
            if (!ch.isEmpty() && !p.chapterId().equals(ch)) continue;
            String pn = WarMapLayout.normalize(p.name());
            String pr = WarMapLayout.normalize(p.role());
            if (pn.equals(norm) || pn.contains(norm) || norm.contains(pn)) return Optional.of(p);
            for (String tok : norm.split("[^a-z0-9]+")) {
                if (tok.length() >= 5 && (pn.contains(tok) || pr.contains(tok))) {
                    best = p;
                }
            }
        }
        return Optional.ofNullable(best);
    }

    public static Optional<CharacterProfile> findById(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(PROFILES.get(id));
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
            return new AutonomyResponse(false, "Uyumlu", "", 0, 0);
        }
        String norm = WarMapLayout.normalize(chosenPosture);
        boolean covert = norm.contains("istihbarat");
        boolean aggressive = norm.contains("askeri");
        boolean diplomatic = norm.contains("diplomasi");
        boolean boundaryCrossed = false;
        String line = "";
        int loyDelta = 0;
        int repDelta = 0;

        if ("ch1_yahya_bey".equals(p.id()) && covert) {
            boundaryCrossed = true;
            line = "\"Şehzadem, şair vicdanımla susamam: gölgede kurulan tertip halkın güvenini içeriden kemirir.\"";
            loyDelta = -6; repDelta = -4;
        } else if ("ch1_lala_cafer".equals(p.id()) && aggressive && crisisLevel >= 0.45) {
            boundaryCrossed = true;
            line = "\"Evladım, bu şartlarda kılıç göstermek ferman değil fitne doğurur; lütfen ihtiyatı elden bırakmayın!\"";
            loyDelta = -5; repDelta = -3;
        } else if ("ch2_osman_pasa".equals(p.id()) && diplomatic && crisisLevel >= 0.55) {
            boundaryCrossed = true;
            line = "\"Hünkârım, kalem masayı uzatır ama arkasında caydırıcı süngü olmazsa sözün ağırlığı kalmaz.\"";
            loyDelta = -4; repDelta = 0;
        } else if ("ch3_mustafa_kemal".equals(p.id()) && aggressive && crisisLevel >= 0.50) {
            boundaryCrossed = true;
            line = "\"Paşam, ikmalsiz ve hesapsız taarruz emri zafer değil, ordunun tükenişidir. Bu sorumluluğu uyarmadan alamam.\"";
            loyDelta = -7; repDelta = -2;
        } else if ("ch4_ogretmen".equals(p.id()) && aggressive && crisisLevel >= 0.50) {
            boundaryCrossed = true;
            line = "\"Paşam, cephe kadar bu çocukların ocağı da vatan toprağıdır; kışlık erzakı tamamen kısmayın.\"";
            loyDelta = -6; repDelta = -3;
        } else if ("ch5_halk".equals(p.id()) && aggressive && trust < 10) {
            boundaryCrossed = true;
            line = "\"Köy yolları ve sivil güvenliği göz ardı edilirse dağda kazanılan sükûnet uzun sürmez.\"";
            loyDelta = -8; repDelta = -5;
        } else if (loyalty < 35 && trust < -15) {
            boundaryCrossed = true;
            line = p.name() + " mesafeli bir sesle karşılık verir: \"Artık bu yolda ne kadar güvenle yürüyebileceğimizden emin değilim.\"";
            loyDelta = -4; repDelta = -2;
        }

        if (boundaryCrossed) {
            return new AutonomyResponse(true, "İtiraz / Ahlaki Sınır Uyarısı", line, loyDelta, repDelta);
        }
        return new AutonomyResponse(false, "Uyumlu / Görev Başında", "", trust >= 20 ? 3 : 0, trust >= 25 ? 2 : 0);
    }

    /**
     * Bilgi sınırı (epistemic boundary) kontrolü — fail-closed.
     */
    public static boolean canCharacterKnow(String characterId, String eventOrFlagId, Set<String> activeFlags, int intrigueLevel) {
        CharacterProfile p = PROFILES.get(characterId);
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
        String resolvedName = (speaker == null || speaker.isBlank()) ? "Divan Heyeti" : speaker;

        if (opt.isEmpty()) {
            String line = gain
                    ? "Bu kararınız mecliste güven ve kararlılık uyandırdı."
                    : (loss ? "Mecliste ağır bir sessizlik çöktü; bu adımın bedeli konuşuluyor."
                    : "Kararınız kayda geçirildi; gözler bir sonraki gelişmeye çevrildi.");
            return new CharacterReaction(resolvedName, mood, line,
                    trustDelta == 0 ? "Dengeli" : (trustDelta > 0 ? "Güven +" + trustDelta : "Güven " + trustDelta),
                    "Kamusal bağlam");
        }

        CharacterProfile p = opt.get();
        int curT = currentTrust == null ? 0 : currentTrust;
        CharacterState state = buildLiveState(p, curT, crisisLevel, List.of());
        AutonomyResponse auto = evaluateAutonomyPushback(p, chosenPosture, curT, state.loyalty(), crisisLevel);

        String normPosture = WarMapLayout.normalize(chosenPosture);
        String roleNorm = WarMapLayout.normalize(p.role() + " " + p.politicalStanding());
        boolean isForeign = p.id().contains("rawlinson") || roleNorm.contains("ingiliz") || roleNorm.contains("alman") || roleNorm.contains("elci");
        boolean isPoet = roleNorm.contains("sair") || roleNorm.contains("edeb") || p.id().contains("yahya");
        boolean isMilitary = roleNorm.contains("pasa") || roleNorm.contains("komutan") || roleNorm.contains("albay")
                || roleNorm.contains("serasker") || roleNorm.contains("ocak") || roleNorm.contains("tugay") || roleNorm.contains("kolordu");
        boolean isCivilian = roleNorm.contains("halk") || roleNorm.contains("sivil") || roleNorm.contains("ogretmen") || roleNorm.contains("yetim");

        String line;
        if (auto.pushedBack()) {
            mood = CharacterPortraitCanvas.Mood.TENSE;
            line = p.name() + " açıkça itiraz etti: " + auto.dialogueLine();
        } else if (trustDelta >= 10) {
            line = isForeign
                    ? p.name() + " resmî bir not düştü: \"Bu ölçülü tutumunuz raporlarımızda olumlu karşılık buldu.\""
                    : (isPoet ? p.name() + " tebessümle divitini kaldırdı: \"Bu adalet mısralara layık; gönlümüzdeki nizam budur.\""
                    : (isMilitary ? p.name() + " topuk vurup selam verdi: \"Kararınız cephede sarsılmaz bir düzen ve moral kazandırdı!\""
                    : (isCivilian ? p.name() + " içten bir rahatlamayla konuştu: \"Bu şefkatli karar ocaklarımızı yeniden ısıttı.\""
                    : p.name() + " hürmetle eğildi: \"Evrak ve divan aklı adına tam da gereken ölçüyü korudunuz.\"")));
        } else if (trustDelta <= -10) {
            line = isForeign
                    ? p.name() + " soğuk biçimde başını salladı: \"Bu adım, masadaki güveni ve antlaşma zeminini zedeliyor.\""
                    : (isPoet ? p.name() + " mahzun biçimde sustu: \"Korkarım halkın vicdanında ince bir yara açıldı.\""
                    : (isMilitary ? p.name() + " sert bir bakış attı: \"Disiplin ve güven sarsılırsa en sağlam mevzi bile çözülür!\""
                    : (isCivilian ? p.name() + " kaygıyla geri çekildi: \"Ağır yük yine sivilin omzuna bindi.\""
                    : p.name() + " kaşlarını çattı: \"Devlet hafızasındaki en eski endişem yeniden uyanıyor.\"")));
        } else if (normPosture.contains("istihbarat")) {
            line = isForeign
                    ? p.name() + " dosyasını kapattı: \"Sessiz kanallardan yürütülen hamleleri yakından izleyeceğiz.\""
                    : (isMilitary ? p.name() + " haritaya eğildi: \"Gözümüz sahada kalsın; gölgedeki bilgi doğru anda altın değerindedir.\""
                    : p.name() + " sesini alçalttı: \"Gölgede atılan her adımın yankısı koridorlarda beklenmedik yere ulaşır.\"");
        } else if (crisisLevel >= 0.65) {
            line = isMilitary
                    ? p.name() + " kısaca rapor verdi: \"Fırtına şiddetleniyor; şimdi birlik ve net emir vakti!\""
                    : p.name() + " derin bir nefes aldı: \"Zaman daralıyor; metanetimizi ve soğukkanlılığımızı korumalıyız.\"";
        } else {
            line = isPoet
                    ? p.name() + " düşünceli mırıldandı: \"Her hükmün defterde görünmeyen bir yankısı vardır.\""
                    : (isMilitary ? p.name() + " harita kenarını düzeltti: \"Emriniz anlaşıldı; sahadaki karşılığını dikkatle izleyeceğiz.\""
                    : p.name() + " düşünceli biçimde başını salladı: \"Her kararın görünenden uzun bir gölgesi vardır.\"");
        }

        String knowNote = canCharacterKnow(p.id(), eventId, activeFlags, 0)
                ? "Bu olaya doğrudan tanık / bilgisi var"
                : "Sınırlı bilgi: yalnız kendisine ulaşan raporlarla konuşuyor";
        String shift = (auto.pushedBack() ? "[OTONOM İTİRAZ] " : "")
                + p.name() + " • Güven " + (trustDelta >= 0 ? "+" + trustDelta : trustDelta)
                + " • Sadakat " + Math.max(0, Math.min(100, state.loyalty() + auto.loyaltyDelta())) + "%"
                + " • İtibar " + Math.max(0, Math.min(100, state.reputation() + auto.reputationDelta())) + "%";
        return new CharacterReaction(p.name(), mood, line, shift, knowNote);
    }

    public static int totalProfileCount() {
        return PROFILES.size();
    }
}
