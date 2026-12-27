package com.vatan.core;

public abstract class Olay<T> implements RenkliYazici {
    protected String metin;
    protected String[] cevaplar;
    protected int sonSecim = -1;

    public Olay(String metin, String[] cevaplar) {
        this.metin = metin;
        this.cevaplar = cevaplar;
    }

    public Olay() {
    }

    public void soruSor() {
        if (com.vatan.ui.UiI18n.isEnglish()) {
            com.vatan.ui.StoryLocalization.ClassicPromptLocalization loc =
                    com.vatan.ui.StoryLocalization.localizeClassicEventPrompt(getClass().getSimpleName(), metin, cevaplar);
            GameUI.getActive().showEvent(loc.title(), loc.speaker(), loc.text(), loc.choices());
            return;
        }
        GameUI.getActive().showEvent(null, null, metin, cevaplar);
    }

    protected int secimAl() {
        int max = (cevaplar != null && cevaplar.length > 0) ? cevaplar.length : 1;
        return secimAl(max);
    }

    protected int secimAl(int max) {
        int secim = GameUI.getActive().awaitChoice(1, Math.max(1, max));
        this.sonSecim = secim;
        return secim;
    }

    public String getMetin() {
        return metin;
    }

    public String[] getCevaplar() {
        return cevaplar;
    }

    public int getSonSecim() {
        return sonSecim;
    }

    public String getSonSecilenCevap() {
        if (cevaplar == null || sonSecim < 1 || sonSecim > cevaplar.length) {
            return "";
        }
        return cevaplar[sonSecim - 1];
    }

    public String getKisaBaslik() {
        if (metin == null || metin.isBlank()) {
            return getClass().getSimpleName();
        }
        String firstLine = metin.strip().split("\\R", 2)[0].trim();
        if (firstLine.length() > 72) {
            return firstLine.substring(0, 69) + "...";
        }
        return firstLine;
    }

    public abstract void oynat(T indikatorler);

    public void oynat(T indikatorler, int i) {
    }
}
