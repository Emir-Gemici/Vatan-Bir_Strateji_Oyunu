package com.vatan.core;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.engine.ScenarioDefinition;
import com.vatan.engine.ScenarioState;
import com.vatan.engine.StatDefinition;

public class HileKonsolu implements RenkliYazici {
    private static final int CH3_SORU_SAYISI = 65;
    private static final int CH5_SORU_SAYISI = 17;

    public HileKonsolu() {
    }

    public int ch3HileEkrani(IndikatorlerCh3 ind, int mevcutSoruIndexi) {
        InputHandler input = InputHandler.getInstance();
        while (true) {
            fenerYaz("=== CHAPTER 3: KADER KONSOLU (DEBUG) ===");
            System.out.println("[1]  Ordu & İkmal & Moral");
            System.out.println("[2]  Siyaset (Padişah/Halk/Subay)");
            System.out.println("[3]  Diplomasi (İtilaf/İttifak/Balkan)");
            System.out.println("[4]  Savaş Tehlikesi");
            System.out.println("[5]  Bölgesel Hakimiyet (Edirne, vb.)");
            System.out.println("[6]  SORU ATLA (1-" + CH3_SORU_SAYISI + ")");
            System.out.println("[0]  KONSOLU KAPAT VE DEVAM ET");
            System.out.print(">>> Komut: ");

            int secim = input.tamSayiOku(-1);
            if (secim == 0) break;

            switch (secim) {
                case 1:
                    System.out.print("Yeni Ordu Gücü (0-30): ");
                    ind.setOrduGucu(input.tamSayiOku(ind.getOrduGucu()));
                    System.out.print("Yeni İkmal Durumu (0-30): ");
                    ind.setIkmalDurumu(input.tamSayiOku(ind.getIkmalDurumu()));
                    System.out.print("Yeni Asker Morali (0-30): ");
                    ind.setAskerMorali(input.tamSayiOku(ind.getAskerMorali()));
                    break;
                case 2:
                    System.out.print("Padişah Desteği (0-30): ");
                    ind.setPadisahDestegi(input.tamSayiOku(ind.getPadisahDestegi()));
                    System.out.print("Halk Desteği (0-30): ");
                    ind.setHalkDestegi(input.tamSayiOku(ind.getHalkDestegi()));
                    System.out.print("Subay Desteği (0-30): ");
                    ind.setSubayDestegi(input.tamSayiOku(ind.getSubayDestegi()));
                    break;
                case 3:
                    System.out.print("İtilaf İlişkisi (0-25): ");
                    ind.setItilafIliskisi(input.tamSayiOku(ind.getItilafIliskisi()));
                    System.out.print("İttifak İlişkisi (0-25): ");
                    ind.setIttifakIliskisi(input.tamSayiOku(ind.getIttifakIliskisi()));
                    System.out.print("Balkan Gücü (0-25): ");
                    ind.setBalkanGucu(input.tamSayiOku(ind.getBalkanGucu()));
                    System.out.print("İtilaf Gücü (0-30): ");
                    ind.setItilafGucu(input.tamSayiOku(ind.getItilafGucu()));
                    System.out.print("İttifak Gücü (0-30): ");
                    ind.setIttifakGucu(input.tamSayiOku(ind.getIttifakGucu()));
                    break;
                case 4:
                    System.out.print("Savaş Tehlikesi (0-5): ");
                    ind.setSavasTehlikesi(input.tamSayiOku(ind.getSavasTehlikesi()));
                    break;
                case 5:
                    System.out.println("Mevcut Bölgeler:");
                    for (String k : ind.getBolgeler().keySet()) {
                        System.out.print("[" + k + ": " + ind.getBolgePuan(k) + "] ");
                    }
                    System.out.print("\nDeğiştirmek istediğin bölge adı (Birebir yaz): ");
                    String bolge = input.satirOku().trim();
                    if (ind.getBolgeler().containsKey(bolge)) {
                        System.out.print("Yeni Puan (0-25): ");
                        int puan = Math.max(0, Math.min(25, input.tamSayiOku(ind.getBolgePuan(bolge))));
                        ind.setBolgePuan(bolge, puan);
                        yesilYaz(bolge + " güncellendi.\n");
                    } else {
                        kirmiziYaz("Hata: Böyle bir bölge yok.\n");
                    }
                    break;
                case 6:
                    System.out.print("Atlamak istediğin Soru Numarası (1-" + CH3_SORU_SAYISI + ", Mevcut: " + (mevcutSoruIndexi + 1) + "): ");
                    int hedef = input.tamSayiOku(-1);
                    if (hedef < 1 || hedef > CH3_SORU_SAYISI) {
                        kirmiziYaz("Geçersiz soru numarası. 1 ile " + CH3_SORU_SAYISI + " arasında olmalı.\n");
                        break;
                    }
                    if (hedef > 55) {
                        System.out.print("55. Soruda hangi şık seçilmiş olsun (TURAN, TARIHSEL, KOMUNIST, PARCALANMA, SERIAT, CUMHURIYET): ");
                        String yol = safeReadString(input);
                        if (yol != null) ind.setOyunYolu(yol.toUpperCase());
                    } else if (hedef > 22) {
                        System.out.print("22. Soruda hangi şık seçilmiş olsun (TURAN, TARIHSEL, PARCALANMA, SERIAT, CUMHURIYET): ");
                        String yol = safeReadString(input);
                        if (yol != null) ind.setOyunYolu(yol.toUpperCase());
                    } else if (hedef > 11) {
                        System.out.print("11. Soruda hangi şık seçilmiş olsun (1, 2, 3): ");
                        int sik = input.tamSayiOku(1);
                        if (sik >= 1 && sik <= 3) {
                            ind.setonBirinciSorudaSecilenSik(sik);
                        }
                    }
                    yesilYaz("Zaman bükülüyor... Soru " + hedef + "'e gidiliyor.\n");
                    return hedef - 1;
                default:
                    kirmiziYaz("Geçersiz komut.\n");
            }
        }
        return mevcutSoruIndexi;
    }

    public int ch5HileEkrani(IndikatorlerCh5 ind, int mevcutSoruIndexi) {
        InputHandler input = InputHandler.getInstance();
        while (true) {
            fenerYaz("=== CHAPTER 5: OHAL KONSOLU (DEBUG) ===");
            System.out.println("[1]  TSK Gücü & Moral");
            System.out.println("[2]  PKK Gücü & Bölge Hakimiyeti");
            System.out.println("[3]  Destekler (Ankara/Halk/Kurmay)");
            System.out.println("[4]  SORU ATLA (1-" + CH5_SORU_SAYISI + ")");
            System.out.println("[0]  ÇIKIŞ");
            System.out.print(">>> Komut: ");

            int secim = input.tamSayiOku(-1);
            if (secim == 0) break;

            switch (secim) {
                case 1:
                    System.out.print("Yeni TSK Gücü (0-20): ");
                    ind.setTskGucu(input.tamSayiOku(ind.getTskGucu()));
                    System.out.print("Yeni Asker Morali (0-20): ");
                    ind.setAskerMorali(input.tamSayiOku(ind.getAskerMorali()));
                    break;
                case 2:
                    System.out.print("Yeni PKK Gücü (0-20): ");
                    ind.setPkkGucu(input.tamSayiOku(ind.getPkkGucu()));
                    System.out.print("Yeni Bölge Hakimiyeti (0-50): ");
                    ind.setBolgeHakimiyeti(input.tamSayiOku(ind.getBolgeHakimiyeti()));
                    break;
                case 3:
                    System.out.print("Ankara Desteği (0-25): ");
                    ind.setAnkaraDestegi(input.tamSayiOku(ind.getAnkaraDestegi()));
                    System.out.print("Halk Desteği (0-20): ");
                    ind.setHalkDestegi(input.tamSayiOku(ind.getHalkDestegi()));
                    System.out.print("Kurmay Desteği (0-25): ");
                    ind.setKurmayDestegi(input.tamSayiOku(ind.getKurmayDestegi()));
                    break;
                case 4:
                    System.out.print("Atlanacak Soru No (1-" + CH5_SORU_SAYISI + "): ");
                    int hedef = input.tamSayiOku(-1);
                    if (hedef < 1 || hedef > CH5_SORU_SAYISI) {
                        kirmiziYaz("Geçersiz soru numarası. 1 ile " + CH5_SORU_SAYISI + " arasında olmalı.\n");
                        break;
                    }
                    yesilYaz("Operasyon saati ileri alınıyor... Soru " + hedef + "\n");
                    return hedef - 1;
                default:
                    kirmiziYaz("Geçersiz komut.\n");
            }
        }
        return mevcutSoruIndexi;
    }

    public int senaryoHileEkrani(ScenarioDefinition def, ScenarioState state, int mevcutSoruIndexi) {
        InputHandler input = InputHandler.getInstance();
        int maxSoru = def.getEvents().size();
        while (true) {
            fenerYaz("=== " + def.getTitle().toUpperCase() + " KONSOLU (DEBUG) ===");
            System.out.println("[1]  Stat Değerlerini Düzenle");
            System.out.println("[2]  Bölge Hakimiyetlerini Düzenle");
            System.out.println("[3]  Rota Değiştir (Mevcut: " + state.getRoute() + ")");
            System.out.println("[4]  OLAY ATLA (1-" + maxSoru + ")");
            System.out.println("[0]  ÇIKIŞ");
            System.out.print(">>> Komut: ");

            int secim = input.tamSayiOku(-1);
            if (secim == 0) break;

            switch (secim) {
                case 1:
                    for (StatDefinition s : def.getStats()) {
                        System.out.print(s.getLabel() + " (" + s.getMin() + "-" + s.getMax() + ", mevcut " + state.getStat(s.getId()) + "): ");
                        int val = input.tamSayiOku(state.getStat(s.getId()));
                        state.setStat(s, val);
                    }
                    yesilYaz("Statlar güncellendi.\n");
                    break;
                case 2:
                    if (state.getRegions().isEmpty()) {
                        sariYaz("Bu senaryoda bölge tanımlı değil.\n");
                        break;
                    }
                    for (String k : state.getRegions().keySet()) {
                        System.out.print("[" + k + ": " + state.getRegion(k) + "] ");
                    }
                    System.out.print("\nBölge adı: ");
                    String bolge = input.satirOku().trim();
                    if (state.getRegions().containsKey(bolge)) {
                        System.out.print("Yeni Puan (0-25): ");
                        int val = Math.max(0, Math.min(25, input.tamSayiOku(state.getRegion(bolge))));
                        state.getRegions().put(bolge, val);
                        yesilYaz(bolge + " güncellendi.\n");
                    } else {
                        kirmiziYaz("Böyle bir bölge yok.\n");
                    }
                    break;
                case 3:
                    System.out.print("Yeni Rota Adı: ");
                    String rota = safeReadString(input);
                    if (rota != null) {
                        state.setRoute(rota.toUpperCase());
                        yesilYaz("Rota güncellendi: " + state.getRoute() + "\n");
                    }
                    break;
                case 4:
                    System.out.print("Atlanacak Olay No (1-" + maxSoru + "): ");
                    int hedef = input.tamSayiOku(-1);
                    if (hedef < 1 || hedef > maxSoru) {
                        kirmiziYaz("Geçersiz olay numarası.\n");
                        break;
                    }
                    return hedef - 1;
                default:
                    kirmiziYaz("Geçersiz komut.\n");
            }
        }
        return mevcutSoruIndexi;
    }

    private String safeReadString(InputHandler input) {
        String raw = input.satirOku();
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        return raw.trim();
    }
}
