package com.fooddel.order.dto;

import com.fooddel.order.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderTimelineEvent {
    private Long id;
    private OrderStatus status;
    private String statusLabel;
    private String description;
    private LocalDateTime timestamp;
    private String changedBy;
    private String notes;
}
