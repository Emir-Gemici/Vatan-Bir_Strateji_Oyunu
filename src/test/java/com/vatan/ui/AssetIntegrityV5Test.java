package com.vatan.ui;

import com.vatan.ui.fx.PortraitLibrary;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AssetIntegrityV5Test {

    @Test
    void keyArtAllChapterBannersAndPortraitsExistOnClasspath() {
        List<String> required = List.of(
                "/art/vatan_keyart.jpg",
                "/art/chapters/ch1_banner.jpg",
                "/art/chapters/ch2_banner.jpg",
                "/art/chapters/ch3_banner.jpg",
                "/art/chapters/ch4_banner.jpg",
                "/art/chapters/ch5_banner.jpg",
                "/art/portraits/portrait_ottoman_statesman.jpg",
                "/art/portraits/portrait_ottoman_poet.jpg",
                "/art/portraits/portrait_janissary_officer.jpg",
                "/art/portraits/portrait_yildiz_statesman.jpg",
                "/art/portraits/portrait_ottoman_general.jpg",
                "/art/portraits/portrait_east_commander.jpg",
                "/art/portraits/portrait_anatolian_civilian.jpg",
                "/art/portraits/portrait_western_envoy.jpg",
                "/art/portraits/portrait_commando_officer.jpg"
        );
        for (String path : required) {
            assertNotNull(AssetIntegrityV5Test.class.getResource(path), "Eksik görsel varlık: " + path);
        }
    }

    @Test
    void portraitResolverMapsSpeakersAccuratelyAcrossEras() {
        assertEquals("portrait_ottoman_statesman", PortraitLibrary.resolvePortraitKey("Lala Cafer Paşa", "ch1"));
        assertEquals("portrait_janissary_officer", PortraitLibrary.resolvePortraitKey("Ocak Çorbacısı", "ch1"));
        assertEquals("portrait_western_envoy", PortraitLibrary.resolvePortraitKey("Yarbay Alfred Rawlinson", "ch4"));
        assertEquals("portrait_anatolian_civilian", PortraitLibrary.resolvePortraitKey("Yetimhane Başöğretmeni", "ch4"));
        assertEquals("portrait_commando_officer", PortraitLibrary.resolvePortraitKey("Kurmay Yüzbaşı", "ch5"));
    }
}
