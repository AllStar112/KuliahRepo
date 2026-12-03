package model;

import exception.FileReadException;
import repository.IDocumentRepository;

public class SourceDokumen extends Dokumen {
    private static final long serialVersionUID = 1L;

    public SourceDokumen(String docId, String judul, User penulis,
                         String kodeMatkul, String namaTopik, FileAsset fileAsset) {
        super(docId, judul, penulis, kodeMatkul, namaTopik, fileAsset);
    }

    @Override
    public JenisDokumen getJenis() {
        return JenisDokumen.SOURCE;
    }

    @Override
    public String getStorageSubFolder() {
        return "source";
    }

    @Override
    public String formatTampilan() {
        return "[SOURCE] " + judul
                + "  |  Topik: " + namaTopik
                + "  |  Dosen: " + penulis.getNama()
                + "  |  File: ." + fileAsset.getExtension().toUpperCase()
                + " (" + fileAsset.getFormattedSize() + ")";
    }

    @Override
    public void simpanKeRepository(IDocumentRepository repository) throws FileReadException {
        repository.saveSource(kodeMatkul, namaTopik, this);
    }
}
