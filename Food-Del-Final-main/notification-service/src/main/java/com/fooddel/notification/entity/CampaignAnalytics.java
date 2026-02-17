package com.fooddel.notification.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "campaign_analytics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CampaignAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long campaignId;

    @Column(nullable = false)
    private Integer totalRecipients;

    @Column(nullable = false)
    private Integer sentCount = 0;

    @Column(nullable = false)
    private Integer deliveredCount = 0;

    @Column(nullable = false)
    private Integer openedCount = 0;

    @Column(nullable = false)
    private Integer clickedCount = 0;

    @Column(nullable = false)
    private Integer conversionCount = 0;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
