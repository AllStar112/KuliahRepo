package model;

import java.io.Serializable;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

public class FileAsset implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String originalFileName;
    private final String extension;
    private final String relativeFilePath;
    private final long sizeBytes;

    public FileAsset(String originalFileName, String extension, String relativeFilePath, long sizeBytes) {
        this.originalFileName = originalFileName;
        this.extension = extension.toLowerCase();
        this.relativeFilePath = relativeFilePath.replace("\\", "/");
        this.sizeBytes = sizeBytes;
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

    public long getSizeBytes() {
        return sizeBytes;
    }

    public Path getFilePath() {
        String[] segments = relativeFilePath.split("/");
        if (segments.length == 1) {
            return Paths.get(segments[0]);
        }
        String[] rest = Arrays.copyOfRange(segments, 1, segments.length);
        return Paths.get(segments[0], rest);
    }

    public String getFormattedSize() {
        if (sizeBytes < 1024) {
            return sizeBytes + " B";
        }
        double kb = sizeBytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        return String.format("%.2f MB", kb / 1024.0);
    }
}
