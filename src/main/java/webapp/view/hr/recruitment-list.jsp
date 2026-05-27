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
    <title>Quản lý tuyển dụng - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/recruitment-list.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>HR Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/hr/dashboard" class="nav-item"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/hr/employees" class="nav-item"><i class="bi bi-people"></i> Hồ sơ nhân viên</a>
        <a href="${pageContext.request.contextPath}/hr/recruitment" class="nav-item active"><i class="bi bi-megaphone"></i> Tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/hr/recruitment-requests" class="nav-item"><i class="bi bi-file-earmark-plus"></i> Đề xuất tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/hr/training" class="nav-item"><i class="bi bi-mortarboard"></i> Đào tạo</a>
        <a href="${pageContext.request.contextPath}/hr/attendance" class="nav-item"><i class="bi bi-clock-history"></i> Chấm công</a>
        <a href="${pageContext.request.contextPath}/hr/payroll" class="nav-item"><i class="bi bi-cash-stack"></i> Tính lương</a>
        <a href="${pageContext.request.contextPath}/hr/report" class="nav-item"><i class="bi bi-bar-chart-line"></i> Báo cáo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Quản lý tin tuyển dụng</h1>

    <!-- Bộ lọc -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Trạng thái</label>
                <select name="status">
                    <option value="">Tất cả</option>
                    <option value="open" ${statusFilter == 'open' ? 'selected' : ''}>Đang mở</option>
                    <option value="closed" ${statusFilter == 'closed' ? 'selected' : ''}>Đã đóng</option>
                    <option value="draft" ${statusFilter == 'draft' ? 'selected' : ''}>Nháp</option>
                </select>
            </div>
            <div class="filter-group">
                <label>Từ khóa</label>
                <input type="text" name="keyword" value="${keyword}" placeholder="Tiêu đề">
            </div>
            <button type="submit" class="btn-primary">Lọc</button>
            <a href="${pageContext.request.contextPath}/hr/recruitment?action=add" class="btn-add">+ Thêm tin</a>
        </form>
    </div>

    <!-- Bảng danh sách -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Tiêu đề</th>
                    <th>Mô tả</th>
                    <th>Ngày đăng</th>
                    <th>Hạn nộp</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${posts}" var="p">
                    <tr>
                        <td>${p.postId}</td>
                        <td>${p.title}</td>
                        <td>${p.description}</td>
                        <td><fmt:formatDate value="${p.postedDate}" pattern="dd/MM/yyyy"/></td>
                        <td><fmt:formatDate value="${p.expiryDate}" pattern="dd/MM/yyyy"/></td>
                        <td><span class="status-badge status-${p.status}">${p.status == 'open' ? 'Đang mở' : (p.status == 'closed' ? 'Đã đóng' : 'Nháp')}</span></td>
                        <td>
                            <div class="action-links">
                                <a href="?action=edit&id=${p.postId}"><i class="bi bi-pencil"></i> Sửa</a>
                                <a href="?action=delete&id=${p.postId}" onclick="return confirm('Xóa tin này?')"><i class="bi bi-trash"></i> Xóa</a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty posts}">
                    <tr><td colspan="7" style="text-align:center">Không có tin tuyển dụng.</td></c:if>
            </tbody>
        </table>
    </div>

    <!-- Phân trang -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="?page=${currentPage-1}&status=${statusFilter}&keyword=${keyword}">« Trước</a>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&status=${statusFilter}&keyword=${keyword}" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <a href="?page=${currentPage+1}&status=${statusFilter}&keyword=${keyword}">Sau »</a>
            </c:if>
        </div>
    </c:if>
</div>

</body>
</html>