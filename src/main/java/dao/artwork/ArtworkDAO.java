package dao.artwork;

import model.Artwork;

public abstract class ArtworkDAO {

    // the key is computed by the DAO, not stored in the model (same choice as ChallengeDAO)
    public String getUniqueId(Artwork a) {
        return a.whoIsAuthor().getEmail() + "~" + a.getUploadDate().toString();
    }

    public abstract Artwork getArtworkFromId(String id);

    public abstract void save(Artwork a);
}