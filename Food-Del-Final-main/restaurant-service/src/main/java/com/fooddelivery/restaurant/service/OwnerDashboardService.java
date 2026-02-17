package com.fooddelivery.restaurant.service;

import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.exception.ForbiddenException;
import com.fooddelivery.restaurant.exception.ResourceNotFoundException;
import com.fooddelivery.restaurant.mapper.RestaurantMapper;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.restaurant.security.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OwnerDashboardService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantMapper restaurantMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Get all restaurants owned by the user
     */
    public List<RestaurantResponseDto> getOwnerRestaurants(Long ownerId) {
        List<Restaurant> restaurants = restaurantRepository.findByOwnerId(ownerId);
        
        return restaurants.stream()
                .map(restaurantMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get statistics for a specific restaurant
     */
    public Map<String, Object> getRestaurantStats(Long restaurantId, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));
        
        // Verify ownership
        if (!restaurant.getOwnerId().equals(ownerId) && !UserContext.isAdmin()) {
            throw new ForbiddenException("You are not authorized to view this restaurant's statistics");
        }
        
        Map<String, Object> stats = new HashMap<>();
        
        // Restaurant info
        stats.put("restaurantId", restaurant.getId());
        stats.put("restaurantName", restaurant.getName());
        stats.put("active", restaurant.getActive());
        
        // Menu statistics
        Long totalMenuItems = menuItemRepository.countByRestaurantId(restaurantId);
        Long availableMenuItems = menuItemRepository.countByRestaurantIdAndAvailable(restaurantId, true);
        
        stats.put("totalMenuItems", totalMenuItems);
        stats.put("availableMenuItems", availableMenuItems);
        stats.put("unavailableMenuItems", totalMenuItems - availableMenuItems);
        
        // Try to get order statistics from order service
        try {
            Long totalOrders = getOrderCount(restaurantId);
            stats.put("totalOrders", totalOrders);
        } catch (Exception e) {
            log.warn("Failed to get order count for restaurant {}: {}", restaurantId, e.getMessage());
            stats.put("totalOrders", 0L);
        }
        
        return stats;
    }

    /**
     * Get owner dashboard summary
     */
    public Map<String, Object> getOwnerDashboard(Long ownerId) {
        List<Restaurant> restaurants = restaurantRepository.findByOwnerId(ownerId);
        
        Map<String, Object> dashboard = new HashMap<>();
        
        // Restaurant summary
        dashboard.put("totalRestaurants", restaurants.size());
        dashboard.put("activeRestaurants", restaurants.stream().filter(Restaurant::getActive).count());
        dashboard.put("inactiveRestaurants", restaurants.stream().filter(r -> !r.getActive()).count());
        
        // Menu items summary
        Long totalMenuItems = 0L;
        Long availableMenuItems = 0L;
        
        for (Restaurant restaurant : restaurants) {
            Long restaurantMenuItems = menuItemRepository.countByRestaurantId(restaurant.getId());
            Long restaurantAvailableItems = menuItemRepository.countByRestaurantIdAndAvailable(restaurant.getId(), true);
            
            totalMenuItems += restaurantMenuItems;
            availableMenuItems += restaurantAvailableItems;
        }
        
        dashboard.put("totalMenuItems", totalMenuItems);
        dashboard.put("availableMenuItems", availableMenuItems);
        
        // Orders summary
        Long totalOrders = 0L;
        for (Restaurant restaurant : restaurants) {
            try {
                totalOrders += getOrderCount(restaurant.getId());
            } catch (Exception e) {
                log.warn("Failed to get order count for restaurant {}: {}", restaurant.getId(), e.getMessage());
            }
        }
        dashboard.put("totalOrders", totalOrders);
        
        // Restaurant list
        List<Map<String, Object>> restaurantList = restaurants.stream()
                .map(r -> {
                    Map<String, Object> restaurantInfo = new HashMap<>();
                    restaurantInfo.put("id", r.getId());
                    restaurantInfo.put("name", r.getName());
                    restaurantInfo.put("active", r.getActive());
                    restaurantInfo.put("menuItems", menuItemRepository.countByRestaurantId(r.getId()));
                    return restaurantInfo;
                })
                .collect(Collectors.toList());
        
        dashboard.put("restaurants", restaurantList);
        
        // Add missing fields required by frontend (mocked for now until cross-service analytics are fully implemented)
        dashboard.put("todayOrders", 0L);
        dashboard.put("todayRevenue", 0.0);
        dashboard.put("todayRevenueTrend", 0);
        dashboard.put("pendingOrders", 0L);
        dashboard.put("avgRating", 0.0);
        dashboard.put("recentOrders", List.of());
        dashboard.put("revenueData", List.of(
            Map.of("name", "Mon", "value", 0),
            Map.of("name", "Tue", "value", 0),
            Map.of("name", "Wed", "value", 0),
            Map.of("name", "Thu", "value", 0),
            Map.of("name", "Fri", "value", 0),
            Map.of("name", "Sat", "value", 0),
            Map.of("name", "Sun", "value", 0)
        ));
        
        return dashboard;
    }

    /**
     * Helper method to get order count from order service
     */
    private Long getOrderCount(Long restaurantId) {
        try {
            // Try to call order service via service discovery
            String url = "http://order-service:8083/api/orders/restaurant/" + restaurantId;
            Object[] orders = restTemplate.getForObject(url, Object[].class);
            return orders != null ? (long) orders.length : 0L;
        } catch (Exception e) {
            log.debug("Could not fetch orders from order service: {}", e.getMessage());
            return 0L;
        }
    }
}
