package dao;

import dao.auth.AuthDAO;
import dao.factories.DAOFactoryDemo;
import exception.DAOException;
import model.Credential;
import org.junit.jupiter.api.Test;
import utility.ConfigManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

//Persona in carica: Flavio Torcolini
class TestAuthDAO {

    @Test
    void testRegisterArtist() {

        AuthDAO authDAO = new DAOFactoryDemo().getAuthDAO();
        Credential credential = new Credential("new.artist@test.it", "drowssap");

        authDAO.registerArtist(credential);

        assertTrue(authDAO.isArtistAlreadyRegistered("new.artist@test.it"));
        assertEquals(credential.getCryptPassword(),
                authDAO.getArtistCredential("new.artist@test.it").getCryptPassword());

    }

    @Test
    void testEmailAlreadyUsedByAnotherRole() {

        AuthDAO authDAO = new DAOFactoryDemo().getAuthDAO();

        authDAO.registerAdmin(new Credential("shared@test.it", "one"));
        Credential sameEmail = new Credential("shared@test.it", "two");

        //una email = un solo account, anche tra ruoli diversi
        assertThrows(DAOException.class, () -> authDAO.registerArtist(sameEmail));

    }

    @Test
    void testDemoAccountsAreSeeded() {

        AuthDAO authDAO = new DAOFactoryDemo().getAuthDAO();

        assertTrue(authDAO.isAdminAlreadyRegistered(ConfigManager.getProperty("demo.admin")));
        assertTrue(authDAO.isArtistAlreadyRegistered(ConfigManager.getProperty("demo.artist")));

    }
}