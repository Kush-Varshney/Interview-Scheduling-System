package com.interview.scheduler.infrastructure.api.controller;

import com.interview.scheduler.application.dto.InterviewSlotDTO;
import com.interview.scheduler.application.dto.WeeklyAvailabilityDTO;
import com.interview.scheduler.application.request.SetAvailabilityRequest;
import com.interview.scheduler.application.service.AvailabilityService;
import com.interview.scheduler.application.service.SlotGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for managing interviewer availability and slot generation.
 */
@RestController
@RequestMapping("/api/v1/availability")
@Tag(name = "Availability", description = "Interviewer availability and slot generation")
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final SlotGenerationService slotGenerationService;

    public AvailabilityController(AvailabilityService availabilityService, SlotGenerationService slotGenerationService) {
        this.availabilityService = availabilityService;
        this.slotGenerationService = slotGenerationService;
    }

    @PostMapping("/interviewers/{interviewerId}")
    @Operation(summary = "Set availability for a specific day")
    public ResponseEntity<WeeklyAvailabilityDTO> setAvailability(
            @PathVariable Long interviewerId,
            @Valid @RequestBody SetAvailabilityRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(availabilityService.setAvailability(interviewerId, request));
    }

    @GetMapping("/interviewers/{interviewerId}")
    @Operation(summary = "Get all availability for an interviewer")
    public ResponseEntity<List<WeeklyAvailabilityDTO>> getAvailability(
            @PathVariable Long interviewerId,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        List<WeeklyAvailabilityDTO> availabilities = activeOnly 
            ? availabilityService.getActiveAvailability(interviewerId)
            : availabilityService.getAvailability(interviewerId);
        return ResponseEntity.ok(availabilities);
    }

    @DeleteMapping("/{availabilityId}")
    @Operation(summary = "Delete availability")
    public ResponseEntity<Void> deleteAvailability(@PathVariable Long availabilityId) {
        availabilityService.deleteAvailability(availabilityId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{availabilityId}/deactivate")
    @Operation(summary = "Deactivate availability")
    public ResponseEntity<WeeklyAvailabilityDTO> deactivateAvailability(@PathVariable Long availabilityId) {
        return ResponseEntity.ok(availabilityService.deactivateAvailability(availabilityId));
    }

    @PostMapping("/interviewers/{interviewerId}/generate-slots")
    @Operation(summary = "Generate interview slots for next 2 weeks based on availability")
    public ResponseEntity<List<InterviewSlotDTO>> generateSlots(@PathVariable Long interviewerId) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(slotGenerationService.generateSlotsForInterviewer(interviewerId));
    }

    @PostMapping("/generate-all-slots")
    @Operation(summary = "Generate slots for all active interviewers")
    public ResponseEntity<Map<String, Integer>> generateAllSlots() {
        int count = slotGenerationService.generateSlotsForAllInterviewers();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("slotsGenerated", count));
    }
}
