package com.interview.scheduler.infrastructure.api.controller;

import com.interview.scheduler.application.dto.InterviewSlotDTO;
import com.interview.scheduler.application.dto.PageDTO;
import com.interview.scheduler.application.request.BookSlotRequest;
import com.interview.scheduler.application.request.UpdateSlotRequest;
import com.interview.scheduler.application.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST controller for interview slot operations.
 */
@RestController
@RequestMapping("/api/v1/slots")
@Tag(name = "Interview Slots", description = "Interview slot booking and management")
public class SlotController {

    private final BookingService bookingService;

    public SlotController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/available")
    @Operation(summary = "Get available slots with cursor-based pagination")
    public ResponseEntity<PageDTO<InterviewSlotDTO>> getAvailableSlots(
            @RequestParam(required = false) Long cursor,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(bookingService.getAvailableSlots(cursor, pageSize, from, to));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get slot by ID")
    public ResponseEntity<InterviewSlotDTO> getSlot(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getSlot(id));
    }

    @GetMapping("/interviewer/{interviewerId}")
    @Operation(summary = "Get slots by interviewer")
    public ResponseEntity<List<InterviewSlotDTO>> getSlotsByInterviewer(@PathVariable Long interviewerId) {
        return ResponseEntity.ok(bookingService.getSlotsByInterviewer(interviewerId));
    }

    @GetMapping("/candidate/{candidateId}")
    @Operation(summary = "Get slots by candidate")
    public ResponseEntity<List<InterviewSlotDTO>> getSlotsByCandidate(@PathVariable Long candidateId) {
        return ResponseEntity.ok(bookingService.getSlotsByCandidate(candidateId));
    }

    @PostMapping("/{id}/book")
    @Operation(summary = "Book an available slot (concurrency-safe with pessimistic locking)")
    public ResponseEntity<InterviewSlotDTO> bookSlot(
            @PathVariable Long id,
            @Valid @RequestBody BookSlotRequest request) {
        return ResponseEntity.ok(bookingService.bookSlot(id, request));
    }

    @PostMapping("/{id}/book-optimistic")
    @Operation(summary = "Book an available slot (using optimistic locking)")
    public ResponseEntity<InterviewSlotDTO> bookSlotOptimistic(
            @PathVariable Long id,
            @Valid @RequestBody BookSlotRequest request) {
        return ResponseEntity.ok(bookingService.bookSlotOptimistic(id, request));
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "Confirm a booked slot")
    public ResponseEntity<InterviewSlotDTO> confirmSlot(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.confirmSlot(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a slot")
    public ResponseEntity<InterviewSlotDTO> cancelSlot(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelSlot(id));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Mark slot as completed")
    public ResponseEntity<InterviewSlotDTO> completeSlot(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.completeSlot(id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update slot details (meeting link, notes)")
    public ResponseEntity<InterviewSlotDTO> updateSlot(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSlotRequest request) {
        return ResponseEntity.ok(bookingService.updateSlot(id, request));
    }
}
