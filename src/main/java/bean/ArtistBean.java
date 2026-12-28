package bean;

public class ArtistBean extends UserBean {

    private String artistName;

    public ArtistBean(String name, String surname, String email, String gender, String password,
                      String artistName) {
        super(name, surname, email, gender, password);
        this.artistName = requireNotBlank(artistName, "Artist name");
    }

    public ArtistBean(String email, String password) {
        super(email, password);
    }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
}