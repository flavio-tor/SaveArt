package dao.artwork;

import model.Artwork;

public abstract class ArtworkDAO {

    //la chiave viene calcolata dal DAO, non memorizzata nel model (idem per ChallengeDAO)
    public String getUniqueId(Artwork a) {
        return a.whoIsAuthor().getEmail() + "~" + a.getUploadDate().toString();
    }

    public abstract Artwork getArtworkFromId(String id);

    public abstract void save(Artwork a);
}