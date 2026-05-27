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
    <title>Quản lý người dùng - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/user-manager.css">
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
    <h1 class="page-title">Quản lý người dùng</h1>

    <!-- Thông báo -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-circle"></i> Thao tác thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="bi bi-exclamation-circle"></i> Thao tác thất bại. Vui lòng thử lại.</div>
    </c:if>

    <!-- Tìm kiếm -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Tìm theo ID</label>
                <input type="number" name="id" placeholder="ID người dùng" value="${param.id}">
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary"><i class="bi bi-search"></i> Tìm</button>
            </div>
        </form>
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Tìm theo tên đăng nhập</label>
                <input type="text" name="username" placeholder="Tên đăng nhập" value="${param.username}">
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary"><i class="bi bi-search"></i> Tìm</button>
            </div>
        </form>
        <div class="filter-group">
            <label>&nbsp;</label>
            <a href="${pageContext.request.contextPath}/admin/user-manager" class="btn-primary">Xóa lọc</a>
        </div>
    </div>

    <!-- Form thêm / sửa -->
    <div class="form-card">
        <h2 class="form-title">
            <c:choose>
                <c:when test="${editUser != null}"><i class="bi bi-pencil-square"></i> Cập nhật người dùng</c:when>
                <c:otherwise><i class="bi bi-plus-circle"></i> Thêm người dùng</c:otherwise>
            </c:choose>
        </h2>
        <form method="post" action="${pageContext.request.contextPath}/admin/user-manager">
            <input type="hidden" name="action" value="${editUser != null ? 'update' : 'add'}">
            <c:if test="${editUser != null}">
                <input type="hidden" name="userId" value="${editUser.userId}">
            </c:if>
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-person"></i> Tên đăng nhập *</label>
                    <input type="text" name="username" value="${editUser.username}" required>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-key"></i> Mật khẩu ${editUser == null ? '*' : '(để trống nếu không đổi)'}</label>
                    <input type="password" name="password" ${editUser == null ? 'required' : ''}>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-shield-lock"></i> Vai trò (ID) *</label>
                    <input type="number" name="roleId" value="${editUser.roleId}" required>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-toggle-on"></i> Trạng thái</label>
                    <select name="status" required>
                        <option value="active" ${editUser.status == 'active' ? 'selected' : ''}>Active</option>
                        <option value="inactive" ${editUser.status == 'inactive' ? 'selected' : ''}>Inactive</option>
                    </select>
                </div>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit"><i class="bi bi-save"></i> ${editUser != null ? 'Cập nhật' : 'Thêm'}</button>
                <c:if test="${editUser != null}">
                    <a href="${pageContext.request.contextPath}/admin/user-manager" class="btn-cancel"><i class="bi bi-arrow-left"></i> Hủy</a>
                </c:if>
            </div>
        </form>
    </div>

    <!-- Danh sách người dùng -->
    <div class="list-card">
        <div class="card-header"><i class="bi bi-table"></i> Danh sách người dùng</div>
        <div class="card-body">
            <div style="overflow-x: auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên đăng nhập</th>
                            <th>Vai trò</th>
                            <th>Trạng thái</th>
                            <th>Ngày tạo</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${users}" var="u">
                            <tr>
                                <td>${u.userId}</td>
                                <td>${u.username}</td>
                                <td>${u.roleId}</td> <!-- Giả sử có roleId, nếu không thì thay bằng ${u.role.roleId} -->
                                <td>
                                    <c:choose>
                                        <c:when test="${u.status == 'active'}"><span class="status-badge status-active">Hoạt động</span></c:when>
                                        <c:otherwise><span class="status-badge status-inactive">Khóa</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                <td>
                                    <div class="action-links">
                                        <a href="${pageContext.request.contextPath}/admin/user-manager?action=edit&id=${u.userId}" class="btn-edit"><i class="bi bi-pencil"></i> Sửa</a>
                                        <a href="${pageContext.request.contextPath}/admin/user-manager?action=delete&id=${u.userId}" class="btn-delete" onclick="return confirm('Xóa người dùng này?')"><i class="bi bi-trash"></i> Xóa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty users}">
                            <tr><td colspan="6" style="text-align:center">Không có người dùng nào.</td></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

</body>
</html>