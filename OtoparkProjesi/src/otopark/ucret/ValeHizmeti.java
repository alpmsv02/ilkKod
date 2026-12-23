package otopark.ucret;

import java.time.Duration;
import otopark.model.Arac;

/** Ücrete sabit vale hizmeti bedelini ekler. */
public class ValeHizmeti extends UcretDecorator {

    public static final double VALE_UCRETI = 100.0;

    public ValeHizmeti(UcretStratejisi sarilan) {
        super(sarilan);
    }

    @Override
    public double hesapla(Arac arac, Duration sure) {
        return super.hesapla(arac, sure) + VALE_UCRETI;
    }

    @Override
    public String ad() {
        return super.ad() + " + Vale";
    }
}
