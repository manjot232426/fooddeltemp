package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentRatingResponse {
    private Long id;
    private Long agentId;
    private String agentName;
    private Long deliveryId;
    private Integer rating;
    private String comment;
    private String tags;
    private LocalDateTime createdAt;
}
