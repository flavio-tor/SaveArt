package utility;

import bean.ChallengeBean;
import dao.challenge.ChallengeDAO;
import model.Challenge;

public final class ChallengeBeanConverter {

    private ChallengeBeanConverter() {}

    public static ChallengeBean fromChallengeToBean(Challenge c, ChallengeDAO dao) {
        if (c == null) return null;

        Challenge base = ChallengeDecoratorManager.unwrapChallenge(c);

        ChallengeBean bean = new ChallengeBean(
                c.getTheme(), //decorated
                c.getRules(), //decorated
                base.getTheme(),
                base.getRules(),
                c.getPublisher().getEmail(),
                c.getPublishDate(),
                c.getSubmissionDeadline(),
                c.getStatus().name(),
                ChallengeDecoratorManager.getTagsList(c)
        );

        bean.setId(dao.getUniqueId(c));
        return bean;
    }
}
