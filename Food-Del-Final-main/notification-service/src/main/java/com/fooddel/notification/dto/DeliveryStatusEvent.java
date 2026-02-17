package com.fooddel.notification.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryStatusEvent {
    private Long deliveryId;
    private Long orderId;
    private Long agentId;
    private String status;  // String to handle enum serialization
    private String eventType;
    
    // Helper method to get eventType from status
    public String getEventType() {
        if (eventType != null) {
            return eventType;
        }
        // Generate event type from status if not provided
        return status != null ? "DELIVERY_" + status : "DELIVERY_UPDATE";
    }
}
