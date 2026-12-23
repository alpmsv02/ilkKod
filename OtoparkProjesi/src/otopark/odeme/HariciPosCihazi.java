package otopark.odeme;

/**
 * Üçüncü taraf bankanın POS kütüphanesi (Adapter kalıbında "Adaptee").
 * Bu sınıfın kodunu DEĞİŞTİREMEYİZ: arayüzü sistemimizle uyumsuzdur
 * (tutarı kuruş olarak ister, sonuç olarak sayısal kod döndürür).
 */
public class HariciPosCihazi {

    public static final int ONAY = 0;
    public static final int RED = 51;

    /** Limit üstü çekimleri reddeden basit bir banka simülasyonu. */
    private static final long LIMIT_KURUS = 1_000_000;   // 10.000 TL

    public int cekimYap(long kurus, String aciklama) {
        if (kurus <= 0 || kurus > LIMIT_KURUS) {
            System.out.println("   [POS] Islem reddedildi (kod " + RED + ")");
            return RED;
        }
        System.out.printf("   [POS] %d kurus cekildi - %s%n", kurus, aciklama);
        return ONAY;
    }
}
