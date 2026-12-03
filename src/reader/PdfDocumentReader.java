package reader;

import exception.FileReadException;
import model.FileAsset;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PdfDocumentReader implements DocumentReader {

    @Override
    public boolean supports(String ext) {
        return "pdf".equalsIgnoreCase(ext);
    }

    @Override
    public JComponent render(FileAsset asset) throws FileReadException {
        File pdfFile = asset.getFilePath().toFile();
        if (!pdfFile.exists()) {
            throw new FileReadException("File PDF tidak ditemukan: " + asset.getRelativeFilePath());
        }

        int totalPages;
        BufferedImage firstPageImage;
        try (PDDocument document = PDDocument.load(pdfFile)) {
            totalPages = document.getNumberOfPages();
            if (totalPages == 0) {
                throw new FileReadException("File PDF tidak memiliki halaman.");
            }
            PDFRenderer renderer = new PDFRenderer(document);
            firstPageImage = renderer.renderImageWithDPI(0, 125f);
        } catch (IOException e) {
            throw new FileReadException("Gagal merender file PDF: " + e.getMessage(), e);
        }

        return new PdfViewerPanel(pdfFile, totalPages, firstPageImage);
    }

    private static class PdfViewerPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        private final File pdfFile;
        private final int totalPages;
        private int currentPage = 0;
        private float currentDpi = 125f;

        private final JLabel imageLabel;
        private final JLabel pageInfoLabel;
        private final JButton prevButton;
        private final JButton nextButton;

        PdfViewerPanel(File pdfFile, int totalPages, BufferedImage firstPageImage) {
            super(new BorderLayout(8, 8));
            this.pdfFile = pdfFile;
            this.totalPages = totalPages;

            JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
            prevButton = new JButton("< Prev");
            nextButton = new JButton("Next >");
            JButton zoomOutBtn = new JButton("Zoom -");
            JButton zoomInBtn = new JButton("Zoom +");
            pageInfoLabel = new JLabel();

            navPanel.add(prevButton);
            navPanel.add(pageInfoLabel);
            navPanel.add(nextButton);
            navPanel.add(zoomOutBtn);
            navPanel.add(zoomInBtn);

            imageLabel = new JLabel(new ImageIcon(firstPageImage));
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imageLabel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            JPanel imageContainer = new JPanel(new BorderLayout());
            imageContainer.setBackground(new Color(235, 238, 242));
            imageContainer.add(imageLabel, BorderLayout.CENTER);

            JScrollPane scrollPane = new JScrollPane(imageContainer);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);

            add(navPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);

            prevButton.addActionListener(e -> changePage(currentPage - 1));
            nextButton.addActionListener(e -> changePage(currentPage + 1));
            zoomOutBtn.addActionListener(e -> changeZoom(Math.max(75f, currentDpi - 25f)));
            zoomInBtn.addActionListener(e -> changeZoom(Math.min(225f, currentDpi + 25f)));

            updateNavState();
        }

        private void changePage(int targetPage) {
            if (targetPage < 0 || targetPage >= totalPages) {
                return;
            }
            currentPage = targetPage;
            renderCurrentPage();
        }

        private void changeZoom(float targetDpi) {
            currentDpi = targetDpi;
            renderCurrentPage();
        }

        private void renderCurrentPage() {
            try (PDDocument document = PDDocument.load(pdfFile)) {
                PDFRenderer renderer = new PDFRenderer(document);
                BufferedImage img = renderer.renderImageWithDPI(currentPage, currentDpi);
                imageLabel.setIcon(new ImageIcon(img));
                updateNavState();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal memuat halaman PDF: " + ex.getMessage(),
                        "Error Render PDF",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }

        private void updateNavState() {
            pageInfoLabel.setText("Halaman " + (currentPage + 1) + " / " + totalPages);
            prevButton.setEnabled(currentPage > 0);
            nextButton.setEnabled(currentPage < totalPages - 1);
        }
    }
}
