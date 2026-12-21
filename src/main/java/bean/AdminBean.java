package bean;

public class AdminBean extends UserBean {

    public AdminBean(String name, String surname, String email, String gender, String password) {
        super(name, surname, email, gender, password);
    }

    public AdminBean(String email, String password) {
        super(email, password);
    }
}