package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Topik implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String namaTopik;
    private final List<SourceDokumen> daftarSource;
    private final List<SummaryDokumen> daftarSummary;

    public Topik(String namaTopik) {
        this.namaTopik = namaTopik;
        this.daftarSource = new ArrayList<>();
        this.daftarSummary = new ArrayList<>();
    }

    public String getNamaTopik() {
        return namaTopik;
    }

    public void tambahSource(SourceDokumen doc) {
        if (doc != null) {
            daftarSource.add(doc);
        }
    }

    public void tambahSummary(SummaryDokumen doc) {
        if (doc != null) {
            daftarSummary.add(doc);
        }
    }

    public List<SourceDokumen> getDaftarSource() {
        return Collections.unmodifiableList(daftarSource);
    }

    public List<SummaryDokumen> getDaftarSummary() {
        return Collections.unmodifiableList(daftarSummary);
    }

    @Override
    public String toString() {
        return namaTopik;
    }
}
