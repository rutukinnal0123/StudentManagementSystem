<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isEdit" value="${formMode eq 'edit'}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>${isEdit ? 'Edit Student' : 'Add Student'} &middot; Student Management System</title>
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
                    <h1 class="h5 fw-bold mb-0 text-dark">
                        <c:choose>
                            <c:when test="${isEdit}">Edit Student #<c:out value="${studentForm.studentId}"/></c:when>
                            <c:otherwise>Add New Student</c:otherwise>
                        </c:choose>
                    </h1>
                    <div class="small text-muted">
                        <c:choose>
                            <c:when test="${isEdit}">Update student personal, academic, or login information</c:when>
                            <c:otherwise>Student ID is auto-generated and password is stored as a BCrypt hash</c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
            <a href="${pageContext.request.contextPath}/app/admin/students"
               class="btn btn-sms-outline btn-sm px-3">&larr; Back to List</a>
        </header>

        <main class="admin-content">
            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <div class="sms-card">
                <div class="sms-card-header">
                    <h2 class="h6 fw-bold mb-0">
                        <c:choose>
                            <c:when test="${isEdit}">Student Information Form</c:when>
                            <c:otherwise>New Student Enrollment Form</c:otherwise>
                        </c:choose>
                    </h2>
                </div>
                <div class="sms-card-body">
                    <c:set var="formAction" value="${isEdit ? '/app/admin/students/edit' : '/app/admin/students/add'}"/>
                    <form method="post" action="${pageContext.request.contextPath}${formAction}"
                          class="needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"/>
                        <c:if test="${isEdit}">
                            <input type="hidden" name="studentId" value="<c:out value='${studentForm.studentId}'/>"/>
                        </c:if>

                        <h3 class="h6 text-uppercase text-primary fw-bold mb-3 pb-2 border-bottom">
                            Personal &amp; Academic Details
                        </h3>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label for="studentName" class="form-label">Full Name<span class="required-star">*</span></label>
                                <input type="text"
                                       class="form-control ${not empty fieldErrors['studentName'] ? 'is-invalid' : ''}"
                                       id="studentName" name="studentName" maxlength="100"
                                       value="<c:out value='${studentForm.studentName}'/>" required/>
                                <c:if test="${not empty fieldErrors['studentName']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['studentName']}"/></div>
                                </c:if>
                            </div>

                            <div class="col-md-3">
                                <label for="age" class="form-label">Age<span class="required-star">*</span></label>
                                <input type="number"
                                       class="form-control ${not empty fieldErrors['age'] ? 'is-invalid' : ''}"
                                       id="age" name="age" min="15" max="100"
                                       value="<c:out value='${studentForm.age}'/>" required/>
                                <c:if test="${not empty fieldErrors['age']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['age']}"/></div>
                                </c:if>
                            </div>

                            <div class="col-md-3">
                                <label for="gender" class="form-label">Gender<span class="required-star">*</span></label>
                                <select class="form-select ${not empty fieldErrors['gender'] ? 'is-invalid' : ''}"
                                        id="gender" name="gender" required>
                                    <option value="">Select</option>
                                    <option value="Male" ${studentForm.gender eq 'Male' ? 'selected' : ''}>Male</option>
                                    <option value="Female" ${studentForm.gender eq 'Female' ? 'selected' : ''}>Female</option>
                                    <option value="Other" ${studentForm.gender eq 'Other' ? 'selected' : ''}>Other</option>
                                </select>
                                <c:if test="${not empty fieldErrors['gender']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['gender']}"/></div>
                                </c:if>
                            </div>

                            <div class="col-md-6">
                                <label for="email" class="form-label">Email Address<span class="required-star">*</span></label>
                                <input type="email"
                                       class="form-control ${not empty fieldErrors['email'] ? 'is-invalid' : ''}"
                                       id="email" name="email" maxlength="120"
                                       value="<c:out value='${studentForm.email}'/>" required/>
                                <c:if test="${not empty fieldErrors['email']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['email']}"/></div>
                                </c:if>
                            </div>

                            <div class="col-md-6">
                                <label for="mobile" class="form-label">Mobile Number<span class="required-star">*</span></label>
                                <input type="tel"
                                       class="form-control ${not empty fieldErrors['mobile'] ? 'is-invalid' : ''}"
                                       id="mobile" name="mobile" maxlength="20"
                                       value="<c:out value='${studentForm.mobile}'/>" required/>
                                <c:if test="${not empty fieldErrors['mobile']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['mobile']}"/></div>
                                </c:if>
                            </div>

                            <div class="col-12">
                                <label for="course" class="form-label">Course<span class="required-star">*</span></label>
                                <select class="form-select ${not empty fieldErrors['course'] ? 'is-invalid' : ''}"
                                        id="course" name="course" required>
                                    <option value="">Choose course</option>
                                    <c:set var="courseMatched" value="false"/>
                                    <c:forEach items="${courses}" var="courseOption">
                                        <c:if test="${studentForm.course eq courseOption}">
                                            <c:set var="courseMatched" value="true"/>
                                        </c:if>
                                        <option value="<c:out value='${courseOption}'/>"
                                                ${studentForm.course eq courseOption ? 'selected' : ''}>
                                            <c:out value="${courseOption}"/>
                                        </option>
                                    </c:forEach>
                                    <c:if test="${not empty studentForm.course and not courseMatched}">
                                        <option value="<c:out value='${studentForm.course}'/>" selected>
                                            <c:out value="${studentForm.course}"/>
                                        </option>
                                    </c:if>
                                </select>
                                <c:if test="${not empty fieldErrors['course']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['course']}"/></div>
                                </c:if>
                            </div>

                            <div class="col-12">
                                <label for="address" class="form-label">Address<span class="required-star">*</span></label>
                                <textarea class="form-control ${not empty fieldErrors['address'] ? 'is-invalid' : ''}"
                                          id="address" name="address" rows="2" maxlength="500"
                                          required><c:out value="${studentForm.address}"/></textarea>
                                <c:if test="${not empty fieldErrors['address']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['address']}"/></div>
                                </c:if>
                            </div>
                        </div>

                        <h3 class="h6 text-uppercase text-primary fw-bold mb-3 pb-2 border-bottom">
                            Login Credentials
                        </h3>
                        <div class="row g-3 mb-4">
                            <div class="col-md-6">
                                <label for="username" class="form-label">Username<span class="required-star">*</span></label>
                                <input type="text"
                                       class="form-control ${not empty fieldErrors['username'] ? 'is-invalid' : ''}"
                                       id="username" name="username" minlength="4" maxlength="50"
                                       autocomplete="off"
                                       value="<c:out value='${studentForm.username}'/>" required/>
                                <c:if test="${not empty fieldErrors['username']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['username']}"/></div>
                                </c:if>
                            </div>

                            <div class="col-md-6">
                                <label for="password" class="form-label">
                                    <c:choose>
                                        <c:when test="${isEdit}">New Password <span class="text-muted fw-normal">(Optional)</span></c:when>
                                        <c:otherwise>Password<span class="required-star">*</span></c:otherwise>
                                    </c:choose>
                                </label>
                                <div class="input-group">
                                    <input type="password"
                                           class="form-control has-toggle ${not empty fieldErrors['password'] ? 'is-invalid' : ''}"
                                           id="password" name="password" maxlength="72"
                                           autocomplete="new-password"
                                           placeholder="${isEdit ? 'Leave blank to keep current password' : 'Min 8 chars (e.g. Pass@123)'}"
                                           ${isEdit ? '' : 'required'}/>
                                    <button class="btn password-toggle-btn px-3 fw-semibold small"
                                            type="button" data-toggle-password="password" aria-label="Show password">
                                        Show
                                    </button>
                                </div>
                                <div class="strength-bar"><div id="passwordStrengthBar" class="strength-bar-fill"></div></div>
                                <div id="passwordStrengthLabel" class="small text-muted mt-1">
                                    <c:choose>
                                        <c:when test="${isEdit}">Only fill this if resetting the student's password.</c:when>
                                        <c:otherwise>Will be hashed using BCrypt before saving to MySQL.</c:otherwise>
                                    </c:choose>
                                </div>
                                <c:if test="${not empty fieldErrors['password']}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors['password']}"/></div>
                                </c:if>
                            </div>
                        </div>

                        <div class="d-flex justify-content-end gap-2 pt-2 border-top">
                            <a href="${pageContext.request.contextPath}/app/admin/students"
                               class="btn btn-outline-secondary px-4">Cancel</a>
                            <button type="submit" class="btn btn-sms-primary px-4">
                                <c:choose>
                                    <c:when test="${isEdit}">Save Changes</c:when>
                                    <c:otherwise>Add Student</c:otherwise>
                                </c:choose>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </main>

        <footer class="app-footer">
            Student Management System &middot; Admin Console
        </footer>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
