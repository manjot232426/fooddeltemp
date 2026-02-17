package com.fooddel.notification.kafka;

import com.fooddel.notification.dto.DeliveryStatusEvent;
import com.fooddel.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "delivery-status-events", groupId = "notification-group", containerFactory = "deliveryEventKafkaListenerContainerFactory")
    public void consumeDeliveryEvent(DeliveryStatusEvent event) {
        log.info("Received delivery event: {} for order: {}", event.getEventType(), event.getOrderId());
        
        try {
            notificationService.sendDeliveryNotification(event);
            log.info("Delivery notification sent successfully for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error sending delivery notification: {}", e.getMessage(), e);
        }
    }
}
