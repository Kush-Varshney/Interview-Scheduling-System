package com.interview.scheduler.application.dto;

import com.interview.scheduler.domain.entity.WeeklyAvailability;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Data Transfer Object for WeeklyAvailability entity.
 */
public record WeeklyAvailabilityDTO(
    Long id,
    Long interviewerId,
    DayOfWeek dayOfWeek,
    LocalTime startTime,
    LocalTime endTime,
    Integer slotDurationMinutes,
    Boolean active,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static WeeklyAvailabilityDTO fromEntity(WeeklyAvailability availability) {
        return new WeeklyAvailabilityDTO(
            availability.getId(),
            availability.getInterviewerId(),
            availability.getDayOfWeek(),
            availability.getStartTime(),
            availability.getEndTime(),
            availability.getSlotDurationMinutes(),
            availability.isActive(),
            availability.getCreatedAt(),
            availability.getUpdatedAt()
        );
    }
}
