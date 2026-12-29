package controller;

import bean.ArtistBean;
import bean.SessionBean;
import dao.factories.DAOFactoryDemo;
import exception.ControllerLogicException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utility.ConfigManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Persona in carica: Flavio Torcolini
class TestLoginController {

    private LoginController controller;

    @BeforeEach
    void setUp() {
        //DEMO: ogni factory parte da zero in memoria, quindi i test sono indipendenti
        this.controller = new LoginController(new DAOFactoryDemo());
    }

    @Test
    void testRegistrationThenLogin() {
        this.controller.artistRegistration(
                new ArtistBean("Anna", "Verdi", "anna@test.it", "FEMALE", "secret", "AnnaArt"));

        SessionBean session = this.controller.artistLogin(new ArtistBean("anna@test.it", "secret"));

        assertEquals("AnnaArt", session.getArtist().getArtistName());
        assertEquals("", session.getArtist().getPassword());
    }

    @Test
    void testWrongPassword() {
        ArtistBean bean = new ArtistBean(ConfigManager.getProperty("demo.artist"), "wrong");

        assertThrows(ControllerLogicException.class, () -> this.controller.artistLogin(bean));
    }

    @Test
    void testEmailAlreadyUsedByAdmin() {
        ArtistBean bean = new ArtistBean("Anna", "Verdi", ConfigManager.getProperty("demo.admin"),
                "FEMALE", "secret", "AnnaArt");

        assertThrows(ControllerLogicException.class, () -> this.controller.artistRegistration(bean));
    }
}