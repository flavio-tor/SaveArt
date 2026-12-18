package dao.factories;

import dao.admin.AdminDAO;
import dao.admin.AdminDAODemo;
import dao.artist.ArtistDAO;
import dao.artist.ArtistDAODemo;
import dao.artwork.ArtworkDAO;
import dao.artwork.ArtworkDAODemo;
import dao.auth.AuthDAO;
import dao.auth.AuthDAODemo;
import dao.challenge.ChallengeDAO;
import dao.challenge.ChallengeDAODemo;
import dao.submission.SubmissionDAO;
import dao.submission.SubmissionDAODemo;

public class DAOFactoryDemo extends DAOFactory {

    @Override
    protected ArtistDAO createArtistDAO() {
        return new ArtistDAODemo();
    }

    @Override
    protected AdminDAO createAdminDAO() {
        return new AdminDAODemo();
    }

    @Override
    protected AuthDAO createAuthDAO() {
        return new AuthDAODemo();
    }

    @Override
    protected ArtworkDAO createArtworkDAO() {
        return new ArtworkDAODemo();
    }

    @Override
    protected ChallengeDAO createChallengeDAO() {
        return new ChallengeDAODemo(getAdminDAO()); //la sfida di esempio ha bisogno dell'admin di esempio
    }

    @Override
    protected SubmissionDAO createSubmissionDAO() {
        return new SubmissionDAODemo(getChallengeDAO());
    }
}