package bean;

public class SubmissionBean {

    private ChallengeBean challenge;
    private ArtworkBean artwork;

    public SubmissionBean(ChallengeBean challenge, ArtworkBean artwork) {
        this.challenge = challenge;
        this.artwork = artwork;
    }

    public ChallengeBean getChallenge() { return challenge; }
    public void setChallenge(ChallengeBean challenge) { this.challenge = challenge; }

    public ArtworkBean getArtwork() { return artwork; }
    public void setArtwork(ArtworkBean artwork) { this.artwork = artwork; }
}