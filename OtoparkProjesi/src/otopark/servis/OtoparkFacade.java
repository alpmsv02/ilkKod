package otopark.servis;

import java.time.LocalDateTime;
import java.util.Set;
import otopark.fabrika.AracFabrikasi;
import otopark.istisna.AracBulunamadiException;
import otopark.istisna.OdemeBasarisizException;
import otopark.istisna.OtoparkDoluException;
import otopark.model.Arac;
import otopark.model.AracTipi;
import otopark.model.Bilet;
import otopark.model.EkHizmet;
import otopark.odeme.OdemeYontemi;

/**
 * TASARIM KALIBI: Facade (Ön Cephe).
 * Giriş ve çıkış işlemleri birden fazla alt sistemi (Fabrika, Otopark, Ücret
 * stratejisi, Ödeme) kullanır. Arayüz katmanı bunların hiçbirini ayrı ayrı
 * bilmek zorunda değildir: yalnızca aracGirisi() ve aracCikisi() çağırır.
 */
public class OtoparkFacade {

    private final Otopark otopark;

    public OtoparkFacade(Otopark otopark) {
        this.otopark = otopark;
    }

    public Bilet aracGirisi(String plaka, AracTipi tip, Set<EkHizmet> ekHizmetler,
                            LocalDateTime zaman) throws OtoparkDoluException {
        Arac arac = AracFabrikasi.olustur(tip, plaka);            // 1. Factory
        return otopark.aracGirisi(arac, ekHizmetler, zaman);      // 2. yer ata + bilet + Observer
    }

    public double ucretSorgula(String plaka, LocalDateTime an) throws AracBulunamadiException {
        return otopark.ucretHesapla(otopark.aktifBilet(plaka), an);
    }

    /**
     * Çıkış akışı: bileti bul -> ücreti hesapla -> ödemeyi al -> çıkışı tamamla.
     * Ödeme reddedilirse araç otoparkta kalır ve bilet açık kalır.
     */
    public Bilet aracCikisi(String plaka, OdemeYontemi odeme, LocalDateTime zaman)
            throws AracBulunamadiException, OdemeBasarisizException {
        Bilet bilet = otopark.aktifBilet(plaka);                  // 1. Repository
        double ucret = otopark.ucretHesapla(bilet, zaman);        // 2. Strategy + Decorator
        if (ucret > 0) {
            if (!odeme.ode(ucret)) {                              // 3. Adapter (POS) / Nakit
                throw new OdemeBasarisizException("Odeme reddedildi, arac cikis yapamaz");
            }
            bilet.setOdemeBilgisi(odeme.ad());
        } else {
            bilet.setOdemeBilgisi("Ucretsiz");
        }
        otopark.cikisTamamla(bilet, zaman, ucret);                // 4. yer boşalt + Observer
        return bilet;
    }

    public String tarifeAdi(Bilet bilet) {
        return otopark.biletIcinStrateji(bilet).ad();
    }
}
