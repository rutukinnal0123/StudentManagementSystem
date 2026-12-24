<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Login &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body class="auth-page">

<div class="auth-shell">
    <div class="row g-0">
        <!-- Left Academic Branding Panel -->
        <div class="col-lg-5 auth-brand-panel">
            <div>
                <div class="d-flex align-items-center gap-3 mb-4">
                    <img src="${pageContext.request.contextPath}/images/logo.svg" alt="SMS Logo" width="48" height="48"/>
                    <div>
                        <h1 class="h4 fw-bold mb-0">Student Management</h1>
                        <div class="auth-brand-subtitle">Academic Portal System</div>
                    </div>
                </div>

                <p class="text-light opacity-90 mb-4">
                    A secure, role-based platform for managing student enrollments, academic records,
                    and personal contact profiles in one unified place.
                </p>

                <div class="mt-4">
                    <div class="auth-feature-item">
                        <span class="auth-feature-dot">
                            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                                <polyline points="20 6 9 17 4 12"/>
                            </svg>
                        </span>
                        <span>Separate Administrator and Student portals with strict role-based access</span>
                    </div>
                    <div class="auth-feature-item">
                        <span class="auth-feature-dot">
                            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                                <polyline points="20 6 9 17 4 12"/>
                            </svg>
                        </span>
                        <span>BCrypt password hashing, CSRF tokens, and protected sessions</span>
                    </div>
                    <div class="auth-feature-item">
                        <span class="auth-feature-dot">
                            <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
                                <polyline points="20 6 9 17 4 12"/>
                            </svg>
                        </span>
                        <span>Powered by Java 17, Servlets, JSP, Spring Core, Spring MVC, JDBC &amp; MySQL 8</span>
                    </div>
                </div>
            </div>

            <div class="pt-4 mt-4 border-top border-light border-opacity-25 auth-brand-subtitle">
                Academic Course Project &middot; Apache Tomcat 9
            </div>
        </div>

        <!-- Right Login Form Panel -->
        <div class="col-lg-7 auth-form-panel">
            <div class="mb-4">
                <h2 id="loginCardTitle" class="h3 fw-bold text-dark mb-1">
                    <c:choose>
                        <c:when test="${loginType eq 'admin'}">Administrator Sign In</c:when>
                        <c:otherwise>Student Sign In</c:otherwise>
                    </c:choose>
                </h2>
                <p id="loginCardSubtitle" class="text-muted mb-0">
                    <c:choose>
                        <c:when test="${loginType eq 'admin'}">Manage student records, accounts, and academic statistics.</c:when>
                        <c:otherwise>Access your dashboard, profile, and contact information.</c:otherwise>
                    </c:choose>
                </p>
            </div>

            <!-- Role Switcher Tabs -->
            <div class="role-switcher" role="tablist" aria-label="Select Account Type">
                <button type="button"
                        class="role-tab-btn ${loginType ne 'admin' ? 'active' : ''}"
                        data-login-role="student"
                        role="tab"
                        aria-selected="${loginType ne 'admin' ? 'true' : 'false'}">
                    Student Login
                </button>
                <button type="button"
                        class="role-tab-btn ${loginType eq 'admin' ? 'active' : ''}"
                        data-login-role="admin"
                        role="tab"
                        aria-selected="${loginType eq 'admin' ? 'true' : 'false'}">
                    Admin Login
                </button>
            </div>

            <%@ include file="/WEB-INF/views/common/alerts.jspf" %>

            <form method="post" action="${pageContext.request.contextPath}/login" class="needs-validation" novalidate>
                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"/>
                <input type="hidden" id="loginTypeInput" name="loginType"
                       value="<c:out value='${loginType eq "admin" ? "admin" : "student"}'/>"/>

                <div class="mb-3">
                    <label for="loginUsername" class="form-label">Username<span class="required-star">*</span></label>
                    <input type="text"
                           class="form-control form-control-lg"
                           id="loginUsername"
                           name="username"
                           maxlength="50"
                           autocomplete="username"
                           placeholder="Enter your username"
                           value="<c:out value='${submittedUsername}'/>"
                           required/>
                    <div class="invalid-feedback">Please enter your username.</div>
                </div>

                <div class="mb-4">
                    <label for="loginPassword" class="form-label">Password<span class="required-star">*</span></label>
                    <div class="input-group">
                        <input type="password"
                               class="form-control form-control-lg has-toggle"
                               id="loginPassword"
                               name="password"
                               maxlength="72"
                               autocomplete="current-password"
                               placeholder="Enter your password"
                               required/>
                        <button class="btn password-toggle-btn px-3 fw-semibold small"
                                type="button"
                                data-toggle-password="loginPassword"
                                aria-label="Show password">
                            Show
                        </button>
                        <div class="invalid-feedback">Please enter your password.</div>
                    </div>
                </div>

                <button type="submit" class="btn btn-sms-primary w-100 py-2 fs-6">
                    Sign In
                </button>
            </form>

            <div id="studentRegisterHint" class="mt-4 pt-3 border-top text-center ${loginType eq 'admin' ? 'd-none' : ''}">
                <span class="text-muted">New student?</span>
                <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-primary text-decoration-none ms-1">
                    Create a student account &rarr;
                </a>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
