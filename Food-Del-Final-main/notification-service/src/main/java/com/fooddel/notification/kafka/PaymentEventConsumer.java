package com.fooddel.notification.kafka;

import com.fooddel.notification.dto.PaymentEvent;
import com.fooddel.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "payment-events", groupId = "notification-group", containerFactory = "paymentEventKafkaListenerContainerFactory")
    public void consumePaymentEvent(PaymentEvent event) {
        log.info("Received payment event: {} for order: {}", event.getEventType(), event.getOrderId());
        
        try {
            notificationService.sendPaymentNotification(event);
            log.info("Payment notification sent successfully for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Error sending payment notification: {}", e.getMessage(), e);
        }
    }
}
