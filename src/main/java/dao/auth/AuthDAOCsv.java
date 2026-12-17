package dao.auth;

import exception.DAOException;
import model.Credential;
import utility.ConfigManager;
import utility.CsvManager;

//TODO verifica se corretto dopo modifica CsvManager

public class AuthDAOCsv extends AuthDAO {

    /*
    Struttura (un file per ruolo):
    email,cryptPassword
     */

    private static final int EMAIL_FIELD = 0;
    private static final int PASSWORD_FIELD = 1;
    private static final int NUM_FIELDS = 2;

    private final String artistsFile;
    private final String adminsFile;

    public AuthDAOCsv() {
        String basePath = ConfigManager.getProperty("csv.path");
        this.artistsFile = basePath + "artists_creds.csv";
        this.adminsFile = basePath + "admins_creds.csv";

        CsvManager.initCsvFile(this.artistsFile);
        CsvManager.initCsvFile(this.adminsFile);
    }

    @Override
    public Credential getArtistCredential(String email) {
        return getCredential(email, this.artistsFile);
    }

    @Override
    public Credential getAdminCredential(String email) {
        return getCredential(email, this.adminsFile);
    }

    @Override
    public boolean isArtistAlreadyRegistered(String email) {
        return !findLine(email, this.artistsFile).isEmpty();
    }

    @Override
    public boolean isAdminAlreadyRegistered(String email) {
        return !findLine(email, this.adminsFile).isEmpty();
    }

    @Override
    protected void saveArtistCredential(Credential credential) {
        saveCredential(credential, this.artistsFile);
    }

    @Override
    protected void saveAdminCredential(Credential credential) {
        saveCredential(credential, this.adminsFile);
    }

    // la riga con quella email, "" se non c'è
    private String findLine(String email, String file) {
        for (String line : CsvManager.readLines(file)) {
            if (CsvManager.splitRow(line, NUM_FIELDS)[EMAIL_FIELD].equals(email)) {
                return line;
            }
        }
        return "";
    }

    private Credential getCredential(String email, String file) {
        String line = findLine(email, file);

        if (line.isEmpty()) {
            throw new DAOException("No credentials found for this email: " + email);
        }

        return parseRow(CsvManager.splitRow(line, NUM_FIELDS), line);
    }

    private Credential parseRow(String[] fields, String line) {
        try {
            return new Credential(fields[EMAIL_FIELD], CsvManager.unescape(fields[PASSWORD_FIELD]));
        } catch (IllegalArgumentException e) {
            throw new DAOException("Invalid csv line: " + line, e);
        }
    }

    private void saveCredential(Credential credential, String file) {
        String row = String.join(CsvManager.CSV_SEPARATOR,
                credential.getEmail(),
                CsvManager.escape(credential.getCryptPassword())); //la password cifrata può contenere virgole

        CsvManager.saveRow(file, EMAIL_FIELD, credential.getEmail(), row);
    }
}