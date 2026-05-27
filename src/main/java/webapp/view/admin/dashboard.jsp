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
    <title>Admin Dashboard - HRM System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/dashboard.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>Admin Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="nav-item active"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/admin/users" class="nav-item"><i class="bi bi-people"></i> Quản lý người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/roles" class="nav-item"><i class="bi bi-shield-lock"></i> Quản lý vai trò</a>
        <a href="${pageContext.request.contextPath}/admin/departments" class="nav-item"><i class="bi bi-building"></i> Quản lý phòng ban</a>
        <a href="${pageContext.request.contextPath}/admin/positions" class="nav-item"><i class="bi bi-briefcase"></i> Quản lý chức vụ</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Dashboard Admin</h1>

    <!-- Thống kê nhanh (có link) -->
    <div class="stats-grid">
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/admin/users" class="stat-link">
                <i class="bi bi-people-fill"></i>
                <h4>Tổng người dùng</h4>
                <div class="number">${totalUsers}</div>
            </a>
        </div>
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/admin/users?status=active" class="stat-link">
                <i class="bi bi-person-check-fill"></i>
                <h4>Nhân viên đang làm việc</h4>
                <div class="number">${totalEmployees}</div>
            </a>
        </div>
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/admin/roles" class="stat-link">
                <i class="bi bi-shield-lock-fill"></i>
                <h4>Vai trò</h4>
                <div class="number">${totalRoles}</div>
            </a>
        </div>
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/admin/departments" class="stat-link">
                <i class="bi bi-building-fill"></i>
                <h4>Phòng ban</h4>
                <div class="number">${totalDepartments}</div>
            </a>
        </div>
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/admin/positions" class="stat-link">
                <i class="bi bi-briefcase-fill"></i>
                <h4>Chức vụ</h4>
                <div class="number">${totalPositions}</div>
            </a>
        </div>
    </div>

    <!-- Cập nhật mới nhất -->
    <div class="recent-section">
        <!-- Người dùng mới -->
        <div class="recent-card">
            <div class="card-header">📋 Người dùng mới nhất</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty recentUsers}">
                        <div class="empty-message">Chưa có người dùng nào.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${recentUsers}" var="u">
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/users?action=edit&id=${u.userId}">
                                        <i class="bi bi-person"></i> ${u.username} - ${u.email}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy HH:mm"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/admin/users">Xem tất cả →</a></div>
            </div>
        </div>

        <!-- Nhân viên mới -->
        <div class="recent-card">
            <div class="card-header">👥 Nhân viên mới nhất</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty recentEmployees}">
                        <div class="empty-message">Chưa có nhân viên nào.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${recentEmployees}" var="e">
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/users?action=edit&id=${e.userId}">
                                        <i class="bi bi-person-badge"></i> ${e.firstName} ${e.lastName}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${e.hireDate}" pattern="dd/MM/yyyy"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/admin/users">Xem tất cả →</a></div>
            </div>
        </div>

        <!-- Phòng ban mới -->
        <div class="recent-card">
            <div class="card-header">🏢 Phòng ban mới nhất</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty recentDepartments}">
                        <div class="empty-message">Chưa có phòng ban nào.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${recentDepartments}" var="d">
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/departments?action=edit&id=${d.deptId}">
                                        <i class="bi bi-building"></i> ${d.deptName}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${d.createdAt}" pattern="dd/MM/yyyy HH:mm"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/admin/departments">Xem tất cả →</a></div>
            </div>
        </div>

        <!-- Chức vụ mới -->
        <div class="recent-card">
            <div class="card-header">💼 Chức vụ mới nhất</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty recentPositions}">
                        <div class="empty-message">Chưa có chức vụ nào.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${recentPositions}" var="p">
                                <li>
                                    <a href="${pageContext.request.contextPath}/admin/positions?action=edit&id=${p.posId}">
                                        <i class="bi bi-briefcase"></i> ${p.posName}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${p.createdAt}" pattern="dd/MM/yyyy HH:mm"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/admin/positions">Xem tất cả →</a></div>
            </div>
        </div>
    </div>
</div>

</body>
</html>