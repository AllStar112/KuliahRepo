package repository;

import exception.DocumentNotFoundException;
import exception.FileReadException;
import model.Dokumen;
import model.MataKuliah;
import model.SourceDokumen;
import model.SummaryDokumen;

import java.util.List;

public interface IDocumentRepository {
    void saveSource(String kodeMatkul, String topik, SourceDokumen doc) throws FileReadException;
    void saveSummary(String kodeMatkul, String topik, SummaryDokumen doc) throws FileReadException;
    void persistChanges() throws FileReadException;
    List<SourceDokumen> findSource(String kodeMatkul, String topik);
    List<SummaryDokumen> findSummary(String kodeMatkul, String topik);
    Dokumen findById(String docId) throws DocumentNotFoundException;
    List<MataKuliah> findAllMataKuliah();
    MataKuliah findMataKuliahByKode(String kodeMatkul);
    void addMataKuliah(MataKuliah mataKuliah) throws FileReadException;
    boolean isEmpty();
}
