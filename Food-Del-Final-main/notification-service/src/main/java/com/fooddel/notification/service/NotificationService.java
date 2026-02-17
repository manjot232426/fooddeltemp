package com.fooddel.notification.service;

import com.fooddel.notification.dto.DeliveryStatusEvent;
import com.fooddel.notification.dto.OrderEvent;
import com.fooddel.notification.dto.PaymentEvent;
import com.fooddel.notification.dto.RestaurantEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    public void sendOrderNotification(OrderEvent event) {
        // TODO: Implement actual notification logic (Email, SMS, Push)
        log.info("📧 Sending order notification to user: {} - Order {} is now {}", 
                event.getCustomerId(), event.getOrderId(), event.getStatus());
        
        String message = buildOrderMessage(event);
        log.info("Notification message: {}", message);
        
        // Simulate sending notification
        simulateSendNotification(event.getCustomerId(), message);
    }

    public void sendPaymentNotification(PaymentEvent event) {
        // TODO: Implement actual notification logic (Email, SMS, Push)
        log.info("💳 Sending payment notification to user: {} - Payment {} is {}", 
                event.getUserId(), event.getPaymentId(), event.getStatus());
        
        String message = buildPaymentMessage(event);
        log.info("Notification message: {}", message);
        
        // Simulate sending notification
        simulateSendNotification(event.getUserId(), message);
    }

    public void sendDeliveryNotification(DeliveryStatusEvent event) {
        // TODO: Implement actual notification logic (Email, SMS, Push)
        log.info("🚚 Sending delivery notification for order: {} - Status: {}", 
                event.getOrderId(), event.getStatus());
        
        String message = buildDeliveryMessage(event);
        log.info("Notification message: {}", message);
        
        // Simulate sending notification
        simulateSendNotification(null, message);
    }

    public void sendRestaurantNotification(RestaurantEvent event) {
        // TODO: Implement actual notification logic (Email, SMS, Push)
        log.info("🍽️ Sending restaurant notification - Restaurant: {} - Event: {}", 
                event.getRestaurantId(), event.getEventType());
        
        String message = buildRestaurantMessage(event);
        log.info("Notification message: {}", message);
        
        // Simulate sending notification
        simulateSendNotification(null, message);
    }

    private String buildOrderMessage(OrderEvent event) {
        return switch (event.getEventType()) {
            case "ORDER_CREATED" -> String.format("Your order #%d has been placed successfully! Total: $%.2f", 
                    event.getOrderId(), event.getTotalAmount());
            case "ORDER_CONFIRMED" -> String.format("Your order #%d has been confirmed by the restaurant!", 
                    event.getOrderId());
            case "ORDER_CANCELLED" -> String.format("Your order #%d has been cancelled.", 
                    event.getOrderId());
            default -> String.format("Order #%d status update: %s", event.getOrderId(), event.getStatus());
        };
    }

    private String buildPaymentMessage(PaymentEvent event) {
        return switch (event.getEventType()) {
            case "PAYMENT_COMPLETED" -> String.format("Payment of $%.2f for order #%d completed successfully!", 
                    event.getAmount(), event.getOrderId());
            case "PAYMENT_FAILED" -> String.format("Payment for order #%d failed. Please try again.", 
                    event.getOrderId());
            default -> String.format("Payment update for order #%d: %s", event.getOrderId(), event.getStatus());
        };
    }

    private String buildDeliveryMessage(DeliveryStatusEvent event) {
        return switch (event.getStatus()) {
            case "ASSIGNED" -> String.format("A delivery agent has been assigned to your order #%d!", 
                    event.getOrderId());
            case "PICKED_UP" -> String.format("Your order #%d has been picked up and is on the way!", 
                    event.getOrderId());
            case "DELIVERED" -> String.format("Your order #%d has been delivered! Enjoy your meal!", 
                    event.getOrderId());
            default -> String.format("Delivery update for order #%d: %s", event.getOrderId(), event.getStatus());
        };
    }

    private String buildRestaurantMessage(RestaurantEvent event) {
        return String.format("Restaurant update: %s - %s", event.getRestaurantName(), event.getEventType());
    }

    private void simulateSendNotification(Long userId, String message) {
        // Simulate notification sending delay
        try {
            Thread.sleep(100);
            log.info("✅ Notification sent successfully to user: {}", userId != null ? userId : "system");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Error simulating notification send", e);
        }
    }
}
