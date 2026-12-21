package utility;

import model.Admin;
import model.Artist;

public class Session {

    private final int id;
    private final Artist artist;
    private final Admin admin;

    public Session(int id, Artist artist) {
        this.id = id;
        this.artist = artist;
        this.admin = null;
    }

    public Session(int id, Admin admin) {
        this.id = id;
        this.artist = null;
        this.admin = admin;
    }

    public int getId() { return id; }
    public Artist getArtist() { return artist; }
    public Admin getAdmin() { return admin; }
}