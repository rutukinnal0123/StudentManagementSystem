<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Student Dashboard &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body class="d-flex flex-column min-vh-100">

<%@ include file="/WEB-INF/views/common/student-nav.jspf" %>

<main class="container py-4 py-md-5 flex-grow-1">
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <!-- Welcome Banner -->
    <section class="welcome-banner mb-4 d-flex flex-wrap align-items-center justify-content-between gap-3">
        <div class="d-flex align-items-center gap-3">
            <div class="avatar-circle lg"><c:out value="${student.initials}"/></div>
            <div>
                <div class="small text-info fw-semibold text-uppercase mb-1">Student Dashboard</div>
                <h1 class="h3 fw-bold mb-1">Welcome, <c:out value="${student.studentName}"/>!</h1>
                <div class="d-flex flex-wrap align-items-center gap-2 small">
                    <span class="badge bg-light text-primary fw-bold">
                        ID #<c:out value="${student.studentId}"/>
                    </span>
                    <span class="text-light opacity-90"><c:out value="${student.course}"/></span>
                </div>
            </div>
        </div>
        <div class="d-flex gap-2 flex-wrap">
            <a href="${pageContext.request.contextPath}/app/student/profile"
               class="btn btn-light btn-sm fw-semibold text-primary px-3">View My Profile</a>
            <a href="${pageContext.request.contextPath}/app/student/profile/edit"
               class="btn btn-outline-light btn-sm fw-semibold px-3">Update Contact Info</a>
        </div>
    </section>

    <!-- Quick Summary Cards -->
    <div class="row g-4">
        <div class="col-md-4">
            <div class="sms-card h-100">
                <div class="sms-card-body">
                    <div class="stat-icon blue mb-3">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                            <path d="M6 12v5c3 3 9 3 12 0v-5"/>
                        </svg>
                    </div>
                    <h2 class="h6 fw-bold text-dark">Academic Enrollment</h2>
                    <p class="small text-muted mb-2">Your current registered program:</p>
                    <div class="fw-semibold text-primary"><c:out value="${student.course}"/></div>
                    <div class="small text-muted mt-2">Student ID: <strong>#<c:out value="${student.studentId}"/></strong></div>
                </div>
            </div>
        </div>

        <div class="col-md-4">
            <div class="sms-card h-100">
                <div class="sms-card-body">
                    <div class="stat-icon indigo mb-3">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z"/>
                        </svg>
                    </div>
                    <h2 class="h6 fw-bold text-dark">Contact Information</h2>
                    <div class="small text-muted mb-1">Mobile: <strong class="text-dark"><c:out value="${student.mobile}"/></strong></div>
                    <div class="small text-muted mb-3">Email: <strong class="text-dark"><c:out value="${student.email}"/></strong></div>
                    <a href="${pageContext.request.contextPath}/app/student/profile/edit"
                       class="small fw-semibold text-primary text-decoration-none">
                        Edit Mobile &amp; Address &rarr;
                    </a>
                </div>
            </div>
        </div>

        <div class="col-md-4">
            <div class="sms-card h-100">
                <div class="sms-card-body">
                    <div class="stat-icon teal mb-3">
                        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                        </svg>
                    </div>
                    <h2 class="h6 fw-bold text-dark">Account Security</h2>
                    <p class="small text-muted mb-2">
                        Username: <strong class="text-dark">@<c:out value="${student.username}"/></strong>
                    </p>
                    <p class="small text-muted mb-0">
                        Your profile is strictly bound to your authenticated session. Academic details are protected and managed only by administrators.
                    </p>
                </div>
            </div>
        </div>
    </div>
</main>

<footer class="app-footer">
    Student Management System &middot; Student Portal &middot; Secure HttpSession
</footer>

<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
