package com.sms.controller;

import com.sms.config.GlobalExceptionHandler.ForbiddenException;
import com.sms.config.SessionConstants;
import com.sms.model.DashboardStats;
import com.sms.model.Student;
import com.sms.model.StudentAdminForm;
import com.sms.service.AdminService;
import com.sms.service.DuplicateResourceException;
import com.sms.service.ResourceNotFoundException;
import com.sms.service.ValidationException;
import com.sms.util.SessionUtils;
import com.sms.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;

/**
 * Spring MVC Controller powering all Administrator Student Management operations
 * under /app/admin/**.
 *
 * Uses @Controller, @GetMapping, @PostMapping, @RequestParam, and @ModelAttribute.
 * Spring injects the XML-configured `adminService` bean via constructor injection.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpServletRequest request, Model model) {
        requireAdmin(request);
        SessionUtils.moveFlashAttributesToRequest(request);

        DashboardStats stats = adminService.getDashboardStats();
        List<Student> recentStudents = adminService.getRecentStudents(5);

        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("stats", stats);
        model.addAttribute("recentStudents", recentStudents);
        return "admin/dashboard";
    }

    @GetMapping("/students")
    public String listStudents(@RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "course", required = false) String course,
                               HttpServletRequest request,
                               Model model) {
        requireAdmin(request);
        SessionUtils.moveFlashAttributesToRequest(request);

        String cleanKeyword = ValidationUtil.trim(keyword);
        String cleanCourse = ValidationUtil.trim(course);

        List<Student> students = (cleanKeyword.isEmpty() && cleanCourse.isEmpty())
                ? adminService.getAllStudents()
                : adminService.searchStudents(cleanKeyword, cleanCourse);

        model.addAttribute("activeNav", "students");
        model.addAttribute("students", students);
        model.addAttribute("keyword", cleanKeyword);
        model.addAttribute("selectedCourse", cleanCourse);
        model.addAttribute("courses", adminService.getDistinctCourses());
        model.addAttribute("totalCount", adminService.getDashboardStats().getTotalStudents());
        return "admin/students";
    }

    @GetMapping("/students/view")
    public String viewStudent(@RequestParam("id") int studentId,
                              HttpServletRequest request,
                              Model model) {
        requireAdmin(request);
        SessionUtils.moveFlashAttributesToRequest(request);

        Student student = adminService.getStudentById(studentId);
        model.addAttribute("activeNav", "students");
        model.addAttribute("student", student);
        return "admin/student-view";
    }

    @GetMapping("/students/add")
    public String showAddForm(HttpServletRequest request, Model model) {
        requireAdmin(request);

        model.addAttribute("activeNav", "add");
        model.addAttribute("formMode", "add");
        model.addAttribute("studentForm", new StudentAdminForm());
        model.addAttribute("courses", ValidationUtil.STANDARD_COURSES);
        return "admin/student-form";
    }

    @PostMapping("/students/add")
    public String addStudent(@ModelAttribute("studentForm") StudentAdminForm form,
                             HttpServletRequest request,
                             HttpSession session,
                             Model model) {
        requireAdmin(request);

        try {
            int newId = adminService.addStudent(form);
            session.setAttribute(SessionConstants.FLASH_SUCCESS,
                    "Student added successfully with Student ID #" + newId + ".");
            return "redirect:/app/admin/students";

        } catch (ValidationException ex) {
            form.clearPassword();
            model.addAttribute("activeNav", "add");
            model.addAttribute("formMode", "add");
            model.addAttribute("studentForm", form);
            model.addAttribute("fieldErrors", ex.getFieldErrors());
            model.addAttribute("courses", ValidationUtil.STANDARD_COURSES);
            model.addAttribute("errorMessage", "Please correct the highlighted fields and try again.");
            return "admin/student-form";

        } catch (DuplicateResourceException ex) {
            form.clearPassword();
            model.addAttribute("activeNav", "add");
            model.addAttribute("formMode", "add");
            model.addAttribute("studentForm", form);
            model.addAttribute("fieldErrors", Collections.singletonMap(ex.getField(), ex.getMessage()));
            model.addAttribute("courses", ValidationUtil.STANDARD_COURSES);
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/student-form";
        }
    }

    @GetMapping("/students/edit")
    public String showEditForm(@RequestParam("id") int studentId,
                               HttpServletRequest request,
                               Model model) {
        requireAdmin(request);

        Student existing = adminService.getStudentById(studentId);
        model.addAttribute("activeNav", "students");
        model.addAttribute("formMode", "edit");
        model.addAttribute("studentForm", StudentAdminForm.fromStudent(existing));
        model.addAttribute("courses", ValidationUtil.STANDARD_COURSES);
        return "admin/student-form";
    }

    @PostMapping("/students/edit")
    public String updateStudent(@ModelAttribute("studentForm") StudentAdminForm form,
                                HttpServletRequest request,
                                HttpSession session,
                                Model model) {
        requireAdmin(request);

        try {
            adminService.updateStudent(form);
            session.setAttribute(SessionConstants.FLASH_SUCCESS,
                    "Student ID #" + form.getStudentId() + " has been updated successfully.");
            return "redirect:/app/admin/students";

        } catch (ValidationException ex) {
            form.clearPassword();
            model.addAttribute("activeNav", "students");
            model.addAttribute("formMode", "edit");
            model.addAttribute("studentForm", form);
            model.addAttribute("fieldErrors", ex.getFieldErrors());
            model.addAttribute("courses", ValidationUtil.STANDARD_COURSES);
            model.addAttribute("errorMessage", "Please correct the highlighted fields and try again.");
            return "admin/student-form";

        } catch (DuplicateResourceException ex) {
            form.clearPassword();
            model.addAttribute("activeNav", "students");
            model.addAttribute("formMode", "edit");
            model.addAttribute("studentForm", form);
            model.addAttribute("fieldErrors", Collections.singletonMap(ex.getField(), ex.getMessage()));
            model.addAttribute("courses", ValidationUtil.STANDARD_COURSES);
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/student-form";
        }
    }

    @PostMapping("/students/delete")
    public String deleteStudent(@RequestParam("id") int studentId,
                                HttpServletRequest request,
                                HttpSession session) {
        requireAdmin(request);

        try {
            adminService.deleteStudent(studentId);
            session.setAttribute(SessionConstants.FLASH_SUCCESS,
                    "Student ID #" + studentId + " was deleted successfully.");
        } catch (ResourceNotFoundException ex) {
            session.setAttribute(SessionConstants.FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/app/admin/students";
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!SessionUtils.isAdmin(request)) {
            throw new ForbiddenException("Administrator authentication is required to perform this action.");
        }
    }
}
