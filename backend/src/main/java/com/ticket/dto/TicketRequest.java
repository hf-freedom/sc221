package com.ticket.dto;

import com.ticket.enums.ProblemType;
import com.ticket.enums.Urgency;

public class TicketRequest {
    private String userId;
    private String userName;
    private String contact;
    private ProblemType problemType;
    private Urgency urgency;
    private String title;
    private String description;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public ProblemType getProblemType() { return problemType; }
    public void setProblemType(ProblemType problemType) { this.problemType = problemType; }
    public Urgency getUrgency() { return urgency; }
    public void setUrgency(Urgency urgency) { this.urgency = urgency; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
