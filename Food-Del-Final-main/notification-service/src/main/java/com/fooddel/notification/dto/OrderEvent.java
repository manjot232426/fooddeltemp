package com.fooddel.notification.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    private Long orderId;
    private Long customerId;  // Changed from userId to match Order Service
    private Long restaurantId;
    private BigDecimal totalAmount;
    private String status;  // String to handle enum serialization
    private String deliveryAddress;  // Added to match Order Service
    private String eventType;
}
