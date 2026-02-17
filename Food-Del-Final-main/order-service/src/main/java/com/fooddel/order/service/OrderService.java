package com.fooddel.order.service;

import com.fooddel.order.dto.CreateOrderRequest;
import com.fooddel.order.dto.OrderEvent;
import com.fooddel.order.dto.OrderResponse;
import com.fooddel.order.dto.PaymentEvent;
import com.fooddel.order.entity.Order;
import com.fooddel.order.entity.OrderItem;
import com.fooddel.order.enums.OrderStatus;
import com.fooddel.order.enums.PaymentStatus;
import com.fooddel.order.exception.InvalidOrderStatusException;
import com.fooddel.order.exception.OrderNotFoundException;
import com.fooddel.order.kafka.OrderEventProducer;
import com.fooddel.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;
    private final OrderTrackingService trackingService;
    private final com.fooddel.order.websocket.OrderStatusBroadcaster statusBroadcaster;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer: {}, restaurant: {}", 
                request.getCustomerId(), request.getRestaurantId());

        // Create order entity
        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setRestaurantId(request.getRestaurantId());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setSpecialInstructions(request.getSpecialInstructions());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);

        // Create order items
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItemId(itemRequest.getMenuItemId());
            // In real scenario, fetch menu item details from Restaurant Service
            orderItem.setMenuItemName("Menu Item " + itemRequest.getMenuItemId());
            orderItem.setPricePerUnit(BigDecimal.valueOf(10.00)); // Mock price
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.calculateSubtotal();
            
            totalAmount = totalAmount.add(orderItem.getSubtotal());
            order.addOrderItem(orderItem);
        }

        order.setTotalAmount(totalAmount);

        // Save order
        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with ID: {}", savedOrder.getId());

        // Record status history
        trackingService.recordStatusChange(savedOrder.getId(), null, OrderStatus.PENDING, "CUSTOMER");

        // Publish order created event
        OrderEvent event = new OrderEvent(
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getRestaurantId(),
                savedOrder.getOrderStatus(),
                savedOrder.getTotalAmount(),
                savedOrder.getDeliveryAddress(),
                "ORDER_CREATED"
        );
        orderEventProducer.publishOrderEvent(event);

        return mapToOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        log.info("Fetching order with ID: {}", orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return mapToOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {
        log.info("Fetching orders for customer: {}", customerId);
        List<Order> orders = orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByRestaurant(Long restaurantId) {
        log.info("Fetching orders for restaurant: {}", restaurantId);
        List<Order> orders = orderRepository.findByRestaurantId(restaurantId);
        return orders.stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        log.info("Fetching all orders");
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating order {} status to {}", orderId, newStatus);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Validate status transition
        validateStatusTransition(order.getOrderStatus(), newStatus);

        OrderStatus oldStatus = order.getOrderStatus();
        order.setOrderStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);

        // Record status history
        trackingService.recordStatusChange(updatedOrder.getId(), oldStatus, newStatus, "SYSTEM");

        // Publish status change event
        OrderEvent event = new OrderEvent(
                updatedOrder.getId(),
                updatedOrder.getCustomerId(),
                updatedOrder.getRestaurantId(),
                updatedOrder.getOrderStatus(),
                updatedOrder.getTotalAmount(),
                updatedOrder.getDeliveryAddress(),
                "STATUS_CHANGED"
        );
        orderEventProducer.publishOrderEvent(event);

        // If order is READY, notify delivery service directly
        if (newStatus == OrderStatus.READY) {
            try {
                notifyDeliveryService(updatedOrder);
            } catch (Exception e) {
                log.error("Failed to notify delivery service: {}", e.getMessage());
            }
        }

        // Broadcast real-time update via WebSocket
        try {
            com.fooddel.order.dto.OrderTrackingResponse trackingInfo = trackingService.getOrderTracking(updatedOrder.getId());
            statusBroadcaster.broadcastUpdate(trackingInfo);
        } catch (Exception e) {
            log.warn("Failed to broadcast WebSocket update: {}", e.getMessage());
        }

        log.info("Order {} status updated successfully", orderId);
        return mapToOrderResponse(updatedOrder);
    }

    private void notifyDeliveryService(Order order) {
        log.info("Notifying delivery service for order {}", order.getId());
        try {
            org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
            String url = "http://delivery-service:8085/api/webhooks/order-ready";
            
            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("orderId", order.getId());
            payload.put("deliveryAddress", order.getDeliveryAddress());
            
            restTemplate.postForEntity(url, payload, String.class);
            log.info("Successfully notified delivery service for order {}", order.getId());
        } catch (Exception e) {
            log.error("Error notifying delivery service: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        log.info("Cancelling order: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Only allow cancellation for certain statuses
        if (order.getOrderStatus() == OrderStatus.DELIVERED || 
            order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusException(
                    "Cannot cancel order with status: " + order.getOrderStatus());
        }

        OrderStatus oldStatus = order.getOrderStatus();
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Record status history
        trackingService.recordStatusChange(order.getId(), oldStatus, OrderStatus.CANCELLED, "CUSTOMER");

        // Publish cancellation event
        OrderEvent event = new OrderEvent(
                order.getId(),
                order.getCustomerId(),
                order.getRestaurantId(),
                order.getOrderStatus(),
                order.getTotalAmount(),
                order.getDeliveryAddress(),
                "ORDER_CANCELLED"
        );
        orderEventProducer.publishOrderEvent(event);

        log.info("Order {} cancelled successfully", orderId);
    }

    @Transactional
    public void handlePaymentEvent(PaymentEvent paymentEvent) {
        log.info("Handling payment event for order: {}", paymentEvent.getOrderId());
        
        Order order = orderRepository.findById(paymentEvent.getOrderId())
                .orElseThrow(() -> new OrderNotFoundException(paymentEvent.getOrderId()));

        if ("SUCCESS".equalsIgnoreCase(paymentEvent.getStatus())) {
            OrderStatus oldStatus = order.getOrderStatus();
            order.setPaymentStatus(PaymentStatus.COMPLETED);
            order.setOrderStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);

            // Record status history
            trackingService.recordStatusChange(order.getId(), oldStatus, OrderStatus.CONFIRMED, "PAYMENT_SERVICE");

            // Publish order confirmed event (triggers delivery assignment)
            OrderEvent event = new OrderEvent(
                    order.getId(),
                    order.getCustomerId(),
                    order.getRestaurantId(),
                    order.getOrderStatus(),
                    order.getTotalAmount(),
                    order.getDeliveryAddress(),
                    "ORDER_CONFIRMED"
            );
            orderEventProducer.publishOrderEvent(event);

            log.info("Payment successful for order: {}, status updated to CONFIRMED", 
                    paymentEvent.getOrderId());
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);
            log.warn("Payment failed for order: {}", paymentEvent.getOrderId());
        }
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Define valid transitions
        boolean isValid = switch (currentStatus) {
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.PREPARING || newStatus == OrderStatus.CANCELLED;
            case PREPARING -> newStatus == OrderStatus.READY || newStatus == OrderStatus.CANCELLED;
            case READY -> newStatus == OrderStatus.PICKED_UP;
            case PICKED_UP -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false; // Terminal states
        };

        if (!isValid) {
            throw new InvalidOrderStatusException(
                    String.format("Invalid status transition from %s to %s", currentStatus, newStatus));
        }
    }

    private OrderResponse mapToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setRestaurantId(order.getRestaurantId());
        response.setOrderStatus(order.getOrderStatus());
        response.setPaymentStatus(order.getPaymentStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setSpecialInstructions(order.getSpecialInstructions());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        List<OrderResponse.OrderItemResponse> items = order.getOrderItems().stream()
                .map(item -> new OrderResponse.OrderItemResponse(
                        item.getId(),
                        item.getMenuItemId(),
                        item.getMenuItemName(),
                        item.getQuantity(),
                        item.getPricePerUnit(),
                        item.getSubtotal()
                ))
                .collect(Collectors.toList());
        response.setItems(items);

        return response;
    }
}
