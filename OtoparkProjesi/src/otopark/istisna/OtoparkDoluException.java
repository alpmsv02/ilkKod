package otopark.istisna;

/** Araca uygun boş yer kalmadığında fırlatılır. */
public class OtoparkDoluException extends Exception {

    private static final long serialVersionUID = 1L;

    public OtoparkDoluException(String mesaj) {
        super(mesaj);
    }
}
