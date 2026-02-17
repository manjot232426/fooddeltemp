package com.fooddel.delivery.service;

import com.fooddel.delivery.dto.AgentDeliveryResponse;
import com.fooddel.delivery.dto.AgentEarningsResponse;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.entity.DeliveryStatus;
import com.fooddel.delivery.exception.DeliveryNotFoundException;
import com.fooddel.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgentDeliveryService {

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private AgentService agentService;

    @Autowired
    private DeliveryService deliveryService;

    // Get active deliveries for an agent
    public List<AgentDeliveryResponse> getActiveDeliveries(Long agentId) {
        List<Delivery> deliveries = deliveryRepository.findActiveDeliveriesByAgent(agentId);
        return deliveries.stream()
                .map(this::mapToAgentResponse)
                .collect(Collectors.toList());
    }

    // Get delivery history for an agent
    public List<AgentDeliveryResponse> getDeliveryHistory(Long agentId, int limit) {
        List<Delivery> deliveries = deliveryRepository.findCompletedDeliveriesByAgent(agentId);
        return deliveries.stream()
                .limit(limit > 0 ? limit : deliveries.size())
                .map(this::mapToAgentResponse)
                .collect(Collectors.toList());
    }

    // Accept delivery
    public Delivery acceptDelivery(Long deliveryId, Long agentId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found"));

        // Validate agent
        if (!delivery.getAgentId().equals(agentId)) {
            throw new IllegalStateException("This delivery is not assigned to you");
        }

        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new IllegalStateException("Delivery cannot be accepted in current status: " + delivery.getStatus());
        }

        delivery.setStatus(DeliveryStatus.ACCEPTED);
        delivery.setAcceptedAt(LocalDateTime.now());

        Delivery saved = deliveryRepository.save(delivery);
        deliveryService.sendStatusEvent(saved);
        return saved;
    }

    // Reject delivery
    public Delivery rejectDelivery(Long deliveryId, Long agentId, String reason) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found"));

        // Validate agent
        if (!delivery.getAgentId().equals(agentId)) {
            throw new IllegalStateException("This delivery is not assigned to you");
        }

        if (delivery.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new IllegalStateException("Delivery cannot be rejected in current status: " + delivery.getStatus());
        }

        delivery.setStatus(DeliveryStatus.REJECTED);
        delivery.setRejectionReason(reason);

        // Make agent available again
        DeliveryAgent agent = agentService.getAgentById(agentId);
        agent.setStatus(DeliveryAgent.AgentStatus.AVAILABLE);
        agentService.updateAgent(agent);

        Delivery saved = deliveryRepository.save(delivery);
        deliveryService.sendStatusEvent(saved);

        // TODO: Reassign to another agent
        return saved;
    }

    // Arrive at pickup location
    public Delivery arriveAtPickup(Long deliveryId, Long agentId) {
        Delivery delivery = validateAgentDelivery(deliveryId, agentId);

        if (delivery.getStatus() != DeliveryStatus.ACCEPTED) {
            throw new IllegalStateException("Must accept delivery before arriving at pickup");
        }

        delivery.setStatus(DeliveryStatus.ARRIVED_AT_PICKUP);
        delivery.setArrivedAtPickupAt(LocalDateTime.now());

        Delivery saved = deliveryRepository.save(delivery);
        deliveryService.sendStatusEvent(saved);
        return saved;
    }

    // Pickup order
    public Delivery pickupOrder(Long deliveryId, Long agentId) {
        Delivery delivery = validateAgentDelivery(deliveryId, agentId);

        if (delivery.getStatus() != DeliveryStatus.ARRIVED_AT_PICKUP && 
            delivery.getStatus() != DeliveryStatus.ACCEPTED) {
            throw new IllegalStateException("Invalid status for pickup: " + delivery.getStatus());
        }

        delivery.setStatus(DeliveryStatus.PICKED_UP);
        delivery.setPickedUpAt(LocalDateTime.now());

        Delivery saved = deliveryRepository.save(delivery);
        deliveryService.sendStatusEvent(saved);
        return saved;
    }

    // Arrive at delivery location
    public Delivery arriveAtDelivery(Long deliveryId, Long agentId) {
        Delivery delivery = validateAgentDelivery(deliveryId, agentId);

        if (delivery.getStatus() != DeliveryStatus.PICKED_UP && 
            delivery.getStatus() != DeliveryStatus.IN_TRANSIT) {
            throw new IllegalStateException("Must pick up order before arriving at delivery");
        }

        delivery.setStatus(DeliveryStatus.ARRIVED_AT_DELIVERY);
        delivery.setArrivedAtDeliveryAt(LocalDateTime.now());

        Delivery saved = deliveryRepository.save(delivery);
        deliveryService.sendStatusEvent(saved);
        return saved;
    }

    // Complete delivery
    public Delivery completeDelivery(Long deliveryId, Long agentId, String notes) {
        Delivery delivery = validateAgentDelivery(deliveryId, agentId);

        if (delivery.getStatus() != DeliveryStatus.ARRIVED_AT_DELIVERY && 
            delivery.getStatus() != DeliveryStatus.PICKED_UP &&
            delivery.getStatus() != DeliveryStatus.IN_TRANSIT) {
            throw new IllegalStateException("Invalid status for completion: " + delivery.getStatus());
        }

        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredAt(LocalDateTime.now());
        if (notes != null && !notes.isEmpty()) {
            delivery.setDeliveryNotes(delivery.getDeliveryNotes() + "\nAgent notes: " + notes);
        }

        // Make agent available again
        DeliveryAgent agent = agentService.getAgentById(agentId);
        agent.setStatus(DeliveryAgent.AgentStatus.AVAILABLE);
        agentService.updateAgent(agent);

        Delivery saved = deliveryRepository.save(delivery);
        deliveryService.sendStatusEvent(saved);
        return saved;
    }

    // Toggle agent status
    public DeliveryAgent toggleAgentStatus(Long agentId, DeliveryAgent.AgentStatus newStatus) {
        DeliveryAgent agent = agentService.getAgentById(agentId);
        
        // Don't allow going offline if there are active deliveries
        if (newStatus == DeliveryAgent.AgentStatus.OFFLINE) {
            List<Delivery> activeDeliveries = deliveryRepository.findActiveDeliveriesByAgent(agentId);
            if (!activeDeliveries.isEmpty()) {
                throw new IllegalStateException("Cannot go offline with active deliveries");
            }
        }

        agent.setStatus(newStatus);
        return agentService.updateAgent(agent);
    }

    // Get agent earnings
    public AgentEarningsResponse getAgentEarnings(Long agentId) {
        LocalDateTime now = LocalDateTime.now();
        
        // Today
        LocalDateTime startOfDay = now.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = now.toLocalDate().atTime(LocalTime.MAX);
        Double todayEarnings = deliveryRepository.calculateEarnings(agentId, startOfDay, endOfDay);
        Integer todayDeliveries = deliveryRepository.countDeliveries(agentId, startOfDay, endOfDay);

        // This week
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)).toLocalDate().atStartOfDay();
        LocalDateTime endOfWeek = now.with(TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY)).toLocalDate().atTime(LocalTime.MAX);
        Double weekEarnings = deliveryRepository.calculateEarnings(agentId, startOfWeek, endOfWeek);
        Integer weekDeliveries = deliveryRepository.countDeliveries(agentId, startOfWeek, endOfWeek);

        // This month
        LocalDateTime startOfMonth = now.with(TemporalAdjusters.firstDayOfMonth()).toLocalDate().atStartOfDay();
        LocalDateTime endOfMonth = now.with(TemporalAdjusters.lastDayOfMonth()).toLocalDate().atTime(LocalTime.MAX);
        Double monthEarnings = deliveryRepository.calculateEarnings(agentId, startOfMonth, endOfMonth);
        Integer monthDeliveries = deliveryRepository.countDeliveries(agentId, startOfMonth, endOfMonth);

        Double avgEarnings = monthDeliveries > 0 ? monthEarnings / monthDeliveries : 0.0;

        return new AgentEarningsResponse(
                agentId,
                todayEarnings,
                todayDeliveries,
                weekEarnings,
                weekDeliveries,
                monthEarnings,
                monthDeliveries,
                avgEarnings
        );
    }

    // Helper methods
    private Delivery validateAgentDelivery(Long deliveryId, Long agentId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found"));

        if (!delivery.getAgentId().equals(agentId)) {
            throw new IllegalStateException("This delivery is not assigned to you");
        }

        return delivery;
    }

    private AgentDeliveryResponse mapToAgentResponse(Delivery delivery) {
        return new AgentDeliveryResponse(
                delivery.getId(),
                delivery.getOrderId(),
                delivery.getPickupAddress(),
                delivery.getDeliveryAddress(),
                delivery.getDeliveryNotes(),
                delivery.getStatus(),
                delivery.getAssignedAt(),
                delivery.getPickedUpAt(),
                delivery.getDeliveredAt(),
                delivery.getDistanceKm(),
                delivery.getDeliveryCost(),
                delivery.getCustomerPhone(),
                delivery.getRestaurantPhone()
        );
    }
}
