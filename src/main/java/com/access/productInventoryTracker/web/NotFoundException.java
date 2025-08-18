package com.access.productInventoryTracker.web;

/**
 * Exception thrown when a requested resource cannot be found.
 * <p>
 * Controllers and services should throw this when an entity is not present
 * in the database (e.g., missing product id).
 */
public class NotFoundException extends RuntimeException {

    /**
     * Create a new NotFoundException with a human-readable message.
     *
     * @param message detail explaining what was not found
     */
    public NotFoundException(final String message) {
        super(message);
    }
}
