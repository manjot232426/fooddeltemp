package com.fooddel.delivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "agent_locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long agentId;

    private Long deliveryId;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    private Double speed; // km/h

    private Double heading; // degrees (0-360)

    private Double accuracy; // meters

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private Boolean isActive;

    public AgentLocation(Long agentId, Long deliveryId, Double latitude, Double longitude, LocalDateTime timestamp) {
        this.agentId = agentId;
        this.deliveryId = deliveryId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = timestamp;
        this.isActive = true;
    }
}
