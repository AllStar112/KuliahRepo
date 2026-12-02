package id.ac.kuliahrepo.service;

import id.ac.kuliahrepo.exception.*;
import id.ac.kuliahrepo.model.*;
import id.ac.kuliahrepo.repository.FileStorageManager;
import id.ac.kuliahrepo.repository.IDocumentRepository;

import java.io.File;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service Layer utama yang menangani seluruh logika bisnis dokumen.
 * Bergantung pada abstraksi IDocumentRepository (SOLID: DIP).
 */
public class DocumentService {
    private final IDocumentRepository repository;
    private final FileStorageManager storageManager;

    public DocumentService(IDocumentRepository repository, FileStorageManager storageManager) {
        this.repository = repository;
        this.storageManager = storageManager;
    }

    public List<Fakultas> getSemuaFakultas() {
        return repository.getSemuaFakultas();
    }

    public String getHierarchyLabel(String kodeMatkul) {
        return repository.getHierarchyLabelByMatkul(kodeMatkul);
    }

    public SourceDokumen uploadSourceFile(User user, String kodeMatkul, String judul, int pertemuanKe, File file)
            throws UnauthorizedActionException, ValidationException, InvalidFileFormatException, StorageException {
        if (user == null || user.getAllowedUploadType() != DocumentType.SOURCE) {
            throw new UnauthorizedActionException("Akses Ditolak: Hanya Dosen yang diizinkan mengunggah Source File.");
        }
        validateCommonUploadInput(kodeMatkul, judul, file);
        if (pertemuanKe < 1 || pertemuanKe > 16) {
            throw new ValidationException("Nomor Pertemuan harus antara 1 sampai 16.");
        }

        String docId = "SRC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        FileAsset asset = storageManager.storePhysicalFile(file, DocumentType.SOURCE, kodeMatkul, docId);
        SourceDokumen doc = new SourceDokumen(docId, judul.trim(), user, kodeMatkul, asset, pertemuanKe, 1);
        repository.simpanSourceDokumen(doc);
        return doc;
    }

    public SummaryDokumen uploadSummaryFile(User user, String kodeMatkul, String judul, File file)
            throws UnauthorizedActionException, ValidationException, InvalidFileFormatException, StorageException {
        if (user == null || user.getAllowedUploadType() != DocumentType.SUMMARY) {
            throw new UnauthorizedActionException("Akses Ditolak: Hanya Mahasiswa yang diizinkan mengunggah Summary File.");
        }
        validateCommonUploadInput(kodeMatkul, judul, file);

        String docId = "SUM-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        FileAsset asset = storageManager.storePhysicalFile(file, DocumentType.SUMMARY, kodeMatkul, docId);
        SummaryDokumen doc = new SummaryDokumen(docId, judul.trim(), user, kodeMatkul, asset, 1);
        repository.simpanSummaryDokumen(doc);
        return doc;
    }

    private void validateCommonUploadInput(String kodeMatkul, String judul, File file) throws ValidationException {
        if (kodeMatkul == null || kodeMatkul.isBlank()) {
            throw new ValidationException("Mata Kuliah wajib dipilih.");
        }
        if (judul == null || judul.trim().isEmpty()) {
            throw new ValidationException("Judul dokumen tidak boleh kosong.");
        }
        if (file == null) {
            throw new ValidationException("Silakan pilih atau seret file yang ingin diunggah.");
        }
    }

    public List<SourceDokumen> getSourceFiles(String level, String targetId, String searchQuery) {
        String q = (searchQuery == null) ? "" : searchQuery.toLowerCase().trim();
        return repository.findSourceByDirectory(level, targetId).stream()
                .filter(d -> matchesSearch(d, q))
                .collect(Collectors.toList());
    }

    public List<SummaryDokumen> getSummaryFiles(String level, String targetId, String searchQuery) {
        String q = (searchQuery == null) ? "" : searchQuery.toLowerCase().trim();
        return repository.findSummaryByDirectory(level, targetId).stream()
                .filter(d -> matchesSearch(d, q))
                .collect(Collectors.toList());
    }

    private boolean matchesSearch(Dokumen d, String queryLower) {
        if (queryLower.isEmpty()) return true;
        String matkulLabel = repository.getHierarchyLabelByMatkul(d.getKodeMatkul()).toLowerCase();
        return d.getJudul().toLowerCase().contains(queryLower)
                || d.getPenulis().getNama().toLowerCase().contains(queryLower)
                || d.getFileAsset().getExtension().toLowerCase().contains(queryLower)
                || matkulLabel.contains(queryLower);
    }

    public List<SourceDokumen> getSourceLeaderboard(String level, String targetId) {
        return repository.findSourceByDirectory(level, targetId).stream()
                .sorted(Comparator.comparingInt(Dokumen::getSkorPopularitas).reversed())
                .limit(6)
                .collect(Collectors.toList());
    }

    public List<SummaryDokumen> getSummaryLeaderboard(String level, String targetId) {
        return repository.findSummaryByDirectory(level, targetId).stream()
                .sorted(Comparator.comparingInt(Dokumen::getSkorPopularitas).reversed())
                .limit(6)
                .collect(Collectors.toList());
    }

    public Dokumen beriStar(String docId) throws StorageException, FileReadException {
        Dokumen doc = repository.findDokumenById(docId)
                .orElseThrow(() -> new FileReadException("Dokumen tidak ditemukan: " + docId));
        doc.tambahStar();
        repository.saveAll();
        return doc;
    }

    public Dokumen getDokumenById(String docId) throws FileReadException {
        return repository.findDokumenById(docId)
                .orElseThrow(() -> new FileReadException("Dokumen tidak ditemukan: " + docId));
    }

    public Path resolvePhysicalFilePath(Dokumen doc) throws FileReadException {
        Path path = storageManager.resolvePath(doc.getFileAsset());
        if (!path.toFile().exists()) {
            throw new FileReadException("File fisik tidak ditemukan pada path: " + path);
        }
        return path;
    }

    public void downloadOriginalFile(Dokumen doc, File destination) throws StorageException {
        storageManager.exportFileToDestination(doc.getFileAsset(), destination);
    }
}
