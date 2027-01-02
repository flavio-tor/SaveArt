package app;

import dao.factories.DAOFactory;
import exception.DAOException;
import utility.AdminSeeder;
import view.NavigatorFactory;

public class Main {
    public static void main(String[] args) {
        try {
            AdminSeeder.seed(DAOFactory.getInstance());
            NavigatorFactory.createNavigator().startUp();
        } catch (DAOException e) {
            System.err.println("Startup failed: " + e.getMessage());
        }
    }
}