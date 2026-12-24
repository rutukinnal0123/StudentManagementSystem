<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Student Registration &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body class="auth-page">

<div class="register-shell">
    <div class="register-header d-flex flex-wrap align-items-center justify-content-between gap-3">
        <div class="d-flex align-items-center gap-3">
            <img src="${pageContext.request.contextPath}/images/logo.svg" alt="SMS Logo" width="44" height="44"/>
            <div>
                <h1 class="h4 fw-bold mb-0">Student Registration</h1>
                <div class="auth-brand-subtitle">Create your student account to access the portal</div>
            </div>
        </div>
        <a href="${pageContext.request.contextPath}/login?type=student"
           class="btn btn-light btn-sm fw-semibold text-primary px-3">
            &larr; Back to Login
        </a>
    </div>

    <div class="p-4 p-md-5">
        <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

        <form method="post" action="${pageContext.request.contextPath}/register" class="needs-validation" novalidate>
            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"/>

            <div class="mb-4">
                <h2 class="h6 text-uppercase text-primary fw-bold mb-3 pb-2 border-bottom">
                    Personal &amp; Academic Details
                </h2>
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="studentName" class="form-label">Full Name<span class="required-star">*</span></label>
                        <input type="text"
                               class="form-control ${not empty fieldErrors['studentName'] ? 'is-invalid' : ''}"
                               id="studentName" name="studentName" maxlength="100"
                               placeholder="e.g. Aarav Sharma"
                               value="<c:out value='${form.studentName}'/>" required/>
                        <c:if test="${not empty fieldErrors['studentName']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['studentName']}"/></div>
                        </c:if>
                    </div>

                    <div class="col-md-3">
                        <label for="age" class="form-label">Age<span class="required-star">*</span></label>
                        <input type="number"
                               class="form-control ${not empty fieldErrors['age'] ? 'is-invalid' : ''}"
                               id="age" name="age" min="15" max="100"
                               placeholder="18"
                               value="<c:out value='${form.age}'/>" required/>
                        <c:if test="${not empty fieldErrors['age']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['age']}"/></div>
                        </c:if>
                    </div>

                    <div class="col-md-3">
                        <label for="gender" class="form-label">Gender<span class="required-star">*</span></label>
                        <select class="form-select ${not empty fieldErrors['gender'] ? 'is-invalid' : ''}"
                                id="gender" name="gender" required>
                            <option value="">Select</option>
                            <option value="Male" ${form.gender eq 'Male' ? 'selected' : ''}>Male</option>
                            <option value="Female" ${form.gender eq 'Female' ? 'selected' : ''}>Female</option>
                            <option value="Other" ${form.gender eq 'Other' ? 'selected' : ''}>Other</option>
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
                               placeholder="name@example.edu"
                               value="<c:out value='${form.email}'/>" required/>
                        <c:if test="${not empty fieldErrors['email']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['email']}"/></div>
                        </c:if>
                    </div>

                    <div class="col-md-6">
                        <label for="mobile" class="form-label">Mobile Number<span class="required-star">*</span></label>
                        <input type="tel"
                               class="form-control ${not empty fieldErrors['mobile'] ? 'is-invalid' : ''}"
                               id="mobile" name="mobile" maxlength="20"
                               placeholder="e.g. +91 9876543210"
                               value="<c:out value='${form.mobile}'/>" required/>
                        <c:if test="${not empty fieldErrors['mobile']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['mobile']}"/></div>
                        </c:if>
                    </div>

                    <div class="col-12">
                        <label for="course" class="form-label">Course<span class="required-star">*</span></label>
                        <select class="form-select ${not empty fieldErrors['course'] ? 'is-invalid' : ''}"
                                id="course" name="course" required>
                            <option value="">Choose your course</option>
                            <c:forEach items="${courses}" var="courseOption">
                                <option value="<c:out value='${courseOption}'/>"
                                        ${form.course eq courseOption ? 'selected' : ''}>
                                    <c:out value="${courseOption}"/>
                                </option>
                            </c:forEach>
                        </select>
                        <c:if test="${not empty fieldErrors['course']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['course']}"/></div>
                        </c:if>
                    </div>

                    <div class="col-12">
                        <label for="address" class="form-label">Residential Address<span class="required-star">*</span></label>
                        <textarea class="form-control ${not empty fieldErrors['address'] ? 'is-invalid' : ''}"
                                  id="address" name="address" rows="2" maxlength="500"
                                  placeholder="House/Street, City, State, Postal Code"
                                  required><c:out value="${form.address}"/></textarea>
                        <c:if test="${not empty fieldErrors['address']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['address']}"/></div>
                        </c:if>
                    </div>
                </div>
            </div>

            <div class="mb-4">
                <h2 class="h6 text-uppercase text-primary fw-bold mb-3 pb-2 border-bottom">
                    Account Credentials
                </h2>
                <div class="row g-3">
                    <div class="col-12">
                        <label for="username" class="form-label">Username<span class="required-star">*</span></label>
                        <input type="text"
                               class="form-control ${not empty fieldErrors['username'] ? 'is-invalid' : ''}"
                               id="username" name="username" minlength="4" maxlength="50"
                               autocomplete="username"
                               placeholder="4-50 characters (letters, numbers, ., _, -)"
                               value="<c:out value='${form.username}'/>" required/>
                        <c:if test="${not empty fieldErrors['username']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['username']}"/></div>
                        </c:if>
                    </div>

                    <div class="col-md-6">
                        <label for="password" class="form-label">Password<span class="required-star">*</span></label>
                        <div class="input-group">
                            <input type="password"
                                   class="form-control has-toggle ${not empty fieldErrors['password'] ? 'is-invalid' : ''}"
                                   id="password" name="password" minlength="8" maxlength="72"
                                   autocomplete="new-password"
                                   placeholder="Min 8 chars (e.g. Pass@123)"
                                   required/>
                            <button class="btn password-toggle-btn px-3 fw-semibold small"
                                    type="button" data-toggle-password="password" aria-label="Show password">
                                Show
                            </button>
                        </div>
                        <div class="strength-bar"><div id="passwordStrengthBar" class="strength-bar-fill"></div></div>
                        <div id="passwordStrengthLabel" class="small text-muted mt-1">
                            Must contain uppercase, lowercase, number, and special character.
                        </div>
                        <c:if test="${not empty fieldErrors['password']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['password']}"/></div>
                        </c:if>
                    </div>

                    <div class="col-md-6">
                        <label for="confirmPassword" class="form-label">Confirm Password<span class="required-star">*</span></label>
                        <div class="input-group">
                            <input type="password"
                                   class="form-control has-toggle ${not empty fieldErrors['confirmPassword'] ? 'is-invalid' : ''}"
                                   id="confirmPassword" name="confirmPassword" minlength="8" maxlength="72"
                                   autocomplete="new-password"
                                   placeholder="Re-enter your password"
                                   required/>
                            <button class="btn password-toggle-btn px-3 fw-semibold small"
                                    type="button" data-toggle-password="confirmPassword" aria-label="Show password">
                                Show
                            </button>
                        </div>
                        <div id="confirmPasswordFeedback"></div>
                        <c:if test="${not empty fieldErrors['confirmPassword']}">
                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors['confirmPassword']}"/></div>
                        </c:if>
                    </div>
                </div>
            </div>

            <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 pt-2">
                <span class="small text-muted">Student ID is generated automatically upon registration.</span>
                <button type="submit" class="btn btn-sms-primary px-4 py-2">
                    Register Account
                </button>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
