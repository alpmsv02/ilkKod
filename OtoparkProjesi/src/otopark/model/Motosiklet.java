package otopark.model;

/** Motosiklet: küçük yere sığar, yarı ücret öder. */
public class Motosiklet extends Arac {

    public Motosiklet(String plaka) {
        super(plaka);
    }

    @Override
    public AracTipi getTip() {
        return AracTipi.MOTOSIKLET;
    }

    @Override
    public YerBoyutu gerekenYerBoyutu() {
        return YerBoyutu.KUCUK;
    }

    @Override
    public double ucretKatsayisi() {
        return 0.5;
    }
}
