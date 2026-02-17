package com.fooddelivery.restaurant.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantEvent {
    private String eventId;
    private EventType eventType;
    private LocalDateTime timestamp;
    private RestaurantEventData data;
    private EventMetadata metadata;
    
    public RestaurantEvent(EventType eventType, RestaurantEventData data, EventMetadata metadata) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now();
        this.data = data;
        this.metadata = metadata;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RestaurantEventData {
        private Long restaurantId;
        private String name;
        private String description;
        private String address;
        private String phone;
        private Long ownerId;
        private Boolean active;
        private String oldName;
        private String oldDescription;
        private Boolean oldActive;
        private String reason;
    }
}
