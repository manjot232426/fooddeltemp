package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEvent {
    private Long orderId;
    private String status; // "PAYMENT_SUCCESS"
    private String pickupAddress;
    private String deliveryAddress;
}
