package com.sms.service;

/**
 * Thrown when attempting to create or update a student record with a duplicate
 * username or email address.
 */
public class DuplicateResourceException extends RuntimeException {

    private final String field;

    public DuplicateResourceException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
