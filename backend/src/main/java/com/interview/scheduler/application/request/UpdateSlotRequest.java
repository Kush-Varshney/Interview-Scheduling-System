package com.interview.scheduler.application.request;

import jakarta.validation.constraints.Size;

/**
 * Request object for updating an interview slot.
 */
public record UpdateSlotRequest(
    @Size(max = 500, message = "Meeting link must not exceed 500 characters")
    String meetingLink,
    
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    String notes,
    
    Integer expectedVersion  // For optimistic locking
) {}
