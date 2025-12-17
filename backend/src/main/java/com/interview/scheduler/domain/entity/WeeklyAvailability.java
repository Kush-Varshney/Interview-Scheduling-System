package com.interview.scheduler.domain.entity;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Domain entity representing an interviewer's weekly availability pattern.
 */
public class WeeklyAvailability {
    private Long id;
    private Long interviewerId;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer slotDurationMinutes;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private WeeklyAvailability() {}

    public static WeeklyAvailabilityBuilder builder() {
        return new WeeklyAvailabilityBuilder();
    }

    // Business logic
    public boolean isValidTimeRange() {
        return startTime.isBefore(endTime);
    }

    public int getNumberOfSlots() {
        if (!isValidTimeRange()) return 0;
        long minutes = java.time.Duration.between(startTime, endTime).toMinutes();
        return (int) (minutes / slotDurationMinutes);
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void activate() {
        this.active = true;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public Long getInterviewerId() { return interviewerId; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public Integer getSlotDurationMinutes() { return slotDurationMinutes; }
    public Boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WeeklyAvailability that = (WeeklyAvailability) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static class WeeklyAvailabilityBuilder {
        private final WeeklyAvailability availability = new WeeklyAvailability();

        public WeeklyAvailabilityBuilder id(Long id) {
            availability.id = id;
            return this;
        }

        public WeeklyAvailabilityBuilder interviewerId(Long interviewerId) {
            availability.interviewerId = interviewerId;
            return this;
        }

        public WeeklyAvailabilityBuilder dayOfWeek(DayOfWeek dayOfWeek) {
            availability.dayOfWeek = dayOfWeek;
            return this;
        }

        public WeeklyAvailabilityBuilder startTime(LocalTime startTime) {
            availability.startTime = startTime;
            return this;
        }

        public WeeklyAvailabilityBuilder endTime(LocalTime endTime) {
            availability.endTime = endTime;
            return this;
        }

        public WeeklyAvailabilityBuilder slotDurationMinutes(Integer duration) {
            availability.slotDurationMinutes = duration;
            return this;
        }

        public WeeklyAvailabilityBuilder active(Boolean active) {
            availability.active = active;
            return this;
        }

        public WeeklyAvailabilityBuilder createdAt(LocalDateTime createdAt) {
            availability.createdAt = createdAt;
            return this;
        }

        public WeeklyAvailabilityBuilder updatedAt(LocalDateTime updatedAt) {
            availability.updatedAt = updatedAt;
            return this;
        }

        public WeeklyAvailability build() {
            if (availability.interviewerId == null || availability.dayOfWeek == null) {
                throw new IllegalStateException("Interviewer ID and day of week are required");
            }
            if (availability.startTime == null || availability.endTime == null) {
                throw new IllegalStateException("Start and end times are required");
            }
            if (!availability.isValidTimeRange()) {
                throw new IllegalArgumentException("Start time must be before end time");
            }
            if (availability.slotDurationMinutes == null) {
                availability.slotDurationMinutes = 60; // Default 1 hour
            }
            if (availability.active == null) {
                availability.active = true;
            }
            if (availability.createdAt == null) {
                availability.createdAt = LocalDateTime.now();
            }
            availability.updatedAt = LocalDateTime.now();
            return availability;
        }
    }
}
