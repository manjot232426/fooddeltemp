package com.fooddel.delivery.repository;

import com.fooddel.delivery.entity.AgentPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AgentPerformanceRepository extends JpaRepository<AgentPerformance, Long> {

    // Get performance for a specific agent and date
    Optional<AgentPerformance> findByAgentIdAndDate(Long agentId, LocalDate date);

    // Get performance history for an agent
    List<AgentPerformance> findByAgentIdAndDateBetweenOrderByDateDesc(
            Long agentId, 
            LocalDate startDate, 
            LocalDate endDate
    );

    // Get all agents' performance for a specific date
    List<AgentPerformance> findByDate(LocalDate date);

    // Get top performers by deliveries
    @Query("SELECT ap FROM AgentPerformance ap WHERE ap.date = :date " +
           "ORDER BY ap.completedDeliveries DESC")
    List<AgentPerformance> findTopPerformersByDeliveries(
            @Param("date") LocalDate date
    );

    // Get top performers by rating
    @Query("SELECT ap FROM AgentPerformance ap WHERE ap.date = :date " +
           "AND ap.averageRating IS NOT NULL " +
           "ORDER BY ap.averageRating DESC, ap.completedDeliveries DESC")
    List<AgentPerformance> findTopPerformersByRating(
            @Param("date") LocalDate date
    );

    // Get agents with low performance
    @Query("SELECT ap FROM AgentPerformance ap WHERE ap.date = :date " +
           "AND (ap.averageRating < :minRating OR ap.cancelledDeliveries > :maxCancelled)")
    List<AgentPerformance> findLowPerformers(
            @Param("date") LocalDate date,
            @Param("minRating") Double minRating,
            @Param("maxCancelled") Integer maxCancelled
    );
}
