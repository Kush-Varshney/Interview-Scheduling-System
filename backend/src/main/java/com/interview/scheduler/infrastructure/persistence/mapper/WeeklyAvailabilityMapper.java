package com.interview.scheduler.infrastructure.persistence.mapper;

import com.interview.scheduler.domain.entity.WeeklyAvailability;
import com.interview.scheduler.infrastructure.persistence.entity.WeeklyAvailabilityJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between domain entity and JPA entity for WeeklyAvailability.
 */
@Component
public class WeeklyAvailabilityMapper {

    public WeeklyAvailability toDomain(WeeklyAvailabilityJpaEntity entity) {
        if (entity == null) return null;
        
        return WeeklyAvailability.builder()
            .id(entity.getId())
            .interviewerId(entity.getInterviewerId())
            .dayOfWeek(entity.getDayOfWeek())
            .startTime(entity.getStartTime())
            .endTime(entity.getEndTime())
            .slotDurationMinutes(entity.getSlotDurationMinutes())
            .active(entity.getActive())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public WeeklyAvailabilityJpaEntity toJpa(WeeklyAvailability domain) {
        if (domain == null) return null;
        
        WeeklyAvailabilityJpaEntity entity = new WeeklyAvailabilityJpaEntity();
        entity.setId(domain.getId());
        entity.setInterviewerId(domain.getInterviewerId());
        entity.setDayOfWeek(domain.getDayOfWeek());
        entity.setStartTime(domain.getStartTime());
        entity.setEndTime(domain.getEndTime());
        entity.setSlotDurationMinutes(domain.getSlotDurationMinutes());
        entity.setActive(domain.isActive());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
