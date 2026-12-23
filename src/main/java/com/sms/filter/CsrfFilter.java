package com.sms.filter;

import com.sms.config.SessionConstants;
import com.sms.util.SessionUtils;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

/**
 * Synchronizer-token CSRF protection filter.
 * Exposes the session CSRF token as request attribute `csrfToken` for JSP forms and
 * validates `_csrf` (or `X-CSRF-Token` header) on all state-changing HTTP methods
 * using constant-time byte comparison.
 */
public class CsrfFilter implements Filter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    public void init(FilterConfig filterConfig) {
        // No initialization required
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String method = request.getMethod() == null ? "GET" : request.getMethod().toUpperCase();
        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (SAFE_METHODS.contains(method)) {
            boolean isPublicFormPage = "/login".equals(path) || "/register".equals(path);
            HttpSession session = isPublicFormPage ? request.getSession(true) : request.getSession(false);
            if (session != null) {
                String token = SessionUtils.getOrCreateCsrfToken(session);
                request.setAttribute(SessionConstants.CSRF_TOKEN, token);
            }
            chain.doFilter(request, response);
            return;
        }

        // State-changing request: require an existing session and matching CSRF token
        HttpSession session = request.getSession(false);
        String expectedToken = (session == null)
                ? null
                : (String) session.getAttribute(SessionConstants.CSRF_TOKEN);

        String submittedToken = request.getParameter(SessionConstants.CSRF_PARAM);
        if (submittedToken == null || submittedToken.isEmpty()) {
            submittedToken = request.getHeader(SessionConstants.CSRF_HEADER);
        }

        if (expectedToken == null || expectedToken.isEmpty()
                || submittedToken == null || submittedToken.isEmpty()
                || !constantTimeEquals(expectedToken, submittedToken)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorTitle", "Invalid Security Token");
            request.setAttribute("errorMessage",
                    "Your request could not be verified because the security (CSRF) token was missing or expired. "
                            + "Please return to the previous page, refresh it, and try again.");
            request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
            return;
        }

        request.setAttribute(SessionConstants.CSRF_TOKEN, expectedToken);
        chain.doFilter(request, response);
    }

    private boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Override
    public void destroy() {
        // No cleanup required
    }
}
