package com.interview.scheduler.infrastructure.persistence.repository;

import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import com.interview.scheduler.infrastructure.persistence.jpa.InterviewerJpaRepository;
import com.interview.scheduler.infrastructure.persistence.mapper.InterviewerMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Implementation of InterviewerRepository using JPA.
 */
@Repository
public class InterviewerRepositoryImpl implements InterviewerRepository {

    private final InterviewerJpaRepository jpaRepository;
    private final InterviewerMapper mapper;

    public InterviewerRepositoryImpl(InterviewerJpaRepository jpaRepository, InterviewerMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Interviewer save(Interviewer interviewer) {
        var entity = mapper.toJpa(interviewer);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Interviewer> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Interviewer> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public List<Interviewer> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Interviewer> findAllActive() {
        return jpaRepository.findByActiveTrue().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Interviewer> findByDepartment(String department) {
        return jpaRepository.findByDepartment(department).stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public int countInterviewsThisWeek(Long interviewerId) {
        LocalDateTime now = LocalDateTime.now();
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        LocalDateTime weekStart = now.with(weekFields.dayOfWeek(), 1).toLocalDate().atStartOfDay();
        LocalDateTime weekEnd = weekStart.plusDays(7);
        return jpaRepository.countInterviewsInWeek(interviewerId, weekStart, weekEnd);
    }
}
