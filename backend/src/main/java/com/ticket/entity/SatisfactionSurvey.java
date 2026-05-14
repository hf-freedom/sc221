package com.ticket.entity;

import java.time.LocalDateTime;

public class SatisfactionSurvey {
    private int rating;
    private String comment;
    private LocalDateTime submittedAt;

    public SatisfactionSurvey() {
        this.submittedAt = LocalDateTime.now();
    }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
}
