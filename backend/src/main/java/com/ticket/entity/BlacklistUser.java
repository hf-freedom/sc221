package com.ticket.entity;

import java.time.LocalDateTime;

public class BlacklistUser {
    private String userId;
    private String userName;
    private String reason;
    private LocalDateTime addedAt;

    public BlacklistUser() {
        this.addedAt = LocalDateTime.now();
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
}
