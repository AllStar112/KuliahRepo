package id.ac.kuliahrepo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProgramStudi implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String prodiId;
    private final String namaProdi;
    private final String fakultasId;
    private final List<MataKuliah> daftarMatkul = new ArrayList<>();

    public ProgramStudi(String prodiId, String namaProdi, String fakultasId) {
        this.prodiId = prodiId;
        this.namaProdi = namaProdi;
        this.fakultasId = fakultasId;
    }

    public String getProdiId() {
        return prodiId;
    }

    public String getNamaProdi() {
        return namaProdi;
    }

    public String getFakultasId() {
        return fakultasId;
    }

    public void tambahMataKuliah(MataKuliah mk) {
        daftarMatkul.add(mk);
    }

    public List<MataKuliah> getDaftarMatkul() {
        return Collections.unmodifiableList(daftarMatkul);
    }

    @Override
    public String toString() {
        return namaProdi;
    }
}
