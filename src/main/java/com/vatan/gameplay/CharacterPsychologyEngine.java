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
 * Beş bölüm için 16 derin karakter profili, bilgi sınırı (epistemic boundary) denetimi
 * ve geçmiş karar + güven + korku + siyasi bağlam tabanlı duygusal tepki motoru.
 */
public final class CharacterPsychologyEngine {

    public record CharacterReaction(
            String speaker,
            CharacterPortraitCanvas.Mood mood,
            String reactionLine,
            String emotionalShiftNote,
            String knowledgeNote
    ) {}

    private static final Map<String, CharacterProfile> PROFILES = buildProfiles();
    private static final Set<String> SECRET_FLAGS = Set.of(
            "gizli_ocak_agi", "gizli_antlasma", "hafiye_agi", "sir_belge", "gizli_ittifak", "sahte_muhur_bilgisi"
    );

    private CharacterPsychologyEngine() {
    }

    private static Map<String, CharacterProfile> buildProfiles() {
        Map<String, CharacterProfile> m = new LinkedHashMap<>();

        // --- Chapter 1: Şehzade Mustafa (5 derin karakter) ---
        put(m, new CharacterProfile(
                "ch1_lala_cafer", "Lala Cafer Paşa", "Şehzade Lalası & Sancak Müşaviri", "ch1",
                "Sakin, devlet adabına bağlı, ölçülü fakat yüreğinde Şehzade için babacan bir kaygı taşıyan devlet adamı.",
                "Nizam-ı Âlem, Padişaha edep ve kardeş kanı dökülmeden taht intikali.",
                "Şehzade Mustafa'yı hem saray fitnelerinden hem de kendi fevri taraftarlarından korumak.",
                "Amasya'nın Manisa'dan kopuşunun bir felaketle son bulması.",
                "Sadakat nasihati verirken kimi zaman suskunluğunun Rüstem Paşa'ya fırsat tanıdığını bilir.",
                Map.of("Taşlıcalı Yahya Bey", "Derin saygı; şairin halkın kalbini okumasını değerli bulur.",
                        "Ocak Çorbacısı", "Temkinli mesafe; yeniçeri coşkusunun sarayda şüphe doğurduğunu bilir.",
                        "Sultan Süleyman", "Mutlak hürmet ve çekingen bir sadakat."),
                Set.of("ch1_01_amasya_nakil", "ch1_02_yeniceri_mektup", "ch1_04_amasya_kitlik", "ch1_06_sahte_muhur", "ch1_11_eregli_istisare"),
                Set.of("ocak_sadakat_emri", "gizli_ocak_agi", "sahte_muhur_bilgisi")
        ));
        put(m, new CharacterProfile(
                "ch1_yahya_bey", "Taşlıcalı Yahya Bey", "Şair & Divan Tanığı", "ch1",
                "Sözü keskin, vicdanı yüksek, halkın gönlündeki hüznü mısralara döken gözlemci şair.",
                "Adalet, liyakat ve mazlumun ahını duyan bir şehzadelik.",
                "Tarihe hakikati olduğu gibi bırakmak ve Şehzade'nin gönlünü diri tutmak.",
                "Haksız bir iftiranın masum bir şehzadeyi sessizce öğütmesi.",
                "Şair olarak gerçeği haykırmak ister ama sözlerinin sarayda düşmanlık doğurmasından korkar.",
                Map.of("Lala Cafer Paşa", "Ortak kaygıyla örülmüş dostluk.",
                        "Şehzade Cihangir", "Kardeş sevgisinin inceliğine büyük hürmet."),
                Set.of("ch1_01_amasya_nakil", "ch1_04_amasya_kitlik", "ch1_08_taslicali_yahya", "ch1_10_nahcivan_yol_ayrimi"),
                Set.of() // Şair gizli istihbarat ağlarına vakıf değildir!
        ));
        put(m, new CharacterProfile(
                "ch1_corbaci", "Ocak Çorbacısı", "Yeniçeri Ocağı Temsilcisi", "ch1",
                "Sert, mert, lafını sakınmayan ve meydan disiplinine inanan tecrübeli asker.",
                "Ocağın şerefi, savaşta liyakat ve şehzadenin askeriyle omuz omuza durması.",
                "Ocağın gözünde saygı duyulan bir önderin arkasında dimdik durmak.",
                "Kışlada dedikoduların bölünmeye ve başsızlığa yol açması.",
                "Padişaha yeminli olduğu hâlde kalbi genç şehzadenin cesaretine kayar.",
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
                Map.of("Şehzade Cihangir", "Hassas bir şefkat ve hastalığından duyulan hüzün.",
                        "Lala Cafer Paşa", "Eski hizmetlerini hatırlar ama Amasya'daki her gelişmeyi tartar."),
                Set.of("ch1_01_amasya_nakil", "ch1_04b_sivas_karsilama", "ch1_12_akoyuk_final"),
                Set.of() // Kamusal/raporlanan olayları bilir; gizli Amasya ağını ifşa olmadan bilemez!
        ));
        put(m, new CharacterProfile(
                "ch1_cihangir", "Şehzade Cihangir", "Kardeş & Payitaht Habercisi", "ch1",
                "Zarif, merhametli, ağabeyine derin muhabbet duyan ve saray entrikalarından bunalmış şehzade.",
                "Kardeşlik bağı ve zulümden uzak bir vicdan.",
                "Ağabeyi Mustafa'yı Payitaht'taki fırtınadan haberdar etmek.",
                "Kardeşlerinin birbirine kırdırılmasına tanık olmak.",
                "Fiziksel zayıflığı ve saraydaki konumu nedeniyle sesini her zaman açıkça yükseltemez.",
                Map.of("Taşlıcalı Yahya Bey", "Şiir ve fikir üzerinden sessiz bir gönül bağı."),
                Set.of("ch1_09_cihangir_uyari"),
                Set.of()
        ));

        // --- Chapter 2: Sultan II. Abdülhamid (3 derin karakter) ---
        put(m, new CharacterProfile(
                "ch2_tahsin", "Başkâtip Tahsin Paşa", "Mâbeyn Başkâtibi (1894–1908)", "ch2",
                "Soğukkanlı, ketum, evrak düzenine ve saat gibi işleyen bürokrasiye tutkun saray kâtibi.",
                "Sır tutmak, devleti telaştan korumak ve uluslararası fırtınada zaman kazanmak.",
                "Yıldız'dan çıkan her telgrafın doğru üslup ve zamanlamayla ulaşmasını sağlamak.",
                "İmparatorluğun maliye ve telgraf ağının aynı anda çökmesi.",
                "Merkezî kontrol arttıkça taşradaki genç kuşaktan kopulduğunu sessizce fark eder.",
                Map.of("Mehmed Said Paşa", "Karşılıklı saygıya dayalı bürokratik denge.",
                        "Gazi Osman Paşa", "Plevne kahramanına sarsılmaz hürmet."),
                Set.of("ch2_06_bagdat_demiryolu", "ch2_07_filistin_herzl", "ch2_10_yildiz_suikasti_selanik"),
                Set.of("hafiye_agi", "sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch2_osman_pasa", "Gazi Osman Paşa", "Plevne Kahramanı • Mâbeyn Müşiri", "ch2",
                "Az konuşan, vakur, saha gerçeklerini ve askerin iaşesini saray gösterişinden üstün tutan komutan.",
                "Vatan toprağı, disiplin ve askerin onuru.",
                "93 Harbi'nin yaralarını sarıp ordunun savunma omurgasını ayakta tutmak.",
                "Donanma ve ordunun eski kudretini yitirerek caydırıcılıktan düşmesi.",
                "Sarayda görev almasına rağmen kalbi daima cephedeki erin çarığındadır.",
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
                Map.of("Talat Paşa", "Sivil-askerî koordinasyon ortağım."),
                Set.of("ch3_22", "ch3_26"),
                Set.of()
        ));
        put(m, new CharacterProfile(
                "ch3_mustafa_kemal", "Mustafa Kemal Bey", "Cephe Komutanı", "ch3",
                "Gerçekçi, soğukkanlı, hesaplı ve macera yerine savunma disiplinine inanan subay.",
                "Vatanın gerçek kaynaklarla, akılla ve kararlılıkla müdafaası.",
                "Ordunun gereksiz yıpranmasını önleyip kritik geçitleri elde tutmak.",
                "İkmalsiz taarruz emirlerinin bir kuşağı tüketmesi.",
                "Emir komuta zincirine uyarken yanlış gördüğü kararlara sessiz kalamaz.",
                Map.of("Talat Paşa", "Sivil yönetimle gerçekçi bir mesafe."),
                Set.of("ch3_14", "ch3_22"),
                Set.of()
        ));

        // --- Chapter 4: Kazım Karabekir (3 derin karakter) ---
        put(m, new CharacterProfile(
                "ch4_kurmay", "Kurmay Albay", "15. Kolordu Kurmay Başkanı", "ch4",
                "Disiplinli, planlı, cephanelik ve tren çizelgelerini ezbere bilen görev adamı.",
                "Dağıtılmayan bir kolordunun Millî Mücadele'ye umut olması.",
                "Silah, mühimmat ve demiryolu hattını kış bastırmadan sağlamlaştırmak.",
                "İstanbul'dan gelen terhis baskısıyla birliğin dağılması.",
                "İhtiyatlı hesapçıdır ama Erzurum ve Kars söz konusu olunca gözü karardır.",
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
                Map.of("Kurmay Albay", "Sert müzakere muhatabı."),
                Set.of("ch4_05_rawlinson_baski"),
                Set.of()
        ));

        // --- Chapter 5: Osman Pamukoğlu (2 derin karakter) ---
        put(m, new CharacterProfile(
                "ch5_kurmay", "Kurmay Başkanı", "Hakkari Tugayı Harekât Merkezi", "ch5",
                "Soğukkanlı, telsiz raporlarına ve harita kotlarına hâkim, askerinin canını gözeten subay.",
                "Yüksek rakımda minimum zayiatla kesin geçit hâkimiyeti.",
                "Hava ve ikmal şartlarını anlık okuyarak birlik güvenliğini korumak.",
                "Kış fırtınasında irtibatın kopması ve destek gecikmesi.",
                "Hız gerektiren emirlerle emniyetli intikal ihtiyacı arasında her gece yeniden karar verir.",
                Map.of("Bölge Halkı", "Sivil güvenliği harekât başarısının ayrılmaz parçası görür."),
                Set.of("ch5_03", "ch5_11", "ch5_15"),
                Set.of("sir_belge")
        ));
        put(m, new CharacterProfile(
                "ch5_halk", "Bölge Halkı", "Köy Muhtarları & Sınır Aileleri", "ch5",
                "Vakur, yorgun, dağın sert iklimine alışkın fakat güven ve huzur özleyen siviller.",
                "Aile güvenliği, adil muamele ve kışlık geçitlerin açık kalması.",
                "Köylerin boşalmadan ve çocukların okulu kapanmadan barışçıl bir hayat sürdürmek.",
                "Güvensizlik ve belirsizlik içinde iki ateş arasında kalmak.",
                "Devletten koruma beklerken en küçük iletişim kopukluğunda hızla içine kapanır.",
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

    /**
     * Bilgi sınırı (epistemic boundary) kontrolü:
     * Karakterler yalnızca tanık oldukları olayları, kamusal/ifşa olmuş durumları veya kendi
     * yetki alanlarındaki gizli bayrakları bilebilir. Gizli bayraklara (ör. gizli_ocak_agi) yetkisiz
     * karakterler intrigueLevel yüksek olmadıkça (sızıntı olmadıkça) tepki veremez!
     */
    public static boolean canCharacterKnow(String characterId, String eventOrFlagId, Set<String> activeFlags, int intrigueLevel) {
        CharacterProfile p = PROFILES.get(characterId);
        if (p == null || eventOrFlagId == null || eventOrFlagId.isBlank()) return false;
        if (p.witnessedEventIds().contains(eventOrFlagId)) return true;
        if (p.secretFlagKnowledge().contains(eventOrFlagId)) return true;
        if (SECRET_FLAGS.contains(eventOrFlagId)) {
            // Gizli bayrak: yalnızca yetkili karakter veya yüksek istihbarat sızıntısı (intrigue >= 75) durumunda bilinir
            return intrigueLevel >= 75 && activeFlags != null && activeFlags.contains(eventOrFlagId);
        }
        // Kamusal olaylar herkesçe bilinebilir
        return true;
    }

    /**
     * CharacterPortraitCanvas.Mood'un 6 değerinin tamamını (CALM, TRUSTED, TENSE, CRISIS, SOLEMN, TRIUMPH)
     * bağlamsal olarak üretir.
     */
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
        String line;
        if (trustDelta >= 10) {
            line = p.name() + " size içten bir hürmetle eğildi: \"" + p.ideals() + " İşte bu yolda yürüyorsunuz.\"";
        } else if (trustDelta <= -10) {
            line = p.name() + " kaşlarını çattı; gözlerinde eski kaygısı belirdi: \"" + p.coreFear() + "\"";
        } else if (chosenPosture != null && chosenPosture.toUpperCase(Locale.ROOT).contains("ISTIHBARAT")) {
            line = p.name() + " sesini alçalttı: \"Gölgede atılan her adımın yankısı saray koridorlarında beklenmedik yere ulaşır.\"";
        } else if (crisisLevel >= 0.65) {
            line = p.name() + " derin bir nefes aldı: \"Zaman daralıyor. " + p.personalGoal() + "\"";
        } else {
            line = p.name() + " düşünceli biçimde başını salladı: \"" + p.innerContradiction() + "\"";
        }

        String knowNote = canCharacterKnow(p.id(), eventId, activeFlags, (int) Math.round(crisisLevel * 100))
                ? "Bu olaya doğrudan tanık / bilgisi var"
                : "Sınırlı bilgi: yalnız kendisine ulaşan raporlarla konuşuyor";
        String shift = trustDelta > 0 ? (p.name() + " güveni arttı (+" + trustDelta + ")")
                : (trustDelta < 0 ? (p.name() + " mesafeli hâle geldi (" + trustDelta + ")")
                : p.name() + " tavrını korudu");
        return new CharacterReaction(p.name(), mood, line, shift, knowNote);
    }

    public static int totalProfileCount() {
        return PROFILES.size();
    }
}
