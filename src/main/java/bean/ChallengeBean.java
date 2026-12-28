package bean;

import model.ChallengeTag;

import java.time.LocalDateTime;
import java.util.List;

public class ChallengeBean {

    private String theme;
    private String rules; // decorate
    private String baseRules;
    private String publisherEmail;
    private LocalDateTime publishDate;
    private LocalDateTime submissionDeadline;
    private String status;
    private List<ChallengeTag> tags;
    private String id;

    //costruttore usato dalla view per una nuova sfida: autore, date e id li completa il controller
    public ChallengeBean(String theme, String baseRules, LocalDateTime submissionDeadline,
                         List<ChallengeTag> tags) {
        if (theme == null || theme.isBlank()) {
            throw new IllegalArgumentException("Challenge theme can't be empty");
        }
        if (submissionDeadline == null) {
            throw new IllegalArgumentException("Submission deadline is required");
        }
        this.theme = theme;
        this.rules = baseRules;
        this.baseRules = baseRules;
        this.submissionDeadline = submissionDeadline;
        this.tags = tags == null ? List.of() : tags;
    }

    //costruttore
    public ChallengeBean(String theme, String rules, String publisherEmail,
                         LocalDateTime publishDate, LocalDateTime submissionDeadline,
                         List<ChallengeTag> tags) {
        this.theme = theme;
        this.rules = rules;
        this.publisherEmail = publisherEmail;
        this.publishDate = publishDate;
        this.submissionDeadline = submissionDeadline;
        this.tags = tags;
    }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }

    public String getBaseRules() { return baseRules; }
    public void setBaseRules(String baseRules) { this.baseRules = baseRules; }

    public String getPublisherEmail() { return publisherEmail; }
    public void setPublisherEmail(String publisherEmail) { this.publisherEmail = publisherEmail; }

    public LocalDateTime getPublishDate() { return publishDate; }
    public void setPublishDate(LocalDateTime publishDate) { this.publishDate = publishDate; }

    public LocalDateTime getSubmissionDeadline() { return submissionDeadline; }
    public void setSubmissionDeadline(LocalDateTime submissionDeadline) { this.submissionDeadline = submissionDeadline; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<ChallengeTag> getTags() { return tags; }
    public void setTags(List<ChallengeTag> tags) { this.tags = tags; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}