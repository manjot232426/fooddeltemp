package com.fooddel.delivery.repository;

import com.fooddel.delivery.entity.AgentRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AgentRatingRepository extends JpaRepository<AgentRating, Long> {

    // Get all ratings for an agent
    List<AgentRating> findByAgentIdOrderByCreatedAtDesc(Long agentId);

    // Get rating for a specific delivery
    Optional<AgentRating> findByDeliveryId(Long deliveryId);

    // Get ratings by customer
    List<AgentRating> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    // Calculate average rating for an agent
    @Query("SELECT AVG(r.rating) FROM AgentRating r WHERE r.agentId = :agentId")
    Double calculateAverageRating(@Param("agentId") Long agentId);

    // Calculate average rating for a time period
    @Query("SELECT AVG(r.rating) FROM AgentRating r WHERE r.agentId = :agentId " +
           "AND r.createdAt BETWEEN :startDate AND :endDate")
    Double calculateAverageRatingForPeriod(
            @Param("agentId") Long agentId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Count ratings by star level
    @Query("SELECT r.rating, COUNT(r) FROM AgentRating r WHERE r.agentId = :agentId " +
           "GROUP BY r.rating ORDER BY r.rating DESC")
    List<Object[]> getRatingDistribution(@Param("agentId") Long agentId);

    // Get recent ratings
    List<AgentRating> findTop10ByAgentIdOrderByCreatedAtDesc(Long agentId);
}
