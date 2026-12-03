package service;

import exception.InvalidFileFormatException;
import exception.InvalidInputException;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ValidationService {
    private static final Set<String> SUPPORTED_EXTENSIONS = new HashSet<>(
            Arrays.asList("pdf", "docx", "txt", "rtf", "html", "htm")
    );
    private static final long MAX_FILE_SIZE_BYTES = 25L * 1024L * 1024L;

    public void validateLoginInput(String nama, String nomorInduk, String role) throws InvalidInputException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new InvalidInputException("Nama lengkap wajib diisi.");
        }
        if (nomorInduk == null || nomorInduk.trim().isEmpty()) {
            throw new InvalidInputException("NIM / NIDN wajib diisi.");
        }
        String cleanId = nomorInduk.trim();
        if (!cleanId.matches("\\d+")) {
            throw new InvalidInputException("NIM / NIDN hanya boleh berisi angka.");
        }
        if (cleanId.length() < 4) {
            throw new InvalidInputException("NIM / NIDN minimal terdiri dari 4 digit angka.");
        }
        if (role == null || (!role.equalsIgnoreCase("Dosen") && !role.equalsIgnoreCase("Mahasiswa"))) {
            throw new InvalidInputException("Peran harus dipilih (Dosen atau Mahasiswa).");
        }
    }

    public void validateUploadInput(String kodeMatkul, String namaTopik, String judul, File file)
            throws InvalidInputException, InvalidFileFormatException {
        if (kodeMatkul == null || kodeMatkul.trim().isEmpty()) {
            throw new InvalidInputException("Mata kuliah wajib dipilih.");
        }
        if (namaTopik == null || namaTopik.trim().isEmpty()) {
            throw new InvalidInputException("Nama topik tidak boleh kosong.");
        }
        if (judul == null || judul.trim().isEmpty()) {
            throw new InvalidInputException("Judul dokumen tidak boleh kosong.");
        }
        if (file == null || !file.exists() || !file.isFile()) {
            throw new InvalidInputException("File dokumen wajib dipilih dan harus valid.");
        }

        String ext = extractExtension(file.getName());
        if (!SUPPORTED_EXTENSIONS.contains(ext)) {
            throw new InvalidFileFormatException(
                    "Format file '." + ext + "' tidak didukung. Format yang didukung: .pdf, .docx, .txt, .rtf, .html"
            );
        }

        long size = file.length();
        if (size <= 0) {
            throw new InvalidFileFormatException("Ukuran file tidak valid (file kosong).");
        }
        if (size > MAX_FILE_SIZE_BYTES) {
            throw new InvalidFileFormatException("Ukuran file melebihi batas maksimal 25 MB.");
        }
    }

    public String extractExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot < 0 || lastDot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastDot + 1).toLowerCase();
    }
}
