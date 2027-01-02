package view.login;

import view.Navigator;

import java.util.Scanner;

public class LoginGraphicControllerCLI extends LoginGraphicController {

    private final Scanner scanner;

    public LoginGraphicControllerCLI(Navigator navigator, Scanner scanner) {
        super(navigator);
        this.scanner = scanner;
    }

    @Override
    public void start() {
        System.out.println();
        System.out.println("=== SaveArt - Login ===");
        System.out.println("[1] Artist login");
        System.out.println("[2] Admin login");
        System.out.println("[3] Artist registration");
        System.out.println("[4] Login with Google");
        System.out.println("[5] Exit");
        System.out.print("> ");

        switch (this.scanner.nextLine().trim()) {
            case "1" -> loginArtist(ask("Email: "), ask("Password: "));
            case "2" -> loginAdmin(ask("Email: "), ask("Password: "));
            case "3" -> signUp();
            case "4" -> loginWithGoogle();
            case "5" -> closeApp();
            default -> this.navigator.showError("Invalid choice");
        }
    }

    private String ask(String label) {
        System.out.print(label);
        return this.scanner.nextLine().trim();
    }
}