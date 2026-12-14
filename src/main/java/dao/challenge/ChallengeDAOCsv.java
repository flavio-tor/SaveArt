package dao.challenge;

import exception.DAOException;
import utility.ChallengeDecoratorManager;
import model.Admin;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;
import model.ChallengeTag;
import model.ConcreteChallenge;
import model.Gender;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ChallengeDAOCsv extends ChallengeDAO {

    //TODO: cambio chiave in idWeeklyChallenge~Email

    /*
    Struttura (vengono salvati SOLO la sfida di base e l'elenco dei tag; il testo arricchito non viene mai salvato):
    id,tema,regole,dataPubblicazione,scadenza,stato,emailAdmin,nomeAdmin,cognomeAdmin,genereAdmin,rifVincitore,tag1;tag2;...
    rifVincitore = emailAutore~dataCaricamento (vuoto se non c'è ancora un vincitore)
    */

    private static final String CSV_SEPARATOR = ",";
    private static final String LIST_SEPARATOR = ";";
    private static final int NUM_FIELDS = 12;

    private final Path path;
    private final Function<String, Artwork> artworkResolver;

    public ChallengeDAOCsv(Path path, Function<String, Artwork> artworkResolver) {
        this.path = path;
        this.artworkResolver = artworkResolver;
        try {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            if (!Files.exists(path)) Files.createFile(path);
        } catch (IOException e) {
            throw new DAOException("Can't initialize csv file " + path, e);
        }
    }

    @Override
    public Challenge getChallengeFromId(String id) {
        for (String line : readLines()) {
            String[] fields = line.split(CSV_SEPARATOR, -1);
            if (fields[0].equals(id)) {
                return parseRow(fields, line);
            }
        }
        throw new DAOException("Couldn't find challenge with id: " + id);
    }

    @Override
    public void save(Challenge c) {
        String id = getUniqueId(c);
        String newRow = toCsvRow(id, c);

        List<String> lines = new ArrayList<>();
        boolean found = false;

        for (String line : readLines()) {
            if (line.split(CSV_SEPARATOR, -1)[0].equals(id)) {
                lines.add(newRow);
                found = true;
            } else {
                lines.add(line);
            }
        }

        if (!found) lines.add(newRow);

        try {
            Files.write(path, lines);
        } catch (IOException e) {
            throw new DAOException("Couldn't save challenge " + id, e);
        }
    }

    private List<String> readLines() {
        try {
            List<String> lines = new ArrayList<>();
            for (String line : Files.readAllLines(path)) {
                if (!line.isBlank()) lines.add(line);
            }
            return lines;
        } catch (IOException e) {
            throw new DAOException("Couldn't read csv file " + path, e);
        }
    }

    private Challenge parseRow(String[] fields, String line) {
        if (fields.length < NUM_FIELDS) {
            throw new DAOException("Invalid csv line: " + line);
        }

        try {
            Admin admin = new Admin(unescape(fields[7]), unescape(fields[8]), fields[6], Gender.valueOf(fields[9]));

            Artwork winner = fields[10].isEmpty() ? null : artworkResolver.apply(fields[10]);

            Challenge base = new ConcreteChallenge(
                    unescape(fields[1]),
                    unescape(fields[2]),
                    admin,
                    LocalDateTime.parse(fields[3]),
                    LocalDateTime.parse(fields[4]),
                    ChallengeStatus.valueOf(fields[5]),
                    winner
            );

            return ChallengeDecoratorManager.applyDecorators(base, parseTags(fields[11]));

        } catch (IllegalArgumentException | DateTimeParseException e) {
            // enum.valueOf, invalid email or model invariants (IllegalArgumentException) and bad dates
            throw new DAOException("Invalid csv line: " + line, e);
        }
    }

    private String toCsvRow(String id, Challenge c) {
        Challenge base = ChallengeDecoratorManager.unwrapChallenge(c);
        Admin admin = base.getPublisher();
        Artwork winner = base.whoWon();

        String winnerRef = winner == null ? ""
                : winner.whoIsAuthor().getEmail() + "~" + winner.getUploadDate();

        return String.join(CSV_SEPARATOR,
                id,
                escape(base.getTheme()),
                escape(base.getRules()),
                base.getPublishDate().toString(),
                base.getSubmissionDeadline().toString(),
                base.getStatus().name(),
                admin.getEmail(),
                escape(admin.getName()),
                escape(admin.getSurname()),
                admin.getGender().name(),
                winnerRef,
                tagsToString(ChallengeDecoratorManager.getTagsList(c))
        );
    }

    private String tagsToString(List<ChallengeTag> tags) {
        List<String> names = new ArrayList<>();
        for (ChallengeTag tag : tags) names.add(tag.name());
        return String.join(LIST_SEPARATOR, names);
    }

    private List<ChallengeTag> parseTags(String field) {
        List<ChallengeTag> tags = new ArrayList<>();
        if (field.isBlank()) return tags;

        for (String name : field.split(LIST_SEPARATOR)) {
            tags.add(ChallengeTag.valueOf(name));
        }
        return tags;
    }

    //TODO temporary: replace with CsvManager.escape/unescape when we create it (next step)
    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("%", "%25").replace(",", "%2C").replace(";", "%3B")
                .replace("\r", "%0D").replace("\n", "%0A");
    }

    private static String unescape(String value) {
        return value.replace("%0A", "\n").replace("%0D", "\r").replace("%3B", ";")
                .replace("%2C", ",").replace("%25", "%");
    }
}