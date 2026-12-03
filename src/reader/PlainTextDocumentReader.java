package reader;

import exception.FileReadException;
import model.FileAsset;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Font;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class PlainTextDocumentReader implements DocumentReader {

    @Override
    public boolean supports(String ext) {
        return "txt".equalsIgnoreCase(ext);
    }

    @Override
    public JComponent render(FileAsset asset) throws FileReadException {
        Path filePath = asset.getFilePath();
        if (!Files.exists(filePath)) {
            throw new FileReadException("File teks tidak ditemukan: " + asset.getRelativeFilePath());
        }

        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            JTextArea textArea = new JTextArea(content);
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            textArea.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            textArea.setCaretPosition(0);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            return scrollPane;
        } catch (IOException e) {
            throw new FileReadException("Gagal membaca file TXT: " + e.getMessage(), e);
        }
    }
}
