package otopark.ucret;

import java.time.Duration;
import otopark.model.Arac;

/**
 * Abone müşteriler saatlik tarifeden %50 indirimli öder.
 * Başka bir stratejiyi sarmalayarak (composition) tekrar kullanır.
 */
public class AboneUcretStratejisi implements UcretStratejisi {

    private static final double INDIRIM_ORANI = 0.50;
    private final UcretStratejisi temel = new SaatlikUcretStratejisi();

    @Override
    public double hesapla(Arac arac, Duration sure) {
        return temel.hesapla(arac, sure) * (1 - INDIRIM_ORANI);
    }

    @Override
    public String ad() {
        return "Abone (%50 indirim)";
    }
}
