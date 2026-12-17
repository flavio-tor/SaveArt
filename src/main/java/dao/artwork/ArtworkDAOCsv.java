package dao.artwork;

import dao.artist.ArtistDAO;
import exception.DAOException;
import model.Artwork;
import utility.ConfigManager;
import utility.CsvManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

//TODO verifica se corretto dopo modifica CsvManager

public class ArtworkDAOCsv extends ArtworkDAO {

    /*
    Struttura:
    id,title,description,filePath,authorEmail,uploadDate
    id = authorEmail~uploadDate (trattandosi di una chiave, viene salvato così com'è, senza mai ricorrere all'escape)
     */

    private static final int ID_FIELD = 0;
    private static final int TITLE_FIELD = 1;
    private static final int DESCRIPTION_FIELD = 2;
    private static final int FILE_PATH_FIELD = 3;
    private static final int AUTHOR_EMAIL_FIELD = 4;
    private static final int UPLOAD_DATE_FIELD = 5;
    private static final int NUM_FIELDS = 6;

    private final String path;
    private final ArtistDAO artistDAO;

    public ArtworkDAOCsv(ArtistDAO artistDAO) {
        this.path = ConfigManager.getProperty("csv.path") + "artworks.csv";
        this.artistDAO = artistDAO;
        CsvManager.initCsvFile(this.path);
    }

    @Override
    public Artwork getArtworkFromId(String id) {
        for (String line : CsvManager.readLines(this.path)) {
            String[] fields = CsvManager.splitRow(line, NUM_FIELDS);
            if (fields[ID_FIELD].equals(id)) {
                return parseRow(fields, line);
            }
        }

        throw new DAOException("Couldn't find artwork with id: " + id);
    }

    @Override
    public void save(Artwork a) {
        String id = getUniqueId(a);
        CsvManager.saveRow(this.path, ID_FIELD, id, toCsvRow(id, a));
    }

    private Artwork parseRow(String[] fields, String line) {
        try {
            return new Artwork(
                    CsvManager.unescape(fields[TITLE_FIELD]),
                    CsvManager.unescape(fields[DESCRIPTION_FIELD]),
                    CsvManager.unescape(fields[FILE_PATH_FIELD]),
                    this.artistDAO.getArtistByEmail(fields[AUTHOR_EMAIL_FIELD]), //solo la chiave dell'autore
                    LocalDateTime.parse(fields[UPLOAD_DATE_FIELD])
            );
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Invalid csv line: " + line, e);
        }
    }

    private String toCsvRow(String id, Artwork a) {
        return String.join(CsvManager.CSV_SEPARATOR,
                id,
                CsvManager.escape(a.getTitle()),
                CsvManager.escape(a.getDescription()),
                CsvManager.escape(a.getFilePath()), //i percorsi possono contenere virgole o ":"
                a.whoIsAuthor().getEmail(),
                a.getUploadDate().toString());
    }
}