package dao.artist;

import dao.DAOWithCache;
import model.Artist;

public abstract class ArtistDAO extends DAOWithCache<Artist> {

    @Override
    public String getKey(Artist obj) {
        return obj.getEmail();
    }

    //unico punto di lettura: assicura che si passi sempre dalla cache
    //(se l'artista è già in cache lo restituisce, altrimenti lo legge e lo salva in cache)
    public Artist getArtistByEmail(String email) {
        if (isCached(email)) {
            return getFromCache(email);
        }
        Artist artist = retrieveArtistByEmail(email);
        addToCache(artist);
        return artist;
    }

    protected abstract Artist retrieveArtistByEmail(String email);
}