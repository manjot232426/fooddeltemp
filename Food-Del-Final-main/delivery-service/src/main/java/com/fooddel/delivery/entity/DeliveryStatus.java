package com.fooddel.delivery.entity;

public enum DeliveryStatus {
    PENDING,           // Order created, waiting for assignment
    ASSIGNED,          // Assigned to agent, waiting for acceptance
    ACCEPTED,          // Agent accepted the delivery
    REJECTED,          // Agent rejected the delivery
    ARRIVED_AT_PICKUP, // Agent arrived at restaurant
    PICKED_UP,         // Agent picked up the order
    ARRIVED_AT_DELIVERY, // Agent arrived at customer location
    IN_TRANSIT,        // On the way to customer
    DELIVERED,         // Successfully delivered
    CANCELLED          // Delivery cancelled
}
