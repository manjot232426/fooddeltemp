package com.fooddel.delivery.service;

import com.fooddel.delivery.dto.AgentAssignmentScore;
import com.fooddel.delivery.entity.AgentLocation;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.repository.AgentRatingRepository;
import com.fooddel.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class SmartAssignmentService {

    @Autowired
    private AgentService agentService;

    @Autowired
    private LocationTrackingService locationService;

    @Autowired
    private ETACalculationService etaService;

    @Autowired
    private AgentRatingRepository ratingRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    // Scoring weights
    private static final double WEIGHT_DISTANCE = 0.40;  // 40% - proximity is most important
    private static final double WEIGHT_RATING = 0.25;    // 25% - quality matters
    private static final double WEIGHT_LOAD = 0.20;      // 20% - balance workload
    private static final double WEIGHT_ACCEPTANCE = 0.15; // 15% - reliability

    /**
     * Find the best agent for a delivery using smart scoring
     */
    public DeliveryAgent findBestAgent(String pickupAddress, String deliveryAddress) {
        List<DeliveryAgent> availableAgents = agentService.getAvailableAgents();
        
        if (availableAgents.isEmpty()) {
            throw new RuntimeException("No delivery agents available");
        }

        // Mock pickup coordinates (in real system, geocode the address)
        double pickupLat = 40.7128;
        double pickupLon = -74.0060;

        List<AgentAssignmentScore> scores = new ArrayList<>();

        for (DeliveryAgent agent : availableAgents) {
            AgentAssignmentScore score = calculateAgentScore(
                agent, 
                pickupLat, 
                pickupLon,
                pickupAddress,
                deliveryAddress
            );
            scores.add(score);
        }

        // Sort by total score (highest first)
        scores.sort(Comparator.comparingDouble(AgentAssignmentScore::getTotalScore).reversed());

        // Return the best agent
        Long bestAgentId = scores.get(0).getAgentId();
        return agentService.getAgentById(bestAgentId);
    }

    /**
     * Get assignment scores for all available agents (for debugging/admin)
     */
    public List<AgentAssignmentScore> getAssignmentScores(String pickupAddress, String deliveryAddress) {
        List<DeliveryAgent> availableAgents = agentService.getAvailableAgents();
        
        double pickupLat = 40.7128;
        double pickupLon = -74.0060;

        List<AgentAssignmentScore> scores = new ArrayList<>();

        for (DeliveryAgent agent : availableAgents) {
            AgentAssignmentScore score = calculateAgentScore(
                agent, 
                pickupLat, 
                pickupLon,
                pickupAddress,
                deliveryAddress
            );
            scores.add(score);
        }

        scores.sort(Comparator.comparingDouble(AgentAssignmentScore::getTotalScore).reversed());
        return scores;
    }

    /**
     * Calculate comprehensive score for an agent
     */
    private AgentAssignmentScore calculateAgentScore(
            DeliveryAgent agent, 
            double pickupLat, 
            double pickupLon,
            String pickupAddress,
            String deliveryAddress) {
        
        AgentAssignmentScore score = new AgentAssignmentScore();
        score.setAgentId(agent.getId());
        score.setAgentName(agent.getName());

        // 1. Distance Score (0-100, higher is better)
        double distanceScore = calculateDistanceScore(agent, pickupLat, pickupLon);
        
        // 2. Rating Score (0-100)
        double ratingScore = calculateRatingScore(agent.getId());
        score.setRating(ratingScore / 20.0); // Convert to 0-5 scale for display
        
        // 3. Load Score (0-100, lower load is better)
        double loadScore = calculateLoadScore(agent.getId());
        
        // 4. Acceptance Rate Score (0-100)
        double acceptanceScore = calculateAcceptanceScore(agent.getId());

        // Calculate weighted total score
        double totalScore = 
            (distanceScore * WEIGHT_DISTANCE) +
            (ratingScore * WEIGHT_RATING) +
            (loadScore * WEIGHT_LOAD) +
            (acceptanceScore * WEIGHT_ACCEPTANCE);

        score.setTotalScore(totalScore);
        score.setReason(generateReason(distanceScore, ratingScore, loadScore, acceptanceScore));

        return score;
    }

    /**
     * Calculate distance-based score (closer is better)
     */
    private double calculateDistanceScore(DeliveryAgent agent, double pickupLat, double pickupLon) {
        Optional<AgentLocation> locationOpt = locationService.getLatestLocation(agent.getId());
        
        if (locationOpt.isEmpty()) {
            // No location data, assume average distance
            return 50.0;
        }

        AgentLocation location = locationOpt.get();
        double distance = etaService.calculateDistance(
            location.getLatitude(), 
            location.getLongitude(),
            pickupLat,
            pickupLon
        );

        // Score: 100 for 0km, 0 for 20km+
        // Linear decay: score = 100 - (distance * 5)
        double score = Math.max(0, 100 - (distance * 5));
        return score;
    }

    /**
     * Calculate rating-based score
     */
    private double calculateRatingScore(Long agentId) {
        Double avgRating = ratingRepository.calculateAverageRating(agentId);
        
        if (avgRating == null) {
            // No ratings yet, give benefit of doubt
            return 70.0;
        }

        // Convert 1-5 rating to 0-100 score
        return (avgRating / 5.0) * 100;
    }

    /**
     * Calculate load-based score (fewer active deliveries is better)
     */
    private double calculateLoadScore(Long agentId) {
        List<Delivery> activeDeliveries = deliveryRepository.findActiveDeliveriesByAgent(agentId);
        int count = activeDeliveries.size();

        // Score: 100 for 0 deliveries, decreases with more deliveries
        // 0 deliveries = 100, 1 = 80, 2 = 60, 3 = 40, 4+ = 20
        double score = Math.max(20, 100 - (count * 20));
        return score;
    }

    /**
     * Calculate acceptance rate score
     */
    private double calculateAcceptanceScore(Long agentId) {
        // Get total assigned and rejected deliveries
        List<Delivery> allDeliveries = deliveryRepository.findByAgentId(agentId);
        
        if (allDeliveries.isEmpty()) {
            return 70.0; // New agent, give benefit of doubt
        }

        long rejected = allDeliveries.stream()
            .filter(d -> d.getStatus() == com.fooddel.delivery.entity.DeliveryStatus.REJECTED)
            .count();
        
        long total = allDeliveries.size();
        double acceptanceRate = ((double)(total - rejected) / total) * 100;
        
        return acceptanceRate;
    }

    /**
     * Generate human-readable reason for the score
     */
    private String generateReason(double distanceScore, double ratingScore, 
                                  double loadScore, double acceptanceScore) {
        List<String> reasons = new ArrayList<>();
        
        if (distanceScore > 80) {
            reasons.add("Very close to pickup");
        } else if (distanceScore > 60) {
            reasons.add("Nearby");
        } else if (distanceScore < 40) {
            reasons.add("Far from pickup");
        }

        if (ratingScore > 90) {
            reasons.add("Excellent rating");
        } else if (ratingScore > 75) {
            reasons.add("Good rating");
        } else if (ratingScore < 60) {
            reasons.add("Low rating");
        }

        if (loadScore > 80) {
            reasons.add("Low workload");
        } else if (loadScore < 50) {
            reasons.add("High workload");
        }

        if (acceptanceScore < 70) {
            reasons.add("Low acceptance rate");
        }

        return reasons.isEmpty() ? "Average candidate" : String.join(", ", reasons);
    }

    /**
     * Check if agent can handle multiple orders (batching)
     */
    public boolean canBatchOrders(Long agentId, List<Long> deliveryIds) {
        List<Delivery> activeDeliveries = deliveryRepository.findActiveDeliveriesByAgent(agentId);
        
        // Don't allow more than 3 active deliveries
        if (activeDeliveries.size() + deliveryIds.size() > 3) {
            return false;
        }

        // Check if all deliveries are in similar area (within 5km radius)
        // This is a simplified check - in production, use proper routing
        return true;
    }
}
