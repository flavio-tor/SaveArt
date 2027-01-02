package view.login;

import bean.AdminBean;
import bean.ArtistBean;
import controller.LoginController;
import exception.ControllerLogicException;
import utility.enums.Screen;
import view.Navigator;

//controller grafico: la logica comune a CLI e GUI
public abstract class LoginGraphicController {

    protected final Navigator navigator;
    private final LoginController loginController = new LoginController();

    protected LoginGraphicController(Navigator navigator) {
        this.navigator = navigator;
    }

    protected void loginArtist(String email, String password) {
        try {
            this.navigator.setSession(this.loginController.artistLogin(new ArtistBean(email, password)));
            this.navigator.goTo(Screen.ARTIST_DASHBOARD);
        } catch (ControllerLogicException | IllegalArgumentException e) {
            this.navigator.showError(e.getMessage());
        }
    }

    protected void loginAdmin(String email, String password) {
        try {
            this.navigator.setSession(this.loginController.adminLogin(new AdminBean(email, password)));
            this.navigator.goTo(Screen.ADMIN_DASHBOARD);
        } catch (ControllerLogicException | IllegalArgumentException e) {
            this.navigator.showError(e.getMessage());
        }
    }

    protected void loginWithGoogle() {
        this.navigator.showInfo("Not implemented yet");
    }

    protected void signUp() {
        this.navigator.goTo(Screen.ARTIST_REGISTRATION);
    }

    protected void closeApp() {
        this.navigator.close();
    }

    public abstract void start();
}