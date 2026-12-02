package id.ac.kuliahrepo.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Dokumen implements Rankable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String docId;
    private final String judul;
    private final User penulis;
    private final String kodeMatkul;
    private final FileAsset fileAsset;
    private final LocalDateTime tanggalUpload;
    private int jumlahStar;

    protected Dokumen(String docId, String judul, User penulis, String kodeMatkul, FileAsset fileAsset, int jumlahStar) {
        this.docId = docId;
        this.judul = judul;
        this.penulis = penulis;
        this.kodeMatkul = kodeMatkul;
        this.fileAsset = fileAsset;
        this.jumlahStar = Math.max(0, jumlahStar);
        this.tanggalUpload = LocalDateTime.now();
    }

    public String getDocId() {
        return docId;
    }

    public String getJudul() {
        return judul;
    }

    public User getPenulis() {
        return penulis;
    }

    public String getKodeMatkul() {
        return kodeMatkul;
    }

    public FileAsset getFileAsset() {
        return fileAsset;
    }

    public String getTanggalUploadFormatted() {
        return tanggalUpload.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
    }

    @Override
    public void tambahStar() {
        this.jumlahStar++;
    }

    @Override
    public int getSkorPopularitas() {
        return this.jumlahStar;
    }

    public abstract DocumentType getJenis();

    public abstract String formatTampilan();
}
