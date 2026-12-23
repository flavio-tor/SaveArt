package model.challengedecorators;

import model.Challenge;

public class PropDecorator extends ChallengeDecorator {

    public PropDecorator(Challenge wrappedChallenge) { super(wrappedChallenge); }

    @Override
    public String getRules() { return addRule("The scene must feature at least one object or artifact."); }
}