package com.vatan.chapters.ch3;

import com.vatan.core.*;

public class Chapter3Events extends Olay<IndikatorlerCh3> {

    public static String[] Events = {
            " *** CEPHEDEN MORAL HABERİ *** ",
            " *** FACIA OLDU *** ",
            " *** GUZEL HABERLER GELDI *** ",
            " *** BIR KARISIKLILIK MEYDANA GELDI *** ",
            " *** HAYIRLI HABERLER GELDI *** ",
            " *** HİLAL-İ AHMER SEYYAR HASTANESİ *** ",
            " *** PAYİTAHT BASINI VE KULİSLER *** ",
            " *** ATAŞE ASKERÎ NOTASI *** ",
            " *** ANADOLU-BAĞDAT DEMİRYOLU *** ",
            " *** HARBİYE ŞİFRE KALEMİ *** "
    };

    public Chapter3Events(int i) {
        super("Yeni Olay!   :\n" + (Events.length > i && i >= 0 ? Events[i] : ""), new String[]{"Onaylamak için enter a basın"});
    }

    @Override
    public void oynat(IndikatorlerCh3 indikatorlerCh3) {
    }

    @Override
    public void oynat(IndikatorlerCh3 indikatorlerCh3, int i) {
        GameUI.getActive().awaitContinue(
                "---------------------------------------------\n" +
                        "!!!Planda olmayan bir durum oluştu!!!\n" +
                        "Olayı görüntülemek için Enter'a basın...\n");

        soruSor();
        GameUI.getActive().awaitContinue(null);
        if (i == 0) {
            yesilYaz("Anadolu'nun dört bir yanından genç gönüllüler ve yardım kervanları ordugâha ulaştı.\n");
            indikatorlerCh3.setAskerMorali(indikatorlerCh3.getAskerMorali() + 1);
        }
        if (i == 1) {
            String yanginBolgesi = indikatorlerCh3.rastgeleBolge();
            if (yanginBolgesi != null) {
                System.out.println(yanginBolgesi + "'da büyük bir isyan çıktı!");
                indikatorlerCh3.bolgeGuncelle(yanginBolgesi, -5);
            }
            indikatorlerCh3.setIkmalDurumu(indikatorlerCh3.getIkmalDurumu() - 1);
        }
        if (i == 2) {
            String destekBolgesi = indikatorlerCh3.rastgeleBolge();
            if (destekBolgesi != null) {
                System.out.println(destekBolgesi + "'dan bir grup erkek orduya katılmak istiyor ve taşımacılık faaliyetlerinde de kadınlar hayvanlarıyla yardım etmek istiyor...");
                indikatorlerCh3.bolgeGuncelle(destekBolgesi, 5);
            }
            indikatorlerCh3.setOrduGucu(indikatorlerCh3.getOrduGucu() + 1);
            indikatorlerCh3.setIkmalDurumu(indikatorlerCh3.getIkmalDurumu() + 3);
        }
        if (i == 3) {
            System.out.println("Rütbeli askerler arasında siyasi ve diplomatik sebeplerden kavga çıktı...");
            indikatorlerCh3.setSubayDestegi(indikatorlerCh3.getSubayDestegi() - 1);
            indikatorlerCh3.setOrduGucu(indikatorlerCh3.getOrduGucu() - 1);
            indikatorlerCh3.setAskerMorali(indikatorlerCh3.getAskerMorali() - 1);
        }
        if (i == 4) {
            if (indikatorlerCh3.getonBirinciSorudaSecilenSik() != 0) {
                System.out.println("Naciye Sultan'dan size mektup geldi siz mutluysanız biz de mutluyuz paşam...");
                indikatorlerCh3.setAskerMorali(indikatorlerCh3.getAskerMorali() + 2);
                indikatorlerCh3.setPadisahDestegi(indikatorlerCh3.getPadisahDestegi() + 2);
            } else {
                System.out.println("Harbiye Mektebi hocaları ve erkan-ı harbiye zabitleri, cephedeki dirayetinizi takdir eden bir telgraf gönderdi.");
                indikatorlerCh3.setAskerMorali(indikatorlerCh3.getAskerMorali() + 2);
                indikatorlerCh3.setSubayDestegi(indikatorlerCh3.getSubayDestegi() + 1);
            }
        }
        if (i == 5) {
            yesilYaz("Hilal-i Ahmer Cemiyeti'nin seyyar sahra hastanesi ve ilaç kervanı cephe gerisine ulaştı; yaralı neferlerin bakımı hızlandı.\n");
            indikatorlerCh3.setAskerMorali(indikatorlerCh3.getAskerMorali() + 1);
            indikatorlerCh3.setIkmalDurumu(indikatorlerCh3.getIkmalDurumu() + 1);
        }
        if (i == 6) {
            if (indikatorlerCh3.getPadisahDestegi() < 12 || indikatorlerCh3.getHalkDestegi() < 12) {
                kirmiziYaz("Payitaht basınındaki imalı sütun yazıları ve İttihat kulislerindeki homurtular başkentte huzursuzluk yarattı.\n");
                indikatorlerCh3.setHalkDestegi(indikatorlerCh3.getHalkDestegi() - 1);
                indikatorlerCh3.setSubayDestegi(indikatorlerCh3.getSubayDestegi() - 1);
            } else {
                yesilYaz("Payitaht gazeteleri cephedeki dirayeti öven başyazılar yayımladı; kamuoyunda dayanışma güçlendi.\n");
                indikatorlerCh3.setHalkDestegi(indikatorlerCh3.getHalkDestegi() + 1);
                indikatorlerCh3.setPadisahDestegi(indikatorlerCh3.getPadisahDestegi() + 1);
            }
        }
        if (i == 7) {
            int blok = indikatorlerCh3.getonBirinciSorudaSecilenSik();
            if (blok == 1) {
                yesilYaz("İtilaf devletlerinin askerî ataşeleri Çanakkale ve Doğu hatları için yeni lojistik eşgüdüm notası iletti.\n");
                indikatorlerCh3.setItilafIliskisi(indikatorlerCh3.getItilafIliskisi() + 1);
                indikatorlerCh3.setIkmalDurumu(indikatorlerCh3.getIkmalDurumu() + 1);
            } else if (blok == 2) {
                yesilYaz("Alman askerî ataşesi demiryolu sevkiyatı ve topçu mühimmatı için ek protokol bildirdi.\n");
                indikatorlerCh3.setIttifakIliskisi(indikatorlerCh3.getIttifakIliskisi() + 1);
                indikatorlerCh3.setIkmalDurumu(indikatorlerCh3.getIkmalDurumu() + 1);
            } else if (blok == 3) {
                System.out.println("Büyükelçilik ataşeleri silahlı tarafsızlık sınırlarının titizlikle korunmasını isteyen müşterek bir nota verdi.");
                indikatorlerCh3.setItilafIliskisi(indikatorlerCh3.getItilafIliskisi() + 1);
                indikatorlerCh3.setIttifakIliskisi(indikatorlerCh3.getIttifakIliskisi() + 1);
            } else {
                yesilYaz("Avrupa başkentlerindeki askerî ataşeler Balkan hattındaki yığınağı raporlayarak Harbiye'ye ihtiyat çağrısı yaptı.\n");
                indikatorlerCh3.setSubayDestegi(indikatorlerCh3.getSubayDestegi() + 1);
            }
        }
        if (i == 8) {
            if (indikatorlerCh3.getIkmalDurumu() >= 10) {
                yesilYaz("Anadolu-Bağdat demiryolu köprüsünden geçen ikmal katarı Pozantı hattını aşarak cephe depolarına cephane ve erzak ulaştırdı.\n");
                indikatorlerCh3.setIkmalDurumu(indikatorlerCh3.getIkmalDurumu() + 2);
                indikatorlerCh3.setOrduGucu(indikatorlerCh3.getOrduGucu() + 1);
            } else {
                kirmiziYaz("Anadolu-Bağdat demiryolu hattındaki menfez onarımı nedeniyle cephe sevkiyatında kısa süreli aksama yaşandı.\n");
                indikatorlerCh3.setIkmalDurumu(indikatorlerCh3.getIkmalDurumu() - 1);
            }
        }
        if (i == 9) {
            if (indikatorlerCh3.isMuhbirBasarisi() || indikatorlerCh3.getSubayDestegi() >= 12) {
                yesilYaz("Harbiye Şifre Kalemi, hasım karargâhların telgraf şifresini çözdü; cephe komutanları önceden uyarıldı.\n");
                indikatorlerCh3.setOrduGucu(indikatorlerCh3.getOrduGucu() + 1);
                indikatorlerCh3.setSubayDestegi(indikatorlerCh3.getSubayDestegi() + 1);
            } else {
                kirmiziYaz("Harbiye Şifre Kalemi'nde bilgi sızıntısı şüphesi doğdu; haberleşme protokolü yenilenene dek kurmaylar tedirgin.\n");
                indikatorlerCh3.setSubayDestegi(indikatorlerCh3.getSubayDestegi() - 1);
                indikatorlerCh3.setAskerMorali(indikatorlerCh3.getAskerMorali() - 1);
            }
        }
    }
}
