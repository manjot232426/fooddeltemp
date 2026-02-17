package com.fooddelivery.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemStatsResponse {
    private Long totalUsers;
    private Map<String, Long> usersByRole;
    private Long totalRestaurants;
    private Long totalOrders;
    private Long totalDeliveries;
    private Long activeAgents;
    private String systemStatus;
}
