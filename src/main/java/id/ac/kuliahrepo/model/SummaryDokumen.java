package id.ac.kuliahrepo.model;

/**
 * SummaryDokumen berdiri mandiri sebagai rangkuman mahasiswa tanpa fitur linked-to-source.
 */
public class SummaryDokumen extends Dokumen {
    private static final long serialVersionUID = 1L;

    public SummaryDokumen(String docId, String judul, User penulis, String kodeMatkul,
                          FileAsset fileAsset, int jumlahStar) {
        super(docId, judul, penulis, kodeMatkul, fileAsset, jumlahStar);
    }

    @Override
    public DocumentType getJenis() {
        return DocumentType.SUMMARY;
    }

    @Override
    public String formatTampilan() {
        return String.format("[SUMMARY FILE • Rangkuman Mandiri • Format: %s] ID: %s | Oleh: %s",
                getFileAsset().getExtension(), getDocId(), getPenulis().getNama());
    }
}
