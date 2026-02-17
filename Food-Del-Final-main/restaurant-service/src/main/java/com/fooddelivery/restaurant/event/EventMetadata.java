package com.fooddelivery.restaurant.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventMetadata {
    private Long userId;
    private String userRole;
    private String ipAddress;
}
