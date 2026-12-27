package com.vatan.gameplay;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Orijinal el emeği Chapter 3 (Enver Paşa — 65 olay) ve Chapter 5 (Osman Pamukoğlu — 17 olay)
 * sınıflarının hikâyesine ve stat matematiğine HİÇ DOKUNMADAN, "Genişletilmiş Sinematik Mod (v5.1)"
 * seçildiğinde karakter hedefleri, gecikmeli anlatı yankıları ve duygusal epilog notlarını sunan
 * salt-okunur anlatı katmanı.
 */
public final class ClassicNarrativeOverlay {

    public record CharacterAgenda(String name, String role, String goal, String conflict) {}

    public record MilestoneEcho(int turn, String speaker, String title, String text, String memoryNote) {}

    private static final List<CharacterAgenda> CH3_AGENDAS = List.of(
            new CharacterAgenda("Talat Paşa", "Dahiliye Nazırı (1917'den itibaren Sadrazam)",
                    "İttihat kabinesini ve devlet düzenini savaşın sarsıntısından ayakta tutmak.",
                    "Cephedeki hızlı kararlar ile payitahttaki diplomatik denge sık sık çatışır."),
            new CharacterAgenda("Cemal Paşa", "Bahriye Nazırı & 4. Ordu",
                    "Suriye–Filistin hattını, Arap vilayetlerini ve lojistiği korumak.",
                    "Uzak cephelerin iaşe yükü merkezî ordu öncelikleriyle yarışır."),
            new CharacterAgenda("Mustafa Kemal Bey", "Cephe Komutanı",
                    "Ordunun gerçekçi kaynaklarla savunma disiplinini koruması.",
                    "Aşırı iddialı taarruz emirlerine karşı askerî ihtiyat ve vatanın bekasını savunur.")
    );

    private static final List<CharacterAgenda> CH5_AGENDAS = List.of(
            new CharacterAgenda("Kurmay Başkanı", "Tugay Harekât Merkezi",
                    "Zorlu kış şartlarında zayiatı azaltarak geçit hâkimiyetini sürdürmek.",
                    "Hava desteği kısıtlandığında yüksek rakım intikalinde hız ile güvenlik çatışır."),
            new CharacterAgenda("Ankara / Genelkurmay", "Üst Komuta Kademesi",
                    "Sınır güvenliği ve kamuoyu moralini uzun vadeli stratejiyle uyumlu tutmak.",
                    "Bölge şartları ile merkezî beklentiler arasında sürekli bir denge gerekir."),
            new CharacterAgenda("Bölge Halkı", "Köy Muhtarları & Aileler",
                    "Sivil güvenliği, kışlık erzakı ve gündelik yaşamın huzurunu korumak.",
                    "Her askerî harekâtın sivil hayat üzerinde ağır bir güven ve vicdan karşılığı vardır.")
    );

    private static final List<MilestoneEcho> CH3_ECHOES = List.of(
            new MilestoneEcho(6, "Talat Paşa", "Harbiye Telgrafında İlk Tereddüt",
                    "Kardeşim, cephelerden gelen raporlar hem umudu hem yorgunluğu taşıyor. Unutma; sarayda da sokakta da verdiğin her kararın yankısı birkaç ay sonra kapımızı çalacak.",
                    "Talat Paşa, cephe önceliklerini hatırlıyor."),
            new MilestoneEcho(14, "Mustafa Kemal Bey", "İhtiyat ve Lojistik Uyarısı",
                    "Paşam, harita üzerinde çizilen her ok, karda ve sıcakta yürüyen canlı insanları temsil eder. İkmal hattı koparsa cesaret tek başına cepheyi tutamaz.",
                    "Kurmaylar, ikmal disiplinine dair sözlerinizi kaydediyor."),
            new MilestoneEcho(26, "Cemal Paşa", "Güneyden Gelen İkmal Raporu",
                    "Enver, demiryolu vagonları ve kömür yetersiz. Çanakkale'de nefes alırken Suriye ve Irak'taki açığı görmezden gelirsek tarih bizi ağır yargılar.",
                    "Güney cephesi lojistik yükü arttı."),
            new MilestoneEcho(40, "Teşkilat-ı Mahsusa Temsilcisi", "Cephe Gerisi Sessiz Fısıltılar",
                    "Uzayan harp, hem halkın sabrını hem ittifakın güvenini yıpratıyor. Şimdi yalnızca silahların değil, sabrın ve itidalin sınandığı dönemdeyiz.",
                    "İstihbarat, iç kamuoyundaki yorgunluğu izliyor."),
            new MilestoneEcho(56, "Kurmay Heyeti", "Son Safha ve Vicdan Muhasebesi",
                    "Geriye bakıldığında, alınan her kararın insani bedeli harita sınırlarından çok daha uzun yaşar. Zorlu yollar geçse de hatıralar peşimizi bırakmaz.",
                    "Tarihî yol ayrımının son yankısı kaydedildi.")
    );

    private static final List<MilestoneEcho> CH5_ECHOES = List.of(
            new MilestoneEcho(3, "Kurmay Başkanı", "İlk Karar Sonrası Tugay Sessizliği",
                    "Komutanım, ilk emriniz tüm bölüklerde duyuldu. Genç subaylar kararlı; ancak herkes ilk kış gecesinde ikmal ve güvenliği nasıl yöneteceğimizi izliyor.",
                    "Tugay subayları ilk kararınızı hatırlıyor."),
            new MilestoneEcho(7, "Bölge Halkı", "Kışlık İkmal ve Sivil Güvenlik",
                    "Dağların ardında fırtına sertleşti. Köylüler güvenlik kadar adil muamele ve geçitlerin açık kalmasını bekliyor.",
                    "Bölge halkının güveni sahadaki tavrınıza bağlı."),
            new MilestoneEcho(11, "Ankara / Genelkurmay", "Yüksek Rakım Koordinasyonu",
                    "Tugayın yüksek rakımdaki disiplini Ankara'da yakından takip ediliyor. Sivil kayıptan kaçınmak ve moral dengesini korumak zaferin yarısıdır.",
                    "Üst komuta koordinasyon disiplininizi değerlendiriyor."),
            new MilestoneEcho(15, "Kurmay Başkanı", "Harekât Sonrası İnsani Bilanço",
                    "Zirvelerdeki rüzgâr dinse de kaybedilen canların ve verilen emeğin ağırlığı tugay defterinde daima kalacaktır.",
                    "Harekâtın insani hatırası kayda geçti.")
    );

    private ClassicNarrativeOverlay() {
    }

    public static List<CharacterAgenda> agendasFor(String chapterId) {
        if (chapterId == null) return List.of();
        return switch (chapterId.trim().toLowerCase(Locale.ROOT)) {
            case "ch3" -> CH3_AGENDAS;
            case "ch5" -> CH5_AGENDAS;
            default -> List.of();
        };
    }

    public static MilestoneEcho localized(String chapter, MilestoneEcho source) {
        if (!com.vatan.ui.UiI18n.isEnglish()) return source;
        var entry = com.vatan.ui.StoryLocalization.classicEcho(chapter, source.title());
        if (!entry.isObject()) return source;
        return new MilestoneEcho(source.turn(), entry.path("speaker").asText(), entry.path("title").asText(),
                entry.path("text").asText(), entry.path("memoryNote").asText());
    }

    public static Optional<MilestoneEcho> echoForTurn(String chapterId, int turn) {
        return echoForTurn(chapterId, turn, "TARIHSEL");
    }

    public static Optional<MilestoneEcho> echoForTurn(String chapterId, int turn, String routeKey) {
        if (chapterId == null) return Optional.empty();
        String ch = chapterId.trim().toLowerCase(Locale.ROOT);
        String route = routeKey == null ? "TARIHSEL" : routeKey.trim().toUpperCase(Locale.ROOT);
        // Rota-özel uyum: Ch3 Tur 26 yalnızca TARIHSEL/TURAN/SERIAT/PARCALANMA dışı ana cephe bağlamına uygundur
        if ("ch3".equals(ch) && turn == 26 && ("CUMHURIYET".equals(route) || "SERIAT".equals(route))) {
            return Optional.of(new MilestoneEcho(26, "Cemal Paşa", "Cephe Gerisi ve İç Denge Raporu",
                    "Enver, cephelerin iaşe yükü kadar iç kamuoyundaki gerilim de büyüyor. Payitaht'ın düzeni sarsılırsa en güçlü ordu bile zayıflar.",
                    "İç denge ve lojistik yükü arttı."));
        }
        List<MilestoneEcho> list = switch (ch) {
            case "ch3" -> CH3_ECHOES;
            case "ch5" -> CH5_ECHOES;
            default -> List.of();
        };
        for (MilestoneEcho m : list) {
            if (m.turn == turn) return Optional.of(m);
        }
        return Optional.empty();
    }

    public static List<MilestoneEcho> allEchoesFor(String chapterId) {
        if (chapterId == null) return List.of();
        return switch (chapterId.trim().toLowerCase(Locale.ROOT)) {
            case "ch3" -> CH3_ECHOES;
            case "ch5" -> CH5_ECHOES;
            default -> List.of();
        };
    }

    public static String epilogueFor(String chapterId, Map<String, Integer> derivedTrust) {
        if (chapterId == null) return "";
        String ch = chapterId.trim().toLowerCase(Locale.ROOT);
        if ("ch3".equals(ch)) {
            int ordu = derivedTrust == null ? 0 : derivedTrust.getOrDefault("Ordu & Subaylar", 0);
            int halk = derivedTrust == null ? 0 : derivedTrust.getOrDefault("Halk Desteği", 0);
            boolean high = ordu >= 20 && halk >= 10;
            String tr = high
                    ? "Karakter Epilogu: Subay heyeti ve cephe hatıraları kararlarınızdaki cesareti övgüyle anıyor; ancak Cihan Harbi'nin ağır insani bedeli hafızalardan silinmiyor."
                    : "Karakter Epilogu: Payitahtta ve cephede derin görüş ayrılıkları kaldı; tarihçiler bu dönemi büyük umutlarla ağır trajedilerin kesiştiği bir sınav olarak yazıyor.";
            return com.vatan.ui.StoryLocalization.translateOverlayText("classicEpilogues", high ? "ch3_high" : "ch3_low", tr);
        }
        if ("ch5".equals(ch)) {
            int halk = derivedTrust == null ? 0 : derivedTrust.getOrDefault("Bölge Halkı", 0);
            int kurmay = derivedTrust == null ? 0 : derivedTrust.getOrDefault("Kurmay Heyeti", 0);
            boolean high = halk >= 10 && kurmay >= 10;
            String tr = high
                    ? "Karakter Epilogu: Tugay subayları ve sınır köyleri zorlu kış gecelerini saygıyla hatırlıyor; her kazanımın arkasındaki sabır ve fedakârlık unutulmuyor."
                    : "Karakter Epilogu: Sarp dağlardaki mücadele yalnızca haritadaki çizgileri değil, görev yapan her insanın ve sivilin kaderini derinden etkiledi.";
            return com.vatan.ui.StoryLocalization.translateOverlayText("classicEpilogues", high ? "ch5_high" : "ch5_low", tr);
        }
        return "";
    }
}
