<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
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
    <title>Nhân viên theo chức vụ - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/position-employees.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>Admin Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="nav-item"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/admin/users" class="nav-item"><i class="bi bi-people"></i> Quản lý người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/roles" class="nav-item"><i class="bi bi-shield-lock"></i> Quản lý vai trò</a>
        <a href="${pageContext.request.contextPath}/admin/departments" class="nav-item"><i class="bi bi-building"></i> Quản lý phòng ban</a>
        <a href="${pageContext.request.contextPath}/admin/positions" class="nav-item active"><i class="bi bi-briefcase"></i> Quản lý chức vụ</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <a href="${pageContext.request.contextPath}/admin/positions" class="btn-back"><i class="bi bi-arrow-left"></i> Quay lại danh sách chức vụ</a>
    <h1 class="page-title">Danh sách nhân viên - ${position.posName}</h1>

    <c:if test="${empty employees}">
        <div class="alert alert-info">Không có nhân viên nào thuộc chức vụ này.</div>
    </c:if>

    <c:if test="${not empty employees}">
        <div style="overflow-x: auto;">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Họ tên</th>
                        <th>Ngày vào làm</th>
                        <th>Trạng thái</th>
                        <th>Lương hiện tại (VNĐ)</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${employees}" var="emp">
                        <tr>
                            <td>${emp.empId}</td>
                            <td>${emp.fullName}</td>
                            <td><fmt:formatDate value="${emp.hireDate}" pattern="dd/MM/yyyy"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${emp.status == 'active'}"><span class="status-badge status-active">Đang làm việc</span></c:when>
                                    <c:when test="${emp.status == 'inactive'}"><span class="status-badge status-inactive">Tạm nghỉ</span></c:when>
                                    <c:when test="${emp.status == 'resigned'}"><span class="status-badge status-resigned">Đã nghỉ</span></c:when>
                                    <c:otherwise>${emp.status}</c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${emp.currentSalary != null && emp.currentSalary > 0}">
                                        <fmt:formatNumber value="${emp.currentSalary}" type="currency" currencySymbol="₫" groupingUsed="true"/>
                                    </c:when>
                                    <c:otherwise><span class="text-muted">Chưa có</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/admin/users?action=edit&id=${emp.userId}" class="btn-edit"><i class="bi bi-pencil"></i> Sửa</a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:if>
</div>

</body>
</html>