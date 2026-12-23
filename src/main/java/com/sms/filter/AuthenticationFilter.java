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
import java.io.IOException;

/**
 * Authentication and role-based authorization filter protecting all Spring MVC routes
 * under /app/*. Ensures unauthenticated visitors are redirected to /login and prevents
 * students from accessing administrator URLs (and vice versa).
 */
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // No initialization required
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        Integer userId = SessionUtils.getAuthenticatedUserId(request);
        String role = SessionUtils.getAuthenticatedRole(request);
        String contextPath = request.getContextPath();

        if (userId == null || role == null) {
            response.sendRedirect(contextPath + "/login?auth=required");
            return;
        }

        String pathInfo = extractAppSubPath(request);

        if (pathInfo.isEmpty() || "/".equals(pathInfo)) {
            if (SessionConstants.ROLE_ADMIN.equals(role)) {
                response.sendRedirect(contextPath + "/app/admin/dashboard");
            } else if (SessionConstants.ROLE_STUDENT.equals(role)) {
                response.sendRedirect(contextPath + "/app/student/dashboard");
            } else {
                response.sendRedirect(contextPath + "/login?auth=required");
            }
            return;
        }

        if (pathInfo.startsWith("/admin") && !SessionConstants.ROLE_ADMIN.equals(role)) {
            forwardForbidden(request, response, "Administrator access is required to view this page.");
            return;
        }

        if (pathInfo.startsWith("/student") && !SessionConstants.ROLE_STUDENT.equals(role)) {
            forwardForbidden(request, response, "This section is reserved for authenticated students.");
            return;
        }

        chain.doFilter(request, response);
    }

    private String extractAppSubPath(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo != null) {
            return pathInfo;
        }
        String uri = request.getRequestURI();
        String prefix = request.getContextPath() + "/app";
        if (uri.startsWith(prefix)) {
            return uri.substring(prefix.length());
        }
        return "";
    }

    private void forwardForbidden(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("errorTitle", "Access Denied");
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
    }

    @Override
    public void destroy() {
        // No cleanup required
    }
}
