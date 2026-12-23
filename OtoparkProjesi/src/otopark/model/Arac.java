package otopark.model;

/**
 * Tüm araçların ortak soyut (abstract) sınıfı.
 * OOP: Soyutlama (abstraction) ve kapsülleme (encapsulation) örneği.
 * Alt sınıflar tipe özel davranışları (polymorphism) kendileri belirler.
 */
public abstract class Arac {

    private final String plaka;

    protected Arac(String plaka) {
        if (plaka == null || plaka.isBlank()) {
            throw new IllegalArgumentException("Plaka bos olamaz");
        }
        this.plaka = plaka.trim().toUpperCase();
    }

    public String getPlaka() {
        return plaka;
    }

    /** Aracın tipi. */
    public abstract AracTipi getTip();

    /** Aracın sığabileceği en küçük park yeri boyutu. */
    public abstract YerBoyutu gerekenYerBoyutu();

    /** Ücret hesaplamada kullanılan katsayı (otomobil = 1.0). */
    public abstract double ucretKatsayisi();

    @Override
    public String toString() {
        return getTip() + " [" + plaka + "]";
    }
}
