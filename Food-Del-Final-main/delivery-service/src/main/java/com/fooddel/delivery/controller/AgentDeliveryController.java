package com.fooddel.delivery.controller;

import com.fooddel.delivery.dto.AgentDeliveryResponse;
import com.fooddel.delivery.dto.AgentEarningsResponse;
import com.fooddel.delivery.dto.DeliveryActionRequest;
import com.fooddel.delivery.dto.DeliveryResponse;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.exception.ErrorResponse;
import com.fooddel.delivery.service.AgentDeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/agents")
public class AgentDeliveryController {

    @Autowired
    private AgentDeliveryService agentDeliveryService;

    /**
     * Get active deliveries for an agent
     * GET /api/agents/{agentId}/deliveries/active
     */
    @GetMapping("/{agentId}/deliveries/active")
    public ResponseEntity<List<AgentDeliveryResponse>> getActiveDeliveries(@PathVariable Long agentId) {
        List<AgentDeliveryResponse> deliveries = agentDeliveryService.getActiveDeliveries(agentId);
        return ResponseEntity.ok(deliveries);
    }

    /**
     * Get delivery history for an agent
     * GET /api/agents/{agentId}/deliveries/history?limit=20
     */
    @GetMapping("/{agentId}/deliveries/history")
    public ResponseEntity<List<AgentDeliveryResponse>> getDeliveryHistory(
            @PathVariable Long agentId,
            @RequestParam(defaultValue = "20") int limit) {
        List<AgentDeliveryResponse> deliveries = agentDeliveryService.getDeliveryHistory(agentId, limit);
        return ResponseEntity.ok(deliveries);
    }

    /**
     * Accept a delivery assignment
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/accept
     */
    @PostMapping("/{agentId}/deliveries/{deliveryId}/accept")
    public ResponseEntity<DeliveryResponse> acceptDelivery(
            @PathVariable Long agentId,
            @PathVariable Long deliveryId) {
        Delivery delivery = agentDeliveryService.acceptDelivery(deliveryId, agentId);
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    /**
     * Reject a delivery assignment
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/reject
     */
    @PostMapping("/{agentId}/deliveries/{deliveryId}/reject")
    public ResponseEntity<DeliveryResponse> rejectDelivery(
            @PathVariable Long agentId,
            @PathVariable Long deliveryId,
            @RequestBody DeliveryActionRequest request) {
        Delivery delivery = agentDeliveryService.rejectDelivery(deliveryId, agentId, request.getReason());
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    /**
     * Mark arrival at pickup location (restaurant)
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-pickup
     */
    @PostMapping("/{agentId}/deliveries/{deliveryId}/arrive-pickup")
    public ResponseEntity<DeliveryResponse> arriveAtPickup(
            @PathVariable Long agentId,
            @PathVariable Long deliveryId) {
        Delivery delivery = agentDeliveryService.arriveAtPickup(deliveryId, agentId);
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    /**
     * Mark order as picked up from restaurant
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/pickup
     */
    @PostMapping("/{agentId}/deliveries/{deliveryId}/pickup")
    public ResponseEntity<DeliveryResponse> pickupOrder(
            @PathVariable Long agentId,
            @PathVariable Long deliveryId) {
        Delivery delivery = agentDeliveryService.pickupOrder(deliveryId, agentId);
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    /**
     * Mark arrival at delivery location (customer)
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-delivery
     */
    @PostMapping("/{agentId}/deliveries/{deliveryId}/arrive-delivery")
    public ResponseEntity<DeliveryResponse> arriveAtDelivery(
            @PathVariable Long agentId,
            @PathVariable Long deliveryId) {
        Delivery delivery = agentDeliveryService.arriveAtDelivery(deliveryId, agentId);
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    /**
     * Complete delivery
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/complete
     */
    @PostMapping("/{agentId}/deliveries/{deliveryId}/complete")
    public ResponseEntity<DeliveryResponse> completeDelivery(
            @PathVariable Long agentId,
            @PathVariable Long deliveryId,
            @RequestBody(required = false) DeliveryActionRequest request) {
        String notes = request != null ? request.getNotes() : null;
        Delivery delivery = agentDeliveryService.completeDelivery(deliveryId, agentId, notes);
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    /**
     * Toggle agent status (AVAILABLE/OFFLINE)
     * PUT /api/agents/{agentId}/status
     */
    @PutMapping("/{agentId}/status")
    public ResponseEntity<DeliveryAgent> toggleAgentStatus(
            @PathVariable Long agentId,
            @RequestParam DeliveryAgent.AgentStatus status) {
        DeliveryAgent agent = agentDeliveryService.toggleAgentStatus(agentId, status);
        return ResponseEntity.ok(agent);
    }

    /**
     * Get agent earnings summary
     * GET /api/agents/{agentId}/earnings
     */
    @GetMapping("/{agentId}/earnings")
    public ResponseEntity<AgentEarningsResponse> getAgentEarnings(@PathVariable Long agentId) {
        AgentEarningsResponse earnings = agentDeliveryService.getAgentEarnings(agentId);
        return ResponseEntity.ok(earnings);
    }

    // Exception handlers
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(
            IllegalStateException ex,
            HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(
            Exception ex,
            HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                ex.getMessage(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    // Helper method
    private DeliveryResponse mapToResponse(Delivery delivery) {
        return new DeliveryResponse(
                delivery.getId(),
                delivery.getOrderId(),
                delivery.getAgentId(),
                delivery.getRestaurantId(),
                delivery.getCustomerId(),
                delivery.getStatus(),
                delivery.getPickupAddress(),
                delivery.getDeliveryAddress(),
                delivery.getDeliveryNotes(),
                delivery.getAssignedAt(),
                delivery.getDeliveredAt(),
                delivery.getCancelledAt(),
                delivery.getCancellationReason(),
                delivery.getDistanceKm(),
                delivery.getDeliveryCost());
    }
}
