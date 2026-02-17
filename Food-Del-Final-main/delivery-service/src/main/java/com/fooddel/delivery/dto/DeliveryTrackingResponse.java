package com.fooddel.delivery.dto;

import com.fooddel.delivery.entity.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryTrackingResponse {
    private Long deliveryId;
    private Long orderId;
    private DeliveryStatus status;
    private String pickupAddress;
    private String deliveryAddress;
    private String agentName;
    private String agentPhone;
    private LocationResponse currentLocation;
    private Integer estimatedMinutes;
    private LocalDateTime estimatedArrival;
    private Double distanceRemainingKm;
    private String statusMessage;
}
