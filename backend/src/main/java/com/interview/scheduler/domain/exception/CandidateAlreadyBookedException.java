package com.interview.scheduler.domain.exception;

/**
 * Exception thrown when a candidate tries to book multiple slots.
 */
public class CandidateAlreadyBookedException extends DomainException {
    
    public CandidateAlreadyBookedException(Long candidateId) {
        super("Candidate with ID " + candidateId + " has already booked a slot", "CANDIDATE_ALREADY_BOOKED");
    }
}
