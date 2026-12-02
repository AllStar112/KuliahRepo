package id.ac.kuliahrepo.reader;

import id.ac.kuliahrepo.exception.FileReadException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.BadLocationException;
import javax.swing.text.rtf.RTFEditorKit;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class RtfNativeReader implements INativeDocumentReader {

    @Override
    public JComponent renderDocument(Path filePath) throws FileReadException {
        try (InputStream is = Files.newInputStream(filePath)) {
            JEditorPane editorPane = new JEditorPane();
            RTFEditorKit rtfKit = new RTFEditorKit();
            editorPane.setEditorKit(rtfKit);
            editorPane.setEditable(false);
            editorPane.setBackground(Color.WHITE);
            editorPane.setBorder(new EmptyBorder(20, 24, 20, 24));

            rtfKit.read(is, editorPane.getDocument(), 0);
            editorPane.setCaretPosition(0);

            JScrollPane scrollPane = new JScrollPane(editorPane);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setBorder(null);
            return scrollPane;
        } catch (IOException | BadLocationException e) {
            throw new FileReadException("Gagal membaca file RTF asli: " + e.getMessage(), e);
        }
    }
}
