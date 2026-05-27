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
    <title>Chi tiết bảng lương - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/payroll-detail.css">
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
    <h1 class="page-title">Chi tiết bảng lương</h1>
    <div class="detail-card">
        <div class="detail-row">
            <div class="detail-label">Nhân viên:</div>
            <div class="detail-value">${employee.firstName} ${employee.lastName}</div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Tháng/Năm:</div>
            <div class="detail-value">${payroll.month}/${payroll.year}</div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Lương cơ bản:</div>
            <div class="detail-value"><fmt:formatNumber value="${payroll.baseSalary}" type="currency" currencySymbol="₫"/></div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Tiền OT:</div>
            <div class="detail-value"><fmt:formatNumber value="${payroll.overtimePay}" type="currency" currencySymbol="₫"/></div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Phụ cấp:</div>
            <div class="detail-value"><fmt:formatNumber value="${payroll.allowance}" type="currency" currencySymbol="₫"/></div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Thưởng:</div>
            <div class="detail-value"><fmt:formatNumber value="${payroll.bonus}" type="currency" currencySymbol="₫"/></div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Khấu trừ:</div>
            <div class="detail-value"><fmt:formatNumber value="${payroll.deduction}" type="currency" currencySymbol="₫"/></div>
        </div>
        <div class="detail-row total-row">
            <div class="detail-label">Thực lĩnh:</div>
            <div class="detail-value"><strong><fmt:formatNumber value="${payroll.totalNet}" type="currency" currencySymbol="₫"/></strong></div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Trạng thái:</div>
            <div class="detail-value">
                <span class="status-badge status-${payroll.status}">
                    ${payroll.status == 'draft' ? 'Nháp' : (payroll.status == 'approved' ? 'Đã duyệt' : 'Đã thanh toán')}
                </span>
            </div>
        </div>
        <div class="detail-row">
            <div class="detail-label">Ngày tính:</div>
            <div class="detail-value"><fmt:formatDate value="${payroll.calculatedDate}" pattern="dd/MM/yyyy"/></div>
        </div>
        <a href="${pageContext.request.contextPath}/hr/payroll" class="btn-back"><i class="bi bi-arrow-left"></i> Quay lại danh sách</a>
    </div>
</div>

</body>
</html>