package com.vatan.ui;

import com.vatan.core.MuzikKutusu;
import com.vatan.ui.fx.UiSoundEffects;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioSystem;

import static org.junit.jupiter.api.Assertions.*;

class UiI18nAndAudioMixerTest {

    @Test
    void i18nSwitchesCleanlyBetweenTurkishAndEnglish() {
        String prev = UiI18n.getLanguage();
        try {
            UiI18n.setLanguage("tr");
            assertFalse(UiI18n.isEnglish());
            assertEquals("Sadık", UiI18n.trustTier(60));
            UiI18n.setLanguage("en");
            assertTrue(UiI18n.isEnglish());
            assertEquals("Devoted", UiI18n.trustTier(60));
            assertEquals("Strained", UiI18n.trustTier(-30));
        } finally {
            UiI18n.setLanguage(prev);
        }
    }

    @Test
    void audioMixerClampsVolumesAndConvertsToDecibels() {
        double prevM = MuzikKutusu.getMusicVolume();
        double prevV = MuzikKutusu.getVoiceVolume();
        double prevS = UiSoundEffects.getSfxVolume();
        try {
            MuzikKutusu.setMusicVolume(2.5);
            assertEquals(1.0, MuzikKutusu.getMusicVolume(), 0.001);
            MuzikKutusu.setVoiceVolume(-1.0);
            assertEquals(0.0, MuzikKutusu.getVoiceVolume(), 0.001);
            UiSoundEffects.setSfxVolume(0.45);
            assertEquals(0.45, UiSoundEffects.getSfxVolume(), 0.001);

            assertEquals(-80.0f, MuzikKutusu.volumeToDecibel(-10.0f, 0.0), 0.01f);
            assertEquals(-10.0f, MuzikKutusu.volumeToDecibel(-10.0f, 1.0), 0.01f);
            assertTrue(MuzikKutusu.volumeToDecibel(0.0f, 0.5) < -5.0f);
        } finally {
            MuzikKutusu.setMusicVolume(prevM);
            MuzikKutusu.setVoiceVolume(prevV);
            UiSoundEffects.setSfxVolume(prevS);
        }
    }

    @Test
    void classifiesLegacyCh3Ch5VoicesAndNeutralizesLegacyGainBoosts() {
        assertTrue(MuzikKutusu.isVoiceResource("Chapter3_01.mp3"));
        assertTrue(MuzikKutusu.isVoiceResource("4/Chapter3_38.mp3"));
        assertTrue(MuzikKutusu.isVoiceResource("2/Chapter5_07.mp3"));
        assertTrue(MuzikKutusu.isVoiceResource("voice/ch1/ch1_01.mp3"));
        assertFalse(MuzikKutusu.isVoiceResource("music5.mp3"));
        assertFalse(MuzikKutusu.isVoiceResource("music3Tarihsel.mp3"));
        assertFalse(MuzikKutusu.isVoiceResource("catisma.mp3"));

        assertEquals(0.0f, MuzikKutusu.normalizedBaseDb("2/Chapter5_07.mp3", MuzikKutusu.AudioChannel.VOICE, 6.0f), 0.001f);
        assertEquals(0.0f, MuzikKutusu.normalizedBaseDb("Chapter3_01.mp3", MuzikKutusu.AudioChannel.VOICE, 4.0f), 0.001f);
        assertEquals(-3.0f, MuzikKutusu.normalizedBaseDb("Chapter3_01.mp3", MuzikKutusu.AudioChannel.VOICE, -3.0f), 0.001f);
        assertEquals(-8.0f, MuzikKutusu.normalizedBaseDb("music3Tarihsel.mp3", MuzikKutusu.AudioChannel.MUSIC, 6.0f), 0.001f);
        assertEquals(-22.0f, MuzikKutusu.normalizedBaseDb("music5.mp3", MuzikKutusu.AudioChannel.MUSIC, -22.0f), 0.001f);
        assertEquals(-12.0f, MuzikKutusu.normalizedBaseDb("catisma.mp3", MuzikKutusu.AudioChannel.MUSIC, -12.0f), 0.001f);
    }

    @Test
    void playsActualMp3ClipsAndTracksActiveVoiceWithoutSelfCancelling() throws Exception {
        Assumptions.assumeTrue(!MuzikKutusu.isCommercialCleanBuild() && AudioSystem.getMixerInfo().length > 0);
        boolean prevEtkin = MuzikKutusu.isSesEtkin();
        boolean prevClean = MuzikKutusu.isCleanAudioOnly();
        double prevM = MuzikKutusu.getMusicVolume();
        double prevV = MuzikKutusu.getVoiceVolume();
        try {
            MuzikKutusu.herseyiSustur();
            MuzikKutusu.setSesEtkin(true);
            MuzikKutusu.setCleanAudioOnly(false);
            MuzikKutusu.setMusicVolume(0.05);
            MuzikKutusu.setVoiceVolume(0.05);

            MuzikKutusu bg = new MuzikKutusu();
            bg.oynatOpsiyonelAsync("fixtures/ch1_01_amasya_nakil.mp3", -24.0f);
            long deadline = System.currentTimeMillis() + 2500;
            while (MuzikKutusu.activeClipCount() < 1 && System.currentTimeMillis() < deadline) {
                Thread.sleep(25);
            }
            assertTrue(MuzikKutusu.activeClipCount() >= 1, "Test background clip should be active");

            MuzikKutusu voice = new MuzikKutusu();
            voice.oynatTekSefer("Chapter3_01.mp3", -24.0f);
            assertTrue(MuzikKutusu.activeClipCount() >= 2, "Both BGM and voice clips should be active");
            assertTrue(MuzikKutusu.isVoicePlaying(), "Voice channel should report playing");

            voice.oynatTekSefer("voice/ch1/ch1_01_amasya_nakil.mp3", -24.0f);
            assertTrue(MuzikKutusu.isVoicePlaying(), "Re-using voice player should stop previous clip without self-cancelling");

            MuzikKutusu.herseyiSustur();
            assertEquals(0, MuzikKutusu.activeClipCount());
            assertFalse(MuzikKutusu.isVoicePlaying());
        } finally {
            MuzikKutusu.herseyiSustur();
            MuzikKutusu.setMusicVolume(prevM);
            MuzikKutusu.setVoiceVolume(prevV);
            MuzikKutusu.setCleanAudioOnly(prevClean);
            MuzikKutusu.setSesEtkin(prevEtkin);
        }
    }

    @Test
    void externalDurdurStillCancelsQueuedPlayback() throws Exception {
        Assumptions.assumeTrue(!MuzikKutusu.isCommercialCleanBuild() && AudioSystem.getMixerInfo().length > 0);
        boolean prevEtkin = MuzikKutusu.isSesEtkin();
        boolean prevClean = MuzikKutusu.isCleanAudioOnly();
        double prevM = MuzikKutusu.getMusicVolume();
        try {
            MuzikKutusu.herseyiSustur();
            MuzikKutusu.setSesEtkin(true);
            MuzikKutusu.setCleanAudioOnly(false);
            MuzikKutusu.setMusicVolume(0.05);

            MuzikKutusu bg = new MuzikKutusu();
            bg.oynatOpsiyonelAsync("fixtures/ch1_01_amasya_nakil.mp3", -24.0f);
            bg.durdur();
            Thread.sleep(400);
            assertEquals(0, MuzikKutusu.activeClipCount(), "Calling durdur() externally must cancel queued playback");
        } finally {
            MuzikKutusu.herseyiSustur();
            MuzikKutusu.setMusicVolume(prevM);
            MuzikKutusu.setCleanAudioOnly(prevClean);
            MuzikKutusu.setSesEtkin(prevEtkin);
        }
    }
}
