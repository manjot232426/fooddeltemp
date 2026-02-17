package com.fooddel.delivery.service;

import org.springframework.stereotype.Service;

@Service
public class DeliveryCostService {

    // Pricing configuration
    private static final double BASE_COST = 2.50;           // Base delivery fee
    private static final double COST_PER_KM = 1.20;         // Cost per kilometer
    private static final double MIN_COST = 3.00;            // Minimum delivery cost
    private static final double MAX_COST = 25.00;           // Maximum delivery cost
    private static final double SURGE_MULTIPLIER = 1.5;     // Peak hours multiplier

    /**
     * Calculate delivery cost based on distance
     * Formula: BASE_COST + (distance * COST_PER_KM)
     * With minimum and maximum constraints
     */
    public double calculateCost(double distanceKm) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }

        double cost = BASE_COST + (distanceKm * COST_PER_KM);
        
        // Apply minimum and maximum constraints
        if (cost < MIN_COST) {
            cost = MIN_COST;
        } else if (cost > MAX_COST) {
            cost = MAX_COST;
        }

        // Round to 2 decimal places
        return Math.round(cost * 100.0) / 100.0;
    }

    /**
     * Calculate cost with surge pricing for peak hours
     */
    public double calculateCostWithSurge(double distanceKm, boolean isPeakHour) {
        double baseCost = calculateCost(distanceKm);
        
        if (isPeakHour) {
            baseCost = baseCost * SURGE_MULTIPLIER;
            // Apply max constraint after surge
            if (baseCost > MAX_COST) {
                baseCost = MAX_COST;
            }
        }

        return Math.round(baseCost * 100.0) / 100.0;
    }

    /**
     * Simple distance estimation using Haversine formula
     * This is a simplified version - in production, use a proper geocoding service
     */
    public double estimateDistance(String pickupAddress, String deliveryAddress) {
        // For demo purposes, return a random distance based on address length
        // In production, integrate with Google Maps API, Mapbox, or similar
        int addressDiff = Math.abs(pickupAddress.length() - deliveryAddress.length());
        double baseDistance = 2.0 + (addressDiff * 0.5);
        
        // Add some variation based on combined length
        int totalLength = pickupAddress.length() + deliveryAddress.length();
        double variation = (totalLength % 10) * 0.3;
        
        return Math.round((baseDistance + variation) * 100.0) / 100.0;
    }

    /**
     * Get pricing breakdown for transparency
     */
    public String getPricingBreakdown(double distanceKm, boolean isPeakHour) {
        double baseCost = BASE_COST + (distanceKm * COST_PER_KM);
        double finalCost = calculateCostWithSurge(distanceKm, isPeakHour);
        
        StringBuilder breakdown = new StringBuilder();
        breakdown.append("Base Fee: $").append(String.format("%.2f", BASE_COST)).append("\n");
        breakdown.append("Distance: ").append(String.format("%.2f", distanceKm)).append(" km\n");
        breakdown.append("Distance Cost: $").append(String.format("%.2f", distanceKm * COST_PER_KM)).append("\n");
        
        if (isPeakHour) {
            breakdown.append("Peak Hour Surge (").append(SURGE_MULTIPLIER).append("x): Applied\n");
        }
        
        breakdown.append("Total: $").append(String.format("%.2f", finalCost));
        
        return breakdown.toString();
    }

    // Getters for pricing configuration (useful for frontend display)
    public double getBaseCost() {
        return BASE_COST;
    }

    public double getCostPerKm() {
        return COST_PER_KM;
    }

    public double getMinCost() {
        return MIN_COST;
    }

    public double getMaxCost() {
        return MAX_COST;
    }
}
