package otopark.model;

/** Otomobil: orta boy yere ihtiyaç duyar, normal ücret öder. */
public class Otomobil extends Arac {

    public Otomobil(String plaka) {
        super(plaka);
    }

    @Override
    public AracTipi getTip() {
        return AracTipi.OTOMOBIL;
    }

    @Override
    public YerBoyutu gerekenYerBoyutu() {
        return YerBoyutu.ORTA;
    }

    @Override
    public double ucretKatsayisi() {
        return 1.0;
    }
}
