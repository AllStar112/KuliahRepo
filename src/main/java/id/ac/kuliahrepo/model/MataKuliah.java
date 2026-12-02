package id.ac.kuliahrepo.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Memisahkan koleksi SourceDokumen dan SummaryDokumen secara eksplisit.
 */
public class MataKuliah implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String kodeMatkul;
    private final String namaMatkul;
    private final String prodiId;
    private final List<SourceDokumen> daftarSource = new ArrayList<>();
    private final List<SummaryDokumen> daftarSummary = new ArrayList<>();

    public MataKuliah(String kodeMatkul, String namaMatkul, String prodiId) {
        this.kodeMatkul = kodeMatkul;
        this.namaMatkul = namaMatkul;
        this.prodiId = prodiId;
    }

    public String getKodeMatkul() {
        return kodeMatkul;
    }

    public String getNamaMatkul() {
        return namaMatkul;
    }

    public String getProdiId() {
        return prodiId;
    }

    public void tambahSourceDokumen(SourceDokumen doc) {
        daftarSource.add(doc);
    }

    public void tambahSummaryDokumen(SummaryDokumen doc) {
        daftarSummary.add(doc);
    }

    public List<SourceDokumen> getDaftarSourceDokumen() {
        return Collections.unmodifiableList(daftarSource);
    }

    public List<SummaryDokumen> getDaftarSummaryDokumen() {
        return Collections.unmodifiableList(daftarSummary);
    }

    public int getTotalDokumen() {
        return daftarSource.size() + daftarSummary.size();
    }

    @Override
    public String toString() {
        return kodeMatkul + " - " + namaMatkul;
    }
}
