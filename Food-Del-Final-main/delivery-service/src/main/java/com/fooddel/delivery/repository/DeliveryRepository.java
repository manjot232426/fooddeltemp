package com.fooddel.delivery.repository;

import com.fooddel.delivery.entity.Delivery;
import com.fooddel.delivery.entity.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByAgentId(Long agentId);

    List<Delivery> findByStatus(DeliveryStatus status);

    Optional<Delivery> findByOrderId(Long orderId);

    // Find deliveries assigned within a date range
    List<Delivery> findByAssignedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    // Find deliveries by status and date range
    List<Delivery> findByStatusAndAssignedAtBetween(DeliveryStatus status, LocalDateTime startDate, LocalDateTime endDate);

    // Find deliveries by agent and date range
    List<Delivery> findByAgentIdAndAssignedAtBetween(Long agentId, LocalDateTime startDate, LocalDateTime endDate);

    // Complex query for multiple filters
    @Query("SELECT d FROM Delivery d WHERE " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:agentId IS NULL OR d.agentId = :agentId) AND " +
           "(:startDate IS NULL OR d.assignedAt >= :startDate) AND " +
           "(:endDate IS NULL OR d.assignedAt <= :endDate)")
    List<Delivery> findByFilters(
            @Param("status") DeliveryStatus status,
            @Param("agentId") Long agentId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Find active deliveries for an agent (not delivered or cancelled)
    @Query("SELECT d FROM Delivery d WHERE d.agentId = :agentId AND " +
           "d.status NOT IN ('DELIVERED', 'CANCELLED', 'REJECTED')")
    List<Delivery> findActiveDeliveriesByAgent(@Param("agentId") Long agentId);

    // Find completed deliveries for an agent
    @Query("SELECT d FROM Delivery d WHERE d.agentId = :agentId AND " +
           "d.status = 'DELIVERED' ORDER BY d.deliveredAt DESC")
    List<Delivery> findCompletedDeliveriesByAgent(@Param("agentId") Long agentId);

    // Find deliveries by agent and status
    List<Delivery> findByAgentIdAndStatus(Long agentId, DeliveryStatus status);

    // Calculate earnings for agent in date range
    @Query("SELECT COALESCE(SUM(d.deliveryCost), 0.0) FROM Delivery d WHERE " +
           "d.agentId = :agentId AND d.status = 'DELIVERED' AND " +
           "d.deliveredAt BETWEEN :startDate AND :endDate")
    Double calculateEarnings(
            @Param("agentId") Long agentId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Count deliveries for agent in date range
    @Query("SELECT COUNT(d) FROM Delivery d WHERE " +
           "d.agentId = :agentId AND d.status = 'DELIVERED' AND " +
           "d.deliveredAt BETWEEN :startDate AND :endDate")
    Integer countDeliveries(
            @Param("agentId") Long agentId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
