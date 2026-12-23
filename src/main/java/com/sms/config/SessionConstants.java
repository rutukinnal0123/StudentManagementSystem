package com.sms.config;

/**
 * Central constants for HttpSession attributes, role names, CSRF tokens,
 * and flash notification keys used consistently across Filters, Servlets,
 * Spring MVC Controllers, and JSP views.
 */
public final class SessionConstants {

    public static final String USER_ID = "userId";
    public static final String USERNAME = "username";
    public static final String DISPLAY_NAME = "displayName";
    public static final String ROLE = "role";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STUDENT = "STUDENT";

    public static final String CSRF_TOKEN = "csrfToken";
    public static final String CSRF_PARAM = "_csrf";
    public static final String CSRF_HEADER = "X-CSRF-Token";

    public static final String FLASH_SUCCESS = "flashSuccess";
    public static final String FLASH_ERROR = "flashError";

    /** Session timeout in seconds (30 minutes). Matches web.xml session-timeout. */
    public static final int SESSION_TIMEOUT_SECONDS = 30 * 60;

    private SessionConstants() {
        // Utility constants class
    }
}
