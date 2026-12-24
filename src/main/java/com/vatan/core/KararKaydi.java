package com.vatan.core;

public class KararKaydi {
    private int tur;
    private String olayOzeti;
    private int secilenSik;
    private String secilenCevap;
    private String oyunYolu;

    public KararKaydi() {
    }

    public KararKaydi(int tur, String olayOzeti, int secilenSik, String secilenCevap, String oyunYolu) {
        this.tur = tur;
        this.olayOzeti = olayOzeti == null ? "" : olayOzeti;
        this.secilenSik = secilenSik;
        this.secilenCevap = secilenCevap == null ? "" : secilenCevap;
        this.oyunYolu = oyunYolu == null ? "" : oyunYolu;
    }

    public int getTur() {
        return tur;
    }

    public void setTur(int tur) {
        this.tur = tur;
    }

    public String getOlayOzeti() {
        return olayOzeti;
    }

    public void setOlayOzeti(String olayOzeti) {
        this.olayOzeti = olayOzeti;
    }

    public int getSecilenSik() {
        return secilenSik;
    }

    public void setSecilenSik(int secilenSik) {
        this.secilenSik = secilenSik;
    }

    public String getSecilenCevap() {
        return secilenCevap;
    }

    public void setSecilenCevap(String secilenCevap) {
        this.secilenCevap = secilenCevap;
    }

    public String getOyunYolu() {
        return oyunYolu;
    }

    public void setOyunYolu(String oyunYolu) {
        this.oyunYolu = oyunYolu;
    }

    public String ozetSatiri() {
        String yolEtiketi = (oyunYolu == null || oyunYolu.isBlank()) ? "" : " [" + oyunYolu + "]";
        String cevapKisa = secilenCevap == null ? "" : secilenCevap.replaceAll("\\s+", " ").trim();
        if (cevapKisa.length() > 75) {
            cevapKisa = cevapKisa.substring(0, 72) + "...";
        }
        return String.format(java.util.Locale.ROOT, "Tur %2d%s | %s -> [%d] %s", tur, yolEtiketi, olayOzeti, secilenSik, cevapKisa);
    }
}
