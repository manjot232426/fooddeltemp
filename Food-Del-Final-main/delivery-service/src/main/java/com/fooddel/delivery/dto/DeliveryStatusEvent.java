package com.fooddel.delivery.dto;

import com.fooddel.delivery.entity.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryStatusEvent {
    private Long deliveryId;
    private Long orderId;
    private Long agentId;
    private DeliveryStatus status;
    private LocalDateTime updatedAt;
}
