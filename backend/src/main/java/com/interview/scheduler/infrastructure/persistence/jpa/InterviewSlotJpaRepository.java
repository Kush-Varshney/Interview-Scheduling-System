package com.interview.scheduler.infrastructure.persistence.jpa;

import com.interview.scheduler.domain.enums.SlotStatus;
import com.interview.scheduler.infrastructure.persistence.entity.InterviewSlotJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for InterviewSlotJpaEntity.
 * Includes methods for concurrency-safe operations.
 */
@Repository
public interface InterviewSlotJpaRepository extends JpaRepository<InterviewSlotJpaEntity, Long> {

    /**
     * Find slot with pessimistic write lock for booking.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM InterviewSlotJpaEntity s WHERE s.id = :id")
    Optional<InterviewSlotJpaEntity> findByIdWithLock(@Param("id") Long id);

    List<InterviewSlotJpaEntity> findByInterviewerId(Long interviewerId);

    List<InterviewSlotJpaEntity> findByCandidateId(Long candidateId);

    List<InterviewSlotJpaEntity> findByStatus(SlotStatus status);

    @Query("""
        SELECT s FROM InterviewSlotJpaEntity s
        WHERE s.status = 'AVAILABLE'
        AND s.startTime >= :from
        AND s.startTime <= :to
        ORDER BY s.startTime ASC
        """)
    List<InterviewSlotJpaEntity> findAvailableSlots(
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );

    @Query("""
        SELECT s FROM InterviewSlotJpaEntity s
        WHERE s.interviewerId = :interviewerId
        AND s.startTime >= :from
        AND s.startTime <= :to
        ORDER BY s.startTime ASC
        """)
    List<InterviewSlotJpaEntity> findByInterviewerIdAndDateRange(
        @Param("interviewerId") Long interviewerId,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );

    /**
     * Cursor-based pagination for available slots.
     */
    @Query("""
        SELECT s FROM InterviewSlotJpaEntity s
        WHERE s.status = 'AVAILABLE'
        AND s.startTime >= :from
        AND s.startTime <= :to
        AND (:cursor IS NULL OR s.id > :cursor)
        ORDER BY s.id ASC
        LIMIT :limit
        """)
    List<InterviewSlotJpaEntity> findAvailableSlotsWithCursor(
        @Param("cursor") Long cursor,
        @Param("limit") int limit,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );

    boolean existsByIdAndStatus(Long id, SlotStatus status);

    /**
     * Atomic booking with optimistic locking.
     * Returns number of rows updated (0 if version mismatch or status changed).
     */
    @Modifying
    @Query("""
        UPDATE InterviewSlotJpaEntity s
        SET s.candidateId = :candidateId,
            s.status = 'BOOKED',
            s.version = s.version + 1,
            s.updatedAt = CURRENT_TIMESTAMP
        WHERE s.id = :slotId
        AND s.status = 'AVAILABLE'
        AND s.version = :expectedVersion
        AND s.candidateId IS NULL
        """)
    int bookSlotAtomically(
        @Param("slotId") Long slotId,
        @Param("candidateId") Long candidateId,
        @Param("expectedVersion") int expectedVersion
    );

    @Modifying
    @Query("""
        DELETE FROM InterviewSlotJpaEntity s
        WHERE s.interviewerId = :interviewerId
        AND s.startTime >= :from
        AND s.startTime <= :to
        AND s.status = 'AVAILABLE'
        """)
    void deleteByInterviewerIdAndDateRange(
        @Param("interviewerId") Long interviewerId,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to
    );

    @Query("""
        SELECT COUNT(s) FROM InterviewSlotJpaEntity s
        WHERE s.interviewerId = :interviewerId
        AND s.status IN ('BOOKED', 'CONFIRMED')
        AND s.startTime >= :weekStart
        AND s.startTime < :weekEnd
        """)
    int countByInterviewerIdAndWeek(
        @Param("interviewerId") Long interviewerId,
        @Param("weekStart") LocalDateTime weekStart,
        @Param("weekEnd") LocalDateTime weekEnd
    );
}
