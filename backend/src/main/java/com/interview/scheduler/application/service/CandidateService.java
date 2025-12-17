package com.interview.scheduler.application.service;

import com.interview.scheduler.application.dto.CandidateDTO;
import com.interview.scheduler.application.request.CreateCandidateRequest;
import com.interview.scheduler.domain.entity.Candidate;
import com.interview.scheduler.domain.exception.DomainException;
import com.interview.scheduler.domain.exception.EntityNotFoundException;
import com.interview.scheduler.domain.repository.CandidateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application service for candidate management.
 */
@Service
@Transactional
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    public CandidateDTO createCandidate(CreateCandidateRequest request) {
        if (candidateRepository.existsByEmail(request.email())) {
            throw new DomainException("Candidate with email " + request.email() + " already exists", "DUPLICATE_EMAIL");
        }

        Candidate candidate = Candidate.builder()
            .name(request.name())
            .email(request.email())
            .phone(request.phone())
            .resumeUrl(request.resumeUrl())
            .position(request.position())
            .build();

        return CandidateDTO.fromEntity(candidateRepository.save(candidate));
    }

    @Transactional(readOnly = true)
    public CandidateDTO getCandidate(Long id) {
        return candidateRepository.findById(id)
            .map(CandidateDTO::fromEntity)
            .orElseThrow(() -> new EntityNotFoundException("Candidate", id));
    }

    @Transactional(readOnly = true)
    public CandidateDTO getCandidateByEmail(String email) {
        return candidateRepository.findByEmail(email)
            .map(CandidateDTO::fromEntity)
            .orElseThrow(() -> new EntityNotFoundException("Candidate", email));
    }

    @Transactional(readOnly = true)
    public List<CandidateDTO> getAllCandidates() {
        return candidateRepository.findAll().stream()
            .map(CandidateDTO::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CandidateDTO> getCandidatesWithoutBooking() {
        return candidateRepository.findWithoutBookedSlot().stream()
            .map(CandidateDTO::fromEntity)
            .toList();
    }

    public void deleteCandidate(Long id) {
        if (candidateRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Candidate", id);
        }
        candidateRepository.deleteById(id);
    }
}
