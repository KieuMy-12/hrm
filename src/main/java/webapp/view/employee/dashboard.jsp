<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <title>Employee Dashboard - HRM</title>
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">

    <%-- ================== GLOBAL + PAGE CSS ================== --%>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/common.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/dashboard.css">
</head>


<body>

<%-- ========== SIDEBAR ============ --%>
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM SYSTEM</h3>
        <p></p>
    </div>

    <%-- Menu  --%>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/employee/dashboard" class="nav-item active"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/employee/profile" class="nav-item"><i class="bi bi-person"></i>Thông tin cá nhân</a>
        <a href="${pageContext.request.contextPath}/employee/leave" class="nav-item"><i class="bi bi-calendar-check"></i> Đơn nghỉ phép</a>
        <a href="${pageContext.request.contextPath}/employee/overtime" class="nav-item"> <i class="bi bi-clock-history"></i>Đơn OT</a>
        <a href="${pageContext.request.contextPath}/employee/salary" class="nav-item"> <i class="bi bi-cash-stack"></i>Bảng lương</a>
        <a href="${pageContext.request.contextPath}/employee/training" class="nav-item"> <i class="bi bi-mortarboard"></i>Đào tạo</a>
    </div>

    <%-- Logout --%>
    <div class="nav-menu logout"><a href="${pageContext.request.contextPath}/logout" class="nav-item"> <i class="bi bi-box-arrow-right"></i>Đăng xuất</a></div>
</div>



<%-- ========= MAIN CONTENT =============== --%>
<div class="main-content">
    <div class="welcome-card">

        <%-- Thông tin chào người dùng --%>
        <div>
            <h2>Xin chào, ${employee.firstName} ${employee.lastName}!</h2>
            <p>Chào mừng bạn đến với hệ thống quản lý nhân sự.</p>
        </div>

        <%-- Avatar dạng chữ cái đầu --%>
        <div class="avatar">
            ${employee.firstName.charAt(0)}${employee.lastName.charAt(0)}
        </div>
    </div>

    <%-- ================== STATISTICS ================== --%>
    <div class="stats-grid">

        <%-- Thống kê đơn nghỉ phép --%>
        <div class="stat-card card-leave">
            <p class="title">Đơn nghỉ phép</p>
            <h2>${totalLeaves}</h2>
            <small>
                Pending: ${pendingLeaves} |
                Approved: ${approvedLeaves} |
                Rejected: ${rejectedLeaves}
            </small>
        </div>

        <%-- Thống kê OT --%>
        <div class="stat-card card-ot">
            <p class="title">Đơn OT</p>
            <h2>${totalOT}</h2>
            <small>
                Pending: ${pendingOT} |
                Approved: ${approvedOT}
            </small>
        </div>

        <%-- Khóa học --%>
        <div class="stat-card card-training">
            <p class="title">Khóa học</p>
            <h2>${registeredCourses}</h2>
        </div>

        <%-- Lương gần nhất --%>
        <div class="stat-card card-salary">
            <p class="title">Lương gần nhất</p>
            <h2>
                <fmt:formatNumber
                    value="${lastSalary}"
                    type="currency"
                    currencySymbol="₫"
                />
            </h2>
        </div>

    </div>

    <%-- ================== RECENT ACTIVITIES ================== --%>
    <h3 class="section-title">Hoạt động gần đây</h3>

    <div class="activity-list">

        <%-- Đơn nghỉ phép chờ duyệt --%>
        <div class="activity-item">
            <span>${pendingLeaves} đơn nghỉ phép chờ duyệt</span>
            <a href="${pageContext.request.contextPath}/employee/leave">Xem →</a>
        </div>

        <%-- Đơn OT chưa duyệt --%>
        <div class="activity-item">
            <span>${pendingOT} đơn OT chưa duyệt</span>
            <a href="${pageContext.request.contextPath}/employee/overtime">Xem →</a>
        </div>

        <%-- Khóa học đã đăng ký --%>
        <div class="activity-item">
            <span>${registeredCourses} khóa học đã đăng ký</span>
            <a href="${pageContext.request.contextPath}/employee/training">Xem →</a>
        </div>

    </div>

</div>

</body>
</html>