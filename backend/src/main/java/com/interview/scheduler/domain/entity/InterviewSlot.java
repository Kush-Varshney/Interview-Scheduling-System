package com.interview.scheduler.domain.entity;

import com.interview.scheduler.domain.enums.SlotStatus;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing an interview slot.
 * Contains core business logic for slot management.
 */
public class InterviewSlot {
    private Long id;
    private Long interviewerId;
    private Long candidateId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private SlotStatus status;
    private String meetingLink;
    private String notes;
    private Integer version; // For optimistic locking
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient fields for display
    private String interviewerName;
    private String candidateName;

    private InterviewSlot() {}

    public static InterviewSlotBuilder builder() {
        return new InterviewSlotBuilder();
    }

    // Business logic methods
    public boolean isAvailable() {
        return status == SlotStatus.AVAILABLE && candidateId == null;
    }

    public boolean canBeBooked() {
        return isAvailable() && startTime.isAfter(LocalDateTime.now());
    }

    public void book(Long candidateId) {
        if (!canBeBooked()) {
            throw new IllegalStateException("Slot cannot be booked");
        }
        this.candidateId = candidateId;
        this.status = SlotStatus.BOOKED;
        this.updatedAt = LocalDateTime.now();
    }

    public void confirm() {
        if (status != SlotStatus.BOOKED) {
            throw new IllegalStateException("Only booked slots can be confirmed");
        }
        this.status = SlotStatus.CONFIRMED;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel() {
        if (status == SlotStatus.COMPLETED) {
            throw new IllegalStateException("Completed slots cannot be cancelled");
        }
        this.candidateId = null;
        this.status = SlotStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    public void complete() {
        if (status != SlotStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed slots can be completed");
        }
        this.status = SlotStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void release() {
        this.candidateId = null;
        this.status = SlotStatus.AVAILABLE;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean overlaps(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return !endTime.isBefore(otherStart) && !startTime.isAfter(otherEnd);
    }

    public long getDurationMinutes() {
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }

    // Getters
    public Long getId() { return id; }
    public Long getInterviewerId() { return interviewerId; }
    public Long getCandidateId() { return candidateId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public SlotStatus getStatus() { return status; }
    public String getMeetingLink() { return meetingLink; }
    public String getNotes() { return notes; }
    public Integer getVersion() { return version; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getInterviewerName() { return interviewerName; }
    public String getCandidateName() { return candidateName; }

    // Setters for transient fields
    public void setInterviewerName(String name) { this.interviewerName = name; }
    public void setCandidateName(String name) { this.candidateName = name; }
    public void setMeetingLink(String link) { this.meetingLink = link; this.updatedAt = LocalDateTime.now(); }
    public void setNotes(String notes) { this.notes = notes; this.updatedAt = LocalDateTime.now(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InterviewSlot that = (InterviewSlot) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static class InterviewSlotBuilder {
        private final InterviewSlot slot = new InterviewSlot();

        public InterviewSlotBuilder id(Long id) {
            slot.id = id;
            return this;
        }

        public InterviewSlotBuilder interviewerId(Long interviewerId) {
            slot.interviewerId = interviewerId;
            return this;
        }

        public InterviewSlotBuilder candidateId(Long candidateId) {
            slot.candidateId = candidateId;
            return this;
        }

        public InterviewSlotBuilder startTime(LocalDateTime startTime) {
            slot.startTime = startTime;
            return this;
        }

        public InterviewSlotBuilder endTime(LocalDateTime endTime) {
            slot.endTime = endTime;
            return this;
        }

        public InterviewSlotBuilder status(SlotStatus status) {
            slot.status = status;
            return this;
        }

        public InterviewSlotBuilder meetingLink(String link) {
            slot.meetingLink = link;
            return this;
        }

        public InterviewSlotBuilder notes(String notes) {
            slot.notes = notes;
            return this;
        }

        public InterviewSlotBuilder version(Integer version) {
            slot.version = version;
            return this;
        }

        public InterviewSlotBuilder createdAt(LocalDateTime createdAt) {
            slot.createdAt = createdAt;
            return this;
        }

        public InterviewSlotBuilder updatedAt(LocalDateTime updatedAt) {
            slot.updatedAt = updatedAt;
            return this;
        }

        public InterviewSlot build() {
            if (slot.interviewerId == null || slot.startTime == null || slot.endTime == null) {
                throw new IllegalStateException("Interviewer ID, start time, and end time are required");
            }
            if (slot.startTime.isAfter(slot.endTime)) {
                throw new IllegalArgumentException("Start time must be before end time");
            }
            if (slot.status == null) {
                slot.status = SlotStatus.AVAILABLE;
            }
            if (slot.version == null) {
                slot.version = 0;
            }
            if (slot.createdAt == null) {
                slot.createdAt = LocalDateTime.now();
            }
            slot.updatedAt = LocalDateTime.now();
            return slot;
        }
    }
}
