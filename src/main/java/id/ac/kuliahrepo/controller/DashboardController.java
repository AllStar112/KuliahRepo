package id.ac.kuliahrepo.controller;

import id.ac.kuliahrepo.exception.FileReadException;
import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.model.*;
import id.ac.kuliahrepo.reader.NativeDocumentReaderFactory;
import id.ac.kuliahrepo.service.AuthService;
import id.ac.kuliahrepo.service.DocumentService;
import id.ac.kuliahrepo.view.DashboardFrame;
import id.ac.kuliahrepo.view.DocumentReaderFrame;
import id.ac.kuliahrepo.view.LoginFrame;
import id.ac.kuliahrepo.view.UploadFrame;

import java.util.List;

public class DashboardController {
    private final AuthService authService;
    private final DocumentService documentService;
    private final NativeDocumentReaderFactory readerFactory;
    private DashboardFrame view;

    private String activeLevel = "ALL";
    private String activeTargetId = null;
    private String activeLabel = "Semua Fakultas";
    private String currentSearch = "";

    public DashboardController(AuthService authService, DocumentService documentService,
                               NativeDocumentReaderFactory readerFactory) {
        this.authService = authService;
        this.documentService = documentService;
        this.readerFactory = readerFactory;
    }

    public void setView(DashboardFrame view) {
        this.view = view;
        refreshAll();
    }

    public User getCurrentUser() {
        return authService.getCurrentUser();
    }

    public List<Fakultas> getSemuaFakultas() {
        return documentService.getSemuaFakultas();
    }

    public String getHierarchyLabel(String kodeMatkul) {
        return documentService.getHierarchyLabel(kodeMatkul);
    }

    public void onDirectorySelected(String level, String targetId, String label) {
        this.activeLevel = level;
        this.activeTargetId = targetId;
        this.activeLabel = label;
        refreshContent();
    }

    public void onSearchChanged(String query) {
        this.currentSearch = query;
        refreshContent();
    }

    public void refreshAll() {
        if (view == null) return;
        view.renderDirectoryTree(documentService.getSemuaFakultas());
        refreshContent();
    }

    public void refreshContent() {
        if (view == null) return;
        List<SourceDokumen> sources = documentService.getSourceFiles(activeLevel, activeTargetId, currentSearch);
        List<SummaryDokumen> summaries = documentService.getSummaryFiles(activeLevel, activeTargetId, currentSearch);
        List<SourceDokumen> topSources = documentService.getSourceLeaderboard(activeLevel, activeTargetId);
        List<SummaryDokumen> topSummaries = documentService.getSummaryLeaderboard(activeLevel, activeTargetId);

        view.updateBreadcrumb(activeLabel);
        view.renderSourceList(sources);
        view.renderSummaryList(summaries);
        view.renderLeaderboards(topSources, topSummaries, activeLabel);
    }

    public void handleQuickStar(String docId) {
        try {
            Dokumen updated = documentService.beriStar(docId);
            refreshContent();
            view.showInfoToast("Berhasil memberi ★ Star untuk "" + updated.getJudul() + ""!");
        } catch (StorageException | FileReadException ex) {
            view.showErrorDialog(ex.getMessage());
        }
    }

    public void handleOpenReader(String docId) {
        try {
            Dokumen doc = documentService.getDokumenById(docId);
            ReaderController readerController = new ReaderController(documentService, readerFactory, this);
            DocumentReaderFrame readerFrame = new DocumentReaderFrame(readerController, doc);
            readerFrame.setVisible(true);
        } catch (FileReadException ex) {
            view.showErrorDialog(ex.getMessage());
        }
    }

    public void handleOpenUpload() {
        UploadController uploadController = new UploadController(authService, documentService, this);
        UploadFrame uploadFrame = new UploadFrame(view, uploadController);
        uploadFrame.setVisible(true);
    }

    public void handleLogout() {
        authService.logout();
        view.dispose();
        LoginController loginController = new LoginController(authService, documentService, readerFactory);
        LoginFrame loginFrame = new LoginFrame(loginController);
        loginFrame.setVisible(true);
    }
}
