package com.interview.scheduler.infrastructure.persistence.mapper;

import com.interview.scheduler.domain.entity.Candidate;
import com.interview.scheduler.infrastructure.persistence.entity.CandidateJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between domain entity and JPA entity for Candidate.
 */
@Component
public class CandidateMapper {

    public Candidate toDomain(CandidateJpaEntity entity) {
        if (entity == null) return null;
        
        return Candidate.builder()
            .id(entity.getId())
            .name(entity.getName())
            .email(entity.getEmail())
            .phone(entity.getPhone())
            .resumeUrl(entity.getResumeUrl())
            .position(entity.getPosition())
            .hasBookedSlot(entity.getHasBookedSlot())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public CandidateJpaEntity toJpa(Candidate domain) {
        if (domain == null) return null;
        
        CandidateJpaEntity entity = new CandidateJpaEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setEmail(domain.getEmail());
        entity.setPhone(domain.getPhone());
        entity.setResumeUrl(domain.getResumeUrl());
        entity.setPosition(domain.getPosition());
        entity.setHasBookedSlot(domain.hasBookedSlot());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
