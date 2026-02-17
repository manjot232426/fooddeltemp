package com.fooddel.delivery.kafka;

import com.fooddel.delivery.dto.DeliveryStatusEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeliveryStatusProducer {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryStatusProducer.class);
    private static final String TOPIC = "delivery-status-events";

    @Autowired
    private KafkaTemplate<String, DeliveryStatusEvent> kafkaTemplate;

    public void sendStatusEvent(DeliveryStatusEvent event) {
        logger.info("Sending Discovery Status Event: {}", event);
        kafkaTemplate.send(TOPIC, String.valueOf(event.getOrderId()), event);
    }
}
