package com.fooddel.delivery.repository;

import com.fooddel.delivery.entity.AgentLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AgentLocationRepository extends JpaRepository<AgentLocation, Long> {

    // Get latest location for an agent
    Optional<AgentLocation> findFirstByAgentIdOrderByTimestampDesc(Long agentId);

    // Get latest location for a delivery
    Optional<AgentLocation> findFirstByDeliveryIdOrderByTimestampDesc(Long deliveryId);

    // Get location history for an agent
    List<AgentLocation> findByAgentIdAndTimestampBetweenOrderByTimestampDesc(
            Long agentId, 
            LocalDateTime startTime, 
            LocalDateTime endTime
    );

    // Get location history for a delivery
    List<AgentLocation> findByDeliveryIdOrderByTimestampDesc(Long deliveryId);

    // Get recent locations (last N minutes)
    @Query("SELECT al FROM AgentLocation al WHERE al.agentId = :agentId " +
           "AND al.timestamp >= :since ORDER BY al.timestamp DESC")
    List<AgentLocation> findRecentLocations(
            @Param("agentId") Long agentId,
            @Param("since") LocalDateTime since
    );

    // Get all active agent locations (latest for each agent)
    @Query("SELECT al FROM AgentLocation al WHERE al.id IN " +
           "(SELECT MAX(al2.id) FROM AgentLocation al2 WHERE al2.isActive = true " +
           "GROUP BY al2.agentId)")
    List<AgentLocation> findAllActiveAgentLocations();

    // Delete old locations (cleanup)
    void deleteByTimestampBefore(LocalDateTime timestamp);
}
