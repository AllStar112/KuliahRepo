package id.ac.kuliahrepo.model;

public class SourceDokumen extends Dokumen {
    private static final long serialVersionUID = 1L;

    private final int pertemuanKe;

    public SourceDokumen(String docId, String judul, User penulis, String kodeMatkul,
                         FileAsset fileAsset, int pertemuanKe, int jumlahStar) {
        super(docId, judul, penulis, kodeMatkul, fileAsset, jumlahStar);
        this.pertemuanKe = pertemuanKe;
    }

    public int getPertemuanKe() {
        return pertemuanKe;
    }

    @Override
    public DocumentType getJenis() {
        return DocumentType.SOURCE;
    }

    @Override
    public String formatTampilan() {
        return String.format("[SOURCE FILE • Pertemuan Ke-%d • Format: %s] ID: %s | Oleh: %s",
                pertemuanKe, getFileAsset().getExtension(), getDocId(), getPenulis().getNama());
    }
}
