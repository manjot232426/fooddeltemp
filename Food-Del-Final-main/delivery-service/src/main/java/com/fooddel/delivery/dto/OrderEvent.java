package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {

    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private String status; // Using String instead of enum to avoid dependency
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private String eventType; // ORDER_CREATED, ORDER_CONFIRMED, ORDER_CANCELLED, STATUS_CHANGED
}
