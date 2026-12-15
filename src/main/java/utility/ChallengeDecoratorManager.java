package utility;

import model.Challenge;
import model.ChallengeTag;
import model.challengedecorators.CharacterDecorator;
import model.challengedecorators.ChallengeDecorator;
import model.challengedecorators.LandscapeDecorator;
import model.challengedecorators.PropDecorator;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public final class ChallengeDecoratorManager {

    private ChallengeDecoratorManager() {}

    //il primo tag della lista diventa il decorator più interno: la sua riga di regole compare per prima
    public static Challenge applyDecorators(Challenge c, List<ChallengeTag> tags) {
        if (tags == null || tags.isEmpty()) return c;

        Challenge result = c;

        for (ChallengeTag tag : tags) {
            result = switch (tag) {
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

    //restituisce i tag nello stesso ordine usato da applyDecorators (dal più interno al più esterno)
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

        Collections.reverse(tags); //ho letto dall'esterno verso l'interno: ribalto per ottenere l'ordine originale
        return tags;
    }
}