package model;

public class Submission {
    private final Challenge challenge;
    private final Artwork artwork;

    public Submission(Challenge challenge, Artwork artwork) {
        this.challenge = challenge;
        this.artwork = artwork;
    }

    public Challenge whichChallenge() { return this.challenge; }
    public Artwork whichArtwork() { return this.artwork; }
    public Artist whoIsAuthor() { return this.artwork.whoIsAuthor(); }
}

