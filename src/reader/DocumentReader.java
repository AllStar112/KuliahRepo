package reader;

import exception.FileReadException;
import model.FileAsset;

import javax.swing.JComponent;

public interface DocumentReader {
    boolean supports(String ext);
    JComponent render(FileAsset asset) throws FileReadException;
}
