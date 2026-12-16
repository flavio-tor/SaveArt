package utility;

import exception.DAOException;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigManager {

    private static Properties properties; //static poiché verrà solo letta

    private ConfigManager() {}

    private static synchronized Properties properties() {
        if (properties == null) { //config.properties viene letto solo alla prima chiamata
            Properties prop = new Properties();
            try (InputStream is = new FileInputStream("config.properties")) {
                prop.load(is);
            } catch (IOException e) {
                throw new DAOException("Couldn't read properties file", e); //exception wrapping
            }
            properties = prop;
        }
        return properties; //una volta letto viene mantenuto in questa variabile (per evitare continui accesso I/O)
    }

    public static String getProperty(String key) {
        return properties().getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        return properties().getProperty(key, defaultValue);
    }
}