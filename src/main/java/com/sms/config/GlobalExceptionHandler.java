package com.sms.config;

import com.sms.service.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Centralized Spring MVC exception handler so database errors, missing records,
 * invalid request parameters, and forbidden accesses render clean user-friendly pages
 * without exposing stack traces.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(ForbiddenException.class)
    public String handleForbidden(ForbiddenException ex, Model model) {
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/403";
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({ResourceNotFoundException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public String handleNotFound(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Record Not Found");
        String message = (ex instanceof ResourceNotFoundException)
                ? ex.getMessage()
                : "The requested resource identifier was missing or invalid.";
        model.addAttribute("errorMessage", message);
        return "error/404";
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(DataAccessException.class)
    public String handleDatabaseError(DataAccessException ex, Model model) {
        LOGGER.error("Database access error in Spring MVC controller", ex);
        model.addAttribute("errorTitle", "Database Unavailable");
        model.addAttribute("errorMessage",
                "We could not complete your request because of a database error. "
                        + "Please check that MySQL 8 is running and try again.");
        return "error/500";
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public String handleUnexpectedError(Exception ex, Model model) {
        LOGGER.error("Unexpected error in Spring MVC controller", ex);
        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage",
                "An unexpected error occurred while processing your request. Please try again.");
        return "error/500";
    }

    /**
     * Runtime exception thrown by controller defense-in-depth authorization checks.
     */
    public static class ForbiddenException extends RuntimeException {
        public ForbiddenException(String message) {
            super(message);
        }
    }
}
