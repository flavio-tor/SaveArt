package dao.artist;

import exception.DAOException;
import model.Artist;
import model.Gender;
import utility.ConfigManager;

import java.util.HashMap;
import java.util.Map;

public class ArtistDAODemo extends ArtistDAO {

    private final Map<String, Artist> artists = new HashMap<>();

    public ArtistDAODemo() {
        Artist demoArtist = new Artist("Mario", "Rossi", ConfigManager.getProperty("demo.artist"),
                Gender.MALE, "MarioArt");
        this.artists.put(demoArtist.getEmail(), demoArtist);
    }

    @Override
    protected Artist retrieveArtistByEmail(String email) {
        Artist artist = this.artists.get(email);

        if (artist == null) {
            throw new DAOException("Couldn't find artist with email: " + email);
        }

        return artist;
    }

    @Override
    protected void saveToPersistency(Artist a) {
        this.artists.put(a.getEmail(), a);
    }
}