package com.interview.scheduler.application.dto;

import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.enums.SlotStatus;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for InterviewSlot entity.
 */
public record InterviewSlotDTO(
    Long id,
    Long interviewerId,
    String interviewerName,
    Long candidateId,
    String candidateName,
    LocalDateTime startTime,
    LocalDateTime endTime,
    SlotStatus status,
    String meetingLink,
    String notes,
    Integer version,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static InterviewSlotDTO fromEntity(InterviewSlot slot) {
        return new InterviewSlotDTO(
            slot.getId(),
            slot.getInterviewerId(),
            slot.getInterviewerName(),
            slot.getCandidateId(),
            slot.getCandidateName(),
            slot.getStartTime(),
            slot.getEndTime(),
            slot.getStatus(),
            slot.getMeetingLink(),
            slot.getNotes(),
            slot.getVersion(),
            slot.getCreatedAt(),
            slot.getUpdatedAt()
        );
    }
}
