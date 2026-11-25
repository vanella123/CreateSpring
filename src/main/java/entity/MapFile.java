package entity;
import java.util.*;
import jakarta.servlet.http.Part;
import utils.FileDetail;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
public class MapFile {
    private String filename ; 
    
    private byte[] bytes ;  
    private String extension; 
    public MapFile(String fileName , String extension ,byte[] bytes){
        this.filename = fileName ; 
        this.bytes = bytes ; 
        this.extension = extension ; 
    }

    public String filename(){
        return filename; 
    }
    public void setFilename(String fileName){
        this.filename = fileName ; 
    }

    public MapFile ReadFile(Part part) throws IOException {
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
            return new MapFile(submittedName, extension, input.readAllBytes());
        }
    } 

    public void saveFile(Path directory) throws IOException{
        Objects.requireNonNull(directory, "Le dossier de destination est obligatoire");
        if (bytes == null || bytes.length == 0 || filename == null || filename.isBlank()) {
            throw new IllegalStateException("Le fichier à sauvegarder est vide");
        }
        Files.createDirectories(directory);
        Path destination = directory.resolve(Path.of(filename).getFileName().toString());
        Files.write(destination, bytes);
       // return destination;
    }
}

