package id.ac.kuliahrepo.view;

import id.ac.kuliahrepo.controller.ReaderController;
import id.ac.kuliahrepo.exception.FileReadException;
import id.ac.kuliahrepo.exception.InvalidFileFormatException;
import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.model.DocumentType;
import id.ac.kuliahrepo.model.Dokumen;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

/**
 * Layar 3: Pembaca Dokumen Asli (Native File Viewer) tanpa konversi Markdown (.md)
 * serta tombol Download File Asli dan pemberian Star.
 */
public class DocumentReaderFrame extends JFrame {
    private final ReaderController controller;
    private final Dokumen dokumen;
    private JButton btnStar;

    public DocumentReaderFrame(ReaderController controller, Dokumen dokumen) {
        this.controller = controller;
        this.dokumen = dokumen;

        setTitle("Reader — " + dokumen.getJudul() + " [" + dokumen.getFileAsset().getExtension() + "]");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 720);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);

        // Header Metadata & Aksi
        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setBackground(Color.WHITE);
        headerWrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_LIGHT));

        JPanel topMeta = new JPanel(new BorderLayout(12, 0));
        topMeta.setBackground(Color.WHITE);
        topMeta.setBorder(new EmptyBorder(14, 18, 12, 18));

        JPanel titleBox = new JPanel(new GridLayout(3, 1, 0, 3));
        titleBox.setBackground(Color.WHITE);

        boolean isSource = dokumen.getJenis() == DocumentType.SOURCE;
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badgeRow.setBackground(Color.WHITE);
        badgeRow.add(UITheme.createBadge(
                isSource ? "SOURCE FILE" : "SUMMARY FILE",
                isSource ? UITheme.SOURCE_LIGHT : UITheme.PRIMARY_LIGHT,
                isSource ? UITheme.SOURCE_GREEN : UITheme.PRIMARY));
        badgeRow.add(UITheme.createBadge(
                "Format Asli: " + dokumen.getFileAsset().getExtension(),
                new Color(241, 245, 249), UITheme.TEXT_DARK));
        badgeRow.add(UITheme.createBadge(
                controller.getHierarchyLabel(dokumen.getKodeMatkul()),
                new Color(248, 250, 252), UITheme.TEXT_MUTED));

        JLabel lblTitle = new JLabel(dokumen.getJudul());
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JLabel lblMeta = new JLabel("Penulis: " + dokumen.getPenulis().getNama() + " (" + dokumen.getPenulis().getRole()
                + ")  •  Diunggah: " + dokumen.getTanggalUploadFormatted()
                + "  •  File: " + dokumen.getFileAsset().getOriginalFileName());
        lblMeta.setFont(UITheme.FONT_SMALL);
        lblMeta.setForeground(UITheme.TEXT_MUTED);

        titleBox.add(badgeRow);
        titleBox.add(lblTitle);
        titleBox.add(lblMeta);

        // Tombol Star & Download Asli
        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnBox.setBackground(Color.WHITE);

        btnStar = new JButton("★ Beri Star (" + dokumen.getSkorPopularitas() + ")");
        btnStar.setBackground(UITheme.AMBER_LIGHT);
        btnStar.setForeground(UITheme.AMBER);
        btnStar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnStar.addActionListener(e -> onGiveStar());

        JButton btnDownload = UITheme.createPrimaryButton(
                "Download File Asli (" + dokumen.getFileAsset().getExtension() + ")",
                UITheme.PRIMARY);
        btnDownload.addActionListener(e -> onDownloadOriginal());

        btnBox.add(btnStar);
        btnBox.add(btnDownload);

        topMeta.add(titleBox, BorderLayout.CENTER);
        topMeta.add(btnBox, BorderLayout.EAST);

        // Bar Output Polimorfik formatTampilan()
        JLabel lblPoly = new JLabel("  " + dokumen.formatTampilan());
        lblPoly.setOpaque(true);
        lblPoly.setBackground(isSource ? UITheme.SOURCE_LIGHT : UITheme.PRIMARY_LIGHT);
        lblPoly.setForeground(isSource ? new Color(6, 78, 59) : new Color(49, 46, 129));
        lblPoly.setFont(new Font("Monospaced", Font.BOLD, 11));
        lblPoly.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_LIGHT),
                new EmptyBorder(6, 14, 6, 14)));

        headerWrapper.add(topMeta, BorderLayout.CENTER);
        headerWrapper.add(lblPoly, BorderLayout.SOUTH);
        root.add(headerWrapper, BorderLayout.NORTH);

        // Native Viewer Content Panel
        try {
            JComponent viewerComponent = controller.buildNativeViewer(dokumen);
            root.add(viewerComponent, BorderLayout.CENTER);
        } catch (FileReadException | InvalidFileFormatException ex) {
            JLabel errLabel = new JLabel("Gagal memuat file asli: " + ex.getMessage(), SwingConstants.CENTER);
            errLabel.setForeground(UITheme.DANGER);
            errLabel.setFont(UITheme.FONT_SUBTITLE);
            root.add(errLabel, BorderLayout.CENTER);
        }

        setContentPane(root);
    }

    private void onGiveStar() {
        try {
            int newCount = controller.handleGiveStar(dokumen.getDocId());
            btnStar.setText("★ Beri Star (" + newCount + ")");
        } catch (StorageException | FileReadException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDownloadOriginal() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan File Asli");
        chooser.setSelectedFile(new File(dokumen.getFileAsset().getOriginalFileName()));
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                controller.handleDownloadOriginal(dokumen, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this,
                        "File asli berhasil disimpan ke:\n" + chooser.getSelectedFile().getAbsolutePath(),
                        "Download Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (StorageException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Download Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
