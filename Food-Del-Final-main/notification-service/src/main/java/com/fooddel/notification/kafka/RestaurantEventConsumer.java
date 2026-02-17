package com.fooddel.notification.kafka;

import com.fooddel.notification.dto.RestaurantEvent;
import com.fooddel.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "restaurant-events", groupId = "notification-group", containerFactory = "restaurantEventKafkaListenerContainerFactory")
    public void consumeRestaurantEvent(RestaurantEvent event) {
        log.info("Received restaurant event: {} for restaurant: {}", event.getEventType(), event.getRestaurantId());
        
        try {
            notificationService.sendRestaurantNotification(event);
            log.info("Restaurant notification sent successfully for restaurant: {}", event.getRestaurantId());
        } catch (Exception e) {
            log.error("Error sending restaurant notification: {}", e.getMessage(), e);
        }
    }
}
