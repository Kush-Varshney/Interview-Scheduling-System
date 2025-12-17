package com.interview.scheduler.domain.repository;

import com.interview.scheduler.domain.entity.Candidate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Candidate entity.
 */
public interface CandidateRepository {
    
    Candidate save(Candidate candidate);
    
    Optional<Candidate> findById(Long id);
    
    Optional<Candidate> findByEmail(String email);
    
    List<Candidate> findAll();
    
    List<Candidate> findByPosition(String position);
    
    List<Candidate> findWithoutBookedSlot();
    
    void deleteById(Long id);
    
    boolean existsByEmail(String email);
}
