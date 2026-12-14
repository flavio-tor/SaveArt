package utility;

import model.Challenge;
import model.ChallengeTag;
import model.challengedecorators.CharacterDecorator;
import model.challengedecorators.ChallengeDecorator;
import model.challengedecorators.LandscapeDecorator;
import model.challengedecorators.PropDecorator;

import java.util.ArrayList;
import java.util.List;

public final class ChallengeDecoratorManager {

    private ChallengeDecoratorManager() {}

    // the first tag of the list ends up as the outermost decorator
    public static Challenge applyDecorators(Challenge c, List<ChallengeTag> tags) {
        if (tags == null || tags.isEmpty()) return c;

        Challenge result = c;

        for (int i = tags.size() - 1; i >= 0; i--) { //itero al contrario per avere il primo elemento della lista come decorator più esterno
            result = switch (tags.get(i)) {
                case CHARACTER -> new CharacterDecorator(result);
                case LANDSCAPE -> new LandscapeDecorator(result);
                case PROP -> new PropDecorator(result);
            };
        }

        return result;
    }

    public static Challenge unwrapChallenge(Challenge c) {
        Challenge current = c;

        while (current instanceof ChallengeDecorator cd) {
            current = cd.unwrapChallenge(); //scorro ogni strato fino ad arrivare all'interno alla ConcreteChallenge
        }

        return current;
    }

    // same order used by applyDecorators (outermost first)
    public static List<ChallengeTag> getTagsList(Challenge c) {
        List<ChallengeTag> tags = new ArrayList<>();
        Challenge current = c;

        while (current instanceof ChallengeDecorator cd) { //scorro gli "strati" dall'esterno verso l'interno
            if (current instanceof CharacterDecorator) {
                tags.add(ChallengeTag.CHARACTER);
            } else if (current instanceof LandscapeDecorator) {
                tags.add(ChallengeTag.LANDSCAPE);
            } else if (current instanceof PropDecorator) {
                tags.add(ChallengeTag.PROP);
            }
            current = cd.unwrapChallenge();
        }

        return tags;
    }
}