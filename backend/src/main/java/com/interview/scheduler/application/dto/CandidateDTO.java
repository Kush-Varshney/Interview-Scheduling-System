package com.interview.scheduler.application.dto;

import com.interview.scheduler.domain.entity.Candidate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Candidate entity.
 */
public record CandidateDTO(
    Long id,
    String name,
    String email,
    String phone,
    String resumeUrl,
    String position,
    Boolean hasBookedSlot,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static CandidateDTO fromEntity(Candidate candidate) {
        return new CandidateDTO(
            candidate.getId(),
            candidate.getName(),
            candidate.getEmail(),
            candidate.getPhone(),
            candidate.getResumeUrl(),
            candidate.getPosition(),
            candidate.hasBookedSlot(),
            candidate.getCreatedAt(),
            candidate.getUpdatedAt()
        );
    }
}
