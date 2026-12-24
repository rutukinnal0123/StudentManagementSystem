package com.sms.controller;

import com.sms.config.GlobalExceptionHandler.ForbiddenException;
import com.sms.config.SessionConstants;
import com.sms.model.Student;
import com.sms.model.StudentProfileUpdateForm;
import com.sms.service.ResourceNotFoundException;
import com.sms.service.StudentService;
import com.sms.service.ValidationException;
import com.sms.util.SessionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Optional;

/**
 * Spring MVC Controller powering the authenticated Student Module under /app/student/**.
 *
 * SECURITY:
 * - Always resolves the student's ID strictly from HttpSession — NEVER from URL query
 *   parameters or hidden form fields.
 * - Profile updates bind exclusively to StudentProfileUpdateForm (mobile + address only).
 */
@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpServletRequest request, Model model) {
        Student student = loadAuthenticatedStudent(request);
        if (student == null) {
            return redirectToLoginAfterMissingAccount(request);
        }

        SessionUtils.moveFlashAttributesToRequest(request);
        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("student", student);
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String viewProfile(HttpServletRequest request, Model model) {
        // Deliberately ignores any ?id=... parameter in the request URL
        Student student = loadAuthenticatedStudent(request);
        if (student == null) {
            return redirectToLoginAfterMissingAccount(request);
        }

        SessionUtils.moveFlashAttributesToRequest(request);
        model.addAttribute("activeNav", "profile");
        model.addAttribute("student", student);
        return "student/profile";
    }

    @GetMapping("/profile/edit")
    public String showEditProfile(HttpServletRequest request, Model model) {
        Student student = loadAuthenticatedStudent(request);
        if (student == null) {
            return redirectToLoginAfterMissingAccount(request);
        }

        StudentProfileUpdateForm form = new StudentProfileUpdateForm(student.getMobile(), student.getAddress());
        model.addAttribute("activeNav", "edit");
        model.addAttribute("student", student);
        model.addAttribute("profileForm", form);
        return "student/edit-profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute("profileForm") StudentProfileUpdateForm form,
                                HttpServletRequest request,
                                HttpSession session,
                                Model model) {
        int sessionStudentId = requireStudentId(request);

        try {
            studentService.updateContactInfo(sessionStudentId, form.getMobile(), form.getAddress());
            session.setAttribute(SessionConstants.FLASH_SUCCESS,
                    "Your mobile number and address have been updated successfully.");
            return "redirect:/app/student/profile";

        } catch (ValidationException ex) {
            Student student = loadAuthenticatedStudent(request);
            if (student == null) {
                return redirectToLoginAfterMissingAccount(request);
            }
            model.addAttribute("activeNav", "edit");
            model.addAttribute("student", student);
            model.addAttribute("profileForm", form);
            model.addAttribute("fieldErrors", ex.getFieldErrors());
            model.addAttribute("errorMessage", "Please fix the highlighted errors and try again.");
            return "student/edit-profile";

        } catch (ResourceNotFoundException ex) {
            return redirectToLoginAfterMissingAccount(request);
        }
    }

    private Student loadAuthenticatedStudent(HttpServletRequest request) {
        int sessionStudentId = requireStudentId(request);
        Optional<Student> studentOpt = studentService.getProfileBySessionId(sessionStudentId);
        return studentOpt.orElse(null);
    }

    private int requireStudentId(HttpServletRequest request) {
        if (!SessionUtils.isStudent(request)) {
            throw new ForbiddenException("Student authentication is required to view this page.");
        }
        return SessionUtils.getAuthenticatedUserId(request);
    }

    private String redirectToLoginAfterMissingAccount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?auth=required";
    }
}
