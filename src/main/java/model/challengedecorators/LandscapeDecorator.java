package model.challengedecorators;

import model.Challenge;

public class LandscapeDecorator extends ChallengeDecorator {

    public LandscapeDecorator(Challenge wrappedChallenge) {
        super(wrappedChallenge);
    }

    @Override
    public String getRules() { return addRule("The artwork must show a setting or landscape."); }
}