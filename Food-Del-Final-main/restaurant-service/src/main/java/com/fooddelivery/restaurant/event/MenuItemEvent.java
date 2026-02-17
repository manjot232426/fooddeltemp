package com.fooddelivery.restaurant.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemEvent {
    private String eventId;
    private EventType eventType;
    private LocalDateTime timestamp;
    private MenuItemEventData data;
    private EventMetadata metadata;
    
    public MenuItemEvent(EventType eventType, MenuItemEventData data, EventMetadata metadata) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now();
        this.data = data;
        this.metadata = metadata;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MenuItemEventData {
        private Long menuItemId;
        private Long restaurantId;
        private String name;
        private String description;
        private BigDecimal price;
        private String category;
        private Boolean available;
        private String oldName;
        private BigDecimal oldPrice;
        private Boolean oldAvailable;
    }
}
