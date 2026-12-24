package com.vatan.save;

import com.vatan.chapters.ch3.IndikatorlerCh3;
import com.vatan.chapters.ch5.IndikatorlerCh5;
import com.vatan.core.GameVersion;
import com.vatan.core.KararKaydi;
import com.vatan.engine.ScenarioState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaveData {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String version = GameVersion.VERSION;
    private String savedAt = LocalDateTime.now().format(FORMAT);
    private String chapterId;
    private String chapterTitle;
    private int currentQuestionIndex;
    private int lastRandomEventIndex = -1;
    private int commandPoints = 1;
    private int historicalChoiceCount = 0;
    private int historicalDecisionTotal = 0;
    private List<KararKaydi> kararGecmisi = new ArrayList<>();
    private Ch3State ch3State;
    private Ch5State ch5State;
    private ScenarioState scenarioState;

    public SaveData() {
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getSavedAt() {
        return savedAt;
    }

    public void setSavedAt(String savedAt) {
        this.savedAt = savedAt;
    }

    public String getChapterId() {
        return chapterId;
    }

    public void setChapterId(String chapterId) {
        this.chapterId = chapterId;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public int getCurrentQuestionIndex() {
        return currentQuestionIndex;
    }

    public void setCurrentQuestionIndex(int currentQuestionIndex) {
        this.currentQuestionIndex = currentQuestionIndex;
    }

    public int getLastRandomEventIndex() {
        return lastRandomEventIndex;
    }

    public void setLastRandomEventIndex(int lastRandomEventIndex) {
        this.lastRandomEventIndex = lastRandomEventIndex;
    }

    public int getCommandPoints() {
        return commandPoints;
    }

    public void setCommandPoints(int commandPoints) {
        this.commandPoints = Math.max(0, Math.min(2, commandPoints));
    }

    public int getHistoricalChoiceCount() {
        return historicalChoiceCount;
    }

    public void setHistoricalChoiceCount(int historicalChoiceCount) {
        this.historicalChoiceCount = Math.max(0, historicalChoiceCount);
    }

    public int getHistoricalDecisionTotal() {
        return historicalDecisionTotal;
    }

    public void setHistoricalDecisionTotal(int historicalDecisionTotal) {
        this.historicalDecisionTotal = Math.max(0, historicalDecisionTotal);
    }

    public List<KararKaydi> getKararGecmisi() {
        return kararGecmisi;
    }

    public void setKararGecmisi(List<KararKaydi> kararGecmisi) {
        this.kararGecmisi = kararGecmisi == null ? new ArrayList<>() : kararGecmisi;
    }

    public Ch3State getCh3State() {
        return ch3State;
    }

    public void setCh3State(Ch3State ch3State) {
        this.ch3State = ch3State;
    }

    public Ch5State getCh5State() {
        return ch5State;
    }

    public void setCh5State(Ch5State ch5State) {
        this.ch5State = ch5State;
    }

    public ScenarioState getScenarioState() {
        return scenarioState;
    }

    public void setScenarioState(ScenarioState scenarioState) {
        this.scenarioState = scenarioState;
    }

    public void stampNow() {
        this.version = GameVersion.VERSION;
        this.savedAt = LocalDateTime.now().format(FORMAT);
    }

    public static class Ch3State {
        private Map<String, Integer> bolgeler = new HashMap<>();
        private Map<String, Integer> ilkBolgeler = new HashMap<>();
        private int itilafIliskisi;
        private int ittifakIliskisi;
        private int balkanGucu;
        private int ittifakGucu;
        private int itilafGucu;
        private int orduGucu;
        private int ikmalDurumu;
        private int savasTehlikesi;
        private int askerMorali;
        private int padisahDestegi;
        private int halkDestegi;
        private int subayDestegi;
        private int ilkItilafIliskisi;
        private int ilkIttifakIliskisi;
        private int ilkBalkanGucu;
        private int ilkItilafGucu;
        private int ilkIttifakGucu;
        private int ilkOrduGucu;
        private int ilkIkmalDurumu;
        private int ilkSavasTehlikesi;
        private int ilkPadisahDestegi;
        private int ilkHalkDestegi;
        private int ilkSubayDestegi;
        private int ilkAskerMorali;
        private int onBirinciSorudaSecilenSik;
        private String oyunYolu = "UNLEYEN";
        private String eskiOyunYolu = "UNLEYEN";
        private boolean turan;
        private boolean oyunDevamEdiyor = true;
        private boolean muhbirBasarisi;
        private int atlanacakSoruIndex = -1;

        public Ch3State() {
        }

        public static Ch3State from(IndikatorlerCh3 ind) {
            Ch3State s = new Ch3State();
            s.bolgeler = new HashMap<>(ind.getBolgeler());
            for (String k : ind.getBolgeler().keySet()) {
                s.ilkBolgeler.put(k, ind.getIlkBolgePuan(k));
            }
            s.itilafIliskisi = ind.getItilafIliskisi();
            s.ittifakIliskisi = ind.getIttifakIliskisi();
            s.balkanGucu = ind.getBalkanGucu();
            s.ittifakGucu = ind.getIttifakGucu();
            s.itilafGucu = ind.getItilafGucu();
            s.orduGucu = ind.getOrduGucu();
            s.ikmalDurumu = ind.getIkmalDurumu();
            s.savasTehlikesi = ind.getSavasTehlikesi();
            s.askerMorali = ind.getAskerMorali();
            s.padisahDestegi = ind.getPadisahDestegi();
            s.halkDestegi = ind.getHalkDestegi();
            s.subayDestegi = ind.getSubayDestegi();

            s.ilkItilafIliskisi = ind.getIlkItilafIliskisi();
            s.ilkIttifakIliskisi = ind.getIlkIttifakIliskisi();
            s.ilkBalkanGucu = ind.getIlkBalkanGucu();
            s.ilkItilafGucu = ind.getIlkItilafGucu();
            s.ilkIttifakGucu = ind.getIlkIttifakGucu();
            s.ilkOrduGucu = ind.getIlkOrduGucu();
            s.ilkIkmalDurumu = ind.getIlkIkmalDurumu();
            s.ilkSavasTehlikesi = ind.getIlkSavasTehlikesi();
            s.ilkPadisahDestegi = ind.getIlkPadisahDestegi();
            s.ilkHalkDestegi = ind.getIlkHalkDestegi();
            s.ilkSubayDestegi = ind.getIlkSubayDestegi();
            s.ilkAskerMorali = ind.getIlkAskerMorali();

            s.onBirinciSorudaSecilenSik = ind.getonBirinciSorudaSecilenSik();
            s.oyunYolu = ind.getOyunYolu();
            s.eskiOyunYolu = ind.getEskiOyunYolu();
            s.turan = ind.isTuran();
            s.oyunDevamEdiyor = ind.isOyunDevamEdiyor();
            s.muhbirBasarisi = ind.isMuhbirBasarisi();
            s.atlanacakSoruIndex = ind.getAtlanacakSoruIndex();
            return s;
        }

        public IndikatorlerCh3 toIndikatorler() {
            IndikatorlerCh3 ind = new IndikatorlerCh3();
            ind.setSessizMod(true);
            try {
                ind.getBolgeler().clear();
                ind.getBolgeler().putAll(bolgeler);
                for (Map.Entry<String, Integer> e : ilkBolgeler.entrySet()) {
                    ind.setIlkBolgePuan(e.getKey(), e.getValue());
                }
                ind.setIlkItilafIliskisi(ilkItilafIliskisi);
                ind.setIlkIttifakIliskisi(ilkIttifakIliskisi);
                ind.setIlkBalkanGucu(ilkBalkanGucu);
                ind.setIlkItilafGucu(ilkItilafGucu);
                ind.setIlkIttifakGucu(ilkIttifakGucu);
                ind.setIlkOrduGucu(ilkOrduGucu);
                ind.setIlkIkmalDurumu(ilkIkmalDurumu);
                ind.setIlkSavasTehlikesi(ilkSavasTehlikesi);
                ind.setIlkPadisahDestegi(ilkPadisahDestegi);
                ind.setIlkHalkDestegi(ilkHalkDestegi);
                ind.setIlkSubayDestegi(ilkSubayDestegi);
                ind.setIlkAskerMorali(ilkAskerMorali);

                ind.setItilafIliskisi(itilafIliskisi);
                ind.setIttifakIliskisi(ittifakIliskisi);
                ind.setBalkanGucu(balkanGucu);
                ind.setItilafGucu(itilafGucu);
                ind.setIttifakGucu(ittifakGucu);
                ind.setOrduGucu(orduGucu);
                ind.setIkmalDurumu(ikmalDurumu);
                ind.setSavasTehlikesi(savasTehlikesi);
                ind.setAskerMorali(askerMorali);
                ind.setPadisahDestegi(padisahDestegi);
                ind.setHalkDestegi(halkDestegi);
                ind.setSubayDestegi(subayDestegi);

                ind.setonBirinciSorudaSecilenSik(onBirinciSorudaSecilenSik);
                ind.setOyunYolu((oyunYolu == null || oyunYolu.isBlank()) ? "UNLEYEN" : oyunYolu);
                ind.setEskiOyunYolu("UNLEYEN"); // Yüklemede müziğin yeniden başlaması için
                ind.setTuran(turan);
                ind.setOyunDevamEdiyor(oyunDevamEdiyor);
                ind.setMuhbirBasarisi(muhbirBasarisi);
                ind.setAtlanacakSoruIndex(atlanacakSoruIndex);
            } finally {
                ind.setSessizMod(false);
            }
            return ind;
        }

        public Map<String, Integer> getBolgeler() { return bolgeler; }
        public void setBolgeler(Map<String, Integer> bolgeler) { this.bolgeler = bolgeler == null ? new HashMap<>() : bolgeler; }
        public Map<String, Integer> getIlkBolgeler() { return ilkBolgeler; }
        public void setIlkBolgeler(Map<String, Integer> ilkBolgeler) { this.ilkBolgeler = ilkBolgeler == null ? new HashMap<>() : ilkBolgeler; }
        public int getItilafIliskisi() { return itilafIliskisi; }
        public void setItilafIliskisi(int itilafIliskisi) { this.itilafIliskisi = itilafIliskisi; }
        public int getIttifakIliskisi() { return ittifakIliskisi; }
        public void setIttifakIliskisi(int ittifakIliskisi) { this.ittifakIliskisi = ittifakIliskisi; }
        public int getBalkanGucu() { return balkanGucu; }
        public void setBalkanGucu(int balkanGucu) { this.balkanGucu = balkanGucu; }
        public int getIttifakGucu() { return ittifakGucu; }
        public void setIttifakGucu(int ittifakGucu) { this.ittifakGucu = ittifakGucu; }
        public int getItilafGucu() { return itilafGucu; }
        public void setItilafGucu(int itilafGucu) { this.itilafGucu = itilafGucu; }
        public int getOrduGucu() { return orduGucu; }
        public void setOrduGucu(int orduGucu) { this.orduGucu = orduGucu; }
        public int getIkmalDurumu() { return ikmalDurumu; }
        public void setIkmalDurumu(int ikmalDurumu) { this.ikmalDurumu = ikmalDurumu; }
        public int getSavasTehlikesi() { return savasTehlikesi; }
        public void setSavasTehlikesi(int savasTehlikesi) { this.savasTehlikesi = savasTehlikesi; }
        public int getAskerMorali() { return askerMorali; }
        public void setAskerMorali(int askerMorali) { this.askerMorali = askerMorali; }
        public int getPadisahDestegi() { return padisahDestegi; }
        public void setPadisahDestegi(int padisahDestegi) { this.padisahDestegi = padisahDestegi; }
        public int getHalkDestegi() { return halkDestegi; }
        public void setHalkDestegi(int halkDestegi) { this.halkDestegi = halkDestegi; }
        public int getSubayDestegi() { return subayDestegi; }
        public void setSubayDestegi(int subayDestegi) { this.subayDestegi = subayDestegi; }
        public int getIlkItilafIliskisi() { return ilkItilafIliskisi; }
        public void setIlkItilafIliskisi(int ilkItilafIliskisi) { this.ilkItilafIliskisi = ilkItilafIliskisi; }
        public int getIlkIttifakIliskisi() { return ilkIttifakIliskisi; }
        public void setIlkIttifakIliskisi(int ilkIttifakIliskisi) { this.ilkIttifakIliskisi = ilkIttifakIliskisi; }
        public int getIlkBalkanGucu() { return ilkBalkanGucu; }
        public void setIlkBalkanGucu(int ilkBalkanGucu) { this.ilkBalkanGucu = ilkBalkanGucu; }
        public int getIlkItilafGucu() { return ilkItilafGucu; }
        public void setIlkItilafGucu(int ilkItilafGucu) { this.ilkItilafGucu = ilkItilafGucu; }
        public int getIlkIttifakGucu() { return ilkIttifakGucu; }
        public void setIlkIttifakGucu(int ilkIttifakGucu) { this.ilkIttifakGucu = ilkIttifakGucu; }
        public int getIlkOrduGucu() { return ilkOrduGucu; }
        public void setIlkOrduGucu(int ilkOrduGucu) { this.ilkOrduGucu = ilkOrduGucu; }
        public int getIlkIkmalDurumu() { return ilkIkmalDurumu; }
        public void setIlkIkmalDurumu(int ilkIkmalDurumu) { this.ilkIkmalDurumu = ilkIkmalDurumu; }
        public int getIlkSavasTehlikesi() { return ilkSavasTehlikesi; }
        public void setIlkSavasTehlikesi(int ilkSavasTehlikesi) { this.ilkSavasTehlikesi = ilkSavasTehlikesi; }
        public int getIlkPadisahDestegi() { return ilkPadisahDestegi; }
        public void setIlkPadisahDestegi(int ilkPadisahDestegi) { this.ilkPadisahDestegi = ilkPadisahDestegi; }
        public int getIlkHalkDestegi() { return ilkHalkDestegi; }
        public void setIlkHalkDestegi(int ilkHalkDestegi) { this.ilkHalkDestegi = ilkHalkDestegi; }
        public int getIlkSubayDestegi() { return ilkSubayDestegi; }
        public void setIlkSubayDestegi(int ilkSubayDestegi) { this.ilkSubayDestegi = ilkSubayDestegi; }
        public int getIlkAskerMorali() { return ilkAskerMorali; }
        public void setIlkAskerMorali(int ilkAskerMorali) { this.ilkAskerMorali = ilkAskerMorali; }
        public int getOnBirinciSorudaSecilenSik() { return onBirinciSorudaSecilenSik; }
        public void setOnBirinciSorudaSecilenSik(int onBirinciSorudaSecilenSik) { this.onBirinciSorudaSecilenSik = onBirinciSorudaSecilenSik; }
        public String getOyunYolu() { return oyunYolu; }
        public void setOyunYolu(String oyunYolu) { this.oyunYolu = (oyunYolu == null || oyunYolu.isBlank()) ? "UNLEYEN" : oyunYolu; }
        public String getEskiOyunYolu() { return eskiOyunYolu; }
        public void setEskiOyunYolu(String eskiOyunYolu) { this.eskiOyunYolu = eskiOyunYolu; }
        public boolean isTuran() { return turan; }
        public void setTuran(boolean turan) { this.turan = turan; }
        public boolean isOyunDevamEdiyor() { return oyunDevamEdiyor; }
        public void setOyunDevamEdiyor(boolean oyunDevamEdiyor) { this.oyunDevamEdiyor = oyunDevamEdiyor; }
        public boolean isMuhbirBasarisi() { return muhbirBasarisi; }
        public void setMuhbirBasarisi(boolean muhbirBasarisi) { this.muhbirBasarisi = muhbirBasarisi; }
        public int getAtlanacakSoruIndex() { return atlanacakSoruIndex; }
        public void setAtlanacakSoruIndex(int atlanacakSoruIndex) { this.atlanacakSoruIndex = atlanacakSoruIndex; }
    }

    public static class Ch5State {
        private int pkkGucu;
        private int halkDestegi;
        private int askerMorali;
        private int ankaraDestegi;
        private int kurmayDestegi;
        private int tskGucu;
        private int bolgeHakimiyeti;
        private int ilkPkkGucu;
        private int ilkHalkDestegi;
        private int ilkAskerMorali;
        private int ilkAnkaraDestegi;
        private int ilkKurmayDestegi;
        private int ilkTskGucu;
        private int ilkBolgeHakimiyeti;
        private int ucuncuSorudaSecilenSik;
        private int atlanacakSoruIndex = -1;

        public Ch5State() {
        }

        public static Ch5State from(IndikatorlerCh5 ind) {
            Ch5State s = new Ch5State();
            s.pkkGucu = ind.getPkkGucu();
            s.halkDestegi = ind.getHalkDestegi();
            s.askerMorali = ind.getAskerMorali();
            s.ankaraDestegi = ind.getAnkaraDestegi();
            s.kurmayDestegi = ind.getKurmayDestegi();
            s.tskGucu = ind.getTskGucu();
            s.bolgeHakimiyeti = ind.getBolgeHakimiyeti();
            s.ilkPkkGucu = ind.getIlkPkkGucu();
            s.ilkHalkDestegi = ind.getIlkHalkDestegi();
            s.ilkAskerMorali = ind.getIlkAskerMorali();
            s.ilkAnkaraDestegi = ind.getIlkAnkaraDestegi();
            s.ilkKurmayDestegi = ind.getIlkKurmayDestegi();
            s.ilkTskGucu = ind.getIlkTskGucu();
            s.ilkBolgeHakimiyeti = ind.getIlkBolgeHakimiyeti();
            s.ucuncuSorudaSecilenSik = ind.getUcuncuSorudaSecilenSik();
            s.atlanacakSoruIndex = ind.getAtlanacakSoruIndex();
            return s;
        }

        public IndikatorlerCh5 toIndikatorler() {
            IndikatorlerCh5 ind = new IndikatorlerCh5();
            ind.setSessizMod(true);
            try {
                ind.setIlkPkkGucu(ilkPkkGucu);
                ind.setIlkHalkDestegi(ilkHalkDestegi);
                ind.setIlkAskerMorali(ilkAskerMorali);
                ind.setIlkAnkaraDestegi(ilkAnkaraDestegi);
                ind.setIlkKurmayDestegi(ilkKurmayDestegi);
                ind.setIlkTskGucu(ilkTskGucu);
                ind.setIlkBolgeHakimiyeti(ilkBolgeHakimiyeti);
                ind.setPkkGucu(pkkGucu);
                ind.setHalkDestegi(halkDestegi);
                ind.setAskerMorali(askerMorali);
                ind.setAnkaraDestegi(ankaraDestegi);
                ind.setKurmayDestegi(kurmayDestegi);
                ind.setTskGucu(tskGucu);
                ind.setBolgeHakimiyeti(bolgeHakimiyeti);
                ind.setUcuncuSorudaSecilenSik(ucuncuSorudaSecilenSik);
                ind.setAtlanacakSoruIndex(atlanacakSoruIndex);
            } finally {
                ind.setSessizMod(false);
            }
            return ind;
        }

        public int getPkkGucu() { return pkkGucu; }
        public void setPkkGucu(int pkkGucu) { this.pkkGucu = pkkGucu; }
        public int getHalkDestegi() { return halkDestegi; }
        public void setHalkDestegi(int halkDestegi) { this.halkDestegi = halkDestegi; }
        public int getAskerMorali() { return askerMorali; }
        public void setAskerMorali(int askerMorali) { this.askerMorali = askerMorali; }
        public int getAnkaraDestegi() { return ankaraDestegi; }
        public void setAnkaraDestegi(int ankaraDestegi) { this.ankaraDestegi = ankaraDestegi; }
        public int getKurmayDestegi() { return kurmayDestegi; }
        public void setKurmayDestegi(int kurmayDestegi) { this.kurmayDestegi = kurmayDestegi; }
        public int getTskGucu() { return tskGucu; }
        public void setTskGucu(int tskGucu) { this.tskGucu = tskGucu; }
        public int getBolgeHakimiyeti() { return bolgeHakimiyeti; }
        public void setBolgeHakimiyeti(int bolgeHakimiyeti) { this.bolgeHakimiyeti = bolgeHakimiyeti; }
        public int getIlkPkkGucu() { return ilkPkkGucu; }
        public void setIlkPkkGucu(int ilkPkkGucu) { this.ilkPkkGucu = ilkPkkGucu; }
        public int getIlkHalkDestegi() { return ilkHalkDestegi; }
        public void setIlkHalkDestegi(int ilkHalkDestegi) { this.ilkHalkDestegi = ilkHalkDestegi; }
        public int getIlkAskerMorali() { return ilkAskerMorali; }
        public void setIlkAskerMorali(int ilkAskerMorali) { this.ilkAskerMorali = ilkAskerMorali; }
        public int getIlkAnkaraDestegi() { return ilkAnkaraDestegi; }
        public void setIlkAnkaraDestegi(int ilkAnkaraDestegi) { this.ilkAnkaraDestegi = ilkAnkaraDestegi; }
        public int getIlkKurmayDestegi() { return ilkKurmayDestegi; }
        public void setIlkKurmayDestegi(int ilkKurmayDestegi) { this.ilkKurmayDestegi = ilkKurmayDestegi; }
        public int getIlkTskGucu() { return ilkTskGucu; }
        public void setIlkTskGucu(int ilkTskGucu) { this.ilkTskGucu = ilkTskGucu; }
        public int getIlkBolgeHakimiyeti() { return ilkBolgeHakimiyeti; }
        public void setIlkBolgeHakimiyeti(int ilkBolgeHakimiyeti) { this.ilkBolgeHakimiyeti = ilkBolgeHakimiyeti; }
        public int getUcuncuSorudaSecilenSik() { return ucuncuSorudaSecilenSik; }
        public void setUcuncuSorudaSecilenSik(int ucuncuSorudaSecilenSik) { this.ucuncuSorudaSecilenSik = ucuncuSorudaSecilenSik; }
        public int getAtlanacakSoruIndex() { return atlanacakSoruIndex; }
        public void setAtlanacakSoruIndex(int atlanacakSoruIndex) { this.atlanacakSoruIndex = atlanacakSoruIndex; }
    }
}
