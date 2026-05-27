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
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/user-list.css">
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

    <!-- Bộ lọc -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Từ khóa</label>
                <input type="text" name="keyword" placeholder="Tên đăng nhập / Email" value="${keyword}">
            </div>
            <div class="filter-group">
                <label>Trạng thái</label>
                <select name="isActive">
                    <option value="">Tất cả</option>
                    <option value="true" ${isActiveFilter == true ? 'selected' : ''}>Hoạt động</option>
                    <option value="false" ${isActiveFilter == false ? 'selected' : ''}>Đã khóa</option>
                </select>
            </div>
            <div class="filter-group">
                <label>Vai trò</label>
                <select name="roleId">
                    <option value="">Tất cả</option>
                    <c:forEach items="${roles}" var="role">
                        <option value="${role.roleId}" ${roleIdFilter == role.roleId ? 'selected' : ''}>${role.roleName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary"><i class="bi bi-search"></i> Tìm kiếm</button>
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <a href="?action=add" class="btn-add"><i class="bi bi-plus-lg"></i> Thêm người dùng</a>
            </div>
        </form>
    </div>

    <!-- Bảng danh sách -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Tên đăng nhập</th>
                    <th>Email</th>
                    <th>Trạng thái</th>
                    <th>Vai trò</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${users}" var="user">
                    <c:set var="employeeId" value="" />
                    <!-- Giả sử bạn có cách lấy employeeId từ user, nếu không thì có thể bỏ qua hoặc dùng service -->
                    <c:forEach items="${employees}" var="emp">
                        <c:if test="${emp.userId == user.userId}">
                            <c:set var="employeeId" value="${emp.empId}" />
                        </c:if>
                    </c:forEach>
                    <tr>
                        <td>${user.userId}</td>
                        <td>${user.username}</td>
                        <td>${user.email}</td>
                        <td>
                            <c:choose>
                                <c:when test="${user.active}"><span class="status-badge status-active"><i class="bi bi-check-circle-fill"></i> Hoạt động</span></c:when>
                                <c:otherwise><span class="status-badge status-inactive"><i class="bi bi-x-circle-fill"></i> Đã khóa</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:forEach items="${user.roles}" var="role">
                                <span class="role-badge">${role.roleName}</span>
                            </c:forEach>
                            <c:if test="${empty user.roles}"><span class="text-muted">Chưa có</span></c:if>
                        </td>
                        <td>
                            <div class="action-links">
                                <a href="?action=edit&id=${user.userId}" class="btn-edit"><i class="bi bi-pencil"></i> Sửa</a>
                                <a href="?action=toggleStatus&id=${user.userId}" class="btn-toggle" onclick="return confirm('${user.active ? 'Khóa' : 'Mở khóa'} người dùng này?')">
                                    <i class="bi ${user.active ? 'bi-lock' : 'bi-unlock'}"></i> ${user.active ? 'Khóa' : 'Mở khóa'}
                                </a>
                                <a href="?action=delete&id=${user.userId}" class="btn-delete" onclick="return confirm('Xóa người dùng này?')"><i class="bi bi-trash"></i> Xóa</a>
                                <c:if test="${not empty employeeId}">
                                    <a href="${pageContext.request.contextPath}/admin/users?action=salary&userId=${user.userId}" class="btn-salary"><i class="bi bi-cash-stack"></i> Lương</a>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty users}">
                    <tr><td colspan="6" style="text-align:center">Không có người dùng nào.</td></c:if>
            </tbody>
        </table>
    </div>

    <!-- Phân trang -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="?page=${currentPage-1}&keyword=${keyword}&isActive=${isActiveFilter}&roleId=${roleIdFilter}">« Trước</a>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&keyword=${keyword}&isActive=${isActiveFilter}&roleId=${roleIdFilter}" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <a href="?page=${currentPage+1}&keyword=${keyword}&isActive=${isActiveFilter}&roleId=${roleIdFilter}">Sau »</a>
            </c:if>
        </div>
    </c:if>
</div>

</body>
</html>