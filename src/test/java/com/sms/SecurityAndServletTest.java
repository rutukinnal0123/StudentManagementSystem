package com.sms;

import com.sms.config.SessionConstants;
import com.sms.filter.AuthenticationFilter;
import com.sms.filter.CsrfFilter;
import com.sms.filter.SecurityHeadersFilter;
import com.sms.model.Admin;
import com.sms.model.Student;
import com.sms.service.AdminService;
import com.sms.service.StudentService;
import com.sms.servlet.HomeServlet;
import com.sms.servlet.LoginServlet;
import com.sms.servlet.LogoutServlet;
import com.sms.servlet.RegisterServlet;
import com.sms.util.SessionUtils;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

import javax.servlet.http.Cookie;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SecurityAndServletTest {

    @Test
    void securityHeadersFilterDisablesCachingOnDynamicPagesOnly() throws Exception {
        SecurityHeadersFilter filter = new SecurityHeadersFilter();

        MockHttpServletRequest dynamicReq = new MockHttpServletRequest("GET", "/StudentManagementSystem/app/admin/dashboard");
        dynamicReq.setContextPath("/StudentManagementSystem");
        MockHttpServletResponse dynamicRes = new MockHttpServletResponse();
        filter.doFilter(dynamicReq, dynamicRes, new MockFilterChain());

        assertEquals("nosniff", dynamicRes.getHeader("X-Content-Type-Options"));
        assertEquals("DENY", dynamicRes.getHeader("X-Frame-Options"));
        assertTrue(dynamicRes.getHeader("Cache-Control").contains("no-store"));

        MockHttpServletRequest staticReq = new MockHttpServletRequest("GET", "/StudentManagementSystem/css/style.css");
        staticReq.setContextPath("/StudentManagementSystem");
        MockHttpServletResponse staticRes = new MockHttpServletResponse();
        filter.doFilter(staticReq, staticRes, new MockFilterChain());

        assertEquals("nosniff", staticRes.getHeader("X-Content-Type-Options"));
        assertNull(staticRes.getHeader("Cache-Control"));
    }

    @Test
    void csrfFilterBlocksMissingOrMismatchedTokensAndAllowsValidToken() throws Exception {
        CsrfFilter filter = new CsrfFilter();

        // 1. GET /login creates session token
        MockHttpServletRequest getLogin = new MockHttpServletRequest("GET", "/sms/login");
        getLogin.setContextPath("/sms");
        MockHttpServletResponse getRes = new MockHttpServletResponse();
        filter.doFilter(getLogin, getRes, new MockFilterChain());

        String token = (String) getLogin.getAttribute(SessionConstants.CSRF_TOKEN);
        assertNotNull(token);
        MockHttpSession session = (MockHttpSession) getLogin.getSession(false);
        assertNotNull(session);

        // 2. POST without token -> 403
        MockHttpServletRequest missingTokenReq = new MockHttpServletRequest("POST", "/sms/login");
        missingTokenReq.setContextPath("/sms");
        missingTokenReq.setSession(session);
        MockHttpServletResponse missingRes = new MockHttpServletResponse();
        MockFilterChain blockedChain1 = mock(MockFilterChain.class);
        filter.doFilter(missingTokenReq, missingRes, blockedChain1);

        assertEquals(403, missingRes.getStatus());
        verifyNoInteractions(blockedChain1);

        // 3. POST with wrong token -> 403
        MockHttpServletRequest wrongTokenReq = new MockHttpServletRequest("POST", "/sms/login");
        wrongTokenReq.setContextPath("/sms");
        wrongTokenReq.setSession(session);
        wrongTokenReq.setParameter(SessionConstants.CSRF_PARAM, "wrong-token");
        MockHttpServletResponse wrongRes = new MockHttpServletResponse();
        MockFilterChain blockedChain2 = mock(MockFilterChain.class);
        filter.doFilter(wrongTokenReq, wrongRes, blockedChain2);

        assertEquals(403, wrongRes.getStatus());
        verifyNoInteractions(blockedChain2);

        // 4. POST with matching token -> passes chain
        MockHttpServletRequest validReq = new MockHttpServletRequest("POST", "/sms/login");
        validReq.setContextPath("/sms");
        validReq.setSession(session);
        validReq.setParameter(SessionConstants.CSRF_PARAM, token);
        MockHttpServletResponse validRes = new MockHttpServletResponse();
        MockFilterChain allowedChain = mock(MockFilterChain.class);
        filter.doFilter(validReq, validRes, allowedChain);

        verify(allowedChain).doFilter(validReq, validRes);
    }

    @Test
    void authenticationFilterEnforcesLoginAndRoleSeparation() throws Exception {
        AuthenticationFilter filter = new AuthenticationFilter();

        // Unauthenticated -> redirect to /login?auth=required
        MockHttpServletRequest unauthReq = new MockHttpServletRequest("GET", "/sms/app/admin/dashboard");
        unauthReq.setContextPath("/sms");
        unauthReq.setPathInfo("/admin/dashboard");
        MockHttpServletResponse unauthRes = new MockHttpServletResponse();
        filter.doFilter(unauthReq, unauthRes, new MockFilterChain());
        assertEquals("/sms/login?auth=required", unauthRes.getRedirectedUrl());

        // Student attempting admin route -> 403
        MockHttpSession stuSession = new MockHttpSession();
        stuSession.setAttribute(SessionConstants.USER_ID, 7);
        stuSession.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_STUDENT);

        MockHttpServletRequest stuToAdmin = new MockHttpServletRequest("GET", "/sms/app/admin/students");
        stuToAdmin.setContextPath("/sms");
        stuToAdmin.setPathInfo("/admin/students");
        stuToAdmin.setSession(stuSession);
        MockHttpServletResponse stuToAdminRes = new MockHttpServletResponse();
        filter.doFilter(stuToAdmin, stuToAdminRes, new MockFilterChain());
        assertEquals(403, stuToAdminRes.getStatus());

        // Admin attempting student route -> 403
        MockHttpSession adminSession = new MockHttpSession();
        adminSession.setAttribute(SessionConstants.USER_ID, 1);
        adminSession.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_ADMIN);

        MockHttpServletRequest adminToStu = new MockHttpServletRequest("GET", "/sms/app/student/profile");
        adminToStu.setContextPath("/sms");
        adminToStu.setPathInfo("/student/profile");
        adminToStu.setSession(adminSession);
        MockHttpServletResponse adminToStuRes = new MockHttpServletResponse();
        filter.doFilter(adminToStu, adminToStuRes, new MockFilterChain());
        assertEquals(403, adminToStuRes.getStatus());

        // Student accessing own route -> allowed
        MockHttpServletRequest stuOk = new MockHttpServletRequest("GET", "/sms/app/student/profile");
        stuOk.setContextPath("/sms");
        stuOk.setPathInfo("/student/profile");
        stuOk.setSession(stuSession);
        MockHttpServletResponse stuOkRes = new MockHttpServletResponse();
        MockFilterChain passChain = mock(MockFilterChain.class);
        filter.doFilter(stuOk, stuOkRes, passChain);
        verify(passChain).doFilter(stuOk, stuOkRes);
    }

    @Test
    void loginServletRegeneratesSessionAndDoesNotStorePassword() throws Exception {
        AdminService adminService = mock(AdminService.class);
        StudentService studentService = mock(StudentService.class);
        when(adminService.authenticate("admin", "Admin@123"))
                .thenReturn(Optional.of(new Admin(1, "admin", "$2a$10$hash")));

        LoginServlet servlet = new LoginServlet(adminService, studentService);

        MockHttpSession preLoginSession = new MockHttpSession();
        String oldCsrf = SessionUtils.getOrCreateCsrfToken(preLoginSession);

        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sms/login");
        req.setContextPath("/sms");
        req.setSession(preLoginSession);
        req.setParameter("loginType", "admin");
        req.setParameter("username", "admin");
        req.setParameter("password", "Admin@123");

        MockHttpServletResponse res = new MockHttpServletResponse();
        servlet.service(req, res);

        assertEquals("/sms/app/admin/dashboard", res.getRedirectedUrl());
        assertTrue(preLoginSession.isInvalid(), "Pre-login session must be invalidated to prevent session fixation");

        MockHttpSession newSession = (MockHttpSession) req.getSession(false);
        assertNotNull(newSession);
        assertEquals(1, newSession.getAttribute(SessionConstants.USER_ID));
        assertEquals(SessionConstants.ROLE_ADMIN, newSession.getAttribute(SessionConstants.ROLE));
        assertEquals(SessionConstants.SESSION_TIMEOUT_SECONDS, newSession.getMaxInactiveInterval());
        assertNotEquals(oldCsrf, newSession.getAttribute(SessionConstants.CSRF_TOKEN), "CSRF token must rotate on login");
        assertNull(newSession.getAttribute("password"));
        assertNull(newSession.getAttribute("passwordHash"));
    }

    @Test
    void registerServletUsesPrgRedirectOnSuccess() throws Exception {
        StudentService studentService = mock(StudentService.class);
        when(studentService.registerStudent(any())).thenReturn(42);

        RegisterServlet servlet = new RegisterServlet(studentService);
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/sms/register");
        req.setContextPath("/sms");
        req.setParameter("studentName", "Meera Nair");
        req.setParameter("age", "21");
        req.setParameter("gender", "Female");
        req.setParameter("email", "meera@example.edu");
        req.setParameter("mobile", "9876543210");
        req.setParameter("course", "MCA (Master of Computer Applications)");
        req.setParameter("address", "55 Marine Drive, Kochi");
        req.setParameter("username", "meera.nair");
        req.setParameter("password", "Meera@123");
        req.setParameter("confirmPassword", "Meera@123");

        MockHttpServletResponse res = new MockHttpServletResponse();
        servlet.service(req, res);

        assertEquals("/sms/login?registered=true&type=student", res.getRedirectedUrl());
        String flash = (String) req.getSession(false).getAttribute(SessionConstants.FLASH_SUCCESS);
        assertTrue(flash.contains("#42"));
    }

    @Test
    void logoutServletInvalidatesOnlyOnPostAndExpiresCookie() throws Exception {
        LogoutServlet servlet = new LogoutServlet();

        // GET does not invalidate session
        MockHttpSession session = new MockHttpSession();
        MockHttpServletRequest getReq = new MockHttpServletRequest("GET", "/sms/logout");
        getReq.setContextPath("/sms");
        getReq.setSession(session);
        MockHttpServletResponse getRes = new MockHttpServletResponse();
        servlet.service(getReq, getRes);
        assertFalse(session.isInvalid());
        assertEquals("/sms/home", getRes.getRedirectedUrl());

        // POST invalidates session and clears JSESSIONID cookie
        MockHttpServletRequest postReq = new MockHttpServletRequest("POST", "/sms/logout");
        postReq.setContextPath("/sms");
        postReq.setSession(session);
        MockHttpServletResponse postRes = new MockHttpServletResponse();
        servlet.service(postReq, postRes);
        assertTrue(session.isInvalid());
        assertEquals("/sms/login?logout=true", postRes.getRedirectedUrl());

        Cookie cookie = postRes.getCookie("JSESSIONID");
        assertNotNull(cookie);
        assertEquals(0, cookie.getMaxAge());
        assertTrue(cookie.isHttpOnly());
    }

    @Test
    void homeServletRedirectsBasedOnRole() throws Exception {
        HomeServlet servlet = new HomeServlet();

        MockHttpServletRequest guestReq = new MockHttpServletRequest("GET", "/sms/home");
        guestReq.setContextPath("/sms");
        MockHttpServletResponse guestRes = new MockHttpServletResponse();
        servlet.service(guestReq, guestRes);
        assertEquals("/sms/login", guestRes.getRedirectedUrl());

        MockHttpSession stuSession = new MockHttpSession();
        stuSession.setAttribute(SessionConstants.USER_ID, 3);
        stuSession.setAttribute(SessionConstants.ROLE, SessionConstants.ROLE_STUDENT);
        MockHttpServletRequest stuReq = new MockHttpServletRequest("GET", "/sms/home");
        stuReq.setContextPath("/sms");
        stuReq.setSession(stuSession);
        MockHttpServletResponse stuRes = new MockHttpServletResponse();
        servlet.service(stuReq, stuRes);
        assertEquals("/sms/app/student/dashboard", stuRes.getRedirectedUrl());
    }
}
