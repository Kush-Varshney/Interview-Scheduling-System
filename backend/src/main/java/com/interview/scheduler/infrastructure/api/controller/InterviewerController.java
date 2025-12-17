package com.interview.scheduler.infrastructure.api.controller;

import com.interview.scheduler.application.dto.InterviewerDTO;
import com.interview.scheduler.application.request.CreateInterviewerRequest;
import com.interview.scheduler.application.service.InterviewerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for interviewer management.
 */
@RestController
@RequestMapping("/api/v1/interviewers")
@Tag(name = "Interviewers", description = "Interviewer management operations")
public class InterviewerController {

    private final InterviewerService interviewerService;

    public InterviewerController(InterviewerService interviewerService) {
        this.interviewerService = interviewerService;
    }

    @PostMapping
    @Operation(summary = "Create a new interviewer")
    public ResponseEntity<InterviewerDTO> createInterviewer(@Valid @RequestBody CreateInterviewerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewerService.createInterviewer(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get interviewer by ID")
    public ResponseEntity<InterviewerDTO> getInterviewer(@PathVariable Long id) {
        return ResponseEntity.ok(interviewerService.getInterviewer(id));
    }

    @GetMapping
    @Operation(summary = "Get all interviewers")
    public ResponseEntity<List<InterviewerDTO>> getAllInterviewers(
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        List<InterviewerDTO> interviewers = activeOnly 
            ? interviewerService.getActiveInterviewers() 
            : interviewerService.getAllInterviewers();
        return ResponseEntity.ok(interviewers);
    }

    @PatchMapping("/{id}/max-interviews")
    @Operation(summary = "Update maximum interviews per week")
    public ResponseEntity<InterviewerDTO> updateMaxInterviews(
            @PathVariable Long id,
            @RequestParam int maxInterviews) {
        return ResponseEntity.ok(interviewerService.updateMaxInterviews(id, maxInterviews));
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate an interviewer")
    public ResponseEntity<InterviewerDTO> deactivateInterviewer(@PathVariable Long id) {
        return ResponseEntity.ok(interviewerService.deactivateInterviewer(id));
    }

    @PostMapping("/{id}/activate")
    @Operation(summary = "Activate an interviewer")
    public ResponseEntity<InterviewerDTO> activateInterviewer(@PathVariable Long id) {
        return ResponseEntity.ok(interviewerService.activateInterviewer(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an interviewer")
    public ResponseEntity<Void> deleteInterviewer(@PathVariable Long id) {
        interviewerService.deleteInterviewer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/interview-count")
    @Operation(summary = "Get interview count for current week")
    public ResponseEntity<Integer> getInterviewCount(@PathVariable Long id) {
        return ResponseEntity.ok(interviewerService.getInterviewCountThisWeek(id));
    }
}
