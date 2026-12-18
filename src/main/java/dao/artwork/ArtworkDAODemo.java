package dao.artwork;

import exception.DAOException;
import model.Artwork;

import java.util.HashMap;
import java.util.Map;

public class ArtworkDAODemo extends ArtworkDAO {

    private final Map<String, Artwork> artworks = new HashMap<>();

    @Override
    public Artwork getArtworkFromId(String id) {
        Artwork artwork = this.artworks.get(id);

        if (artwork == null) {
            throw new DAOException("Couldn't find artwork with id: " + id);
        }

        return artwork;
    }

    @Override
    public void save(Artwork a) {
        this.artworks.put(getUniqueId(a), a);
    }
}