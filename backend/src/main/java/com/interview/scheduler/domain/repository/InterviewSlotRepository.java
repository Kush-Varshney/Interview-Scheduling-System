package com.interview.scheduler.domain.repository;

import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.enums.SlotStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for InterviewSlot entity.
 * Includes methods for concurrency-safe operations.
 */
public interface InterviewSlotRepository {
    
    InterviewSlot save(InterviewSlot slot);
    
    List<InterviewSlot> saveAll(List<InterviewSlot> slots);
    
    Optional<InterviewSlot> findById(Long id);
    
    /**
     * Find slot with pessimistic lock for concurrent booking.
     */
    Optional<InterviewSlot> findByIdWithLock(Long id);
    
    List<InterviewSlot> findByInterviewerId(Long interviewerId);
    
    List<InterviewSlot> findByCandidateId(Long candidateId);
    
    List<InterviewSlot> findByStatus(SlotStatus status);
    
    List<InterviewSlot> findAvailableSlots(LocalDateTime from, LocalDateTime to);
    
    List<InterviewSlot> findByInterviewerIdAndDateRange(Long interviewerId, LocalDateTime from, LocalDateTime to);
    
    /**
     * Cursor-based pagination for available slots.
     */
    List<InterviewSlot> findAvailableSlotsWithCursor(Long cursor, int limit, LocalDateTime from, LocalDateTime to);
    
    /**
     * Check if slot exists and is available (for atomic operations).
     */
    boolean existsByIdAndStatus(Long id, SlotStatus status);
    
    /**
     * Atomic booking operation with optimistic locking.
     */
    int bookSlotAtomically(Long slotId, Long candidateId, int expectedVersion);
    
    void deleteById(Long id);
    
    void deleteByInterviewerIdAndDateRange(Long interviewerId, LocalDateTime from, LocalDateTime to);
    
    int countByInterviewerIdAndWeek(Long interviewerId, LocalDateTime weekStart, LocalDateTime weekEnd);
}
