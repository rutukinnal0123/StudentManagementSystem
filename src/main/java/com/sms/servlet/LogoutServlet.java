package com.sms.servlet;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Java Servlet handling session logout (/logout).
 * State-changing logout strictly uses POST with CSRF token validation via CsrfFilter.
 */
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Explicitly expire JSESSIONID cookie in the browser
        String contextPath = request.getContextPath();
        Cookie cookie = new Cookie("JSESSIONID", "");
        cookie.setPath(contextPath.isEmpty() ? "/" : contextPath);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        response.sendRedirect(contextPath + "/login?logout=true");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Ignore GET logout attempts to protect against logout-CSRF via image/link tags
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
