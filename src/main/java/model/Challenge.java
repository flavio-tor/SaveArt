package model;

import java.time.LocalDateTime;

public interface Challenge {

    String getTheme();
    String getRules();
    Admin getPublisher();
    LocalDateTime getPublishDate();
    LocalDateTime getSubmissionDeadline();
    ChallengeStatus getStatus();

    boolean acceptsSubmissions();
    void closeSubmissions();
    void declareWinner(Artwork artwork);
    Artwork whoWon();
}