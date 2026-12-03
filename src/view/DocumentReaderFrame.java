package view;

import controller.ReaderController;
import exception.FileReadException;
import exception.InvalidFileFormatException;
import model.Dokumen;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;

public class DocumentReaderFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String STAR_CHAR = "\u2605";

    private final Dokumen dokumen;
    private final ReaderController controller;
    private final JButton starButton;

    public DocumentReaderFrame(Dokumen dokumen, ReaderController controller, Runnable onStarUpdated) {
        super("Reader - " + dokumen.getJudul());
        this.dokumen = dokumen;
        this.controller = controller;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 660);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 6));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 4, 8, 4)
        ));

        JLabel metadataLabel = new JLabel(dokumen.formatTampilan());
        metadataLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        starButton = new JButton();
        JButton downloadButton = new JButton("Download File Asli");
        actionPanel.add(starButton);
        actionPanel.add(downloadButton);

        headerPanel.add(metadataLabel, BorderLayout.CENTER);
        headerPanel.add(actionPanel, BorderLayout.EAST);
        root.add(headerPanel, BorderLayout.NORTH);

        JComponent viewerComponent;
        try {
            viewerComponent = controller.loadRenderedComponent(dokumen);
        } catch (FileReadException | InvalidFileFormatException ex) {
            viewerComponent = new JLabel("Tidak dapat menampilkan file: " + ex.getMessage(), SwingConstants.CENTER);
        }
        root.add(viewerComponent, BorderLayout.CENTER);

        setContentPane(root);
        updateStarButtonLabel();

        starButton.addActionListener(e -> {
            controller.handleToggleStar(dokumen.getDocId(), this, onStarUpdated);
            updateStarButtonLabel();
        });

        downloadButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Simpan File Asli");
            chooser.setSelectedFile(new File(dokumen.getFileAsset().getOriginalFileName()));
            int result = chooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                controller.handleDownload(dokumen, chooser.getSelectedFile(), this);
            }
        });
    }

    private void updateStarButtonLabel() {
        User user = controller.getCurrentUser();
        boolean starred = user != null && dokumen.sudahDiStarOleh(user.getId());
        String status = starred ? "Starred" : "Star";
        starButton.setText(STAR_CHAR + " " + status + " (" + dokumen.getSkorPopularitas() + ")");
    }
}
