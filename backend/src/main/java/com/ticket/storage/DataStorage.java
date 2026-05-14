package com.ticket.storage;

import com.ticket.entity.Agent;
import com.ticket.entity.BlacklistUser;
import com.ticket.entity.Ticket;
import com.ticket.enums.GroupType;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStorage {
    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();
    private final Map<String, Agent> agents = new ConcurrentHashMap<>();
    private final Map<String, BlacklistUser> blacklist = new ConcurrentHashMap<>();
    private final Queue<Ticket> reviewQueue = new LinkedList<>();

    public DataStorage() {
        initAgents();
    }

    private void initAgents() {
        Agent agent1 = new Agent();
        agent1.setId("agent1");
        agent1.setName("张三");
        agent1.setGroup(GroupType.PRE_SALES);
        agents.put(agent1.getId(), agent1);

        Agent agent2 = new Agent();
        agent2.setId("agent2");
        agent2.setName("李四");
        agent2.setGroup(GroupType.PRE_SALES);
        agents.put(agent2.getId(), agent2);

        Agent agent3 = new Agent();
        agent3.setId("agent3");
        agent3.setName("王五");
        agent3.setGroup(GroupType.AFTER_SALES);
        agents.put(agent3.getId(), agent3);

        Agent agent4 = new Agent();
        agent4.setId("agent4");
        agent4.setName("赵六");
        agent4.setGroup(GroupType.AFTER_SALES);
        agents.put(agent4.getId(), agent4);

        Agent agent5 = new Agent();
        agent5.setId("agent5");
        agent5.setName("钱七");
        agent5.setGroup(GroupType.TECHNICAL);
        agents.put(agent5.getId(), agent5);

        Agent agent6 = new Agent();
        agent6.setId("agent6");
        agent6.setName("孙八");
        agent6.setGroup(GroupType.TECHNICAL);
        agents.put(agent6.getId(), agent6);

        Agent agent7 = new Agent();
        agent7.setId("agent7");
        agent7.setName("周九");
        agent7.setGroup(GroupType.COMPLAINT);
        agents.put(agent7.getId(), agent7);

        Agent agent8 = new Agent();
        agent8.setId("agent8");
        agent8.setName("吴十");
        agent8.setGroup(GroupType.COMPLAINT);
        agents.put(agent8.getId(), agent8);

        Agent agent9 = new Agent();
        agent9.setId("agent9");
        agent9.setName("主管");
        agent9.setGroup(null);
        agents.put(agent9.getId(), agent9);
    }

    public Map<String, Ticket> getTickets() {
        return tickets;
    }

    public Map<String, Agent> getAgents() {
        return agents;
    }

    public Map<String, BlacklistUser> getBlacklist() {
        return blacklist;
    }

    public Queue<Ticket> getReviewQueue() {
        return reviewQueue;
    }
}
