<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>500 Server Error &middot; Student Management System</title>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
</head>
<body class="auth-page">
<div class="error-card">
    <div class="error-code mb-2">500</div>
    <h1 class="h4 fw-bold text-dark mb-2">
        <c:choose>
            <c:when test="${not empty errorTitle}"><c:out value="${errorTitle}"/></c:when>
            <c:otherwise>Unexpected Server Error</c:otherwise>
        </c:choose>
    </h1>
    <p class="text-muted mb-4">
        <c:choose>
            <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}"/></c:when>
            <c:otherwise>Something went wrong on the server. Please try again shortly.</c:otherwise>
        </c:choose>
    </p>
    <a href="${pageContext.request.contextPath}/home" class="btn btn-sms-primary px-4">Return to Portal</a>
</div>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
