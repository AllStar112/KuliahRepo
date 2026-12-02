package id.ac.kuliahrepo.model;

import java.io.Serializable;

/**
 * Value Object (Composition dalam Dokumen) untuk menyimpan metadata dan lokasi relatif file asli.
 * Menggunakan String relativeFilePath agar 100% aman diserialisasi ke file .dat.
 */
public class FileAsset implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String originalFileName;
    private final String extension;
    private final String relativeFilePath;
    private final long fileSizeBytes;

    public FileAsset(String originalFileName, String extension, String relativeFilePath, long fileSizeBytes) {
        this.originalFileName = originalFileName;
        this.extension = extension.toUpperCase();
        this.relativeFilePath = relativeFilePath;
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getExtension() {
        return extension;
    }

    public String getRelativeFilePath() {
        return relativeFilePath;
    }

    public long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public String getFormattedSize() {
        if (fileSizeBytes < 1024) {
            return fileSizeBytes + " B";
        }
        double kb = fileSizeBytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        return String.format("%.2f MB", kb / 1024.0);
    }
}
