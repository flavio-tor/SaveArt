package dao.submission;

import dao.artwork.ArtworkDAO;
import dao.challenge.ChallengeDAO;
import exception.DAOException;
import model.Challenge;
import model.Submission;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import utility.ConfigManager;
import utility.JsonManager;

import java.util.ArrayList;
import java.util.List;

public class SubmissionDAOJson extends SubmissionDAO {

    private static final String ID_FIELD = "id";
    private static final String CHALLENGE_ID_FIELD = "challengeId";
    private static final String ARTWORK_ID_FIELD = "artworkId";

    private final String path;
    private final ArtworkDAO artworkDAO;

    public SubmissionDAOJson(ChallengeDAO challengeDAO, ArtworkDAO artworkDAO) {
        super(challengeDAO);
        this.path = ConfigManager.getProperty("json.path") + "submissions.json";
        this.artworkDAO = artworkDAO;
    }

    @Override
    public boolean exists(Challenge challenge, String authorEmail) {
        JSONArray records = JsonManager.readJsonFile(this.path);
        return indexOf(records, getUniqueId(challenge, authorEmail)) >= 0;
    }

    @Override
    public List<Submission> getChallengeSubmissions(Challenge challenge) {
        JSONArray records = JsonManager.readJsonFile(this.path);
        String challengeId = getChallengeId(challenge);
        List<Submission> submissions = new ArrayList<>();

        for (int i = 0; i < records.length(); i++) {
            JSONObject obj = records.getJSONObject(i);
            if (obj.optString(CHALLENGE_ID_FIELD).equals(challengeId)) {
                submissions.add(parseJson(obj, challenge));
            }
        }

        return submissions;
    }

    @Override
    public List<Submission> getArtistSubmissions(String authorEmail) {
        JSONArray records = JsonManager.readJsonFile(this.path);
        List<Submission> submissions = new ArrayList<>();

        for (int i = 0; i < records.length(); i++) {
            JSONObject obj = records.getJSONObject(i);
            if (isAuthoredBy(obj.optString(ID_FIELD), authorEmail)) {
                submissions.add(parseJson(obj, getChallengeFromId(obj.optString(CHALLENGE_ID_FIELD))));
            }
        }

        return submissions;
    }

    @Override
    public void save(Submission s) {
        JSONArray records = JsonManager.readJsonFile(this.path);
        String id = getUniqueId(s);
        int index = indexOf(records, id);

        if (index >= 0) {
            records.put(index, toJson(id, s));
        } else {
            records.put(toJson(id, s));
        }

        JsonManager.writeJsonFile(records, this.path);
    }

    //posizione del record con quell'id, -1 se non c'è
    private int indexOf(JSONArray records, String id) {
        for (int i = 0; i < records.length(); i++) {
            if (records.getJSONObject(i).optString(ID_FIELD).equals(id)) {
                return i;
            }
        }
        return -1;
    }

    //la sfida arriva dal chiamante (tutte le query sono "per sfida"): niente dipendenza circolare con ChallengeDAO
    private Submission parseJson(JSONObject obj, Challenge challenge) {
        try {
            return new Submission(challenge, this.artworkDAO.getArtworkFromId(obj.getString(ARTWORK_ID_FIELD)));
        } catch (JSONException e) {
            throw new DAOException("Invalid submission record: " + obj, e);
        }
    }

    private JSONObject toJson(String id, Submission s) {
        JSONObject obj = new JSONObject();
        obj.put(ID_FIELD, id);
        obj.put(CHALLENGE_ID_FIELD, getChallengeId(s.whichChallenge())); //solo le chiavi, mai le entity
        obj.put(ARTWORK_ID_FIELD, this.artworkDAO.getUniqueId(s.whichArtwork()));
        return obj;
    }
}