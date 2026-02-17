package com.fooddel.delivery.controller;

import com.fooddel.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class DeliveryWebhookController {

    private final DeliveryService deliveryService;

    @PostMapping("/order-ready")
    public ResponseEntity<Map<String, Object>> handleOrderReady(@RequestBody Map<String, Object> payload) {
        log.info("Received order-ready webhook: {}", payload);
        
        try {
            Long orderId = ((Number) payload.get("orderId")).longValue();
            String deliveryAddress = (String) payload.get("deliveryAddress");
            
            // Create delivery assignment
            String pickupAddress = "Restaurant Location"; // TODO: Fetch from restaurant service
            deliveryService.assignDelivery(orderId, pickupAddress, deliveryAddress, null);
            
            log.info("Delivery created for order {}", orderId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Delivery created"));
        } catch (Exception e) {
            log.error("Error creating delivery: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body(Map.of("success", false, "error", e.getMessage()));
        }
    }
}
