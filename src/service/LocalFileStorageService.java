package service;

import exception.FileReadException;
import exception.InvalidFileFormatException;
import model.FileAsset;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class LocalFileStorageService implements IFileStorageService {
    private final ValidationService validationService;

    public LocalFileStorageService(ValidationService validationService) {
        this.validationService = validationService;
    }

    @Override
    public FileAsset storeFile(File sourceFile, String subFolder, String kodeMatkul)
            throws FileReadException, InvalidFileFormatException {
        if (sourceFile == null || !sourceFile.exists()) {
            throw new FileReadException("File sumber tidak ditemukan.");
        }

        String originalName = sourceFile.getName();
        String ext = validationService.extractExtension(originalName);
        if (ext.isEmpty()) {
            throw new InvalidFileFormatException("File tidak memiliki ekstensi yang valid.");
        }

        String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedFileName = System.currentTimeMillis() + "_" + safeName;

        Path targetDir = Paths.get("storage", subFolder, kodeMatkul);
        Path targetPath = targetDir.resolve(storedFileName);

        try {
            Files.createDirectories(targetDir);
            try (InputStream in = Files.newInputStream(sourceFile.toPath())) {
                Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
            long sizeBytes = Files.size(targetPath);
            String relativePath = "storage/" + subFolder + "/" + kodeMatkul + "/" + storedFileName;
            return new FileAsset(originalName, ext, relativePath, sizeBytes);
        } catch (IOException e) {
            throw new FileReadException("Gagal menyalin file ke storage lokal: " + e.getMessage(), e);
        }
    }

    @Override
    public void exportFile(FileAsset asset, File destinationFile) throws FileReadException {
        Path sourcePath = asset.getFilePath();
        if (!Files.exists(sourcePath)) {
            throw new FileReadException("File asli tidak ditemukan di storage: " + asset.getRelativeFilePath());
        }

        try (InputStream in = Files.newInputStream(sourcePath)) {
            Files.copy(in, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileReadException("Gagal mengunduh file asli: " + e.getMessage(), e);
        }
    }
}
