package id.ac.kuliahrepo.repository;

import id.ac.kuliahrepo.exception.InvalidFileFormatException;
import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.model.DocumentType;
import id.ac.kuliahrepo.model.FileAsset;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;

/**
 * Bertanggung jawab khusus (SRP) untuk I/O file fisik di folder storage/source/ dan storage/summary/.
 */
public class FileStorageManager {
    public static final Path ROOT_STORAGE = Paths.get("storage");
    public static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "docx", "txt", "rtf", "html", "htm");

    public String extractExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }

    public void validateFile(File file) throws InvalidFileFormatException {
        if (file == null || !file.exists() || !file.isFile()) {
            throw new InvalidFileFormatException("File tidak ditemukan atau bukan file valid.");
        }
        String ext = extractExtension(file.getName());
        if (!SUPPORTED_EXTENSIONS.contains(ext)) {
            throw new InvalidFileFormatException(
                    "Format '." + ext + "' tidak didukung. Format yang didukung: PDF, DOCX, TXT, RTF, HTML.");
        }
        if (file.length() == 0) {
            throw new InvalidFileFormatException("File kosong (0 byte) tidak dapat diunggah.");
        }
    }

    /**
     * Menyalin file asli ke folder terpisah:
     * - storage/source/{kodeMatkul}/{docId}_{namaAsli}
     * - storage/summary/{kodeMatkul}/{docId}_{namaAsli}
     */
    public FileAsset storePhysicalFile(File sourceFile, DocumentType type, String kodeMatkul, String docId)
            throws InvalidFileFormatException, StorageException {
        validateFile(sourceFile);

        String categoryFolder = (type == DocumentType.SOURCE) ? "source" : "summary";
        String safeFileName = sourceFile.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path targetDir = ROOT_STORAGE.resolve(categoryFolder).resolve(kodeMatkul);
        Path targetPath = targetDir.resolve(docId + "_" + safeFileName);

        try {
            Files.createDirectories(targetDir);
            Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            long size = Files.size(targetPath);
            String ext = extractExtension(sourceFile.getName());
            // Simpan path relatif dengan separator '/' agar portabel lintas OS
            String relativePath = targetPath.toString().replace("\\", "/");
            return new FileAsset(sourceFile.getName(), ext, relativePath, size);
        } catch (IOException e) {
            throw new StorageException("Gagal menyalin file ke penyimpanan lokal: " + e.getMessage(), e);
        }
    }

    public Path resolvePath(FileAsset asset) {
        return Paths.get(asset.getRelativeFilePath());
    }

    public void exportFileToDestination(FileAsset asset, File destinationFile) throws StorageException {
        Path sourcePath = resolvePath(asset);
        if (!Files.exists(sourcePath)) {
            throw new StorageException("File fisik tidak ditemukan di penyimpanan: " + sourcePath);
        }
        try {
            Files.copy(sourcePath, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Gagal mengekspor file ke " + destinationFile.getAbsolutePath(), e);
        }
    }
}
