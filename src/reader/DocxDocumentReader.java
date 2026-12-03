package reader;

import exception.FileReadException;
import model.FileAsset;
import org.apache.poi.xwpf.usermodel.BodyElementType;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class DocxDocumentReader implements DocumentReader {

    @Override
    public boolean supports(String ext) {
        return "docx".equalsIgnoreCase(ext);
    }

    @Override
    public JComponent render(FileAsset asset) throws FileReadException {
        Path filePath = asset.getFilePath();
        if (!Files.exists(filePath)) {
            throw new FileReadException("File DOCX tidak ditemukan: " + asset.getRelativeFilePath());
        }

        JTextPane textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        StyledDocument styledDoc = textPane.getStyledDocument();

        try (InputStream in = Files.newInputStream(filePath);
             XWPFDocument docx = new XWPFDocument(in)) {

            for (IBodyElement element : docx.getBodyElements()) {
                if (element.getElementType() == BodyElementType.PARAGRAPH) {
                    appendParagraph(styledDoc, (XWPFParagraph) element);
                } else if (element.getElementType() == BodyElementType.TABLE) {
                    appendTable(styledDoc, (XWPFTable) element);
                }
            }
        } catch (IOException | BadLocationException e) {
            throw new FileReadException("Gagal membaca file DOCX: " + e.getMessage(), e);
        }

        textPane.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private void appendParagraph(StyledDocument styledDoc, XWPFParagraph paragraph) throws BadLocationException {
        List<XWPFRun> runs = paragraph.getRuns();
        if (runs == null || runs.isEmpty()) {
            String text = paragraph.getText();
            if (text != null && !text.isEmpty()) {
                SimpleAttributeSet attr = createAttr(false, false, 14, Color.DARK_GRAY);
                styledDoc.insertString(styledDoc.getLength(), text + "\n", attr);
            } else {
                styledDoc.insertString(styledDoc.getLength(), "\n", null);
            }
            return;
        }

        for (XWPFRun run : runs) {
            String text = run.text();
            if (text != null && !text.isEmpty()) {
                int fontSize = run.getFontSizeAsDouble() != null
                        ? Math.max(12, run.getFontSizeAsDouble().intValue())
                        : 14;
                SimpleAttributeSet attr = createAttr(run.isBold(), run.isItalic(), fontSize, Color.BLACK);
                styledDoc.insertString(styledDoc.getLength(), text, attr);
            }
        }
        styledDoc.insertString(styledDoc.getLength(), "\n", null);
    }

    private void appendTable(StyledDocument styledDoc, XWPFTable table) throws BadLocationException {
        SimpleAttributeSet tableAttr = createAttr(false, false, 13, new Color(35, 50, 75));
        StyleConstants.setFontFamily(tableAttr, "Monospaced");
        styledDoc.insertString(styledDoc.getLength(), "\n", tableAttr);

        for (XWPFTableRow row : table.getRows()) {
            StringBuilder rowText = new StringBuilder("| ");
            for (XWPFTableCell cell : row.getTableCells()) {
                String cellVal = cell.getText() == null ? "" : cell.getText().replace("\n", " ").trim();
                rowText.append(cellVal).append(" | ");
            }
            rowText.append("\n");
            styledDoc.insertString(styledDoc.getLength(), rowText.toString(), tableAttr);
        }
        styledDoc.insertString(styledDoc.getLength(), "\n", tableAttr);
    }

    private SimpleAttributeSet createAttr(boolean bold, boolean italic, int size, Color color) {
        SimpleAttributeSet attr = new SimpleAttributeSet();
        StyleConstants.setBold(attr, bold);
        StyleConstants.setItalic(attr, italic);
        StyleConstants.setFontSize(attr, size);
        StyleConstants.setFontFamily(attr, "SansSerif");
        StyleConstants.setForeground(attr, color);
        return attr;
    }
}
