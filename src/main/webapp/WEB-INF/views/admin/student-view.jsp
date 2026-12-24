<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Student Details &middot; Student Management System</title>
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
                    <h1 class="h5 fw-bold mb-0 text-dark">Student Details</h1>
                    <div class="small text-muted">Complete record for Student ID #<c:out value="${student.studentId}"/></div>
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/app/admin/students"
               class="btn btn-sms-outline btn-sm px-3">&larr; Back to Students</a>
        </header>

        <main class="admin-content">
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
                            <h2 class="h4 fw-bold mb-1"><c:out value="${student.studentName}"/></h2>
                            <div class="small text-light opacity-90"><c:out value="${student.course}"/></div>
                        </div>
                    </div>
                    <div class="d-flex gap-2 flex-wrap">
                        <a href="${pageContext.request.contextPath}/app/admin/students/edit?id=${student.studentId}"
                           class="btn btn-light btn-sm fw-semibold text-primary px-3">Edit Student</a>
                        <button type="button"
                                class="btn btn-outline-light btn-sm fw-semibold px-3"
                                data-bs-toggle="modal"
                                data-bs-target="#deleteStudentModal"
                                data-student-id="<c:out value='${student.studentId}'/>"
                                data-student-name="<c:out value='${student.studentName}'/>">
                            Delete
                        </button>
                    </div>
                </div>

                <div class="sms-card-body">
                    <h3 class="h6 text-uppercase text-primary fw-bold mb-3">Personal &amp; Academic Information</h3>
                    <div class="row g-3 mb-4">
                        <div class="col-md-4">
                            <div class="detail-item">
                                <div class="detail-label">Student ID</div>
                                <div class="detail-value">#<c:out value="${student.studentId}"/></div>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="detail-item">
                                <div class="detail-label">Age</div>
                                <div class="detail-value"><c:out value="${student.age}"/> years</div>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="detail-item">
                                <div class="detail-label">Gender</div>
                                <div class="detail-value"><c:out value="${student.gender}"/></div>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <div class="detail-item">
                                <div class="detail-label">Course</div>
                                <div class="detail-value"><c:out value="${student.course}"/></div>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <div class="detail-item">
                                <div class="detail-label">Email Address</div>
                                <div class="detail-value"><c:out value="${student.email}"/></div>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="detail-item">
                                <div class="detail-label">Mobile Number</div>
                                <div class="detail-value"><c:out value="${student.mobile}"/></div>
                            </div>
                        </div>
                        <div class="col-md-8">
                            <div class="detail-item">
                                <div class="detail-label">Address</div>
                                <div class="detail-value"><c:out value="${student.address}"/></div>
                            </div>
                        </div>
                    </div>

                    <h3 class="h6 text-uppercase text-primary fw-bold mb-3">Account Information</h3>
                    <div class="row g-3">
                        <div class="col-md-6">
                            <div class="detail-item">
                                <div class="detail-label">Username</div>
                                <div class="detail-value">@<c:out value="${student.username}"/></div>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <div class="detail-item">
                                <div class="detail-label">Registered On</div>
                                <div class="detail-value"><c:out value="${student.formattedCreatedAt}"/></div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>

        <footer class="app-footer">
            Student Management System &middot; Admin Console
        </footer>
    </div>
</div>

<!-- Delete Confirmation Modal -->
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
                    Permanently delete <strong id="deleteStudentNameText"></strong>
                    (<strong id="deleteStudentIdText"></strong>)?
                </p>
                <p class="small text-muted mb-0">This action cannot be undone.</p>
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
