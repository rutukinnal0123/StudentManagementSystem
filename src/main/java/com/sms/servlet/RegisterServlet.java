package com.sms.servlet;

import com.sms.config.SessionConstants;
import com.sms.model.StudentRegistrationForm;
import com.sms.service.DuplicateResourceException;
import com.sms.service.StudentService;
import com.sms.service.ValidationException;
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
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;

/**
 * Java Servlet handling student self-registration (/register).
 * Uses Spring Core's StudentService bean retrieved from WebApplicationContext.
 */
public class RegisterServlet extends HttpServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegisterServlet.class);
    private static final String REGISTER_VIEW = "/WEB-INF/views/register.jsp";

    private StudentService studentService;

    public RegisterServlet() {
    }

    /**
     * Constructor used in automated unit tests.
     */
    public RegisterServlet(StudentService studentService) {
        this.studentService = studentService;
    }

    @Override
    public void init() throws ServletException {
        if (this.studentService == null) {
            WebApplicationContext ctx = WebApplicationContextUtils
                    .getRequiredWebApplicationContext(getServletContext());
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

        request.setAttribute("form", new StudentRegistrationForm());
        request.setAttribute("courses", ValidationUtil.STANDARD_COURSES);
        request.getRequestDispatcher(REGISTER_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        StudentRegistrationForm form = bindForm(request);
        request.setAttribute("courses", ValidationUtil.STANDARD_COURSES);

        try {
            int generatedStudentId = studentService.registerStudent(form);

            // Post-Redirect-Get pattern prevents duplicate form submission on browser refresh
            HttpSession session = request.getSession(true);
            session.setAttribute(
                    SessionConstants.FLASH_SUCCESS,
                    "Registration successful! Your Student ID is #" + generatedStudentId
                            + ". Please log in with your username and password."
            );
            response.sendRedirect(request.getContextPath() + "/login?registered=true&type=student");

        } catch (ValidationException ex) {
            form.clearPasswords();
            request.setAttribute("form", form);
            request.setAttribute("fieldErrors", ex.getFieldErrors());
            request.setAttribute("errorMessage", "Please fix the highlighted errors and submit the form again.");
            request.getRequestDispatcher(REGISTER_VIEW).forward(request, response);

        } catch (DuplicateResourceException ex) {
            form.clearPasswords();
            request.setAttribute("form", form);
            request.setAttribute("fieldErrors", Collections.singletonMap(ex.getField(), ex.getMessage()));
            request.setAttribute("errorMessage", ex.getMessage());
            request.getRequestDispatcher(REGISTER_VIEW).forward(request, response);

        } catch (DataAccessException ex) {
            LOGGER.error("Database error during student registration", ex);
            form.clearPasswords();
            request.setAttribute("form", form);
            request.setAttribute("errorMessage",
                    "Unable to save your registration because the database is currently unavailable. Please try again later.");
            request.getRequestDispatcher(REGISTER_VIEW).forward(request, response);
        }
    }

    private StudentRegistrationForm bindForm(HttpServletRequest request) {
        StudentRegistrationForm form = new StudentRegistrationForm();
        form.setStudentName(request.getParameter("studentName"));
        form.setAge(request.getParameter("age"));
        form.setGender(request.getParameter("gender"));
        form.setEmail(request.getParameter("email"));
        form.setMobile(request.getParameter("mobile"));
        form.setCourse(request.getParameter("course"));
        form.setAddress(request.getParameter("address"));
        form.setUsername(request.getParameter("username"));
        form.setPassword(request.getParameter("password"));
        form.setConfirmPassword(request.getParameter("confirmPassword"));
        return form;
    }
}
