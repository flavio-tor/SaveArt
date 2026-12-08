package model.challengedecorators;

import model.Challenge;

public class PropDecorator extends ChallengeDecorator {

    public PropDecorator(Challenge wrappedChallenge) {
        super(wrappedChallenge);
    }

    @Override
    public String getTheme() {
        return "[Prop] " + super.getTheme();
    }

    @Override
    public String getRules() {
        return super.getRules() + "\nThe scene must feature a central object or artifact.";
    }
}