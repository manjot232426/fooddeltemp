package com.fooddel.delivery.service;

import com.fooddel.delivery.dto.DeliveryTrackingResponse;
import com.fooddel.delivery.dto.LocationResponse;
import com.fooddel.delivery.entity.AgentLocation;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.exception.DeliveryNotFoundException;
import com.fooddel.delivery.repository.AgentLocationRepository;
import com.fooddel.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LocationTrackingService {

    @Autowired
    private AgentLocationRepository locationRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private AgentService agentService;

    @Autowired
    private ETACalculationService etaService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    /**
     * Update agent location
     */
    @Transactional
    public AgentLocation updateLocation(Long agentId, Long deliveryId, Double latitude, 
                                       Double longitude, Double speed, Double heading, Double accuracy) {
        AgentLocation location = new AgentLocation();
        location.setAgentId(agentId);
        location.setDeliveryId(deliveryId);
        location.setLatitude(latitude);
        location.setLongitude(longitude);
        location.setSpeed(speed);
        location.setHeading(heading);
        location.setAccuracy(accuracy);
        location.setTimestamp(LocalDateTime.now());
        location.setIsActive(true);

        AgentLocation saved = locationRepository.save(location);

        // Send real-time update via WebSocket
        sendLocationUpdate(saved);

        // If delivery is active, send tracking update
        if (deliveryId != null) {
            sendTrackingUpdate(deliveryId);
        }

        return saved;
    }

    /**
     * Get latest location for an agent
     */
    public Optional<AgentLocation> getLatestLocation(Long agentId) {
        return locationRepository.findFirstByAgentIdOrderByTimestampDesc(agentId);
    }

    /**
     * Get latest location for a delivery
     */
    public Optional<AgentLocation> getDeliveryLocation(Long deliveryId) {
        return locationRepository.findFirstByDeliveryIdOrderByTimestampDesc(deliveryId);
    }

    /**
     * Get location history for an agent
     */
    public List<AgentLocation> getLocationHistory(Long agentId, LocalDateTime startTime, LocalDateTime endTime) {
        return locationRepository.findByAgentIdAndTimestampBetweenOrderByTimestampDesc(
            agentId, startTime, endTime
        );
    }

    /**
     * Get location history for a delivery (route replay)
     */
    public List<AgentLocation> getDeliveryRoute(Long deliveryId) {
        return locationRepository.findByDeliveryIdOrderByTimestampDesc(deliveryId);
    }

    /**
     * Get recent locations (last N minutes)
     */
    public List<AgentLocation> getRecentLocations(Long agentId, int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        return locationRepository.findRecentLocations(agentId, since);
    }

    /**
     * Get all active agent locations (for admin dashboard)
     */
    public List<LocationResponse> getAllActiveLocations() {
        List<AgentLocation> locations = locationRepository.findAllActiveAgentLocations();
        return locations.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get delivery tracking information for customer
     */
    public DeliveryTrackingResponse getDeliveryTracking(Long deliveryId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found"));

        Optional<AgentLocation> locationOpt = getDeliveryLocation(deliveryId);
        AgentLocation location = locationOpt.orElse(null);

        DeliveryAgent agent = null;
        if (delivery.getAgentId() != null) {
            try {
                agent = agentService.getAgentById(delivery.getAgentId());
            } catch (Exception e) {
                // Agent not found, continue without agent info
            }
        }

        Integer etaMinutes = etaService.calculateETA(delivery, location);
        LocalDateTime estimatedArrival = etaService.calculateEstimatedArrival(delivery, location);
        Double remainingDistance = etaService.calculateRemainingDistance(delivery, location);
        String statusMessage = etaService.getStatusMessage(delivery, etaMinutes);

        LocationResponse locationResponse = location != null ? mapToResponse(location) : null;

        return new DeliveryTrackingResponse(
                delivery.getId(),
                delivery.getOrderId(),
                delivery.getStatus(),
                delivery.getPickupAddress(),
                delivery.getDeliveryAddress(),
                agent != null ? agent.getName() : null,
                agent != null ? agent.getPhone() : null,
                locationResponse,
                etaMinutes,
                estimatedArrival,
                remainingDistance,
                statusMessage
        );
    }

    /**
     * Send location update via WebSocket
     */
    private void sendLocationUpdate(AgentLocation location) {
        LocationResponse response = mapToResponse(location);
        
        // Send to agent-specific channel
        messagingTemplate.convertAndSend(
            "/topic/agent/" + location.getAgentId() + "/location", 
            response
        );

        // Send to delivery-specific channel if applicable
        if (location.getDeliveryId() != null) {
            messagingTemplate.convertAndSend(
                "/topic/delivery/" + location.getDeliveryId() + "/location", 
                response
            );
        }
    }

    /**
     * Send tracking update via WebSocket
     */
    private void sendTrackingUpdate(Long deliveryId) {
        try {
            DeliveryTrackingResponse tracking = getDeliveryTracking(deliveryId);
            messagingTemplate.convertAndSend(
                "/topic/delivery/" + deliveryId + "/tracking", 
                tracking
            );
        } catch (Exception e) {
            // Log error but don't fail the location update
        }
    }

    /**
     * Cleanup old location data
     */
    @Transactional
    public void cleanupOldLocations(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        locationRepository.deleteByTimestampBefore(cutoffDate);
    }

    /**
     * Map entity to response DTO
     */
    private LocationResponse mapToResponse(AgentLocation location) {
        String agentName = null;
        try {
            DeliveryAgent agent = agentService.getAgentById(location.getAgentId());
            agentName = agent.getName();
        } catch (Exception e) {
            // Agent not found, continue without name
        }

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
                agentName
        );
    }
}
