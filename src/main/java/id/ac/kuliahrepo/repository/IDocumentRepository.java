package id.ac.kuliahrepo.repository;

import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.model.*;

import java.util.List;
import java.util.Optional;

/**
 * Interface Repository (SOLID: Dependency Inversion Principle).
 */
public interface IDocumentRepository {
    void tambahFakultas(Fakultas fakultas);
    void tambahProdi(ProgramStudi prodi);
    void tambahMataKuliah(MataKuliah matkul);

    void simpanSourceDokumen(SourceDokumen doc) throws StorageException;
    void simpanSummaryDokumen(SummaryDokumen doc) throws StorageException;

    List<Fakultas> getSemuaFakultas();
    Optional<Fakultas> findFakultasById(String fakultasId);
    Optional<ProgramStudi> findProdiById(String prodiId);
    Optional<MataKuliah> findMatkulByKode(String kodeMatkul);

    List<SourceDokumen> findSourceByDirectory(String level, String targetId);
    List<SummaryDokumen> findSummaryByDirectory(String level, String targetId);

    Optional<Dokumen> findDokumenById(String docId);
    String getHierarchyLabelByMatkul(String kodeMatkul);

    boolean isEmpty();
    void saveAll() throws StorageException;
    void loadAll() throws StorageException;
}
