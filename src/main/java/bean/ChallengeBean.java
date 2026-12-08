package bean;

import model.ChallengeTag;

import java.time.LocalDateTime;
import java.util.List;

public class ChallengeBean {

    private String theme;          // decorated
    private String rules;          // decorated
    private String baseTheme;
    private String baseRules;
    private String publisherEmail;
    private LocalDateTime publishDate;
    private LocalDateTime submissionDeadline;
    private String status;
    private List<ChallengeTag> tags;
    private String id;

    public ChallengeBean(String theme, String rules, String baseTheme, String baseRules,
                         String publisherEmail, LocalDateTime publishDate,
                         LocalDateTime submissionDeadline, String status, List<ChallengeTag> tags) {
        this.theme = theme;
        this.rules = rules;
        this.baseTheme = baseTheme;
        this.baseRules = baseRules;
        this.publisherEmail = publisherEmail;
        this.publishDate = publishDate;
        this.submissionDeadline = submissionDeadline;
        this.status = status;
        this.tags = tags;
    }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }

    public String getBaseTheme() { return baseTheme; }
    public void setBaseTheme(String baseTheme) { this.baseTheme = baseTheme; }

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