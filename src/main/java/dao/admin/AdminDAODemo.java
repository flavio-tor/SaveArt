package dao.admin;

import exception.DAOException;
import model.Admin;
import model.Gender;
import utility.ConfigManager;

import java.util.HashMap;
import java.util.Map;

public class AdminDAODemo extends AdminDAO {

    private final Map<String, Admin> admins = new HashMap<>();

    public AdminDAODemo() {
        Admin demoAdmin = new Admin("Ada", "Lovelace", ConfigManager.getProperty("demo.admin"), Gender.FEMALE);
        this.admins.put(demoAdmin.getEmail(), demoAdmin);
    }

    @Override
    protected Admin retrieveAdminByEmail(String email) {
        Admin admin = this.admins.get(email);

        if (admin == null) {
            throw new DAOException("Couldn't find admin with email: " + email);
        }

        return admin;
    }

    @Override
    protected void saveToPersistency(Admin a) {
        this.admins.put(a.getEmail(), a);
    }
}