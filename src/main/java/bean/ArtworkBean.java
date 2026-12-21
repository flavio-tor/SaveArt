package bean;

import java.time.LocalDateTime;

public class ArtworkBean {

    private String title;
    private String description;
    private String filePath; //percorso del file dell'artwork
    private String authorEmail;
    private String authorArtistName;
    private LocalDateTime uploadDate;
    private String id;

    //costruttore usato dalla view: autore, data e id li completa il converter/controller
    public ArtworkBean(String title, String description, String filePath, String authorEmail) {
        checkNotBlank(title, "Artwork title can't be empty");
        checkNotBlank(filePath, "Artwork file path can't be empty");
        this.title = title;
        this.description = description;
        this.filePath = filePath;
        this.authorEmail = authorEmail;
    }

    //validazione sintattica dell'input: prima che il dato arrivi al controller
    private static void checkNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        checkNotBlank(title, "Artwork title can't be empty");
        this.title = title;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) {
        checkNotBlank(filePath, "Artwork file path can't be empty");
        this.filePath = filePath;
    }

    public String getAuthorEmail() { return authorEmail; }
    public void setAuthorEmail(String authorEmail) { this.authorEmail = authorEmail; }

    public String getAuthorArtistName() { return authorArtistName; }
    public void setAuthorArtistName(String authorArtistName) { this.authorArtistName = authorArtistName; }

    public LocalDateTime getUploadDate() { return uploadDate; }
    public void setUploadDate(LocalDateTime uploadDate) { this.uploadDate = uploadDate; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}