package reader;

import exception.FileReadException;
import model.FileAsset;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JScrollPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.rtf.RTFEditorKit;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class RichTextDocumentReader implements DocumentReader {

    @Override
    public boolean supports(String ext) {
        return "html".equalsIgnoreCase(ext)
                || "htm".equalsIgnoreCase(ext)
                || "rtf".equalsIgnoreCase(ext);
    }

    @Override
    public JComponent render(FileAsset asset) throws FileReadException {
        Path filePath = asset.getFilePath();
        if (!Files.exists(filePath)) {
            throw new FileReadException("File dokumen tidak ditemukan: " + asset.getRelativeFilePath());
        }

        JEditorPane editorPane = new JEditorPane();
        editorPane.setEditable(false);
        editorPane.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        try {
            if ("rtf".equalsIgnoreCase(asset.getExtension())) {
                RTFEditorKit rtfKit = new RTFEditorKit();
                editorPane.setEditorKit(rtfKit);
                try (InputStream in = Files.newInputStream(filePath)) {
                    rtfKit.read(in, editorPane.getDocument(), 0);
                }
            } else {
                editorPane.setContentType("text/html; charset=UTF-8");
                String htmlContent = Files.readString(filePath, StandardCharsets.UTF_8);
                editorPane.setText(htmlContent);
            }
        } catch (IOException | BadLocationException e) {
            throw new FileReadException("Gagal membaca file " + asset.getExtension().toUpperCase() + ": " + e.getMessage(), e);
        }

        editorPane.setCaretPosition(0);
        JScrollPane scrollPane = new JScrollPane(editorPane);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }
}
