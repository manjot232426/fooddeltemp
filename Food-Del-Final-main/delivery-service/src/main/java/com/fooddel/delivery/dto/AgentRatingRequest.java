package com.fooddel.delivery.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentRatingRequest {
    private Integer rating; // 1-5
    private String comment;
    private String tags; // Comma-separated
    private Long customerId;
}
