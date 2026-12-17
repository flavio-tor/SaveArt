package utility;

import exception.DAOException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class CsvManager {

    public static final String CSV_SEPARATOR = ","; //costante condivisa

    private CsvManager() {}

    public static void initCsvFile(String path) {
        File file = new File(path);
        if (file.exists()) {
            return;
        }

        try {
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                Files.createDirectories(parentDir.toPath());
            }

            if (!file.createNewFile()) {
                throw new IOException("Failed to create CSV File: " + path);
            }
        } catch (IOException e) {
            throw new DAOException("Can't initialize csv file " + path, e);
        }
    }

    //tutte le righe non vuote del file
    public static List<String> readLines(String path) {
        try {
            List<String> lines = new ArrayList<>();
            for (String line : Files.readAllLines(Path.of(path))) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
            return lines;
        } catch (IOException e) {
            throw new DAOException("Couldn't read csv file " + path, e);
        }
    }

    public static void writeLines(String path, List<String> lines) {
        try {
            Files.write(Path.of(path), lines);
        } catch (IOException e) {
            throw new DAOException("Couldn't write csv file " + path, e);
        }
    }

    //divide la riga nei campi e controlla che ce ne siano almeno minFields
    public static String[] splitRow(String line, int minFields) {
        String[] fields = line.split(CSV_SEPARATOR, -1); //così preservo
        if (fields.length < minFields) {
            throw new DAOException("Invalid csv line: " + line);
        }
        return fields;
    }

    //sostituisce la riga che ha quella chiave nel campo keyField, oppure aggiunge la riga in coda
    public static void saveRow(String path, int keyField, String key, String newRow) {
        List<String> lines = new ArrayList<>();
        boolean found = false;

        for (String line : readLines(path)) {
            if (splitRow(line, keyField + 1)[keyField].equals(key)) {
                lines.add(newRow);
                found = true;
            } else {
                lines.add(line);
            }
        }

        if (!found) {
            lines.add(newRow);
        }

        writeLines(path, lines);
    }

    //codifica percentuale (percent-encoding) dei caratteri "strutturali" utilizzati come separatori dai DAO CSV
    //Solo il testo libero viene sottoposto a escape (nomi, titoli, percorsi); le chiavi e le date non lo sono mai.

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

// TODO: validate maximum length of the challenge theme before saving