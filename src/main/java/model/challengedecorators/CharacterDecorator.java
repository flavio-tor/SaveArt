package model.challengedecorators;

import model.Challenge;

public class CharacterDecorator extends ChallengeDecorator {

    public CharacterDecorator(Challenge wrappedChallenge) {
        super(wrappedChallenge);
    }

    @Override
    public String getTheme() {
        return "[Character] " + super.getTheme();
    }

    @Override
    public String getRules() {
        return super.getRules() + "\nThe artwork must include at least one character.";
    }
}