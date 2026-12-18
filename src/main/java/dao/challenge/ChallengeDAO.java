package dao.challenge;

import model.Challenge;

public abstract class ChallengeDAO {

    //funziona anche con le sfide decorate: ogni getter viene delegato a quello di base
    public final String getUniqueId(Challenge c) {
        return c.getPublisher().getEmail() + "~" + c.getPublishDate().toString();
    }

    public abstract Challenge getChallengeFromId(String id);

    public abstract void save(Challenge c);
}