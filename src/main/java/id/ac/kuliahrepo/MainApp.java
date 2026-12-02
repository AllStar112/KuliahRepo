package id.ac.kuliahrepo;

import com.formdev.flatlaf.FlatLightLaf;
import id.ac.kuliahrepo.controller.LoginController;
import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.reader.NativeDocumentReaderFactory;
import id.ac.kuliahrepo.repository.FileStorageManager;
import id.ac.kuliahrepo.repository.IDocumentRepository;
import id.ac.kuliahrepo.repository.SerializedDocumentRepository;
import id.ac.kuliahrepo.service.AuthService;
import id.ac.kuliahrepo.service.DataSeeder;
import id.ac.kuliahrepo.service.DocumentService;
import id.ac.kuliahrepo.view.LoginFrame;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        // 1. Aktifkan tema modern FlatLaf
        FlatLightLaf.setup();

        // 2. Dependency Injection (Composition Root)
        IDocumentRepository repository = new SerializedDocumentRepository();
        FileStorageManager storageManager = new FileStorageManager();
        NativeDocumentReaderFactory readerFactory = new NativeDocumentReaderFactory();
        AuthService authService = new AuthService();
        DocumentService documentService = new DocumentService(repository, storageManager);

        // 3. Muat data dari storage/data/repository.dat atau buat data demo otomatis
        try {
            DataSeeder.seedIfEmpty(repository);
        } catch (StorageException ex) {
            JOptionPane.showMessageDialog(null,
                    "Gagal menginisialisasi penyimpanan lokal:\n" + ex.getMessage(),
                    "Storage Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4. Jalankan GUI pada Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            LoginController loginController = new LoginController(authService, documentService, readerFactory);
            LoginFrame loginFrame = new LoginFrame(loginController);
            loginFrame.setVisible(true);
        });
    }
}
