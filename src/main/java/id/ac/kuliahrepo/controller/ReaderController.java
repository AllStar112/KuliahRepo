package id.ac.kuliahrepo.controller;

import id.ac.kuliahrepo.exception.FileReadException;
import id.ac.kuliahrepo.exception.InvalidFileFormatException;
import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.model.Dokumen;
import id.ac.kuliahrepo.reader.INativeDocumentReader;
import id.ac.kuliahrepo.reader.NativeDocumentReaderFactory;
import id.ac.kuliahrepo.service.DocumentService;

import javax.swing.JComponent;
import java.io.File;
import java.nio.file.Path;

public class ReaderController {
    private final DocumentService documentService;
    private final NativeDocumentReaderFactory readerFactory;
    private final DashboardController dashboardController;

    public ReaderController(DocumentService documentService, NativeDocumentReaderFactory readerFactory,
                            DashboardController dashboardController) {
        this.documentService = documentService;
        this.readerFactory = readerFactory;
        this.dashboardController = dashboardController;
    }

    public JComponent buildNativeViewer(Dokumen doc) throws FileReadException, InvalidFileFormatException {
        Path filePath = documentService.resolvePhysicalFilePath(doc);
        INativeDocumentReader reader = readerFactory.getReader(doc.getFileAsset().getExtension());
        return reader.renderDocument(filePath);
    }

    public String getHierarchyLabel(String kodeMatkul) {
        return documentService.getHierarchyLabel(kodeMatkul);
    }

    public int handleGiveStar(String docId) throws StorageException, FileReadException {
        Dokumen updated = documentService.beriStar(docId);
        dashboardController.refreshContent();
        return updated.getSkorPopularitas();
    }

    public void handleDownloadOriginal(Dokumen doc, File destinationFile) throws StorageException {
        documentService.downloadOriginalFile(doc, destinationFile);
    }
}
