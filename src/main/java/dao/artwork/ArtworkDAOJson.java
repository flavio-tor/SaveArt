package dao.artwork;

import dao.artist.ArtistDAO;
import exception.DAOException;
import model.Artwork;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import utility.ConfigManager;
import utility.JsonManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class ArtworkDAOJson extends ArtworkDAO {

    private static final String ID_FIELD = "id";
    private static final String TITLE_FIELD = "title";
    private static final String DESCRIPTION_FIELD = "description";
    private static final String FILE_PATH_FIELD = "filePath";
    private static final String AUTHOR_EMAIL_FIELD = "authorEmail";
    private static final String UPLOAD_DATE_FIELD = "uploadDate";

    private final String path;
    private final ArtistDAO artistDAO; //serve per ricostruire l'autore a partire dalla sua email

    public ArtworkDAOJson(ArtistDAO artistDAO) {
        this.path = ConfigManager.getProperty("json.path") + "artworks.json";
        this.artistDAO = artistDAO;
    }

    @Override
    public Artwork getArtworkFromId(String id) {
        JSONArray artworks = JsonManager.readJsonFile(this.path);

        for (int i = 0; i < artworks.length(); i++) {
            JSONObject obj = artworks.getJSONObject(i);
            if (obj.optString(ID_FIELD).equals(id)) {
                return parseJson(obj);
            }
        }

        throw new DAOException("Couldn't find artwork with id: " + id);
    }

    @Override
    public void save(Artwork a) {
        JSONArray artworks = JsonManager.readJsonFile(this.path);
        String id = getUniqueId(a);
        boolean found = false;

        for (int i = 0; i < artworks.length(); i++) {
            if (artworks.getJSONObject(i).optString(ID_FIELD).equals(id)) {
                artworks.put(i, toJson(id, a));
                found = true;
                break;
            }
        }

        if (!found) {
            artworks.put(toJson(id, a));
        }

        JsonManager.writeJsonFile(artworks, this.path);
    }

    private Artwork parseJson(JSONObject obj) {
        try {
            return new Artwork(
                    obj.getString(TITLE_FIELD),
                    obj.optString(DESCRIPTION_FIELD, ""), //se la descrizione era null la chiave non è stata scritta
                    obj.getString(FILE_PATH_FIELD),
                    this.artistDAO.getArtistByEmail(obj.getString(AUTHOR_EMAIL_FIELD)),
                    LocalDateTime.parse(obj.getString(UPLOAD_DATE_FIELD))
            );
        } catch (IllegalArgumentException | DateTimeParseException | JSONException e) {
            throw new DAOException("Invalid artwork record: " + obj, e);
        }
    }

    private JSONObject toJson(String id, Artwork a) {
        JSONObject obj = new JSONObject();
        obj.put(ID_FIELD, id); //la chiave si salva così com'è
        obj.put(TITLE_FIELD, a.getTitle());
        obj.put(DESCRIPTION_FIELD, a.getDescription()); //se è null org.json non scrive la chiave
        obj.put(FILE_PATH_FIELD, a.getFilePath());
        obj.put(AUTHOR_EMAIL_FIELD, a.whoIsAuthor().getEmail()); //solo la chiave dell'autore
        obj.put(UPLOAD_DATE_FIELD, a.getUploadDate().toString());
        return obj;
    }
}