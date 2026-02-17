package com.fooddel.notification.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryEvent {
    private Long deliveryId;
    private Long orderId;
    private Long agentId;
    private String status;  // String to handle enum serialization
}
