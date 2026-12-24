<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>My Profile &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body class="d-flex flex-column min-vh-100">

<%@ include file="/WEB-INF/views/common/student-nav.jspf" %>

<main class="container py-4 py-md-5 flex-grow-1">
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <div class="sms-card overflow-hidden">
        <div class="welcome-banner rounded-0 d-flex flex-wrap align-items-center justify-content-between gap-3">
            <div class="d-flex align-items-center gap-3">
                <div class="avatar-circle lg"><c:out value="${student.initials}"/></div>
                <div>
                    <div class="mb-1">
                        <span class="badge bg-light text-primary fw-bold">
                            Student ID #<c:out value="${student.studentId}"/>
                        </span>
                    </div>
                    <h1 class="h4 fw-bold mb-1"><c:out value="${student.studentName}"/></h1>
                    <div class="small text-light opacity-90"><c:out value="${student.course}"/></div>
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/app/student/profile/edit"
               class="btn btn-light btn-sm fw-semibold text-primary px-3">
                Edit Mobile &amp; Address
            </a>
        </div>

        <div class="sms-card-body">
            <div class="alert alert-info border-0 bg-primary bg-opacity-10 text-primary-emphasis small mb-4">
                You may update your <strong>Mobile Number</strong> and <strong>Address</strong> at any time.
                For accuracy, Student ID, Name, Age, Gender, Email, Course, and Username can only be modified by an administrator.
            </div>

            <h2 class="h6 text-uppercase text-primary fw-bold mb-3">Personal &amp; Academic Details</h2>
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Student ID (Protected)</div>
                        <div class="detail-value">#<c:out value="${student.studentId}"/></div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Full Name (Protected)</div>
                        <div class="detail-value"><c:out value="${student.studentName}"/></div>
                    </div>
                </div>
                <div class="col-md-2">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Age</div>
                        <div class="detail-value"><c:out value="${student.age}"/></div>
                    </div>
                </div>
                <div class="col-md-2">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Gender</div>
                        <div class="detail-value"><c:out value="${student.gender}"/></div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Course (Protected)</div>
                        <div class="detail-value"><c:out value="${student.course}"/></div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Email Address (Protected)</div>
                        <div class="detail-value"><c:out value="${student.email}"/></div>
                    </div>
                </div>
            </div>

            <h2 class="h6 text-uppercase text-primary fw-bold mb-3">Contact Details (Editable)</h2>
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="detail-item border-primary border-opacity-25 bg-white">
                        <div class="detail-label text-primary">Mobile Number</div>
                        <div class="detail-value"><c:out value="${student.mobile}"/></div>
                    </div>
                </div>
                <div class="col-md-8">
                    <div class="detail-item border-primary border-opacity-25 bg-white">
                        <div class="detail-label text-primary">Residential Address</div>
                        <div class="detail-value"><c:out value="${student.address}"/></div>
                    </div>
                </div>
            </div>

            <h2 class="h6 text-uppercase text-primary fw-bold mb-3">Account Information</h2>
            <div class="row g-3">
                <div class="col-md-6">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Username (Protected)</div>
                        <div class="detail-value">@<c:out value="${student.username}"/></div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="detail-item readonly-locked">
                        <div class="detail-label">Account Created</div>
                        <div class="detail-value"><c:out value="${student.formattedCreatedAt}"/></div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<footer class="app-footer">
    Student Management System &middot; Student Portal
</footer>

<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
