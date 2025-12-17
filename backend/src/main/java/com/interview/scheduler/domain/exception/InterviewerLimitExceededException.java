package com.interview.scheduler.domain.exception;

/**
 * Exception thrown when an interviewer exceeds their weekly interview limit.
 */
public class InterviewerLimitExceededException extends DomainException {
    
    public InterviewerLimitExceededException(Long interviewerId, int limit) {
        super("Interviewer with ID " + interviewerId + " has reached their weekly limit of " + limit + " interviews", 
              "INTERVIEWER_LIMIT_EXCEEDED");
    }
}
