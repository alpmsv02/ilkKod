package otopark;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumSet;
import otopark.fabrika.AracFabrikasi;
import otopark.istisna.AracBulunamadiException;
import otopark.istisna.OdemeBasarisizException;
import otopark.istisna.OtoparkDoluException;
import otopark.model.Arac;
import otopark.model.AracTipi;
import otopark.model.Bilet;
import otopark.model.EkHizmet;
import otopark.model.Kat;
import otopark.model.Kamyonet;
import otopark.model.Motosiklet;
import otopark.model.Otomobil;
import otopark.model.ParkYeri;
import otopark.model.YerBoyutu;
import otopark.odeme.HariciPosCihazi;
import otopark.odeme.NakitOdeme;
import otopark.odeme.PosAdapter;
import otopark.servis.Otopark;
import otopark.servis.OtoparkFacade;
import otopark.ucret.AboneUcretStratejisi;
import otopark.ucret.GunlukUcretStratejisi;
import otopark.ucret.SaatlikUcretStratejisi;
import otopark.ucret.UcretStratejisi;
import otopark.ucret.ValeHizmeti;
import otopark.ucret.YikamaHizmeti;

/**
 * Birim ve kabul testleri. Harici kütüphane (JUnit) gerektirmez:
 *   javac -d out src/.../*.java test/otopark/OtoparkTestleri.java
 *   java -ea -cp out otopark.OtoparkTestleri
 * Test kimlikleri (UT-xx, AT-xx) SRS dokümanındaki izlenebilirlik tablosunda kullanılır.
 */
public class OtoparkTestleri {

    private static int basarili = 0;
    private static int basarisiz = 0;

    @FunctionalInterface
    interface Test {
        void calistir() throws Exception;
    }

    private static void test(String ad, Test t) {
        try {
            t.calistir();
            basarili++;
            System.out.println("[GECTI]  " + ad);
        } catch (Throwable e) {
            basarisiz++;
            System.out.println("[KALDI]  " + ad + " -> " + e);
        }
    }

    private static void esit(double beklenen, double gercek) {
        if (Math.abs(beklenen - gercek) > 0.001) {
            throw new AssertionError("beklenen " + beklenen + ", gelen " + gercek);
        }
    }

    private static void dogru(boolean kosul, String mesaj) {
        if (!kosul) {
            throw new AssertionError(mesaj);
        }
    }

    private static <E extends Throwable> void firlatir(Class<E> tip, Test t) {
        try {
            t.calistir();
        } catch (Throwable e) {
            if (tip.isInstance(e)) {
                return;
            }
            throw new AssertionError("beklenen " + tip.getSimpleName() + ", gelen " + e);
        }
        throw new AssertionError(tip.getSimpleName() + " firlatilmadi");
    }

    private static Duration dk(long d) {
        return Duration.ofMinutes(d);
    }

    public static void main(String[] args) {
        Arac oto = new Otomobil("34 A 1");
        Arac moto = new Motosiklet("34 M 1");
        Arac kmy = new Kamyonet("34 K 1");

        // ---------- Birim testleri ----------
        test("UT-01 Factory dogru alt sinifi uretir", () -> {
            dogru(AracFabrikasi.olustur(AracTipi.OTOMOBIL, "x") instanceof Otomobil, "Otomobil");
            dogru(AracFabrikasi.olustur(AracTipi.MOTOSIKLET, "x") instanceof Motosiklet, "Motosiklet");
            dogru(AracFabrikasi.olustur(AracTipi.KAMYONET, "x") instanceof Kamyonet, "Kamyonet");
        });
        test("UT-02 Bos plaka reddedilir", () ->
                firlatir(IllegalArgumentException.class, () -> new Otomobil("  ")));
        test("UT-03 Plaka buyuk harfe cevrilir", () ->
                dogru(new Otomobil(" 34 abc 1 ").getPlaka().equals("34 ABC 1"), "plaka"));
        test("UT-04 Kamyonet orta yere sigmaz, motosiklet buyuk yere sigar", () -> {
            dogru(!new ParkYeri("A", YerBoyutu.ORTA).uygunMu(kmy), "kamyonet-orta");
            dogru(new ParkYeri("B", YerBoyutu.BUYUK).uygunMu(moto), "moto-buyuk");
        });
        test("UT-05 Kat uygun en kucuk yeri secer", () -> {
            Kat k = new Kat(5, 1, 1, 1);
            dogru(k.uygunYerBul(moto).orElseThrow().getBoyut() == YerBoyutu.KUCUK, "kucuk");
            dogru(k.uygunYerBul(oto).orElseThrow().getBoyut() == YerBoyutu.ORTA, "orta");
        });
        test("UT-06 Saatlik: ilk 15 dk ucretsiz", () ->
                esit(0, new SaatlikUcretStratejisi().hesapla(oto, dk(15))));
        test("UT-07 Saatlik: baslayan saat yukari yuvarlanir (61 dk = 2 saat)", () ->
                esit(80, new SaatlikUcretStratejisi().hesapla(oto, dk(61))));
        test("UT-08 Saatlik: arac tipi katsayisi (polimorfizm)", () -> {
            esit(20, new SaatlikUcretStratejisi().hesapla(moto, dk(60)));
            esit(60, new SaatlikUcretStratejisi().hesapla(kmy, dk(60)));
        });
        test("UT-09 Gunluk: 25 saat = 2 gun", () ->
                esit(600, new GunlukUcretStratejisi().hesapla(oto, dk(25 * 60))));
        test("UT-10 Abone: %50 indirim", () ->
                esit(40, new AboneUcretStratejisi().hesapla(oto, dk(120))));
        test("UT-11 Decorator: yikama + vale eklenir", () -> {
            UcretStratejisi s = new ValeHizmeti(new YikamaHizmeti(new SaatlikUcretStratejisi()));
            esit(40 + 150 + 100, s.hesapla(oto, dk(60)));
            dogru(s.ad().equals("Saatlik + Yikama + Vale"), "ad: " + s.ad());
        });
        test("UT-12 Adapter: TL kurusa cevrilir ve onaylanir", () ->
                dogru(new PosAdapter(new HariciPosCihazi()).ode(12.5), "onay"));
        test("UT-13 Adapter: limit ustu cekim reddedilir", () ->
                dogru(!new PosAdapter(new HariciPosCihazi()).ode(20_000), "red"));
        test("UT-14 Kapali bilet tekrar kapatilamaz", () -> {
            LocalDateTime t = LocalDateTime.of(2026, 1, 1, 10, 0);
            Bilet b = new Bilet(oto, new ParkYeri("Z", YerBoyutu.ORTA), t, EnumSet.noneOf(EkHizmet.class));
            b.kapat(t.plusHours(1), 40);
            firlatir(IllegalStateException.class, () -> b.kapat(t.plusHours(2), 80));
        });
        test("UT-15 Singleton: getInstance hep ayni nesneyi dondurur", () ->
                dogru(Otopark.getInstance() == Otopark.getInstance(), "ayni nesne"));

        // ---------- Kabul (use case) testleri: Facade uzerinden ----------
        Otopark otopark = Otopark.getInstance();
        otopark.katEkle(new Kat(1, 1, 1, 1));       // 3 yerlik kucuk test otoparki
        OtoparkFacade facade = new OtoparkFacade(otopark);
        LocalDateTime t0 = LocalDateTime.of(2026, 12, 1, 9, 0);

        test("AT-01 Arac girisi bilet keser ve yeri doldurur", () -> {
            Bilet b = facade.aracGirisi("01 AT 01", AracTipi.OTOMOBIL, EnumSet.noneOf(EkHizmet.class), t0);
            dogru(!b.getParkYeri().bosMu(), "yer dolu olmali");
            esit(2, otopark.toplamBosYer());
        });
        test("AT-02 Ayni plaka ikinci kez giremez", () -> firlatir(IllegalStateException.class,
                () -> facade.aracGirisi("01 at 01", AracTipi.OTOMOBIL, EnumSet.noneOf(EkHizmet.class), t0)));
        test("AT-03 Uygun yer yoksa OtoparkDoluException", () -> {
            facade.aracGirisi("01 AT 02", AracTipi.KAMYONET, EnumSet.noneOf(EkHizmet.class), t0);
            firlatir(OtoparkDoluException.class, () ->
                    facade.aracGirisi("01 AT 03", AracTipi.KAMYONET, EnumSet.noneOf(EkHizmet.class), t0));
        });
        test("AT-04 Cikista ucret hesaplanir, odeme alinir, yer bosalir", () -> {
            Bilet b = facade.aracCikisi("01 AT 01", new NakitOdeme(), t0.plusMinutes(90));
            esit(80, b.getUcret());
            dogru(b.getParkYeri().bosMu(), "yer bos olmali");
            dogru(!b.acikMi(), "bilet kapali olmali");
        });
        test("AT-05 Otoparkta olmayan plaka icin AracBulunamadiException", () ->
                firlatir(AracBulunamadiException.class,
                        () -> facade.aracCikisi("99 YOK 99", new NakitOdeme(), t0)));
        test("AT-06 Odeme reddedilirse arac otoparkta kalir", () -> {
            otopark.ucretStratejisiDegistir(new GunlukUcretStratejisi());
            // 30 gun * 300 TL * 1.5 = 13.500 TL > POS limiti
            firlatir(OdemeBasarisizException.class, () -> facade.aracCikisi("01 AT 02",
                    new PosAdapter(new HariciPosCihazi()), t0.plusDays(30)));
            dogru(otopark.aktifBiletBul("01 AT 02").isPresent(), "arac hala icerde olmali");
            otopark.ucretStratejisiDegistir(new SaatlikUcretStratejisi());
        });
        test("AT-07 Gelir raporu kapanan biletlerin toplamidir", () ->
                esit(80, otopark.toplamGelir()));

        System.out.printf("%nSonuc: %d gecti, %d kaldi%n", basarili, basarisiz);
        if (basarisiz > 0) {
            System.exit(1);
        }
    }
}
