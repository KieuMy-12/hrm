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
    <title>Đề xuất tuyển dụng - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/recruitment-requests.css">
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
        <a href="${pageContext.request.contextPath}/hr/recruitment" class="nav-item"><i class="bi bi-megaphone"></i> Tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/hr/recruitment-requests" class="nav-item active"><i class="bi bi-file-earmark-plus"></i> Đề xuất tuyển dụng</a>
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
    <h1 class="page-title">Đề xuất tuyển dụng từ Manager</h1>

    <!-- Bộ lọc -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Trạng thái</label>
                <select name="status">
                    <option value="pending" ${statusFilter == 'pending' ? 'selected' : ''}>Chờ duyệt</option>
                    <option value="approved" ${statusFilter == 'approved' ? 'selected' : ''}>Đã duyệt</option>
                    <option value="rejected" ${statusFilter == 'rejected' ? 'selected' : ''}>Từ chối</option>
                    <option value="all" ${statusFilter == 'all' ? 'selected' : ''}>Tất cả</option>
                </select>
            </div>
            <button type="submit" class="btn-primary">Lọc</button>
        </form>
    </div>

    <!-- Bảng danh sách -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Người đề xuất</th>
                    <th>Vị trí</th>
                    <th>Phòng ban</th>
                    <th>Lý do</th>
                    <th>Ngày gửi</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${requests}" var="r">
                    <tr>
                        <td>${r.requestId}</td>
                        <td>${r.managerName}</td>
                        <td>${r.positionName}</td>
                        <td>${r.departmentName}</td>
                        <td>${r.reason}</td>
                        <td><fmt:formatDate value="${r.createdDate}" pattern="dd/MM/yyyy"/></td>
                        <td><span class="status-badge status-${r.status}">${r.status == 'pending' ? 'Chờ duyệt' : (r.status == 'approved' ? 'Đã duyệt' : 'Từ chối')}</span></td>
                        <td>
                            <c:if test="${r.status == 'pending'}">
                                <a href="?action=approve&id=${r.requestId}" class="btn-approve" onclick="return confirm('Duyệt đề xuất này?')"><i class="bi bi-check-lg"></i> Duyệt</a>
                                <a href="?action=reject&id=${r.requestId}" class="btn-reject" onclick="return confirm('Từ chối đề xuất này?')"><i class="bi bi-x-lg"></i> Từ chối</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty requests}">
                    <tr><td colspan="8" style="text-align:center">Không có đề xuất nào.</td></c:if>
            </tbody>
        </table>
    </div>

    <!-- Phân trang -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="?page=${currentPage-1}&status=${statusFilter}">« Trước</a>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&status=${statusFilter}" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <a href="?page=${currentPage+1}&status=${statusFilter}">Sau »</a>
            </c:if>
        </div>
    </c:if>
</div>

</body>
</html>