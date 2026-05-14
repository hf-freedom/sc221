package com.ticket.controller;

import com.ticket.entity.Agent;
import com.ticket.enums.GroupType;
import com.ticket.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
@CrossOrigin(origins = "*")
public class AgentController {

    @Autowired
    private TicketService ticketService;

    @GetMapping
    public ResponseEntity<List<Agent>> getAllAgents() {
        return ResponseEntity.ok(ticketService.getAllAgents());
    }

    @GetMapping("/group/{group}")
    public ResponseEntity<List<Agent>> getAgentsByGroup(@PathVariable GroupType group) {
        return ResponseEntity.ok(ticketService.getAgentsByGroup(group));
    }
}
