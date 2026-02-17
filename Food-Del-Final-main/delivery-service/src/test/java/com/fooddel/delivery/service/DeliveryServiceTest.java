package com.fooddel.delivery.service;

import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryStatus;
import com.fooddel.delivery.exception.DeliveryNotFoundException;
import com.fooddel.delivery.kafka.DeliveryStatusProducer;
import com.fooddel.delivery.entity.DeliveryAgent;
import com.fooddel.delivery.service.AgentService;
import com.fooddel.delivery.repository.DeliveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    @Mock
    private DeliveryStatusProducer deliveryStatusProducer;

    @Mock
    private AgentService agentService;

    @InjectMocks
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
    void testAssignDelivery_NewOrder_Success() {
        // Arrange
        when(deliveryRepository.findByOrderId(100L)).thenReturn(Optional.empty());
        when(deliveryRepository.save(any(Delivery.class))).thenReturn(testDelivery);
        
        DeliveryAgent mockAgent = new DeliveryAgent(101L, "Test Agent", "123", DeliveryAgent.AgentStatus.AVAILABLE);
        when(agentService.getAvailableAgents()).thenReturn(Arrays.asList(mockAgent));
        when(agentService.updateAgent(any())).thenReturn(mockAgent);

        // Act
        Delivery result = deliveryService.assignDelivery(100L, "123 Restaurant St", "456 Customer Ave", null);

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.getOrderId());
        assertEquals(DeliveryStatus.ASSIGNED, result.getStatus());
        verify(deliveryRepository, times(1)).findByOrderId(100L);
        verify(deliveryRepository, times(1)).save(any(Delivery.class));
        verify(deliveryStatusProducer, times(1)).sendStatusEvent(any());
    }

    @Test
    void testAssignDelivery_ExistingOrder_Idempotent() {
        // Arrange
        when(deliveryRepository.findByOrderId(100L)).thenReturn(Optional.of(testDelivery));

        // Act
        Delivery result = deliveryService.assignDelivery(100L, "123 Restaurant St", "456 Customer Ave", null);

        // Assert
        assertNotNull(result);
        assertEquals(testDelivery.getId(), result.getId());
        verify(deliveryRepository, times(1)).findByOrderId(100L);
        verify(deliveryRepository, never()).save(any(Delivery.class));
        verify(deliveryStatusProducer, never()).sendStatusEvent(any());
    }

    @Test
    void testUpdateStatus_Success() {
        // Arrange
        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(testDelivery));
        when(deliveryRepository.save(any(Delivery.class))).thenReturn(testDelivery);

        // Act
        Delivery result = deliveryService.updateStatus(1L, DeliveryStatus.IN_TRANSIT);

        // Assert
        assertNotNull(result);
        assertEquals(DeliveryStatus.IN_TRANSIT, result.getStatus());
        verify(deliveryRepository, times(1)).findById(1L);
        verify(deliveryRepository, times(1)).save(any(Delivery.class));
        verify(deliveryStatusProducer, times(1)).sendStatusEvent(any());
    }

    @Test
    void testUpdateStatus_ToDelivered_SetsDeliveredAt() {
        // Arrange
        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(testDelivery));
        when(deliveryRepository.save(any(Delivery.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Delivery result = deliveryService.updateStatus(1L, DeliveryStatus.DELIVERED);

        // Assert
        assertNotNull(result);
        assertEquals(DeliveryStatus.DELIVERED, result.getStatus());
        assertNotNull(result.getDeliveredAt());
    }

    @Test
    void testUpdateStatus_NotFound_ThrowsException() {
        // Arrange
        when(deliveryRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            deliveryService.updateStatus(999L, DeliveryStatus.IN_TRANSIT);
        });
    }

    @Test
    void testGetDeliveriesByAgent_Success() {
        // Arrange
        List<Delivery> deliveries = Arrays.asList(testDelivery);
        when(deliveryRepository.findByAgentId(101L)).thenReturn(deliveries);

        // Act
        List<Delivery> result = deliveryService.getDeliveriesByAgent(101L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getAgentId());
    }

    @Test
    void testGetById_Success() {
        // Arrange
        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(testDelivery));

        // Act
        Delivery result = deliveryService.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void testGetById_NotFound_ThrowsException() {
        // Arrange
        when(deliveryRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(DeliveryNotFoundException.class, () -> {
            deliveryService.getById(999L);
        });
    }

    @Test
    void testGetByOrderId_Success() {
        // Arrange
        when(deliveryRepository.findByOrderId(100L)).thenReturn(Optional.of(testDelivery));

        // Act
        Delivery result = deliveryService.getByOrderId(100L);

        // Assert
        assertNotNull(result);
        assertEquals(100L, result.getOrderId());
    }

    @Test
    void testGetByOrderId_NotFound_ThrowsException() {
        // Arrange
        when(deliveryRepository.findByOrderId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(DeliveryNotFoundException.class, () -> {
            deliveryService.getByOrderId(999L);
        });
    }

    @Test
    void testGetAllDeliveries_Success() {
        // Arrange
        List<Delivery> deliveries = Arrays.asList(testDelivery);
        when(deliveryRepository.findAll()).thenReturn(deliveries);

        // Act
        List<Delivery> result = deliveryService.getAllDeliveries();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
