package model;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class ConcreteChallenge implements Challenge {
    private final String theme;
    private final String rules;
    private final Admin publisher;
    private final LocalDateTime publishDate;
    private final LocalDateTime submissionDeadline;
    private ChallengeStatus status;
    private Artwork winningArtwork;

    // new challenge: published now, submissions open
    public ConcreteChallenge(String theme, String rules, Admin publisher, LocalDateTime submissionDeadline) {
        this(theme, rules, publisher, LocalDateTime.now(ZoneId.systemDefault()),
                submissionDeadline, ChallengeStatus.SUBMISSIONS_OPEN, null);
    }

    // used by the DAOs to rebuild a challenge that was already saved
    public ConcreteChallenge(String theme, String rules, Admin publisher, LocalDateTime publishDate,
                             LocalDateTime submissionDeadline, ChallengeStatus status, Artwork winningArtwork) {
        if (theme == null || theme.isBlank()) {
            throw new IllegalArgumentException("Challenge theme can't be empty");
        }
        if (!submissionDeadline.isAfter(publishDate)) {
            throw new IllegalArgumentException("Deadline must be after the publish date");
        }
        this.theme = theme;
        this.rules = rules;
        this.publisher = publisher;
        this.publishDate = publishDate;
        this.submissionDeadline = submissionDeadline;
        this.status = status;
        this.winningArtwork = winningArtwork;
    }

    @Override
    public String getTheme() { return this.theme; }

    @Override
    public String getRules() { return this.rules; }

    @Override
    public Admin getPublisher() { return this.publisher; }

    @Override
    public LocalDateTime getPublishDate() { return this.publishDate; }

    @Override
    public LocalDateTime getSubmissionDeadline() { return this.submissionDeadline; }

    @Override
    public ChallengeStatus getStatus() { return this.status; }

    @Override
    public boolean acceptsSubmissions() {
        return this.status == ChallengeStatus.SUBMISSIONS_OPEN
                && LocalDateTime.now(ZoneId.systemDefault()).isBefore(this.submissionDeadline);
    }

    @Override
    public void closeSubmissions() {
        if (this.status != ChallengeStatus.SUBMISSIONS_OPEN) {
            throw new IllegalStateException("Submissions are already closed");
        }
        this.status = ChallengeStatus.SUBMISSIONS_CLOSED;
    }

    @Override
    public void declareWinner(Artwork artwork) {
        if (artwork == null) {
            throw new IllegalArgumentException("The winning artwork can't be null");
        }
        if (this.status != ChallengeStatus.SUBMISSIONS_CLOSED) {
            throw new IllegalStateException("A winner can be declared only after submissions are closed");
        }
        this.winningArtwork = artwork;
        this.status = ChallengeStatus.CONCLUDED;
    }

    @Override
    public Artwork whoWon() { return this.winningArtwork; }
}