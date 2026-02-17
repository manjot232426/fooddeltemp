package com.fooddel.delivery.dto;

import com.fooddel.delivery.entity.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentDeliveryResponse {
    private Long id;
    private Long orderId;
    private String pickupAddress;
    private String deliveryAddress;
    private String deliveryNotes;
    private DeliveryStatus status;
    private LocalDateTime assignedAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;
    private Double distanceKm;
    private Double deliveryCost;
    private String customerPhone;
    private String restaurantPhone;
}
