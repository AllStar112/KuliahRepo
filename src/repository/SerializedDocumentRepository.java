package repository;

import exception.DocumentNotFoundException;
import exception.FileReadException;
import model.Dokumen;
import model.MataKuliah;
import model.SourceDokumen;
import model.SummaryDokumen;
import model.Topik;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SerializedDocumentRepository implements IDocumentRepository {
    private final Path dataFilePath;
    private Map<String, MataKuliah> mataKuliahMap;

    public SerializedDocumentRepository() throws FileReadException {
        this.dataFilePath = Paths.get("storage", "data", "repository.dat");
        this.mataKuliahMap = new LinkedHashMap<>();
        loadFromDisk();
    }

    @SuppressWarnings("unchecked")
    private void loadFromDisk() throws FileReadException {
        if (!Files.exists(dataFilePath)) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(dataFilePath))) {
            Object obj = ois.readObject();
            if (obj != null) {
                this.mataKuliahMap = (Map<String, MataKuliah>) obj;
            }
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new FileReadException("Gagal membaca metadata repository.dat: " + e.getMessage(), e);
        }
    }

    private void saveToDisk() throws FileReadException {
        try {
            Path parent = dataFilePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(dataFilePath))) {
                oos.writeObject(mataKuliahMap);
            }
        } catch (IOException e) {
            throw new FileReadException("Gagal menyimpan metadata ke repository.dat: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveSource(String kodeMatkul, String topik, SourceDokumen doc) throws FileReadException {
        MataKuliah mk = mataKuliahMap.get(kodeMatkul);
        if (mk == null) {
            throw new FileReadException("Mata kuliah tidak ditemukan: " + kodeMatkul);
        }
        Topik targetTopik = mk.cariAtauBuatTopik(topik);
        targetTopik.tambahSource(doc);
        saveToDisk();
    }

    @Override
    public void saveSummary(String kodeMatkul, String topik, SummaryDokumen doc) throws FileReadException {
        MataKuliah mk = mataKuliahMap.get(kodeMatkul);
        if (mk == null) {
            throw new FileReadException("Mata kuliah tidak ditemukan: " + kodeMatkul);
        }
        Topik targetTopik = mk.cariAtauBuatTopik(topik);
        targetTopik.tambahSummary(doc);
        saveToDisk();
    }

    @Override
    public void persistChanges() throws FileReadException {
        saveToDisk();
    }

    @Override
    public List<SourceDokumen> findSource(String kodeMatkul, String topik) {
        List<SourceDokumen> result = new ArrayList<>();
        for (MataKuliah mk : getTargetCourses(kodeMatkul)) {
            for (Topik t : getTargetTopics(mk, topik)) {
                result.addAll(t.getDaftarSource());
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public List<SummaryDokumen> findSummary(String kodeMatkul, String topik) {
        List<SummaryDokumen> result = new ArrayList<>();
        for (MataKuliah mk : getTargetCourses(kodeMatkul)) {
            for (Topik t : getTargetTopics(mk, topik)) {
                result.addAll(t.getDaftarSummary());
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public Dokumen findById(String docId) throws DocumentNotFoundException {
        for (MataKuliah mk : mataKuliahMap.values()) {
            for (Topik t : mk.getDaftarTopik()) {
                for (SourceDokumen s : t.getDaftarSource()) {
                    if (s.getDocId().equals(docId)) {
                        return s;
                    }
                }
                for (SummaryDokumen sum : t.getDaftarSummary()) {
                    if (sum.getDocId().equals(docId)) {
                        return sum;
                    }
                }
            }
        }
        throw new DocumentNotFoundException("Dokumen dengan ID '" + docId + "' tidak ditemukan.");
    }

    @Override
    public List<MataKuliah> findAllMataKuliah() {
        return Collections.unmodifiableList(new ArrayList<>(mataKuliahMap.values()));
    }

    @Override
    public MataKuliah findMataKuliahByKode(String kodeMatkul) {
        return mataKuliahMap.get(kodeMatkul);
    }

    @Override
    public void addMataKuliah(MataKuliah mataKuliah) throws FileReadException {
        mataKuliahMap.put(mataKuliah.getKodeMatkul(), mataKuliah);
        saveToDisk();
    }

    @Override
    public boolean isEmpty() {
        return mataKuliahMap.isEmpty();
    }

    private List<MataKuliah> getTargetCourses(String kodeMatkul) {
        if (kodeMatkul == null || kodeMatkul.trim().isEmpty()) {
            return new ArrayList<>(mataKuliahMap.values());
        }
        MataKuliah mk = mataKuliahMap.get(kodeMatkul);
        if (mk == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(mk);
    }

    private List<Topik> getTargetTopics(MataKuliah mk, String topik) {
        if (topik == null || topik.trim().isEmpty()) {
            return mk.getDaftarTopik();
        }
        Topik found = mk.cariTopik(topik);
        if (found == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(found);
    }
}
