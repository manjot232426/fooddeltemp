package com.fooddel.delivery.controller;

import com.fooddel.delivery.dto.AssignDeliveryRequest;
import com.fooddel.delivery.dto.DeliveryResponse;
import com.fooddel.delivery.dto.UpdateStatusRequest;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryStatus;
import com.fooddel.delivery.exception.DeliveryNotFoundException;
import com.fooddel.delivery.exception.ErrorResponse;
import com.fooddel.delivery.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/deliveries")

public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    // Get all deliveries
    @GetMapping
    public ResponseEntity<List<DeliveryResponse>> getAllDeliveries() {
        List<Delivery> deliveries = deliveryService.getAllDeliveries();
        List<DeliveryResponse> response = deliveries.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // Search/filter deliveries
    @GetMapping("/search")
    public ResponseEntity<List<DeliveryResponse>> searchDeliveries(
            @RequestParam(required = false) DeliveryStatus status,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : null;
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : null;
        
        List<Delivery> deliveries = deliveryService.searchDeliveries(status, agentId, start, end);
        List<DeliveryResponse> response = deliveries.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // Get delivery by ID
    @GetMapping("/{id}")
    public ResponseEntity<DeliveryResponse> getDeliveryById(@PathVariable Long id) {
        Delivery delivery = deliveryService.getById(id);
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    // Get delivery by order ID
    @GetMapping("/order/{orderId}")
    public ResponseEntity<DeliveryResponse> getDeliveryByOrderId(@PathVariable Long orderId) {
        Delivery delivery = deliveryService.getByOrderId(orderId);
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    // Get deliveries by agent ID
    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<DeliveryResponse>> getDeliveriesByAgent(@PathVariable Long agentId) {
        List<Delivery> deliveries = deliveryService.getDeliveriesByAgent(agentId);
        List<DeliveryResponse> response = deliveries.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // Manually assign delivery (for testing or manual assignment)
    @PostMapping("/assign")
    public ResponseEntity<DeliveryResponse> assignDelivery(@RequestBody AssignDeliveryRequest request) {
        Delivery delivery = deliveryService.assignDelivery(
                request.getOrderId(),
                request.getPickupAddress(),
                request.getDeliveryAddress(),
                request.getDeliveryNotes());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(delivery));
    }

    // Update delivery status
    @PutMapping("/{id}/status")
    public ResponseEntity<DeliveryResponse> updateDeliveryStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request) {
        Delivery delivery = deliveryService.updateStatus(id, request.getStatus());
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    // Cancel delivery
    @PostMapping("/{id}/cancel")
    public ResponseEntity<DeliveryResponse> cancelDelivery(
            @PathVariable Long id,
            @RequestBody com.fooddel.delivery.dto.CancelDeliveryRequest request) {
        Delivery delivery = deliveryService.cancelDelivery(id, request.getReason());
        return ResponseEntity.ok(mapToResponse(delivery));
    }

    // Exception handler for DeliveryNotFoundException
    @ExceptionHandler(DeliveryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDeliveryNotFound(
            DeliveryNotFoundException ex,
            HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage(),
                request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Exception handler for general exceptions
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

    // Exception handler for IllegalStateException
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

    // Helper method to map entity to response DTO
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
