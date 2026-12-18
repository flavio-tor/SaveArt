package dao.factories;

import dao.admin.AdminDAO;
import dao.admin.AdminDAOJson;
import dao.artist.ArtistDAO;
import dao.artist.ArtistDAOJson;
import dao.artwork.ArtworkDAO;
import dao.artwork.ArtworkDAOJson;
import dao.auth.AuthDAO;
import dao.auth.AuthDAOJson;
import dao.challenge.ChallengeDAO;
import dao.challenge.ChallengeDAOJson;
import dao.submission.SubmissionDAO;
import dao.submission.SubmissionDAOJson;

public class DAOFactoryJson extends DAOFactory {

    @Override
    protected ArtistDAO createArtistDAO() {
        return new ArtistDAOJson();
    }

    @Override
    protected AdminDAO createAdminDAO() {
        return new AdminDAOJson();
    }

    @Override
    protected AuthDAO createAuthDAO() {
        return new AuthDAOJson();
    }

    @Override
    protected ArtworkDAO createArtworkDAO() {
        return new ArtworkDAOJson(getArtistDAO());
    }

    @Override
    protected ChallengeDAO createChallengeDAO() {
        return new ChallengeDAOJson(getAdminDAO(), getArtworkDAO());
    }

    @Override
    protected SubmissionDAO createSubmissionDAO() {
        return new SubmissionDAOJson(getChallengeDAO(), getArtworkDAO());
    }
}