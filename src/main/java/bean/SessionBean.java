package bean;

public class SessionBean {

    private int id;
    private ArtistBean artist;
    private AdminBean admin;

    public SessionBean(int id, ArtistBean artist) {
        this.id = id;
        this.artist = artist;
    }

    public SessionBean(int id, AdminBean admin) {
        this.id = id;
        this.admin = admin;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public ArtistBean getArtist() { return artist; }
    public void setArtist(ArtistBean artist) { this.artist = artist; }

    public AdminBean getAdmin() { return admin; }
    public void setAdmin(AdminBean admin) { this.admin = admin; }
}