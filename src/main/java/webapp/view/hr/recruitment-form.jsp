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
    <title>${post == null ? 'Thêm tin tuyển dụng' : 'Cập nhật tin tuyển dụng'} - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/recruitment-form.css">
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
    <div class="form-card">
        <h2 class="form-title">${post == null ? 'Thêm tin tuyển dụng mới' : 'Cập nhật tin tuyển dụng'}</h2>
        <form method="post" action="${pageContext.request.contextPath}/hr/recruitment">
            <input type="hidden" name="action" value="${post == null ? 'create' : 'update'}">
            <c:if test="${post != null}">
                <input type="hidden" name="postId" value="${post.postId}">
            </c:if>

            <div class="form-group">
                <label><i class="bi bi-heading"></i> Tiêu đề *</label>
                <input type="text" name="title" value="${post.title}" required>
            </div>
            <div class="form-group">
                <label><i class="bi bi-file-text"></i> Mô tả công việc</label>
                <textarea name="description" rows="4">${post.description}</textarea>
            </div>
            <div class="form-group">
                <label><i class="bi bi-person-check"></i> Yêu cầu ứng viên</label>
                <textarea name="requirements" rows="4">${post.requirements}</textarea>
            </div>
            <div class="form-group">
                <label><i class="bi bi-calendar"></i> Hạn nộp hồ sơ</label>
                <input type="date" name="expiryDate" value="<fmt:formatDate value='${post.expiryDate}' pattern='yyyy-MM-dd'/>">
            </div>
            <div class="form-group">
                <label><i class="bi bi-flag"></i> Trạng thái</label>
                <select name="status">
                    <option value="draft" ${post.status == 'draft' ? 'selected' : ''}>Nháp</option>
                    <option value="open" ${post.status == 'open' ? 'selected' : (post == null ? 'selected' : '')}>Đang mở</option>
                    <option value="closed" ${post.status == 'closed' ? 'selected' : ''}>Đã đóng</option>
                </select>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-submit"><i class="bi bi-save"></i> Lưu</button>
                <a href="${pageContext.request.contextPath}/hr/recruitment" class="btn-cancel"><i class="bi bi-arrow-left"></i> Hủy</a>
            </div>
        </form>
    </div>
</div>

</body>
</html>