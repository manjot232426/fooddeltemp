package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignDeliveryRequest {
    private Long orderId;
    private String pickupAddress;
    private String deliveryAddress;
    private String deliveryNotes;
}
