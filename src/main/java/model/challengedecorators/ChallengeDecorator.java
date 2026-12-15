package model.challengedecorators;

import model.Admin;
import model.Artwork;
import model.Challenge;
import model.ChallengeStatus;

import java.time.LocalDateTime;

public abstract class ChallengeDecorator implements Challenge {

    private final Challenge wrappedChallenge; //il decorator ha come attributo la stessa Challenge

    protected ChallengeDecorator(Challenge wrappedChallenge) {
        this.wrappedChallenge = wrappedChallenge; //restituisce il riferimento al primo oggetto contenuto
    }

    public Challenge unwrapChallenge() {
        return this.wrappedChallenge;
    }

    //aggiunge una riga alle regole del componente decorato, senza "a capo" iniziale se le regole sono vuote
    protected final String addRule(String rule) {
        String current = this.wrappedChallenge.getRules(); // NON this.getRules(): ricorsione infinita
        return current.isBlank() ? rule : current + "\n" + rule;
    }

    @Override
    public String getTheme() { return this.wrappedChallenge.getTheme(); }

    @Override
    public String getRules() { return this.wrappedChallenge.getRules(); }

    @Override
    public Admin getPublisher() { return this.wrappedChallenge.getPublisher(); }

    @Override
    public LocalDateTime getPublishDate() { return this.wrappedChallenge.getPublishDate(); }

    @Override
    public LocalDateTime getSubmissionDeadline() { return this.wrappedChallenge.getSubmissionDeadline(); }

    @Override
    public ChallengeStatus getStatus() { return this.wrappedChallenge.getStatus(); }

    @Override
    public boolean acceptsSubmissions() { return this.wrappedChallenge.acceptsSubmissions(); }

    @Override
    public void closeSubmissions() { this.wrappedChallenge.closeSubmissions(); }

    @Override
    public void declareWinner(Artwork artwork) { this.wrappedChallenge.declareWinner(artwork); }

    @Override
    public Artwork whoWon() { return this.wrappedChallenge.whoWon(); }
}