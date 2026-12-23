package com.sms.util;

import com.sms.config.SessionConstants;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Helper methods for safe HttpSession management, CSRF token generation,
 * and session fixation prevention.
 */
public final class SessionUtils {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int CSRF_TOKEN_BYTES = 32;

    private SessionUtils() {
    }

    /**
     * Generates a cryptographically strong Base64URL CSRF token (256 bits of entropy).
     */
    public static String generateCsrfToken() {
        byte[] bytes = new byte[CSRF_TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Returns the session's current CSRF token, creating one if absent.
     */
    public static String getOrCreateCsrfToken(HttpSession session) {
        Object existing = session.getAttribute(SessionConstants.CSRF_TOKEN);
        if (existing instanceof String token && !token.isEmpty()) {
            return token;
        }
        String newToken = generateCsrfToken();
        session.setAttribute(SessionConstants.CSRF_TOKEN, newToken);
        return newToken;
    }

    /**
     * Invalidates any pre-existing session and creates a brand-new HttpSession after login
     * to prevent session fixation attacks. Populates user attributes and rotates the CSRF token.
     */
    public static HttpSession createAuthenticatedSession(HttpServletRequest request,
                                                         int userId,
                                                         String username,
                                                         String displayName,
                                                         String role) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = request.getSession(true);
        newSession.setMaxInactiveInterval(SessionConstants.SESSION_TIMEOUT_SECONDS);
        newSession.setAttribute(SessionConstants.USER_ID, userId);
        newSession.setAttribute(SessionConstants.USERNAME, username);
        newSession.setAttribute(SessionConstants.DISPLAY_NAME, displayName);
        newSession.setAttribute(SessionConstants.ROLE, role);
        newSession.setAttribute(SessionConstants.CSRF_TOKEN, generateCsrfToken());
        return newSession;
    }

    public static Integer getAuthenticatedUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object id = session.getAttribute(SessionConstants.USER_ID);
        return (id instanceof Integer userId) ? userId : null;
    }

    public static String getAuthenticatedRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object role = session.getAttribute(SessionConstants.ROLE);
        return (role instanceof String roleStr) ? roleStr : null;
    }

    public static boolean isAdmin(HttpServletRequest request) {
        return SessionConstants.ROLE_ADMIN.equals(getAuthenticatedRole(request))
                && getAuthenticatedUserId(request) != null;
    }

    public static boolean isStudent(HttpServletRequest request) {
        return SessionConstants.ROLE_STUDENT.equals(getAuthenticatedRole(request))
                && getAuthenticatedUserId(request) != null;
    }

    /**
     * Moves a one-time flash attribute from HttpSession to the current request scope.
     */
    public static void moveFlashAttributesToRequest(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        moveAttribute(session, request, SessionConstants.FLASH_SUCCESS);
        moveAttribute(session, request, SessionConstants.FLASH_ERROR);
    }

    private static void moveAttribute(HttpSession session, HttpServletRequest request, String key) {
        Object value = session.getAttribute(key);
        if (value != null) {
            request.setAttribute(key, value);
            session.removeAttribute(key);
        }
    }
}
