package otopark.model;

/** Kamyonet: yalnızca büyük yere sığar, 1.5 kat ücret öder. */
public class Kamyonet extends Arac {

    public Kamyonet(String plaka) {
        super(plaka);
    }

    @Override
    public AracTipi getTip() {
        return AracTipi.KAMYONET;
    }

    @Override
    public YerBoyutu gerekenYerBoyutu() {
        return YerBoyutu.BUYUK;
    }

    @Override
    public double ucretKatsayisi() {
        return 1.5;
    }
}
