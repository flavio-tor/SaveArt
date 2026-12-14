package model;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class Artwork {
    private final String title;
    private final String description;
    private final String filePath;
    private final Artist author;
    private final LocalDateTime uploadDate;

    //nuovo artwork: la data di upload viene impostata ora
    public Artwork(String title, String description, String filePath, Artist author) {
        this(title, description, filePath, author, LocalDateTime.now(ZoneId.systemDefault())); //delego i controlli al secondo costruttore (constructor chaining)
    }

    //ricostruzione di un'opera salvata: utilizzata dalle DAO per ricostruire un'opera che era già stata salvata
    public Artwork(String title, String description, String filePath, Artist author, LocalDateTime uploadDate) {

        if (title == null || title.isBlank()) { //nei model ammetto solo controlli semplici di questo tipo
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

    public Artist whoIsAuthor() { return this.author; } //dove ha senso cerco di usare nomi con significato piuttosto che getter
}
