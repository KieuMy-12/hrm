<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Chi tiết khóa học</title>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <!-- Link CSS -->
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/common.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/training-detail.css">
</head>
<body>
<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p></p>
    </div>
    <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/employee/dashboard" class="nav-item active"><i class="bi bi-house"></i>Dashboard</a>
            <a href="${pageContext.request.contextPath}/employee/profile" class="nav-item"><i class="bi bi-person"></i>Thông tin cá nhân</a>
            <a href="${pageContext.request.contextPath}/employee/leave" class="nav-item"><i class="bi bi-calendar-check"></i>Đơn nghỉ phép</a>
            <a href="${pageContext.request.contextPath}/employee/overtime" class="nav-item"> <i class="bi bi-clock-history"></i>Đơn OT</a>
            <a href="${pageContext.request.contextPath}/employee/salary" class="nav-item"> <i class="bi bi-cash-stack"></i>Bảng lương</a>
            <a href="${pageContext.request.contextPath}/employee/training" class="nav-item"> <i class="bi bi-mortarboard"></i>Đào tạo</a>
        </div>

        <%-- Logout --%>
        <div class="nav-menu logout"><a href="${pageContext.request.contextPath}/logout" class="nav-item"> <i class="bi bi-box-arrow-right"></i>Đăng xuất</a></div>
    </div>

<div class="main-content">
    <a href="${pageContext.request.contextPath}/employee/training" class="btn-back">← Quay lại danh sách</a>
    <h1 class="page-title">${course.courseName}</h1>
    <div class="course-info">
        <p><strong>Mô tả:</strong> ${course.description}</p>
        <p><strong>Thời gian:</strong> <fmt:formatDate value="${course.startDate}" pattern="dd/MM/yyyy"/> - <fmt:formatDate value="${course.endDate}" pattern="dd/MM/yyyy"/></p>
        <p><strong>Số lượng tối đa:</strong> ${course.maxParticipants}</p>
        <p><strong>Trạng thái:</strong>
            <c:choose>
                <c:when test="${course.status == 'upcoming'}">Sắp diễn ra</c:when>
                <c:when test="${course.status == 'ongoing'}">Đang diễn ra</c:when>
                <c:when test="${course.status == 'completed'}">Hoàn thành</c:when>
                <c:otherwise>Đã hủy</c:otherwise>
            </c:choose>
        </p>
    </div>
    <h2><i class="fa-regular fa-folder-open"></i> Tài liệu khóa học</h2>
    <c:forEach items="${materials}" var="m">
        <div class="material-card">
            <div class="material-name"><i class="fa-regular fa-file-lines"></i> ${m.materialName}</div>
            <div class="material-link">
                <c:choose>
                    <c:when test="${m.materialType == 'file'}">
                        <a href="${pageContext.request.contextPath}/${m.filePath}" download class="btn-download">Tải xuống</a>
                    </c:when>
                    <c:when test="${m.materialType == 'image'}">
                        <img src="${m.imageUrl}" alt="${m.materialName}" />
                    </c:when>
                    <c:when test="${m.materialType == 'video'}">
                        <video controls><source src="${m.videoUrl}"></video>
                    </c:when>
                    <c:when test="${m.materialType == 'link'}">
                        <a href="${m.externalLink}" target="_blank">Mở link</a>
                    </c:when>
                </c:choose>
            </div>
        </div>
    </c:forEach>
    <c:if test="${empty materials}"><p>Không có tài liệu nào cho khóa học này.</p></c:if>
</div>
</body>
</html>