package view.signup;

import bean.ArtistBean;
import controller.LoginController;
import exception.ControllerLogicException;
import utility.enums.Screen;
import view.Navigator;

public abstract class ArtistRegistrationGraphicController {

    protected final Navigator navigator;
    private final LoginController loginController = new LoginController();

    protected ArtistRegistrationGraphicController(Navigator navigator) {
        this.navigator = navigator;
    }

    protected void register(String name, String surname, String email, String gender, String password,
                            String artistName) {
        try {
            ArtistBean bean = new ArtistBean(name, surname, email, gender, password, artistName);
            this.navigator.setSession(this.loginController.artistRegistration(bean));
            this.navigator.showInfo("Registration successful, welcome " + bean.getName() + "!");
            this.navigator.goTo(Screen.ARTIST_DASHBOARD);
        } catch (ControllerLogicException | IllegalArgumentException e) {
            this.navigator.showError(e.getMessage());
            backToLogin();
        }
    }

    protected void backToLogin() {
        this.navigator.goTo(Screen.LOGIN);
    }

    public abstract void start();
}