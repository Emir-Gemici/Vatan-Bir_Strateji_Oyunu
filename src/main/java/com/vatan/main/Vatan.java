package com.vatan.main;

import com.vatan.chapters.ch3.*;
import com.vatan.chapters.ch5.*;
import com.vatan.core.*;
import com.vatan.ui.BitisEkrani;
import org.fusesource.jansi.AnsiConsole;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class Vatan {
    public static List<Olay<IndikatorlerCh3>> chapter3OlaylariniOlustur() {
        List<Olay<IndikatorlerCh3>> chapter3 = new ArrayList<>();
        chapter3.add(new Chapter3_01());
        chapter3.add(new Chapter3_02());
        chapter3.add(new Chapter3_03());
        chapter3.add(new Chapter3_04());
        chapter3.add(new Chapter3_05());
        chapter3.add(new Chapter3_06());
        chapter3.add(new Chapter3_07());
        chapter3.add(new Chapter3_08());
        chapter3.add(new Chapter3_09());
        chapter3.add(new Chapter3_10());
        chapter3.add(new Chapter3_11());
        chapter3.add(new Chapter3_12());
        chapter3.add(new Chapter3_13());
        chapter3.add(new Chapter3_14());
        chapter3.add(new Chapter3_15());
        chapter3.add(new Chapter3_16());
        chapter3.add(new Chapter3_17());
        chapter3.add(new Chapter3_18());
        chapter3.add(new Chapter3_19());
        chapter3.add(new Chapter3_20());
        chapter3.add(new Chapter3_21());
        chapter3.add(new Chapter3_22());
        chapter3.add(new Chapter3_23());
        chapter3.add(new Chapter3_24());
        chapter3.add(new Chapter3_25());
        chapter3.add(new Chapter3_26());
        chapter3.add(new Chapter3_27());
        chapter3.add(new Chapter3_28());
        chapter3.add(new Chapter3_29());
        chapter3.add(new Chapter3_30());
        chapter3.add(new Chapter3_31());
        chapter3.add(new Chapter3_32());
        chapter3.add(new Chapter3_33());
        chapter3.add(new Chapter3_34());
        chapter3.add(new Chapter3_35());
        chapter3.add(new Chapter3_36());
        chapter3.add(new Chapter3_37());
        chapter3.add(new Chapter3_38());
        chapter3.add(new Chapter3_39());
        chapter3.add(new Chapter3_40());
        chapter3.add(new Chapter3_41());
        chapter3.add(new Chapter3_42());
        chapter3.add(new Chapter3_43());
        chapter3.add(new Chapter3_44());
        chapter3.add(new Chapter3_45());
        chapter3.add(new Chapter3_46());
        chapter3.add(new Chapter3_47());
        chapter3.add(new Chapter3_48());
        chapter3.add(new Chapter3_49());
        chapter3.add(new Chapter3_50());
        chapter3.add(new Chapter3_51());
        chapter3.add(new Chapter3_52());
        chapter3.add(new Chapter3_53());
        chapter3.add(new Chapter3_54());
        chapter3.add(new Chapter3_55());
        chapter3.add(new Chapter3_56());
        chapter3.add(new Chapter3_57());
        chapter3.add(new Chapter3_58());
        chapter3.add(new Chapter3_59());
        chapter3.add(new Chapter3_60());
        chapter3.add(new Chapter3_61());
        chapter3.add(new Chapter3_62());
        chapter3.add(new Chapter3_63());
        chapter3.add(new Chapter3_64());
        chapter3.add(new Chapter3_65());
        chapter3.add(new Chapter3StatHesapla());
        return chapter3;
    }

    public static List<Olay<IndikatorlerCh5>> chapter5OlaylariniOlustur() {
        List<Olay<IndikatorlerCh5>> chapter5 = new ArrayList<>();
        chapter5.add(new Chapter5_01());
        chapter5.add(new Chapter5_02());
        chapter5.add(new Chapter5_03());
        chapter5.add(new Chapter5_04());
        chapter5.add(new Chapter5_05());
        chapter5.add(new Chapter5_06());
        chapter5.add(new Chapter5_07());
        chapter5.add(new Chapter5_08());
        chapter5.add(new Chapter5_09());
        chapter5.add(new Chapter5_10());
        chapter5.add(new Chapter5_11());
        chapter5.add(new Chapter5_12());
        chapter5.add(new Chapter5_13());
        chapter5.add(new Chapter5_14());
        chapter5.add(new Chapter5_15());
        chapter5.add(new Chapter5_16());
        chapter5.add(new Chapter5_17());
        chapter5.add(new Chapter5StatHesapla());
        return chapter5;
    }

    public static void main(String[] args) {
        AnsiConsole.systemInstall();
        InputHandler input = InputHandler.getInstance();
        String enterGel = "yeniden";
        while (enterGel.equals("yeniden")) {
            System.out.println("\n" + RenkliYazici.ARKA_MAVI + RenkliYazici.SARI + "=== " + GameVersion.bannerTitle() + " ===" + RenkliYazici.RESET);
            System.out.println(
                    "Hangi Chapter'ı oynamak istersiniz?\n" +
                            "Chapter 1 için 1'e, Chapter 2 için 2'ye, Chapter 3 için 3'e, Chapter 4 için 4'e, Chapter 5 için 5'e (Çıkış için 0'a) basın.");
            MuzikKutusu startMusic = new MuzikKutusu();
            startMusic.oynat("secim.mp3", 6);
            int chapterSecimi = input.secimAl(0, 5);
            if (chapterSecimi == 0) {
                MuzikKutusu.herseyiSustur();
                break;
            } else if (chapterSecimi == 3) {
                chapter3Oynat(input);
                enterGel = tekrarSor(input);
            } else if (chapterSecimi == 5) {
                chapter5Oynat(input);
                enterGel = tekrarSor(input);
            } else {
                MuzikKutusu.herseyiSustur();
                System.out.println(RenkliYazici.KIRMIZI + "\nHenüz o Chapter gelmedi anlayışınız için teşekkür eder yeni sürümler için beklemenizi arzu ve temenni ederiz...\n" + RenkliYazici.RESET);
            }
        }
        BitisEkrani emegiGecenler = new BitisEkrani();
        emegiGecenler.EmegiGecenlerBitis();
    }

    private static void chapter3Oynat(InputHandler input) {
        try {
            MuzikKutusu.herseyiSustur();
            IndikatorlerCh3 yeniOyuncu = new IndikatorlerCh3();
            List<Olay<IndikatorlerCh3>> chapter3 = chapter3OlaylariniOlustur();
            HileKonsolu hileKonsolu = new HileKonsolu();
            MuzikKutusu sarki = new MuzikKutusu();
            Random ihtimalimsi = new Random();

            Chapter3_01.baslangic(yeniOyuncu);
            yeniOyuncu.setOyunYolu("TARIHSEL");
            for (int i = 0; i < chapter3.size(); i++) {
                String yeniYol = yeniOyuncu.getOyunYolu();
                String eskiYol = yeniOyuncu.getEskiOyunYolu();
                if (!Objects.equals(yeniYol, eskiYol)) {
                    MuzikKutusu.herseyiSustur();
                    switch (yeniYol) {
                        case "TARIHSEL":
                            if (i < 48) {
                                sarki.oynat("music3Tarihsel.mp3", -30.0f);
                            } else {
                                sarki.oynat("music3TarihselSon.mp3", -30.0f);
                            }
                            break;
                        case "TURAN":
                            sarki.oynat("music3Turan.mp3", -30.0f);
                            break;
                        case "SERIAT":
                            sarki.oynat("music3Seriat.mp3", -30.0f);
                            break;
                        case "CUMHURIYET":
                            sarki.oynat("music3Cumhuriyet.mp3", -30.0f);
                            break;
                        case "PARCALANMA":
                            sarki.oynat("music3Parcalanma.mp3", -30.0f);
                            break;
                        case "KOMUNIST":
                            sarki.oynat("music3Komunist.mp3", -30.0f);
                            break;
                    }
                    yeniOyuncu.setEskiOyunYolu(yeniYol);
                }
                yeniOyuncu.chapter3DurumYazdir();
                System.out.println("Sıradaki soru için Enter'a basın");
                String giris = input.satirOku();
                if (giris.equals("Osman")) {
                    int yeniIndex = hileKonsolu.ch3HileEkrani(yeniOyuncu, i);
                    if (yeniIndex != i) {
                        i = yeniIndex - 1;
                        continue;
                    }
                }
                chapter3.get(i).oynat(yeniOyuncu);
                if (!yeniOyuncu.isOyunDevamEdiyor()) {
                    if (i < 5) {
                        MuzikKutusu yenilgiMusic = new MuzikKutusu();
                        yenilgiMusic.oynat("yenilgi.mp3", 6);
                        System.out.println(RenkliYazici.KIRMIZI + "\nERKEN SON..." + RenkliYazici.RESET);
                    } else {
                        chapter3.get(chapter3.size() - 1).oynat(yeniOyuncu);
                    }
                    break;
                }
                if (i < chapter3.size() - 2) {
                    int ihtimal = ihtimalimsi.nextInt(3);
                    if (ihtimal == 1) {
                        yeniOyuncu.chapter3DurumYazdir();
                        int rasgaleEventIndex = ihtimalimsi.nextInt(Chapter3Events.Events.length);
                        Chapter3Events yeniEvent = new Chapter3Events(rasgaleEventIndex);
                        yeniEvent.oynat(yeniOyuncu, rasgaleEventIndex);
                    }
                }
            }
            input.enterBekle("---------------------------------------------\nBitiş ekranını görebilmek için Enter'a basın");
            BitisEkrani enver = new BitisEkrani();
            enver.Chapter3Bitis();
        } catch (InputHandler.InputClosedException e) {
            MuzikKutusu.herseyiSustur();
            throw e;
        } catch (Exception e) {
            MuzikKutusu.herseyiSustur();
            System.out.println(RenkliYazici.KIRMIZI + "\nBir hata ile karşılaşıldı Enter'a basılınca devam edilecek: " + e.getMessage() + RenkliYazici.RESET);
        } finally {
            MuzikKutusu.herseyiSustur();
            input.enterBekle(null);
        }
    }

    private static void chapter5Oynat(InputHandler input) {
        try {
            MuzikKutusu.herseyiSustur();
            IndikatorlerCh5 yeniOyuncu = new IndikatorlerCh5();
            List<Olay<IndikatorlerCh5>> chapter5 = chapter5OlaylariniOlustur();
            HileKonsolu hileKonsolu = new HileKonsolu();
            Random ihtimalimsi = new Random();
            MuzikKutusu sarki = new MuzikKutusu();
            sarki.oynat("music5.mp3", -12.0f);
            Chapter5_01.baslangic(yeniOyuncu);
            for (int i = 0; i < chapter5.size(); i++) {
                yeniOyuncu.chapter5DurumYazdir();
                System.out.println("Sıradaki soru için Enter'a basın");
                String giris = input.satirOku();
                if (giris.equals("Osman")) {
                    int yeniIndex = hileKonsolu.ch5HileEkrani(yeniOyuncu, i);
                    if (yeniIndex != i) {
                        i = yeniIndex - 1;
                        continue;
                    }
                }
                chapter5.get(i).oynat(yeniOyuncu);
                if (i < chapter5.size() - 2) {
                    int ihtimal = ihtimalimsi.nextInt(3);
                    if (ihtimal == 1 && yeniOyuncu.getPkkGucu() != 3) {
                        int rasgaleEventIndex = ihtimalimsi.nextInt(Chapter5Events.Events.length);
                        Chapter5Events yeniEvent = new Chapter5Events(rasgaleEventIndex);
                        yeniEvent.oynat(yeniOyuncu, rasgaleEventIndex);
                    }
                }
            }
            yeniOyuncu.chapter5DurumYazdir();
            input.enterBekle("---------------------------------------------\nBitiş ekranını görebilmek için Enter'a basın");
            BitisEkrani hakkari = new BitisEkrani();
            hakkari.Chapter5Bitis();
        } catch (InputHandler.InputClosedException e) {
            MuzikKutusu.herseyiSustur();
            throw e;
        } catch (Exception e) {
            MuzikKutusu.herseyiSustur();
            System.out.println(RenkliYazici.KIRMIZI + "\nBir hata ile karşılaşıldı Enter'a basılınca devam edilecek: " + e.getMessage() + RenkliYazici.RESET);
        } finally {
            MuzikKutusu.herseyiSustur();
            input.enterBekle(null);
        }
    }

    private static String tekrarSor(InputHandler input) {
        System.out.println(
                "Tekrar oynamak ister yada diğer Chapter'ları oynamak isterseniz enter'a basın.\n" +
                        "Eğer oynamak istemiyorsanız oyun hakkında yorumunuzu yazıp enter'a basın ve emeği geçenler ekranını görün...");
        String enterGel = input.satirOku();
        return enterGel.isEmpty() ? "yeniden" : "yok";
    }
}
