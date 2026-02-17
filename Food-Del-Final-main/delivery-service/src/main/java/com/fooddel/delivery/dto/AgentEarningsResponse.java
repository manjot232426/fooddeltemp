package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentEarningsResponse {
    private Long agentId;
    private Double todayEarnings;
    private Integer todayDeliveries;
    private Double weekEarnings;
    private Integer weekDeliveries;
    private Double monthEarnings;
    private Integer monthDeliveries;
    private Double averageEarningsPerDelivery;
}
