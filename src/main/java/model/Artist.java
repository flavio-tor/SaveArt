package model;

public class Artist extends User {
    private String artistName;

    public Artist(String name, String surname, String email, Gender gender, String artistName) {
        super(name, surname, email, gender);
        this.artistName = artistName;
    }

    public String getArtistName() {
        return this.artistName;
    }
}
