package com.sms.servlet;

import com.sms.config.SessionConstants;
import com.sms.model.Admin;
import com.sms.model.Student;
import com.sms.service.AdminService;
import com.sms.service.StudentService;
import com.sms.util.SessionUtils;
import com.sms.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/**
 * Java Servlet handling Admin and Student login requests (/login).
 * Retrieves Spring Core beans (adminService, studentService) from the root
 * WebApplicationContext initialized by ContextLoaderListener.
 */
public class LoginServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginServlet.class);
    private static final String LOGIN_VIEW = "/WEB-INF/views/login.jsp";
    private static final String INVALID_LOGIN_MESSAGE = "Invalid username or password. Please try again.";

    private AdminService adminService;
    private StudentService studentService;

    public LoginServlet() {
    }

    /**
     * Constructor used in automated unit tests to supply mock or test services directly.
     */
    public LoginServlet(AdminService adminService, StudentService studentService) {
        this.adminService = adminService;
        this.studentService = studentService;
    }

    @Override
    public void init() throws ServletException {
        if (this.adminService == null || this.studentService == null) {
            WebApplicationContext ctx = WebApplicationContextUtils
                    .getRequiredWebApplicationContext(getServletContext());
            this.adminService = ctx.getBean("adminService", AdminService.class);
            this.studentService = ctx.getBean("studentService", StudentService.class);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String contextPath = request.getContextPath();
        if (SessionUtils.isAdmin(request)) {
            response.sendRedirect(contextPath + "/app/admin/dashboard");
            return;
        }
        if (SessionUtils.isStudent(request)) {
            response.sendRedirect(contextPath + "/app/student/dashboard");
            return;
        }

        SessionUtils.moveFlashAttributesToRequest(request);

        String requestedType = ValidationUtil.trim(request.getParameter("type"));
        String loginType = "admin".equalsIgnoreCase(requestedType) ? "admin" : "student";
        request.setAttribute("loginType", loginType);

        if ("true".equals(request.getParameter("logout"))) {
            request.setAttribute("infoMessage", "You have been logged out safely.");
        } else if ("required".equals(request.getParameter("auth"))) {
            request.setAttribute("warningMessage", "Please sign in to access that page.");
        } else if ("true".equals(request.getParameter("registered"))
                && request.getAttribute(SessionConstants.FLASH_SUCCESS) == null) {
            request.setAttribute("infoMessage", "Registration completed successfully. You may now log in.");
        }

        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String rawType = ValidationUtil.trim(request.getParameter("loginType"));
        String loginType = "admin".equalsIgnoreCase(rawType) ? "admin" : "student";
        String username = ValidationUtil.trim(request.getParameter("username"));
        String password = request.getParameter("password");

        request.setAttribute("loginType", loginType);
        request.setAttribute("submittedUsername", username);

        if (username.isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("errorMessage", "Please enter both username and password.");
            request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
            return;
        }

        String contextPath = request.getContextPath();
        try {
            if ("admin".equals(loginType)) {
                Optional<Admin> adminOpt = adminService.authenticate(username, password);
                if (adminOpt.isPresent()) {
                    Admin admin = adminOpt.get();
                    // Regenerate session after successful authentication (prevents session fixation)
                    SessionUtils.createAuthenticatedSession(
                            request,
                            admin.getAdminId(),
                            admin.getUsername(),
                            admin.getUsername(),
                            SessionConstants.ROLE_ADMIN
                    );
                    response.sendRedirect(contextPath + "/app/admin/dashboard");
                    return;
                }
            } else {
                Optional<Student> studentOpt = studentService.authenticate(username, password);
                if (studentOpt.isPresent()) {
                    Student student = studentOpt.get();
                    // Regenerate session after successful authentication (prevents session fixation)
                    SessionUtils.createAuthenticatedSession(
                            request,
                            student.getStudentId(),
                            student.getUsername(),
                            student.getStudentName(),
                            SessionConstants.ROLE_STUDENT
                    );
                    response.sendRedirect(contextPath + "/app/student/dashboard");
                    return;
                }
            }

            request.setAttribute("errorMessage", INVALID_LOGIN_MESSAGE);
            request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);

        } catch (DataAccessException ex) {
            LOGGER.error("Database error during {} login attempt", loginType, ex);
            request.setAttribute("errorMessage",
                    "Unable to connect to the database right now. Please verify MySQL is running and try again.");
            request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
        }
    }
}
