package com.fooddel.delivery.service;

import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.repository.AgentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgentService {

    @Autowired
    private AgentRepository agentRepository;

    public DeliveryAgent createAgent(DeliveryAgent agent) {
        agent.setStatus(DeliveryAgent.AgentStatus.AVAILABLE);
        return agentRepository.save(agent);
    }

    public List<DeliveryAgent> getAllAgents() {
        return agentRepository.findAll();
    }

    public List<DeliveryAgent> getAvailableAgents() {
        return agentRepository.findByStatus(DeliveryAgent.AgentStatus.AVAILABLE);
    }

    public DeliveryAgent getAgentById(Long id) {
        return agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
    }

    public DeliveryAgent updateAgent(DeliveryAgent agent) {
        return agentRepository.save(agent);
    }
}
