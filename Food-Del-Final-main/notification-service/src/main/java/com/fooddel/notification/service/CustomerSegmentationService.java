package com.fooddel.notification.service;

import com.fooddel.notification.enums.SegmentType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerSegmentationService {

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Get list of customer IDs based on segment criteria
     */
    public List<Long> getCustomersBySegment(SegmentType segmentType, Map<String, Object> criteria) {
        log.info("Getting customers for segment: {} with criteria: {}", segmentType, criteria);
        
        return switch (segmentType) {
            case ALL_CUSTOMERS -> getAllCustomers();
            case BY_LOCATION -> getCustomersByLocation(criteria);
            case BY_ORDER_COUNT -> getCustomersByOrderCount(criteria);
            case BY_TOTAL_SPENT -> getCustomersByTotalSpent(criteria);
            case INACTIVE_CUSTOMERS -> getInactiveCustomers(criteria);
            case NEW_CUSTOMERS -> getNewCustomers(criteria);
        };
    }

    /**
     * Get estimated count of customers in segment
     */
    public Integer getSegmentSize(SegmentType segmentType, Map<String, Object> criteria) {
        List<Long> customers = getCustomersBySegment(segmentType, criteria);
        return customers.size();
    }

    /**
     * Get human-readable description of segment
     */
    public String getSegmentDescription(SegmentType segmentType, Map<String, Object> criteria) {
        return switch (segmentType) {
            case ALL_CUSTOMERS -> "All registered customers";
            case BY_LOCATION -> String.format("Customers in %s", criteria.getOrDefault("city", "specified location"));
            case BY_ORDER_COUNT -> String.format("Customers with %s to %s orders", 
                    criteria.getOrDefault("minOrders", 0), 
                    criteria.getOrDefault("maxOrders", "unlimited"));
            case BY_TOTAL_SPENT -> String.format("Customers who spent $%s to $%s", 
                    criteria.getOrDefault("minAmount", 0), 
                    criteria.getOrDefault("maxAmount", "unlimited"));
            case INACTIVE_CUSTOMERS -> String.format("Customers inactive for %s days", 
                    criteria.getOrDefault("inactiveDays", 30));
            case NEW_CUSTOMERS -> String.format("Customers registered in last %s days", 
                    criteria.getOrDefault("registeredDays", 7));
        };
    }

    private List<Long> getAllCustomers() {
        try {
            // Call user service to get all customers
            String url = "http://user-service:8081/api/users";
            // This would return user list, extract customer IDs
            // For now, return mock data
            log.info("Fetching all customers from user service");
            return List.of(1L, 2L, 3L, 4L, 5L); // Mock data
        } catch (Exception e) {
            log.error("Error fetching all customers: {}", e.getMessage());
            return List.of(1L, 2L, 3L, 4L, 5L); // Fallback mock data
        }
    }

    private List<Long> getCustomersByLocation(Map<String, Object> criteria) {
        try {
            String city = (String) criteria.get("city");
            log.info("Fetching customers in city: {}", city);
            // Call user service with location filter
            // For now, return mock data
            return List.of(1L, 2L, 3L); // Mock data
        } catch (Exception e) {
            log.error("Error fetching customers by location: {}", e.getMessage());
            return List.of(1L, 2L, 3L);
        }
    }

    private List<Long> getCustomersByOrderCount(Map<String, Object> criteria) {
        try {
            Integer minOrders = (Integer) criteria.getOrDefault("minOrders", 0);
            Integer maxOrders = (Integer) criteria.getOrDefault("maxOrders", Integer.MAX_VALUE);
            log.info("Fetching customers with {} to {} orders", minOrders, maxOrders);
            // Call order service to get customers with order count in range
            // For now, return mock data
            return List.of(2L, 3L, 4L); // Mock data
        } catch (Exception e) {
            log.error("Error fetching customers by order count: {}", e.getMessage());
            return List.of(2L, 3L, 4L);
        }
    }

    private List<Long> getCustomersByTotalSpent(Map<String, Object> criteria) {
        try {
            Double minAmount = ((Number) criteria.getOrDefault("minAmount", 0)).doubleValue();
            Double maxAmount = ((Number) criteria.getOrDefault("maxAmount", Double.MAX_VALUE)).doubleValue();
            log.info("Fetching customers who spent ${} to ${}", minAmount, maxAmount);
            // Call order service to get customers with total spent in range
            // For now, return mock data
            return List.of(3L, 4L, 5L); // Mock data
        } catch (Exception e) {
            log.error("Error fetching customers by total spent: {}", e.getMessage());
            return List.of(3L, 4L, 5L);
        }
    }

    private List<Long> getInactiveCustomers(Map<String, Object> criteria) {
        try {
            Integer inactiveDays = (Integer) criteria.getOrDefault("inactiveDays", 30);
            log.info("Fetching customers inactive for {} days", inactiveDays);
            // Call order service to get customers with no orders in X days
            // For now, return mock data
            return List.of(1L, 5L); // Mock data
        } catch (Exception e) {
            log.error("Error fetching inactive customers: {}", e.getMessage());
            return List.of(1L, 5L);
        }
    }

    private List<Long> getNewCustomers(Map<String, Object> criteria) {
        try {
            Integer registeredDays = (Integer) criteria.getOrDefault("registeredDays", 7);
            log.info("Fetching customers registered in last {} days", registeredDays);
            // Call user service to get recently registered customers
            // For now, return mock data
            return List.of(4L, 5L); // Mock data
        } catch (Exception e) {
            log.error("Error fetching new customers: {}", e.getMessage());
            return List.of(4L, 5L);
        }
    }
}
