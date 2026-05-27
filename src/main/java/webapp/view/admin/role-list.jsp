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
    <title>Quản lý vai trò - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/role-list.css">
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
        <a href="${pageContext.request.contextPath}/admin/roles" class="nav-item active"><i class="bi bi-shield-lock"></i> Quản lý vai trò</a>
        <a href="${pageContext.request.contextPath}/admin/departments" class="nav-item"><i class="bi bi-building"></i> Quản lý phòng ban</a>
        <a href="${pageContext.request.contextPath}/admin/positions" class="nav-item"><i class="bi bi-briefcase"></i> Quản lý chức vụ</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Quản lý vai trò</h1>

    <!-- Thông báo -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-circle"></i> Thao tác thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="bi bi-exclamation-circle"></i> Thao tác thất bại. Vui lòng thử lại.</div>
    </c:if>

    <!-- Bộ lọc -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Từ khóa</label>
                <input type="text" name="keyword" value="${keyword}" placeholder="Tên vai trò, mô tả">
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary"><i class="bi bi-search"></i> Tìm kiếm</button>
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <a href="${pageContext.request.contextPath}/admin/roles?action=add" class="btn-add"><i class="bi bi-plus-lg"></i> Thêm vai trò</a>
            </div>
        </form>
    </div>

    <!-- Bảng danh sách -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Tên vai trò</th>
                    <th>Mô tả</th>
                    <th>Số người dùng</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${roleList}" var="role">
                    <tr>
                        <td>${role.roleId}</td>
                        <td>${role.roleName}</td>
                        <td>${role.description}</td>
                        <td>
                            <c:forEach items="${userCounts}" var="entry">
                                <c:if test="${entry.key == role.roleId}">${entry.value}</c:if>
                            </c:forEach>
                        </td>
                        <td class="action-links">
                            <a href="${pageContext.request.contextPath}/admin/roles?action=edit&id=${role.roleId}" class="btn-edit"><i class="bi bi-pencil"></i> Sửa</a>
                            <a href="${pageContext.request.contextPath}/admin/roles?action=permissions&id=${role.roleId}" class="btn-permission"><i class="bi bi-shield-shaded"></i> Phân quyền</a>
                            <a href="${pageContext.request.contextPath}/admin/roles?action=delete&id=${role.roleId}" class="btn-delete" onclick="return confirm('Xóa vai trò này?')"><i class="bi bi-trash"></i> Xóa</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty roleList}">
                    <tr><td colspan="5" style="text-align:center">Không có vai trò nào.</td></c:if>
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