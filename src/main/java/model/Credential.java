package model;

import utility.EmailChecker;

public class Credential {
    private final String email;
    private final String cryptPassword; //password cifrata

    public Credential(String email, String cryptPassword) {
        if (!EmailChecker.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        this.email = email;
        this.cryptPassword = cryptPassword;
    }

    public String getEmail() { return email; }
    public String getCryptPassword() { return cryptPassword; }
}
