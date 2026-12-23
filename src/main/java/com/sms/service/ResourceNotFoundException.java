package com.sms.service;

/**
 * Thrown when a requested student record cannot be found in MySQL.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
