package id.ac.kuliahrepo.model;

public class Dosen extends User {
    private static final long serialVersionUID = 1L;

    private final String nidn;

    public Dosen(String id, String nama, String nidn) {
        super(id, nama, "Dosen");
        this.nidn = nidn;
    }

    public String getNidn() {
        return nidn;
    }

    @Override
    public String getNomorIdentitas() {
        return nidn;
    }

    @Override
    public String getHakAkses() {
        return "Dosen (NIDN: " + nidn + ") — Berhak mengunggah Source File (Materi Kuliah) serta membaca & mengunduh semua dokumen.";
    }

    @Override
    public DocumentType getAllowedUploadType() {
        return DocumentType.SOURCE;
    }
}
