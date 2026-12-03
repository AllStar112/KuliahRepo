import com.formdev.flatlaf.FlatLightLaf;
import controller.LoginController;
import exception.FileReadException;
import reader.DocxDocumentReader;
import reader.PdfDocumentReader;
import reader.PlainTextDocumentReader;
import reader.RichTextDocumentReader;
import repository.IDocumentRepository;
import repository.SerializedDocumentRepository;
import service.IFileStorageService;
import service.KuliahRepoService;
import service.LocalFileStorageService;
import service.NativeDocumentReaderService;
import service.SeedDataInitializer;
import service.SessionManager;
import service.ValidationService;
import view.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.Arrays;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setupLookAndFeel();
            try {
                ValidationService validationService = new ValidationService();
                SessionManager sessionManager = new SessionManager();
                IDocumentRepository repository = new SerializedDocumentRepository();
                IFileStorageService storageService = new LocalFileStorageService(validationService);
                NativeDocumentReaderService readerService = new NativeDocumentReaderService(
                        Arrays.asList(
                                new PdfDocumentReader(),
                                new DocxDocumentReader(),
                                new RichTextDocumentReader(),
                                new PlainTextDocumentReader()
                        )
                );

                SeedDataInitializer seeder = new SeedDataInitializer(repository);
                seeder.initializeIfEmpty();

                KuliahRepoService kuliahRepoService = new KuliahRepoService(
                        repository,
                        storageService,
                        validationService,
                        sessionManager,
                        readerService
                );

                LoginController loginController = new LoginController(kuliahRepoService);
                LoginFrame loginFrame = new LoginFrame(loginController);
                loginFrame.setVisible(true);
            } catch (FileReadException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal menginisialisasi aplikasi KuliahRepo:\n" + ex.getMessage(),
                        "Error Inisialisasi",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private static void setupLookAndFeel() {
        try {
            FlatLightLaf.setup();
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan default Swing Look & Feel
            }
        }
    }
}
