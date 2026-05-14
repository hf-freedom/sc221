package com.ticket.dto;

public class TransferRequest {
    private String ticketId;
    private String fromAgentId;
    private String toAgentId;
    private String reason;

    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getFromAgentId() { return fromAgentId; }
    public void setFromAgentId(String fromAgentId) { this.fromAgentId = fromAgentId; }
    public String getToAgentId() { return toAgentId; }
    public void setToAgentId(String toAgentId) { this.toAgentId = toAgentId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
