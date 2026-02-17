package com.fooddel.delivery.controller;

import com.fooddel.delivery.dto.AgentScheduleRequest;
import com.fooddel.delivery.dto.AgentScheduleResponse;
import com.fooddel.delivery.entity.AgentSchedule;
import com.fooddel.delivery.service.AgentScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/schedules")
public class AgentScheduleController {

    @Autowired
    private AgentScheduleService scheduleService;

    // Create schedule for an agent
    @PostMapping("/agent/{agentId}")
    public ResponseEntity<AgentScheduleResponse> createSchedule(
            @PathVariable Long agentId,
            @RequestBody AgentScheduleRequest request) {
        AgentSchedule schedule = scheduleService.createSchedule(
                agentId,
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getEndTime(),
                request.getIsAvailable()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(schedule));
    }

    // Update schedule
    @PutMapping("/{scheduleId}")
    public ResponseEntity<AgentScheduleResponse> updateSchedule(
            @PathVariable Long scheduleId,
            @RequestBody AgentScheduleRequest request) {
        AgentSchedule schedule = scheduleService.updateSchedule(
                scheduleId,
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getEndTime(),
                request.getIsAvailable()
        );
        return ResponseEntity.ok(mapToResponse(schedule));
    }

    // Delete schedule
    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long scheduleId) {
        scheduleService.deleteSchedule(scheduleId);
        return ResponseEntity.noContent().build();
    }

    // Get all schedules for an agent
    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<AgentScheduleResponse>> getAgentSchedules(@PathVariable Long agentId) {
        List<AgentSchedule> schedules = scheduleService.getAgentSchedules(agentId);
        List<AgentScheduleResponse> response = schedules.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // Get schedule by ID
    @GetMapping("/{scheduleId}")
    public ResponseEntity<AgentScheduleResponse> getScheduleById(@PathVariable Long scheduleId) {
        AgentSchedule schedule = scheduleService.getScheduleById(scheduleId);
        return ResponseEntity.ok(mapToResponse(schedule));
    }

    // Get all schedules
    @GetMapping
    public ResponseEntity<List<AgentScheduleResponse>> getAllSchedules() {
        List<AgentSchedule> schedules = scheduleService.getAllSchedules();
        List<AgentScheduleResponse> response = schedules.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // Check if agent is available at specific time
    @GetMapping("/agent/{agentId}/check")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long agentId,
            @RequestParam DayOfWeek dayOfWeek,
            @RequestParam String time) {
        LocalTime localTime = LocalTime.parse(time);
        boolean isAvailable = scheduleService.isAgentAvailable(agentId, dayOfWeek, localTime);
        return ResponseEntity.ok(isAvailable);
    }

    // Helper method to map entity to response DTO
    private AgentScheduleResponse mapToResponse(AgentSchedule schedule) {
        return new AgentScheduleResponse(
                schedule.getId(),
                schedule.getAgentId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getIsAvailable()
        );
    }
}
