package com.fooddel.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryTrackingInfo {
    private Long deliveryId;
    private Long agentId;
    private String agentName;
    private String agentPhone;
    private String agentVehicle;
    private Double currentLatitude;
    private Double currentLongitude;
    private String deliveryStatus;
    private Integer estimatedMinutes;
}
