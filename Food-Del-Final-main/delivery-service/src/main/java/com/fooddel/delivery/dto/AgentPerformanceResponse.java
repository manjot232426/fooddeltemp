package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentPerformanceResponse {
    private Long agentId;
    private String agentName;
    private LocalDate date;
    private Integer totalDeliveries;
    private Integer completedDeliveries;
    private Integer cancelledDeliveries;
    private Integer rejectedDeliveries;
    private Double totalEarnings;
    private Double totalDistanceKm;
    private Integer totalMinutesActive;
    private Double averageDeliveryTime;
    private Double averageRating;
    private Integer onTimeDeliveries;
    private Integer lateDeliveries;
    private Double completionRate;
    private Double onTimeRate;
    private Map<Integer, Long> ratingDistribution;
}
