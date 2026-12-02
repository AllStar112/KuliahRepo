package id.ac.kuliahrepo.repository;

import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.model.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementasi repositori berbasis Java Object Serialization (.dat) tanpa database eksternal.
 * Menyimpan seluruh struktur Fakultas -> Prodi -> MataKuliah -> Source & Summary ke storage/data/repository.dat.
 */
public class SerializedDocumentRepository implements IDocumentRepository {
    private static final Path DATA_FILE = Paths.get("storage", "data", "repository.dat");

    private Map<String, Fakultas> mapFakultas = new LinkedHashMap<>();
    private final Map<String, ProgramStudi> mapProdi = new LinkedHashMap<>();
    private final Map<String, MataKuliah> mapMatkul = new LinkedHashMap<>();

    @Override
    public void tambahFakultas(Fakultas fakultas) {
        mapFakultas.put(fakultas.getFakultasId(), fakultas);
    }

    @Override
    public void tambahProdi(ProgramStudi prodi) {
        mapProdi.put(prodi.getProdiId(), prodi);
        Fakultas fak = mapFakultas.get(prodi.getFakultasId());
        if (fak != null) {
            fak.tambahProdi(prodi);
        }
    }

    @Override
    public void tambahMataKuliah(MataKuliah matkul) {
        mapMatkul.put(matkul.getKodeMatkul(), matkul);
        ProgramStudi prodi = mapProdi.get(matkul.getProdiId());
        if (prodi != null) {
            prodi.tambahMataKuliah(matkul);
        }
    }

    @Override
    public void simpanSourceDokumen(SourceDokumen doc) throws StorageException {
        MataKuliah mk = mapMatkul.get(doc.getKodeMatkul());
        if (mk == null) {
            throw new StorageException("Mata kuliah tidak ditemukan: " + doc.getKodeMatkul());
        }
        mk.tambahSourceDokumen(doc);
        saveAll();
    }

    @Override
    public void simpanSummaryDokumen(SummaryDokumen doc) throws StorageException {
        MataKuliah mk = mapMatkul.get(doc.getKodeMatkul());
        if (mk == null) {
            throw new StorageException("Mata kuliah tidak ditemukan: " + doc.getKodeMatkul());
        }
        mk.tambahSummaryDokumen(doc);
        saveAll();
    }

    @Override
    public List<Fakultas> getSemuaFakultas() {
        return new ArrayList<>(mapFakultas.values());
    }

    @Override
    public Optional<Fakultas> findFakultasById(String fakultasId) {
        return Optional.ofNullable(mapFakultas.get(fakultasId));
    }

    @Override
    public Optional<ProgramStudi> findProdiById(String prodiId) {
        return Optional.ofNullable(mapProdi.get(prodiId));
    }

    @Override
    public Optional<MataKuliah> findMatkulByKode(String kodeMatkul) {
        return Optional.ofNullable(mapMatkul.get(kodeMatkul));
    }

    private List<MataKuliah> resolveMataKuliahByDirectory(String level, String targetId) {
        if (level == null || "ALL".equalsIgnoreCase(level)) {
            return new ArrayList<>(mapMatkul.values());
        }
        if ("MATKUL".equalsIgnoreCase(level)) {
            MataKuliah mk = mapMatkul.get(targetId);
            return mk != null ? List.of(mk) : List.of();
        }
        if ("PRODI".equalsIgnoreCase(level)) {
            ProgramStudi prodi = mapProdi.get(targetId);
            return prodi != null ? prodi.getDaftarMatkul() : List.of();
        }
        if ("FAKULTAS".equalsIgnoreCase(level)) {
            Fakultas fak = mapFakultas.get(targetId);
            if (fak == null) return List.of();
            return fak.getDaftarProdi().stream()
                    .flatMap(p -> p.getDaftarMatkul().stream())
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    @Override
    public List<SourceDokumen> findSourceByDirectory(String level, String targetId) {
        return resolveMataKuliahByDirectory(level, targetId).stream()
                .flatMap(mk -> mk.getDaftarSourceDokumen().stream())
                .collect(Collectors.toList());
    }

    @Override
    public List<SummaryDokumen> findSummaryByDirectory(String level, String targetId) {
        return resolveMataKuliahByDirectory(level, targetId).stream()
                .flatMap(mk -> mk.getDaftarSummaryDokumen().stream())
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Dokumen> findDokumenById(String docId) {
        for (MataKuliah mk : mapMatkul.values()) {
            for (SourceDokumen s : mk.getDaftarSourceDokumen()) {
                if (s.getDocId().equals(docId)) return Optional.of(s);
            }
            for (SummaryDokumen sm : mk.getDaftarSummaryDokumen()) {
                if (sm.getDocId().equals(docId)) return Optional.of(sm);
            }
        }
        return Optional.empty();
    }

    @Override
    public String getHierarchyLabelByMatkul(String kodeMatkul) {
        MataKuliah mk = mapMatkul.get(kodeMatkul);
        if (mk == null) return kodeMatkul;
        ProgramStudi prodi = mapProdi.get(mk.getProdiId());
        Fakultas fak = (prodi != null) ? mapFakultas.get(prodi.getFakultasId()) : null;
        String fakNama = (fak != null) ? fak.getNamaFakultas() : "-";
        String prodiNama = (prodi != null) ? prodi.getNamaProdi() : "-";
        return fakNama + " > " + prodiNama + " > " + mk.getKodeMatkul() + " - " + mk.getNamaMatkul();
    }

    @Override
    public boolean isEmpty() {
        return mapFakultas.isEmpty();
    }

    @Override
    public void saveAll() throws StorageException {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(DATA_FILE))) {
                oos.writeObject(mapFakultas);
            }
        } catch (IOException e) {
            throw new StorageException("Gagal menyimpan metadata ke repository.dat: " + e.getMessage(), e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void loadAll() throws StorageException {
        if (!Files.exists(DATA_FILE)) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(DATA_FILE))) {
            Object obj = ois.readObject();
            if (obj instanceof Map<?, ?> loadedMap) {
                this.mapFakultas = (Map<String, Fakultas>) loadedMap;
                rebuildIndexMaps();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new StorageException(
                    "Gagal membaca repository.dat (jika struktur class berubah, hapus folder storage/data/repository.dat): "
                            + e.getMessage(), e);
        }
    }

    private void rebuildIndexMaps() {
        mapProdi.clear();
        mapMatkul.clear();
        for (Fakultas fak : mapFakultas.values()) {
            for (ProgramStudi prodi : fak.getDaftarProdi()) {
                mapProdi.put(prodi.getProdiId(), prodi);
                for (MataKuliah mk : prodi.getDaftarMatkul()) {
                    mapMatkul.put(mk.getKodeMatkul(), mk);
                }
            }
        }
    }
}
