package otopark.ucret;

import java.time.Duration;
import otopark.model.Arac;

/**
 * TASARIM KALIBI: Strategy (Strateji).
 * Ücret hesaplama algoritması çalışma zamanında değiştirilebilir.
 */
public interface UcretStratejisi {

    double hesapla(Arac arac, Duration sure);

    String ad();
}
