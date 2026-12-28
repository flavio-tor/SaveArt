package dao;

import dao.factories.DAOFactory;
import exception.DAOException;
import model.Admin;
import model.Artist;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;
import model.ChallengeTag;
import model.ConcreteChallenge;
import model.Gender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import utility.ChallengeDecoratorManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;
import dao.challenge.ChallengeDAO;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Persona in carica: Flavio Torcolini
class TestChallengeDAO {

    private final Admin admin = new Admin("Ada", "Lovelace", "ada.admin@test.it", Gender.FEMALE);

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#filePersistence")
    void testSaveDecoratedChallenge(Supplier<DAOFactory> factory) {

        DAOFactory writer = factory.get();
        writer.getAdminDAO().save(admin); //le entity referenziate vanno salvate prima

        //data fissa: stessa chiave a ogni esecuzione, quindi i file non crescono
        Challenge base = new ConcreteChallenge("Magic frog", "Draw a frog", admin,
                LocalDateTime.of(2026, 1, 5, 10, 0), LocalDateTime.of(2026, 1, 10, 10, 0),
                ChallengeStatus.SUBMISSIONS_OPEN, null);

        Challenge challenge = ChallengeDecoratorManager.applyDecorators(base,
                List.of(ChallengeTag.CHARACTER, ChallengeTag.LANDSCAPE));

        writer.getChallengeDAO().save(challenge);

        //factory nuova = DAO nuovi con cache vuote: i dati vengono letti davvero dai file
        Challenge output = factory.get().getChallengeDAO()
                .getChallengeFromId(writer.getChallengeDAO().getUniqueId(challenge));

        assertEquals(challenge.getTheme(), output.getTheme());
        assertEquals(challenge.getRules(), output.getRules()); //nessuna riga duplicata dopo il round trip
        assertEquals("Draw a frog", ChallengeDecoratorManager.unwrapChallenge(output).getRules());
        assertEquals(challenge.getStatus(), output.getStatus());
        assertEquals(challenge.getSubmissionDeadline(), output.getSubmissionDeadline());
        assertEquals(admin.getEmail(), output.getPublisher().getEmail());
        assertEquals(ChallengeDecoratorManager.getTagsList(challenge),
                ChallengeDecoratorManager.getTagsList(output));

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#filePersistence")
    void testSaveChallengeWithWinner(Supplier<DAOFactory> factory) {

        Artist artist = new Artist("Mario", "Rossi", "mario.rossi@test.it", Gender.MALE, "MarioArt");
        Artwork artwork = new Artwork("Frog in space", "Digital painting", "opere/frog.png", artist,
                LocalDateTime.of(2026, 2, 3, 9, 30));

        DAOFactory writer = factory.get();
        writer.getArtistDAO().save(artist);
        writer.getAdminDAO().save(admin);
        writer.getArtworkDAO().save(artwork);

        Challenge challenge = new ConcreteChallenge("Space frog", "", admin,
                LocalDateTime.of(2026, 2, 2, 10, 0), LocalDateTime.of(2026, 2, 7, 10, 0),
                ChallengeStatus.SUBMISSIONS_OPEN, null);
        challenge.closeSubmissions();
        challenge.declareWinner(artwork);

        writer.getChallengeDAO().save(challenge);

        Challenge output = factory.get().getChallengeDAO()
                .getChallengeFromId(writer.getChallengeDAO().getUniqueId(challenge));

        assertEquals(ChallengeStatus.CONCLUDED, output.getStatus());
        assertEquals(artwork.getTitle(), output.whoWon().getTitle());
        assertEquals(artist.getEmail(), output.whoWon().whoIsAuthor().getEmail());

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#filePersistence")
    void testChallengeNotFound(Supplier<DAOFactory> factory) {

        DAOFactory reader = factory.get();

        assertThrows(DAOException.class,
                () -> reader.getChallengeDAO().getChallengeFromId("nobody@test.it~2000-01-01T00:00"));

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#allPersistence")
    void testAllAndCurrentChallenge(Supplier<DAOFactory> factory) {

        DAOFactory daoFactory = factory.get();
        daoFactory.getAdminDAO().save(admin);
        ChallengeDAO challengeDAO = daoFactory.getChallengeDAO();

        Challenge older = newChallenge(LocalDateTime.of(2026, 4, 6, 10, 0));
        Challenge newer = newChallenge(LocalDateTime.of(2026, 4, 13, 10, 0));
        challengeDAO.save(older);
        challengeDAO.save(newer);

        Set<String> ids = new HashSet<>();
        LocalDateTime latest = LocalDateTime.MIN;

        for (Challenge c : challengeDAO.getAllChallenges()) {
            ids.add(challengeDAO.getUniqueId(c));
            if (c.getPublishDate().isAfter(latest)) {
                latest = c.getPublishDate();
            }
        }

        assertTrue(ids.contains(challengeDAO.getUniqueId(older)));
        assertTrue(ids.contains(challengeDAO.getUniqueId(newer)));

        //la sfida corrente è quella pubblicata per ultima tra tutte quelle presenti
        assertEquals(latest, challengeDAO.getCurrentChallenge().getPublishDate());

    }

    private Challenge newChallenge(LocalDateTime publishDate) {
        return new ConcreteChallenge("Magic frog", "Draw a frog", admin, publishDate, publishDate.plusDays(5),
                ChallengeStatus.SUBMISSIONS_OPEN, null);
    }
}