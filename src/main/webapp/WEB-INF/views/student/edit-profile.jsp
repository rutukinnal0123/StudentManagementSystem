<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Edit Contact Info &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body class="d-flex flex-column min-vh-100">

<%@ include file="/WEB-INF/views/common/student-nav.jspf" %>

<main class="container py-4 py-md-5 flex-grow-1">
    <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

    <div class="row justify-content-center">
        <div class="col-lg-9">
            <div class="sms-card">
                <div class="sms-card-header d-flex flex-wrap align-items-center justify-content-between gap-2">
                    <div>
                        <h1 class="h5 fw-bold mb-0">Update Contact Information</h1>
                        <div class="small text-muted">Only Mobile Number and Address can be modified by students.</div>
                    </div>
                    <a href="${pageContext.request.contextPath}/app/student/profile"
                       class="btn btn-sms-outline btn-sm px-3">&larr; Back to Profile</a>
                </div>

                <div class="sms-card-body">
                    <!-- Protected read-only fields (NOT submitted as form inputs) -->
                    <h2 class="h6 text-uppercase text-muted fw-bold mb-3">Protected Account Details (Read-Only)</h2>
                    <div class="row g-2 mb-4">
                        <div class="col-sm-4">
                            <div class="detail-item readonly-locked py-2">
                                <div class="detail-label">Student ID</div>
                                <div class="detail-value small">#<c:out value="${student.studentId}"/></div>
                            </div>
                        </div>
                        <div class="col-sm-4">
                            <div class="detail-item readonly-locked py-2">
                                <div class="detail-label">Full Name</div>
                                <div class="detail-value small"><c:out value="${student.studentName}"/></div>
                            </div>
                        </div>
                        <div class="col-sm-4">
                            <div class="detail-item readonly-locked py-2">
                                <div class="detail-label">Username</div>
                                <div class="detail-value small">@<c:out value="${student.username}"/></div>
                            </div>
                        </div>
                        <div class="col-sm-2">
                            <div class="detail-item readonly-locked py-2">
                                <div class="detail-label">Age</div>
                                <div class="detail-value small"><c:out value="${student.age}"/></div>
                            </div>
                        </div>
                        <div class="col-sm-2">
                            <div class="detail-item readonly-locked py-2">
                                <div class="detail-label">Gender</div>
                                <div class="detail-value small"><c:out value="${student.gender}"/></div>
                            </div>
                        </div>
                        <div class="col-sm-4">
                            <div class="detail-item readonly-locked py-2">
                                <div class="detail-label">Email</div>
                                <div class="detail-value small"><c:out value="${student.email}"/></div>
                            </div>
                        </div>
                        <div class="col-sm-4">
                            <div class="detail-item readonly-locked py-2">
                                <div class="detail-label">Course</div>
                                <div class="detail-value small"><c:out value="${student.course}"/></div>
                            </div>
                        </div>
                    </div>

                    <!-- Editable form bound strictly to StudentProfileUpdateForm (mobile & address ONLY) -->
                    <form method="post" action="${pageContext.request.contextPath}/app/student/profile/update"
                          class="needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"/>

                        <h2 class="h6 text-uppercase text-primary fw-bold mb-3 pb-2 border-bottom">
                            Editable Contact Fields
                        </h2>

                        <div class="mb-3">
                            <label for="mobile" class="form-label">Mobile Number<span class="required-star">*</span></label>
                            <input type="tel"
                                   class="form-control ${not empty fieldErrors['mobile'] ? 'is-invalid' : ''}"
                                   id="mobile" name="mobile" maxlength="20"
                                   placeholder="e.g. +91 9876543210"
                                   value="<c:out value='${profileForm.mobile}'/>" required/>
                            <div class="form-text">10 to 15 digits; optional leading +, spaces, or hyphens.</div>
                            <c:if test="${not empty fieldErrors['mobile']}">
                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors['mobile']}"/></div>
                            </c:if>
                        </div>

                        <div class="mb-4">
                            <label for="address" class="form-label">Residential Address<span class="required-star">*</span></label>
                            <textarea class="form-control ${not empty fieldErrors['address'] ? 'is-invalid' : ''}"
                                      id="address" name="address" rows="3" maxlength="500"
                                      required><c:out value="${profileForm.address}"/></textarea>
                            <div class="form-text">Between 5 and 500 characters.</div>
                            <c:if test="${not empty fieldErrors['address']}">
                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors['address']}"/></div>
                            </c:if>
                        </div>

                        <div class="d-flex justify-content-end gap-2 pt-2 border-top">
                            <a href="${pageContext.request.contextPath}/app/student/profile"
                               class="btn btn-outline-secondary px-4">Cancel</a>
                            <button type="submit" class="btn btn-sms-primary px-4">Save Contact Changes</button>
                        </div>
                    </form>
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
