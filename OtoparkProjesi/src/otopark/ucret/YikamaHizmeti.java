package otopark.ucret;

import java.time.Duration;
import otopark.model.Arac;

/** Ücrete araç yıkama bedelini ekler (araç tipine göre). */
public class YikamaHizmeti extends UcretDecorator {

    public static final double YIKAMA_UCRETI = 150.0;

    public YikamaHizmeti(UcretStratejisi sarilan) {
        super(sarilan);
    }

    @Override
    public double hesapla(Arac arac, Duration sure) {
        return super.hesapla(arac, sure) + YIKAMA_UCRETI * arac.ucretKatsayisi();
    }

    @Override
    public String ad() {
        return super.ad() + " + Yikama";
    }
}
