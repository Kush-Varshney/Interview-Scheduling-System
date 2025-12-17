package com.interview.scheduler.infrastructure.persistence.repository;

import com.interview.scheduler.domain.entity.InterviewSlot;
import com.interview.scheduler.domain.enums.SlotStatus;
import com.interview.scheduler.domain.repository.InterviewSlotRepository;
import com.interview.scheduler.infrastructure.persistence.jpa.InterviewSlotJpaRepository;
import com.interview.scheduler.infrastructure.persistence.mapper.InterviewSlotMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of InterviewSlotRepository using JPA.
 */
@Repository
public class InterviewSlotRepositoryImpl implements InterviewSlotRepository {

    private final InterviewSlotJpaRepository jpaRepository;
    private final InterviewSlotMapper mapper;

    public InterviewSlotRepositoryImpl(InterviewSlotJpaRepository jpaRepository, InterviewSlotMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public InterviewSlot save(InterviewSlot slot) {
        var entity = mapper.toJpa(slot);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<InterviewSlot> saveAll(List<InterviewSlot> slots) {
        var entities = slots.stream().map(mapper::toJpa).toList();
        return jpaRepository.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<InterviewSlot> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<InterviewSlot> findByIdWithLock(Long id) {
        return jpaRepository.findByIdWithLock(id).map(mapper::toDomain);
    }

    @Override
    public List<InterviewSlot> findByInterviewerId(Long interviewerId) {
        return jpaRepository.findByInterviewerId(interviewerId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<InterviewSlot> findByCandidateId(Long candidateId) {
        return jpaRepository.findByCandidateId(candidateId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<InterviewSlot> findByStatus(SlotStatus status) {
        return jpaRepository.findByStatus(status).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<InterviewSlot> findAvailableSlots(LocalDateTime from, LocalDateTime to) {
        return jpaRepository.findAvailableSlots(from, to).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<InterviewSlot> findByInterviewerIdAndDateRange(Long interviewerId, LocalDateTime from, LocalDateTime to) {
        return jpaRepository.findByInterviewerIdAndDateRange(interviewerId, from, to).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<InterviewSlot> findAvailableSlotsWithCursor(Long cursor, int limit, LocalDateTime from, LocalDateTime to) {
        return jpaRepository.findAvailableSlotsWithCursor(cursor, limit, from, to).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByIdAndStatus(Long id, SlotStatus status) {
        return jpaRepository.existsByIdAndStatus(id, status);
    }

    @Override
    public int bookSlotAtomically(Long slotId, Long candidateId, int expectedVersion) {
        return jpaRepository.bookSlotAtomically(slotId, candidateId, expectedVersion);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteByInterviewerIdAndDateRange(Long interviewerId, LocalDateTime from, LocalDateTime to) {
        jpaRepository.deleteByInterviewerIdAndDateRange(interviewerId, from, to);
    }

    @Override
    public int countByInterviewerIdAndWeek(Long interviewerId, LocalDateTime weekStart, LocalDateTime weekEnd) {
        return jpaRepository.countByInterviewerIdAndWeek(interviewerId, weekStart, weekEnd);
    }
}
