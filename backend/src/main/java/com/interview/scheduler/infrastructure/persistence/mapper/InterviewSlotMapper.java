package com.interview.scheduler.infrastructure.persistence.mapper;

import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.infrastructure.persistence.entity.InterviewSlotJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between domain entity and JPA entity for InterviewSlot.
 */
@Component
public class InterviewSlotMapper {

    public InterviewSlot toDomain(InterviewSlotJpaEntity entity) {
        if (entity == null) return null;
        
        return InterviewSlot.builder()
            .id(entity.getId())
            .interviewerId(entity.getInterviewerId())
            .candidateId(entity.getCandidateId())
            .startTime(entity.getStartTime())
            .endTime(entity.getEndTime())
            .status(entity.getStatus())
            .meetingLink(entity.getMeetingLink())
            .notes(entity.getNotes())
            .version(entity.getVersion())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public InterviewSlotJpaEntity toJpa(InterviewSlot domain) {
        if (domain == null) return null;
        
        InterviewSlotJpaEntity entity = new InterviewSlotJpaEntity();
        entity.setId(domain.getId());
        entity.setInterviewerId(domain.getInterviewerId());
        entity.setCandidateId(domain.getCandidateId());
        entity.setStartTime(domain.getStartTime());
        entity.setEndTime(domain.getEndTime());
        entity.setStatus(domain.getStatus());
        entity.setMeetingLink(domain.getMeetingLink());
        entity.setNotes(domain.getNotes());
        entity.setVersion(domain.getVersion());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
