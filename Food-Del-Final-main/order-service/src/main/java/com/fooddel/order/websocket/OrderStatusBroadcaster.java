package com.fooddel.order.websocket;

import com.fooddel.order.dto.OrderTrackingResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderStatusBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Broadcast order tracking update to specific order subscribers
     */
    public void broadcastOrderUpdate(Long orderId, OrderTrackingResponse trackingInfo) {
        log.info("Broadcasting update for order: {}", orderId);
        messagingTemplate.convertAndSend("/topic/order/" + orderId, trackingInfo);
    }

    /**
     * Broadcast order update to all customer's order subscribers
     */
    public void broadcastCustomerOrderUpdate(Long customerId, OrderTrackingResponse trackingInfo) {
        log.info("Broadcasting update to customer: {}", customerId);
        messagingTemplate.convertAndSend("/topic/customer/" + customerId, trackingInfo);
    }

    /**
     * Broadcast to both order-specific and customer-specific topics
     */
    public void broadcastUpdate(OrderTrackingResponse trackingInfo) {
        broadcastOrderUpdate(trackingInfo.getOrderId(), trackingInfo);
        broadcastCustomerOrderUpdate(trackingInfo.getCustomerId(), trackingInfo);
    }
}
