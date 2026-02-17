package com.fooddel.delivery.service;

import com.fooddel.delivery.dto.AgentPerformanceResponse;
import com.fooddel.delivery.entity.AgentPerformance;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.entity.DeliveryStatus;
import com.fooddel.delivery.repository.AgentPerformanceRepository;
import com.fooddel.delivery.repository.AgentRatingRepository;
import com.fooddel.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PerformanceAnalyticsService {

    @Autowired
    private AgentPerformanceRepository performanceRepository;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private AgentRatingRepository ratingRepository;

    @Autowired
    private AgentService agentService;

    /**
     * Calculate and store daily performance for an agent
     */
    @Transactional
    public AgentPerformance calculateDailyPerformance(Long agentId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        // Get all deliveries for the day
        List<Delivery> deliveries = deliveryRepository.findByAgentIdAndAssignedAtBetween(
                agentId, startOfDay, endOfDay
        );

        AgentPerformance performance = performanceRepository
                .findByAgentIdAndDate(agentId, date)
                .orElse(new AgentPerformance());

        performance.setAgentId(agentId);
        performance.setDate(date);

        // Calculate metrics
        performance.setTotalDeliveries(deliveries.size());
        
        long completed = deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryStatus.DELIVERED)
                .count();
        performance.setCompletedDeliveries((int) completed);

        long cancelled = deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryStatus.CANCELLED)
                .count();
        performance.setCancelledDeliveries((int) cancelled);

        long rejected = deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryStatus.REJECTED)
                .count();
        performance.setRejectedDeliveries((int) rejected);

        // Calculate earnings
        Double totalEarnings = deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryStatus.DELIVERED)
                .mapToDouble(d -> d.getDeliveryCost() != null ? d.getDeliveryCost() : 0.0)
                .sum();
        performance.setTotalEarnings(totalEarnings);

        // Calculate distance
        Double totalDistance = deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryStatus.DELIVERED)
                .mapToDouble(d -> d.getDistanceKm() != null ? d.getDistanceKm() : 0.0)
                .sum();
        performance.setTotalDistanceKm(totalDistance);

        // Calculate average delivery time
        List<Delivery> completedDeliveries = deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryStatus.DELIVERED)
                .filter(d -> d.getAssignedAt() != null && d.getDeliveredAt() != null)
                .collect(Collectors.toList());

        if (!completedDeliveries.isEmpty()) {
            double avgTime = completedDeliveries.stream()
                    .mapToLong(d -> ChronoUnit.MINUTES.between(d.getAssignedAt(), d.getDeliveredAt()))
                    .average()
                    .orElse(0.0);
            performance.setAverageDeliveryTime(avgTime);
        }

        // Calculate average rating
        Double avgRating = ratingRepository.calculateAverageRatingForPeriod(
                agentId, startOfDay, endOfDay
        );
        performance.setAverageRating(avgRating);

        // Calculate on-time deliveries (simplified - within estimated time)
        // In production, compare with actual ETA
        int onTime = (int) (completed * 0.85); // Mock: assume 85% on-time
        performance.setOnTimeDeliveries(onTime);
        performance.setLateDeliveries((int) completed - onTime);

        // Set timestamps
        performance.setCreatedAt(date);
        performance.setUpdatedAt(date);

        return performanceRepository.save(performance);
    }

    /**
     * Get performance for a specific date
     */
    public AgentPerformanceResponse getPerformance(Long agentId, LocalDate date) {
        Optional<AgentPerformance> perfOpt = performanceRepository.findByAgentIdAndDate(agentId, date);
        
        if (perfOpt.isEmpty()) {
            // Calculate on-the-fly if not cached
            AgentPerformance perf = calculateDailyPerformance(agentId, date);
            return mapToResponse(perf);
        }

        return mapToResponse(perfOpt.get());
    }

    /**
     * Get performance history for a date range
     */
    public List<AgentPerformanceResponse> getPerformanceHistory(
            Long agentId, LocalDate startDate, LocalDate endDate) {
        
        List<AgentPerformance> performances = performanceRepository
                .findByAgentIdAndDateBetweenOrderByDateDesc(agentId, startDate, endDate);

        return performances.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get top performers for a date
     */
    public List<AgentPerformanceResponse> getTopPerformers(LocalDate date, int limit) {
        List<AgentPerformance> performers = performanceRepository
                .findTopPerformersByRating(date);

        return performers.stream()
                .limit(limit)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get agents with low performance
     */
    public List<AgentPerformanceResponse> getLowPerformers(LocalDate date) {
        List<AgentPerformance> performers = performanceRepository
                .findLowPerformers(date, 3.0, 3);

        return performers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get aggregate statistics for all agents
     */
    public Map<String, Object> getAggregateStatistics(LocalDate date) {
        List<AgentPerformance> allPerformances = performanceRepository.findByDate(date);

        Map<String, Object> stats = new HashMap<>();
        
        int totalAgents = allPerformances.size();
        int totalDeliveries = allPerformances.stream()
                .mapToInt(AgentPerformance::getTotalDeliveries)
                .sum();
        int completedDeliveries = allPerformances.stream()
                .mapToInt(AgentPerformance::getCompletedDeliveries)
                .sum();
        double totalEarnings = allPerformances.stream()
                .mapToDouble(p -> p.getTotalEarnings() != null ? p.getTotalEarnings() : 0.0)
                .sum();
        double avgRating = allPerformances.stream()
                .filter(p -> p.getAverageRating() != null)
                .mapToDouble(AgentPerformance::getAverageRating)
                .average()
                .orElse(0.0);

        stats.put("totalAgents", totalAgents);
        stats.put("totalDeliveries", totalDeliveries);
        stats.put("completedDeliveries", completedDeliveries);
        stats.put("totalEarnings", Math.round(totalEarnings * 100.0) / 100.0);
        stats.put("averageRating", Math.round(avgRating * 100.0) / 100.0);
        stats.put("completionRate", totalDeliveries > 0 ? 
                Math.round((completedDeliveries * 100.0 / totalDeliveries) * 10.0) / 10.0 : 0.0);

        return stats;
    }

    /**
     * Map entity to response DTO
     */
    private AgentPerformanceResponse mapToResponse(AgentPerformance perf) {
        String agentName = null;
        try {
            DeliveryAgent agent = agentService.getAgentById(perf.getAgentId());
            agentName = agent.getName();
        } catch (Exception e) {
            // Agent not found
        }

        AgentPerformanceResponse response = new AgentPerformanceResponse();
        response.setAgentId(perf.getAgentId());
        response.setAgentName(agentName);
        response.setDate(perf.getDate());
        response.setTotalDeliveries(perf.getTotalDeliveries());
        response.setCompletedDeliveries(perf.getCompletedDeliveries());
        response.setCancelledDeliveries(perf.getCancelledDeliveries());
        response.setRejectedDeliveries(perf.getRejectedDeliveries());
        response.setTotalEarnings(perf.getTotalEarnings());
        response.setTotalDistanceKm(perf.getTotalDistanceKm());
        response.setTotalMinutesActive(perf.getTotalMinutesActive());
        response.setAverageDeliveryTime(perf.getAverageDeliveryTime());
        response.setAverageRating(perf.getAverageRating());
        response.setOnTimeDeliveries(perf.getOnTimeDeliveries());
        response.setLateDeliveries(perf.getLateDeliveries());

        // Calculate rates
        if (perf.getTotalDeliveries() != null && perf.getTotalDeliveries() > 0) {
            double completionRate = (perf.getCompletedDeliveries() * 100.0) / perf.getTotalDeliveries();
            response.setCompletionRate(Math.round(completionRate * 10.0) / 10.0);
        }

        if (perf.getCompletedDeliveries() != null && perf.getCompletedDeliveries() > 0) {
            double onTimeRate = (perf.getOnTimeDeliveries() * 100.0) / perf.getCompletedDeliveries();
            response.setOnTimeRate(Math.round(onTimeRate * 10.0) / 10.0);
        }

        // Get rating distribution
        Map<Integer, Long> distribution = new HashMap<>();
        List<Object[]> rawDistribution = ratingRepository.getRatingDistribution(perf.getAgentId());
        for (Object[] row : rawDistribution) {
            Integer rating = (Integer) row[0];
            Long count = (Long) row[1];
            distribution.put(rating, count);
        }
        response.setRatingDistribution(distribution);

        return response;
    }
}
