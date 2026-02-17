package com.fooddel.notification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddel.notification.dto.CampaignAnalyticsResponse;
import com.fooddel.notification.dto.CampaignResponse;
import com.fooddel.notification.dto.CreateCampaignRequest;
import com.fooddel.notification.dto.SegmentPreviewResponse;
import com.fooddel.notification.entity.Campaign;
import com.fooddel.notification.entity.CampaignAnalytics;
import com.fooddel.notification.entity.MessageTemplate;
import com.fooddel.notification.enums.CampaignStatus;
import com.fooddel.notification.repository.CampaignAnalyticsRepository;
import com.fooddel.notification.repository.CampaignRepository;
import com.fooddel.notification.repository.MessageTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final CampaignAnalyticsRepository analyticsRepository;
    private final MessageTemplateRepository templateRepository;
    private final CustomerSegmentationService segmentationService;
    private final CampaignExecutorService executorService;
    private final ObjectMapper objectMapper;

    @Transactional
    public CampaignResponse createCampaign(CreateCampaignRequest request, Long createdBy) {
        log.info("Creating campaign: {}", request.getName());
        
        // Validate template exists
        templateRepository.findById(request.getMessageTemplateId())
                .orElseThrow(() -> new RuntimeException("Template not found with id: " + request.getMessageTemplateId()));
        
        Campaign campaign = new Campaign();
        campaign.setName(request.getName());
        campaign.setDescription(request.getDescription());
        campaign.setMessageTemplateId(request.getMessageTemplateId());
        campaign.setSegmentType(request.getSegmentType());
        campaign.setCreatedBy(createdBy);
        
        try {
            campaign.setSegmentCriteria(objectMapper.writeValueAsString(request.getSegmentCriteria()));
        } catch (JsonProcessingException e) {
            log.error("Error serializing segment criteria", e);
            campaign.setSegmentCriteria("{}");
        }
        
        // Set status based on scheduled time
        if (request.getScheduledAt() != null) {
            campaign.setScheduledAt(request.getScheduledAt());
            campaign.setStatus(CampaignStatus.SCHEDULED);
        } else {
            campaign.setStatus(CampaignStatus.DRAFT);
        }
        
        Campaign saved = campaignRepository.save(campaign);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CampaignResponse> getAllCampaigns() {
        return campaignRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CampaignResponse getCampaignById(Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + id));
        return mapToResponse(campaign);
    }

    @Transactional
    public CampaignResponse updateCampaign(Long id, CreateCampaignRequest request) {
        log.info("Updating campaign: {}", id);
        
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + id));
        
        // Only allow updates if campaign is DRAFT
        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new RuntimeException("Cannot update campaign with status: " + campaign.getStatus());
        }
        
        campaign.setName(request.getName());
        campaign.setDescription(request.getDescription());
        campaign.setMessageTemplateId(request.getMessageTemplateId());
        campaign.setSegmentType(request.getSegmentType());
        
        try {
            campaign.setSegmentCriteria(objectMapper.writeValueAsString(request.getSegmentCriteria()));
        } catch (JsonProcessingException e) {
            log.error("Error serializing segment criteria", e);
        }
        
        if (request.getScheduledAt() != null) {
            campaign.setScheduledAt(request.getScheduledAt());
            campaign.setStatus(CampaignStatus.SCHEDULED);
        }
        
        Campaign updated = campaignRepository.save(campaign);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteCampaign(Long id) {
        log.info("Deleting campaign: {}", id);
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + id));
        
        // Only allow deletion if campaign is DRAFT or CANCELLED
        if (campaign.getStatus() != CampaignStatus.DRAFT && campaign.getStatus() != CampaignStatus.CANCELLED) {
            throw new RuntimeException("Cannot delete campaign with status: " + campaign.getStatus());
        }
        
        campaignRepository.deleteById(id);
    }

    @Transactional
    public CampaignResponse scheduleCampaign(Long id, LocalDateTime scheduledAt) {
        log.info("Scheduling campaign {} for {}", id, scheduledAt);
        
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + id));
        
        if (campaign.getStatus() != CampaignStatus.DRAFT) {
            throw new RuntimeException("Can only schedule DRAFT campaigns");
        }
        
        campaign.setScheduledAt(scheduledAt);
        campaign.setStatus(CampaignStatus.SCHEDULED);
        
        Campaign updated = campaignRepository.save(campaign);
        return mapToResponse(updated);
    }

    @Transactional
    public CampaignResponse sendCampaignNow(Long id) {
        log.info("Sending campaign immediately: {}", id);
        
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + id));
        
        if (campaign.getStatus() != CampaignStatus.DRAFT && campaign.getStatus() != CampaignStatus.SCHEDULED) {
            throw new RuntimeException("Cannot send campaign with status: " + campaign.getStatus());
        }
        
        // Execute campaign
        executorService.executeCampaign(campaign);
        
        campaign.setStatus(CampaignStatus.SENT);
        campaign.setSentAt(LocalDateTime.now());
        
        Campaign updated = campaignRepository.save(campaign);
        return mapToResponse(updated);
    }

    @Transactional
    public CampaignResponse cancelCampaign(Long id) {
        log.info("Cancelling campaign: {}", id);
        
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + id));
        
        if (campaign.getStatus() == CampaignStatus.SENT || campaign.getStatus() == CampaignStatus.SENDING) {
            throw new RuntimeException("Cannot cancel campaign with status: " + campaign.getStatus());
        }
        
        campaign.setStatus(CampaignStatus.CANCELLED);
        
        Campaign updated = campaignRepository.save(campaign);
        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public SegmentPreviewResponse previewSegment(CreateCampaignRequest request) {
        Map<String, Object> criteria = request.getSegmentCriteria();
        Integer size = segmentationService.getSegmentSize(request.getSegmentType(), criteria);
        String description = segmentationService.getSegmentDescription(request.getSegmentType(), criteria);
        
        return new SegmentPreviewResponse(size, description);
    }

    @Transactional(readOnly = true)
    public CampaignAnalyticsResponse getCampaignAnalytics(Long campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found with id: " + campaignId));
        
        CampaignAnalytics analytics = analyticsRepository.findByCampaignId(campaignId)
                .orElseThrow(() -> new RuntimeException("Analytics not found for campaign: " + campaignId));
        
        return mapToAnalyticsResponse(campaign, analytics);
    }

    private CampaignResponse mapToResponse(Campaign campaign) {
        CampaignResponse response = new CampaignResponse();
        response.setId(campaign.getId());
        response.setName(campaign.getName());
        response.setDescription(campaign.getDescription());
        response.setMessageTemplateId(campaign.getMessageTemplateId());
        response.setSegmentType(campaign.getSegmentType());
        response.setStatus(campaign.getStatus());
        response.setScheduledAt(campaign.getScheduledAt());
        response.setSentAt(campaign.getSentAt());
        response.setCreatedBy(campaign.getCreatedBy());
        response.setCreatedAt(campaign.getCreatedAt());
        response.setUpdatedAt(campaign.getUpdatedAt());
        
        // Get template name
        templateRepository.findById(campaign.getMessageTemplateId())
                .ifPresent(template -> response.setTemplateName(template.getName()));
        
        // Parse segment criteria
        try {
            Map<String, Object> criteria = objectMapper.readValue(
                    campaign.getSegmentCriteria(), 
                    objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class)
            );
            response.setSegmentCriteria(criteria);
            
            // Get estimated recipients
            Integer size = segmentationService.getSegmentSize(campaign.getSegmentType(), criteria);
            response.setEstimatedRecipients(size);
        } catch (JsonProcessingException e) {
            log.error("Error deserializing segment criteria", e);
            response.setSegmentCriteria(Map.of());
            response.setEstimatedRecipients(0);
        }
        
        return response;
    }

    private CampaignAnalyticsResponse mapToAnalyticsResponse(Campaign campaign, CampaignAnalytics analytics) {
        CampaignAnalyticsResponse response = new CampaignAnalyticsResponse();
        response.setCampaignId(campaign.getId());
        response.setCampaignName(campaign.getName());
        response.setTotalRecipients(analytics.getTotalRecipients());
        response.setSentCount(analytics.getSentCount());
        response.setDeliveredCount(analytics.getDeliveredCount());
        response.setOpenedCount(analytics.getOpenedCount());
        response.setClickedCount(analytics.getClickedCount());
        response.setConversionCount(analytics.getConversionCount());
        
        // Calculate rates
        if (analytics.getSentCount() > 0) {
            response.setDeliveryRate((double) analytics.getDeliveredCount() / analytics.getSentCount() * 100);
        }
        if (analytics.getDeliveredCount() > 0) {
            response.setOpenRate((double) analytics.getOpenedCount() / analytics.getDeliveredCount() * 100);
            response.setClickRate((double) analytics.getClickedCount() / analytics.getDeliveredCount() * 100);
            response.setConversionRate((double) analytics.getConversionCount() / analytics.getDeliveredCount() * 100);
        }
        
        response.setCreatedAt(analytics.getCreatedAt());
        response.setUpdatedAt(analytics.getUpdatedAt());
        
        return response;
    }
}
