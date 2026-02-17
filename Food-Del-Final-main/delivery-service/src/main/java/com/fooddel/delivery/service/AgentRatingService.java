package com.fooddel.delivery.service;

import com.fooddel.delivery.dto.AgentRatingResponse;
import com.fooddel.delivery.entity.AgentRating;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.exception.DeliveryNotFoundException;
import com.fooddel.delivery.repository.AgentRatingRepository;
import com.fooddel.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AgentRatingService {

    @Autowired
    private AgentRatingRepository ratingRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private AgentService agentService;

    /**
     * Submit a rating for an agent
     */
    public AgentRating rateAgent(Long deliveryId, Long customerId, Integer rating, String comment, String tags) {
        // Validate delivery exists and is completed
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found"));

        if (delivery.getStatus() != com.fooddel.delivery.entity.DeliveryStatus.DELIVERED) {
            throw new IllegalStateException("Can only rate completed deliveries");
        }

        // Check if already rated
        if (ratingRepository.findByDeliveryId(deliveryId).isPresent()) {
            throw new IllegalStateException("Delivery already rated");
        }

        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        AgentRating agentRating = new AgentRating(
                delivery.getAgentId(),
                deliveryId,
                customerId,
                rating,
                comment
        );
        agentRating.setTags(tags);

        return ratingRepository.save(agentRating);
    }

    /**
     * Get all ratings for an agent
     */
    public List<AgentRatingResponse> getAgentRatings(Long agentId) {
        List<AgentRating> ratings = ratingRepository.findByAgentIdOrderByCreatedAtDesc(agentId);
        return ratings.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get recent ratings for an agent
     */
    public List<AgentRatingResponse> getRecentRatings(Long agentId) {
        List<AgentRating> ratings = ratingRepository.findTop10ByAgentIdOrderByCreatedAtDesc(agentId);
        return ratings.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get average rating for an agent
     */
    public Double getAverageRating(Long agentId) {
        Double avg = ratingRepository.calculateAverageRating(agentId);
        return avg != null ? Math.round(avg * 100.0) / 100.0 : null;
    }

    /**
     * Get rating distribution (how many 1-star, 2-star, etc.)
     */
    public Map<Integer, Long> getRatingDistribution(Long agentId) {
        List<Object[]> distribution = ratingRepository.getRatingDistribution(agentId);
        Map<Integer, Long> result = new HashMap<>();
        
        // Initialize all ratings to 0
        for (int i = 1; i <= 5; i++) {
            result.put(i, 0L);
        }
        
        // Fill in actual counts
        for (Object[] row : distribution) {
            Integer rating = (Integer) row[0];
            Long count = (Long) row[1];
            result.put(rating, count);
        }
        
        return result;
    }

    /**
     * Get rating statistics for an agent
     */
    public Map<String, Object> getRatingStatistics(Long agentId) {
        Map<String, Object> stats = new HashMap<>();
        
        Double avgRating = getAverageRating(agentId);
        Map<Integer, Long> distribution = getRatingDistribution(agentId);
        long totalRatings = distribution.values().stream().mapToLong(Long::longValue).sum();
        
        stats.put("averageRating", avgRating);
        stats.put("totalRatings", totalRatings);
        stats.put("distribution", distribution);
        
        // Calculate percentage of 5-star ratings
        if (totalRatings > 0) {
            double fiveStarPercentage = (distribution.get(5) * 100.0) / totalRatings;
            stats.put("fiveStarPercentage", Math.round(fiveStarPercentage * 10.0) / 10.0);
        } else {
            stats.put("fiveStarPercentage", 0.0);
        }
        
        return stats;
    }

    /**
     * Map entity to response DTO
     */
    private AgentRatingResponse mapToResponse(AgentRating rating) {
        String agentName = null;
        try {
            DeliveryAgent agent = agentService.getAgentById(rating.getAgentId());
            agentName = agent.getName();
        } catch (Exception e) {
            // Agent not found
        }

        return new AgentRatingResponse(
                rating.getId(),
                rating.getAgentId(),
                agentName,
                rating.getDeliveryId(),
                rating.getRating(),
                rating.getComment(),
                rating.getTags(),
                rating.getCreatedAt()
        );
    }
}
