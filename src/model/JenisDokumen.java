package model;

public enum JenisDokumen {
    SOURCE("Source (Materi Dosen)", "source") {
        @Override
        public Dokumen buatDokumen(String docId, String judul, User penulis,
                                   String kodeMatkul, String namaTopik, FileAsset fileAsset) {
            return new SourceDokumen(docId, judul, penulis, kodeMatkul, namaTopik, fileAsset);
        }
    },
    SUMMARY("Summary (Rangkuman Mahasiswa)", "summary") {
        @Override
        public Dokumen buatDokumen(String docId, String judul, User penulis,
                                   String kodeMatkul, String namaTopik, FileAsset fileAsset) {
            return new SummaryDokumen(docId, judul, penulis, kodeMatkul, namaTopik, fileAsset);
        }
    };

    private final String label;
    private final String subFolder;

    JenisDokumen(String label, String subFolder) {
        this.label = label;
        this.subFolder = subFolder;
    }

    public String getLabel() {
        return label;
    }

    public String getSubFolder() {
        return subFolder;
    }

    public abstract Dokumen buatDokumen(String docId, String judul, User penulis,
                                        String kodeMatkul, String namaTopik, FileAsset fileAsset);
}
