package com.interview.scheduler.infrastructure.persistence.jpa;

import com.interview.scheduler.infrastructure.persistence.entity.WeeklyAvailabilityJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for WeeklyAvailabilityJpaEntity.
 */
@Repository
public interface WeeklyAvailabilityJpaRepository extends JpaRepository<WeeklyAvailabilityJpaEntity, Long> {

    List<WeeklyAvailabilityJpaEntity> findByInterviewerId(Long interviewerId);

    List<WeeklyAvailabilityJpaEntity> findByInterviewerIdAndActiveTrue(Long interviewerId);

    Optional<WeeklyAvailabilityJpaEntity> findByInterviewerIdAndDayOfWeek(Long interviewerId, DayOfWeek dayOfWeek);

    void deleteByInterviewerId(Long interviewerId);
}
