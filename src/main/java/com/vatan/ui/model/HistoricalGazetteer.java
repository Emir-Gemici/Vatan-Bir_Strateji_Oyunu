package com.vatan.ui.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Gerçek WGS84 enlem/boylam, rakım (metre) ve doğrulanmış tarihsel-stratejik bilgi içeren dijital ikiz yer adları sözlüğü.
 */
public final class HistoricalGazetteer {
    public enum PlaceRole {
        IMPERIAL_CAPITAL,
        COMMAND_HQ,
        FORTRESS
    }

    public record GeoPlace(
            String key,
            String displayName,
            double lon,
            double lat,
            int elevationMeters,
            PlaceRole role,
            String historicalNote
    ) {
        public boolean capital() {
            return role == PlaceRole.IMPERIAL_CAPITAL;
        }

        public boolean commandHq() {
            return role == PlaceRole.COMMAND_HQ;
        }

        public String formattedCoords() {
            boolean en = com.vatan.ui.UiI18n.isEnglish();
            return String.format(Locale.US, en ? "%.2f°N, %.2f°E • %d m" : "%.2f°K, %.2f°D • %d m", lat, lon, elevationMeters);
        }
    }

    private static final Map<String, GeoPlace> OTTOMAN_PLACES;
    private static final Map<String, GeoPlace> HAKKARI_PLACES;

    static {
        Map<String, GeoPlace> o = new LinkedHashMap<>();
        // Başkent & Balkanlar / Avrupa / Kuzey Afrika
        o.put("Istanbul", new GeoPlace("Istanbul", "İstanbul", 28.98, 41.01, 40, PlaceRole.IMPERIAL_CAPITAL,
                "Osmanlı İmparatorluğu'nun Payitahtı (1453–1922). Boğazlar'ın kilidi, Topkapı ve Yıldız saraylarının merkezi."));
        o.put("Edirne", new GeoPlace("Edirne", "Edirne", 26.56, 41.68, 42, PlaceRole.FORTRESS,
                "Eski payitaht ve Trakya'nın serhat kalesi. Balkan Harbi'nde Şükrü Paşa'nın 155 günlük savunmasıyla simgeleşti."));
        o.put("Canakkale", new GeoPlace("Canakkale", "Çanakkale", 26.41, 40.15, 20, PlaceRole.FORTRESS,
                "Çanakkale Boğazı'nın kapısı. 1915'te 'Çanakkale Geçilmez' destanının yazıldığı kutsal cephe."));
        o.put("Selanik", new GeoPlace("Selanik", "Selanik", 22.94, 40.64, 15, PlaceRole.FORTRESS,
                "Rumeli'nin en önemli liman ve ticaret merkezi; İttihat ve Terakki hareketinin kalbi."));
        o.put("Manastır", new GeoPlace("Manastır", "Manastır", 21.33, 41.03, 615, PlaceRole.FORTRESS,
                "3. Ordu ve Manastır Askerî İdadisi'ne ev sahipliği yapan stratejik Makedonya sancağı."));
        o.put("Balkanlar", new GeoPlace("Balkanlar", "Balkanlar", 23.32, 42.70, 560, PlaceRole.FORTRESS,
                "Tuna boyundan Plevne ve Dömeke'ye uzanan, asırlar boyu imparatorluğun batı siperi olan coğrafya."));
        o.put("Trablusgarp", new GeoPlace("Trablusgarp", "Trablusgarp", 13.19, 32.89, 25, PlaceRole.FORTRESS,
                "1911–1912'de Enver Bey ve Mustafa Kemal'in İtalyan işgaline karşı yerel halkla direndiği son Kuzey Afrika vilayeti."));

        // Anadolu & Doğu Cephesi & Kafkasya
        o.put("Manisa", new GeoPlace("Manisa", "Manisa", 27.43, 38.61, 71, PlaceRole.FORTRESS,
                "Tarihî Saruhan Sancağı; tahta en yakın şehzade sancağı. Şehzade Mustafa burada 1533–1541 arası sancakbeyliği yaptı."));
        o.put("Anadolu", new GeoPlace("Anadolu", "Anadolu", 32.80, 38.73, 1050, PlaceRole.FORTRESS,
                "Türk vatanının ve imparatorluğun ana gövdesi; iaşe, asker ve irfan kaynağı."));
        o.put("Ankara", new GeoPlace("Ankara", "Ankara", 32.85, 39.93, 890, PlaceRole.COMMAND_HQ,
                "23 Nisan 1920'de TBMM'nin açıldığı ve Millî Mücadele'nin karargâhı olan bozkır kalesi."));
        o.put("Konya", new GeoPlace("Konya", "Konya", 32.48, 37.87, 1016, PlaceRole.FORTRESS,
                "Selçuklu mirası kadim merkez. 6 Ekim 1553'te Ereğli/Aköyük Ovası'nda Şehzade Mustafa'nın imtihanına sahne oldu."));
        o.put("Amasya", new GeoPlace("Amasya", "Amasya", 35.83, 40.65, 411, PlaceRole.COMMAND_HQ,
                "Yeşilırmak vadisindeki Şehzadeler Şehri (1541–1553). Hem ilim ve sanat merkezi hem doğu serhaddi."));
        o.put("Trabzon", new GeoPlace("Trabzon", "Trabzon", 39.72, 41.00, 35, PlaceRole.FORTRESS,
                "Karadeniz'in kilit limanı; İstiklal Harbi'nde İnebolu'ya ve Batı Cephesi'ne uzanan can damarı."));
        o.put("Erzurum", new GeoPlace("Erzurum", "Erzurum", 41.27, 39.90, 1890, PlaceRole.COMMAND_HQ,
                "Doğu Anadolu'nun kalesi. 15. Kolordu'nun, Erzurum Kongresi'nin ve Gürbüz Çocuklar Ordusu'nun merkezi."));
        o.put("Sarikamis", new GeoPlace("Sarikamis", "Sarıkamış", 42.59, 40.33, 2100, PlaceRole.FORTRESS,
                "Allahuekber Dağları eteğinde 1914–1915 kış faciasının ve Eylül 1920 kurtuluş zaferinin mekânı."));
        o.put("Kars", new GeoPlace("Kars", "Kars", 43.09, 40.60, 1768, PlaceRole.FORTRESS,
                "1878'den itibaren 40 yılı Rus idaresinde geçen toplam 42 yıllık ayrılığın ardından 30 Ekim 1920'de Kazım Karabekir'in 15. Kolordusu'nca kurtarılan serhat şehri."));
        o.put("Batum", new GeoPlace("Batum", "Batum", 41.64, 41.62, 10, PlaceRole.FORTRESS,
                "Doğu Karadeniz'in Kafkasya'ya açılan stratejik liman kapısı."));
        o.put("Kafkas", new GeoPlace("Kafkas", "Kafkas", 44.83, 41.72, 540, PlaceRole.FORTRESS,
                "Tiflis–Bakü koridorunu ve Türkistan'a uzanan Kafkas geçidini kapsayan hat; 1918'de Kafkas İslam Ordusu'nun harekât alanı."));
        o.put("Van", new GeoPlace("Van", "Van", 43.40, 38.50, 1727, PlaceRole.FORTRESS,
                "Van Gölü kıyısındaki tarihî kale ve Doğu Anadolu'nun güneydoğu kilidi."));

        // Akdeniz / Orta Doğu / Arap Yarımadası
        o.put("Akdeniz", new GeoPlace("Akdeniz", "Akdeniz", 30.00, 35.60, 0, PlaceRole.FORTRESS,
                "Barbaros'tan Turgut Reis'e Osmanlı donanmasının egemenlik sahası ve dünya ticaret koridoru."));
        o.put("Kibris", new GeoPlace("Kibris", "Kıbrıs", 33.43, 35.13, 195, PlaceRole.FORTRESS,
                "Doğu Akdeniz'in batmaz gemisi; Berlin Kongresi öncesi 4 Haziran 1878 Kıbrıs Sözleşmesi'yle geçici idaresi İngiltere'ye devredilen ada."));
        o.put("Suriye", new GeoPlace("Suriye", "Suriye", 36.29, 33.51, 690, PlaceRole.FORTRESS,
                "Şam ve Halep hattı; Hicaz Demiryolu'nun başlangıç noktası ve 1918'de son savunma çizgisi."));
        o.put("Irak", new GeoPlace("Irak", "Irak (Kut)", 45.83, 32.51, 14, PlaceRole.FORTRESS,
                "Dicle–Fırat havzası ve Kut'ül Amâre; 29 Nisan 1916'da yaklaşık 13.000 kişilik İngiliz birliğinin teslim olduğu zafer hattı."));
        o.put("Bagdat", new GeoPlace("Bagdat", "Bağdat", 44.40, 33.32, 34, PlaceRole.FORTRESS,
                "Berlin–Bağdat Demiryolu'nun hedef durağı ve Mezopotamya'nın tarihî yönetim merkezi."));
        o.put("Hicaz", new GeoPlace("Hicaz", "Hicaz", 39.61, 24.47, 620, PlaceRole.FORTRESS,
                "Medine-i Münevvere ve Mekke'yi kapsayan kutsal topraklar; 1900'de başlayan Hicaz Demiryolu'nun son durağı."));
        o.put("Yemen", new GeoPlace("Yemen", "Yemen", 44.21, 15.37, 2250, PlaceRole.FORTRESS,
                "Kızıldeniz ve Aden Boğazı'na hâkim yüksek dağlık vilayet; 'Yemen türkülerine' konu olan uzak cephe."));
        OTTOMAN_PLACES = Collections.unmodifiableMap(o);

        Map<String, GeoPlace> h = new LinkedHashMap<>();
        h.put("Hakkari", new GeoPlace("Hakkari", "Hakkari Tugayı", 43.74, 37.57, 1720, PlaceRole.COMMAND_HQ,
                "Hakkari Dağ ve Komando Tugayı Karargâhı. Sarp Zap vadisi yamacında 1.720 m rakımda konumlanmıştır."));
        h.put("Cilo", new GeoPlace("Cilo", "Cilo / Uludoruk", 44.00, 37.49, 4135, PlaceRole.FORTRESS,
                "4.135 m rakımıyla Türkiye'nin en yüksek 2. zirvesi; buzul vadileri ve zorlu kış harekâtı sahası."));
        h.put("Ikiyaka", new GeoPlace("Ikiyaka", "İkiyaka Dağları", 44.18, 37.34, 3450, PlaceRole.FORTRESS,
                "Yüksekova–Şemdinli hattında 3.450 m'ye ulaşan sarp sırt; 1993 harekâtlarının kilit bölgesi."));
        h.put("Balkaya", new GeoPlace("Balkaya", "Balkaya Dağı", 44.22, 37.12, 2487, PlaceRole.FORTRESS,
                "Türkiye–Irak sınırında (Derecik) 2.487 m rakımlı çok sarp dağ kütlesi; 1994'teki belirleyici dağ harekâtının hedefi."));
        h.put("Kato", new GeoPlace("Kato", "Kato Dağı", 43.05, 37.58, 2900, PlaceRole.FORTRESS,
                "Şırnak–Beytüşşebap arasında geçiş yollarına hâkim yüksek ve engebeli dağ silsilesi."));
        h.put("Gabar", new GeoPlace("Gabar", "Gabar Geçidi", 42.17, 37.50, 1848, PlaceRole.FORTRESS,
                "Cizre–Şırnak koridorunu kontrol eden 1.848 m rakımlı sarp kayalık bölge."));
        h.put("KuzeyIrak", new GeoPlace("KuzeyIrak", "Kuzey Irak Sınırı", 43.62, 37.05, 1280, PlaceRole.FORTRESS,
                "Çukurca güneyi ve Zap vadisi sınır ötesi geçiş hattı."));
        h.put("Yuksekova", new GeoPlace("Yuksekova", "Yüksekova", 44.29, 37.57, 1950, PlaceRole.FORTRESS,
                "Yaklaşık 1.875–1.950 m rakımlı yüksek ova; doğu sınırının stratejik ikmal ve üs noktası."));
        h.put("Cukurca", new GeoPlace("Cukurca", "Çukurca", 43.61, 37.25, 1309, PlaceRole.FORTRESS,
                "Zap Suyu vadisinde Türkiye–Irak sıfır noktasındaki sınır ilçesi (~1.309 m)."));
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

    /** İki WGS84 noktası arasındaki büyük daire (Haversine) mesafesini km cinsinden döndürür. */
    public static double distanceKm(GeoPlace a, GeoPlace b) {
        if (a == null || b == null) return 0.0;
        double r = 6371.0;
        double dLat = Math.toRadians(b.lat() - a.lat());
        double dLon = Math.toRadians(b.lon() - a.lon());
        double lat1 = Math.toRadians(a.lat());
        double lat2 = Math.toRadians(b.lat());
        double s = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        return 2.0 * r * Math.atan2(Math.sqrt(s), Math.sqrt(Math.max(0.0, 1.0 - s)));
    }

    /** Dönemin ulaşım imkânlarına göre yaklaşık kuş uçuşu / intikal süresini biçimlendirir (oyun içi bilgi). */
    public static String formatPeriodTravelTime(String chapterId, double km) {
        boolean en = com.vatan.ui.UiI18n.isEnglish();
        if (km <= 1.0) return en ? "In HQ" : "Karargâh İçi";
        String ch = chapterId == null ? "ch1" : chapterId.toLowerCase(java.util.Locale.ROOT);
        if ("ch5".equals(ch)) {
            double hours = km / 110.0;
            return hours < 1.0
                    ? Math.max(10, Math.round(hours * 60)) + (en ? " min (heli/deployment)" : " dk (helikopter/intikal)")
                    : String.format(java.util.Locale.ROOT, en ? "%.1f hrs (air/convoy)" : "%.1f saat (hava/konvoy)", hours);
        }
        double kmPerDay = switch (ch) {
            case "ch1" -> 65.0;   // 16. yy ulak / atlı konak
            case "ch2" -> 280.0;  // 19. yy sonu demiryolu / buharlı vapur
            case "ch3" -> 140.0;  // 1914–1918 karma tren / cephe yürüyüşü
            case "ch4" -> 35.0;   // 1919–1921 Doğu Anadolu kış kolu / kağnı
            default -> 75.0;
        };
        double days = km / kmPerDay;
        if (days < 1.0) return en ? "≈< 1 day" : "≈1 günden az";
        return String.format(java.util.Locale.ROOT, en ? "≈%.1f days" : "≈%.1f gün", days);
    }
}
