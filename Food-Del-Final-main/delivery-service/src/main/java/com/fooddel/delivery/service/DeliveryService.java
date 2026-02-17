package com.fooddel.delivery.service;

import com.fooddel.delivery.dto.DeliveryStatusEvent;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryStatus;
import com.fooddel.delivery.exception.DeliveryNotFoundException;
import com.fooddel.delivery.kafka.DeliveryStatusProducer;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private DeliveryStatusProducer deliveryStatusProducer;

    @Autowired
    private AgentService agentService;

    @Autowired
    private org.springframework.messaging.simp.SimpMessagingTemplate messagingTemplate;

    @Autowired
    private DeliveryCostService costService;

    @Autowired
    private SmartAssignmentService smartAssignmentService;

    public Delivery assignDelivery(Long orderId, String pickupAddress, String deliveryAddress, String deliveryNotes) {
        // Idempotency check
        Optional<Delivery> existing = deliveryRepository.findByOrderId(orderId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Delivery delivery = new Delivery();
        delivery.setOrderId(orderId);

        // Use smart assignment to find the best agent
        DeliveryAgent selectedAgent = smartAssignmentService.findBestAgent(pickupAddress, deliveryAddress);

        delivery.setAgentId(selectedAgent.getId());
        delivery.setStatus(DeliveryStatus.ASSIGNED);
        delivery.setAssignedAt(LocalDateTime.now());

        // Update agent status to BUSY
        selectedAgent.setStatus(DeliveryAgent.AgentStatus.BUSY);
        agentService.updateAgent(selectedAgent); // Save status change

        delivery.setPickupAddress(pickupAddress);
        delivery.setDeliveryAddress(deliveryAddress);
        delivery.setDeliveryNotes(deliveryNotes);

        // Calculate distance and cost
        double distance = costService.estimateDistance(pickupAddress, deliveryAddress);
        double cost = costService.calculateCost(distance);
        delivery.setDistanceKm(distance);
        delivery.setDeliveryCost(cost);

        Delivery saved = deliveryRepository.save(delivery);
        sendStatusEvent(saved);
        return saved;
    }

    public Delivery updateStatus(Long deliveryId, DeliveryStatus newStatus) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        delivery.setStatus(newStatus);
        if (newStatus == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(LocalDateTime.now());
        }

        Delivery saved = deliveryRepository.save(delivery);
        sendStatusEvent(saved);
        return saved;
    }

    public Delivery cancelDelivery(Long deliveryId, String reason) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found with id: " + deliveryId));

        // Validate that delivery can be cancelled
        if (delivery.getStatus() == DeliveryStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a delivered order");
        }

        if (delivery.getStatus() == DeliveryStatus.CANCELLED) {
            throw new IllegalStateException("Delivery is already cancelled");
        }

        // Update delivery status
        delivery.setStatus(DeliveryStatus.CANCELLED);
        delivery.setCancelledAt(LocalDateTime.now());
        delivery.setCancellationReason(reason);

        // If agent was assigned, make them available again
        if (delivery.getAgentId() != null) {
            try {
                DeliveryAgent agent = agentService.getAgentById(delivery.getAgentId());
                if (agent.getStatus() == DeliveryAgent.AgentStatus.BUSY) {
                    agent.setStatus(DeliveryAgent.AgentStatus.AVAILABLE);
                    agentService.updateAgent(agent);
                }
            } catch (Exception e) {
                // Log but don't fail the cancellation if agent update fails
            }
        }

        Delivery saved = deliveryRepository.save(delivery);
        sendStatusEvent(saved);
        return saved;
    }

    public void sendStatusEvent(Delivery delivery) {
        DeliveryStatusEvent event = new DeliveryStatusEvent();
        event.setDeliveryId(delivery.getId());
        event.setOrderId(delivery.getOrderId());
        event.setAgentId(delivery.getAgentId());
        event.setStatus(delivery.getStatus());
        event.setUpdatedAt(LocalDateTime.now());

        // Send to Kafka
        deliveryStatusProducer.sendStatusEvent(event);

        // Send to WebSocket
        messagingTemplate.convertAndSend("/topic/deliveries", event);
    }

    public List<Delivery> getDeliveriesByAgent(Long agentId) {
        return deliveryRepository.findByAgentId(agentId);
    }

    public Delivery getById(Long deliveryId) {
        return deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found with id: " + deliveryId));
    }

    public Delivery getByOrderId(Long orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found for order id: " + orderId));
    }

    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }

    public List<Delivery> searchDeliveries(DeliveryStatus status, Long agentId, LocalDateTime startDate, LocalDateTime endDate) {
        return deliveryRepository.findByFilters(status, agentId, startDate, endDate);
    }
}
