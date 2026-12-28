package dao;

import dao.factories.DAOFactory;
import dao.submission.SubmissionDAO;
import model.Admin;
import model.Artist;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;
import model.ConcreteChallenge;
import model.Gender;
import model.Submission;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import dao.submission.SubmissionDAO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Person in charge: Flavio Torcolini
class TestSubmissionDAO {

    private final Admin admin = new Admin("Ada", "Lovelace", "ada.admin@test.it", Gender.FEMALE);
    private final Artist mario = new Artist("Mario", "Rossi", "mario.rossi@test.it", Gender.MALE, "MarioArt");
    private final Artist giulia = new Artist("Giulia", "Bianchi", "giulia.bianchi@test.it", Gender.FEMALE, "GiuliaDraws");

    private Challenge newChallenge(LocalDateTime publishDate) {
        return new ConcreteChallenge("Magic frog", "Draw a frog", admin, publishDate, publishDate.plusDays(5),
                ChallengeStatus.SUBMISSIONS_OPEN, null);
    }

    // salva artista e opera, poi la partecipazione (l'ordine lo deciderà il controller)
    private void submit(DAOFactory factory, Challenge challenge, Artist artist, LocalDateTime uploadDate) {
        factory.getArtistDAO().save(artist);

        Artwork artwork = new Artwork("Artwork of " + artist.getArtistName(), "",
                "opere/" + artist.getArtistName() + ".png", artist, uploadDate);
        factory.getArtworkDAO().save(artwork);

        factory.getSubmissionDAO().save(new Submission(challenge, artwork));
    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#allPersistence")
    void testSubmissionExists(Supplier<DAOFactory> factory) {

        DAOFactory daoFactory = factory.get();
        Challenge challenge = newChallenge(LocalDateTime.of(2026, 3, 2, 10, 0));

        submit(daoFactory, challenge, mario, LocalDateTime.of(2026, 3, 3, 9, 0));

        SubmissionDAO submissionDAO = daoFactory.getSubmissionDAO();

        assertTrue(submissionDAO.exists(challenge, mario.getEmail()));
        assertFalse(submissionDAO.exists(challenge, giulia.getEmail()));

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#allPersistence")
    void testChallengeSubmissions(Supplier<DAOFactory> factory) {

        DAOFactory daoFactory = factory.get();
        Challenge firstChallenge = newChallenge(LocalDateTime.of(2026, 3, 9, 10, 0));
        Challenge secondChallenge = newChallenge(LocalDateTime.of(2026, 3, 16, 10, 0));

        submit(daoFactory, firstChallenge, mario, LocalDateTime.of(2026, 3, 10, 9, 0));
        submit(daoFactory, firstChallenge, giulia, LocalDateTime.of(2026, 3, 10, 10, 0));
        submit(daoFactory, secondChallenge, mario, LocalDateTime.of(2026, 3, 17, 9, 0));

        Set<String> output = new HashSet<>();
        for (Submission s : daoFactory.getSubmissionDAO().getChallengeSubmissions(firstChallenge)) {
            output.add(s.whoIsAuthor().getEmail());
        }

        //la partecipazione di Mario alla seconda sfida non compare nella prima
        assertEquals(Set.of(mario.getEmail(), giulia.getEmail()), output);

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#allPersistence")
    void testArtistSubmissions(Supplier<DAOFactory> factory) {

        DAOFactory daoFactory = factory.get();
        //artisti usati solo da questo test: i file non contengono partecipazioni di altri test
        Artist sara = new Artist("Sara", "Verdi", "sara.verdi@test.it", Gender.FEMALE, "SaraArt");
        Artist luca = new Artist("Luca", "Neri", "luca.neri@test.it", Gender.MALE, "LucaArt");

        //qui le sfide vanno salvate: il DAO le ricostruisce a partire dall'id
        daoFactory.getAdminDAO().save(admin);
        Challenge firstChallenge = newChallenge(LocalDateTime.of(2026, 4, 20, 10, 0));
        Challenge secondChallenge = newChallenge(LocalDateTime.of(2026, 4, 27, 10, 0));
        daoFactory.getChallengeDAO().save(firstChallenge);
        daoFactory.getChallengeDAO().save(secondChallenge);

        submit(daoFactory, firstChallenge, sara, LocalDateTime.of(2026, 4, 21, 9, 0));
        submit(daoFactory, secondChallenge, sara, LocalDateTime.of(2026, 4, 28, 9, 0));
        submit(daoFactory, firstChallenge, luca, LocalDateTime.of(2026, 4, 21, 10, 0));

        SubmissionDAO submissionDAO = daoFactory.getSubmissionDAO();

        Set<LocalDateTime> challengeDates = new HashSet<>();
        for (Submission s : submissionDAO.getArtistSubmissions(sara.getEmail())) {
            challengeDates.add(s.whichChallenge().getPublishDate());
        }

        assertEquals(Set.of(firstChallenge.getPublishDate(), secondChallenge.getPublishDate()), challengeDates);
        assertEquals(1, submissionDAO.getArtistSubmissions(luca.getEmail()).size());

    }
}