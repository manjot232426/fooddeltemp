package com.fooddelivery.user_service.service;

import com.fooddelivery.user_service.Role;
import com.fooddelivery.user_service.User;
import com.fooddelivery.user_service.UserRepository;
import com.fooddelivery.user_service.dto.ServiceHealthResponse;
import com.fooddelivery.user_service.dto.SystemStatsResponse;
import com.fooddelivery.user_service.dto.UserListResponse;
import com.netflix.discovery.EurekaClient;
import com.netflix.discovery.shared.Application;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final EurekaClient eurekaClient;
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Get all users with pagination
     */
    public Page<UserListResponse> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> users = userRepository.findAll(pageable);
        
        return users.map(this::mapToUserListResponse);
    }

    /**
     * Get user by ID
     */
    public UserListResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return mapToUserListResponse(user);
    }

    /**
     * Update user role
     */
    @Transactional
    public UserListResponse updateUserRole(Long id, Role newRole) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        Role oldRole = user.getRole();
        user.setRole(newRole);
        User updatedUser = userRepository.save(user);
        
        log.info("Admin updated user {} role from {} to {}", id, oldRole, newRole);
        
        return mapToUserListResponse(updatedUser);
    }

    /**
     * Delete user (soft delete by setting role to null or hard delete)
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        // Prevent deleting admin users
        if (user.getRole() == Role.ADMIN) {
            throw new RuntimeException("Cannot delete admin users");
        }
        
        userRepository.delete(user);
        log.info("Admin deleted user {}", id);
    }

    /**
     * Search users by email, name, or role
     */
    public List<UserListResponse> searchUsers(String query, Role role) {
        List<User> users;
        
        if (role != null && query != null && !query.isEmpty()) {
            users = userRepository.findByRoleAndNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                    role, query, query);
        } else if (role != null) {
            users = userRepository.findByRole(role);
        } else if (query != null && !query.isEmpty()) {
            users = userRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query);
        } else {
            users = userRepository.findAll();
        }
        
        return users.stream()
                .map(this::mapToUserListResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get system statistics
     */
    public SystemStatsResponse getSystemStats() {
        // Get user statistics
        Long totalUsers = userRepository.count();
        Map<String, Long> usersByRole = new HashMap<>();
        
        for (Role role : Role.values()) {
            Long count = userRepository.countByRole(role);
            usersByRole.put(role.name(), count);
        }
        
        // Try to get statistics from other services
        Long totalRestaurants = getServiceCount("RESTAURANT-SERVICE", "/api/restaurants");
        Long totalOrders = getServiceCount("ORDER-SERVICE", "/api/orders");
        Long totalDeliveries = getServiceCount("DELIVERY-SERVICE", "/api/deliveries");
        Long activeAgents = getServiceCount("DELIVERY-SERVICE", "/api/agents/available");
        
        return SystemStatsResponse.builder()
                .totalUsers(totalUsers)
                .usersByRole(usersByRole)
                .totalRestaurants(totalRestaurants)
                .totalOrders(totalOrders)
                .totalDeliveries(totalDeliveries)
                .activeAgents(activeAgents)
                .systemStatus("OPERATIONAL")
                .build();
    }

    /**
     * Get health status of all services
     */
    public ServiceHealthResponse.SystemHealthResponse getServicesHealth() {
        List<Application> applications = eurekaClient.getApplications().getRegisteredApplications();
        
        List<ServiceHealthResponse> services = applications.stream()
                .map(app -> ServiceHealthResponse.builder()
                        .serviceName(app.getName())
                        .status(app.getInstances().isEmpty() ? "DOWN" : "UP")
                        .instanceCount(app.getInstances().size())
                        .url(app.getInstances().isEmpty() ? "N/A" : 
                             app.getInstances().get(0).getHomePageUrl())
                        .build())
                .collect(Collectors.toList());
        
        long healthyServices = services.stream()
                .filter(s -> "UP".equals(s.getStatus()))
                .count();
        
        String overallStatus = healthyServices == services.size() ? "HEALTHY" : 
                              healthyServices > 0 ? "DEGRADED" : "DOWN";
        
        return ServiceHealthResponse.SystemHealthResponse.builder()
                .overallStatus(overallStatus)
                .totalServices(services.size())
                .healthyServices((int) healthyServices)
                .unhealthyServices(services.size() - (int) healthyServices)
                .services(services)
                .build();
    }

    /**
     * Helper method to get count from other services
     */
    private Long getServiceCount(String serviceName, String endpoint) {
        try {
            Application app = eurekaClient.getApplication(serviceName);
            if (app != null && !app.getInstances().isEmpty()) {
                String url = app.getInstances().get(0).getHomePageUrl() + endpoint;
                Object[] response = restTemplate.getForObject(url, Object[].class);
                return response != null ? (long) response.length : 0L;
            }
        } catch (Exception e) {
            log.warn("Failed to get count from {}: {}", serviceName, e.getMessage());
        }
        return 0L;
    }

    /**
     * Map User entity to UserListResponse DTO
     */
    private UserListResponse mapToUserListResponse(User user) {
        return UserListResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
