package dao;

import dao.factories.DAOFactory;
import dao.factories.DAOFactoryCsv;
import dao.factories.DAOFactoryDemo;
import dao.factories.DAOFactoryJson;

import java.util.function.Supplier;
import java.util.stream.Stream;

//fornisce ai test parametrizzati le factory da provare (non è una classe di test)
final class FactoriesProvider {

    private FactoriesProvider() {}

    static Stream<Supplier<DAOFactory>> filePersistence() {
        return Stream.<Supplier<DAOFactory>>of(DAOFactoryJson::new, DAOFactoryCsv::new);
    }

    static Stream<Supplier<DAOFactory>> allPersistence() {
        return Stream.<Supplier<DAOFactory>>of(DAOFactoryJson::new, DAOFactoryCsv::new, DAOFactoryDemo::new);
    }
}