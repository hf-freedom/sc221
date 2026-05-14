package com.ticket.task;

import com.ticket.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TicketScheduledTask {

    @Autowired
    private TicketService ticketService;

    @Scheduled(fixedRate = 60000)
    public void checkOverdueTickets() {
        ticketService.escalateOverdueTickets();
    }
}
