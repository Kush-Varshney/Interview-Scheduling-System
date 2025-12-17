package com.interview.scheduler.domain.repository;

import com.interview.scheduler.domain.entity.Interviewer;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Interviewer entity.
 * Defines the contract for data access operations.
 */
public interface InterviewerRepository {
    
    Interviewer save(Interviewer interviewer);
    
    Optional<Interviewer> findById(Long id);
    
    Optional<Interviewer> findByEmail(String email);
    
    List<Interviewer> findAll();
    
    List<Interviewer> findAllActive();
    
    List<Interviewer> findByDepartment(String department);
    
    void deleteById(Long id);
    
    boolean existsByEmail(String email);
    
    int countInterviewsThisWeek(Long interviewerId);
}
