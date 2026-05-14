package com.ticket.controller;

import com.ticket.entity.BlacklistUser;
import com.ticket.entity.Ticket;
import com.ticket.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blacklist")
@CrossOrigin(origins = "*")
public class BlacklistController {

    @Autowired
    private TicketService ticketService;

    @GetMapping
    public ResponseEntity<List<BlacklistUser>> getBlacklist() {
        return ResponseEntity.ok(ticketService.getBlacklist());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addToBlacklist(@RequestBody BlacklistUser user) {
        ticketService.addToBlacklist(user.getUserId(), user.getUserName(), user.getReason());
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, Object>> removeFromBlacklist(@PathVariable String userId) {
        ticketService.removeFromBlacklist(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/review-queue")
    public ResponseEntity<List<Ticket>> getReviewQueue() {
        return ResponseEntity.ok(ticketService.getReviewQueue());
    }

    @PostMapping("/review-queue/{ticketId}/approve")
    public ResponseEntity<Map<String, Object>> approveTicket(@PathVariable String ticketId) {
        boolean success = ticketService.approveTicket(ticketId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        return ResponseEntity.ok(result);
    }
}
