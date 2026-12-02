package id.ac.kuliahrepo.reader;

import id.ac.kuliahrepo.exception.FileReadException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TxtNativeReader implements INativeDocumentReader {

    @Override
    public JComponent renderDocument(Path filePath) throws FileReadException {
        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            JTextArea textArea = new JTextArea(content);
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
            textArea.setForeground(new Color(30, 41, 59));
            textArea.setBackground(Color.WHITE);
            textArea.setBorder(new EmptyBorder(20, 24, 20, 24));
            textArea.setCaretPosition(0);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setBorder(null);
            return scrollPane;
        } catch (IOException e) {
            throw new FileReadException("Gagal membaca file TXT asli: " + e.getMessage(), e);
        }
    }
}
