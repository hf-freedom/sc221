package com.ticket.entity;

import com.ticket.enums.GroupType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Agent {
    private String id;
    private String name;
    private GroupType group;
    private boolean online;
    private int currentWorkload;
    private List<String> assignedTicketIds;
    private int totalProcessed;
    private double avgResponseTime;
    private double resolutionRate;
    private double satisfactionScore;
    private LocalDateTime lastActiveTime;

    public Agent() {
        this.assignedTicketIds = new ArrayList<>();
        this.online = true;
        this.lastActiveTime = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public GroupType getGroup() { return group; }
    public void setGroup(GroupType group) { this.group = group; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public int getCurrentWorkload() { return currentWorkload; }
    public void setCurrentWorkload(int currentWorkload) { this.currentWorkload = currentWorkload; }
    public List<String> getAssignedTicketIds() { return assignedTicketIds; }
    public void setAssignedTicketIds(List<String> assignedTicketIds) { this.assignedTicketIds = assignedTicketIds; }
    public int getTotalProcessed() { return totalProcessed; }
    public void setTotalProcessed(int totalProcessed) { this.totalProcessed = totalProcessed; }
    public double getAvgResponseTime() { return avgResponseTime; }
    public void setAvgResponseTime(double avgResponseTime) { this.avgResponseTime = avgResponseTime; }
    public double getResolutionRate() { return resolutionRate; }
    public void setResolutionRate(double resolutionRate) { this.resolutionRate = resolutionRate; }
    public double getSatisfactionScore() { return satisfactionScore; }
    public void setSatisfactionScore(double satisfactionScore) { this.satisfactionScore = satisfactionScore; }
    public LocalDateTime getLastActiveTime() { return lastActiveTime; }
    public void setLastActiveTime(LocalDateTime lastActiveTime) { this.lastActiveTime = lastActiveTime; }
}
