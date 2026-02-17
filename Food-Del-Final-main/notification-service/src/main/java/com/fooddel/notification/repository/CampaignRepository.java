package com.fooddel.notification.repository;

import com.fooddel.notification.entity.Campaign;
import com.fooddel.notification.enums.CampaignStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    
    List<Campaign> findByStatus(CampaignStatus status);
    
    List<Campaign> findByStatusAndScheduledAtBefore(CampaignStatus status, LocalDateTime dateTime);
    
    List<Campaign> findByCreatedByOrderByCreatedAtDesc(Long createdBy);
}
