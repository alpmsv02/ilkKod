package otopark.istisna;

/** Çıkış yapmak istenen plaka otoparkta değilse fırlatılır. */
public class AracBulunamadiException extends Exception {

    private static final long serialVersionUID = 1L;

    public AracBulunamadiException(String mesaj) {
        super(mesaj);
    }
}
