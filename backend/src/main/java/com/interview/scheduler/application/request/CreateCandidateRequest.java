package com.interview.scheduler.application.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request object for creating a new candidate.
 */
public record CreateCandidateRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,
    
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    String phone,
    
    @Size(max = 500, message = "Resume URL must not exceed 500 characters")
    String resumeUrl,
    
    @Size(max = 100, message = "Position must not exceed 100 characters")
    String position
) {}
