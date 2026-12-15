package dao.artist;

import exception.DAOException;
import model.Artist;
import model.Gender;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import utility.ConfigManager;
import utility.JsonManager;

public class ArtistDAOJson extends ArtistDAO {

    private static final String EMAIL_FIELD = "email";
    private static final String NAME_FIELD = "name";
    private static final String SURNAME_FIELD = "surname";
    private static final String GENDER_FIELD = "gender";
    private static final String ARTIST_NAME_FIELD = "artistName";

    private final String path;

    public ArtistDAOJson() {
        this.path = ConfigManager.getProperty("json.path") + "artists.json";
    }

    @Override
    protected Artist retrieveArtistByEmail(String email) {
        JSONArray artists = JsonManager.readJsonFile(this.path);

        for (int i = 0; i < artists.length(); i++) {
            JSONObject obj = artists.getJSONObject(i);
            if (obj.optString(EMAIL_FIELD).equals(email)) {
                return parseJson(obj);
            }
        }

        throw new DAOException("Couldn't find artist with email: " + email);
    }

    @Override
    protected void saveToPersistency(Artist a) {
        JSONArray artists = JsonManager.readJsonFile(this.path);
        boolean found = false;

        for (int i = 0; i < artists.length(); i++) {
            if (artists.getJSONObject(i).optString(EMAIL_FIELD).equals(a.getEmail())) {
                artists.put(i, toJson(a));
                found = true;
                break;
            }
        }

        if (!found) {
            artists.put(toJson(a));
        }

        JsonManager.writeJsonFile(artists, this.path);
    }

    private Artist parseJson(JSONObject obj) {
        try {
            return new Artist(
                    obj.getString(NAME_FIELD),
                    obj.getString(SURNAME_FIELD),
                    obj.getString(EMAIL_FIELD),
                    Gender.valueOf(obj.getString(GENDER_FIELD)),
                    obj.getString(ARTIST_NAME_FIELD)
            );
        } catch (IllegalArgumentException | JSONException e) {
            // Gender non valido, email non valida (User) o campo mancante
            throw new DAOException("Invalid artist record: " + obj, e);
        }
    }

    private JSONObject toJson(Artist a) {
        JSONObject obj = new JSONObject();
        obj.put(EMAIL_FIELD, a.getEmail());
        obj.put(NAME_FIELD, a.getName());
        obj.put(SURNAME_FIELD, a.getSurname());
        obj.put(GENDER_FIELD, a.getGender().name());
        obj.put(ARTIST_NAME_FIELD, a.getArtistName());
        return obj;
    }
}