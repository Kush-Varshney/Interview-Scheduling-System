package com.interview.scheduler.application.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request object for creating a new interviewer.
 */
public record CreateInterviewerRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,
    
    @Size(max = 100, message = "Department name must not exceed 100 characters")
    String department,
    
    @Min(value = 1, message = "Maximum interviews per week must be at least 1")
    Integer maxInterviewsPerWeek
) {}
