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
    <title>Quản lý vai trò - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/role-manager.css">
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

    <!-- Hiển thị thông báo lỗi -->
    <c:if test="${not empty errorMsg}">
        <div class="alert alert-error"><i class="bi bi-exclamation-circle"></i> ${errorMsg}</div>
    </c:if>
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-circle"></i> Thao tác thành công!</div>
    </c:if>

    <!-- Form thêm vai trò mới -->
    <div class="form-card">
        <h2 class="form-title"><i class="bi bi-plus-circle"></i> Thêm vai trò mới</h2>
        <form action="${pageContext.request.contextPath}/admin/roles" method="post" class="form-inline">
            <input type="hidden" name="action" value="create">
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-tag"></i> Tên vai trò</label>
                    <input type="text" name="roleName" required>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-file-text"></i> Mô tả</label>
                    <input type="text" name="description">
                </div>
                <div class="form-group">
                    <label>&nbsp;</label>
                    <button type="submit" class="btn-submit"><i class="bi bi-save"></i> Thêm</button>
                </div>
            </div>
        </form>
    </div>

    <!-- Danh sách vai trò -->
    <div class="list-card">
        <div class="card-header">📋 Danh sách vai trò</div>
        <div class="card-body">
            <div style="overflow-x: auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên vai trò</th>
                            <th>Mô tả</th>
                            <th>Hành động</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${roles}" var="role">
                            <tr>
                                <form method="post" action="${pageContext.request.contextPath}/admin/roles" class="inline-form">
                                    <input type="hidden" name="action" value="update">
                                    <input type="hidden" name="roleId" value="${role.roleId}">
                                    <td>${role.roleId}</td>
                                    <td><input type="text" name="roleName" value="${role.roleName}" required></td>
                                    <td><input type="text" name="description" value="${role.description}"></td>
                                    <td class="action-links">
                                        <button type="submit" class="btn-edit"><i class="bi bi-pencil"></i> Cập nhật</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/admin/roles" class="inline-form" style="display:inline;">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="roleId" value="${role.roleId}">
                                    <button type="submit" class="btn-delete" onclick="return confirm('Xóa vai trò này?')"><i class="bi bi-trash"></i> Xóa</button>
                                </form>
                                    </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty roles}">
                            <tr><td colspan="4" style="text-align:center">Không có vai trò nào.</td></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

</body>
</html>