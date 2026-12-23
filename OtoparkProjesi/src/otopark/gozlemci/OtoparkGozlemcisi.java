package otopark.gozlemci;

import otopark.model.Bilet;

/**
 * TASARIM KALIBI: Observer (Gözlemci).
 * Otoparkta giriş/çıkış olduğunda abone olan tüm gözlemciler haberdar edilir.
 */
public interface OtoparkGozlemcisi {

    void aracGirdi(Bilet bilet, long toplamBosYer);

    void aracCikti(Bilet bilet, long toplamBosYer);
}
