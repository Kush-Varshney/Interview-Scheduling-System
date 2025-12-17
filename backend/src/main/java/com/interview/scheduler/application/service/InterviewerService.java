package com.interview.scheduler.application.service;

import com.interview.scheduler.application.dto.InterviewerDTO;
import com.interview.scheduler.application.request.CreateInterviewerRequest;
import com.interview.scheduler.domain.entity.Interviewer;
import com.interview.scheduler.domain.exception.DomainException;
import com.interview.scheduler.domain.exception.EntityNotFoundException;
import com.interview.scheduler.domain.repository.InterviewerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application service for interviewer management.
 */
@Service
@Transactional
public class InterviewerService {

    private final InterviewerRepository interviewerRepository;

    public InterviewerService(InterviewerRepository interviewerRepository) {
        this.interviewerRepository = interviewerRepository;
    }

    public InterviewerDTO createInterviewer(CreateInterviewerRequest request) {
        if (interviewerRepository.existsByEmail(request.email())) {
            throw new DomainException("Interviewer with email " + request.email() + " already exists", "DUPLICATE_EMAIL");
        }

        Interviewer interviewer = Interviewer.builder()
            .name(request.name())
            .email(request.email())
            .department(request.department())
            .maxInterviewsPerWeek(request.maxInterviewsPerWeek() != null ? request.maxInterviewsPerWeek() : 10)
            .build();

        return InterviewerDTO.fromEntity(interviewerRepository.save(interviewer));
    }

    @Transactional(readOnly = true)
    public InterviewerDTO getInterviewer(Long id) {
        return interviewerRepository.findById(id)
            .map(InterviewerDTO::fromEntity)
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", id));
    }

    @Transactional(readOnly = true)
    public List<InterviewerDTO> getAllInterviewers() {
        return interviewerRepository.findAll().stream()
            .map(InterviewerDTO::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<InterviewerDTO> getActiveInterviewers() {
        return interviewerRepository.findAllActive().stream()
            .map(InterviewerDTO::fromEntity)
            .toList();
    }

    public InterviewerDTO updateMaxInterviews(Long id, int maxInterviews) {
        Interviewer interviewer = interviewerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", id));
        
        interviewer.updateMaxInterviews(maxInterviews);
        return InterviewerDTO.fromEntity(interviewerRepository.save(interviewer));
    }

    public InterviewerDTO deactivateInterviewer(Long id) {
        Interviewer interviewer = interviewerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", id));
        
        interviewer.deactivate();
        return InterviewerDTO.fromEntity(interviewerRepository.save(interviewer));
    }

    public InterviewerDTO activateInterviewer(Long id) {
        Interviewer interviewer = interviewerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Interviewer", id));
        
        interviewer.activate();
        return InterviewerDTO.fromEntity(interviewerRepository.save(interviewer));
    }

    public void deleteInterviewer(Long id) {
        if (interviewerRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Interviewer", id);
        }
        interviewerRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public int getInterviewCountThisWeek(Long interviewerId) {
        return interviewerRepository.countInterviewsThisWeek(interviewerId);
    }
}
