package otopark.odeme;

/** Kasada nakit ödeme. */
public class NakitOdeme implements OdemeYontemi {

    @Override
    public boolean ode(double tutarTL) {
        System.out.printf("   [KASA] %.2f TL nakit tahsil edildi%n", tutarTL);
        return true;
    }

    @Override
    public String ad() {
        return "Nakit";
    }
}
