package dao.admin;

import exception.DAOException;
import model.Admin;
import model.Gender;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import utility.ConfigManager;
import utility.JsonManager;

public class AdminDAOJson extends AdminDAO {

    private static final String EMAIL_FIELD = "email";
    private static final String NAME_FIELD = "name";
    private static final String SURNAME_FIELD = "surname";
    private static final String GENDER_FIELD = "gender";

    private final String path;

    public AdminDAOJson() {
        this.path = ConfigManager.getProperty("json.path") + "admins.json";
    }

    @Override
    protected Admin retrieveAdminByEmail(String email) {
        JSONArray admins = JsonManager.readJsonFile(this.path);

        for (int i = 0; i < admins.length(); i++) {
            JSONObject obj = admins.getJSONObject(i);
            if (obj.optString(EMAIL_FIELD).equals(email)) {
                return parseJson(obj);
            }
        }

        throw new DAOException("Couldn't find admin with email: " + email);
    }

    @Override
    protected void saveToPersistency(Admin a) {
        JSONArray admins = JsonManager.readJsonFile(this.path);
        boolean found = false;

        for (int i = 0; i < admins.length(); i++) {
            if (admins.getJSONObject(i).optString(EMAIL_FIELD).equals(a.getEmail())) {
                admins.put(i, toJson(a));
                found = true;
                break;
            }
        }

        if (!found) {
            admins.put(toJson(a));
        }

        JsonManager.writeJsonFile(admins, this.path);
    }

    private Admin parseJson(JSONObject obj) {
        try {
            return new Admin(
                    obj.getString(NAME_FIELD),
                    obj.getString(SURNAME_FIELD),
                    obj.getString(EMAIL_FIELD),
                    Gender.valueOf(obj.getString(GENDER_FIELD))
            );
        } catch (IllegalArgumentException | JSONException e) {
            throw new DAOException("Invalid admin record: " + obj, e);
        }
    }

    private JSONObject toJson(Admin a) {
        JSONObject obj = new JSONObject();
        obj.put(EMAIL_FIELD, a.getEmail());
        obj.put(NAME_FIELD, a.getName());
        obj.put(SURNAME_FIELD, a.getSurname());
        obj.put(GENDER_FIELD, a.getGender().name());
        return obj;
    }
}