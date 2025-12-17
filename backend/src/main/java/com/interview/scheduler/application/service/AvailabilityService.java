package com.interview.scheduler.application.service;

import com.interview.scheduler.application.dto.WeeklyAvailabilityDTO;
import com.interview.scheduler.application.request.SetAvailabilityRequest;
import com.interview.scheduler.domain.entity.WeeklyAvailability;
import com.interview.scheduler.domain.exception.EntityNotFoundException;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import com.interview.scheduler.domain.repository.WeeklyAvailabilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application service for managing interviewer availability.
 */
@Service
@Transactional
public class AvailabilityService {

    private final WeeklyAvailabilityRepository availabilityRepository;
    private final InterviewerRepository interviewerRepository;

    public AvailabilityService(
            WeeklyAvailabilityRepository availabilityRepository,
            InterviewerRepository interviewerRepository) {
        this.availabilityRepository = availabilityRepository;
        this.interviewerRepository = interviewerRepository;
    }

    public WeeklyAvailabilityDTO setAvailability(Long interviewerId, SetAvailabilityRequest request) {
        // Verify interviewer exists
        interviewerRepository.findById(interviewerId)
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", interviewerId));

        // Check if availability already exists for this day
        var existingAvailability = availabilityRepository
            .findByInterviewerIdAndDayOfWeek(interviewerId, request.dayOfWeek());

        WeeklyAvailability availability;
        if (existingAvailability.isPresent()) {
            // Update existing
            availability = existingAvailability.get();
            // Since entity is immutable, create new one with same ID
            availability = WeeklyAvailability.builder()
                .id(availability.getId())
                .interviewerId(interviewerId)
                .dayOfWeek(request.dayOfWeek())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .slotDurationMinutes(request.slotDurationMinutes() != null ? request.slotDurationMinutes() : 60)
                .active(true)
                .createdAt(availability.getCreatedAt())
                .build();
        } else {
            // Create new
            availability = WeeklyAvailability.builder()
                .interviewerId(interviewerId)
                .dayOfWeek(request.dayOfWeek())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .slotDurationMinutes(request.slotDurationMinutes() != null ? request.slotDurationMinutes() : 60)
                .build();
        }

        return WeeklyAvailabilityDTO.fromEntity(availabilityRepository.save(availability));
    }

    @Transactional(readOnly = true)
    public List<WeeklyAvailabilityDTO> getAvailability(Long interviewerId) {
        return availabilityRepository.findByInterviewerId(interviewerId).stream()
            .map(WeeklyAvailabilityDTO::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<WeeklyAvailabilityDTO> getActiveAvailability(Long interviewerId) {
        return availabilityRepository.findActiveByInterviewerId(interviewerId).stream()
            .map(WeeklyAvailabilityDTO::fromEntity)
            .toList();
    }

    public void deleteAvailability(Long availabilityId) {
        availabilityRepository.findById(availabilityId)
            .orElseThrow(() -> new EntityNotFoundException("Availability", availabilityId));
        availabilityRepository.deleteById(availabilityId);
    }

    public WeeklyAvailabilityDTO deactivateAvailability(Long availabilityId) {
        WeeklyAvailability availability = availabilityRepository.findById(availabilityId)
            .orElseThrow(() -> new EntityNotFoundException("Availability", availabilityId));
        
        availability.deactivate();
        return WeeklyAvailabilityDTO.fromEntity(availabilityRepository.save(availability));
    }
}
