package service;

import exception.DocumentNotFoundException;
import exception.FileReadException;
import exception.InvalidFileFormatException;
import exception.InvalidInputException;
import exception.UnauthorizedActionException;
import model.Dokumen;
import model.Dosen;
import model.FileAsset;
import model.JenisDokumen;
import model.Mahasiswa;
import model.MataKuliah;
import model.SourceDokumen;
import model.SummaryDokumen;
import model.User;
import repository.IDocumentRepository;

import javax.swing.JComponent;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class KuliahRepoService {
    private final IDocumentRepository repository;
    private final IFileStorageService fileStorageService;
    private final ValidationService validationService;
    private final SessionManager sessionManager;
    private final NativeDocumentReaderService readerService;

    public KuliahRepoService(IDocumentRepository repository,
                             IFileStorageService fileStorageService,
                             ValidationService validationService,
                             SessionManager sessionManager,
                             NativeDocumentReaderService readerService) {
        this.repository = repository;
        this.fileStorageService = fileStorageService;
        this.validationService = validationService;
        this.sessionManager = sessionManager;
        this.readerService = readerService;
    }

    public User login(String nama, String nomorInduk, String role) throws InvalidInputException {
        validationService.validateLoginInput(nama, nomorInduk, role);
        String cleanNama = nama.trim();
        String cleanId = nomorInduk.trim();

        User user = "Dosen".equalsIgnoreCase(role)
                ? new Dosen(cleanId, cleanNama)
                : new Mahasiswa(cleanId, cleanNama);
        sessionManager.login(user);
        return user;
    }

    public void logout() {
        sessionManager.logout();
    }

    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    public List<MataKuliah> getAllMataKuliah() {
        return repository.findAllMataKuliah();
    }

    public MataKuliah getMataKuliahByKode(String kodeMatkul) {
        return repository.findMataKuliahByKode(kodeMatkul);
    }

    public List<SourceDokumen> getSourceDocuments(String kodeMatkul, String topik, String keyword) {
        return filterByKeyword(repository.findSource(kodeMatkul, topik), keyword);
    }

    public List<SummaryDokumen> getSummaryDocuments(String kodeMatkul, String topik, String keyword) {
        return filterByKeyword(repository.findSummary(kodeMatkul, topik), keyword);
    }

    public List<SourceDokumen> getTopSourceLeaderboard(String kodeMatkul, String topik, int limit) {
        return repository.findSource(kodeMatkul, topik).stream()
                .sorted(Comparator.comparingInt(Dokumen::getSkorPopularitas).reversed()
                        .thenComparing(Dokumen::getJudul, String.CASE_INSENSITIVE_ORDER))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<SummaryDokumen> getTopSummaryLeaderboard(String kodeMatkul, String topik, int limit) {
        return repository.findSummary(kodeMatkul, topik).stream()
                .sorted(Comparator.comparingInt(Dokumen::getSkorPopularitas).reversed()
                        .thenComparing(Dokumen::getJudul, String.CASE_INSENSITIVE_ORDER))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public Dokumen uploadDokumen(String kodeMatkul, String namaTopik, String judul,
                                 JenisDokumen jenis, File file)
            throws InvalidInputException, UnauthorizedActionException,
                   InvalidFileFormatException, FileReadException {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            throw new UnauthorizedActionException("Anda harus login terlebih dahulu.");
        }
        if (!currentUser.canUpload(jenis)) {
            throw new UnauthorizedActionException(
                    currentUser.getRoleName() + " tidak memiliki hak akses untuk mengunggah " + jenis.getLabel() + "."
            );
        }

        validationService.validateUploadInput(kodeMatkul, namaTopik, judul, file);

        String docId = UUID.randomUUID().toString();
        FileAsset asset = fileStorageService.storeFile(file, jenis.getSubFolder(), kodeMatkul.trim());
        Dokumen dokumen = jenis.buatDokumen(
                docId,
                judul.trim(),
                currentUser,
                kodeMatkul.trim(),
                namaTopik.trim(),
                asset
        );
        dokumen.simpanKeRepository(repository);
        return dokumen;
    }

    public boolean toggleStar(String docId)
            throws DocumentNotFoundException, FileReadException, UnauthorizedActionException {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            throw new UnauthorizedActionException("Anda harus login untuk memberi Star.");
        }

        Dokumen dokumen = repository.findById(docId);
        boolean nowStarred;
        if (dokumen.sudahDiStarOleh(currentUser.getId())) {
            dokumen.hapusStar(currentUser.getId());
            nowStarred = false;
        } else {
            dokumen.tambahStar(currentUser.getId());
            nowStarred = true;
        }
        repository.persistChanges();
        return nowStarred;
    }

    public Dokumen getDokumenById(String docId) throws DocumentNotFoundException {
        return repository.findById(docId);
    }

    public JComponent renderDokumen(Dokumen dokumen) throws FileReadException, InvalidFileFormatException {
        return readerService.renderDocument(dokumen);
    }

    public void downloadDokumen(Dokumen dokumen, File destinationFile) throws FileReadException {
        fileStorageService.exportFile(dokumen.getFileAsset(), destinationFile);
    }

    private <T extends Dokumen> List<T> filterByKeyword(List<T> docs, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return docs;
        }
        String lower = keyword.trim().toLowerCase();
        return docs.stream()
                .filter(d -> d.getJudul().toLowerCase().contains(lower)
                        || d.getNamaTopik().toLowerCase().contains(lower)
                        || d.getPenulis().getNama().toLowerCase().contains(lower)
                        || d.getFileAsset().getOriginalFileName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }
}
