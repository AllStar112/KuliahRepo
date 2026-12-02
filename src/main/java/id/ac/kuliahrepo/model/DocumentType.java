package id.ac.kuliahrepo.model;

public enum DocumentType {
    SOURCE("Source File (Materi Dosen)"),
    SUMMARY("Summary File (Rangkuman Mahasiswa)");

    private final String displayName;

    DocumentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
