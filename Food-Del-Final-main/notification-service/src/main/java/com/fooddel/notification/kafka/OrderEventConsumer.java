package com.fooddel.notification.kafka;

import com.fooddel.notification.dto.OrderEvent;
import com.fooddel.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "order-events", groupId = "notification-group", containerFactory = "orderEventKafkaListenerContainerFactory")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("Received order event: {} for order: {}", event.getEventType(), event.getOrderId());
        
        try {
            notificationService.sendOrderNotification(event);
            log.info("Order notification sent successfully for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error sending order notification: {}", e.getMessage(), e);
        }
    }
}
