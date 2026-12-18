package dao.factories;

import dao.admin.AdminDAO;
import dao.admin.AdminDAOCsv;
import dao.artist.ArtistDAO;
import dao.artist.ArtistDAOCsv;
import dao.artwork.ArtworkDAO;
import dao.artwork.ArtworkDAOCsv;
import dao.auth.AuthDAO;
import dao.auth.AuthDAOCsv;
import dao.challenge.ChallengeDAO;
import dao.challenge.ChallengeDAOCsv;
import dao.submission.SubmissionDAO;
import dao.submission.SubmissionDAOCsv;

public class DAOFactoryCsv extends DAOFactory {

    @Override
    protected ArtistDAO createArtistDAO() {
        return new ArtistDAOCsv();
    }

    @Override
    protected AdminDAO createAdminDAO() {
        return new AdminDAOCsv();
    }

    @Override
    protected AuthDAO createAuthDAO() {
        return new AuthDAOCsv();
    }

    @Override
    protected ArtworkDAO createArtworkDAO() {
        return new ArtworkDAOCsv(getArtistDAO());
    }

    @Override
    protected ChallengeDAO createChallengeDAO() {
        return new ChallengeDAOCsv(getAdminDAO(), getArtworkDAO());
    }

    @Override
    protected SubmissionDAO createSubmissionDAO() {
        return new SubmissionDAOCsv(getChallengeDAO(), getArtworkDAO());
    }
}