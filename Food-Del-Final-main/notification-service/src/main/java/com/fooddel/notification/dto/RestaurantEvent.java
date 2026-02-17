package com.fooddel.notification.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantEvent {
    private Long restaurantId;
    private String restaurantName;
    private String eventType;
    private LocalDateTime timestamp;
    private Object data;
}
