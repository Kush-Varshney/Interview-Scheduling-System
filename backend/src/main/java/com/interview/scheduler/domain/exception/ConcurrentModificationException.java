package com.interview.scheduler.domain.exception;

/**
 * Exception thrown when a concurrent modification is detected.
 */
public class ConcurrentModificationException extends DomainException {
    
    public ConcurrentModificationException(String message) {
        super(message, "CONCURRENT_MODIFICATION");
    }
    
    public ConcurrentModificationException(Long slotId) {
        super("Slot with ID " + slotId + " was modified by another request", "CONCURRENT_MODIFICATION");
    }
}
