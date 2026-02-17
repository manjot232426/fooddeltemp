package com.fooddel.notification.scheduler;

import com.fooddel.notification.entity.Campaign;
import com.fooddel.notification.enums.CampaignStatus;
import com.fooddel.notification.repository.CampaignRepository;
import com.fooddel.notification.service.CampaignExecutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CampaignScheduler {

    private final CampaignRepository campaignRepository;
    private final CampaignExecutorService executorService;

    /**
     * Check for scheduled campaigns every minute
     */
    @Scheduled(fixedRate = 60000) // Run every 60 seconds
    public void executeScheduledCampaigns() {
        log.debug("Checking for scheduled campaigns...");
        
        LocalDateTime now = LocalDateTime.now();
        
        // Find campaigns that are scheduled and due to be sent
        List<Campaign> dueCampaigns = campaignRepository.findByStatusAndScheduledAtBefore(
                CampaignStatus.SCHEDULED, 
                now
        );
        
        if (!dueCampaigns.isEmpty()) {
            log.info("Found {} campaigns ready to execute", dueCampaigns.size());
            
            for (Campaign campaign : dueCampaigns) {
                try {
                    log.info("Executing scheduled campaign: {} ({})", campaign.getId(), campaign.getName());
                    
                    // Execute campaign
                    executorService.executeCampaign(campaign);
                    
                    // Update status
                    campaign.setStatus(CampaignStatus.SENT);
                    campaign.setSentAt(LocalDateTime.now());
                    campaignRepository.save(campaign);
                    
                    log.info("Campaign {} executed successfully", campaign.getId());
                    
                } catch (Exception e) {
                    log.error("Error executing scheduled campaign {}: {}", campaign.getId(), e.getMessage(), e);
                    // Campaign status remains SCHEDULED, will retry on next run
                }
            }
        }
    }
}
