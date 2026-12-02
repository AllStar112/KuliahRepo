package id.ac.kuliahrepo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Fakultas implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String fakultasId;
    private final String namaFakultas;
    private final List<ProgramStudi> daftarProdi = new ArrayList<>();

    public Fakultas(String fakultasId, String namaFakultas) {
        this.fakultasId = fakultasId;
        this.namaFakultas = namaFakultas;
    }

    public String getFakultasId() {
        return fakultasId;
    }

    public String getNamaFakultas() {
        return namaFakultas;
    }

    public void tambahProdi(ProgramStudi prodi) {
        daftarProdi.add(prodi);
    }

    public List<ProgramStudi> getDaftarProdi() {
        return Collections.unmodifiableList(daftarProdi);
    }

    @Override
    public String toString() {
        return namaFakultas;
    }
}
