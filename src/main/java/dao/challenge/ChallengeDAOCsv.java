package dao.challenge;

import dao.admin.AdminDAO;
import dao.artwork.ArtworkDAO;
import exception.DAOException;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;
import model.ChallengeTag;
import model.ConcreteChallenge;
import utility.ChallengeDecoratorManager;
import utility.ConfigManager;
import utility.CsvManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ChallengeDAOCsv extends ChallengeDAO {

    /*
    Struttura (vengono salvati SOLO la sfida di base e l'elenco dei tag; il testo arricchito non viene mai salvato):
    id,tema,regole,dataPubblicazione,scadenza,stato,emailAdmin,nomeAdmin,cognomeAdmin,genereAdmin,rifVincitore,tag1;tag2;...
    rifVincitore = emailAutore~dataCaricamento (vuoto se non c'è ancora un vincitore)
    */

    private static final String LIST_SEPARATOR = ";";

    private static final int ID_FIELD = 0;
    private static final int THEME_FIELD = 1;
    private static final int RULES_FIELD = 2;
    private static final int PUBLISH_DATE_FIELD = 3;
    private static final int DEADLINE_FIELD = 4;
    private static final int STATUS_FIELD = 5;
    private static final int ADMIN_EMAIL_FIELD = 6;
    private static final int WINNER_ID_FIELD = 7;
    private static final int TAGS_FIELD = 8;
    private static final int NUM_FIELDS = 9;

    private final String path;
    private final AdminDAO adminDAO;
    private final ArtworkDAO artworkDAO;

    public ChallengeDAOCsv(AdminDAO adminDAO, ArtworkDAO artworkDAO) {
        this.path = ConfigManager.getProperty("csv.path") + "challenges.csv";
        this.adminDAO = adminDAO;
        this.artworkDAO = artworkDAO;
        CsvManager.initCsvFile(this.path);
    }

    @Override
    public Challenge getChallengeFromId(String id) {
        for (String line : CsvManager.readLines(this.path)) {
            String[] fields = CsvManager.splitRow(line, NUM_FIELDS);
            if (fields[ID_FIELD].equals(id)) {
                return parseRow(fields, line);
            }
        }

        throw new DAOException("Couldn't find challenge with id: " + id);
    }

    @Override
    public List<Challenge> getAllChallenges() {
        List<Challenge> challenges = new ArrayList<>();

        for (String line : CsvManager.readLines(this.path)) {
            challenges.add(parseRow(CsvManager.splitRow(line, NUM_FIELDS), line));
        }

        return challenges;
    }

    @Override
    public void save(Challenge c) {
        String id = getUniqueId(c);
        CsvManager.saveRow(this.path, ID_FIELD, id, toCsvRow(id, c));
    }

    private Challenge parseRow(String[] fields, String line) {
        try {
            Artwork winner = fields[WINNER_ID_FIELD].isEmpty()
                    ? null
                    : this.artworkDAO.getArtworkFromId(fields[WINNER_ID_FIELD]);

            Challenge base = new ConcreteChallenge(
                    CsvManager.unescape(fields[THEME_FIELD]),
                    CsvManager.unescape(fields[RULES_FIELD]),
                    this.adminDAO.getAdminByEmail(fields[ADMIN_EMAIL_FIELD]), //solo la chiave dell'admin
                    LocalDateTime.parse(fields[PUBLISH_DATE_FIELD]),
                    LocalDateTime.parse(fields[DEADLINE_FIELD]),
                    ChallengeStatus.valueOf(fields[STATUS_FIELD]),
                    winner
            );

            return ChallengeDecoratorManager.applyDecorators(base, parseTags(fields[TAGS_FIELD]));

        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new DAOException("Invalid csv line: " + line, e);
        }
    }

    private List<ChallengeTag> parseTags(String field) {
        List<ChallengeTag> tags = new ArrayList<>();

        if (field.isBlank()) {
            return tags;
        }

        for (String name : field.split(LIST_SEPARATOR)) {
            tags.add(ChallengeTag.valueOf(name));
        }

        return tags;
    }

    private String toCsvRow(String id, Challenge c) {
        Challenge base = ChallengeDecoratorManager.unwrapChallenge(c);
        Artwork winner = base.whoWon();

        List<String> tagNames = new ArrayList<>();
        for (ChallengeTag tag : ChallengeDecoratorManager.getTagsList(c)) {
            tagNames.add(tag.name());
        }

        return String.join(CsvManager.CSV_SEPARATOR,
                id,
                CsvManager.escape(base.getTheme()),
                CsvManager.escape(base.getRules()),
                base.getPublishDate().toString(),
                base.getSubmissionDeadline().toString(),
                base.getStatus().name(),
                base.getPublisher().getEmail(),
                winner == null ? "" : this.artworkDAO.getUniqueId(winner),
                String.join(LIST_SEPARATOR, tagNames));
    }
}