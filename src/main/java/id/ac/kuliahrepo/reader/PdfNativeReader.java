package id.ac.kuliahrepo.reader;

import id.ac.kuliahrepo.exception.FileReadException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Merender halaman PDF asli menggunakan Apache PDFBox lengkap dengan kontrol navigasi halaman & zoom.
 */
public class PdfNativeReader implements INativeDocumentReader {

    @Override
    public JComponent renderDocument(Path filePath) throws FileReadException {
        try (PDDocument document = PDDocument.load(filePath.toFile())) {
            int totalPages = document.getNumberOfPages();
            if (totalPages == 0) {
                throw new FileReadException("File PDF tidak memiliki halaman.");
            }

            PDFRenderer renderer = new PDFRenderer(document);
            List<BufferedImage> renderedPages = new ArrayList<>();
            for (int i = 0; i < totalPages; i++) {
                renderedPages.add(renderer.renderImageWithDPI(i, 125f));
            }

            return buildPdfViewerPanel(renderedPages);
        } catch (IOException e) {
            throw new FileReadException("Gagal membaca file PDF asli: " + e.getMessage(), e);
        }
    }

    private JPanel buildPdfViewerPanel(List<BufferedImage> pages) {
        JPanel container = new JPanel(new BorderLayout(0, 8));
        container.setBackground(new Color(226, 232, 240));

        final int[] currentPage = {0};
        final double[] zoomScale = {1.0};

        JLabel pageImageLabel = new JLabel("", SwingConstants.CENTER);
        pageImageLabel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel pageInfoLabel = new JLabel();
        pageInfoLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        Runnable updateView = () -> {
            BufferedImage baseImg = pages.get(currentPage[0]);
            int targetW = (int) Math.max(200, baseImg.getWidth() * zoomScale[0]);
            int targetH = (int) Math.max(200, baseImg.getHeight() * zoomScale[0]);
            Image scaled = baseImg.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
            pageImageLabel.setIcon(new ImageIcon(scaled));
            pageInfoLabel.setText(String.format("Halaman %d / %d  (Zoom: %d%%)",
                    currentPage[0] + 1, pages.size(), (int) (zoomScale[0] * 100)));
        };

        // Toolbar PDF
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        JButton btnPrev = new JButton("◀ Sebelumnya");
        JButton btnNext = new JButton("Berikutnya ▶");
        JButton btnZoomOut = new JButton("− Zoom");
        JButton btnZoomIn = new JButton("+ Zoom");
        JButton btnReset = new JButton("100%");

        btnPrev.addActionListener(e -> {
            if (currentPage[0] > 0) {
                currentPage[0]--;
                updateView.run();
            }
        });
        btnNext.addActionListener(e -> {
            if (currentPage[0] < pages.size() - 1) {
                currentPage[0]++;
                updateView.run();
            }
        });
        btnZoomOut.addActionListener(e -> {
            zoomScale[0] = Math.max(0.5, zoomScale[0] - 0.15);
            updateView.run();
        });
        btnZoomIn.addActionListener(e -> {
            zoomScale[0] = Math.min(2.0, zoomScale[0] + 0.15);
            updateView.run();
        });
        btnReset.addActionListener(e -> {
            zoomScale[0] = 1.0;
            updateView.run();
        });

        toolbar.add(btnPrev);
        toolbar.add(pageInfoLabel);
        toolbar.add(btnNext);
        toolbar.add(Box.createHorizontalStrut(12));
        toolbar.add(btnZoomOut);
        toolbar.add(btnReset);
        toolbar.add(btnZoomIn);

        JScrollPane scrollPane = new JScrollPane(pageImageLabel);
        scrollPane.getViewport().setBackground(new Color(226, 232, 240));
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setBorder(null);

        updateView.run();

        container.add(toolbar, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        return container;
    }
}
