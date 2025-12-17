package com.interview.scheduler.infrastructure.persistence.jpa;

import com.interview.scheduler.infrastructure.persistence.entity.InterviewerJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for InterviewerJpaEntity.
 */
@Repository
public interface InterviewerJpaRepository extends JpaRepository<InterviewerJpaEntity, Long> {

    Optional<InterviewerJpaEntity> findByEmail(String email);

    List<InterviewerJpaEntity> findByActiveTrue();

    List<InterviewerJpaEntity> findByDepartment(String department);

    boolean existsByEmail(String email);

    @Query("""
        SELECT COUNT(s) FROM InterviewSlotJpaEntity s
        WHERE s.interviewerId = :interviewerId
        AND s.status IN ('BOOKED', 'CONFIRMED')
        AND s.startTime >= :weekStart
        AND s.startTime < :weekEnd
        """)
    int countInterviewsInWeek(
        @Param("interviewerId") Long interviewerId,
        @Param("weekStart") LocalDateTime weekStart,
        @Param("weekEnd") LocalDateTime weekEnd
    );
}
