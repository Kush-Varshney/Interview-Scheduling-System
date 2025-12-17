package com.interview.scheduler.domain.exception;

/**
 * Exception thrown when a slot is not available for booking.
 */
public class SlotNotAvailableException extends DomainException {
    
    public SlotNotAvailableException(Long slotId) {
        super("Slot with ID " + slotId + " is not available for booking", "SLOT_NOT_AVAILABLE");
    }
    
    public SlotNotAvailableException(String message) {
        super(message, "SLOT_NOT_AVAILABLE");
    }
}
