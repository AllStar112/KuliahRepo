package model;

import exception.FileReadException;
import repository.IDocumentRepository;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public abstract class Dokumen implements Serializable, Rankable {
    private static final long serialVersionUID = 1L;

    protected String docId;
    protected String judul;
    protected User penulis;
    protected String kodeMatkul;
    protected String namaTopik;
    protected FileAsset fileAsset;
    protected Set<String> starredByUserIds;

    protected Dokumen(String docId, String judul, User penulis,
                      String kodeMatkul, String namaTopik, FileAsset fileAsset) {
        this.docId = docId;
        this.judul = judul;
        this.penulis = penulis;
        this.kodeMatkul = kodeMatkul;
        this.namaTopik = namaTopik;
        this.fileAsset = fileAsset;
        this.starredByUserIds = new HashSet<>();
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

    public String getNamaTopik() {
        return namaTopik;
    }

    public FileAsset getFileAsset() {
        return fileAsset;
    }

    public Set<String> getStarredByUserIds() {
        return Collections.unmodifiableSet(starredByUserIds);
    }

    @Override
    public void tambahStar(String userId) {
        if (userId != null && !userId.trim().isEmpty()) {
            starredByUserIds.add(userId);
        }
    }

    public void hapusStar(String userId) {
        if (userId != null) {
            starredByUserIds.remove(userId);
        }
    }

    public boolean sudahDiStarOleh(String userId) {
        return userId != null && starredByUserIds.contains(userId);
    }

    @Override
    public int getSkorPopularitas() {
        return starredByUserIds.size();
    }

    public abstract JenisDokumen getJenis();

    public abstract String getStorageSubFolder();

    public abstract String formatTampilan();

    public abstract void simpanKeRepository(IDocumentRepository repository) throws FileReadException;
}
