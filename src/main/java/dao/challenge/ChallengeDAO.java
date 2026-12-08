package dao.challenge;

import model.Challenge;

public abstract class ChallengeDAO {

    // works on decorated challenges too: every getter is delegated to the base one
    public String getUniqueId(Challenge c) {
        return c.getPublisher().getEmail() + "~" + c.getPublishDate().toString();
    }

    public abstract Challenge getChallengeFromId(String id);

    public abstract void save(Challenge c);
}