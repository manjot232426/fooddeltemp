package com.fooddel.delivery.repository;

import com.fooddel.delivery.entity.AgentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Repository
public interface AgentScheduleRepository extends JpaRepository<AgentSchedule, Long> {
    List<AgentSchedule> findByAgentId(Long agentId);
    
    Optional<AgentSchedule> findByAgentIdAndDayOfWeek(Long agentId, DayOfWeek dayOfWeek);
    
    List<AgentSchedule> findByAgentIdAndIsAvailable(Long agentId, Boolean isAvailable);
}
