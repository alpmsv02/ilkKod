package otopark.istisna;

/** Ödeme sağlayıcısı işlemi reddettiğinde fırlatılır. */
public class OdemeBasarisizException extends Exception {

    private static final long serialVersionUID = 1L;

    public OdemeBasarisizException(String mesaj) {
        super(mesaj);
    }
}
