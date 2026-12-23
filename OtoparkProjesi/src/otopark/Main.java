package otopark;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Scanner;
import java.util.Set;
import otopark.gozlemci.BilgiEkrani;
import otopark.gozlemci.IslemKaydedici;
import otopark.istisna.AracBulunamadiException;
import otopark.istisna.OdemeBasarisizException;
import otopark.istisna.OtoparkDoluException;
import otopark.model.AracTipi;
import otopark.model.Bilet;
import otopark.model.EkHizmet;
import otopark.model.Kat;
import otopark.model.ParkYeri;
import otopark.model.YerBoyutu;
import otopark.odeme.HariciPosCihazi;
import otopark.odeme.NakitOdeme;
import otopark.odeme.OdemeYontemi;
import otopark.odeme.PosAdapter;
import otopark.servis.Otopark;
import otopark.servis.OtoparkFacade;
import otopark.ucret.AboneUcretStratejisi;
import otopark.ucret.GunlukUcretStratejisi;
import otopark.ucret.SaatlikUcretStratejisi;

/** Konsol tabanlı kullanıcı arayüzü (sunum katmanı). İş kurallarını içermez. */
public class Main {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private static final Scanner in = new Scanner(System.in);
    private static final Otopark otopark = Otopark.getInstance();
    private static final OtoparkFacade facade = new OtoparkFacade(otopark);
    private static final IslemKaydedici kaydedici = new IslemKaydedici();

    /**
     * Simülasyon saati: gerçek saati beklemeden park süresini test edebilmek için
     * "zamanı ileri al" menüsüyle saat ilerletilebilir.
     */
    private static LocalDateTime simSaat = LocalDateTime.now().withSecond(0).withNano(0);

    public static void main(String[] args) {
        kurulum();
        if (args.length > 0 && args[0].equals("--demo")) {
            demo();
            return;
        }
        menu();
    }

    private static void kurulum() {
        otopark.katEkle(new Kat(1, 2, 4, 2));   // 2 küçük, 4 orta, 2 büyük
        otopark.katEkle(new Kat(2, 2, 4, 1));
        otopark.gozlemciEkle(new BilgiEkrani());
        otopark.gozlemciEkle(kaydedici);
    }

    private static void menu() {
        while (true) {
            System.out.println();
            System.out.println("===== " + otopark.getAd() + " =====  Saat: " + simSaat.format(FMT)
                    + "  | Tarife: " + otopark.getUcretStratejisi().ad());
            System.out.println("1) Arac girisi");
            System.out.println("2) Arac cikisi");
            System.out.println("3) Doluluk durumu");
            System.out.println("4) Arac sorgula (plaka)");
            System.out.println("5) Ucret tarifesi degistir (yonetici)");
            System.out.println("6) Zamani ileri al (simulasyon)");
            System.out.println("7) Islem kayitlari ve gelir raporu (yonetici)");
            System.out.println("0) Cikis");
            System.out.print("Seciminiz: ");
            String secim = oku().trim();
            try {
                switch (secim) {
                    case "1" -> girisMenusu();
                    case "2" -> cikisMenusu();
                    case "3" -> dolulukGoster();
                    case "4" -> sorgula();
                    case "5" -> tarifeMenusu();
                    case "6" -> zamanIlerlet();
                    case "7" -> kayitlariGoster();
                    case "0" -> {
                        System.out.println("Gule gule!");
                        return;
                    }
                    default -> System.out.println("Gecersiz secim.");
                }
            } catch (OtoparkDoluException | AracBulunamadiException | OdemeBasarisizException e) {
                System.out.println("UYARI: " + e.getMessage());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("HATA: " + e.getMessage());
            }
        }
    }

    /** Klavyeden bir satır okur; girdi biterse (Ctrl+Z / Ctrl+D) programı düzgünce kapatır. */
    private static String oku() {
        if (!in.hasNextLine()) {
            System.out.println();
            System.out.println("Girdi sona erdi. Gule gule!");
            System.exit(0);
        }
        return in.nextLine();
    }

    private static void girisMenusu() throws OtoparkDoluException {
        System.out.print("Plaka: ");
        String plaka = oku();
        System.out.print("Tip (1=Motosiklet, 2=Otomobil, 3=Kamyonet): ");
        AracTipi tip = switch (oku().trim()) {
            case "1" -> AracTipi.MOTOSIKLET;
            case "2" -> AracTipi.OTOMOBIL;
            case "3" -> AracTipi.KAMYONET;
            default -> throw new IllegalArgumentException("Gecersiz arac tipi");
        };
        System.out.print("Ek hizmet (0=Yok, 1=Yikama, 2=Vale, 3=Ikisi): ");
        Set<EkHizmet> hizmetler = switch (oku().trim()) {
            case "", "0" -> EnumSet.noneOf(EkHizmet.class);
            case "1" -> EnumSet.of(EkHizmet.YIKAMA);
            case "2" -> EnumSet.of(EkHizmet.VALE);
            case "3" -> EnumSet.of(EkHizmet.YIKAMA, EkHizmet.VALE);
            default -> throw new IllegalArgumentException("Gecersiz hizmet secimi");
        };
        Bilet b = facade.aracGirisi(plaka, tip, hizmetler, simSaat);
        System.out.printf("Bilet #%d kesildi. %s -> %s%n",
                b.getBiletNo(), b.getArac(), b.getParkYeri().getKod());
    }

    private static void cikisMenusu() throws AracBulunamadiException, OdemeBasarisizException {
        System.out.print("Plaka: ");
        String plaka = oku();
        System.out.printf("Odenecek tutar: %.2f TL%n", facade.ucretSorgula(plaka, simSaat));
        System.out.print("Odeme (1=Nakit, 2=Kredi karti): ");
        OdemeYontemi odeme = switch (oku().trim()) {
            case "1" -> new NakitOdeme();
            case "2" -> new PosAdapter(new HariciPosCihazi());
            default -> throw new IllegalArgumentException("Gecersiz odeme yontemi");
        };
        fisYazdir(facade.aracCikisi(plaka, odeme, simSaat));
    }

    private static void fisYazdir(Bilet b) {
        long dk = b.sure(b.getCikisZamani()).toMinutes();
        System.out.println("---------- FIS ----------");
        System.out.println("Bilet No : " + b.getBiletNo());
        System.out.println("Arac     : " + b.getArac());
        System.out.println("Yer      : " + b.getParkYeri().getKod());
        System.out.println("Giris    : " + b.getGirisZamani().format(FMT));
        System.out.println("Cikis    : " + b.getCikisZamani().format(FMT));
        System.out.printf("Sure     : %d saat %d dk%n", dk / 60, dk % 60);
        System.out.println("Tarife   : " + facade.tarifeAdi(b));
        System.out.println("Odeme    : " + b.getOdemeBilgisi());
        System.out.printf("UCRET    : %.2f TL%n", b.getUcret());
        System.out.println("-------------------------");
    }

    private static void dolulukGoster() {
        for (Kat kat : otopark.getKatlar()) {
            System.out.printf("Kat %d -> kucuk: %d, orta: %d, buyuk: %d bos%n",
                    kat.getNumara(),
                    kat.bosYerSayisi(YerBoyutu.KUCUK),
                    kat.bosYerSayisi(YerBoyutu.ORTA),
                    kat.bosYerSayisi(YerBoyutu.BUYUK));
            for (ParkYeri y : kat) {            // Iterator kalıbı
                System.out.println("   " + y);
            }
        }
        System.out.println("Toplam bos yer: " + otopark.toplamBosYer());
    }

    private static void sorgula() throws AracBulunamadiException {
        System.out.print("Plaka: ");
        String plaka = oku();
        Bilet b = otopark.aktifBilet(plaka);
        System.out.printf("%s, yer %s, giris %s, su anki ucret: %.2f TL%n",
                b.getArac(), b.getParkYeri().getKod(),
                b.getGirisZamani().format(FMT), facade.ucretSorgula(plaka, simSaat));
    }

    private static void tarifeMenusu() {
        System.out.print("Tarife (1=Saatlik, 2=Gunluk, 3=Abone): ");
        switch (oku().trim()) {
            case "1" -> otopark.ucretStratejisiDegistir(new SaatlikUcretStratejisi());
            case "2" -> otopark.ucretStratejisiDegistir(new GunlukUcretStratejisi());
            case "3" -> otopark.ucretStratejisiDegistir(new AboneUcretStratejisi());
            default -> throw new IllegalArgumentException("Gecersiz tarife");
        }
        System.out.println("Yeni tarife: " + otopark.getUcretStratejisi().ad());
    }

    private static void zamanIlerlet() {
        System.out.print("Kac dakika ileri alinsin? ");
        long dk;
        try {
            dk = Long.parseLong(oku().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sayi giriniz");
        }
        if (dk < 0) {
            throw new IllegalArgumentException("Zaman geri alinamaz");
        }
        simSaat = simSaat.plusMinutes(dk);
        System.out.println("Yeni saat: " + simSaat.format(FMT));
    }

    private static void kayitlariGoster() {
        for (String k : kaydedici.getKayitlar()) {
            System.out.println(k);
        }
        System.out.printf("Kapanan bilet: %d, Toplam gelir: %.2f TL%n",
                otopark.getGecmis().size(), otopark.toplamGelir());
    }

    /** Menüye girmeden tüm kalıpları gösteren hazır senaryo: java -cp out otopark.Main --demo */
    private static void demo() {
        System.out.println("=== DEMO SENARYOSU ===");
        OdemeYontemi nakit = new NakitOdeme();
        OdemeYontemi kart = new PosAdapter(new HariciPosCihazi());
        try {
            facade.aracGirisi("34 ABC 123", AracTipi.OTOMOBIL, EnumSet.of(EkHizmet.YIKAMA), simSaat);
            facade.aracGirisi("06 XY 77", AracTipi.MOTOSIKLET, EnumSet.noneOf(EkHizmet.class), simSaat);
            facade.aracGirisi("35 KMY 01", AracTipi.KAMYONET, EnumSet.of(EkHizmet.VALE), simSaat);

            simSaat = simSaat.plusMinutes(150);   // 2,5 saat sonra
            fisYazdir(facade.aracCikisi("34 ABC 123", kart, simSaat));

            otopark.ucretStratejisiDegistir(new AboneUcretStratejisi());
            fisYazdir(facade.aracCikisi("06 XY 77", nakit, simSaat));

            otopark.ucretStratejisiDegistir(new GunlukUcretStratejisi());
            simSaat = simSaat.plusHours(30);
            fisYazdir(facade.aracCikisi("35 KMY 01", kart, simSaat));

            facade.aracCikisi("99 YOK 00", nakit, simSaat);
        } catch (OtoparkDoluException | AracBulunamadiException | OdemeBasarisizException e) {
            System.out.println("Beklenen hata yakalandi: " + e.getMessage());
        }
        System.out.println();
        kayitlariGoster();
    }
}
