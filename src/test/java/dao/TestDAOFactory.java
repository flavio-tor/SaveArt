package dao;

import dao.factories.DAOFactory;
import dao.factories.DAOFactoryCsv;
import dao.factories.DAOFactoryDemo;
import dao.factories.DAOFactoryJson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import utility.ConfigManager;

import java.util.Locale;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

// Person in charge: Flavio Torcolini
class TestDAOFactory {

    @Test
    void testGetInstanceFollowsConfig() {

        String type = ConfigManager.getProperty("persistence.type", "JSON").toUpperCase(Locale.ROOT); //CSV, DEMO

        Class<?> expected = switch (type) {
            case "CSV" -> DAOFactoryCsv.class;
            case "DEMO" -> DAOFactoryDemo.class;
            default -> DAOFactoryJson.class;
        };

        Class<?> output = DAOFactory.getInstance().getClass();

        assertEquals(expected, output);

    }

    @ParameterizedTest
    @MethodSource("dao.FactoriesProvider#allPersistence")
    void testEachDAOIsCreatedOnce(Supplier<DAOFactory> factory) {

        DAOFactory daoFactory = factory.get();

        assertNotNull(daoFactory.getSubmissionDAO()); //crea a cascata Challenge, Admin, Artwork e Artist

        assertSame(daoFactory.getArtistDAO(), daoFactory.getArtistDAO());
        assertSame(daoFactory.getAdminDAO(), daoFactory.getAdminDAO());
        assertSame(daoFactory.getAuthDAO(), daoFactory.getAuthDAO());
        assertSame(daoFactory.getArtworkDAO(), daoFactory.getArtworkDAO());
        assertSame(daoFactory.getChallengeDAO(), daoFactory.getChallengeDAO());
        assertSame(daoFactory.getSubmissionDAO(), daoFactory.getSubmissionDAO());

    }
}