package controller;

import exception.DocumentNotFoundException;
import model.Dokumen;
import model.MataKuliah;
import model.SourceDokumen;
import model.SummaryDokumen;
import model.User;
import service.KuliahRepoService;
import view.DashboardFrame;
import view.DocumentReaderFrame;
import view.LoginFrame;
import view.UploadFrame;

import javax.swing.JOptionPane;
import java.util.List;

public class DashboardController {
    private final KuliahRepoService service;

    public DashboardController(KuliahRepoService service) {
        this.service = service;
    }

    public User getCurrentUser() {
        return service.getCurrentUser();
    }

    public List<MataKuliah> getAllMataKuliah() {
        return service.getAllMataKuliah();
    }

    public List<SourceDokumen> getSourceDocuments(String kodeMatkul, String topik, String keyword) {
        return service.getSourceDocuments(kodeMatkul, topik, keyword);
    }

    public List<SummaryDokumen> getSummaryDocuments(String kodeMatkul, String topik, String keyword) {
        return service.getSummaryDocuments(kodeMatkul, topik, keyword);
    }

    public List<SourceDokumen> getTopSourceLeaderboard(String kodeMatkul, String topik) {
        return service.getTopSourceLeaderboard(kodeMatkul, topik, 5);
    }

    public List<SummaryDokumen> getTopSummaryLeaderboard(String kodeMatkul, String topik) {
        return service.getTopSummaryLeaderboard(kodeMatkul, topik, 5);
    }

    public void openDocument(String docId, DashboardFrame parentFrame) {
        try {
            Dokumen doc = service.getDokumenById(docId);
            ReaderController readerController = new ReaderController(service);
            DocumentReaderFrame readerFrame = new DocumentReaderFrame(
                    doc,
                    readerController,
                    parentFrame::refreshContent
            );
            readerFrame.setVisible(true);
        } catch (DocumentNotFoundException ex) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    ex.getMessage(),
                    "Dokumen Tidak Ditemukan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void openUploadDialog(DashboardFrame parentFrame) {
        UploadController uploadController = new UploadController(service);
        UploadFrame uploadFrame = new UploadFrame(
                parentFrame,
                uploadController,
                parentFrame::refreshAll
        );
        uploadFrame.setVisible(true);
    }

    public void handleLogout(DashboardFrame dashboardFrame) {
        service.logout();
        dashboardFrame.dispose();
        LoginController loginController = new LoginController(service);
        LoginFrame loginFrame = new LoginFrame(loginController);
        loginFrame.setVisible(true);
    }
}
