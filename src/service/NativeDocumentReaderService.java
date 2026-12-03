package service;

import exception.FileReadException;
import exception.InvalidFileFormatException;
import model.Dokumen;
import model.FileAsset;
import reader.DocumentReader;

import javax.swing.JComponent;
import java.util.ArrayList;
import java.util.List;

public class NativeDocumentReaderService {
    private final List<DocumentReader> readers;

    public NativeDocumentReaderService(List<DocumentReader> initialReaders) {
        this.readers = new ArrayList<>(initialReaders);
    }

    public void registerReader(DocumentReader reader) {
        if (reader != null) {
            readers.add(reader);
        }
    }

    public JComponent renderDocument(Dokumen dokumen) throws FileReadException, InvalidFileFormatException {
        FileAsset asset = dokumen.getFileAsset();
        String ext = asset.getExtension();
        for (DocumentReader reader : readers) {
            if (reader.supports(ext)) {
                return reader.render(asset);
            }
        }
        throw new InvalidFileFormatException("Tidak ada reader yang mendukung format file: ." + ext);
    }
}
