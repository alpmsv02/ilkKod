package otopark.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Araç girişinde kesilen park bileti. */
public class Bilet {

    private static int sayac = 1000;

    private final int biletNo;
    private final Arac arac;
    private final ParkYeri parkYeri;
    private final LocalDateTime girisZamani;
    private final Set<EkHizmet> ekHizmetler;
    private LocalDateTime cikisZamani;
    private double ucret;
    private String odemeBilgisi = "-";

    public Bilet(Arac arac, ParkYeri parkYeri, LocalDateTime girisZamani, Set<EkHizmet> ekHizmetler) {
        this.biletNo = ++sayac;
        this.arac = arac;
        this.parkYeri = parkYeri;
        this.girisZamani = girisZamani;
        this.ekHizmetler = ekHizmetler.isEmpty()
                ? EnumSet.noneOf(EkHizmet.class) : EnumSet.copyOf(ekHizmetler);
    }

    /** Bileti kapatır. Kapalı bir bilet tekrar kapatılamaz. */
    public void kapat(LocalDateTime cikis, double ucret) {
        if (!acikMi()) {
            throw new IllegalStateException("Bilet #" + biletNo + " zaten kapali");
        }
        if (cikis.isBefore(girisZamani)) {
            throw new IllegalArgumentException("Cikis zamani giristen once olamaz");
        }
        this.cikisZamani = cikis;
        this.ucret = ucret;
    }

    /** Park süresi; bilet kapanmadıysa verilen ana kadar olan süre. */
    public Duration sure(LocalDateTime an) {
        LocalDateTime son = (cikisZamani != null) ? cikisZamani : an;
        return Duration.between(girisZamani, son);
    }

    public boolean acikMi() {
        return cikisZamani == null;
    }

    public void setOdemeBilgisi(String odemeBilgisi) {
        this.odemeBilgisi = odemeBilgisi;
    }

    public int getBiletNo() { return biletNo; }
    public Arac getArac() { return arac; }
    public ParkYeri getParkYeri() { return parkYeri; }
    public LocalDateTime getGirisZamani() { return girisZamani; }
    public LocalDateTime getCikisZamani() { return cikisZamani; }
    public double getUcret() { return ucret; }
    public String getOdemeBilgisi() { return odemeBilgisi; }
    public Set<EkHizmet> getEkHizmetler() { return Collections.unmodifiableSet(ekHizmetler); }
}
