package id.ac.kuliahrepo.reader;

import id.ac.kuliahrepo.exception.InvalidFileFormatException;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory & Registry (SOLID: Open/Closed Principle).
 * Menambah format dokumen baru cukup mendaftarkan implementasi INativeDocumentReader baru tanpa mengubah kode GUI/Controller.
 */
public class NativeDocumentReaderFactory {
    private final Map<String, INativeDocumentReader> readerRegistry = new HashMap<>();

    public NativeDocumentReaderFactory() {
        registerReader("pdf", new PdfNativeReader());
        registerReader("docx", new DocxNativeReader());
        registerReader("txt", new TxtNativeReader());
        registerReader("html", new HtmlNativeReader());
        registerReader("htm", new HtmlNativeReader());
        registerReader("rtf", new RtfNativeReader());
    }

    public void registerReader(String extension, INativeDocumentReader reader) {
        readerRegistry.put(extension.toLowerCase(), reader);
    }

    public INativeDocumentReader getReader(String extension) throws InvalidFileFormatException {
        if (extension == null) {
            throw new InvalidFileFormatException("Ekstensi file tidak valid.");
        }
        INativeDocumentReader reader = readerRegistry.get(extension.toLowerCase());
        if (reader == null) {
            throw new InvalidFileFormatException("Belum tersedia native reader untuk format: ." + extension);
        }
        return reader;
    }
}
