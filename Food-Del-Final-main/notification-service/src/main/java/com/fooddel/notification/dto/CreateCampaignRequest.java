package com.fooddel.notification.dto;

import com.fooddel.notification.enums.SegmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCampaignRequest {
    
    @NotBlank(message = "Campaign name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Message template ID is required")
    private Long messageTemplateId;
    
    @NotNull(message = "Segment type is required")
    private SegmentType segmentType;
    
    private Map<String, Object> segmentCriteria; // Filter criteria for segmentation
    
    private LocalDateTime scheduledAt; // If null, campaign is draft
}
