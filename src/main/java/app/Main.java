package app;

import dao.factories.DAOFactory;
import exception.DAOException;
import utility.AdminSeeder;

public class Main {
    public static void main(String[] args) {
        try {
            AdminSeeder.seed(DAOFactory.getInstance());
            System.out.println("SaveArt ready");
        } catch (DAOException e) {
            System.err.println("Startup failed: " + e.getMessage());
        }
    }
}