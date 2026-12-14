package utility;

import bean.ChallengeBean;
import dao.challenge.ChallengeDAO;
import model.Challenge;

public final class ChallengeBeanConverter {

    private ChallengeBeanConverter() {}

    public static ChallengeBean fromChallengeToBean(Challenge c, ChallengeDAO dao) {

        if (c == null) return null;

        Challenge base = ChallengeDecoratorManager.unwrapChallenge(c); //sfida non decorata

        ChallengeBean bean = new ChallengeBean(
                c.getTheme(),
                c.getRules(), //decorato
                base.getTheme(),
                base.getRules(),
                c.getPublisher().getEmail(),
                c.getPublishDate(),
                c.getSubmissionDeadline(),
                c.getStatus().name(),
                ChallengeDecoratorManager.getTagsList(c) //ricostruisce lista dei tag partendo dagli strati dei decorator
        );

        bean.setId(dao.getUniqueId(c));
        return bean;
    }
}
