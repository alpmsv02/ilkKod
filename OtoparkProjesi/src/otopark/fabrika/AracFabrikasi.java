package otopark.fabrika;

import otopark.model.Arac;
import otopark.model.AracTipi;
import otopark.model.Kamyonet;
import otopark.model.Motosiklet;
import otopark.model.Otomobil;

/**
 * TASARIM KALIBI: Factory Method (Fabrika).
 * İstemci kod hangi somut sınıfın oluşturulacağını bilmez;
 * yalnızca tipi verir, fabrika doğru nesneyi üretir.
 */
public final class AracFabrikasi {

    private AracFabrikasi() { }

    public static Arac olustur(AracTipi tip, String plaka) {
        return switch (tip) {
            case MOTOSIKLET -> new Motosiklet(plaka);
            case OTOMOBIL -> new Otomobil(plaka);
            case KAMYONET -> new Kamyonet(plaka);
        };
    }
}
