package otopark.odeme;

/**
 * TASARIM KALIBI: Adapter (Uyarlayıcı).
 * Uyumsuz HariciPosCihazi sınıfını, kodunu değiştirmeden sistemin beklediği
 * OdemeYontemi arayüzüne uyarlar.
 */
public class PosAdapter implements OdemeYontemi {

    private final HariciPosCihazi pos;

    public PosAdapter(HariciPosCihazi pos) {
        this.pos = pos;
    }

    @Override
    public boolean ode(double tutarTL) {
        long kurus = Math.round(tutarTL * 100);           // TL -> kuruş dönüşümü
        int sonuc = pos.cekimYap(kurus, "Otopark ucreti");
        return sonuc == HariciPosCihazi.ONAY;             // kod -> boolean dönüşümü
    }

    @Override
    public String ad() {
        return "Kredi Karti (POS)";
    }
}
