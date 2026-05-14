package com.ticket.entity;

import com.ticket.enums.GroupType;
import com.ticket.enums.ProblemType;
import com.ticket.enums.TicketStatus;
import com.ticket.enums.Urgency;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ticket {
    private String id;
    private String userId;
    private String userName;
    private String contact;
    private ProblemType problemType;
    private Urgency urgency;
    private String title;
    private String description;
    private TicketStatus status;
    private GroupType assignedGroup;
    private String assignedAgentId;
    private String assignedAgentName;
    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime respondedAt;
    private LocalDateTime completedAt;
    private List<TransferRecord> transferHistory;
    private SatisfactionSurvey satisfaction;
    private boolean escalated;
    private String escalatedReason;

    public Ticket() {
        this.transferHistory = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.status = TicketStatus.PENDING;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public GroupType getAssignedGroup() { return assignedGroup; }
    public void setAssignedGroup(GroupType assignedGroup) { this.assignedGroup = assignedGroup; }
    public String getAssignedAgentId() { return assignedAgentId; }
    public void setAssignedAgentId(String assignedAgentId) { this.assignedAgentId = assignedAgentId; }
    public String getAssignedAgentName() { return assignedAgentName; }
    public void setAssignedAgentName(String assignedAgentName) { this.assignedAgentName = assignedAgentName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
    public void setRespondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public List<TransferRecord> getTransferHistory() { return transferHistory; }
    public void setTransferHistory(List<TransferRecord> transferHistory) { this.transferHistory = transferHistory; }
    public SatisfactionSurvey getSatisfaction() { return satisfaction; }
    public void setSatisfaction(SatisfactionSurvey satisfaction) { this.satisfaction = satisfaction; }
    public boolean isEscalated() { return escalated; }
    public void setEscalated(boolean escalated) { this.escalated = escalated; }
    public String getEscalatedReason() { return escalatedReason; }
    public void setEscalatedReason(String escalatedReason) { this.escalatedReason = escalatedReason; }
}
