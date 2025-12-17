package com.interview.scheduler.infrastructure.persistence.repository;

import com.interview.scheduler.domain.entity.Candidate;
import com.interview.scheduler.domain.repository.CandidateRepository;
import com.interview.scheduler.infrastructure.persistence.jpa.CandidateJpaRepository;
import com.interview.scheduler.infrastructure.persistence.mapper.CandidateMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of CandidateRepository using JPA.
 */
@Repository
public class CandidateRepositoryImpl implements CandidateRepository {

    private final CandidateJpaRepository jpaRepository;
    private final CandidateMapper mapper;

    public CandidateRepositoryImpl(CandidateJpaRepository jpaRepository, CandidateMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Candidate save(Candidate candidate) {
        var entity = mapper.toJpa(candidate);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Candidate> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Candidate> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public List<Candidate> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Candidate> findByPosition(String position) {
        return jpaRepository.findByPosition(position).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Candidate> findWithoutBookedSlot() {
        return jpaRepository.findByHasBookedSlotFalse().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }
}
