package bean;

import utility.EmailChecker;

public abstract class UserBean {

    private String name;
    private String surname;
    private String email;
    private String gender;
    private String password;

    //registrazione: tutti i dati
    protected UserBean(String name, String surname, String email, String gender, String password) {
        this.name = requireNotBlank(name, "Name");
        this.surname = requireNotBlank(surname, "Surname");
        this.email = requireEmail(email);
        this.gender = requireNotBlank(gender, "Gender");
        this.password = password; //la controlla il LoginController: nei bean in uscita è vuota
    }

    //login: bastano email e password, il resto lo riempie il LoginController
    protected UserBean(String email, String password) {
        this.email = requireEmail(email);
        this.password = requireNotBlank(password, "Password");
    }

    protected static String requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " can't be empty");
        }
        return value;
    }

    private static String requireEmail(String email) {
        if (!EmailChecker.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        return email;
    }

    public String getName() { return name; }
    //public void setName(String name) { this.name = name; }
    public void setName(String name) { this.name = requireNotBlank(name, "Name"); }

    public String getSurname() { return surname; }
    //public void setSurname(String surname) { this.surname = surname; }
    public void setSurname(String surname) { this.surname = requireNotBlank(surname, "Surname"); }

    public String getEmail() { return email; }
    //public void setEmail(String email) { this.email = email; }
    public void setEmail(String email) { this.email = requireEmail(email); }

    public String getGender() { return gender; }
    //public void setGender(String gender) { this.gender = gender; }
    public void setGender(String gender) { this.gender = requireNotBlank(gender, "Gender"); }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    //dopo il login la password non deve restare nel bean che gira tra le schermate
    public void clearPassword() { this.password = ""; }

}