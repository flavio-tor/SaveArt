package dao.submission;

import dao.challenge.ChallengeDAO;
import model.Challenge;
import model.Submission;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SubmissionDAODemo extends SubmissionDAO {

    //LinkedHashMap: le partecipazioni escono nell'ordine di inserimento, come nei file
    private final Map<String, Submission> submissions = new LinkedHashMap<>();

    public SubmissionDAODemo(ChallengeDAO challengeDAO) {
        super(challengeDAO);
    }

    @Override
    public boolean exists(Challenge challenge, String authorEmail) {
        return this.submissions.containsKey(getUniqueId(challenge, authorEmail));
    }

    @Override
    public List<Submission> getChallengeSubmissions(Challenge challenge) {
        String challengeId = getChallengeId(challenge);
        List<Submission> result = new ArrayList<>();

        for (Submission s : this.submissions.values()) {
            if (getChallengeId(s.whichChallenge()).equals(challengeId)) {
                result.add(s);
            }
        }

        return result;
    }

    @Override
    public List<Submission> getArtistSubmissions(String authorEmail) {
        List<Submission> result = new ArrayList<>();

        for (Submission s : this.submissions.values()) {
            if (s.whoIsAuthor().getEmail().equals(authorEmail)) {
                result.add(s);
            }
        }

        return result;
    }

    @Override
    public void save(Submission s) {
        this.submissions.put(getUniqueId(s), s);
    }
}