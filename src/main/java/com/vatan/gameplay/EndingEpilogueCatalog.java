package com.vatan.gameplay;

import com.vatan.ui.UiI18n;

import java.util.Locale;

/**
 * Beş bölümdeki her ulaşılabilir son için benzersiz kişisel, toplumsal ve
 * tarihî/alternatif karşılaştırmalı epilog kataloğu (TR &amp; EN).
 */
public final class EndingEpilogueCatalog {

    public record EpilogueEntry(String personalFate, String societalImpact, String historicalDistinction) {}

    private EndingEpilogueCatalog() {
    }

    public static EpilogueEntry forEnding(String chapterId, String endingKey) {
        String ch = chapterId == null ? "ch1" : chapterId.trim().toLowerCase(Locale.ROOT);
        String key = endingKey == null ? "" : endingKey.trim().toUpperCase(Locale.ROOT);
        boolean en = UiI18n.isEnglish();

        if ("ch1".equals(ch)) {
            if (key.contains("ALTIN_CAG") || key.contains("ALTIN ÇAĞ") || key.contains("REFORM") || key.contains("ADIL") || key.contains("SALTANAT")) {
                return new EpilogueEntry(
                        en ? "Prince Mustafa preserves the Amasya council intact, ushering in an alternate golden era of restrained statecraft."
                           : "Şehzade Mustafa, Amasya divanını koruyarak adalet ve ölçülü devlet aklıyla anılan alternatif bir altın çağ başlatır.",
                        en ? "Artisans, scholars, and veterans remember an empire spared from fratricidal upheaval."
                           : "Esnaf, ulema ve ocak mensupları kardeş kavgasından uzak tutulan dengeli bir dönemi vakarla anar.",
                        en ? "Alternate history — diverges from the historical execution at Aköyük (6 October 1553)."
                           : "Alternatif tarih — 6 Ekim 1553 Aköyük tarihî akışından sapar.");
            }
            if (key.contains("YENICERI_IHTILALI") || key.contains("İHTİLAL") || key.contains("ISYAN") || key.contains("TAHT")) {
                return new EpilogueEntry(
                        en ? "Carried to power by the Janissary Corps, Mustafa inherits a throne shadowed by military intervention."
                           : "Yeniçeri ocağının desteğiyle tahta yürüyen Mustafa, askerî vesayetin gölgesinde ağır bir saltanat sınavı devralır.",
                        en ? "Frontiers tremble as trade routes and Anatolian tax ledgers endure years of uncertainty."
                           : "Anadolu'daki ticaret kervanları ve sancak defterleri uzun süren bir siyasi belirsizliğin yükünü taşır.",
                        en ? "Alternate history — explores what might have followed a Janissary-backed uprising in 1553."
                           : "Alternatif tarih — 1553 seferinde yeniçeri ihtilali senaryosunun sonuçlarını kurgular.");
            }
            if (key.contains("SONMUS_OCAK") || key.contains("SÖNMÜŞ OCAK")) {
                return new EpilogueEntry(
                        en ? "Caught between palace intrigue and fractured loyalty, Mustafa's hearth dims before his reforms can take root."
                           : "Saray fitneleri ve kırılan güven arasında Amasya'daki ocak, hedefler gerçekleşmeden sessizce söner.",
                        en ? "Courts grow wary and poets record a sobering tale of mistrust."
                           : "Divanda tedirginlik hâkim olur; şairler güvensizliğin acı hikâyesini mısralara döker.",
                        en ? "Alternate tragic branch inspired by 1541–1553 court tensions."
                           : "1541–1553 saray geriliminden esinlenen alternatif trajik son.");
            }
            return new EpilogueEntry(
                    en ? "Mustafa walks into the imperial tent with quiet dignity, choosing state unity over bloodshed."
                       : "Şehzade Mustafa, kan dökülmemesi için otağ-ı hümâyûna vakarla yürür ve devlet birliğini şahsının üstünde tutar.",
                    en ? "Taşlıcalı Yahya Bey's elegy echoes across Anatolia, turning tragedy into enduring memory."
                       : "Taşlıcalı Yahya Bey'in mersiyesi Anadolu'da kuşaktan kuşağa okunarak derin bir vicdan hafızası bırakır.",
                    en ? "Historically grounded outcome (Aköyük, 6 October 1553)."
                       : "Tarihsel akışla uyumlu son (Aköyük, 6 Ekim 1553).");
        }

        if ("ch2".equals(ch)) {
            if (key.contains("MESRUTI") || key.contains("MEŞRUT")) {
                return new EpilogueEntry(
                        en ? "Sultan Abdülhamid II opens a carefully balanced constitutional transition, anchoring reform inside imperial law."
                           : "Sultan II. Abdülhamid, ihtiyatlı bir meşruti geçişi imparatorluk hukukunun güvencesiyle başlatır.",
                        en ? "Parliament, railways, and telegraph offices begin sharing the weight of a vast, changing empire."
                           : "Meclis, demiryolları ve telgraf hatları değişen imparatorluğun yükünü kurumsal bir zeminde paylaşır.",
                        en ? "Alternate history — smoother constitutional transition beyond 1908."
                           : "Alternatif tarih — 1908 sonrası daha yumuşak meşruti geçiş senaryosu.");
            }
            if (key.contains("DENGE") || key.contains("ULU_HAKAN") || key.contains("ALTIN")) {
                return new EpilogueEntry(
                        en ? "Sultan Abdülhamid II extends decades of delicate diplomacy between rival empires, keeping the treasury afloat without war."
                           : "Sultan II. Abdülhamid, rakip büyük güçler arasındaki ince dengeyi koruyarak imparatorluğu büyük bir savaştan uzak tutar.",
                        en ? "New schools, hospitals, and provincial rails leave lasting civic infrastructure."
                           : "Açılan mektepler, hastaneler ve demiryolu istasyonları vilayetlerde kalıcı bir kamu altyapısı bırakır.",
                        en ? "Alternate balance — extends the cautious diplomatic equilibrium of 1876–1908."
                           : "Alternatif denge — 1876–1908 ihtiyatlı diplomasi çizgisini daha uzun ömürlü kılar.");
            }
            if (key.contains("ERKEN_COKUS") || key.contains("ÇÖKÜŞ")) {
                return new EpilogueEntry(
                        en ? "Overwhelming debt and foreign pressure bring the palace balance to an abrupt early collapse."
                           : "Ağır borç yükü ve dış baskılar Yıldız'daki ince dengeyi erken ve sert bir çöküşe sürükler.",
                        en ? "Provinces brace for severe fiscal strain and institutional disruption."
                           : "Vilayetler ağır mali daralma ve kurumsal sarsıntının bedelini öder.",
                        en ? "Alternate early-collapse branch reflecting late-19th-century fiscal fragility."
                           : "19. yy sonu mali kırılganlığını yansıtan alternatif erken çöküş sonu.");
            }
            return new EpilogueEntry(
                    en ? "Isolated inside Yıldız Palace, the monarch carries the heavy burden of debts and shrinking frontiers alone."
                       : "Yıldız Sarayı'nın sessiz koridorlarında Sultan, ağır borçlar ve daralan sınırların yükünü tek başına omuzlar.",
                    en ? "A younger generation of officers and intellectuals increasingly seeks a parliamentary future."
                       : "Genç subay ve aydın kuşağı giderek daha yüksek sesle meşruti bir gelecek aramaya başlar.",
                    en ? "Historically grounded tension culminating in the 1908–1909 transition."
                       : "Tarihsel gerilimle uyumlu son (1908–1909 kırılması).");
        }

        if ("ch3".equals(ch)) {
            if (key.contains("TURAN")) {
                return new EpilogueEntry(
                        en ? "Enver Pasha chases the eastern horizon from Sarıkamış to Turkestan, staking everything on a sweeping union."
                           : "Enver Paşa, Kafkaslar'dan Türkistan'a uzanan büyük ülkü uğruna tüm imkânlarını tek bir ufka bağlar.",
                        en ? "Exhausted Anatolian households endure severe supply strain while distant steppes briefly ignite with hope."
                           : "Anadolu haneleri ağır ikmal yükü altında yorulurken uzak bozkırlarda kısa süreli bir heyecan doğar.",
                        en ? "Alternate history branch within the classic v3.0 Ch3 design."
                           : "Orijinal v3.0 Ch3 tasarımındaki alternatif tarih rotası.");
            }
            if (key.contains("CUMHURIYET")) {
                return new EpilogueEntry(
                        en ? "Shifting toward constitutional discipline tempers reckless offensives and strengthens civil ministries."
                           : "Meşruti ve kurumsal çizgiye yöneliş, ölçüsüz taarruzları dizginleyip sivil bakanlıkların elini güçlendirir.",
                        en ? "Society looks toward recovery, rail repair, and local self-reliance after years of war."
                           : "Toplum, yıllar süren harbin ardından onarım, demiryolu ve yerel kalkınma beklentisine döner.",
                        en ? "Alternate history branch within the classic v3.0 Ch3 design."
                           : "Orijinal v3.0 Ch3 tasarımındaki alternatif tarih rotası.");
            }
            if (key.contains("SERIAT") || key.contains("KOMUNIST")) {
                return new EpilogueEntry(
                        en ? "Radical ideological alignment redraws alliances and reshapes the ministry's inner circle."
                           : "Keskin ideolojik yöneliş, dış ittifakları ve kabinenin iç dengesini kökten yeniden biçimlendirir.",
                        en ? "Institutions and provinces undergo turbulent reorganization amid postwar exhaustion."
                           : "Savaş yorgunu taşra ve kurumlar sert bir yeniden yapılanma döneminden geçer.",
                        en ? "Alternate history branch within the classic v3.0 Ch3 design."
                           : "Orijinal v3.0 Ch3 tasarımındaki alternatif tarih rotası.");
            }
            if (key.contains("PARCALANMA") || key.contains("TESLIM") || key.contains("ERKEN") || key.contains("KAPAN")) {
                return new EpilogueEntry(
                        en ? "Early collapse terminates the campaign abruptly before the final turning point can unfold."
                           : "Erken çözülme, son kırılma noktası yaşanmadan harekâtın ve iktidarın önünü keser.",
                        en ? "Frontline morale fractures and civil supply networks struggle under sudden defeat."
                           : "Cephe morali sarsılır; sivil iaşe ve haberleşme ağları ani çöküşün yükü altında kalır.",
                        en ? "Early ending branch preserved verbatim from Beta V3.0."
                           : "Beta V3.0'dan birebir korunan erken bitiş rotası.");
            }
            return new EpilogueEntry(
                    en ? "From the Balkan Wars to exile and the Pamir hills, Enver Pasha's decade ends as a stark meditation on ambition and limits."
                       : "Balkan Harbi'nden sürgüne ve Pamir sırtlarına uzanan on yıl, hırs ile imkân sınırları arasında ağır bir ibret hikâyesi olarak kapanır.",
                    en ? "Millions of families bear the lasting scars of total war across Anatolia and the Middle East."
                       : "Anadolu ve eski Osmanlı coğrafyasında milyonlarca aile cihan harbinin silinmez izlerini taşır.",
                    en ? "Historically grounded chronicle preserved from Beta V3.0."
                       : "Beta V3.0'dan korunan tarihsel akış.");
        }

        if ("ch4".equals(ch)) {
            if (key.contains("SARSILAN") || key.contains("CEKILME") || key.contains("ÇEKİLME") || key.contains("BAD")) {
                return new EpilogueEntry(
                        en ? "Overstretched supply lines weaken the 15th Corps before winter, forcing painful eastern compromises."
                           : "Zorlanan ikmal hatları kış bastırmadan 15. Kolordu'yu yıpratır ve Doğu'da ağır tavizlere yol açar.",
                        en ? "Eastern towns and orphanages endure prolonged scarcity awaiting relief from Ankara."
                           : "Doğu kasabaları ve yetimhaneler Ankara'dan gelecek desteği beklerken uzun bir kıtlık sınavı verir.",
                        en ? "Alternate setback branch diverging from historical eastern victories."
                           : "Tarihî doğu zaferlerinden sapan alternatif zorlanma sonu.");
            }
            if (key.contains("BATI") || key.contains("ZAFER_KOPRUSU") || key.contains("SAKARYA")) {
                return new EpilogueEntry(
                        en ? "Having secured Kars, Karabekir dispatches veteran regiments and captured munitions west, turning the tide along the Sakarya."
                           : "Kars'ı kurtardıktan sonra tecrübeli tümenleri ve cephaneyi Batı'ya sevk eden Karabekir, Sakarya hattının kaderini değiştirir.",
                        en ? "Eastern workshops supply Anatolia's survival while orphans march proudly beneath the crescent banner."
                           : "Doğu'nun atölyeleri Batı Cephesi'nin nefes borusu olur; yetimhanelerdeki çocuklar yarının aydınlık yüzüne yürür.",
                        en ? "Historically grounded bridge between the Eastern and Western Fronts (1920–1921)."
                           : "Doğu ile Batı Cephesi'ni birleştiren tarihî zafer köprüsü (1920–1921).");
            }
            if (key.contains("KAFKAS")) {
                return new EpilogueEntry(
                        en ? "Karabekir holds firm deterrence along the Aras and Batum lines, securing cautious stability across the Caucasus."
                           : "Karabekir, Aras ve Batum hattında kararlı bir caydırıcılık kurarak Kafkasya'da temkinli bir denge sağlar.",
                        en ? "Border garrisons stay vigilant through freezing winters while trade quietly resumes."
                           : "Serhat garnizonları sert kış boyunca tetikte kalırken sınır ticareti yeniden canlanır.",
                        en ? "Alternate Caucasian deterrence posture."
                           : "Alternatif Kafkas caydırıcılık ve sınır dengesi sonu.");
            }
            return new EpilogueEntry(
                    en ? "Kazım Karabekir balances firm defense of the Eastern Front with patient care for thousands of war orphans."
                       : "Kazım Karabekir, Doğu Cephesi'nin sarsılmaz savunmasını binlerce savaş yetiminin şefkatli eğitimiyle birlikte yürütür.",
                    en ? "Schools, workshops, and eastern treaties lay durable civic and border foundations for the young Republic."
                       : "Yetimhane atölyeleri ve doğu antlaşmaları, genç Cumhuriyet'e kalıcı bir toplumsal ve sınır güvencesi bırakır.",
                    en ? "Grounded in the 1919–1921 Treaties of Gümrü and Kars."
                       : "1919–1921 Gümrü ve Kars antlaşmalarıyla uyumlu tarihsel temel.");
        }

        if (key.contains("END_6") || key.contains("END_7") || key.contains("ERKEN") || key.contains("RECALL") || key.contains("ÇEKİL")) {
            return new EpilogueEntry(
                    en ? "Severe losses and winter disruption shorten the brigade's command tenure before key passes stabilize."
                       : "Ağır kayıplar ve kış aksaklıkları, kritik geçitler güvene alınmadan tugay görevini erken sonlandırır.",
                    en ? "Frontier communities face lingering uncertainty awaiting renewed coordination."
                       : "Sınır köyleri yeni bir güvenlik düzenini beklerken belirsizlikle yüzleşir.",
                    en ? "Unfavorable branch preserved from Beta V3.0."
                       : "Beta V3.0'dan korunan olumsuz harekât sonu.");
        }
        return new EpilogueEntry(
                en ? "Across Hakkari's freezing ridges, command decisions weigh operational speed against the lives of every young soldier."
                   : "Hakkari'nin dondurucu sırtlarında her komuta kararı, harekât hızı ile genç Mehmetçiklerin can güvenliği arasında tartılır.",
                en ? "Mountain villages remember whether security arrived alongside fairness, open passes, and human dignity."
                   : "Sınır köyleri, güvenliğin adalet, açık geçitler ve insan onuruyla birlikte gelip gelmediğini unutmaz.",
                en ? "1993–1995 brigade operations preserved from Beta V3.0."
                   : "Beta V3.0'dan korunan 1993–1995 tugay harekât akışı.");
    }
}
