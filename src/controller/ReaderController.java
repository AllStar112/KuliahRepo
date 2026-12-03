package controller;

import exception.DocumentNotFoundException;
import exception.FileReadException;
import exception.InvalidFileFormatException;
import exception.UnauthorizedActionException;
import model.Dokumen;
import model.User;
import service.KuliahRepoService;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.io.File;

public class ReaderController {
    private final KuliahRepoService service;

    public ReaderController(KuliahRepoService service) {
        this.service = service;
    }

    public User getCurrentUser() {
        return service.getCurrentUser();
    }

    public JComponent loadRenderedComponent(Dokumen dokumen)
            throws FileReadException, InvalidFileFormatException {
        return service.renderDokumen(dokumen);
    }

    public boolean handleToggleStar(String docId, JFrame parentFrame, Runnable onUpdated) {
        try {
            boolean starred = service.toggleStar(docId);
            if (onUpdated != null) {
                onUpdated.run();
            }
            return starred;
        } catch (DocumentNotFoundException | FileReadException | UnauthorizedActionException ex) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    ex.getMessage(),
                    "Gagal Memperbarui Star",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    public void handleDownload(Dokumen dokumen, File destinationFile, JFrame parentFrame) {
        try {
            service.downloadDokumen(dokumen, destinationFile);
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "File berhasil disimpan ke:\n" + destinationFile.getAbsolutePath(),
                    "Download Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (FileReadException ex) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    ex.getMessage(),
                    "Download Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
