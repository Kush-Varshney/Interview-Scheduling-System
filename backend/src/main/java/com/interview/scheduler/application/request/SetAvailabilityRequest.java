package com.interview.scheduler.application.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Request object for setting interviewer availability.
 */
public record SetAvailabilityRequest(
    @NotNull(message = "Day of week is required")
    DayOfWeek dayOfWeek,
    
    @NotNull(message = "Start time is required")
    LocalTime startTime,
    
    @NotNull(message = "End time is required")
    LocalTime endTime,
    
    @Min(value = 15, message = "Slot duration must be at least 15 minutes")
    Integer slotDurationMinutes
) {}
