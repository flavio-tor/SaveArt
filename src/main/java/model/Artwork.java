package model;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class Artwork {
    private final String title;
    private final String description;
    private final String filePath;
    private final Artist author;
    private final LocalDateTime uploadDate;

    //new artwork: the upload date is set now
    public Artwork(String title, String description, String filePath, Artist author) {
        this(title, description, filePath, author, LocalDateTime.now(ZoneId.systemDefault()));
    }

    //rebuild saved artwork: used by the DAOs to rebuild an artwork that was already saved
    public Artwork(String title, String description, String filePath, Artist author, LocalDateTime uploadDate) {

        //in model only simple checks
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Artwork title can't be empty");
        }

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Artwork file path can't be empty");
        }
        this.title = title;
        this.description = description;
        this.filePath = filePath;
        this.author = author;
        this.uploadDate = uploadDate;
    }

    public String getTitle() { return this.title; }
    public String getDescription() { return this.description; }
    public String getFilePath() { return this.filePath; }
    public LocalDateTime getUploadDate() { return this.uploadDate; }

    public Artist whoIsAuthor() { return this.author; }
}
