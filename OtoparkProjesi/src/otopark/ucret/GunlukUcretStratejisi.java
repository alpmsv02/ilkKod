package otopark.ucret;

import java.time.Duration;
import otopark.model.Arac;

/** Başlayan her 24 saat için sabit günlük ücret alınır. */
public class GunlukUcretStratejisi implements UcretStratejisi {

    public static final double GUNLUK_UCRET = 300.0;

    @Override
    public double hesapla(Arac arac, Duration sure) {
        long saat = Math.max(1, (sure.toMinutes() + 59) / 60);
        long gun = (saat + 23) / 24;
        return gun * GUNLUK_UCRET * arac.ucretKatsayisi();
    }

    @Override
    public String ad() {
        return "Gunluk";
    }
}
