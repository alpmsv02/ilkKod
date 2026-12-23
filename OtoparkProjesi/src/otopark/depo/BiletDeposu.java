package otopark.depo;

import java.util.List;
import java.util.Optional;
import otopark.model.Bilet;

/**
 * TASARIM KALIBI: Repository (Depo).
 * Biletlerin nerede saklandığı (bellek, dosya, veritabanı) iş mantığından gizlenir.
 * Otopark sınıfı somut sınıfa değil bu arayüze bağlıdır (SOLID - DIP).
 */
public interface BiletDeposu {

    void aktifKaydet(Bilet bilet);

    Optional<Bilet> aktifBul(String plaka);

    /** Bileti aktiflerden çıkarıp geçmişe taşır. */
    void kapanmisaTasi(Bilet bilet);

    List<Bilet> gecmis();
}
