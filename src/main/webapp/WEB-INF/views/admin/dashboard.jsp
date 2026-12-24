<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Admin Dashboard &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body>

<div class="admin-layout">
    <%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

    <div class="admin-main">
        <header class="admin-topbar">
            <div class="d-flex align-items-center gap-3">
                <button id="sidebarToggleBtn" class="btn btn-outline-secondary btn-sm d-lg-none" type="button"
                        aria-label="Toggle navigation menu">
                    Menu
                </button>
                <div>
                    <h1 class="h5 fw-bold mb-0 text-dark">Administrator Dashboard</h1>
                    <div class="small text-muted">Overview of registered students and academic programs</div>
                </div>
            </div>
            <div class="d-flex align-items-center gap-2">
                <a href="${pageContext.request.contextPath}/app/admin/students/add"
                   class="btn btn-sms-primary btn-sm px-3">
                    + Add Student
                </a>
            </div>
        </header>

        <main class="admin-content">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <!-- Welcome Hero -->
            <section class="welcome-banner mb-4 d-flex flex-wrap align-items-center justify-content-between gap-3">
                <div>
                    <div class="small text-info fw-semibold text-uppercase mb-1">Welcome back</div>
                    <h2 class="h4 fw-bold mb-1">
                        Hello, <c:out value="${sessionScope.username}"/>
                    </h2>
                    <p class="mb-0 text-light opacity-90 small">
                        Manage enrolled students, update academic profiles, and monitor live database totals from here.
                    </p>
                </div>
                <div class="d-flex gap-2 flex-wrap">
                    <a href="${pageContext.request.contextPath}/app/admin/students"
                       class="btn btn-light btn-sm fw-semibold text-primary px-3">
                        Manage Students
                    </a>
                </div>
            </section>

            <!-- Statistics Cards -->
            <section class="row g-3 mb-4">
                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="stat-value"><c:out value="${stats.totalStudents}"/></div>
                            <div class="stat-label">Registered Students</div>
                        </div>
                        <div class="stat-icon blue">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                                <circle cx="9" cy="7" r="4"/>
                                <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                                <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                            </svg>
                        </div>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="stat-value"><c:out value="${stats.totalCourses}"/></div>
                            <div class="stat-label">Active Courses</div>
                        </div>
                        <div class="stat-icon indigo">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
                                <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
                            </svg>
                        </div>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="stat-value"><c:out value="${stats.maleCount}"/></div>
                            <div class="stat-label">Male Students</div>
                        </div>
                        <div class="stat-icon sky">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <circle cx="12" cy="7" r="4"/>
                                <path d="M5.5 21a6.5 6.5 0 0 1 13 0"/>
                            </svg>
                        </div>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="stat-card">
                        <div>
                            <div class="stat-value"><c:out value="${stats.femaleCount}"/></div>
                            <div class="stat-label">Female Students</div>
                        </div>
                        <div class="stat-icon teal">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                <circle cx="12" cy="7" r="4"/>
                                <path d="M5.5 21a6.5 6.5 0 0 1 13 0"/>
                            </svg>
                        </div>
                    </div>
                </div>
            </section>

            <!-- Recent Students & Course Distribution -->
            <div class="row g-4">
                <div class="col-lg-8">
                    <div class="sms-card h-100">
                        <div class="sms-card-header d-flex align-items-center justify-content-between">
                            <h3 class="h6 fw-bold mb-0">Recently Registered Students</h3>
                            <a href="${pageContext.request.contextPath}/app/admin/students"
                               class="small fw-semibold text-primary text-decoration-none">
                                View All &rarr;
                            </a>
                        </div>

                        <c:choose>
                            <c:when test="${empty recentStudents}">
                                <div class="empty-state">
                                    <div class="empty-state-icon">
                                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path d="M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                                            <circle cx="8.5" cy="7" r="4"/>
                                            <line x1="20" y1="8" x2="20" y2="14"/>
                                            <line x1="23" y1="11" x2="17" y2="11"/>
                                        </svg>
                                    </div>
                                    <h4 class="h6 fw-bold text-dark">No students registered yet</h4>
                                    <p class="small text-muted mb-3">
                                        Add your first student record or have students register through the student portal.
                                    </p>
                                    <a href="${pageContext.request.contextPath}/app/admin/students/add"
                                       class="btn btn-sms-primary btn-sm px-3">
                                        + Add First Student
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="table-responsive">
                                    <table class="table sms-table mb-0">
                                        <thead>
                                        <tr>
                                            <th>ID</th>
                                            <th>Student</th>
                                            <th>Course</th>
                                            <th>Email</th>
                                            <th class="text-end">Action</th>
                                        </tr>
                                        </thead>
                                        <tbody>
                                        <c:forEach items="${recentStudents}" var="s">
                                            <tr>
                                                <td><span class="id-badge">#<c:out value="${s.studentId}"/></span></td>
                                                <td>
                                                    <div class="d-flex align-items-center gap-2">
                                                        <span class="avatar-circle"><c:out value="${s.initials}"/></span>
                                                        <div>
                                                            <div class="fw-semibold text-dark"><c:out value="${s.studentName}"/></div>
                                                            <div class="small text-muted">@<c:out value="${s.username}"/></div>
                                                        </div>
                                                    </div>
                                                </td>
                                                <td><span class="course-pill"><c:out value="${s.course}"/></span></td>
                                                <td class="small"><c:out value="${s.email}"/></td>
                                                <td class="text-end">
                                                    <a href="${pageContext.request.contextPath}/app/admin/students/view?id=${s.studentId}"
                                                       class="btn btn-sms-outline btn-sm py-1 px-2">
                                                        View
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <div class="col-lg-4">
                    <div class="sms-card h-100">
                        <div class="sms-card-header">
                            <h3 class="h6 fw-bold mb-0">Students by Course</h3>
                        </div>
                        <div class="sms-card-body">
                            <c:choose>
                                <c:when test="${empty stats.courseCounts}">
                                    <p class="text-muted small mb-0">
                                        Course breakdown will appear automatically once students are registered in MySQL.
                                    </p>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${stats.courseCounts}" var="entry">
                                        <c:set var="pct" value="${stats.totalStudents gt 0 ? (entry.value * 100.0 / stats.totalStudents) : 0}"/>
                                        <div class="mb-3">
                                            <div class="d-flex justify-content-between small mb-1 gap-2">
                                                <span class="fw-semibold text-dark text-truncate"><c:out value="${entry.key}"/></span>
                                                <span class="text-muted fw-semibold"><c:out value="${entry.value}"/></span>
                                            </div>
                                            <div class="course-progress-track">
                                                <div class="course-progress-bar"
                                                     data-progress-percent="<fmt:formatNumber value='${pct}' maxFractionDigits='1'/>"></div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>

                            <c:if test="${stats.otherGenderCount gt 0}">
                                <div class="mt-3 pt-3 border-top small text-muted">
                                    Other gender entries: <strong><c:out value="${stats.otherGenderCount}"/></strong>
                                </div>
                            </c:if>
                        </div>
                    </div>
                </div>
            </div>
        </main>

        <footer class="app-footer">
            Student Management System &middot; Admin Console &middot; Spring MVC &amp; MySQL 8
        </footer>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
