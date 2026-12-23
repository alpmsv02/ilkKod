package otopark.depo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import otopark.model.Bilet;

/** Biletleri bellekte (RAM) tutan depo. İleride DosyaBiletDeposu vb. eklenebilir. */
public class BellekBiletDeposu implements BiletDeposu {

    private final Map<String, Bilet> aktifler = new HashMap<>();   // plaka -> bilet
    private final List<Bilet> kapananlar = new ArrayList<>();

    @Override
    public void aktifKaydet(Bilet bilet) {
        aktifler.put(bilet.getArac().getPlaka(), bilet);
    }

    @Override
    public Optional<Bilet> aktifBul(String plaka) {
        return Optional.ofNullable(aktifler.get(plaka));
    }

    @Override
    public void kapanmisaTasi(Bilet bilet) {
        aktifler.remove(bilet.getArac().getPlaka());
        kapananlar.add(bilet);
    }

    @Override
    public List<Bilet> gecmis() {
        return Collections.unmodifiableList(kapananlar);
    }
}
