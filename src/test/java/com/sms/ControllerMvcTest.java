package com.sms;

import com.sms.config.GlobalExceptionHandler;
import com.sms.config.SessionConstants;
import com.sms.controller.AdminController;
import com.sms.controller.StudentController;
import com.sms.model.DashboardStats;
import com.sms.model.Student;
import com.sms.service.AdminService;
import com.sms.service.ResourceNotFoundException;
import com.sms.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ControllerMvcTest {

    private AdminService adminService;
    private StudentService studentService;
    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        adminService = mock(AdminService.class);
        studentService = mock(StudentService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(
                        new AdminController(adminService),
                        new StudentController(studentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void studentProfileAlwaysUsesSessionIdAndIgnoresQueryId() throws Exception {
        Student ownStudent = new Student();
        ownStudent.setStudentId(10);
        ownStudent.setStudentName("Rohan Verma");
        ownStudent.setMobile("9876543210");
        ownStudent.setAddress("Hostel A, Delhi");
        ownStudent.setCourse("BCA (Bachelor of Computer Applications)");
        when(studentService.getProfileBySessionId(10)).thenReturn(Optional.of(ownStudent));

        MockHttpSession session = studentSession(10);

        MvcResult result = mockMvc.perform(get("/student/profile").param("id", "999").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("student/profile"))
                .andReturn();

        assertNotNull(result.getModelAndView());
        Student modelStudent = (Student) result.getModelAndView().getModel().get("student");
        assertNotNull(modelStudent);
        assertEquals(10, modelStudent.getStudentId());

        verify(studentService).getProfileBySessionId(10);
        verify(studentService, never()).getProfileBySessionId(999);
    }

    @Test
    void studentProfileUpdateIgnoresTamperedRestrictedFields() throws Exception {
        MockHttpSession session = studentSession(10);

        mockMvc.perform(post("/student/profile/update")
                        .session(session)
                        .param("studentId", "999")
                        .param("studentName", "Tampered Name")
                        .param("course", "Fake PhD")
                        .param("email", "hacker@evil.com")
                        .param("age", "99")
                        .param("gender", "Other")
                        .param("username", "hacker")
                        .param("mobile", "9000011111")
                        .param("address", "New Valid Address 123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/app/student/profile"));

        verify(studentService).updateContactInfo(10, "9000011111", "New Valid Address 123");
        verifyNoMoreInteractions(studentService);
    }

    @Test
    void adminDashboardAndMissingStudentErrorHandling() throws Exception {
        MockHttpSession adminSession = adminSession(1);
        DashboardStats stats = new DashboardStats(0, 0, Collections.emptyMap(), Collections.emptyMap());
        when(adminService.getDashboardStats()).thenReturn(stats);
        when(adminService.getRecentStudents(5)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists("stats", "recentStudents"));

        when(adminService.getStudentById(404))
                .thenThrow(new ResourceNotFoundException("Student record with ID #404 was not found."));
        mockMvc.perform(get("/admin/students/view").param("id", "404").session(adminSession))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Test
    void controllerDefenseInDepthBlocksCrossRoleAccess() throws Exception {
        mockMvc.perform(get("/admin/dashboard").session(studentSession(10)))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));

        mockMvc.perform(get("/student/profile").session(adminSession(1)))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error/403"));
    }

    private MockHttpSession studentSession(int id) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionConstants.USER_ID, id);
        session.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_STUDENT);
        return session;
    }

    private MockHttpSession adminSession(int id) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionConstants.USER_ID, id);
        session.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_ADMIN);
        return session;
    }
}
