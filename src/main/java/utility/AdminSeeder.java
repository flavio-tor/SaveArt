package utility;

import dao.auth.AuthDAO;
import dao.factories.DAOFactory;
import model.Admin;
import model.Credential;
import model.Gender;

//l'admin non si registra: viene creato all'avvio se la persistenza non lo contiene ancora
public final class AdminSeeder {

    private AdminSeeder() {}

    public static void seed(DAOFactory factory) {
        String email = ConfigManager.getProperty("demo.admin");
        AuthDAO authDAO = factory.getAuthDAO();
        if (!authDAO.isAdminAlreadyRegistered(email)) {
            factory.getAdminDAO().save(new Admin("Ada", "Lovelace", email, Gender.FEMALE));
            //demo.password è già cifrata
            authDAO.registerAdmin(new Credential(email, ConfigManager.getProperty("demo.password")));
        }
    }
}