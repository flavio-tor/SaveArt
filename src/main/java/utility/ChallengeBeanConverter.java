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
}