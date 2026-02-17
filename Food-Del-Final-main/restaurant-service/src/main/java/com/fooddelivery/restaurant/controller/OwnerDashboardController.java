package com.fooddelivery.restaurant.controller;

import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.security.UserContext;
import com.fooddelivery.restaurant.service.OwnerDashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/owner")
@RequiredArgsConstructor
@Slf4j
public class OwnerDashboardController {

    private final OwnerDashboardService dashboardService;

    /**
     * Get all restaurants owned by current user
     * GET /api/owner/restaurants
     */
    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantResponseDto>> getMyRestaurants() {
        Long ownerId = UserContext.getCurrentUserId();
        log.info("Owner {} requesting their restaurants", ownerId);
        
        List<RestaurantResponseDto> restaurants = dashboardService.getOwnerRestaurants(ownerId);
        return ResponseEntity.ok(restaurants);
    }

    /**
     * Get restaurant statistics
     * GET /api/owner/restaurants/{id}/stats
     */
    @GetMapping("/restaurants/{id}/stats")
    public ResponseEntity<Map<String, Object>> getRestaurantStats(@PathVariable Long id) {
        Long ownerId = UserContext.getCurrentUserId();
        log.info("Owner {} requesting stats for restaurant {}", ownerId, id);
        
        Map<String, Object> stats = dashboardService.getRestaurantStats(id, ownerId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Get owner dashboard summary
     * GET /api/owner/dashboard
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Long ownerId = UserContext.getCurrentUserId();
        log.info("Owner {} requesting dashboard", ownerId);
        
        Map<String, Object> dashboard = dashboardService.getOwnerDashboard(ownerId);
        return ResponseEntity.ok(dashboard);
    }
}
