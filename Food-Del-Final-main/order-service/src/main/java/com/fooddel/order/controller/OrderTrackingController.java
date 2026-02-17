package com.fooddel.order.controller;

import com.fooddel.order.dto.OrderTimelineEvent;
import com.fooddel.order.dto.OrderTrackingResponse;
import com.fooddel.order.service.OrderTrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tracking")
@RequiredArgsConstructor
@Slf4j
public class OrderTrackingController {

    private final OrderTrackingService trackingService;

    @GetMapping("/order/{orderId}")
    public ResponseEntity<OrderTrackingResponse> trackOrder(@PathVariable Long orderId) {
        log.info("Tracking request for order: {}", orderId);
        OrderTrackingResponse response = trackingService.getOrderTracking(orderId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}/active")
    public ResponseEntity<List<OrderTrackingResponse>> getActiveOrders(@PathVariable Long customerId) {
        log.info("Getting active orders for customer: {}", customerId);
        List<OrderTrackingResponse> orders = trackingService.getActiveOrdersForCustomer(customerId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/order/{orderId}/timeline")
    public ResponseEntity<List<OrderTimelineEvent>> getOrderTimeline(@PathVariable Long orderId) {
        log.info("Getting timeline for order: {}", orderId);
        List<OrderTimelineEvent> timeline = trackingService.getOrderTimeline(orderId);
        return ResponseEntity.ok(timeline);
    }
}
