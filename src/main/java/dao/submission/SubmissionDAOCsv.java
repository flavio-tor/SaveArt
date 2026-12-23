package dao.submission;

import dao.artwork.ArtworkDAO;
import dao.challenge.ChallengeDAO;
import model.Challenge;
import model.Submission;
import utility.ConfigManager;
import utility.CsvManager;

import java.util.ArrayList;
import java.util.List;

//TODO verifica se corretto dopo modifica CsvManager

public class SubmissionDAOCsv extends SubmissionDAO {

    /*
    Struttura (solo chiavi, mai entità):
    id,challengeId,artworkId
    id = challengeId~authorEmail
     */

    private static final int ID_FIELD = 0;
    private static final int CHALLENGE_ID_FIELD = 1;
    private static final int ARTWORK_ID_FIELD = 2;
    private static final int NUM_FIELDS = 3;

    private final String path;
    private final ArtworkDAO artworkDAO;

    public SubmissionDAOCsv(ChallengeDAO challengeDAO, ArtworkDAO artworkDAO) {
        super(challengeDAO);
        this.path = ConfigManager.getProperty("csv.path") + "submissions.csv";
        this.artworkDAO = artworkDAO;
        CsvManager.initCsvFile(this.path);
    }

    @Override
    public boolean exists(Challenge challenge, String authorEmail) {
        String id = getUniqueId(challenge, authorEmail);

        for (String line : CsvManager.readLines(this.path)) {
            if (CsvManager.splitRow(line, NUM_FIELDS)[ID_FIELD].equals(id)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public List<Submission> getChallengeSubmissions(Challenge challenge) {
        String challengeId = getChallengeId(challenge);
        List<Submission> submissions = new ArrayList<>();

        for (String line : CsvManager.readLines(this.path)) {
            String[] fields = CsvManager.splitRow(line, NUM_FIELDS);
            if (fields[CHALLENGE_ID_FIELD].equals(challengeId)) {
                // la sfida arriva dal chiamante: nessuna dipendenza circolare con ChallengeDAO
                submissions.add(new Submission(challenge, this.artworkDAO.getArtworkFromId(fields[ARTWORK_ID_FIELD])));
            }
        }

        return submissions;
    }

    @Override
    public List<Submission> getArtistSubmissions(String authorEmail) {
        List<Submission> submissions = new ArrayList<>();

        for (String line : CsvManager.readLines(this.path)) {
            String[] fields = CsvManager.splitRow(line, NUM_FIELDS);
            if (isAuthoredBy(fields[ID_FIELD], authorEmail)) {
                submissions.add(new Submission(getChallengeFromId(fields[CHALLENGE_ID_FIELD]),
                        this.artworkDAO.getArtworkFromId(fields[ARTWORK_ID_FIELD])));
            }
        }

        return submissions;
    }

    @Override
    public void save(Submission s) {
        String id = getUniqueId(s);

        String row = String.join(CsvManager.CSV_SEPARATOR,
                id,
                getChallengeId(s.whichChallenge()),
                this.artworkDAO.getUniqueId(s.whichArtwork()));

        CsvManager.saveRow(this.path, ID_FIELD, id, row);
    }
}