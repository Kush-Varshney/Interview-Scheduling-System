package com.interview.scheduler.infrastructure.persistence.mapper;

import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.infrastructure.persistence.entity.InterviewerJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between domain entity and JPA entity for Interviewer.
 */
@Component
public class InterviewerMapper {

    public Interviewer toDomain(InterviewerJpaEntity entity) {
        if (entity == null) return null;
        
        return Interviewer.builder()
            .id(entity.getId())
            .name(entity.getName())
            .email(entity.getEmail())
            .department(entity.getDepartment())
            .maxInterviewsPerWeek(entity.getMaxInterviewsPerWeek())
            .active(entity.getActive())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public InterviewerJpaEntity toJpa(Interviewer domain) {
        if (domain == null) return null;
        
        InterviewerJpaEntity entity = new InterviewerJpaEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setEmail(domain.getEmail());
        entity.setDepartment(domain.getDepartment());
        entity.setMaxInterviewsPerWeek(domain.getMaxInterviewsPerWeek());
        entity.setActive(domain.isActive());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
