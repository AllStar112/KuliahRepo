package id.ac.kuliahrepo.reader;

import id.ac.kuliahrepo.exception.FileReadException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class HtmlNativeReader implements INativeDocumentReader {

    @Override
    public JComponent renderDocument(Path filePath) throws FileReadException {
        try {
            String html = Files.readString(filePath, StandardCharsets.UTF_8);
            JEditorPane editorPane = new JEditorPane("text/html", html);
            editorPane.setEditable(false);
            editorPane.setBackground(Color.WHITE);
            editorPane.setBorder(new EmptyBorder(20, 24, 20, 24));
            editorPane.setCaretPosition(0);

            JScrollPane scrollPane = new JScrollPane(editorPane);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setBorder(null);
            return scrollPane;
        } catch (IOException e) {
            throw new FileReadException("Gagal membaca file HTML asli: " + e.getMessage(), e);
        }
    }
}
