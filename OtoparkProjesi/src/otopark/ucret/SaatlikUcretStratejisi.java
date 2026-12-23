package otopark.ucret;

import java.time.Duration;
import otopark.model.Arac;

/** Başlayan her saat için ücret alınır; ilk 15 dakika ücretsizdir. */
public class SaatlikUcretStratejisi implements UcretStratejisi {

    public static final double SAATLIK_UCRET = 40.0;
    private static final long UCRETSIZ_DAKIKA = 15;

    @Override
    public double hesapla(Arac arac, Duration sure) {
        long dakika = sure.toMinutes();
        if (dakika <= UCRETSIZ_DAKIKA) {
            return 0;
        }
        long saat = (dakika + 59) / 60;   // yukarı yuvarla
        return saat * SAATLIK_UCRET * arac.ucretKatsayisi();
    }

    @Override
    public String ad() {
        return "Saatlik";
    }
}
