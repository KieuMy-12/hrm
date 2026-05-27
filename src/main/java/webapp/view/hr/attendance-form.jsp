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
    <title>${attendance.attId == 0 ? 'Thêm chấm công' : 'Sửa chấm công'} - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/attendance-form.css">
</head>
<body>

<!-- ================================ SIDEBAR ================================ -->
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
        <a href="${pageContext.request.contextPath}/hr/attendance" class="nav-item active"><i class="bi bi-clock-history"></i> Chấm công</a>
        <a href="${pageContext.request.contextPath}/hr/payroll" class="nav-item"><i class="bi bi-cash-stack"></i> Tính lương</a>
        <a href="${pageContext.request.contextPath}/hr/report" class="nav-item"><i class="bi bi-bar-chart-line"></i> Báo cáo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<!-- ================================ MAIN CONTENT ================================ -->
<div class="main-content">
    <div class="form-card">
        <h2 class="form-title">${attendance.attId == 0 ? 'Thêm bản ghi chấm công' : 'Cập nhật chấm công'}</h2>
        <form method="post" action="${pageContext.request.contextPath}/hr/attendance">
            <input type="hidden" name="attId" value="${attendance.attId}">
            <input type="hidden" name="empId" value="${attendance.empId}">
            <div class="form-group">
                <label><i class="bi bi-calendar"></i> Ngày làm việc *</label>
                <input type="date" name="workDate" value="${attendance.workDate}" required>
            </div>
            <div class="form-group">
                <label><i class="bi bi-clock"></i> Giờ vào (HH:MM)</label>
                <input type="time" name="checkIn" value="${attendance.checkIn}">
            </div>
            <div class="form-group">
                <label><i class="bi bi-clock-fill"></i> Giờ ra (HH:MM)</label>
                <input type="time" name="checkOut" value="${attendance.checkOut}">
            </div>
            <div class="form-group checkbox-group">
                <label>
                    <input type="checkbox" name="isLate" ${attendance.late ? 'checked' : ''}>
                    <i class="bi bi-hourglass-split"></i> Đi muộn
                </label>
            </div>
            <div class="form-group checkbox-group">
                <label>
                    <input type="checkbox" name="isAbsent" ${attendance.absent ? 'checked' : ''}>
                    <i class="bi bi-x-circle"></i> Nghỉ làm
                </label>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit"><i class="bi bi-save"></i> Lưu</button>
                <a href="${pageContext.request.contextPath}/hr/attendance" class="btn-cancel"><i class="bi bi-arrow-left"></i> Hủy</a>
            </div>
        </form>
    </div>
</div>

</body>
</html>