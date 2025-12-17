package com.interview.scheduler.infrastructure.api.controller;

import com.interview.scheduler.application.dto.CandidateDTO;
import com.interview.scheduler.application.request.CreateCandidateRequest;
import com.interview.scheduler.application.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for candidate management.
 */
@RestController
@RequestMapping("/api/v1/candidates")
@Tag(name = "Candidates", description = "Candidate management operations")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping
    @Operation(summary = "Create a new candidate")
    public ResponseEntity<CandidateDTO> createCandidate(@Valid @RequestBody CreateCandidateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidateService.createCandidate(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get candidate by ID")
    public ResponseEntity<CandidateDTO> getCandidate(@PathVariable Long id) {
        return ResponseEntity.ok(candidateService.getCandidate(id));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get candidate by email")
    public ResponseEntity<CandidateDTO> getCandidateByEmail(@PathVariable String email) {
        return ResponseEntity.ok(candidateService.getCandidateByEmail(email));
    }

    @GetMapping
    @Operation(summary = "Get all candidates")
    public ResponseEntity<List<CandidateDTO>> getAllCandidates(
            @RequestParam(required = false, defaultValue = "false") boolean withoutBooking) {
        List<CandidateDTO> candidates = withoutBooking 
            ? candidateService.getCandidatesWithoutBooking() 
            : candidateService.getAllCandidates();
        return ResponseEntity.ok(candidates);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a candidate")
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }
}
