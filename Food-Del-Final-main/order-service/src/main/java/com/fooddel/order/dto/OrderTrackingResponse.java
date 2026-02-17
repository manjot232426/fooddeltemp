package com.fooddel.order.dto;

import com.fooddel.order.enums.OrderStatus;
import com.fooddel.order.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderTrackingResponse {
    private Long orderId;
    private Long customerId;
    private Long restaurantId;
    private String restaurantName;
    private OrderStatus currentStatus;
    private PaymentStatus paymentStatus;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private LocalDateTime orderPlacedAt;
    private LocalDateTime estimatedDeliveryTime;
    
    // Timeline
    private List<OrderTimelineEvent> timeline;
    
    // Delivery information
    private DeliveryTrackingInfo deliveryInfo;
    
    // Progress percentage (0-100)
    private Integer progressPercentage;
    
    // Status message for customer
    private String statusMessage;
}
