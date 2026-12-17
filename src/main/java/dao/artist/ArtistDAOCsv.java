package dao.artist;

import exception.DAOException;
import model.Artist;
import model.Gender;
import utility.ConfigManager;
import utility.CsvManager;

//TODO verifica se corretto dopo modifica CsvManager

public class ArtistDAOCsv extends ArtistDAO {

    /*
    Struttura:
    email,nome,cognome,genere,nomeDarte
     */

    private static final int EMAIL_FIELD = 0;
    private static final int NAME_FIELD = 1;
    private static final int SURNAME_FIELD = 2;
    private static final int GENDER_FIELD = 3;
    private static final int ARTIST_NAME_FIELD = 4;
    private static final int NUM_FIELDS = 5;

    private final String path;

    public ArtistDAOCsv() {
        this.path = ConfigManager.getProperty("csv.path") + "artists.csv";
        CsvManager.initCsvFile(this.path);
    }

    @Override
    protected Artist retrieveArtistByEmail(String email) {
        for (String line : CsvManager.readLines(this.path)) {
            String[] fields = CsvManager.splitRow(line, NUM_FIELDS);
            if (fields[EMAIL_FIELD].equals(email)) {
                return parseRow(fields, line);
            }
        }

        throw new DAOException("Couldn't find artist with email: " + email);
    }

    @Override
    protected void saveToPersistency(Artist a) {
        CsvManager.saveRow(this.path, EMAIL_FIELD, a.getEmail(), toCsvRow(a));
    }

    private Artist parseRow(String[] fields, String line) {
        try {
            return new Artist(
                    CsvManager.unescape(fields[NAME_FIELD]),
                    CsvManager.unescape(fields[SURNAME_FIELD]),
                    fields[EMAIL_FIELD],
                    Gender.valueOf(fields[GENDER_FIELD]),
                    CsvManager.unescape(fields[ARTIST_NAME_FIELD])
            );
        } catch (IllegalArgumentException e) {
            // Gender non valido o email non valida (controllo di User)
            throw new DAOException("Invalid csv line: " + line, e);
        }
    }

    private String toCsvRow(Artist a) {
        return String.join(CsvManager.CSV_SEPARATOR,
                a.getEmail(),
                CsvManager.escape(a.getName()),
                CsvManager.escape(a.getSurname()),
                a.getGender().name(),
                CsvManager.escape(a.getArtistName()));
    }
}