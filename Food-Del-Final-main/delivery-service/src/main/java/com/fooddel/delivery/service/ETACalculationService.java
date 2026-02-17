package com.fooddel.delivery.service;

import com.fooddel.delivery.entity.AgentLocation;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class ETACalculationService {

    // Average speeds in km/h
    private static final double AVERAGE_SPEED_NORMAL = 30.0;
    private static final double AVERAGE_SPEED_PEAK = 20.0;
    private static final double AVERAGE_SPEED_NIGHT = 40.0;

    // Time buffers in minutes
    private static final int PICKUP_BUFFER_MINUTES = 5;
    private static final int DROPOFF_BUFFER_MINUTES = 3;

    /**
     * Calculate ETA for delivery based on current status and location
     */
    public Integer calculateETA(Delivery delivery, AgentLocation currentLocation) {
        if (delivery.getStatus() == DeliveryStatus.DELIVERED || 
            delivery.getStatus() == DeliveryStatus.CANCELLED) {
            return 0;
        }

        double distanceKm = 0.0;
        int bufferMinutes = 0;

        switch (delivery.getStatus()) {
            case ASSIGNED:
            case ACCEPTED:
                // Agent needs to reach restaurant, then customer
                if (currentLocation != null) {
                    distanceKm = calculateDistanceToPickup(currentLocation, delivery) +
                                delivery.getDistanceKm();
                } else {
                    distanceKm = delivery.getDistanceKm() + 2.0; // Assume 2km to restaurant
                }
                bufferMinutes = PICKUP_BUFFER_MINUTES + DROPOFF_BUFFER_MINUTES;
                break;

            case ARRIVED_AT_PICKUP:
                // Waiting at restaurant
                distanceKm = delivery.getDistanceKm();
                bufferMinutes = PICKUP_BUFFER_MINUTES + DROPOFF_BUFFER_MINUTES;
                break;

            case PICKED_UP:
            case IN_TRANSIT:
            case ARRIVED_AT_DELIVERY:
                // On the way to customer
                if (currentLocation != null) {
                    distanceKm = calculateDistanceToDelivery(currentLocation, delivery);
                } else {
                    distanceKm = delivery.getDistanceKm();
                }
                bufferMinutes = DROPOFF_BUFFER_MINUTES;
                break;

            default:
                distanceKm = delivery.getDistanceKm();
                bufferMinutes = DROPOFF_BUFFER_MINUTES;
        }

        double averageSpeed = getAverageSpeed();
        double travelTimeHours = distanceKm / averageSpeed;
        int travelTimeMinutes = (int) Math.ceil(travelTimeHours * 60);

        return travelTimeMinutes + bufferMinutes;
    }

    /**
     * Calculate estimated arrival time
     */
    public LocalDateTime calculateEstimatedArrival(Delivery delivery, AgentLocation currentLocation) {
        int etaMinutes = calculateETA(delivery, currentLocation);
        return LocalDateTime.now().plusMinutes(etaMinutes);
    }

    /**
     * Calculate remaining distance to delivery location
     */
    public Double calculateRemainingDistance(Delivery delivery, AgentLocation currentLocation) {
        if (currentLocation == null) {
            return delivery.getDistanceKm();
        }

        switch (delivery.getStatus()) {
            case ASSIGNED:
            case ACCEPTED:
                return calculateDistanceToPickup(currentLocation, delivery) + delivery.getDistanceKm();
            
            case ARRIVED_AT_PICKUP:
                return delivery.getDistanceKm();
            
            case PICKED_UP:
            case IN_TRANSIT:
            case ARRIVED_AT_DELIVERY:
                return calculateDistanceToDelivery(currentLocation, delivery);
            
            default:
                return 0.0;
        }
    }

    /**
     * Get status message for customer
     */
    public String getStatusMessage(Delivery delivery, Integer etaMinutes) {
        switch (delivery.getStatus()) {
            case ASSIGNED:
                return "Looking for a delivery agent...";
            case ACCEPTED:
                return "Agent is on the way to pick up your order";
            case ARRIVED_AT_PICKUP:
                return "Agent has arrived at the restaurant";
            case PICKED_UP:
                return String.format("Your order is on the way! ETA: %d minutes", etaMinutes);
            case IN_TRANSIT:
                return String.format("Your order is on the way! ETA: %d minutes", etaMinutes);
            case ARRIVED_AT_DELIVERY:
                return "Agent has arrived at your location";
            case DELIVERED:
                return "Order delivered successfully!";
            case CANCELLED:
                return "Delivery was cancelled";
            default:
                return "Processing your delivery...";
        }
    }

    /**
     * Calculate distance from current location to pickup (restaurant)
     * Using Haversine formula for great-circle distance
     */
    private double calculateDistanceToPickup(AgentLocation location, Delivery delivery) {
        // In a real system, you would:
        // 1. Geocode the pickup address to get coordinates
        // 2. Use a routing API (Google Maps, Mapbox) for actual road distance
        // For now, we'll use a simplified calculation
        
        // Mock: assume restaurant is 2-5 km away based on delivery distance
        return Math.min(5.0, delivery.getDistanceKm() * 0.3);
    }

    /**
     * Calculate distance from current location to delivery address
     */
    private double calculateDistanceToDelivery(AgentLocation location, Delivery delivery) {
        // In a real system, you would:
        // 1. Geocode the delivery address to get coordinates
        // 2. Calculate distance using Haversine formula
        // 3. Or use a routing API for actual road distance
        
        // Mock: use a percentage of original distance based on time elapsed
        if (delivery.getPickedUpAt() != null) {
            long minutesSincePickup = java.time.Duration.between(
                delivery.getPickedUpAt(), 
                LocalDateTime.now()
            ).toMinutes();
            
            // Assume 30 km/h average speed
            double distanceTraveled = (minutesSincePickup / 60.0) * 30.0;
            double remaining = Math.max(0, delivery.getDistanceKm() - distanceTraveled);
            return remaining;
        }
        
        return delivery.getDistanceKm();
    }

    /**
     * Get average speed based on time of day
     */
    private double getAverageSpeed() {
        LocalTime now = LocalTime.now();
        
        // Peak hours: 7-10 AM, 5-8 PM
        if ((now.isAfter(LocalTime.of(7, 0)) && now.isBefore(LocalTime.of(10, 0))) ||
            (now.isAfter(LocalTime.of(17, 0)) && now.isBefore(LocalTime.of(20, 0)))) {
            return AVERAGE_SPEED_PEAK;
        }
        
        // Night hours: 10 PM - 6 AM
        if (now.isAfter(LocalTime.of(22, 0)) || now.isBefore(LocalTime.of(6, 0))) {
            return AVERAGE_SPEED_NIGHT;
        }
        
        return AVERAGE_SPEED_NORMAL;
    }

    /**
     * Haversine formula to calculate distance between two coordinates
     * Returns distance in kilometers
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }
}
