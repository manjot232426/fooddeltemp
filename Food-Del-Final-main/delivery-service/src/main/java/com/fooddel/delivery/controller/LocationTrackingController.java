package com.fooddel.delivery.controller;

import com.fooddel.delivery.dto.DeliveryTrackingResponse;
import com.fooddel.delivery.dto.LocationResponse;
import com.fooddel.delivery.dto.LocationUpdateRequest;
import com.fooddel.delivery.entity.AgentLocation;
import com.fooddel.delivery.exception.ErrorResponse;
import com.fooddel.delivery.service.LocationTrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class LocationTrackingController {

    @Autowired
    private LocationTrackingService locationService;

    /**
     * Update agent location
     * POST /api/agents/{agentId}/location
     */
    @PostMapping("/agents/{agentId}/location")
    public ResponseEntity<LocationResponse> updateLocation(
            @PathVariable Long agentId,
            @RequestBody LocationUpdateRequest request) {
        
        AgentLocation location = locationService.updateLocation(
                agentId,
                request.getDeliveryId(),
                request.getLatitude(),
                request.getLongitude(),
                request.getSpeed(),
                request.getHeading(),
                request.getAccuracy()
        );

        LocationResponse response = mapToResponse(location);
        return ResponseEntity.ok(response);
    }

    /**
     * Get latest location for an agent
     * GET /api/agents/{agentId}/location
     */
    @GetMapping("/agents/{agentId}/location")
    public ResponseEntity<LocationResponse> getAgentLocation(@PathVariable Long agentId) {
        Optional<AgentLocation> location = locationService.getLatestLocation(agentId);
        
        if (location.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapToResponse(location.get()));
    }

    /**
     * Get location history for an agent
     * GET /api/agents/{agentId}/location/history?startTime=...&endTime=...
     */
    @GetMapping("/agents/{agentId}/location/history")
    public ResponseEntity<List<LocationResponse>> getLocationHistory(
            @PathVariable Long agentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        List<AgentLocation> locations = locationService.getLocationHistory(agentId, startTime, endTime);
        List<LocationResponse> response = locations.stream()
                .map(this::mapToResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get recent locations (last N minutes)
     * GET /api/agents/{agentId}/location/recent?minutes=30
     */
    @GetMapping("/agents/{agentId}/location/recent")
    public ResponseEntity<List<LocationResponse>> getRecentLocations(
            @PathVariable Long agentId,
            @RequestParam(defaultValue = "30") int minutes) {
        
        List<AgentLocation> locations = locationService.getRecentLocations(agentId, minutes);
        List<LocationResponse> response = locations.stream()
                .map(this::mapToResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get current location for a delivery
     * GET /api/deliveries/{deliveryId}/location
     */
    @GetMapping("/deliveries/{deliveryId}/location")
    public ResponseEntity<LocationResponse> getDeliveryLocation(@PathVariable Long deliveryId) {
        Optional<AgentLocation> location = locationService.getDeliveryLocation(deliveryId);
        
        if (location.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapToResponse(location.get()));
    }

    /**
     * Get delivery route (location history)
     * GET /api/deliveries/{deliveryId}/route
     */
    @GetMapping("/deliveries/{deliveryId}/route")
    public ResponseEntity<List<LocationResponse>> getDeliveryRoute(@PathVariable Long deliveryId) {
        List<AgentLocation> locations = locationService.getDeliveryRoute(deliveryId);
        List<LocationResponse> response = locations.stream()
                .map(this::mapToResponse)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get delivery tracking information (for customer)
     * GET /api/deliveries/{deliveryId}/tracking
     */
    @GetMapping("/deliveries/{deliveryId}/tracking")
    public ResponseEntity<DeliveryTrackingResponse> getDeliveryTracking(@PathVariable Long deliveryId) {
        DeliveryTrackingResponse tracking = locationService.getDeliveryTracking(deliveryId);
        return ResponseEntity.ok(tracking);
    }

    /**
     * Get all active agent locations (for admin dashboard)
     * GET /api/locations/active
     */
    @GetMapping("/locations/active")
    public ResponseEntity<List<LocationResponse>> getAllActiveLocations() {
        List<LocationResponse> locations = locationService.getAllActiveLocations();
        return ResponseEntity.ok(locations);
    }

    // Exception handlers
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex,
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
    private LocationResponse mapToResponse(AgentLocation location) {
        return new LocationResponse(
                location.getId(),
                location.getAgentId(),
                location.getDeliveryId(),
                location.getLatitude(),
                location.getLongitude(),
                location.getSpeed(),
                location.getHeading(),
                location.getAccuracy(),
                location.getTimestamp(),
                null // Agent name will be populated by service if needed
        );
    }
}
