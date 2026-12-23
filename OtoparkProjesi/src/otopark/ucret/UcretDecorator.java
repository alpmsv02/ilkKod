package otopark.ucret;

import java.time.Duration;
import otopark.model.Arac;

/**
 * TASARIM KALIBI: Decorator (Dekoratör).
 * Bir ücret stratejisini, aynı arayüzü uygulayan başka bir nesneyle sarmalayarak
 * (wrap) alt sınıf türetmeden çalışma zamanında yeni maliyet ekler.
 */
public abstract class UcretDecorator implements UcretStratejisi {

    protected final UcretStratejisi sarilan;

    protected UcretDecorator(UcretStratejisi sarilan) {
        this.sarilan = sarilan;
    }

    @Override
    public double hesapla(Arac arac, Duration sure) {
        return sarilan.hesapla(arac, sure);
    }

    @Override
    public String ad() {
        return sarilan.ad();
    }
}
