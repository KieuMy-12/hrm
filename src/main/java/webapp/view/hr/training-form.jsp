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
    <title>${course == null ? 'Thêm khóa học' : 'Sửa khóa học'} - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/training-form.css">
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
        <a href="${pageContext.request.contextPath}/hr/training" class="nav-item active"><i class="bi bi-mortarboard"></i> Đào tạo</a>
        <a href="${pageContext.request.contextPath}/hr/attendance" class="nav-item"><i class="bi bi-clock-history"></i> Chấm công</a>
        <a href="${pageContext.request.contextPath}/hr/payroll" class="nav-item"><i class="bi bi-cash-stack"></i> Tính lương</a>
        <a href="${pageContext.request.contextPath}/hr/report" class="nav-item"><i class="bi bi-bar-chart-line"></i> Báo cáo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <div class="form-card">
        <h2 class="form-title">${course == null ? 'Thêm khóa học mới' : 'Cập nhật khóa học'}</h2>
        <form method="post" action="${pageContext.request.contextPath}/hr/training">
            <input type="hidden" name="action" value="${course == null ? 'create' : 'update'}">
            <c:if test="${course != null}">
                <input type="hidden" name="courseId" value="${course.courseId}">
            </c:if>

            <div class="form-group">
                <label><i class="bi bi-book"></i> Tên khóa học *</label>
                <input type="text" name="courseName" value="${course.courseName}" required>
            </div>
            <div class="form-group">
                <label><i class="bi bi-file-text"></i> Mô tả</label>
                <textarea name="description" rows="3">${course.description}</textarea>
            </div>
            <div class="form-group">
                <label><i class="bi bi-calendar"></i> Ngày bắt đầu *</label>
                <input type="date" name="startDate" value="<fmt:formatDate value='${course.startDate}' pattern='yyyy-MM-dd'/>" required>
            </div>
            <div class="form-group">
                <label><i class="bi bi-calendar-check"></i> Ngày kết thúc *</label>
                <input type="date" name="endDate" value="<fmt:formatDate value='${course.endDate}' pattern='yyyy-MM-dd'/>" required>
            </div>
            <div class="form-group">
                <label><i class="bi bi-people"></i> Số lượng tối đa</label>
                <input type="number" name="maxParticipants" value="${course.maxParticipants}" min="1">
            </div>
            <div class="form-group">
                <label><i class="bi bi-flag"></i> Trạng thái</label>
                <select name="status">
                    <option value="upcoming" ${course.status == 'upcoming' ? 'selected' : ''}>Sắp diễn ra</option>
                    <option value="ongoing" ${course.status == 'ongoing' ? 'selected' : ''}>Đang diễn ra</option>
                    <option value="completed" ${course.status == 'completed' ? 'selected' : ''}>Hoàn thành</option>
                    <option value="cancelled" ${course.status == 'cancelled' ? 'selected' : ''}>Đã hủy</option>
                </select>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit"><i class="bi bi-save"></i> Lưu</button>
                <a href="${pageContext.request.contextPath}/hr/training" class="btn-cancel"><i class="bi bi-arrow-left"></i> Hủy</a>
            </div>
        </form>
    </div>
</div>

</body>
</html>