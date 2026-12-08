package model.challengedecorators;

import model.Challenge;

public class LandscapeDecorator extends ChallengeDecorator {

    public LandscapeDecorator(Challenge wrappedChallenge) {
        super(wrappedChallenge);
    }

    @Override
    public String getTheme() {
        return "[Landscape] " + super.getTheme();
    }

    @Override
    public String getRules() {
        return super.getRules() + "\nThe artwork must show a setting or landscape.";
    }
}