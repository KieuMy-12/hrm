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
    <title>HR Dashboard - HRM System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/dashboard.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>HR Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/hr/dashboard" class="nav-item active"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/hr/employees" class="nav-item"><i class="bi bi-people"></i> Hồ sơ nhân viên</a>
        <a href="${pageContext.request.contextPath}/hr/recruitment" class="nav-item"><i class="bi bi-megaphone"></i> Tuyển dụng</a>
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
    <h1 class="page-title">Dashboard HR</h1>

    <!-- Thống kê nhanh (có link) -->
    <div class="stats-grid">
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/hr/employees" class="stat-link">
                <i class="bi bi-people-fill"></i>
                <h4>Nhân viên đang làm việc</h4>
                <div class="number">${totalEmployees}</div>
            </a>
        </div>
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/hr/attendance?status=pending" class="stat-link">
                <i class="bi bi-calendar-check"></i>
                <h4>Đơn nghỉ chờ duyệt</h4>
                <div class="number">${pendingLeaves}</div>
            </a>
        </div>
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/hr/recruitment?status=open" class="stat-link">
                <i class="bi bi-megaphone-fill"></i>
                <h4>Tin tuyển dụng đang mở</h4>
                <div class="number">${openRecruitments}</div>
            </a>
        </div>
        <div class="stat-card">
            <a href="${pageContext.request.contextPath}/hr/training?status=ongoing" class="stat-link">
                <i class="bi bi-mortarboard-fill"></i>
                <h4>Khóa đào tạo đang diễn ra</h4>
                <div class="number">${ongoingTrainings}</div>
            </a>
        </div>
    </div>

    <!-- Cập nhật mới nhất -->
    <div class="recent-section">
        <!-- Nhân viên mới nhất -->
        <div class="recent-card">
            <div class="card-header">👥 Nhân viên mới nhất</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty recentEmployees}">
                        <div class="empty-message">Chưa có nhân viên mới.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${recentEmployees}" var="e">
                                <li>
                                    <a href="${pageContext.request.contextPath}/hr/employees?action=edit&id=${e.empId}">
                                        <i class="bi bi-person-badge"></i> ${e.firstName} ${e.lastName}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${e.hireDate}" pattern="dd/MM/yyyy"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/hr/employees">Xem tất cả →</a></div>
            </div>
        </div>

        <!-- Đơn nghỉ phép gần đây (chờ duyệt) -->
        <div class="recent-card">
            <div class="card-header">📋 Đơn nghỉ phép chờ duyệt</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty recentLeaveRequests}">
                        <div class="empty-message">Không có đơn nghỉ chờ duyệt.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${recentLeaveRequests}" var="lr">
                                <li>
                                    <a href="${pageContext.request.contextPath}/hr/attendance?action=edit&id=${lr.leaveId}">
                                        <i class="bi bi-calendar-day"></i> ${lr.employeeName} - ${lr.leaveTypeName}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${lr.startDate}" pattern="dd/MM/yyyy"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/hr/attendance?status=pending">Xem tất cả →</a></div>
            </div>
        </div>

        <!-- Tin tuyển dụng mới nhất -->
        <div class="recent-card">
            <div class="card-header">📢 Tin tuyển dụng mới nhất</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty recentRecruitmentPosts}">
                        <div class="empty-message">Chưa có tin tuyển dụng mới.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${recentRecruitmentPosts}" var="post">
                                <li>
                                    <a href="${pageContext.request.contextPath}/hr/recruitment?action=edit&id=${post.postId}">
                                        <i class="bi bi-megaphone"></i> ${post.title}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${post.postedDate}" pattern="dd/MM/yyyy"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/hr/recruitment">Xem tất cả →</a></div>
            </div>
        </div>

        <!-- Khóa đào tạo sắp diễn ra -->
        <div class="recent-card">
            <div class="card-header">📚 Khóa đào tạo sắp diễn ra</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty upcomingTrainings}">
                        <div class="empty-message">Không có khóa đào tạo sắp diễn ra.</div>
                    </c:when>
                    <c:otherwise>
                        <ul class="recent-list">
                            <c:forEach items="${upcomingTrainings}" var="course">
                                <li>
                                    <a href="${pageContext.request.contextPath}/hr/training?action=edit&id=${course.courseId}">
                                        <i class="bi bi-mortarboard"></i> ${course.courseName}
                                    </a>
                                    <span class="date"><fmt:formatDate value="${course.startDate}" pattern="dd/MM/yyyy"/></span>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <div class="view-all"><a href="${pageContext.request.contextPath}/hr/training?status=upcoming">Xem tất cả →</a></div>
            </div>
        </div>
    </div>
</div>

</body>
</html>