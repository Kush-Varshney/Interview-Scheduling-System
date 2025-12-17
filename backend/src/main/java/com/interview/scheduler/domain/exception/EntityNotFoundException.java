package com.interview.scheduler.domain.exception;

/**
 * Exception thrown when an entity is not found.
 */
public class EntityNotFoundException extends DomainException {
    
    public EntityNotFoundException(String entityName, Long id) {
        super(entityName + " with ID " + id + " not found", "ENTITY_NOT_FOUND");
    }
    
    public EntityNotFoundException(String entityName, String identifier) {
        super(entityName + " with identifier '" + identifier + "' not found", "ENTITY_NOT_FOUND");
    }
}
