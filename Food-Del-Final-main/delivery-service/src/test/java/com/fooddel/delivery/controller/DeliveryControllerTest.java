package com.fooddel.delivery.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddel.delivery.dto.AssignDeliveryRequest;
import com.fooddel.delivery.dto.UpdateStatusRequest;
import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryStatus;
import com.fooddel.delivery.exception.DeliveryNotFoundException;
import com.fooddel.delivery.service.DeliveryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DeliveryController.class)
class DeliveryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DeliveryService deliveryService;

    private Delivery testDelivery;

    @BeforeEach
    void setUp() {
        testDelivery = new Delivery();
        testDelivery.setId(1L);
        testDelivery.setOrderId(100L);
        testDelivery.setAgentId(101L);
        testDelivery.setStatus(DeliveryStatus.ASSIGNED);
        testDelivery.setPickupAddress("123 Restaurant St");
        testDelivery.setDeliveryAddress("456 Customer Ave");
        testDelivery.setAssignedAt(LocalDateTime.now());
    }

    @Test
    void testGetAllDeliveries_Success() throws Exception {
        // Arrange
        List<Delivery> deliveries = Arrays.asList(testDelivery);
        when(deliveryService.getAllDeliveries()).thenReturn(deliveries);

        // Act & Assert
        mockMvc.perform(get("/api/deliveries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].orderId").value(100))
                .andExpect(jsonPath("$[0].agentId").value(101))
                .andExpect(jsonPath("$[0].status").value("ASSIGNED"));
    }

    @Test
    void testGetDeliveryById_Success() throws Exception {
        // Arrange
        when(deliveryService.getById(1L)).thenReturn(testDelivery);

        // Act & Assert
        mockMvc.perform(get("/api/deliveries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderId").value(100));
    }

    @Test
    void testGetDeliveryById_NotFound() throws Exception {
        // Arrange
        when(deliveryService.getById(999L)).thenThrow(new DeliveryNotFoundException("Delivery not found"));

        // Act & Assert
        mockMvc.perform(get("/api/deliveries/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Delivery not found"));
    }

    @Test
    void testGetDeliveryByOrderId_Success() throws Exception {
        // Arrange
        when(deliveryService.getByOrderId(100L)).thenReturn(testDelivery);

        // Act & Assert
        mockMvc.perform(get("/api/deliveries/order/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(100));
    }

    @Test
    void testGetDeliveriesByAgent_Success() throws Exception {
        // Arrange
        List<Delivery> deliveries = Arrays.asList(testDelivery);
        when(deliveryService.getDeliveriesByAgent(101L)).thenReturn(deliveries);

        // Act & Assert
        mockMvc.perform(get("/api/deliveries/agent/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].agentId").value(101));
    }

    @Test
    void testAssignDelivery_Success() throws Exception {
        // Arrange
        AssignDeliveryRequest request = new AssignDeliveryRequest(100L, "123 Restaurant St", "456 Customer Ave", null);
        when(deliveryService.assignDelivery(anyLong(), anyString(), anyString(), anyString())).thenReturn(testDelivery);

        // Act & Assert
        mockMvc.perform(post("/api/deliveries/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(100));
    }

    @Test
    void testUpdateDeliveryStatus_Success() throws Exception {
        // Arrange
        testDelivery.setStatus(DeliveryStatus.IN_TRANSIT);
        UpdateStatusRequest request = new UpdateStatusRequest(DeliveryStatus.IN_TRANSIT);
        when(deliveryService.updateStatus(eq(1L), any(DeliveryStatus.class))).thenReturn(testDelivery);

        // Act & Assert
        mockMvc.perform(put("/api/deliveries/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_TRANSIT"));
    }
}
