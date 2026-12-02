package id.ac.kuliahrepo.reader;

import id.ac.kuliahrepo.exception.FileReadException;
import org.apache.poi.xwpf.usermodel.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Membaca dan menampilkan struktur file DOCX asli (heading, paragraf bold/italic, tabel) via Apache POI.
 */
public class DocxNativeReader implements INativeDocumentReader {

    @Override
    public JComponent renderDocument(Path filePath) throws FileReadException {
        try (InputStream is = Files.newInputStream(filePath);
             XWPFDocument docx = new XWPFDocument(is)) {

            JTextPane textPane = new JTextPane();
            textPane.setEditable(false);
            textPane.setBackground(Color.WHITE);
            textPane.setBorder(new EmptyBorder(24, 32, 24, 32));

            StyledDocument styledDoc = textPane.getStyledDocument();

            SimpleAttributeSet h1Style = new SimpleAttributeSet();
            StyleConstants.setFontFamily(h1Style, "SansSerif");
            StyleConstants.setFontSize(h1Style, 20);
            StyleConstants.setBold(h1Style, true);
            StyleConstants.setForeground(h1Style, new Color(15, 23, 42));

            SimpleAttributeSet h2Style = new SimpleAttributeSet();
            StyleConstants.setFontFamily(h2Style, "SansSerif");
            StyleConstants.setFontSize(h2Style, 15);
            StyleConstants.setBold(h2Style, true);
            StyleConstants.setForeground(h2Style, new Color(30, 41, 59));

            SimpleAttributeSet bodyStyle = new SimpleAttributeSet();
            StyleConstants.setFontFamily(bodyStyle, "SansSerif");
            StyleConstants.setFontSize(bodyStyle, 13);
            StyleConstants.setForeground(bodyStyle, new Color(51, 65, 85));

            SimpleAttributeSet tableStyle = new SimpleAttributeSet();
            StyleConstants.setFontFamily(tableStyle, "Monospaced");
            StyleConstants.setFontSize(tableStyle, 12);
            StyleConstants.setForeground(tableStyle, new Color(30, 58, 138));

            for (IBodyElement element : docx.getBodyElements()) {
                if (element instanceof XWPFParagraph para) {
                    String styleName = para.getStyle() != null ? para.getStyle().toLowerCase() : "";
                    String text = para.getText();
                    if (text == null || text.isBlank()) {
                        styledDoc.insertString(styledDoc.getLength(), "\n", bodyStyle);
                        continue;
                    }
                    if (styleName.contains("heading1") || styleName.contains("title")) {
                        styledDoc.insertString(styledDoc.getLength(), text + "\n\n", h1Style);
                    } else if (styleName.contains("heading2") || styleName.contains("heading")) {
                        styledDoc.insertString(styledDoc.getLength(), text + "\n\n", h2Style);
                    } else {
                        for (XWPFRun run : para.getRuns()) {
                            String runText = run.text();
                            if (runText != null && !runText.isEmpty()) {
                                SimpleAttributeSet runAttr = new SimpleAttributeSet(bodyStyle);
                                StyleConstants.setBold(runAttr, run.isBold());
                                StyleConstants.setItalic(runAttr, run.isItalic());
                                if (run.getFontSizeAsDouble() != null && run.getFontSizeAsDouble() > 0) {
                                    StyleConstants.setFontSize(runAttr, run.getFontSizeAsDouble().intValue());
                                }
                                styledDoc.insertString(styledDoc.getLength(), runText, runAttr);
                            }
                        }
                        styledDoc.insertString(styledDoc.getLength(), "\n\n", bodyStyle);
                    }
                } else if (element instanceof XWPFTable table) {
                    styledDoc.insertString(styledDoc.getLength(), "--------------------------------------------------\n", tableStyle);
                    for (XWPFTableRow row : table.getRows()) {
                        StringBuilder rowText = new StringBuilder("| ");
                        for (XWPFTableCell cell : row.getTableCells()) {
                            rowText.append(cell.getText().replace("\n", " ")).append(" | ");
                        }
                        styledDoc.insertString(styledDoc.getLength(), rowText + "\n", tableStyle);
                    }
                    styledDoc.insertString(styledDoc.getLength(), "--------------------------------------------------\n\n", tableStyle);
                }
            }

            textPane.setCaretPosition(0);
            JScrollPane scrollPane = new JScrollPane(textPane);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setBorder(null);
            return scrollPane;
        } catch (IOException | BadLocationException e) {
            throw new FileReadException("Gagal membaca file DOCX asli: " + e.getMessage(), e);
        }
    }
}
