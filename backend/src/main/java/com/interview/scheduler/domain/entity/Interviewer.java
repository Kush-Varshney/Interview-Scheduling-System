package com.interview.scheduler.domain.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing an interviewer in the system.
 * Follows DDD principles with encapsulated business logic.
 */
public class Interviewer {
    private Long id;
    private String name;
    private String email;
    private String department;
    private Integer maxInterviewsPerWeek;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Private constructor for builder pattern
    private Interviewer() {}

    public static InterviewerBuilder builder() {
        return new InterviewerBuilder();
    }

    // Business logic methods
    public boolean canScheduleMoreInterviews(int currentWeeklyCount) {
        return active && currentWeeklyCount < maxInterviewsPerWeek;
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void activate() {
        this.active = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateMaxInterviews(int maxInterviews) {
        if (maxInterviews < 1) {
            throw new IllegalArgumentException("Maximum interviews must be at least 1");
        }
        this.maxInterviewsPerWeek = maxInterviews;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public Integer getMaxInterviewsPerWeek() { return maxInterviewsPerWeek; }
    public Boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Interviewer that = (Interviewer) o;
        return Objects.equals(id, that.id) && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    // Builder class
    public static class InterviewerBuilder {
        private final Interviewer interviewer = new Interviewer();

        public InterviewerBuilder id(Long id) {
            interviewer.id = id;
            return this;
        }

        public InterviewerBuilder name(String name) {
            interviewer.name = name;
            return this;
        }

        public InterviewerBuilder email(String email) {
            interviewer.email = email;
            return this;
        }

        public InterviewerBuilder department(String department) {
            interviewer.department = department;
            return this;
        }

        public InterviewerBuilder maxInterviewsPerWeek(Integer max) {
            interviewer.maxInterviewsPerWeek = max;
            return this;
        }

        public InterviewerBuilder active(Boolean active) {
            interviewer.active = active;
            return this;
        }

        public InterviewerBuilder createdAt(LocalDateTime createdAt) {
            interviewer.createdAt = createdAt;
            return this;
        }

        public InterviewerBuilder updatedAt(LocalDateTime updatedAt) {
            interviewer.updatedAt = updatedAt;
            return this;
        }

        public Interviewer build() {
            if (interviewer.name == null || interviewer.email == null) {
                throw new IllegalStateException("Name and email are required");
            }
            if (interviewer.maxInterviewsPerWeek == null) {
                interviewer.maxInterviewsPerWeek = 10; // Default
            }
            if (interviewer.active == null) {
                interviewer.active = true;
            }
            if (interviewer.createdAt == null) {
                interviewer.createdAt = LocalDateTime.now();
            }
            interviewer.updatedAt = LocalDateTime.now();
            return interviewer;
        }
    }
}
