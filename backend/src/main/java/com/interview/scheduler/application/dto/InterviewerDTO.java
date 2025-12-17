package com.interview.scheduler.application.dto;

import com.interview.scheduler.domain.entity.Interviewer;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Interviewer entity.
 */
public record InterviewerDTO(
    Long id,
    String name,
    String email,
    String department,
    Integer maxInterviewsPerWeek,
    Boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static InterviewerDTO fromEntity(Interviewer interviewer) {
        return new InterviewerDTO(
            interviewer.getId(),
            interviewer.getName(),
            interviewer.getEmail(),
            interviewer.getDepartment(),
            interviewer.getMaxInterviewsPerWeek(),
            interviewer.isActive(),
            interviewer.getCreatedAt(),
            interviewer.getUpdatedAt()
        );
    }
}
