package view.signup;

import view.Navigator;

import java.util.Scanner;

public class ArtistRegistrationGraphicControllerCLI extends ArtistRegistrationGraphicController {

    private final Scanner scanner;

    public ArtistRegistrationGraphicControllerCLI(Navigator navigator, Scanner scanner) {
        super(navigator);
        this.scanner = scanner;
    }

    @Override
    public void start() {
        System.out.println();
        System.out.println("=== Artist registration ===");
        String name = ask("Name: ");
        String surname = ask("Surname: ");
        String gender = askGender();
        String email = ask("Email: ");
        String password = ask("Password: ");
        String artistName = ask("Artist name: ");

        register(name, surname, email, gender, password, artistName);
    }

    private String askGender() {
        while (true) {
            switch (ask("Gender [1] Male [2] Female [3] Not specified: ")) {
                case "1" -> {
                    return "MALE";
                }
                case "2" -> {
                    return "FEMALE";
                }
                case "3" -> {
                    return "NOT_SPECIFIED";
                }
                default -> this.navigator.showError("Invalid choice");
            }
        }
    }

    private String ask(String label) {
        System.out.print(label);
        return this.scanner.nextLine().trim();
    }
}