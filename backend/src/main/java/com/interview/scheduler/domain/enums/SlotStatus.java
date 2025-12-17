package com.interview.scheduler.domain.enums;

/**
 * Enum representing the possible states of an interview slot.
 */
public enum SlotStatus {
    AVAILABLE("Available for booking"),
    BOOKED("Booked by candidate, pending confirmation"),
    CONFIRMED("Confirmed by interviewer"),
    COMPLETED("Interview completed"),
    CANCELLED("Slot cancelled");

    private final String description;

    SlotStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean canTransitionTo(SlotStatus newStatus) {
        return switch (this) {
            case AVAILABLE -> newStatus == BOOKED || newStatus == CANCELLED;
            case BOOKED -> newStatus == CONFIRMED || newStatus == CANCELLED || newStatus == AVAILABLE;
            case CONFIRMED -> newStatus == COMPLETED || newStatus == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
