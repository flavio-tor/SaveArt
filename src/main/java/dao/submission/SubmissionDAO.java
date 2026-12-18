package dao.submission;

import dao.challenge.ChallengeDAO;
import model.Challenge;
import model.Submission;

import java.util.List;

public abstract class SubmissionDAO {

    private final ChallengeDAO challengeDAO; //serve solo per calcolare l'id della sfida: la chiave la definisce il suo DAO

    protected SubmissionDAO(ChallengeDAO challengeDAO) {
        this.challengeDAO = challengeDAO;
    }

    protected String getChallengeId(Challenge challenge) {
        return this.challengeDAO.getUniqueId(challenge);
    }

    //chiave per partecipazione alla sfida: challengeId~authorEmail
    public String getUniqueId(Challenge challenge, String authorEmail) {
        return getChallengeId(challenge) + "~" + authorEmail;
    }

    public String getUniqueId(Submission s) {
        return getUniqueId(s.whichChallenge(), s.whoIsAuthor().getEmail());
    }

    public abstract boolean exists(Challenge challenge, String authorEmail); //artista partecipa una e una sola volta alla sfida

    public abstract List<Submission> getChallengeSubmissions(Challenge challenge);

    //NON salva l'opera: il controller chiama prima artworkDAO.save() e poi submissionDAO.save()
    public abstract void save(Submission s);
}