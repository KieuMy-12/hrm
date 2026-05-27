<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Chọn vai trò - HRM System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/select-role.css">
</head>
<body>
    <div class="role-container">
        <h2><i class="bi bi-person-badge"></i> Chọn vai trò làm việc</h2>
        <div class="subtitle">Vui lòng chọn một vai trò để tiếp tục</div>
        <form method="post" action="${pageContext.request.contextPath}/select-role">
            <div class="role-buttons">
                <c:forEach items="${roles}" var="role">
                    <button type="submit" name="role" value="${role.roleName}" class="role-btn" data-role="${role.roleName}">
                        <i class="bi ${role.roleName == 'Admin' ? 'bi-shield-lock' : (role.roleName == 'HR' ? 'bi-people' : (role.roleName == 'Manager' ? 'bi-bar-chart-line' : 'bi-person'))}"></i>
                        ${role.roleName}
                    </button>
                </c:forEach>
            </div>
        </form>
    </div>
</body>
</html>