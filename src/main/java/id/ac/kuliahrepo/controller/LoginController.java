package id.ac.kuliahrepo.controller;

import id.ac.kuliahrepo.exception.ValidationException;
import id.ac.kuliahrepo.model.User;
import id.ac.kuliahrepo.reader.NativeDocumentReaderFactory;
import id.ac.kuliahrepo.service.AuthService;
import id.ac.kuliahrepo.service.DocumentService;
import id.ac.kuliahrepo.view.DashboardFrame;
import id.ac.kuliahrepo.view.LoginFrame;

public class LoginController {
    private final AuthService authService;
    private final DocumentService documentService;
    private final NativeDocumentReaderFactory readerFactory;

    public LoginController(AuthService authService, DocumentService documentService,
                           NativeDocumentReaderFactory readerFactory) {
        this.authService = authService;
        this.documentService = documentService;
        this.readerFactory = readerFactory;
    }

    public void handleLogin(LoginFrame loginFrame, String nama, String nomor, String role) {
        try {
            User user = authService.login(nama, nomor, role);
            loginFrame.dispose();

            DashboardController dashController = new DashboardController(authService, documentService, readerFactory);
            DashboardFrame dashboardFrame = new DashboardFrame(dashController);
            dashController.setView(dashboardFrame);
            dashboardFrame.setVisible(true);
            dashboardFrame.showInfoToast("Selamat datang, " + user.getNama() + " (" + user.getRole() + ")!");
        } catch (ValidationException ex) {
            loginFrame.showErrorMessage(ex.getMessage());
        }
    }
}
