<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Manage Students &middot; Student Management System</title>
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
                    <h1 class="h5 fw-bold mb-0 text-dark">Student Records</h1>
                    <div class="small text-muted">
                        Showing <c:out value="${fn:length(students)}"/> of <c:out value="${totalCount}"/> registered student(s)
                    </div>
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/app/admin/students/add"
               class="btn btn-sms-primary btn-sm px-3">
                + Add Student
            </a>
        </header>

        <main class="admin-content">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <!-- Search & Course Filter Bar -->
            <div class="sms-card mb-4">
                <div class="sms-card-body py-3">
                    <form method="get" action="${pageContext.request.contextPath}/app/admin/students"
                          class="row g-2 align-items-end">
                        <div class="col-md-5">
                            <label for="searchKeyword" class="form-label mb-1">Search Students</label>
                            <input type="text" class="form-control" id="searchKeyword" name="keyword"
                                   placeholder="Search by ID, name, email, username, or mobile..."
                                   value="<c:out value='${keyword}'/>"/>
                        </div>
                        <div class="col-md-4">
                            <label for="filterCourse" class="form-label mb-1">Filter by Course</label>
                            <select class="form-select" id="filterCourse" name="course">
                                <option value="">All Courses</option>
                                <c:forEach items="${courses}" var="courseOpt">
                                    <option value="<c:out value='${courseOpt}'/>"
                                            ${selectedCourse eq courseOpt ? 'selected' : ''}>
                                        <c:out value="${courseOpt}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-3 d-flex gap-2">
                            <button type="submit" class="btn btn-sms-primary flex-grow-1">Search</button>
                            <a href="${pageContext.request.contextPath}/app/admin/students"
                               class="btn btn-outline-secondary">Reset</a>
                        </div>
                    </form>
                </div>
            </div>

            <!-- Students Table -->
            <div class="sms-card">
                <c:choose>
                    <c:when test="${empty students}">
                        <div class="empty-state">
                            <div class="empty-state-icon">
                                <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                    <circle cx="11" cy="11" r="8"/>
                                    <line x1="21" y1="21" x2="16.65" y2="16.65"/>
                                </svg>
                            </div>
                            <h2 class="h6 fw-bold text-dark">
                                <c:choose>
                                    <c:when test="${not empty keyword or not empty selectedCourse}">
                                        No matching student records found
                                    </c:when>
                                    <c:otherwise>
                                        No students registered yet
                                    </c:otherwise>
                                </c:choose>
                            </h2>
                            <p class="small text-muted mb-3">
                                <c:choose>
                                    <c:when test="${not empty keyword or not empty selectedCourse}">
                                        Try adjusting your search keywords or resetting the course filter.
                                    </c:when>
                                    <c:otherwise>
                                        Click &ldquo;Add Student&rdquo; to create a student account, or wait for student self-registration.
                                    </c:otherwise>
                                </c:choose>
                            </p>
                            <a href="${pageContext.request.contextPath}/app/admin/students/add"
                               class="btn btn-sms-primary btn-sm px-3">+ Add Student</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table sms-table mb-0">
                                <thead>
                                <tr>
                                    <th>Student ID</th>
                                    <th>Name</th>
                                    <th>Age</th>
                                    <th>Gender</th>
                                    <th>Email</th>
                                    <th>Mobile</th>
                                    <th>Course</th>
                                    <th>Address</th>
                                    <th class="text-end">Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${students}" var="student">
                                    <tr>
                                        <td><span class="id-badge">#<c:out value="${student.studentId}"/></span></td>
                                        <td>
                                            <div class="fw-semibold text-dark"><c:out value="${student.studentName}"/></div>
                                            <div class="small text-muted">@<c:out value="${student.username}"/></div>
                                        </td>
                                        <td><c:out value="${student.age}"/></td>
                                        <td><c:out value="${student.gender}"/></td>
                                        <td class="small"><c:out value="${student.email}"/></td>
                                        <td class="small text-nowrap"><c:out value="${student.mobile}"/></td>
                                        <td><span class="course-pill"><c:out value="${student.course}"/></span></td>
                                        <td class="address-cell small" title="<c:out value='${student.address}'/>">
                                            <c:out value="${student.address}"/>
                                        </td>
                                        <td class="text-end text-nowrap">
                                            <div class="btn-group btn-group-sm" role="group" aria-label="Student actions">
                                                <a href="${pageContext.request.contextPath}/app/admin/students/view?id=${student.studentId}"
                                                   class="btn btn-outline-primary">View</a>
                                                <a href="${pageContext.request.contextPath}/app/admin/students/edit?id=${student.studentId}"
                                                   class="btn btn-outline-secondary">Edit</a>
                                                <button type="button"
                                                        class="btn btn-outline-danger"
                                                        data-bs-toggle="modal"
                                                        data-bs-target="#deleteStudentModal"
                                                        data-student-id="<c:out value='${student.studentId}'/>"
                                                        data-student-name="<c:out value='${student.studentName}'/>">
                                                    Delete
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </main>

        <footer class="app-footer">
            Student Management System &middot; Admin Console
        </footer>
    </div>
</div>

<!-- Delete Confirmation Modal (submits POST with CSRF token) -->
<div class="modal fade" id="deleteStudentModal" tabindex="-1"
     aria-labelledby="deleteStudentModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow">
            <div class="modal-header bg-danger bg-opacity-10 border-0">
                <h2 class="modal-title h5 fw-bold text-danger" id="deleteStudentModalLabel">
                    Confirm Student Deletion
                </h2>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <p class="mb-2">
                    Are you sure you want to permanently delete student
                    <strong id="deleteStudentNameText"></strong>
                    (<strong id="deleteStudentIdText"></strong>)?
                </p>
                <p class="small text-muted mb-0">
                    This action removes the record from MySQL and cannot be undone.
                </p>
            </div>
            <div class="modal-footer border-0">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                <form method="post" action="${pageContext.request.contextPath}/app/admin/students/delete" class="mb-0">
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"/>
                    <input type="hidden" id="deleteStudentIdInput" name="id" value=""/>
                    <button type="submit" class="btn btn-danger fw-semibold px-4">Delete Permanently</button>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
