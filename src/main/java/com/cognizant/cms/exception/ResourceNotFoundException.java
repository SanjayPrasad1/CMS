package com.cognizant.cms.exception;

/**
 * Thrown by the Service layer whenever a lookup (by id/name) fails.
 * Kept unchecked (extends RuntimeException) so Service method signatures stay clean;
 * the GlobalExceptionHandler converts it into a proper HTTP 404 response.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
