package com.fooddel.delivery.dto;

import com.fooddel.delivery.entity.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryResponse {
    private Long id;
    private Long orderId;
    private Long agentId;
    private Long restaurantId;
    private Long customerId;
    private DeliveryStatus status;
    private String pickupAddress;
    private String deliveryAddress;
    private String deliveryNotes;
    private LocalDateTime assignedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private Double distanceKm;
    private Double deliveryCost;
}
