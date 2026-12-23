package otopark.gozlemci;

import otopark.model.Bilet;

/** Otopark girişindeki "boş yer" tabelası. */
public class BilgiEkrani implements OtoparkGozlemcisi {

    @Override
    public void aracGirdi(Bilet bilet, long toplamBosYer) {
        goster(toplamBosYer);
    }

    @Override
    public void aracCikti(Bilet bilet, long toplamBosYer) {
        goster(toplamBosYer);
    }

    private void goster(long bos) {
        String durum = (bos == 0) ? "OTOPARK DOLU" : "BOS YER: " + bos;
        System.out.println("   [TABELA] " + durum);
    }
}
