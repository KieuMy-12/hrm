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
    <title>Phân quyền vai trò - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/role-permissions.css">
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
    <a href="${pageContext.request.contextPath}/admin/roles" class="btn-back"><i class="bi bi-arrow-left"></i> Quay lại danh sách vai trò</a>
    <h1 class="page-title">Phân quyền vai trò: ${role.roleName}</h1>
    <div class="sub-title">Chọn các quyền mà vai trò này được phép truy cập</div>

    <div class="form-card">
        <form method="post" action="${pageContext.request.contextPath}/admin/roles">
            <input type="hidden" name="action" value="updatePermissions">
            <input type="hidden" name="roleId" value="${role.roleId}">

            <div class="perm-group">
                <h3>📋 Danh sách quyền</h3>
                <div class="perm-items">
                    <c:forEach items="${allPermissions}" var="perm">
                        <div class="perm-item">
                            <input type="checkbox" name="permIds" value="${perm.permId}" id="perm_${perm.permId}"
                                   <c:forEach items="${rolePermissions}" var="rp">
                                       ${rp.permId == perm.permId ? 'checked' : ''}
                                   </c:forEach>
                            >
                            <label for="perm_${perm.permId}">${perm.description} (${perm.urlPattern})</label>
                        </div>
                    </c:forEach>
                </div>
                <c:if test="${empty allPermissions}">
                    <p class="text-muted">Chưa có quyền nào được định nghĩa trong hệ thống.</p>
                </c:if>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn-submit"><i class="bi bi-save"></i> Lưu phân quyền</button>
                <a href="${pageContext.request.contextPath}/admin/roles" class="btn-cancel"><i class="bi bi-arrow-left"></i> Hủy</a>
            </div>
        </form>
    </div>
</div>

</body>
</html>