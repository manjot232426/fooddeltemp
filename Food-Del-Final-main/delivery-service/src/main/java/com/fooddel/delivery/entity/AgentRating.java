package com.fooddel.delivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "agent_ratings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long agentId;

    @Column(nullable = false)
    private Long deliveryId;

    private Long customerId;

    @Column(nullable = false)
    private Integer rating; // 1-5 stars

    @Column(length = 1000)
    private String comment;

    @Column(length = 500)
    private String tags; // Comma-separated: "fast,friendly,professional"

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public AgentRating(Long agentId, Long deliveryId, Long customerId, Integer rating, String comment) {
        this.agentId = agentId;
        this.deliveryId = deliveryId;
        this.customerId = customerId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }
}
