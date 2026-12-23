package otopark.servis;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import otopark.depo.BellekBiletDeposu;
import otopark.depo.BiletDeposu;
import otopark.gozlemci.OtoparkGozlemcisi;
import otopark.istisna.AracBulunamadiException;
import otopark.istisna.OtoparkDoluException;
import otopark.model.Arac;
import otopark.model.Bilet;
import otopark.model.EkHizmet;
import otopark.model.Kat;
import otopark.model.ParkYeri;
import otopark.ucret.SaatlikUcretStratejisi;
import otopark.ucret.UcretStratejisi;
import otopark.ucret.ValeHizmeti;
import otopark.ucret.YikamaHizmeti;

/**
 * Otoparkın merkezi domain/servis sınıfı.
 *
 * TASARIM KALIPLARI:
 *  - Singleton : Sistemde yalnızca tek bir otopark nesnesi bulunur.
 *  - Observer  : Gözlemcileri tutar ve giriş/çıkışta bilgilendirir (Subject rolü).
 *  - Strategy  : Ücret hesaplamayı UcretStratejisi'ne devreder (Context rolü).
 *  - Decorator : Biletteki ek hizmetlere göre stratejiyi sarmalar.
 *  - Repository: Biletleri BiletDeposu arayüzü üzerinden saklar.
 */
public final class Otopark {

    private static Otopark instance;

    private final String ad;
    private final List<Kat> katlar = new ArrayList<>();
    private final List<OtoparkGozlemcisi> gozlemciler = new ArrayList<>();
    private final BiletDeposu depo;
    private UcretStratejisi ucretStratejisi = new SaatlikUcretStratejisi();

    /** private kurucu: dışarıdan "new Otopark()" yapılamaz. */
    private Otopark(String ad, BiletDeposu depo) {
        this.ad = ad;
        this.depo = depo;
    }

    /** Singleton erişim noktası (lazy + synchronized, ders örneğindeki gibi). */
    public static synchronized Otopark getInstance() {
        if (instance == null) {
            instance = new Otopark("Merkez Otopark", new BellekBiletDeposu());
        }
        return instance;
    }

    // ---------------- Yapılandırma ----------------

    public void katEkle(Kat kat) {
        katlar.add(kat);
    }

    public void ucretStratejisiDegistir(UcretStratejisi yeni) {
        if (yeni == null) {
            throw new IllegalArgumentException("Strateji bos olamaz");
        }
        this.ucretStratejisi = yeni;
    }

    public UcretStratejisi getUcretStratejisi() {
        return ucretStratejisi;
    }

    // ---------------- Observer ----------------

    public void gozlemciEkle(OtoparkGozlemcisi g) {
        gozlemciler.add(g);
    }

    public void gozlemciCikar(OtoparkGozlemcisi g) {
        gozlemciler.remove(g);
    }

    private void girisBildir(Bilet b) {
        long bos = toplamBosYer();
        for (OtoparkGozlemcisi g : gozlemciler) {
            g.aracGirdi(b, bos);
        }
    }

    private void cikisBildir(Bilet b) {
        long bos = toplamBosYer();
        for (OtoparkGozlemcisi g : gozlemciler) {
            g.aracCikti(b, bos);
        }
    }

    // ---------------- İş kuralları ----------------

    /** Araca uygun yer bulur, park eder ve bilet keser. */
    public Bilet aracGirisi(Arac arac, Set<EkHizmet> ekHizmetler, LocalDateTime zaman)
            throws OtoparkDoluException {
        if (depo.aktifBul(arac.getPlaka()).isPresent()) {
            throw new IllegalStateException(arac.getPlaka() + " zaten otoparkta");
        }
        ParkYeri yer = null;
        for (Kat kat : katlar) {
            Optional<ParkYeri> bulunan = kat.uygunYerBul(arac);
            if (bulunan.isPresent()) {
                yer = bulunan.get();
                break;
            }
        }
        if (yer == null) {
            throw new OtoparkDoluException(arac.getTip() + " icin bos yer yok");
        }
        yer.aracPark(arac);
        Bilet bilet = new Bilet(arac, yer, zaman, ekHizmetler);
        depo.aktifKaydet(bilet);
        girisBildir(bilet);
        return bilet;
    }

    public Bilet aktifBilet(String plaka) throws AracBulunamadiException {
        return depo.aktifBul(normalize(plaka)).orElseThrow(
                () -> new AracBulunamadiException(plaka + " plakali arac otoparkta degil"));
    }

    /** Bilet için geçerli strateji: temel tarife + (Decorator ile) ek hizmetler. */
    public UcretStratejisi biletIcinStrateji(Bilet bilet) {
        UcretStratejisi s = ucretStratejisi;
        if (bilet.getEkHizmetler().contains(EkHizmet.YIKAMA)) {
            s = new YikamaHizmeti(s);
        }
        if (bilet.getEkHizmetler().contains(EkHizmet.VALE)) {
            s = new ValeHizmeti(s);
        }
        return s;
    }

    public double ucretHesapla(Bilet bilet, LocalDateTime an) {
        return biletIcinStrateji(bilet).hesapla(bilet.getArac(), bilet.sure(an));
    }

    /** Ödeme alındıktan sonra çağrılır: bileti kapatır, yeri boşaltır. */
    public void cikisTamamla(Bilet bilet, LocalDateTime zaman, double ucret) {
        bilet.kapat(zaman, ucret);
        bilet.getParkYeri().bosalt();
        depo.kapanmisaTasi(bilet);
        cikisBildir(bilet);
    }

    // ---------------- Sorgular ----------------

    public long toplamBosYer() {
        long t = 0;
        for (Kat k : katlar) {
            t += k.bosYerSayisi();
        }
        return t;
    }

    public Optional<Bilet> aktifBiletBul(String plaka) {
        return depo.aktifBul(normalize(plaka));
    }

    public double toplamGelir() {
        double t = 0;
        for (Bilet b : depo.gecmis()) {
            t += b.getUcret();
        }
        return t;
    }

    public List<Kat> getKatlar() {
        return Collections.unmodifiableList(katlar);
    }

    public List<Bilet> getGecmis() {
        return depo.gecmis();
    }

    public String getAd() {
        return ad;
    }

    private static String normalize(String plaka) {
        return plaka.trim().toUpperCase();
    }
}
