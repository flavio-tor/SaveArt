package dao;

import dao.artist.ArtistDAO;
import dao.factories.DAOFactory;
import exception.DAOException;
import model.Artist;
import model.Gender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

//Persona in carica: Flavio Torcolini
class TestArtistDAO {

    private Artist newArtist() {
        return new Artist("Mario", "Rossi", "mario.rossi@test.it", Gender.MALE, "MarioArt");
    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#filePersistence")
    void testAddArtist(Supplier<DAOFactory> factory) {

        Artist artist = newArtist();

        factory.get().getArtistDAO().save(artist);

        //un'altra factory = DAO nuovi con cache vuota: l'artista viene letto davvero dal file (forzo la lettura dal disco)
        Artist output = factory.get().getArtistDAO().getArtistByEmail(artist.getEmail());

        assertEquals(artist.getName(), output.getName());
        assertEquals(artist.getSurname(), output.getSurname());
        assertEquals(artist.getEmail(), output.getEmail());
        assertEquals(artist.getGender(), output.getGender());
        assertEquals(artist.getArtistName(), output.getArtistName());

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#filePersistence")
    void cacheTest(Supplier<DAOFactory> factory) {

        Artist artist = newArtist();
        ArtistDAO artistDAO = factory.get().getArtistDAO();

        artistDAO.save(artist);

        boolean output = artistDAO.isCached(artistDAO.getKey(artist));

        assertTrue(output);

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#filePersistence")
    void testArtistNotFound(Supplier<DAOFactory> factory) {

        ArtistDAO artistDAO = factory.get().getArtistDAO();

        assertThrows(DAOException.class, () -> artistDAO.getArtistByEmail("nobody@test.it"));

    }
}