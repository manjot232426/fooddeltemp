package com.fooddel.delivery.controller;

import com.fooddel.delivery.service.DeliveryCostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/delivery-cost")
public class DeliveryCostController {

    @Autowired
    private DeliveryCostService costService;

    // Calculate cost based on distance
    @GetMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculateCost(
            @RequestParam double distanceKm,
            @RequestParam(required = false, defaultValue = "false") boolean isPeakHour) {
        
        double cost = costService.calculateCostWithSurge(distanceKm, isPeakHour);
        String breakdown = costService.getPricingBreakdown(distanceKm, isPeakHour);
        
        Map<String, Object> response = new HashMap<>();
        response.put("distanceKm", distanceKm);
        response.put("cost", cost);
        response.put("isPeakHour", isPeakHour);
        response.put("breakdown", breakdown);
        
        return ResponseEntity.ok(response);
    }

    // Estimate cost based on addresses
    @PostMapping("/estimate")
    public ResponseEntity<Map<String, Object>> estimateCost(@RequestBody Map<String, String> addresses) {
        String pickupAddress = addresses.get("pickupAddress");
        String deliveryAddress = addresses.get("deliveryAddress");
        
        if (pickupAddress == null || deliveryAddress == null) {
            return ResponseEntity.badRequest().build();
        }
        
        double distance = costService.estimateDistance(pickupAddress, deliveryAddress);
        double cost = costService.calculateCost(distance);
        
        Map<String, Object> response = new HashMap<>();
        response.put("pickupAddress", pickupAddress);
        response.put("deliveryAddress", deliveryAddress);
        response.put("estimatedDistanceKm", distance);
        response.put("estimatedCost", cost);
        response.put("note", "This is an estimated cost. Actual cost may vary.");
        
        return ResponseEntity.ok(response);
    }

    // Get pricing configuration
    @GetMapping("/pricing-info")
    public ResponseEntity<Map<String, Object>> getPricingInfo() {
        Map<String, Object> pricing = new HashMap<>();
        pricing.put("baseCost", costService.getBaseCost());
        pricing.put("costPerKm", costService.getCostPerKm());
        pricing.put("minCost", costService.getMinCost());
        pricing.put("maxCost", costService.getMaxCost());
        pricing.put("currency", "USD");
        
        return ResponseEntity.ok(pricing);
    }
}
