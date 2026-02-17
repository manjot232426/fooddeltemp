package com.fooddel.delivery.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    private Long agentId;

    private Long restaurantId;

    private Long customerId;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    private LocalDateTime assignedAt;
    
    private LocalDateTime acceptedAt;
    
    private LocalDateTime arrivedAtPickupAt;
    
    private LocalDateTime pickedUpAt;
    
    private LocalDateTime arrivedAtDeliveryAt;

    private LocalDateTime deliveredAt;

    // For independent testing/mocking
    private String pickupAddress;
    private String deliveryAddress;

    @Column(length = 500)
    private String deliveryNotes;

    private LocalDateTime cancelledAt;

    @Column(length = 500)
    private String cancellationReason;

    private Double distanceKm;

    private Double deliveryCost;
    
    @Column(length = 500)
    private String rejectionReason;
    
    private String customerPhone;
    
    private String restaurantPhone;
}
