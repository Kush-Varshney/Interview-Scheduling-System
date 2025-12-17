package com.interview.scheduler.infrastructure.persistence.repository;

import com.interview.scheduler.domain.entity.WeeklyAvailability;
import com.interview.scheduler.domain.repository.WeeklyAvailabilityRepository;
import com.interview.scheduler.infrastructure.persistence.jpa.WeeklyAvailabilityJpaRepository;
import com.interview.scheduler.infrastructure.persistence.mapper.WeeklyAvailabilityMapper;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of WeeklyAvailabilityRepository using JPA.
 */
@Repository
public class WeeklyAvailabilityRepositoryImpl implements WeeklyAvailabilityRepository {

    private final WeeklyAvailabilityJpaRepository jpaRepository;
    private final WeeklyAvailabilityMapper mapper;

    public WeeklyAvailabilityRepositoryImpl(WeeklyAvailabilityJpaRepository jpaRepository, WeeklyAvailabilityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public WeeklyAvailability save(WeeklyAvailability availability) {
        var entity = mapper.toJpa(availability);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<WeeklyAvailability> saveAll(List<WeeklyAvailability> availabilities) {
        var entities = availabilities.stream().map(mapper::toJpa).toList();
        return jpaRepository.saveAll(entities).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<WeeklyAvailability> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<WeeklyAvailability> findByInterviewerId(Long interviewerId) {
        return jpaRepository.findByInterviewerId(interviewerId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<WeeklyAvailability> findActiveByInterviewerId(Long interviewerId) {
        return jpaRepository.findByInterviewerIdAndActiveTrue(interviewerId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<WeeklyAvailability> findByInterviewerIdAndDayOfWeek(Long interviewerId, DayOfWeek dayOfWeek) {
        return jpaRepository.findByInterviewerIdAndDayOfWeek(interviewerId, dayOfWeek).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteByInterviewerId(Long interviewerId) {
        jpaRepository.deleteByInterviewerId(interviewerId);
    }
}
