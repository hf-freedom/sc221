package com.ticket.controller;

import com.ticket.dto.SatisfactionRequest;
import com.ticket.dto.TicketRequest;
import com.ticket.dto.TransferRequest;
import com.ticket.entity.Agent;
import com.ticket.entity.BlacklistUser;
import com.ticket.entity.Ticket;
import com.ticket.enums.GroupType;
import com.ticket.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin(origins = "*")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    public ResponseEntity<Ticket> createTicket(@RequestBody TicketRequest request) {
        Ticket ticket = ticketService.createTicket(request);
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<Map<String, Object>> acceptTicket(@PathVariable String id, @RequestParam String agentId) {
        boolean success = ticketService.acceptTicket(id, agentId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transferTicket(@RequestBody TransferRequest request) {
        boolean success = ticketService.transferTicket(request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> completeTicket(@PathVariable String id) {
        boolean success = ticketService.completeTicket(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/satisfaction")
    public ResponseEntity<Map<String, Object>> submitSatisfaction(@RequestBody SatisfactionRequest request) {
        boolean success = ticketService.submitSatisfaction(request);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable String id) {
        Ticket ticket = ticketService.getTicketById(id);
        if (ticket == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ticket);
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<Ticket>> getTicketsByAgent(@PathVariable String agentId) {
        return ResponseEntity.ok(ticketService.getTicketsByAgent(agentId));
    }
}
