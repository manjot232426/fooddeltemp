package com.fooddel.delivery.controller;

import com.fooddel.delivery.dto.AgentAssignmentScore;
import com.fooddel.delivery.dto.AgentPerformanceResponse;
import com.fooddel.delivery.dto.AgentRatingRequest;
import com.fooddel.delivery.dto.AgentRatingResponse;
import com.fooddel.delivery.entity.AgentRating;
import com.fooddel.delivery.exception.ErrorResponse;
import com.fooddel.delivery.service.AgentRatingService;
import com.fooddel.delivery.service.PerformanceAnalyticsService;
import com.fooddel.delivery.service.SmartAssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AgentAnalyticsController {

    @Autowired
    private AgentRatingService ratingService;

    @Autowired
    private PerformanceAnalyticsService performanceService;

    @Autowired
    private SmartAssignmentService smartAssignmentService;

    // ========== RATING ENDPOINTS ==========

    /**
     * Submit a rating for an agent after delivery
     * POST /api/deliveries/{deliveryId}/rate
     */
    @PostMapping("/deliveries/{deliveryId}/rate")
    public ResponseEntity<AgentRating> rateAgent(
            @PathVariable Long deliveryId,
            @RequestBody AgentRatingRequest request) {
        
        AgentRating rating = ratingService.rateAgent(
                deliveryId,
                request.getCustomerId(),
                request.getRating(),
                request.getComment(),
                request.getTags()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }

    /**
     * Get all ratings for an agent
     * GET /api/agents/{agentId}/ratings
     */
    @GetMapping("/agents/{agentId}/ratings")
    public ResponseEntity<List<AgentRatingResponse>> getAgentRatings(@PathVariable Long agentId) {
        List<AgentRatingResponse> ratings = ratingService.getAgentRatings(agentId);
        return ResponseEntity.ok(ratings);
    }

    /**
     * Get recent ratings for an agent
     * GET /api/agents/{agentId}/ratings/recent
     */
    @GetMapping("/agents/{agentId}/ratings/recent")
    public ResponseEntity<List<AgentRatingResponse>> getRecentRatings(@PathVariable Long agentId) {
        List<AgentRatingResponse> ratings = ratingService.getRecentRatings(agentId);
        return ResponseEntity.ok(ratings);
    }

    /**
     * Get average rating for an agent
     * GET /api/agents/{agentId}/ratings/average
     */
    @GetMapping("/agents/{agentId}/ratings/average")
    public ResponseEntity<Map<String, Object>> getAverageRating(@PathVariable Long agentId) {
        Double avgRating = ratingService.getAverageRating(agentId);
        return ResponseEntity.ok(Map.of("agentId", agentId, "averageRating", avgRating != null ? avgRating : 0.0));
    }

    /**
     * Get rating statistics for an agent
     * GET /api/agents/{agentId}/ratings/statistics
     */
    @GetMapping("/agents/{agentId}/ratings/statistics")
    public ResponseEntity<Map<String, Object>> getRatingStatistics(@PathVariable Long agentId) {
        Map<String, Object> stats = ratingService.getRatingStatistics(agentId);
        return ResponseEntity.ok(stats);
    }

    // ========== PERFORMANCE ENDPOINTS ==========

    /**
     * Get performance for a specific date
     * GET /api/agents/{agentId}/performance?date=2026-02-11
     */
    @GetMapping("/agents/{agentId}/performance")
    public ResponseEntity<AgentPerformanceResponse> getPerformance(
            @PathVariable Long agentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        LocalDate targetDate = date != null ? date : LocalDate.now();
        AgentPerformanceResponse performance = performanceService.getPerformance(agentId, targetDate);
        return ResponseEntity.ok(performance);
    }

    /**
     * Get performance history for a date range
     * GET /api/agents/{agentId}/performance/history?startDate=...&endDate=...
     */
    @GetMapping("/agents/{agentId}/performance/history")
    public ResponseEntity<List<AgentPerformanceResponse>> getPerformanceHistory(
            @PathVariable Long agentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<AgentPerformanceResponse> history = performanceService.getPerformanceHistory(
                agentId, startDate, endDate
        );
        return ResponseEntity.ok(history);
    }

    /**
     * Calculate and update daily performance
     * POST /api/agents/{agentId}/performance/calculate?date=2026-02-11
     */
    @PostMapping("/agents/{agentId}/performance/calculate")
    public ResponseEntity<AgentPerformanceResponse> calculatePerformance(
            @PathVariable Long agentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        LocalDate targetDate = date != null ? date : LocalDate.now();
        performanceService.calculateDailyPerformance(agentId, targetDate);
        AgentPerformanceResponse performance = performanceService.getPerformance(agentId, targetDate);
        return ResponseEntity.ok(performance);
    }

    /**
     * Get top performers for a date
     * GET /api/performance/top?date=2026-02-11&limit=10
     */
    @GetMapping("/performance/top")
    public ResponseEntity<List<AgentPerformanceResponse>> getTopPerformers(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "10") int limit) {
        
        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<AgentPerformanceResponse> topPerformers = performanceService.getTopPerformers(targetDate, limit);
        return ResponseEntity.ok(topPerformers);
    }

    /**
     * Get low performers for a date
     * GET /api/performance/low?date=2026-02-11
     */
    @GetMapping("/performance/low")
    public ResponseEntity<List<AgentPerformanceResponse>> getLowPerformers(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<AgentPerformanceResponse> lowPerformers = performanceService.getLowPerformers(targetDate);
        return ResponseEntity.ok(lowPerformers);
    }

    /**
     * Get aggregate statistics for all agents
     * GET /api/performance/aggregate?date=2026-02-11
     */
    @GetMapping("/performance/aggregate")
    public ResponseEntity<Map<String, Object>> getAggregateStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        LocalDate targetDate = date != null ? date : LocalDate.now();
        Map<String, Object> stats = performanceService.getAggregateStatistics(targetDate);
        return ResponseEntity.ok(stats);
    }

    // ========== SMART ASSIGNMENT ENDPOINTS ==========

    /**
     * Get assignment scores for all available agents (for debugging/admin)
     * GET /api/assignment/scores?pickupAddress=...&deliveryAddress=...
     */
    @GetMapping("/assignment/scores")
    public ResponseEntity<List<AgentAssignmentScore>> getAssignmentScores(
            @RequestParam String pickupAddress,
            @RequestParam String deliveryAddress) {
        
        List<AgentAssignmentScore> scores = smartAssignmentService.getAssignmentScores(
                pickupAddress, deliveryAddress
        );
        return ResponseEntity.ok(scores);
    }

    // ========== EXCEPTION HANDLERS ==========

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
}
