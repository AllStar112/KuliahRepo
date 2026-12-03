package model;

import exception.FileReadException;
import repository.IDocumentRepository;

public class SummaryDokumen extends Dokumen {
    private static final long serialVersionUID = 1L;

    public SummaryDokumen(String docId, String judul, User penulis,
                          String kodeMatkul, String namaTopik, FileAsset fileAsset) {
        super(docId, judul, penulis, kodeMatkul, namaTopik, fileAsset);
    }

    @Override
    public JenisDokumen getJenis() {
        return JenisDokumen.SUMMARY;
    }

    @Override
    public String getStorageSubFolder() {
        return "summary";
    }

    @Override
    public String formatTampilan() {
        return "[SUMMARY] " + judul
                + "  |  Topik: " + namaTopik
                + "  |  Mahasiswa: " + penulis.getNama()
                + "  |  File: ." + fileAsset.getExtension().toUpperCase()
                + " (" + fileAsset.getFormattedSize() + ")";
    }

    @Override
    public void simpanKeRepository(IDocumentRepository repository) throws FileReadException {
        repository.saveSummary(kodeMatkul, namaTopik, this);
    }
}
