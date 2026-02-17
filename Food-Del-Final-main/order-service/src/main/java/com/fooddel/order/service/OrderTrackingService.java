package com.fooddel.order.service;

import com.fooddel.order.dto.DeliveryTrackingInfo;
import com.fooddel.order.dto.OrderTimelineEvent;
import com.fooddel.order.dto.OrderTrackingResponse;
import com.fooddel.order.entity.Order;
import com.fooddel.order.entity.OrderStatusHistory;
import com.fooddel.order.enums.OrderStatus;
import com.fooddel.order.exception.OrderNotFoundException;
import com.fooddel.order.repository.OrderRepository;
import com.fooddel.order.repository.OrderStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderTrackingService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Transactional(readOnly = true)
    public OrderTrackingResponse getOrderTracking(Long orderId) {
        log.info("Getting tracking information for order: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        OrderTrackingResponse response = new OrderTrackingResponse();
        response.setOrderId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setRestaurantId(order.getRestaurantId());
        response.setRestaurantName("Restaurant " + order.getRestaurantId()); // TODO: Fetch from restaurant service
        response.setCurrentStatus(order.getOrderStatus());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setOrderPlacedAt(order.getCreatedAt());
        
        // Calculate estimated delivery time (30-45 minutes from order placement)
        response.setEstimatedDeliveryTime(order.getCreatedAt().plusMinutes(40));
        
        // Get timeline
        List<OrderTimelineEvent> timeline = getOrderTimeline(orderId);
        response.setTimeline(timeline);
        
        // Get delivery info if order is picked up
        if (order.getOrderStatus() == OrderStatus.PICKED_UP) {
            DeliveryTrackingInfo deliveryInfo = getDeliveryInfo(orderId);
            response.setDeliveryInfo(deliveryInfo);
        }
        
        // Calculate progress percentage
        response.setProgressPercentage(calculateProgress(order.getOrderStatus()));
        
        // Set customer-friendly status message
        response.setStatusMessage(getStatusMessage(order.getOrderStatus()));
        
        return response;
    }

    @Transactional(readOnly = true)
    public List<OrderTrackingResponse> getActiveOrdersForCustomer(Long customerId) {
        log.info("Getting active orders for customer: {}", customerId);
        
        List<Order> activeOrders = orderRepository.findByCustomerIdAndOrderStatusNotInOrderByCreatedAtDesc(
                customerId, 
                List.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED)
        );
        
        return activeOrders.stream()
                .map(order -> getOrderTracking(order.getId()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderTimelineEvent> getOrderTimeline(Long orderId) {
        log.info("Getting timeline for order: {}", orderId);
        
        List<OrderStatusHistory> history = statusHistoryRepository.findByOrderIdOrderByChangedAtAsc(orderId);
        
        return history.stream()
                .map(h -> new OrderTimelineEvent(
                        h.getId(),
                        h.getNewStatus(),
                        getStatusLabel(h.getNewStatus()),
                        getStatusDescription(h.getNewStatus()),
                        h.getChangedAt(),
                        h.getChangedBy(),
                        h.getNotes()
                ))
                .collect(Collectors.toList());
    }

    private DeliveryTrackingInfo getDeliveryInfo(Long orderId) {
        try {
            // Try to fetch delivery information from delivery service
            String url = "http://delivery-service:8085/api/deliveries/order/" + orderId;
            DeliveryTrackingInfo info = restTemplate.getForObject(url, DeliveryTrackingInfo.class);
            return info;
        } catch (Exception e) {
            log.warn("Could not fetch delivery info for order {}: {}", orderId, e.getMessage());
            // Return mock data
            DeliveryTrackingInfo mockInfo = new DeliveryTrackingInfo();
            mockInfo.setAgentName("Delivery Agent");
            mockInfo.setAgentPhone("XXX-XXX-XXXX");
            mockInfo.setDeliveryStatus("ON_THE_WAY");
            mockInfo.setEstimatedMinutes(15);
            return mockInfo;
        }
    }

    private Integer calculateProgress(OrderStatus status) {
        return switch (status) {
            case PENDING -> 10;
            case CONFIRMED -> 25;
            case PREPARING -> 50;
            case READY -> 65;
            case PICKED_UP -> 80;
            case DELIVERED -> 100;
            case CANCELLED -> 0;
        };
    }

    private String getStatusMessage(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Your order has been received and is awaiting confirmation";
            case CONFIRMED -> "Your order has been confirmed and will be prepared soon";
            case PREPARING -> "Your order is being prepared by the restaurant";
            case READY -> "Your order is ready and waiting for pickup";
            case PICKED_UP -> "Your order is on the way! The delivery agent is heading to your location";
            case DELIVERED -> "Your order has been delivered. Enjoy your meal!";
            case CANCELLED -> "This order has been cancelled";
        };
    }

    private String getStatusLabel(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Order Placed";
            case CONFIRMED -> "Order Confirmed";
            case PREPARING -> "Preparing";
            case READY -> "Ready for Pickup";
            case PICKED_UP -> "Out for Delivery";
            case DELIVERED -> "Delivered";
            case CANCELLED -> "Cancelled";
        };
    }

    private String getStatusDescription(OrderStatus status) {
        return switch (status) {
            case PENDING -> "Order received by the system";
            case CONFIRMED -> "Restaurant confirmed your order";
            case PREPARING -> "Restaurant is preparing your food";
            case READY -> "Food is ready and packed";
            case PICKED_UP -> "Delivery agent picked up your order";
            case DELIVERED -> "Order delivered successfully";
            case CANCELLED -> "Order was cancelled";
        };
    }

    @Transactional
    public void recordStatusChange(Long orderId, OrderStatus oldStatus, OrderStatus newStatus, String changedBy) {
        log.info("Recording status change for order {}: {} -> {}", orderId, oldStatus, newStatus);
        
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrderId(orderId);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy != null ? changedBy : "SYSTEM");
        history.setChangedAt(LocalDateTime.now());
        
        statusHistoryRepository.save(history);
    }
}
