package id.ac.kuliahrepo.model;

public class Mahasiswa extends User {
    private static final long serialVersionUID = 1L;

    private final String nim;

    public Mahasiswa(String id, String nama, String nim) {
        super(id, nama, "Mahasiswa");
        this.nim = nim;
    }

    public String getNim() {
        return nim;
    }

    @Override
    public String getNomorIdentitas() {
        return nim;
    }

    @Override
    public String getHakAkses() {
        return "Mahasiswa (NIM: " + nim + ") — Berhak mengunggah Summary File (Rangkuman Mandiri) serta membaca & mengunduh semua dokumen.";
    }

    @Override
    public DocumentType getAllowedUploadType() {
        return DocumentType.SUMMARY;
    }
}
