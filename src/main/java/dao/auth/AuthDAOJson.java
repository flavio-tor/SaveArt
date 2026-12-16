package dao.auth;

import exception.DAOException;
import model.Credential;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import utility.ConfigManager;
import utility.JsonManager;

public class AuthDAOJson extends AuthDAO {

    private static final String EMAIL_FIELD = "email";
    private static final String PASSWORD_FIELD = "cryptPassword";

    private final String artistsFile;
    private final String adminsFile;

    public AuthDAOJson() {
        String basePath = ConfigManager.getProperty("json.path");
        this.artistsFile = basePath + "artists_creds.json";
        this.adminsFile = basePath + "admins_creds.json";
    }

    @Override
    public Credential getArtistCredential(String email) {
        return getCredential(email, this.artistsFile);
    }

    @Override
    public Credential getAdminCredential(String email) {
        return getCredential(email, this.adminsFile);
    }

    @Override
    public boolean isArtistAlreadyRegistered(String email) {
        return indexOf(JsonManager.readJsonFile(this.artistsFile), email) >= 0;
    }

    @Override
    public boolean isAdminAlreadyRegistered(String email) {
        return indexOf(JsonManager.readJsonFile(this.adminsFile), email) >= 0;
    }

    @Override
    protected void saveArtistCredential(Credential credential) {
        append(credential, this.artistsFile);
    }

    @Override
    protected void saveAdminCredential(Credential credential) {
        append(credential, this.adminsFile);
    }

    private Credential getCredential(String email, String file) {
        JSONArray credentials = JsonManager.readJsonFile(file);
        int index = indexOf(credentials, email);

        if (index < 0) {
            throw new DAOException("No credentials found for this email: " + email);
        }

        return parseJson(credentials.getJSONObject(index));
    }

    private void append(Credential credential, String file) {
        JSONArray credentials = JsonManager.readJsonFile(file);

        JSONObject obj = new JSONObject();
        obj.put(EMAIL_FIELD, credential.getEmail());
        obj.put(PASSWORD_FIELD, credential.getCryptPassword());
        credentials.put(obj);

        JsonManager.writeJsonFile(credentials, file);
    }

    //posizione del record con quella email, -1 se non c'è
    private int indexOf(JSONArray credentials, String email) {
        for (int i = 0; i < credentials.length(); i++) {
            if (credentials.getJSONObject(i).optString(EMAIL_FIELD).equals(email)) {
                return i;
            }
        }
        return -1;
    }

    private Credential parseJson(JSONObject obj) {
        try {
            return new Credential(obj.getString(EMAIL_FIELD), obj.getString(PASSWORD_FIELD));
        } catch (IllegalArgumentException | JSONException e) {
            throw new DAOException("Invalid credential record: " + obj, e);
        }
    }
}