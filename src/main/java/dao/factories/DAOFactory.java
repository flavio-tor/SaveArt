package dao.factories;

import dao.admin.AdminDAO;
import dao.artist.ArtistDAO;
import dao.artwork.ArtworkDAO;
import dao.auth.AuthDAO;
import dao.challenge.ChallengeDAO;
import dao.submission.SubmissionDAO;
import exception.DAOException;
import utility.ConfigManager;

import java.util.Locale;

public abstract class DAOFactory {

    private static DAOFactory instance = null;

    private ArtistDAO artistDAO = null;
    private AdminDAO adminDAO = null;
    private AuthDAO authDAO = null;
    private ArtworkDAO artworkDAO = null;
    private ChallengeDAO challengeDAO = null;
    private SubmissionDAO submissionDAO = null;

    // Singleton: la persistenza si sceglie una sola volta, all'avvio
    public static synchronized DAOFactory getInstance() {
        if (instance == null) {
            String persistenceType = ConfigManager.getProperty("persistence.type", "JSON").toUpperCase(Locale.ROOT);
            instance = switch (persistenceType) {
                case "JSON" -> new DAOFactoryJson();
                case "CSV" -> new DAOFactoryCsv();
                case "DEMO" -> new DAOFactoryDemo();
                default -> throw new DAOException("Unknown persistence type: " + persistenceType);
            };
        }
        return instance;
    }

    // ogni DAO viene creato al primo utilizzo e poi riusato (cosi' le cache e i dati demo restano)
    public ArtistDAO getArtistDAO() {
        if (this.artistDAO == null) {
            this.artistDAO = createArtistDAO();
        }
        return this.artistDAO;
    }

    public AdminDAO getAdminDAO() {
        if (this.adminDAO == null) {
            this.adminDAO = createAdminDAO();
        }
        return this.adminDAO;
    }

    public AuthDAO getAuthDAO() {
        if (this.authDAO == null) {
            this.authDAO = createAuthDAO();
        }
        return this.authDAO;
    }

    public ArtworkDAO getArtworkDAO() {
        if (this.artworkDAO == null) {
            this.artworkDAO = createArtworkDAO();
        }
        return this.artworkDAO;
    }

    public ChallengeDAO getChallengeDAO() {
        if (this.challengeDAO == null) {
            this.challengeDAO = createChallengeDAO();
        }
        return this.challengeDAO;
    }

    public SubmissionDAO getSubmissionDAO() {
        if (this.submissionDAO == null) {
            this.submissionDAO = createSubmissionDAO();
        }
        return this.submissionDAO;
    }

    // Factory Method: ogni famiglia (JSON, CSV, DEMO) decide quali classi concrete creare e come collegarle
    protected abstract ArtistDAO createArtistDAO();

    protected abstract AdminDAO createAdminDAO();

    protected abstract AuthDAO createAuthDAO();

    protected abstract ArtworkDAO createArtworkDAO();

    protected abstract ChallengeDAO createChallengeDAO();

    protected abstract SubmissionDAO createSubmissionDAO();
}