package com.sms.servlet;

import com.sms.util.SessionUtils;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Entry-point Java Servlet mapped to /home (and default welcome file).
 * Redirects authenticated users to their role dashboard and guests to /login.
 */
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String contextPath = request.getContextPath();
        if (SessionUtils.isAdmin(request)) {
            response.sendRedirect(contextPath + "/app/admin/dashboard");
        } else if (SessionUtils.isStudent(request)) {
            response.sendRedirect(contextPath + "/app/student/dashboard");
        } else {
            response.sendRedirect(contextPath + "/login");
        }
    }
}
