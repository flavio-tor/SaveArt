package dao.artist;

import dao.DAOWithCache;
import model.Artist;

public abstract class ArtistDAO extends DAOWithCache<Artist> {

    @Override
    public String getKey(Artist obj) {
        return obj.getEmail();
    }

    // every read goes through here, so the cache is always consistent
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