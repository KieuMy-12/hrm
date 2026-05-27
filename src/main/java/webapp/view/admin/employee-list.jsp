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
    <title>Danh sách nhân viên - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/employee-list.css">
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
        <a href="${pageContext.request.contextPath}/admin/users" class="nav-item active"><i class="bi bi-people"></i> Quản lý người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/roles" class="nav-item"><i class="bi bi-shield-lock"></i> Quản lý vai trò</a>
        <a href="${pageContext.request.contextPath}/admin/departments" class="nav-item"><i class="bi bi-building"></i> Quản lý phòng ban</a>
        <a href="${pageContext.request.contextPath}/admin/positions" class="nav-item"><i class="bi bi-briefcase"></i> Quản lý chức vụ</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Danh sách nhân viên</h1>

    <!-- Bộ lọc -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Từ khóa</label>
                <input type="text" name="keyword" value="${keyword}" placeholder="Tên, email, số điện thoại">
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary"><i class="bi bi-search"></i> Tìm kiếm</button>
            </div>
        </form>
    </div>

    <!-- Bảng danh sách -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Họ tên</th>
                    <th>Email</th>
                    <th>Điện thoại</th>
                    <th>Phòng ban</th>
                    <th>Chức vụ</th>
                    <th>Trạng thái</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${employees}" var="e">
                    <tr>
                        <td>${e.empId}</td>
                        <td>${e.firstName} ${e.lastName}</td>
                        <td>${e.email}</td>
                        <td>${e.phone}</td>
                        <td>
                            <c:forEach items="${departments}" var="dept">
                                <c:if test="${dept.deptId == e.departmentId}">${dept.deptName}</c:if>
                            </c:forEach>
                        </td>
                        <td>
                            <c:forEach items="${positions}" var="pos">
                                <c:if test="${pos.posId == e.positionId}">${pos.posName}</c:if>
                            </c:forEach>
                        </td>
                        <td><span class="status-badge status-${e.status}">${e.status == 'active' ? 'Đang làm việc' : (e.status == 'inactive' ? 'Tạm nghỉ' : 'Đã nghỉ')}</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty employees}">
                    <tr><td colspan="7" style="text-align:center">Không có nhân viên nào.</td></c:if>
            </tbody>
        </table>
    </div>

    <!-- Phân trang -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="?page=${currentPage-1}&keyword=${keyword}">« Trước</a>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&keyword=${keyword}" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <a href="?page=${currentPage+1}&keyword=${keyword}">Sau »</a>
            </c:if>
        </div>
    </c:if>
</div>

</body>
</html>