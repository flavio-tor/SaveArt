package controller;

import bean.AdminBean;
import bean.ArtistBean;
import bean.ArtworkBean;
import bean.ChallengeBean;
import bean.SessionBean;
import bean.SubmissionBean;
import dao.factories.DAOFactory;
import dao.factories.DAOFactoryDemo;
import exception.ControllerLogicException;
import model.Admin;
import model.ChallengeStatus;
import model.ConcreteChallenge;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utility.ConfigManager;
import utility.ai.DummyAiDetectionService;

import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

//Persona in carica: Flavio Torcolini
class TestManageWeeklyChallengeController {

    private static final String PASSWORD = "test123";

    private DAOFactory factory;
    private ManageWeeklyChallengeController controller;
    private SessionBean admin;
    private SessionBean mario;
    private SessionBean anna;

    @BeforeEach
    void setUp() {
        //la demo parte con una sfida già aperta e senza partecipazioni
        this.factory = new DAOFactoryDemo();
        this.controller = new ManageWeeklyChallengeController(this.factory, new DummyAiDetectionService());

        LoginController login = new LoginController(this.factory);
        this.admin = login.adminLogin(new AdminBean(ConfigManager.getProperty("demo.admin"), PASSWORD));
        this.mario = login.artistLogin(new ArtistBean(ConfigManager.getProperty("demo.artist"), PASSWORD));
        this.anna = login.artistRegistration(
                new ArtistBean("Anna", "Verdi", "anna@test.it", "FEMALE", "secret", "AnnaArt"));
    }

    private ArtworkBean artwork(String title, String filePath) {
        return new ArtworkBean(title, "", filePath, "");
    }

    @Test
    void testParticipation() {
        this.controller.participate(this.mario, artwork("Frog", "frog.png"));

        assertTrue(this.controller.hasAlreadyParticipated(this.mario));
        assertEquals(1, this.controller.findMySubmissions(this.mario).size());
    }

    @Test
    void testSecondParticipationRejected() {
        this.controller.participate(this.mario, artwork("Frog", "frog.png"));
        ArtworkBean second = artwork("Toad", "toad.png");

        assertThrows(ControllerLogicException.class, () -> this.controller.participate(this.mario, second));
    }

    @Test
    void testTitleAlreadyUsed() { //estensione 7b
        this.controller.participate(this.mario, artwork("Frog", "frog.png"));
        ArtworkBean sameTitle = artwork(" frog ", "other.png");

        assertThrows(ControllerLogicException.class, () -> this.controller.participate(this.anna, sameTitle));
    }

    @Test
    void testAiGeneratedArtworkRejected() { //estensione 7a
        ArtworkBean fake = artwork("Frog", "ai_generated_frog.png");

        assertThrows(ControllerLogicException.class, () -> this.controller.participate(this.mario, fake));
        assertFalse(this.controller.hasAlreadyParticipated(this.mario));
    }

    @Test
    void testExpiredDeadline() { //estensione 3a
        //sfida più recente di quella demo e già scaduta, senza dover attendere nel test
        LocalDateTime published = this.factory.getChallengeDAO().getCurrentChallenge()
                .getPublishDate().plusNanos(1000);
        Admin publisher = this.factory.getAdminDAO().getAdminByEmail(ConfigManager.getProperty("demo.admin"));
        this.factory.getChallengeDAO().save(new ConcreteChallenge("Old", "", publisher, published,
                published.plusNanos(1000), ChallengeStatus.SUBMISSIONS_OPEN, null));

        assertThrows(ControllerLogicException.class, () -> this.controller.checkCanParticipate(this.mario));
        assertEquals(ChallengeStatus.SUBMISSIONS_CLOSED.name(),
                this.controller.findCurrentChallenge(this.mario).getStatus());
    }

    @Test
    void testOnlyParticipantsSeeArtworks() {
        this.controller.participate(this.mario, artwork("Frog", "frog.png"));

        assertEquals(1, this.controller.findChallengeSubmissions(this.mario).size());
        assertThrows(ControllerLogicException.class,
                () -> this.controller.findChallengeSubmissions(this.anna));
    }

    @Test
    void testOnlyWinnerVisibleAfterConclusion() {
        SubmissionBean submission = this.controller.participate(this.mario, artwork("Frog", "frog.png"));
        this.controller.closeSubmissions(this.admin);
        this.controller.declareWinner(this.admin, submission.getArtwork());

        assertEquals("Frog", this.controller.findLatestWinner(this.anna).getArtwork().getTitle());
        assertThrows(ControllerLogicException.class,
                () -> this.controller.findChallengeSubmissions(this.mario));
    }

    @Test
    void testOneChallengeAtATime() {
        ChallengeBean next = new ChallengeBean("Cat", "",
                LocalDateTime.now(ZoneId.systemDefault()).plusDays(1), null);

        assertThrows(ControllerLogicException.class,
                () -> this.controller.publishChallenge(this.admin, next));
    }
}