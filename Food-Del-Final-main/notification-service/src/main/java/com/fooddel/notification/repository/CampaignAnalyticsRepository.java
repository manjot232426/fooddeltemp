package com.fooddel.notification.repository;

import com.fooddel.notification.entity.CampaignAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CampaignAnalyticsRepository extends JpaRepository<CampaignAnalytics, Long> {
    
    Optional<CampaignAnalytics> findByCampaignId(Long campaignId);
}
