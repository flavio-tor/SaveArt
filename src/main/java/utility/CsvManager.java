package utility;

import exception.DAOException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class CsvManager {

    private CsvManager() {}

    public static void initCsvFile(String path) throws IOException { //inizializzazione del file
        File file = new File(path);
        if (!file.exists()) {
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                Files.createDirectories(parentDir.toPath());
            }

            if (!file.createNewFile()) {
                throw new IOException("Failed to create CSV File: " + path);
            }
        }
    }

    //codifica percentuale (percent-encoding) dei caratteri "strutturali" utilizzati come separatori dai DAO CSV

    public static String escape(String value) {

        if (value == null) { return ""; }

        //'%' deve essere codificato per primo in modo che anche le sequenze critiche come "%2C" rimangano
        //sempre reversibili
        return value
                .replace("%", "%25")
                .replace(",", "%2C") //la virgola (separatore di campo)
                .replace(";", "%3B") //il punto e virgola e i due punti (separatori di elenchi e di coppie chiave/valore)
                .replace(":", "%3A")
                .replace("\r", "%0D") //interruzioni di riga (ogni record CSV occupa una sola riga)
                .replace("\n", "%0A");
    }

    public static String unescape(String value) {
        if (value == null) {
            return "";
        }
        //'%' deve essere decodificato per ultimo (ordine inverso rispetto all'escape)
        return value
                .replace("%0A", "\n")
                .replace("%0D", "\r")
                .replace("%3A", ":")
                .replace("%3B", ";")
                .replace("%2C", ",")
                .replace("%25", "%");
    }
}