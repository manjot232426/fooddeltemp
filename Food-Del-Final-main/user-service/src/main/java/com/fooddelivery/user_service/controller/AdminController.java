package com.fooddelivery.user_service.controller;

import com.fooddelivery.user_service.Role;
import com.fooddelivery.user_service.User;
import com.fooddelivery.user_service.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalUsers = userRepository.count();
        long customers = userRepository.countByRole(Role.CUSTOMER);
        long owners = userRepository.countByRole(Role.OWNER);
        long agents = userRepository.countByRole(Role.AGENT);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("customers", customers);
        stats.put("owners", owners);
        stats.put("agents", agents);
        stats.put("totalOrders", 0); // TODO: Call order service
        stats.put("activeDeliveries", 0); // TODO: Call delivery service
        stats.put("totalRestaurants", 0); // TODO: Call restaurant service
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("userService", "UP");
        health.put("orderService", "UP");
        health.put("deliveryService", "UP");
        health.put("restaurantService", "UP");
        health.put("paymentService", "UP");
        
        return ResponseEntity.ok(health);
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<User> userPage = userRepository.findAll(PageRequest.of(page, size));
        
        Map<String, Object> response = new HashMap<>();
        response.put("users", userPage.getContent());
        response.put("totalPages", userPage.getTotalPages());
        response.put("totalElements", userPage.getTotalElements());
        response.put("currentPage", page);
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<User> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String status = payload.get("status");
        // For now, just return the user as-is
        // TODO: Add status field to User entity
        
        return ResponseEntity.ok(user);
    }
}
