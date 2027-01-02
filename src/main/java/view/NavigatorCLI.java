package view;

import utility.enums.Screen;
import view.login.LoginGraphicControllerCLI;
import view.signup.ArtistRegistrationGraphicControllerCLI;

import java.util.Scanner;

public class NavigatorCLI extends Navigator {

    //un solo Scanner su System.in, condiviso da tutte le schermate
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void startUp() {
        goTo(Screen.LOGIN);
        //ogni schermata sceglie la successiva e ritorna: lo stack non cresce
        while (getCurrentScreen() != null) {
            showCurrentScreen();
        }
    }

    private void showCurrentScreen() {
        switch (getCurrentScreen()) {
            case LOGIN -> new LoginGraphicControllerCLI(this, this.scanner).start();
            case ARTIST_REGISTRATION -> new ArtistRegistrationGraphicControllerCLI(this, this.scanner).start();
            default -> { //schermate dei prossimi passi
                showInfo("Not implemented yet");
                logout();
            }
        }
    }

    @Override
    public void showError(String message) {
        System.out.println("[ERROR] " + message);
    }

    @Override
    public void showInfo(String message) {
        System.out.println("[INFO] " + message);
    }
}