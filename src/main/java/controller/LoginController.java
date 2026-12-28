package controller;

import bean.AdminBean;
import bean.ArtistBean;
import bean.SessionBean;
import dao.admin.AdminDAO;
import dao.artist.ArtistDAO;
import dao.auth.AuthDAO;
import dao.factories.DAOFactory;
import exception.ControllerLogicException;
import exception.DAOException;
import model.Admin;
import model.Artist;
import model.Credential;
import utility.BeanConverter;
import utility.PasswordEncrypter;
import utility.SessionManager;

//controller applicativo del caso d'uso "Log in" (con la registrazione dell'artista)
public class LoginController {

    private static final String WRONG_CREDENTIALS = "Wrong email or password";
    private static final String UNAVAILABLE = "Service unavailable, please try again";

    private final AuthDAO authDAO;
    private final ArtistDAO artistDAO;
    private final AdminDAO adminDAO;

    public LoginController() {
        this(DAOFactory.getInstance());
    }

    LoginController(DAOFactory factory) { //usato dai test per scegliere la persistenza
        this.authDAO = factory.getAuthDAO();
        this.artistDAO = factory.getArtistDAO();
        this.adminDAO = factory.getAdminDAO();
    }

    public SessionBean artistLogin(ArtistBean bean) {
        try {
            if (!this.authDAO.isArtistAlreadyRegistered(bean.getEmail())) {
                throw new ControllerLogicException(WRONG_CREDENTIALS);
            }
            checkPassword(bean.getPassword(), this.authDAO.getArtistCredential(bean.getEmail()));
            bean.clearPassword();
            return openSession(this.artistDAO.getArtistByEmail(bean.getEmail()));
        } catch (DAOException e) {
            throw new ControllerLogicException(UNAVAILABLE, e);
        }
    }

    public SessionBean adminLogin(AdminBean bean) {
        try {
            if (!this.authDAO.isAdminAlreadyRegistered(bean.getEmail())) {
                throw new ControllerLogicException(WRONG_CREDENTIALS);
            }
            checkPassword(bean.getPassword(), this.authDAO.getAdminCredential(bean.getEmail()));
            bean.clearPassword();
            return openSession(this.adminDAO.getAdminByEmail(bean.getEmail()));
        } catch (DAOException e) {
            throw new ControllerLogicException(UNAVAILABLE, e);
        }
    }

    public SessionBean artistRegistration(ArtistBean bean) {
        String password = bean.getPassword();
        if (password == null || password.isBlank()) {
            throw new ControllerLogicException("Password can't be empty");
        }
        try {
            if (this.authDAO.isArtistAlreadyRegistered(bean.getEmail())
                    || this.authDAO.isAdminAlreadyRegistered(bean.getEmail())) {
                throw new ControllerLogicException("Email is already in use");
            }
            Artist artist = BeanConverter.fromBeanToArtist(bean);
            //prima l'entity, poi le credenziali: non può esistere un account senza il suo artista
            this.artistDAO.save(artist);
            this.authDAO.registerArtist(new Credential(artist.getEmail(),
                    PasswordEncrypter.encryptPassword(password)));
            bean.clearPassword();
            return openSession(artist);
        } catch (IllegalArgumentException e) {
            throw new ControllerLogicException("Invalid registration data", e);
        } catch (DAOException e) {
            throw new ControllerLogicException("Registration failed, please try again", e);
        }
    }

    public void logout(SessionBean session) {
        if (session != null) {
            SessionManager.getInstance().deleteSession(session.getId());
        }
    }

    private void checkPassword(String password, Credential credential) {
        if (!PasswordEncrypter.checkPassword(password, credential.getCryptPassword())) {
            throw new ControllerLogicException(WRONG_CREDENTIALS);
        }
    }

    private SessionBean openSession(Artist artist) {
        int id = SessionManager.getInstance().getNewSession(artist).getId();
        return new SessionBean(id, BeanConverter.fromArtistToBean(artist));
    }

    private SessionBean openSession(Admin admin) {
        int id = SessionManager.getInstance().getNewSession(admin).getId();
        return new SessionBean(id, BeanConverter.fromAdminToBean(admin));
    }
}