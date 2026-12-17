package dao.admin;

import exception.DAOException;
import model.Admin;
import model.Gender;
import utility.ConfigManager;
import utility.CsvManager;

//TODO verifica se corretto dopo modifica CsvManager

public class AdminDAOCsv extends AdminDAO {

    /*
    Struttura:
    email,nome,cognome,genere
     */

    private static final int EMAIL_FIELD = 0;
    private static final int NAME_FIELD = 1;
    private static final int SURNAME_FIELD = 2;
    private static final int GENDER_FIELD = 3;
    private static final int NUM_FIELDS = 4;

    private final String path;

    public AdminDAOCsv() {
        this.path = ConfigManager.getProperty("csv.path") + "admins.csv";
        CsvManager.initCsvFile(this.path);
    }

    @Override
    protected Admin retrieveAdminByEmail(String email) {
        for (String line : CsvManager.readLines(this.path)) {
            String[] fields = CsvManager.splitRow(line, NUM_FIELDS);
            if (fields[EMAIL_FIELD].equals(email)) {
                return parseRow(fields, line);
            }
        }

        throw new DAOException("Couldn't find admin with email: " + email);
    }

    @Override
    protected void saveToPersistency(Admin a) {
        CsvManager.saveRow(this.path, EMAIL_FIELD, a.getEmail(), toCsvRow(a));
    }

    private Admin parseRow(String[] fields, String line) {
        try {
            return new Admin(
                    CsvManager.unescape(fields[NAME_FIELD]),
                    CsvManager.unescape(fields[SURNAME_FIELD]),
                    fields[EMAIL_FIELD],
                    Gender.valueOf(fields[GENDER_FIELD])
            );
        } catch (IllegalArgumentException e) {
            throw new DAOException("Invalid csv line: " + line, e);
        }
    }

    private String toCsvRow(Admin a) {
        return String.join(CsvManager.CSV_SEPARATOR,
                a.getEmail(),
                CsvManager.escape(a.getName()),
                CsvManager.escape(a.getSurname()),
                a.getGender().name());
    }
}