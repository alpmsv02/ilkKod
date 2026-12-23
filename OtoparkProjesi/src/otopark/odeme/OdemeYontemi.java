package otopark.odeme;

/** Sistemin beklediği ödeme arayüzü (Adapter kalıbında "Target"). */
public interface OdemeYontemi {

    /** @return ödeme başarılıysa true */
    boolean ode(double tutarTL);

    String ad();
}
