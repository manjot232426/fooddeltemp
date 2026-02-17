package com.fooddel.delivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "agent_performance")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long agentId;

    @Column(nullable = false)
    private LocalDate date;

    private Integer totalDeliveries;

    private Integer completedDeliveries;

    private Integer cancelledDeliveries;

    private Integer rejectedDeliveries;

    private Double totalEarnings;

    private Double totalDistanceKm;

    private Integer totalMinutesActive;

    private Double averageDeliveryTime; // minutes

    private Double averageRating;

    private Integer onTimeDeliveries;

    private Integer lateDeliveries;

    @Column(nullable = false)
    private LocalDate createdAt;

    @Column(nullable = false)
    private LocalDate updatedAt;
}
