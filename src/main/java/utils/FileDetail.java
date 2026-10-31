package utils;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class FileDetail {
    private String nameFile;
    private String extension;
    private byte[] bytes;

    public FileDetail() {
    }

    public FileDetail(String nameFile, String extension, byte[] bytes) {
        this.nameFile = nameFile;
        this.extension = extension;
        this.bytes = bytes;
    }

    public static FileDetail fromPart(Part part) throws IOException {
        if (part == null || part.getSubmittedFileName() == null
                || part.getSubmittedFileName().isBlank() || part.getSize() == 0) {
            return null;
        }

        String submittedName = Path.of(part.getSubmittedFileName()).getFileName().toString();
        int extensionSeparator = submittedName.lastIndexOf('.');
        String extension = extensionSeparator > 0
                ? submittedName.substring(extensionSeparator + 1)
                : "";

        try (InputStream input = part.getInputStream()) {
            return new FileDetail(submittedName, extension, input.readAllBytes());
        }
    }

    public Path save(Path directory) throws IOException {
        Objects.requireNonNull(directory, "Le dossier de destination est obligatoire");
        if (bytes == null || bytes.length == 0 || nameFile == null || nameFile.isBlank()) {
            throw new IllegalStateException("Le fichier à sauvegarder est vide");
        }

        Files.createDirectories(directory);
        Path destination = directory.resolve(Path.of(nameFile).getFileName().toString());
        Files.write(destination, bytes);
        return destination;
    }

    public String getNameFile() {
        return nameFile;
    }

    public void setNameFile(String nameFile) {
        this.nameFile = nameFile;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public byte[] getBytes() {
        return bytes;
    }

    public void setBytes(byte[] bytes) {
        this.bytes = bytes;
    }
}
