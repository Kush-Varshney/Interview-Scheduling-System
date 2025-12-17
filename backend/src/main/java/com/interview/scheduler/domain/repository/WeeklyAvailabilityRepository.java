package com.interview.scheduler.domain.repository;

import com.interview.scheduler.domain.entity.WeeklyAvailability;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for WeeklyAvailability entity.
 */
public interface WeeklyAvailabilityRepository {
    
    WeeklyAvailability save(WeeklyAvailability availability);
    
    List<WeeklyAvailability> saveAll(List<WeeklyAvailability> availabilities);
    
    Optional<WeeklyAvailability> findById(Long id);
    
    List<WeeklyAvailability> findByInterviewerId(Long interviewerId);
    
    List<WeeklyAvailability> findActiveByInterviewerId(Long interviewerId);
    
    Optional<WeeklyAvailability> findByInterviewerIdAndDayOfWeek(Long interviewerId, DayOfWeek dayOfWeek);
    
    void deleteById(Long id);
    
    void deleteByInterviewerId(Long interviewerId);
}
