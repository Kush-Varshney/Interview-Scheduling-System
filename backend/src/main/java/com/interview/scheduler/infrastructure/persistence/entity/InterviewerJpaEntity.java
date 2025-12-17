package com.interview.scheduler.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA entity for interviewers - infrastructure layer persistence model.
 */
@Entity
@Table(name = "interviewers", indexes = {
    @Index(name = "idx_interviewer_email", columnList = "email", unique = true),
    @Index(name = "idx_interviewer_department", columnList = "department"),
    @Index(name = "idx_interviewer_active", columnList = "active")
})
public class InterviewerJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(length = 100)
    private String department;

    @Column(name = "max_interviews_per_week", nullable = false)
    private Integer maxInterviewsPerWeek = 10;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getMaxInterviewsPerWeek() { return maxInterviewsPerWeek; }
    public void setMaxInterviewsPerWeek(Integer maxInterviewsPerWeek) { this.maxInterviewsPerWeek = maxInterviewsPerWeek; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
