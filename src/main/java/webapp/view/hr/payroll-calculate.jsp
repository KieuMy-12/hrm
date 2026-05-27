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
    <title>Tính lương hàng loạt - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/payroll-calculate.css">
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
        <a href="${pageContext.request.contextPath}/hr/recruitment-requests" class="nav-item"><i class="bi bi-file-earmark-plus"></i> Đề xuất tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/hr/training" class="nav-item"><i class="bi bi-mortarboard"></i> Đào tạo</a>
        <a href="${pageContext.request.contextPath}/hr/attendance" class="nav-item"><i class="bi bi-clock-history"></i> Chấm công</a>
        <a href="${pageContext.request.contextPath}/hr/payroll" class="nav-item active"><i class="bi bi-cash-stack"></i> Tính lương</a>
        <a href="${pageContext.request.contextPath}/hr/report" class="nav-item"><i class="bi bi-bar-chart-line"></i> Báo cáo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Tính lương hàng loạt</h1>

    <div class="form-card">
        <form method="post" action="${pageContext.request.contextPath}/hr/payroll">
            <input type="hidden" name="action" value="calculate">
            <div class="form-group">
                <label>Tháng *</label>
                <input type="number" name="month" min="1" max="12" required>
            </div>
            <div class="form-group">
                <label>Năm *</label>
                <input type="number" name="year" min="2000" required>
            </div>
            <div class="form-group">
                <label>Phòng ban (tùy chọn)</label>
                <select name="deptId">
                    <option value="">Tất cả</option>
                    <c:forEach items="${departments}" var="d">
                        <option value="${d.deptId}">${d.deptName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit">Tính lương</button>
                <a href="${pageContext.request.contextPath}/hr/payroll" class="btn-cancel">Hủy</a>
            </div>
        </form>
    </div>
</div>

</body>
</html>