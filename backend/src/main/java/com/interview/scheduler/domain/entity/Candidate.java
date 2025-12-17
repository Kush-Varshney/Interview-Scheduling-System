package com.interview.scheduler.domain.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing a candidate who can book interview slots.
 */
public class Candidate {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String resumeUrl;
    private String position;
    private Boolean hasBookedSlot;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Candidate() {}

    public static CandidateBuilder builder() {
        return new CandidateBuilder();
    }

    // Business logic
    public boolean canBookSlot() {
        return !hasBookedSlot;
    }

    public void markSlotBooked() {
        if (hasBookedSlot) {
            throw new IllegalStateException("Candidate has already booked a slot");
        }
        this.hasBookedSlot = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void releaseSlot() {
        this.hasBookedSlot = false;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getResumeUrl() { return resumeUrl; }
    public String getPosition() { return position; }
    public Boolean hasBookedSlot() { return hasBookedSlot; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Candidate candidate = (Candidate) o;
        return Objects.equals(id, candidate.id) && Objects.equals(email, candidate.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    public static class CandidateBuilder {
        private final Candidate candidate = new Candidate();

        public CandidateBuilder id(Long id) {
            candidate.id = id;
            return this;
        }

        public CandidateBuilder name(String name) {
            candidate.name = name;
            return this;
        }

        public CandidateBuilder email(String email) {
            candidate.email = email;
            return this;
        }

        public CandidateBuilder phone(String phone) {
            candidate.phone = phone;
            return this;
        }

        public CandidateBuilder resumeUrl(String resumeUrl) {
            candidate.resumeUrl = resumeUrl;
            return this;
        }

        public CandidateBuilder position(String position) {
            candidate.position = position;
            return this;
        }

        public CandidateBuilder hasBookedSlot(Boolean hasBooked) {
            candidate.hasBookedSlot = hasBooked;
            return this;
        }

        public CandidateBuilder createdAt(LocalDateTime createdAt) {
            candidate.createdAt = createdAt;
            return this;
        }

        public CandidateBuilder updatedAt(LocalDateTime updatedAt) {
            candidate.updatedAt = updatedAt;
            return this;
        }

        public Candidate build() {
            if (candidate.name == null || candidate.email == null) {
                throw new IllegalStateException("Name and email are required");
            }
            if (candidate.hasBookedSlot == null) {
                candidate.hasBookedSlot = false;
            }
            if (candidate.createdAt == null) {
                candidate.createdAt = LocalDateTime.now();
            }
            candidate.updatedAt = LocalDateTime.now();
            return candidate;
        }
    }
}
