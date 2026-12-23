package dao.challenge;

import dao.admin.AdminDAO;
import dao.artwork.ArtworkDAO;
import exception.DAOException;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;
import model.ChallengeTag;
import model.ConcreteChallenge;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import utility.ChallengeDecoratorManager;
import utility.ConfigManager;
import utility.JsonManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ChallengeDAOJson extends ChallengeDAO {

    private static final String ID_FIELD = "id";
    private static final String THEME_FIELD = "theme";
    private static final String RULES_FIELD = "rules";
    private static final String PUBLISH_DATE_FIELD = "publishDate";
    private static final String DEADLINE_FIELD = "submissionDeadline";
    private static final String STATUS_FIELD = "status";
    private static final String ADMIN_EMAIL_FIELD = "adminEmail";
    private static final String WINNER_ID_FIELD = "winnerId";
    private static final String TAGS_FIELD = "tags";

    private final String path;
    private final AdminDAO adminDAO;
    private final ArtworkDAO artworkDAO;

    public ChallengeDAOJson(AdminDAO adminDAO, ArtworkDAO artworkDAO) {
        this.path = ConfigManager.getProperty("json.path") + "challenges.json";
        this.adminDAO = adminDAO;
        this.artworkDAO = artworkDAO;
    }

    @Override
    public Challenge getChallengeFromId(String id) {
        JSONArray challenges = JsonManager.readJsonFile(this.path);
        int index = indexOf(challenges, id);

        if (index < 0) {
            throw new DAOException("Couldn't find challenge with id: " + id);
        }

        return parseJson(challenges.getJSONObject(index));
    }

    @Override
    public List<Challenge> getAllChallenges() {
        JSONArray records = JsonManager.readJsonFile(this.path);
        List<Challenge> challenges = new ArrayList<>();

        for (int i = 0; i < records.length(); i++) {
            challenges.add(parseJson(records.getJSONObject(i)));
        }

        return challenges;
    }

    @Override
    public void save(Challenge c) {
        JSONArray challenges = JsonManager.readJsonFile(this.path);
        String id = getUniqueId(c);
        int index = indexOf(challenges, id);

        if (index >= 0) {
            challenges.put(index, toJson(id, c));
        } else {
            challenges.put(toJson(id, c));
        }

        JsonManager.writeJsonFile(challenges, this.path);
    }

    // posizione del record con quell'id, -1 se non c'è
    private int indexOf(JSONArray challenges, String id) {
        for (int i = 0; i < challenges.length(); i++) {
            if (challenges.getJSONObject(i).optString(ID_FIELD).equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private Challenge parseJson(JSONObject obj) {
        try {
            String winnerId = obj.optString(WINNER_ID_FIELD); // "" se non c'è ancora un vincitore
            Artwork winner = winnerId.isEmpty() ? null : this.artworkDAO.getArtworkFromId(winnerId);

            Challenge base = new ConcreteChallenge(
                    obj.getString(THEME_FIELD),
                    obj.optString(RULES_FIELD, ""),
                    this.adminDAO.getAdminByEmail(obj.getString(ADMIN_EMAIL_FIELD)), //solo la chiave dell'admin
                    LocalDateTime.parse(obj.getString(PUBLISH_DATE_FIELD)),
                    LocalDateTime.parse(obj.getString(DEADLINE_FIELD)),
                    ChallengeStatus.valueOf(obj.getString(STATUS_FIELD)),
                    winner
            );

            return ChallengeDecoratorManager.applyDecorators(base, parseTags(obj.getJSONArray(TAGS_FIELD)));

        } catch (IllegalArgumentException | DateTimeParseException | JSONException e) {
            // enum non valido, date non valide, invarianti del model o campo mancante
            throw new DAOException("Invalid challenge record: " + obj, e);
        }
    }

    private List<ChallengeTag> parseTags(JSONArray array) {
        List<ChallengeTag> tags = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            tags.add(ChallengeTag.valueOf(array.getString(i)));
        }
        return tags;
    }

    private JSONObject toJson(String id, Challenge c) {
        Challenge base = ChallengeDecoratorManager.unwrapChallenge(c); //si salva SOLO la sfida di base
        Artwork winner = base.whoWon();

        JSONObject obj = new JSONObject();
        obj.put(ID_FIELD, id);
        obj.put(THEME_FIELD, base.getTheme());
        obj.put(RULES_FIELD, base.getRules());
        obj.put(PUBLISH_DATE_FIELD, base.getPublishDate().toString());
        obj.put(DEADLINE_FIELD, base.getSubmissionDeadline().toString());
        obj.put(STATUS_FIELD, base.getStatus().name());
        obj.put(ADMIN_EMAIL_FIELD, base.getPublisher().getEmail());
        obj.put(WINNER_ID_FIELD, winner == null ? "" : this.artworkDAO.getUniqueId(winner));

        JSONArray tags = new JSONArray();
        for (ChallengeTag tag : ChallengeDecoratorManager.getTagsList(c)) {
            tags.put(tag.name());
        }
        obj.put(TAGS_FIELD, tags);

        return obj;
    }
}