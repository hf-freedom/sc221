package com.ticket.entity;

import java.time.LocalDateTime;

public class TransferRecord {
    private String fromAgentId;
    private String fromAgentName;
    private String toAgentId;
    private String toAgentName;
    private String reason;
    private LocalDateTime transferredAt;

    public TransferRecord() {
        this.transferredAt = LocalDateTime.now();
    }

    public String getFromAgentId() { return fromAgentId; }
    public void setFromAgentId(String fromAgentId) { this.fromAgentId = fromAgentId; }
    public String getFromAgentName() { return fromAgentName; }
    public void setFromAgentName(String fromAgentName) { this.fromAgentName = fromAgentName; }
    public String getToAgentId() { return toAgentId; }
    public void setToAgentId(String toAgentId) { this.toAgentId = toAgentId; }
    public String getToAgentName() { return toAgentName; }
    public void setToAgentName(String toAgentName) { this.toAgentName = toAgentName; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDateTime getTransferredAt() { return transferredAt; }
    public void setTransferredAt(LocalDateTime transferredAt) { this.transferredAt = transferredAt; }
}
