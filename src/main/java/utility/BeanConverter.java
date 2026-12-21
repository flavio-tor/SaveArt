package utility;

import bean.AdminBean;
import bean.ArtistBean;
import bean.ArtworkBean;
import bean.ChallengeBean;
import bean.SubmissionBean;
import dao.artwork.ArtworkDAO;
import dao.challenge.ChallengeDAO;
import model.Admin;
import model.Artist;
import model.Artwork;
import model.Challenge;
import model.Gender;
import model.Submission;

public final class BeanConverter {

    private BeanConverter() {}

    //gli id li calcolano i DAO (la chiave non sta nel model), per questo vengono passati come parametro
    public static ChallengeBean fromChallengeToBean(Challenge c, ChallengeDAO dao) {
        if (c == null) return null;

        Challenge base = ChallengeDecoratorManager.unwrapChallenge(c);

        ChallengeBean bean = new ChallengeBean(
                c.getTheme(),
                c.getRules(), //decorated
                c.getPublisher().getEmail(),
                c.getPublishDate(),
                c.getSubmissionDeadline(),
                ChallengeDecoratorManager.getTagsList(c)
        );

        bean.setBaseRules(base.getRules());
        bean.setStatus(c.getStatus().name());
        bean.setId(dao.getUniqueId(c));
        return bean;
    }

    public static ArtworkBean fromArtworkToBean(Artwork a, ArtworkDAO dao) {
        if (a == null) return null;

        ArtworkBean bean = new ArtworkBean(
                a.getTitle(),
                a.getDescription(),
                a.getFilePath(),
                a.whoIsAuthor().getEmail()
        );

        bean.setAuthorArtistName(a.whoIsAuthor().getArtistName());
        bean.setUploadDate(a.getUploadDate());
        bean.setId(dao.getUniqueId(a));
        return bean;
    }

    public static SubmissionBean fromSubmissionToBean(Submission s, ChallengeDAO challengeDAO,
                                                      ArtworkDAO artworkDAO) {
        if (s == null) return null;

        return new SubmissionBean(
                fromChallengeToBean(s.whichChallenge(), challengeDAO),
                fromArtworkToBean(s.whichArtwork(), artworkDAO)
        );
    }

    //la password non viene mai copiata nel bean: serve solo in ingresso (login/registrazione)
    public static ArtistBean fromArtistToBean(Artist a) {
        if (a == null) return null;

        return new ArtistBean(a.getName(), a.getSurname(), a.getEmail(), a.getGender().name(),
                "", a.getArtistName());
    }

    public static AdminBean fromAdminToBean(Admin a) {
        if (a == null) return null;

        return new AdminBean(a.getName(), a.getSurname(), a.getEmail(), a.getGender().name(), "");
    }

    //serve alla registrazione: il controller trasforma il bean in entity
    public static Artist fromBeanToArtist(ArtistBean b) {
        if (b == null) return null;

        return new Artist(b.getName(), b.getSurname(), b.getEmail(),
                Gender.valueOf(b.getGender()), b.getArtistName());
    }
}