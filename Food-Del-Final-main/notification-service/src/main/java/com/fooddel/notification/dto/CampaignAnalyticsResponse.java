package com.fooddel.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignAnalyticsResponse {
    private Long campaignId;
    private String campaignName;
    private Integer totalRecipients;
    private Integer sentCount;
    private Integer deliveredCount;
    private Integer openedCount;
    private Integer clickedCount;
    private Integer conversionCount;
    private Double deliveryRate;
    private Double openRate;
    private Double clickRate;
    private Double conversionRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
