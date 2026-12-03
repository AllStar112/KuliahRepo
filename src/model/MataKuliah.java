package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MataKuliah implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String kodeMatkul;
    private final String namaMatkul;
    private final List<Topik> daftarTopik;

    public MataKuliah(String kodeMatkul, String namaMatkul) {
        this.kodeMatkul = kodeMatkul;
        this.namaMatkul = namaMatkul;
        this.daftarTopik = new ArrayList<>();
    }

    public String getKodeMatkul() {
        return kodeMatkul;
    }

    public String getNamaMatkul() {
        return namaMatkul;
    }

    public void tambahTopik(Topik topik) {
        if (topik != null && cariTopik(topik.getNamaTopik()) == null) {
            daftarTopik.add(topik);
        }
    }

    public Topik cariTopik(String nama) {
        if (nama == null) {
            return null;
        }
        String target = nama.trim();
        for (Topik t : daftarTopik) {
            if (t.getNamaTopik().equalsIgnoreCase(target)) {
                return t;
            }
        }
        return null;
    }

    public Topik cariAtauBuatTopik(String nama) {
        String bersih = nama.trim();
        Topik existing = cariTopik(bersih);
        if (existing != null) {
            return existing;
        }
        Topik baru = new Topik(bersih);
        daftarTopik.add(baru);
        return baru;
    }

    public List<Topik> getDaftarTopik() {
        return Collections.unmodifiableList(daftarTopik);
    }

    @Override
    public String toString() {
        return kodeMatkul + " - " + namaMatkul;
    }
}
