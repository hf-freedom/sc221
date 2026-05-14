package com.ticket.service;

import com.ticket.dto.SatisfactionRequest;
import com.ticket.dto.TicketRequest;
import com.ticket.dto.TransferRequest;
import com.ticket.entity.Agent;
import com.ticket.entity.SatisfactionSurvey;
import com.ticket.entity.Ticket;
import com.ticket.entity.TransferRecord;
import com.ticket.enums.GroupType;
import com.ticket.enums.ProblemType;
import com.ticket.enums.TicketStatus;
import com.ticket.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TicketService {

    @Autowired
    private DataStorage dataStorage;

    public Ticket createTicket(TicketRequest request) {
        Ticket ticket = new Ticket();
        ticket.setId(UUID.randomUUID().toString());
        ticket.setUserId(request.getUserId());
        ticket.setUserName(request.getUserName());
        ticket.setContact(request.getContact());
        ticket.setProblemType(request.getProblemType());
        ticket.setUrgency(request.getUrgency());
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());

        if (isBlacklisted(request.getUserId())) {
            ticket.setStatus(TicketStatus.REVIEWING);
            dataStorage.getReviewQueue().add(ticket);
            dataStorage.getTickets().put(ticket.getId(), ticket);
            return ticket;
        }

        GroupType group = classifyTicket(request.getProblemType());
        ticket.setAssignedGroup(group);

        Agent agent = findLeastBusyAgent(group);
        if (agent != null) {
            assignTicketToAgent(ticket, agent);
        }

        dataStorage.getTickets().put(ticket.getId(), ticket);
        return ticket;
    }

    private GroupType classifyTicket(ProblemType problemType) {
        switch (problemType) {
            case PRODUCT_INQUIRY:
                return GroupType.PRE_SALES;
            case ORDER_ISSUE:
            case RETURN_REFUND:
                return GroupType.AFTER_SALES;
            case TECHNICAL_SUPPORT:
            case BILLING:
                return GroupType.TECHNICAL;
            case COMPLAINT:
            case OTHER:
            default:
                return GroupType.COMPLAINT;
        }
    }

    private Agent findLeastBusyAgent(GroupType group) {
        return dataStorage.getAgents().values().stream()
                .filter(a -> a.getGroup() == group && a.isOnline())
                .min(Comparator.comparingInt(Agent::getCurrentWorkload))
                .orElse(null);
    }

    private void assignTicketToAgent(Ticket ticket, Agent agent) {
        ticket.setAssignedAgentId(agent.getId());
        ticket.setAssignedAgentName(agent.getName());
        ticket.setAssignedAt(LocalDateTime.now());
        ticket.setStatus(TicketStatus.PENDING);
        agent.setCurrentWorkload(agent.getCurrentWorkload() + 1);
        agent.getAssignedTicketIds().add(ticket.getId());
    }

    public boolean acceptTicket(String ticketId, String agentId) {
        Ticket ticket = dataStorage.getTickets().get(ticketId);
        if (ticket == null || !ticket.getAssignedAgentId().equals(agentId)) {
            return false;
        }
        ticket.setStatus(TicketStatus.PROCESSING);
        ticket.setRespondedAt(LocalDateTime.now());
        return true;
    }

    public boolean transferTicket(TransferRequest request) {

        Ticket ticket = dataStorage.getTickets().get(request.getTicketId());
        if (ticket == null || !ticket.getAssignedAgentId().equals(request.getFromAgentId())) {
            return false;
        }

        Agent fromAgent = dataStorage.getAgents().get(request.getFromAgentId());
        Agent toAgent = dataStorage.getAgents().get(request.getToAgentId());
        if (fromAgent == null || toAgent == null) {
            return false;
        }

        TransferRecord record = new TransferRecord();
        record.setFromAgentId(fromAgent.getId());
        record.setFromAgentName(fromAgent.getName());
        record.setToAgentId(toAgent.getId());
        record.setToAgentName(toAgent.getName());
        record.setReason(request.getReason());
        ticket.getTransferHistory().add(record);

        fromAgent.setCurrentWorkload(fromAgent.getCurrentWorkload() - 1);
        fromAgent.getAssignedTicketIds().remove(ticket.getId());

        ticket.setAssignedAgentId(toAgent.getId());
        ticket.setAssignedAgentName(toAgent.getName());
        ticket.setStatus(TicketStatus.TRANSFERRED);
        ticket.setAssignedAt(LocalDateTime.now());

        toAgent.setCurrentWorkload(toAgent.getCurrentWorkload() + 1);
        toAgent.getAssignedTicketIds().add(ticket.getId());

        return true;
    }

    public boolean completeTicket(String ticketId) {
        Ticket ticket = dataStorage.getTickets().get(ticketId);
        if (ticket == null) {
            return false;
        }
        ticket.setStatus(TicketStatus.COMPLETED);
        ticket.setCompletedAt(LocalDateTime.now());

        Agent agent = dataStorage.getAgents().get(ticket.getAssignedAgentId());
        if (agent != null) {
            agent.setCurrentWorkload(agent.getCurrentWorkload() - 1);
            agent.setTotalProcessed(agent.getTotalProcessed() + 1);
            updateAgentStatistics(agent);
        }

        return true;
    }

    public boolean submitSatisfaction(SatisfactionRequest request) {
        Ticket ticket = dataStorage.getTickets().get(request.getTicketId());
        if (ticket == null || ticket.getStatus() != TicketStatus.COMPLETED) {
            return false;
        }

        SatisfactionSurvey survey = new SatisfactionSurvey();
        survey.setRating(request.getRating());
        survey.setComment(request.getComment());
        ticket.setSatisfaction(survey);

        Agent agent = dataStorage.getAgents().get(ticket.getAssignedAgentId());
        if (agent != null) {
            updateAgentStatistics(agent);
        }

        return true;
    }

    private void updateAgentStatistics(Agent agent) {
        List<Ticket> agentTickets = dataStorage.getTickets().values().stream()
                .filter(t -> agent.getId().equals(t.getAssignedAgentId()) && t.getCompletedAt() != null)
                .collect(Collectors.toList());

        if (!agentTickets.isEmpty()) {
            double totalResponseTime = 0;
            int resolved = 0;
            int totalSatisfaction = 0;
            int satisfactionCount = 0;

            for (Ticket t : agentTickets) {
                if (t.getRespondedAt() != null) {
                    Duration duration = Duration.between(t.getCreatedAt(), t.getRespondedAt());
                    totalResponseTime += duration.toMinutes();
                }
                resolved++;
                if (t.getSatisfaction() != null) {
                    totalSatisfaction += t.getSatisfaction().getRating();
                    satisfactionCount++;
                }
            }

            agent.setAvgResponseTime(totalResponseTime / agentTickets.size());
            agent.setResolutionRate((double) resolved / agent.getTotalProcessed() * 100);
            if (satisfactionCount > 0) {
                agent.setSatisfactionScore((double) totalSatisfaction / satisfactionCount);
            }
        }
    }

    public void escalateOverdueTickets() {
        LocalDateTime now = LocalDateTime.now();
        for (Ticket ticket : dataStorage.getTickets().values()) {
            if (ticket.getStatus() == TicketStatus.PENDING && !ticket.isEscalated()) {
                Duration duration = Duration.between(ticket.getCreatedAt(), now);
                if (duration.toMinutes() > 30) {
                    ticket.setEscalated(true);
                    ticket.setEscalatedReason("工单超时未响应");
                    ticket.setStatus(TicketStatus.ESCALATED);

                    Agent supervisor = dataStorage.getAgents().get("agent9");
                    if (supervisor != null) {
                        supervisor.getAssignedTicketIds().add(ticket.getId());
                    }
                }
            }
        }
    }

    public List<Ticket> getTicketsByAgent(String agentId) {
        return dataStorage.getTickets().values().stream()
                .filter(t -> agentId.equals(t.getAssignedAgentId()))
                .collect(Collectors.toList());
    }

    public List<Ticket> getAllTickets() {
        return new ArrayList<>(dataStorage.getTickets().values());
    }

    public List<Agent> getAllAgents() {
        return new ArrayList<>(dataStorage.getAgents().values());
    }

    public List<Agent> getAgentsByGroup(GroupType group) {
        return dataStorage.getAgents().values().stream()
                .filter(a -> group == a.getGroup())
                .collect(Collectors.toList());
    }

    public Ticket getTicketById(String id) {
        return dataStorage.getTickets().get(id);
    }

    public boolean isBlacklisted(String userId) {
        return dataStorage.getBlacklist().containsKey(userId);
    }

    public void addToBlacklist(String userId, String userName, String reason) {
        com.ticket.entity.BlacklistUser user = new com.ticket.entity.BlacklistUser();
        user.setUserId(userId);
        user.setUserName(userName);
        user.setReason(reason);
        dataStorage.getBlacklist().put(userId, user);
    }

    public void removeFromBlacklist(String userId) {
        dataStorage.getBlacklist().remove(userId);
    }

    public List<com.ticket.entity.BlacklistUser> getBlacklist() {
        return new ArrayList<>(dataStorage.getBlacklist().values());
    }

    public List<Ticket> getReviewQueue() {
        return new ArrayList<>(dataStorage.getReviewQueue());
    }

    public boolean approveTicket(String ticketId) {
        Ticket ticket = dataStorage.getReviewQueue().stream()
                .filter(t -> t.getId().equals(ticketId))
                .findFirst()
                .orElse(null);
        if (ticket == null) {
            return false;
        }

        dataStorage.getReviewQueue().remove(ticket);

        GroupType group = classifyTicket(ticket.getProblemType());
        ticket.setAssignedGroup(group);
        ticket.setStatus(TicketStatus.PENDING);

        Agent agent = findLeastBusyAgent(group);
        if (agent != null) {
            assignTicketToAgent(ticket, agent);
        }

        return true;
    }
}
