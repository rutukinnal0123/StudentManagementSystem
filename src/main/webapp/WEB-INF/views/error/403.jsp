<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>403 Access Denied &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body class="auth-page">
<div class="error-card">
    <div class="error-code mb-2">403</div>
    <h1 class="h4 fw-bold text-dark mb-2">
        <c:choose>
            <c:when test="${not empty errorTitle}"><c:out value="${errorTitle}"/></c:when>
            <c:otherwise>Access Denied</c:otherwise>
        </c:choose>
    </h1>
    <p class="text-muted mb-4">
        <c:choose>
            <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}"/></c:when>
            <c:otherwise>You do not have permission to view this page or perform this action.</c:otherwise>
        </c:choose>
    </p>
    <div class="d-flex justify-content-center gap-2 flex-wrap">
        <a href="${pageContext.request.contextPath}/home" class="btn btn-sms-primary px-4">Go to Home</a>
        <a href="${pageContext.request.contextPath}/login" class="btn btn-sms-outline px-4">Back to Login</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
