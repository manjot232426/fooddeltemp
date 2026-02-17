package com.fooddel.notification.dto;

import com.fooddel.notification.enums.CampaignStatus;
import com.fooddel.notification.enums.SegmentType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignResponse {
    private Long id;
    private String name;
    private String description;
    private Long messageTemplateId;
    private String templateName;
    private SegmentType segmentType;
    private Map<String, Object> segmentCriteria;
    private CampaignStatus status;
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer estimatedRecipients;
}
