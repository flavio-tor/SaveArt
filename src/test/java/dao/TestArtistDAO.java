package dao;

import dao.artist.ArtistDAO;
import dao.artist.ArtistDAOJson;
import exception.DAOException;
import model.Artist;
import model.Gender;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Person in charge: Flavio Torcolini
class TestArtistDAO {

    private Artist newArtist() {
        return new Artist("Mario", "Rossi", "mario.rossi@test.it", Gender.MALE, "MarioArt");
    }

    @Test
    void testAddArtist() {

        Artist artist = newArtist();

        new ArtistDAOJson().save(artist);

        //istanza nuova = cache vuota: l'artista viene letto davvero dal file json
        Artist output = new ArtistDAOJson().getArtistByEmail("mario.rossi@test.it");

        assertEquals(artist.getName(), output.getName());
        assertEquals(artist.getSurname(), output.getSurname());
        assertEquals(artist.getEmail(), output.getEmail());
        assertEquals(artist.getGender(), output.getGender());
        assertEquals(artist.getArtistName(), output.getArtistName());

    }

    @Test
    void cacheTest() {

        Artist artist = newArtist();
        ArtistDAO artistDAO = new ArtistDAOJson();

        artistDAO.save(artist);

        boolean output = artistDAO.isCached(artistDAO.getKey(artist));

        assertTrue(output);

    }

    @Test
    void testArtistNotFound() {

        ArtistDAO artistDAO = new ArtistDAOJson();

        assertThrows(DAOException.class, () -> artistDAO.getArtistByEmail("nobody@test.it"));

    }
}