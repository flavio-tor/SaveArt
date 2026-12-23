package dao.challenge;

import model.Challenge;
import java.util.List;

public abstract class ChallengeDAO {

    //funziona anche con le sfide decorate: ogni getter viene delegato a quello di base
    public final String getUniqueId(Challenge c) {
        return c.getPublisher().getEmail() + "~" + c.getPublishDate().toString();
    }

    public abstract Challenge getChallengeFromId(String id);

    //le sfide sono poche: la lettura di tutte è l'unica query che dipende dalla persistenza
    public abstract List<Challenge> getAllChallenges();

    //sfida corrente = ultima pubblicata (null se non ce ne sono); la regola sta qui, non nei tre DAO concreti
    public final Challenge getCurrentChallenge() {
        Challenge current = null;

        for (Challenge c : getAllChallenges()) {
            if (current == null || c.getPublishDate().isAfter(current.getPublishDate())) {
                current = c;
            }
        }

        return current;
    }

    public abstract void save(Challenge c);
}