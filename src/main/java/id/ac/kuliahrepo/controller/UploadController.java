package id.ac.kuliahrepo.controller;

import id.ac.kuliahrepo.exception.*;
import id.ac.kuliahrepo.model.*;
import id.ac.kuliahrepo.service.AuthService;
import id.ac.kuliahrepo.service.DocumentService;

import java.io.File;
import java.util.List;

public class UploadController {
    private final AuthService authService;
    private final DocumentService documentService;
    private final DashboardController dashboardController;

    public UploadController(AuthService authService, DocumentService documentService,
                            DashboardController dashboardController) {
        this.authService = authService;
        this.documentService = documentService;
        this.dashboardController = dashboardController;
    }

    public User getCurrentUser() {
        return authService.getCurrentUser();
    }

    public List<Fakultas> getSemuaFakultas() {
        return documentService.getSemuaFakultas();
    }

    public Dokumen handleSubmitUpload(String kodeMatkul, String judul, int pertemuanKe, File selectedFile)
            throws UnauthorizedActionException, ValidationException, InvalidFileFormatException, StorageException {
        User currentUser = authService.getCurrentUser();
        Dokumen savedDoc;
        if (currentUser.getAllowedUploadType() == DocumentType.SOURCE) {
            savedDoc = documentService.uploadSourceFile(currentUser, kodeMatkul, judul, pertemuanKe, selectedFile);
        } else {
            savedDoc = documentService.uploadSummaryFile(currentUser, kodeMatkul, judul, selectedFile);
        }
        dashboardController.refreshAll();
        return savedDoc;
    }
}
