package otopark.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Otoparkın bir katı; park yerlerini içerir (composition).
 *
 * TASARIM KALIBI: Iterator. Kat, Iterable arayüzünü uygular; böylece istemci
 * kod iç listeyi bilmeden "for (ParkYeri y : kat)" ile yerleri dolaşabilir.
 */
public class Kat implements Iterable<ParkYeri> {

    private final int numara;
    private final List<ParkYeri> yerler = new ArrayList<>();

    public Kat(int numara, int kucuk, int orta, int buyuk) {
        this.numara = numara;
        int sira = 1;
        sira = yerEkle(YerBoyutu.KUCUK, kucuk, sira);
        sira = yerEkle(YerBoyutu.ORTA, orta, sira);
        yerEkle(YerBoyutu.BUYUK, buyuk, sira);
    }

    private int yerEkle(YerBoyutu boyut, int adet, int baslangic) {
        for (int i = 0; i < adet; i++) {
            String kod = String.format("K%d-%02d", numara, baslangic + i);
            yerler.add(new ParkYeri(kod, boyut));
        }
        return baslangic + adet;
    }

    /** Araca uygun en küçük boş yeri bulur (büyük yerler israf edilmesin). */
    public Optional<ParkYeri> uygunYerBul(Arac arac) {
        ParkYeri secilen = null;
        for (ParkYeri y : this) {
            if (y.uygunMu(arac)
                    && (secilen == null || y.getBoyut().compareTo(secilen.getBoyut()) < 0)) {
                secilen = y;
            }
        }
        return Optional.ofNullable(secilen);
    }

    public long bosYerSayisi(YerBoyutu boyut) {
        long sayac = 0;
        for (ParkYeri y : this) {
            if (y.getBoyut() == boyut && y.bosMu()) {
                sayac++;
            }
        }
        return sayac;
    }

    public long bosYerSayisi() {
        long sayac = 0;
        for (ParkYeri y : this) {
            if (y.bosMu()) {
                sayac++;
            }
        }
        return sayac;
    }

    public int getNumara() {
        return numara;
    }

    /** Iterator kalıbı: yerleri salt-okunur bir yineleyici ile dolaştırır. */
    @Override
    public Iterator<ParkYeri> iterator() {
        return java.util.Collections.unmodifiableList(yerler).iterator();
    }
}
