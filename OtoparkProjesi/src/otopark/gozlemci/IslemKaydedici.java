package otopark.gozlemci;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import otopark.model.Bilet;

/** Tüm giriş/çıkış işlemlerini kayıt altına alır (log). */
public class IslemKaydedici implements OtoparkGozlemcisi {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final List<String> kayitlar = new ArrayList<>();

    @Override
    public void aracGirdi(Bilet bilet, long toplamBosYer) {
        kayitlar.add(String.format("%s GIRIS  #%d %s -> %s",
                bilet.getGirisZamani().format(FMT), bilet.getBiletNo(),
                bilet.getArac(), bilet.getParkYeri().getKod()));
    }

    @Override
    public void aracCikti(Bilet bilet, long toplamBosYer) {
        kayitlar.add(String.format("%s CIKIS  #%d %s  ucret: %.2f TL",
                bilet.getCikisZamani().format(FMT), bilet.getBiletNo(),
                bilet.getArac(), bilet.getUcret()));
    }

    public List<String> getKayitlar() {
        return Collections.unmodifiableList(kayitlar);
    }
}
