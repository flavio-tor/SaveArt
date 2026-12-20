package decorator;

import model.Admin;
import model.Challenge;
import model.ChallengeStatus;
import model.ChallengeTag;
import model.ConcreteChallenge;
import model.Gender;
import model.challengedecorators.CharacterDecorator;
import model.challengedecorators.PropDecorator;
import org.junit.jupiter.api.Test;
import utility.ChallengeDecoratorManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

//Person in charge: Flavio Torcolini
class TestChallengeDecorator {

    private static final String CHARACTER_RULE = "The artwork must include at least one character.";
    private static final String LANDSCAPE_RULE = "The artwork must show a setting or landscape.";
    private static final String PROP_RULE = "The scene must feature at least one object or artifact.";

    private Challenge newChallenge(String rules) { //metodo per creare localmente una ConcreteChallenge con admi e data fisse ma regole variabili
        Admin admin = new Admin("Ada", "Lovelace", "ada.admin@test.it", Gender.FEMALE);

        return new ConcreteChallenge("Magic frog", rules, admin,
                LocalDateTime.of(2026, 1, 5, 10, 0), LocalDateTime.of(2026, 1, 10, 10, 0),
                ChallengeStatus.SUBMISSIONS_OPEN, null);
    }

    @Test
    void testCharacterDecorator() {

        Challenge decorated = new CharacterDecorator(newChallenge("Draw a frog"));

        String output = decorated.getRules();
        String expected = "Draw a frog\n" + CHARACTER_RULE;

        assertEquals(expected, output);

    }

    @Test
    void testDecoratorComposition() {

        Challenge decorated = ChallengeDecoratorManager.applyDecorators(newChallenge("Draw a frog"),
                List.of(ChallengeTag.CHARACTER, ChallengeTag.LANDSCAPE));

        String output = decorated.getRules();
        String expected = "Draw a frog\n" + CHARACTER_RULE + "\n" + LANDSCAPE_RULE;

        assertEquals(expected, output);

    }

    @Test
    void testDecoratedEmptyRules() {

        Challenge decorated = new PropDecorator(newChallenge(""));

        String output = decorated.getRules();

        assertEquals(PROP_RULE, output); //nessun "a capo" iniziale

    }

    @Test
    void testThemeIsNotDecorated() {

        Challenge decorated = new PropDecorator(new CharacterDecorator(newChallenge("Draw a frog")));

        String output = decorated.getTheme();

        assertEquals("Magic frog", output);

    }

    @Test
    void testTagsListKeepsTheOrder() { //applica decorator in un ordine preciso

        List<ChallengeTag> expected = List.of(ChallengeTag.PROP, ChallengeTag.CHARACTER, ChallengeTag.LANDSCAPE);

        Challenge decorated = ChallengeDecoratorManager.applyDecorators(newChallenge("Draw a frog"), expected);

        List<ChallengeTag> output = ChallengeDecoratorManager.getTagsList(decorated);

        assertEquals(expected, output);

    }
}