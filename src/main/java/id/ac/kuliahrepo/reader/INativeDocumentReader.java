package id.ac.kuliahrepo.reader;

import id.ac.kuliahrepo.exception.FileReadException;

import javax.swing.JComponent;
import java.nio.file.Path;

/**
 * Interface Strategy untuk pembaca dokumen asli tanpa konversi ke Markdown (.md).
 */
public interface INativeDocumentReader {
    JComponent renderDocument(Path filePath) throws FileReadException;
}
