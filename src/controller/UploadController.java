package controller;

import exception.FileReadException;
import exception.InvalidFileFormatException;
import exception.InvalidInputException;
import exception.UnauthorizedActionException;
import model.JenisDokumen;
import model.MataKuliah;
import model.Topik;
import service.KuliahRepoService;
import view.UploadFrame;

import javax.swing.JOptionPane;
import java.io.File;
import java.util.Collections;
import java.util.List;

public class UploadController {
    private final KuliahRepoService service;

    public UploadController(KuliahRepoService service) {
        this.service = service;
    }

    public List<MataKuliah> getAllMataKuliah() {
        return service.getAllMataKuliah();
    }

    public List<Topik> getTopikByMataKuliah(String kodeMatkul) {
        MataKuliah mk = service.getMataKuliahByKode(kodeMatkul);
        if (mk == null) {
            return Collections.emptyList();
        }
        return mk.getDaftarTopik();
    }

    public JenisDokumen getAllowedUploadJenis() {
        return service.getCurrentUser().getUploadJenis();
    }

    public void handleUpload(String kodeMatkul, String namaTopik, String judul,
                             File selectedFile, UploadFrame frame, Runnable onSuccess) {
        try {
            JenisDokumen jenis = getAllowedUploadJenis();
            service.uploadDokumen(kodeMatkul, namaTopik, judul, jenis, selectedFile);
            JOptionPane.showMessageDialog(
                    frame,
                    "Dokumen berhasil diunggah ke repositori (" + jenis.getLabel() + ").",
                    "Upload Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (onSuccess != null) {
                onSuccess.run();
            }
            frame.dispose();
        } catch (InvalidInputException | UnauthorizedActionException
                 | InvalidFileFormatException | FileReadException ex) {
            JOptionPane.showMessageDialog(
                    frame,
                    ex.getMessage(),
                    "Upload Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
