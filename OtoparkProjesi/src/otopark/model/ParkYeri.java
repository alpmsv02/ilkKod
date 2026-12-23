package otopark.model;

/** Tek bir park yeri. Durumu (dolu/boş) yalnızca kendi metotlarıyla değişir. */
public class ParkYeri {

    private final String kod;          // örn. "K1-05"
    private final YerBoyutu boyut;
    private Arac arac;                 // null ise yer boştur

    public ParkYeri(String kod, YerBoyutu boyut) {
        this.kod = kod;
        this.boyut = boyut;
    }

    public boolean bosMu() {
        return arac == null;
    }

    /** Yer boşsa ve boyutu aracın ihtiyacına yetiyorsa true. */
    public boolean uygunMu(Arac a) {
        return bosMu() && boyut.ordinal() >= a.gerekenYerBoyutu().ordinal();
    }

    public void aracPark(Arac a) {
        if (!uygunMu(a)) {
            throw new IllegalStateException(kod + " bu arac icin uygun degil");
        }
        this.arac = a;
    }

    public Arac bosalt() {
        Arac cikan = arac;
        arac = null;
        return cikan;
    }

    public String getKod() {
        return kod;
    }

    public YerBoyutu getBoyut() {
        return boyut;
    }

    public Arac getArac() {
        return arac;
    }

    @Override
    public String toString() {
        return kod + " (" + boyut + ") " + (bosMu() ? "BOS" : arac.toString());
    }
}
