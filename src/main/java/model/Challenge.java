package model;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class Challenge {
    private final String theme;
    private final String rules;
    private final Admin publisher;
    private final LocalDateTime publishDate;
    private final LocalDateTime submissionDeadline;
    private ChallengeStatus status;
    private Artwork winningArtwork;

    //new challenge: published now, submissions open
    public Challenge(String theme, String rules, Admin publisher, LocalDateTime submissionDeadline) {
        this(theme, rules, publisher, LocalDateTime.now(ZoneId.systemDefault()),
                submissionDeadline, ChallengeStatus.SUBMISSIONS_OPEN, null);
    }

    //rebuild saved challenge: used by the DAOs to rebuild a challenge that was already saved
    public Challenge(String theme, String rules, Admin publisher, LocalDateTime publishDate,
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

    public String getTheme() { return this.theme; }
    public String getRules() { return this.rules; }
    public Admin getPublisher() { return this.publisher; }
    public LocalDateTime getPublishDate() { return this.publishDate; }
    public LocalDateTime getSubmissionDeadline() { return this.submissionDeadline; }
    public ChallengeStatus getStatus() { return this.status; }

    public boolean acceptsSubmissions() {
        return this.status == ChallengeStatus.SUBMISSIONS_OPEN && LocalDateTime.now(ZoneId.systemDefault()).isBefore(this.submissionDeadline);
    }

    public void closeSubmissions() {
        if (this.status != ChallengeStatus.SUBMISSIONS_OPEN) {
            throw new IllegalStateException("Submissions are already closed");
        }
        this.status = ChallengeStatus.SUBMISSIONS_CLOSED;
    }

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

    public Artwork whoWon() { return this.winningArtwork; }
}
