package service;

import exception.FileReadException;
import exception.InvalidFileFormatException;
import model.FileAsset;

import java.io.File;

public interface IFileStorageService {
    FileAsset storeFile(File sourceFile, String subFolder, String kodeMatkul)
            throws FileReadException, InvalidFileFormatException;
    void exportFile(FileAsset asset, File destinationFile) throws FileReadException;
}
