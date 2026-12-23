package com.sms.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thrown by the service layer when one or more input validation rules fail.
 * Carries a field-name-to-error-message map so Servlets and Controllers can render
 * helpful inline validation feedback.
 */
public class ValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super("Validation failed for " + fieldErrors.size() + " field(s).");
        this.fieldErrors = Collections.unmodifiableMap(new LinkedHashMap<>(fieldErrors));
    }

    public ValidationException(String field, String message) {
        this(Collections.singletonMap(field, message));
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
