package com.interview.scheduler.application.request;

import jakarta.validation.constraints.NotNull;

/**
 * Request object for booking an interview slot.
 */
public record BookSlotRequest(
    @NotNull(message = "Candidate ID is required")
    Long candidateId,
    
    Integer expectedVersion  // For optimistic locking
) {}
