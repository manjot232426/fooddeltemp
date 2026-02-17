package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentAssignmentScore {
    private Long agentId;
    private String agentName;
    private Double distanceKm;
    private Double estimatedMinutes;
    private Double rating;
    private Integer activeDeliveries;
    private Double totalScore;
    private String reason;
}
