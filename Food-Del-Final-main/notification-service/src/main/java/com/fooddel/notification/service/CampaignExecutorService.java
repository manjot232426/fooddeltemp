package com.fooddel.notification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampaignExecutorService {

    private final CampaignRepository campaignRepository;
    private final CampaignAnalyticsRepository analyticsRepository;
    private final MessageTemplateRepository templateRepository;
    private final CustomerSegmentationService segmentationService;
    private final MessageTemplateService templateService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void executeCampaign(Campaign campaign) {
        log.info("Executing campaign: {} ({})", campaign.getId(), campaign.getName());
        
        try {
            // Update status to SENDING
            campaign.setStatus(CampaignStatus.SENDING);
            campaignRepository.save(campaign);
            
            // Get message template
            MessageTemplate template = templateRepository.findById(campaign.getMessageTemplateId())
                    .orElseThrow(() -> new RuntimeException("Template not found"));
            
            // Parse segment criteria
            Map<String, Object> criteria = parseCriteria(campaign.getSegmentCriteria());
            
            // Get target customers
            List<Long> customerIds = segmentationService.getCustomersBySegment(
                    campaign.getSegmentType(), 
                    criteria
            );
            
            log.info("Campaign {} targeting {} customers", campaign.getId(), customerIds.size());
            
            // Create analytics record
            CampaignAnalytics analytics = new CampaignAnalytics();
            analytics.setCampaignId(campaign.getId());
            analytics.setTotalRecipients(customerIds.size());
            analytics.setSentCount(0);
            analytics.setDeliveredCount(0);
            analyticsRepository.save(analytics);
            
            // Send messages to each customer
            int sentCount = 0;
            int deliveredCount = 0;
            
            for (Long customerId : customerIds) {
                try {
                    // Get customer details (mock for now)
                    Map<String, String> customerData = getCustomerData(customerId);
                    
                    // Render template with customer data
                    String message = templateService.renderTemplate(template.getBody(), customerData);
                    
                    // Send notification
                    sendPromotionalMessage(customerId, template.getSubject(), message, template.getTemplateType());
                    
                    sentCount++;
                    deliveredCount++; // Assume delivery success for now
                    
                } catch (Exception e) {
                    log.error("Error sending message to customer {}: {}", customerId, e.getMessage());
                }
            }
            
            // Update analytics
            analytics.setSentCount(sentCount);
            analytics.setDeliveredCount(deliveredCount);
            // Simulate some opens and clicks
            analytics.setOpenedCount((int) (deliveredCount * 0.6)); // 60% open rate
            analytics.setClickedCount((int) (deliveredCount * 0.2)); // 20% click rate
            analytics.setConversionCount((int) (deliveredCount * 0.05)); // 5% conversion rate
            analyticsRepository.save(analytics);
            
            log.info("Campaign {} completed. Sent: {}, Delivered: {}", 
                    campaign.getId(), sentCount, deliveredCount);
            
        } catch (Exception e) {
            log.error("Error executing campaign {}: {}", campaign.getId(), e.getMessage(), e);
            throw new RuntimeException("Campaign execution failed: " + e.getMessage());
        }
    }

    private Map<String, Object> parseCriteria(String criteriaJson) {
        try {
            return objectMapper.readValue(
                    criteriaJson, 
                    objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class)
            );
        } catch (JsonProcessingException e) {
            log.error("Error parsing criteria", e);
            return Map.of();
        }
    }

    private Map<String, String> getCustomerData(Long customerId) {
        // TODO: Fetch real customer data from user service
        // For now, return mock data
        Map<String, String> data = new HashMap<>();
        data.put("customerName", "Customer " + customerId);
        data.put("discountCode", "SAVE20");
        data.put("discountAmount", "20%");
        data.put("expiryDate", "2026-03-31");
        data.put("restaurantName", "Your Favorite Restaurant");
        data.put("orderCount", "5");
        data.put("totalSpent", "$150.00");
        return data;
    }

    private void sendPromotionalMessage(Long customerId, String subject, String message, String type) {
        // Simulate sending promotional message
        log.info("📧 Sending promotional {} to customer {}", type, customerId);
        log.info("Subject: {}", subject);
        log.info("Message: {}", message);
        
        // Simulate delay
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
