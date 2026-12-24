package com.vatan.gameplay;

import java.util.Locale;

/**
 * Üç katmanlı gerçek zorluk sistemi — yalnızca istatistik çarpanlarından değil;
 * kaynak rezerv eşiğinden, karar ipucu açıklığından, müzakere baskısından ve
 * ekonomik taşma sertliğinden oluşur.
 */
public enum DifficultyMode {
    STORY(
            "Hikâye Modu",
            "Story Mode",
            "Anlatı odaklı rahat deneyim: 2 başlangıç emir puanı, açık ipuçları ve yumuşak ekonomi eşiği.",
            "Narrative-focused experience: 2 starting command points, clear hints, gentle economy threshold.",
            2,
            1,
            6,
            6,
            true,
            false
    ),
    BALANCED(
            "Dengeli Mod",
            "Balanced",
            "Önerilen tarihî denge: 1 başlangıç emir puanı, standart ekonomik rezerv ve adil müzakere.",
            "Recommended historical balance: 1 starting command point, standard reserves and fair negotiation.",
            1,
            2,
            0,
            10,
            true,
            false
    ),
    HARDCORE_STRATEGY(
            "Zorlu Strateji",
            "Grand Strategy",
            "Üst düzey sınav: gizli posture/risk ipuçları, sıkı hazine rezervi, sert müzakere ve ağır ekonomik taşma.",
            "Demanding challenge: hidden posture/risk hints, strict treasury reserve, tougher adaptive negotiation.",
            1,
            4,
            -6,
            14,
            false,
            true
    );

    private final String labelTr;
    private final String labelEn;
    private final String descriptionTr;
    private final String descriptionEn;
    private final int startingCommandPoints;
    private final int treasuryReserveBuffer;
    private final int negotiationLeverageShift;
    private final int negotiationRepeatTension;
    private final boolean showPostureHints;
    private final boolean harshSpillover;

    DifficultyMode(String labelTr, String labelEn, String descriptionTr, String descriptionEn,
                   int startingCommandPoints, int treasuryReserveBuffer, int negotiationLeverageShift,
                   int negotiationRepeatTension, boolean showPostureHints, boolean harshSpillover) {
        this.labelTr = labelTr;
        this.labelEn = labelEn;
        this.descriptionTr = descriptionTr;
        this.descriptionEn = descriptionEn;
        this.startingCommandPoints = startingCommandPoints;
        this.treasuryReserveBuffer = treasuryReserveBuffer;
        this.negotiationLeverageShift = negotiationLeverageShift;
        this.negotiationRepeatTension = negotiationRepeatTension;
        this.showPostureHints = showPostureHints;
        this.harshSpillover = harshSpillover;
    }

    public String getLabelTr() { return labelTr; }
    public String getLabelEn() { return labelEn; }
    public String getDescriptionTr() { return descriptionTr; }
    public String getDescriptionEn() { return descriptionEn; }
    public int getStartingCommandPoints() { return startingCommandPoints; }
    public int getTreasuryReserveBuffer() { return treasuryReserveBuffer; }
    public int getNegotiationLeverageShift() { return negotiationLeverageShift; }
    public int getNegotiationRepeatTension() { return negotiationRepeatTension; }
    public boolean isShowPostureHints() { return showPostureHints; }
    public boolean isHarshSpillover() { return harshSpillover; }

    public static DifficultyMode fromString(String raw) {
        if (raw == null || raw.isBlank()) return BALANCED;
        String u = com.vatan.ui.model.WarMapLayout.normalize(raw);
        for (DifficultyMode m : values()) {
            if (m.name().equalsIgnoreCase(raw.trim())) return m;
        }
        if (u.contains("story") || u.contains("hikaye")) return STORY;
        if (u.contains("hard") || u.contains("zor")) return HARDCORE_STRATEGY;
        return BALANCED;
    }
}
