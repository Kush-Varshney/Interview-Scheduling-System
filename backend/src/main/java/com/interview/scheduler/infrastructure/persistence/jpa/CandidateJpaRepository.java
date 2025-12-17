package com.interview.scheduler.infrastructure.persistence.jpa;

import com.interview.scheduler.infrastructure.persistence.entity.CandidateJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for CandidateJpaEntity.
 */
@Repository
public interface CandidateJpaRepository extends JpaRepository<CandidateJpaEntity, Long> {

    Optional<CandidateJpaEntity> findByEmail(String email);

    List<CandidateJpaEntity> findByPosition(String position);

    List<CandidateJpaEntity> findByHasBookedSlotFalse();

    boolean existsByEmail(String email);
}
