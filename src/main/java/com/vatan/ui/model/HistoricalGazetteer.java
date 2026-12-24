package com.vatan.ui.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Gerçek WGS84 enlem/boylam, rakım (metre) ve doğrulanmış tarihsel-stratejik bilgi içeren dijital ikiz yer adları sözlüğü.
 */
public final class HistoricalGazetteer {
    public record GeoPlace(
            String key,
            String displayName,
            double lon,
            double lat,
            int elevationMeters,
            boolean capital,
            String historicalNote
    ) {
        public String formattedCoords() {
            return String.format(Locale.US, "%.2f°K, %.2f°D • %d m", lat, lon, elevationMeters);
        }
    }

    private static final Map<String, GeoPlace> OTTOMAN_PLACES;
    private static final Map<String, GeoPlace> HAKKARI_PLACES;

    static {
        Map<String, GeoPlace> o = new LinkedHashMap<>();
        // Başkent & Balkanlar / Avrupa / Kuzey Afrika
        o.put("Istanbul", new GeoPlace("Istanbul", "İstanbul", 28.98, 41.01, 40, true,
                "Osmanlı İmparatorluğu'nun Payitahtı (1453–1922). Boğazlar'ın kilidi, Topkapı ve Yıldız saraylarının merkezi."));
        o.put("Edirne", new GeoPlace("Edirne", "Edirne", 26.56, 41.68, 42, false,
                "Eski payitaht ve Trakya'nın serhat kalesi. Balkan Harbi'nde Şükrü Paşa'nın 155 günlük savunmasıyla simgeleşti."));
        o.put("Canakkale", new GeoPlace("Canakkale", "Çanakkale", 26.41, 40.15, 20, false,
                "Çanakkale Boğazı'nın kapısı. 1915'te 'Çanakkale Geçilmez' destanının yazıldığı kutsal cephe."));
        o.put("Selanik", new GeoPlace("Selanik", "Selanik", 22.94, 40.64, 15, false,
                "Rumeli'nin en önemli liman ve ticaret merkezi; İttihat ve Terakki hareketinin kalbi."));
        o.put("Manastır", new GeoPlace("Manastır", "Manastır", 21.33, 41.03, 615, false,
                "3. Ordu ve Manastır Askerî İdadisi'ne ev sahipliği yapan stratejik Makedonya sancağı."));
        o.put("Balkanlar", new GeoPlace("Balkanlar", "Balkanlar", 23.32, 42.70, 560, false,
                "Tuna boyundan Plevne ve Dömeke'ye uzanan, asırlar boyu imparatorluğun batı siperi olan coğrafya."));
        o.put("Trablusgarp", new GeoPlace("Trablusgarp", "Trablusgarp", 13.19, 32.89, 25, false,
                "1911–1912'de Enver Bey ve Mustafa Kemal'in İtalyan işgaline karşı yerel halkla direndiği son Kuzey Afrika vilayeti."));

        // Anadolu & Doğu Cephesi & Kafkasya
        o.put("Manisa", new GeoPlace("Manisa", "Manisa", 27.43, 38.61, 71, false,
                "Tarihî Saruhan Sancağı; tahta en yakın şehzade sancağı. Şehzade Mustafa burada 1533–1541 arası sancakbeyliği yaptı."));
        o.put("Anadolu", new GeoPlace("Anadolu", "Anadolu", 32.80, 38.73, 1050, false,
                "Türk vatanının ve imparatorluğun ana gövdesi; iaşe, asker ve irfan kaynağı."));
        o.put("Ankara", new GeoPlace("Ankara", "Ankara", 32.85, 39.93, 890, false,
                "23 Nisan 1920'de TBMM'nin açıldığı ve Millî Mücadele'nin karargâhı olan bozkır kalesi."));
        o.put("Konya", new GeoPlace("Konya", "Konya", 32.48, 37.87, 1016, false,
                "Selçuklu mirası kadim merkez. 6 Ekim 1553'te Ereğli/Aköyük Ovası'nda Şehzade Mustafa'nın imtihanına sahne oldu."));
        o.put("Amasya", new GeoPlace("Amasya", "Amasya", 35.83, 40.65, 411, true,
                "Yeşilırmak vadisindeki Şehzadeler Şehri (1541–1553). Hem ilim ve sanat merkezi hem doğu serhaddi."));
        o.put("Trabzon", new GeoPlace("Trabzon", "Trabzon", 39.72, 41.00, 35, false,
                "Karadeniz'in kilit limanı; İstiklal Harbi'nde İnebolu'ya ve Batı Cephesi'ne uzanan can damarı."));
        o.put("Erzurum", new GeoPlace("Erzurum", "Erzurum", 41.27, 39.90, 1890, true,
                "Doğu Anadolu'nun kalesi. 15. Kolordu'nun, Erzurum Kongresi'nin ve Gürbüz Çocuklar Ordusu'nun merkezi."));
        o.put("Sarikamis", new GeoPlace("Sarikamis", "Sarıkamış", 42.59, 40.33, 2100, false,
                "Allahuekber Dağları eteğinde 1914–1915 kış faciasının ve Eylül 1920 kurtuluş zaferinin mekânı."));
        o.put("Kars", new GeoPlace("Kars", "Kars", 43.09, 40.60, 1768, false,
                "40 yıllık esaretin ardından 30 Ekim 1920'de Kazım Karabekir'in 15. Kolordusu'nca kurtarılan serhat şehri."));
        o.put("Batum", new GeoPlace("Batum", "Batum", 41.64, 41.62, 10, false,
                "Doğu Karadeniz'in Kafkasya'ya açılan stratejik liman kapısı."));
        o.put("Kafkas", new GeoPlace("Kafkas", "Kafkas", 44.83, 41.72, 540, false,
                "Bakü ve Türkistan'a uzanan Kafkas geçidi; 1918'de Kafkas İslam Ordusu'nun harekât alanı."));
        o.put("Van", new GeoPlace("Van", "Van", 43.40, 38.50, 1727, false,
                "Van Gölü kıyısındaki tarihî kale ve Doğu Anadolu'nun güneydoğu kilidi."));

        // Akdeniz / Orta Doğu / Arap Yarımadası
        o.put("Akdeniz", new GeoPlace("Akdeniz", "Akdeniz", 30.00, 35.60, 0, false,
                "Barbaros'tan Turgut Reis'e Osmanlı donanmasının egemenlik sahası ve dünya ticaret koridoru."));
        o.put("Kibris", new GeoPlace("Kibris", "Kıbrıs", 33.43, 35.13, 195, false,
                "Doğu Akdeniz'in batmaz gemisi; 1878'de Ayastefanos sonrası geçici idareyle İngiltere'ye devredilen ada."));
        o.put("Suriye", new GeoPlace("Suriye", "Suriye", 36.29, 33.51, 690, false,
                "Şam ve Halep hattı; Hicaz Demiryolu'nun başlangıç noktası ve 1918'de son savunma çizgisi."));
        o.put("Irak", new GeoPlace("Irak", "Irak", 44.36, 33.31, 34, false,
                "Dicle–Fırat havzası; Kut'ül Amâre zaferinin (29 Nisan 1916) kazanıldığı stratejik cephe."));
        o.put("Bagdat", new GeoPlace("Bagdat", "Bağdat", 44.40, 33.32, 34, false,
                "Berlin–Bağdat Demiryolu'nun hedef durağı ve Mezopotamya'nın tarihî yönetim merkezi."));
        o.put("Hicaz", new GeoPlace("Hicaz", "Hicaz", 39.61, 24.47, 620, false,
                "Medine-i Münevvere ve Mekke'yi kapsayan kutsal topraklar; 1900'de başlayan Hicaz Demiryolu'nun son durağı."));
        o.put("Yemen", new GeoPlace("Yemen", "Yemen", 44.21, 15.37, 2250, false,
                "Kızıldeniz ve Aden Boğazı'na hâkim yüksek dağlık vilayet; 'Yemen türkülerine' konu olan uzak cephe."));
        OTTOMAN_PLACES = Collections.unmodifiableMap(o);

        Map<String, GeoPlace> h = new LinkedHashMap<>();
        h.put("Hakkari", new GeoPlace("Hakkari", "Hakkari Tugayı", 43.74, 37.57, 1720, true,
                "Hakkari Dağ ve Komando Tugayı Karargâhı. Sarp Zap vadisi yamacında 1.720 m rakımda konumlanmıştır."));
        h.put("Cilo", new GeoPlace("Cilo", "Cilo / Uludoruk", 44.00, 37.49, 4135, false,
                "4.135 m rakımıyla Türkiye'nin en yüksek 2. zirvesi; buzul vadileri ve zorlu kış harekâtı sahası."));
        h.put("Ikiyaka", new GeoPlace("Ikiyaka", "İkiyaka Dağları", 44.46, 37.39, 3450, false,
                "Yüksekova–Şemdinli hattında 3.450 m'ye ulaşan sarp sırt; 1993 harekâtlarının kilit bölgesi."));
        h.put("Balkaya", new GeoPlace("Balkaya", "Balkaya Dağı", 44.52, 37.13, 3050, false,
                "Türkiye–Irak sınırındaki çok sarp dağ kütlesi; 1994'teki belirleyici dağ harekâtının hedefi."));
        h.put("Kato", new GeoPlace("Kato", "Kato Dağı", 43.16, 37.52, 2900, false,
                "Şırnak–Beytüşşebap arasında geçiş yollarına hâkim yüksek ve engebeli dağ silsilesi."));
        h.put("Gabar", new GeoPlace("Gabar", "Gabar Geçidi", 42.34, 37.45, 1950, false,
                "Cizre–Şırnak koridorunu kontrol eden sarp kayalık bölge."));
        h.put("KuzeyIrak", new GeoPlace("KuzeyIrak", "Kuzey Irak Sınırı", 43.62, 37.05, 1280, false,
                "Çukurca güneyi ve Zap vadisi sınır ötesi geçiş hattı."));
        h.put("Yuksekova", new GeoPlace("Yuksekova", "Yüksekova", 44.29, 37.57, 1950, false,
                "1.950 m rakımlı yüksek ova; doğu sınırının stratejik ikmal ve üs noktası."));
        h.put("Cukurca", new GeoPlace("Cukurca", "Çukurca", 43.61, 37.25, 1200, false,
                "Zap Suyu vadisinde Türkiye–Irak sıfır noktasındaki sınır ilçesi."));
        HAKKARI_PLACES = Collections.unmodifiableMap(h);
    }

    private HistoricalGazetteer() {
    }

    public static Map<String, GeoPlace> placesFor(WarMapLayout.MapProfile profile) {
        return profile == WarMapLayout.MapProfile.HAKKARI_MOUNTAINS ? HAKKARI_PLACES : OTTOMAN_PLACES;
    }

    public static GeoPlace find(WarMapLayout.MapProfile profile, String regionName) {
        if (regionName == null) {
            return null;
        }
        Map<String, GeoPlace> map = placesFor(profile);
        if (map.containsKey(regionName)) {
            return map.get(regionName);
        }
        String norm = WarMapLayout.normalize(regionName);
        for (Map.Entry<String, GeoPlace> e : map.entrySet()) {
            if (WarMapLayout.normalize(e.getKey()).equals(norm)
                    || WarMapLayout.normalize(e.getValue().displayName()).equals(norm)) {
                return e.getValue();
            }
        }
        return null;
    }
}
