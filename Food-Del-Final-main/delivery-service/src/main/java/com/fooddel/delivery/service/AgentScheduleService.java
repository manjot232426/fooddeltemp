package com.fooddel.delivery.service;

import com.fooddel.delivery.entity.AgentSchedule;
import com.fooddel.delivery.repository.AgentScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
public class AgentScheduleService {

    @Autowired
    private AgentScheduleRepository scheduleRepository;

    @Autowired
    private AgentService agentService;

    public AgentSchedule createSchedule(Long agentId, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, Boolean isAvailable) {
        // Verify agent exists
        agentService.getAgentById(agentId);

        // Validate times
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Check if schedule already exists for this day
        scheduleRepository.findByAgentIdAndDayOfWeek(agentId, dayOfWeek)
                .ifPresent(existing -> {
                    throw new IllegalStateException("Schedule already exists for " + dayOfWeek + ". Use update instead.");
                });

        AgentSchedule schedule = new AgentSchedule();
        schedule.setAgentId(agentId);
        schedule.setDayOfWeek(dayOfWeek);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        schedule.setIsAvailable(isAvailable != null ? isAvailable : true);

        return scheduleRepository.save(schedule);
    }

    public AgentSchedule updateSchedule(Long scheduleId, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, Boolean isAvailable) {
        AgentSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        if (startTime != null && endTime != null && startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        if (dayOfWeek != null) {
            schedule.setDayOfWeek(dayOfWeek);
        }
        if (startTime != null) {
            schedule.setStartTime(startTime);
        }
        if (endTime != null) {
            schedule.setEndTime(endTime);
        }
        if (isAvailable != null) {
            schedule.setIsAvailable(isAvailable);
        }

        return scheduleRepository.save(schedule);
    }

    public void deleteSchedule(Long scheduleId) {
        if (!scheduleRepository.existsById(scheduleId)) {
            throw new RuntimeException("Schedule not found");
        }
        scheduleRepository.deleteById(scheduleId);
    }

    public List<AgentSchedule> getAgentSchedules(Long agentId) {
        return scheduleRepository.findByAgentId(agentId);
    }

    public AgentSchedule getScheduleById(Long scheduleId) {
        return scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    public List<AgentSchedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public boolean isAgentAvailable(Long agentId, DayOfWeek dayOfWeek, LocalTime time) {
        return scheduleRepository.findByAgentIdAndDayOfWeek(agentId, dayOfWeek)
                .map(schedule -> schedule.getIsAvailable() &&
                        !time.isBefore(schedule.getStartTime()) &&
                        !time.isAfter(schedule.getEndTime()))
                .orElse(false);
    }
}
