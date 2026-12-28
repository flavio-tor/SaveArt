package controller;

import bean.AiCheckRequestBean;
import bean.ArtworkBean;
import bean.ChallengeBean;
import bean.SessionBean;
import bean.SubmissionBean;
import dao.artwork.ArtworkDAO;
import dao.challenge.ChallengeDAO;
import dao.factories.DAOFactory;
import dao.submission.SubmissionDAO;
import exception.ControllerLogicException;
import exception.DAOException;
import model.Artist;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;
import model.ConcreteChallenge;
import model.Submission;
import utility.BeanConverter;
import utility.ChallengeDecoratorManager;
import utility.Session;
import utility.SessionManager;
import utility.ai.AiDetectionService;
import utility.ai.DummyAiDetectionService;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

//controller applicativo del caso d'uso "Manage weekly challenge" (serve Admin e Artist)
public class ManageWeeklyChallengeController {

    private final ChallengeDAO challengeDAO;
    private final SubmissionDAO submissionDAO;
    private final ArtworkDAO artworkDAO;
    private final AiDetectionService aiService;

    public ManageWeeklyChallengeController() {
        this(DAOFactory.getInstance(), new DummyAiDetectionService());
    }

    ManageWeeklyChallengeController(DAOFactory factory, AiDetectionService aiService) {
        this.challengeDAO = factory.getChallengeDAO();
        this.submissionDAO = factory.getSubmissionDAO();
        this.artworkDAO = factory.getArtworkDAO();
        this.aiService = aiService;
    }

    // ---------- Admin ----------

    public ChallengeBean publishChallenge(SessionBean sessionBean, ChallengeBean bean) {
        return guarded("Could not publish the challenge", () -> {
            Session session = requireAdmin(sessionBean);
            checkNoChallengeInProgress();
            if (!bean.getSubmissionDeadline().isAfter(LocalDateTime.now(ZoneId.systemDefault()))) {
                throw new ControllerLogicException("The deadline must be in the future");
            }
            Challenge challenge = ChallengeDecoratorManager.applyDecorators(
                    new ConcreteChallenge(bean.getTheme(), bean.getBaseRules(), session.getAdmin(),
                            bean.getSubmissionDeadline()),
                    bean.getTags());
            this.challengeDAO.save(challenge);
            return toBean(challenge);
        });
    }

    public ChallengeBean closeSubmissions(SessionBean sessionBean) {
        return guarded("Could not close the submissions", () -> {
            requireAdmin(sessionBean);
            Challenge challenge = requireCurrentChallenge();
            if (challenge.getStatus() != ChallengeStatus.SUBMISSIONS_OPEN) {
                throw new ControllerLogicException("Submissions are already closed");
            }
            challenge.closeSubmissions();
            this.challengeDAO.save(challenge);
            return toBean(challenge);
        });
    }

    public SubmissionBean declareWinner(SessionBean sessionBean, ArtworkBean winner) {
        return guarded("Could not declare the winner", () -> {
            requireAdmin(sessionBean);
            Challenge challenge = requireCurrentChallenge();
            if (challenge.getStatus() != ChallengeStatus.SUBMISSIONS_CLOSED) {
                throw new ControllerLogicException("A winner can be declared only while submissions are closed");
            }
            Submission submission = findSubmission(challenge, winner.getId());
            challenge.declareWinner(submission.whichArtwork());
            this.challengeDAO.save(challenge);
            return toBean(new Submission(challenge, submission.whichArtwork()));
        });
    }

    // ---------- Artist ----------

    //passo 3 (ed estensione 3a): chiamato PRIMA di mostrare il modulo di partecipazione
    public ChallengeBean checkCanParticipate(SessionBean sessionBean) {
        return guarded("Could not access the challenge",
                () -> toBean(requireOpenChallengeFor(requireArtist(sessionBean))));
    }

    public SubmissionBean participate(SessionBean sessionBean, ArtworkBean bean) {
        return guarded("Could not save your participation", () -> {
            Artist artist = requireArtist(sessionBean);
            Challenge challenge = requireOpenChallengeFor(artist);
            String title = bean.getTitle().trim();
            checkTitleIsFree(challenge, title);
            checkNotAiGenerated(bean.getFilePath());
            //l'autore è quello della sessione, non quello scritto nel bean
            Artwork artwork = new Artwork(title, bean.getDescription(), bean.getFilePath(), artist);
            //ordine di salvataggio: l'artista esiste già, poi l'opera, poi la partecipazione
            this.artworkDAO.save(artwork);
            Submission submission = new Submission(challenge, artwork);
            this.submissionDAO.save(submission);
            return toBean(submission);
        });
    }

    public boolean hasAlreadyParticipated(SessionBean sessionBean) {
        return guarded("Could not check your participation", () -> {
            Artist artist = requireArtist(sessionBean);
            Challenge challenge = currentChallenge();
            return challenge != null && this.submissionDAO.exists(challenge, artist.getEmail());
        });
    }

    public List<SubmissionBean> findMySubmissions(SessionBean sessionBean) {
        return guarded("Could not load your participations", () -> {
            Artist artist = requireArtist(sessionBean);
            return toBeans(this.submissionDAO.getArtistSubmissions(artist.getEmail()));
        });
    }

    // ---------- Admin e Artist ----------

    //null se non è mai stata pubblicata una sfida
    public ChallengeBean findCurrentChallenge(SessionBean sessionBean) {
        return guarded("Could not load the current challenge", () -> {
            requireSession(sessionBean);
            return toBean(currentChallenge());
        });
    }

    //opere in gara: le vedono l'admin e chi ha partecipato, solo fino alla proclamazione
    public List<SubmissionBean> findChallengeSubmissions(SessionBean sessionBean) {
        return guarded("Could not load the participations", () -> {
            Session session = requireSession(sessionBean);
            Challenge challenge = requireCurrentChallenge();
            if (challenge.getStatus() == ChallengeStatus.CONCLUDED) {
                throw new ControllerLogicException("The challenge is over: only the winning artwork is visible");
            }
            if (session.getArtist() != null
                    && !this.submissionDAO.exists(challenge, session.getArtist().getEmail())) {
                throw new ControllerLogicException("Participate in the challenge to see the other artworks");
            }
            return toBeans(this.submissionDAO.getChallengeSubmissions(challenge));
        });
    }

    //vincitore dell'ultima sfida conclusa (resta visibile anche dopo la pubblicazione della successiva)
    public SubmissionBean findLatestWinner(SessionBean sessionBean) {
        return guarded("Could not load the winner", () -> {
            requireSession(sessionBean);
            Challenge latest = null;
            for (Challenge c : this.challengeDAO.getAllChallenges()) {
                if (c.getStatus() == ChallengeStatus.CONCLUDED
                        && (latest == null || c.getPublishDate().isAfter(latest.getPublishDate()))) {
                    latest = c;
                }
            }
            return latest == null ? null : toBean(new Submission(latest, latest.whoWon()));
        });
    }

    // ---------- regole del caso d'uso ----------

    //unico punto in cui un errore di persistenza diventa un errore di controller (con la causa)
    private <T> T guarded(String errorMessage, Supplier<T> action) {
        try {
            return action.get();
        } catch (DAOException e) {
            throw new ControllerLogicException(errorMessage, e);
        }
    }

    //passo 8: scaduto il termine le partecipazioni si chiudono al primo accesso (niente timer)
    private Challenge currentChallenge() {
        Challenge challenge = this.challengeDAO.getCurrentChallenge();
        if (challenge != null && challenge.getStatus() == ChallengeStatus.SUBMISSIONS_OPEN
                && !challenge.acceptsSubmissions()) {
            challenge.closeSubmissions();
            this.challengeDAO.save(challenge);
        }
        return challenge;
    }

    private Challenge requireCurrentChallenge() {
        Challenge challenge = currentChallenge();
        if (challenge == null) {
            throw new ControllerLogicException("There is no weekly challenge yet");
        }
        return challenge;
    }

    private Challenge requireOpenChallengeFor(Artist artist) {
        Challenge challenge = requireCurrentChallenge();
        if (!challenge.acceptsSubmissions()) {
            throw new ControllerLogicException("Submissions for this challenge are closed");
        }
        if (this.submissionDAO.exists(challenge, artist.getEmail())) {
            throw new ControllerLogicException("You have already participated in this challenge");
        }
        return challenge;
    }

    //una sfida alla volta; quella chiusa senza opere non può avere vincitore e quindi non blocca
    private void checkNoChallengeInProgress() {
        Challenge current = currentChallenge();
        if (current == null || current.getStatus() == ChallengeStatus.CONCLUDED) {
            return;
        }
        if (current.getStatus() == ChallengeStatus.SUBMISSIONS_OPEN
                || !this.submissionDAO.getChallengeSubmissions(current).isEmpty()) {
            throw new ControllerLogicException("The current challenge is not concluded yet");
        }
    }

    private void checkTitleIsFree(Challenge challenge, String title) { //estensione 7b
        for (Submission s : this.submissionDAO.getChallengeSubmissions(challenge)) {
            if (s.whichArtwork().getTitle().equalsIgnoreCase(title)) {
                throw new ControllerLogicException("Title already in use: " + title);
            }
        }
    }

    private void checkNotAiGenerated(String filePath) { //estensione 7a
        if (this.aiService.check(new AiCheckRequestBean(filePath)).aiGenerated()) {
            throw new ControllerLogicException("The artwork looks AI-generated: it can't be submitted");
        }
    }

    private Submission findSubmission(Challenge challenge, String artworkId) {
        for (Submission s : this.submissionDAO.getChallengeSubmissions(challenge)) {
            if (this.artworkDAO.getUniqueId(s.whichArtwork()).equals(artworkId)) {
                return s;
            }
        }
        throw new ControllerLogicException("The selected artwork is not part of this challenge");
    }

    // ---------- sessione ----------

    private Session requireSession(SessionBean bean) {
        Session session = bean == null ? null : SessionManager.getInstance().getSession(bean.getId());
        if (session == null) {
            throw new ControllerLogicException("You must log in first");
        }
        return session;
    }

    private Session requireAdmin(SessionBean bean) {
        Session session = requireSession(bean);
        if (session.getAdmin() == null) {
            throw new ControllerLogicException("Only the admin can do this");
        }
        return session;
    }

    private Artist requireArtist(SessionBean bean) {
        Artist artist = requireSession(bean).getArtist();
        if (artist == null) {
            throw new ControllerLogicException("Only an artist can do this");
        }
        return artist;
    }

    // ---------- conversione ----------

    private ChallengeBean toBean(Challenge challenge) {
        return BeanConverter.fromChallengeToBean(challenge, this.challengeDAO);
    }

    private SubmissionBean toBean(Submission submission) {
        return BeanConverter.fromSubmissionToBean(submission, this.challengeDAO, this.artworkDAO);
    }

    private List<SubmissionBean> toBeans(List<Submission> submissions) {
        List<SubmissionBean> beans = new ArrayList<>();
        for (Submission s : submissions) {
            beans.add(toBean(s));
        }
        return beans;
    }
}