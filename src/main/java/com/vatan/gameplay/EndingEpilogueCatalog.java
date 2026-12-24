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
            if (key.contains("REFORM") || key.contains("ADIL") || key.contains("SALTANAT")) {
                return new EpilogueEntry(
                        en ? "Prince Mustafa preserves the Amasya council intact, balancing paternal duty with restrained princely statecraft."
                           : "Şehzade Mustafa, Amasya divanını dağıtmayıp babaya hürmet ile ölçülü devlet aklını bir arada yaşatır.",
                        en ? "Artisans, poets, and janissary veterans remember a court spared from fratricidal panic."
                           : "Esnaf, ulema ve ocak mensupları kardeş kavgasından uzak tutulan bir şehzadelik dönemini vakarla anar.",
                        en ? "Alternate history — diverges from the historical execution at Aköyük (6 October 1553)."
                           : "Alternatif tarih — 6 Ekim 1553 Aköyük tarihî akışından sapar.");
            }
            if (key.contains("ISYAN") || key.contains("TAHT")) {
                return new EpilogueEntry(
                        en ? "Taking up arms transforms Mustafa into a reluctant claimant haunted by the shadow of civil war."
                           : "Kılıca uzanan el, Mustafa'yı iç savaşın gölgesinde yürüyen ağır bir taht sınavının merkezine taşır.",
                        en ? "Frontiers tremble as trade routes and Anatolian tax ledgers endure years of uncertainty."
                           : "Anadolu'daki ticaret kervanları ve sancak defterleri uzun süren bir siyasi belirsizliğin yükünü taşır.",
                        en ? "Alternate history — explores what might have followed open rebellion during the 1553 campaign."
                           : "Alternatif tarih — 1553 seferinde açık direniş ihtimalinin sonuçlarını kurgular.");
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
            if (key.contains("MESRUTIYET") || key.contains("DENGE") || key.contains("ALTIN")) {
                return new EpilogueEntry(
                        en ? "Sultan Abdülhamid II steers the empire beyond 1908 with telegraph precision, rail revenue, and cautious reform."
                           : "Sultan II. Abdülhamid; telgraf ağı, demiryolu geliri ve temkinli ıslahatla 1908 eşiğinin ötesine geçer.",
                        en ? "New schools, hospitals, and provincial rails leave lasting civic infrastructure."
                           : "Açılan mektepler, hastaneler ve demiryolu istasyonları vilayetlerde kalıcı bir kamu altyapısı bırakır.",
                        en ? "Alternate balance — extends the cautious diplomatic equilibrium of 1876–1908."
                           : "Alternatif denge — 1876–1908 ihtiyatlı diplomasi çizgisini daha uzun ömürlü kılar.");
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
            return new EpilogueEntry(
                    en ? "Kazım Karabekir balances firm defense of the Eastern Front with patient care for thousands of war orphans."
                       : "Kazım Karabekir, Doğu Cephesi'nin sarsılmaz savunmasını binlerce savaş yetiminin şefkatli eğitimiyle birlikte yürütür.",
                    en ? "Schools, workshops, and eastern treaties lay durable civic and border foundations for the young Republic."
                       : "Yetimhane atölyeleri ve doğu antlaşmaları, genç Cumhuriyet'e kalıcı bir toplumsal ve sınır güvencesi bırakır.",
                    en ? "Grounded in the 1919–1921 Treaties of Gümrü and Kars."
                       : "1919–1921 Gümrü ve Kars antlaşmalarıyla uyumlu tarihsel temel.");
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
