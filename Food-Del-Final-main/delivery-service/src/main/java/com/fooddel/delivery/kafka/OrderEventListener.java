package com.fooddel.delivery.kafka;

import com.fooddel.delivery.dto.OrderEvent;
import com.fooddel.delivery.dto.PaymentEvent;
import com.fooddel.delivery.service.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);

    @Autowired
    private DeliveryService deliveryService;

    @KafkaListener(topics = "payment-events", groupId = "delivery-group")
    public void handlePaymentEvent(PaymentEvent event) {
        logger.info("Received Payment Event: {}", event);

        if ("PAYMENT_SUCCESS".equals(event.getStatus())) {
            deliveryService.assignDelivery(event.getOrderId(), event.getPickupAddress(), event.getDeliveryAddress(), null);
            logger.info("Delivery Assigned for Order ID: {}", event.getOrderId());
        }
    }

    @KafkaListener(topics = "order-events", groupId = "delivery-group-v3", containerFactory = "orderEventKafkaListenerContainerFactory")
    public void handleOrderEvent(OrderEvent event) {
        logger.info("Received Order Event: {}", event);

        try {
            // Create delivery when order is READY for pickup
            if ("STATUS_CHANGED".equals(event.getEventType()) && "READY".equals(event.getStatus())) {
                logger.info("Order {} is READY, creating delivery assignment", event.getOrderId());
                
                // For now, use a placeholder for pickup address
                // In production, you'd fetch restaurant details from restaurant service
                String pickupAddress = "Restaurant Location"; // TODO: Fetch from restaurant service
                
                deliveryService.assignDelivery(event.getOrderId(), pickupAddress, event.getDeliveryAddress(), null);
                logger.info("Delivery created and assigned for Order ID: {}", event.getOrderId());
            }
        } catch (Exception e) {
            logger.error("Error processing order event: {}", e.getMessage(), e);
        }
    }
}
