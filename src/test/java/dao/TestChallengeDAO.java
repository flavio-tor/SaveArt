package dao;

import dao.admin.AdminDAOJson;
import dao.artist.ArtistDAO;
import dao.artist.ArtistDAOJson;
import dao.artwork.ArtworkDAO;
import dao.artwork.ArtworkDAOJson;
import dao.challenge.ChallengeDAO;
import dao.challenge.ChallengeDAOJson;
import exception.DAOException;
import model.Admin;
import model.Artist;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;
import model.ChallengeTag;
import model.ConcreteChallenge;
import model.Gender;
import org.junit.jupiter.api.Test;
import utility.ChallengeDecoratorManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Person in charge: Flavio Torcolini
class TestChallengeDAO {

    private final Admin admin = new Admin("Ada", "Lovelace", "ada.admin@test.it", Gender.FEMALE);

    //il DAO che legge è sempre un'istanza nuova: cache vuote, quindi legge davvero i file
    private ChallengeDAO newChallengeDAO() {
        return new ChallengeDAOJson(new AdminDAOJson(), new ArtworkDAOJson(new ArtistDAOJson()));
    }

    @Test
    void testSaveDecoratedChallenge() {

        new AdminDAOJson().save(admin); //le entity referenziate vanno salvate prima

        //data fissa: stessa chiave a ogni esecuzione, quindi il file non cresce
        Challenge base = new ConcreteChallenge("Magic frog", "Draw a frog", admin,
                LocalDateTime.of(2026, 1, 5, 10, 0), LocalDateTime.of(2026, 1, 10, 10, 0),
                ChallengeStatus.SUBMISSIONS_OPEN, null);

        Challenge challenge = ChallengeDecoratorManager.applyDecorators(base,
                List.of(ChallengeTag.CHARACTER, ChallengeTag.LANDSCAPE));

        ChallengeDAO writer = newChallengeDAO();
        writer.save(challenge);

        Challenge output = newChallengeDAO().getChallengeFromId(writer.getUniqueId(challenge));

        assertEquals(challenge.getTheme(), output.getTheme());
        assertEquals(challenge.getRules(), output.getRules()); //nessuna riga duplicata dopo il round trip
        assertEquals("Draw a frog", ChallengeDecoratorManager.unwrapChallenge(output).getRules());
        assertEquals(challenge.getStatus(), output.getStatus());
        assertEquals(challenge.getSubmissionDeadline(), output.getSubmissionDeadline());
        assertEquals(admin.getEmail(), output.getPublisher().getEmail());
        assertEquals(ChallengeDecoratorManager.getTagsList(challenge),
                ChallengeDecoratorManager.getTagsList(output));

    }

    @Test
    void testSaveChallengeWithWinner() {

        Artist artist = new Artist("Mario", "Rossi", "mario.rossi@test.it", Gender.MALE, "MarioArt");
        ArtistDAO artistDAO = new ArtistDAOJson();
        artistDAO.save(artist);

        new AdminDAOJson().save(admin);

        Artwork artwork = new Artwork("Frog in space", "Digital painting", "opere/frog.png", artist,
                LocalDateTime.of(2026, 2, 3, 9, 30));
        ArtworkDAO artworkDAO = new ArtworkDAOJson(artistDAO);
        artworkDAO.save(artwork);

        Challenge challenge = new ConcreteChallenge("Space frog", "", admin,
                LocalDateTime.of(2026, 2, 2, 10, 0), LocalDateTime.of(2026, 2, 7, 10, 0),
                ChallengeStatus.SUBMISSIONS_OPEN, null);
        challenge.closeSubmissions();
        challenge.declareWinner(artwork);

        ChallengeDAO writer = new ChallengeDAOJson(new AdminDAOJson(), artworkDAO);
        writer.save(challenge);

        Challenge output = newChallengeDAO().getChallengeFromId(writer.getUniqueId(challenge));

        assertEquals(ChallengeStatus.CONCLUDED, output.getStatus());
        assertEquals(artwork.getTitle(), output.whoWon().getTitle());
        assertEquals(artist.getEmail(), output.whoWon().whoIsAuthor().getEmail());

    }

    @Test
    void testChallengeNotFound() {

        ChallengeDAO challengeDAO = newChallengeDAO();

        assertThrows(DAOException.class,
                () -> challengeDAO.getChallengeFromId("nobody@test.it~2000-01-01T00:00"));

    }
}