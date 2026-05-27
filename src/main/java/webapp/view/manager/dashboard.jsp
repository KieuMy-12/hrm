<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manager Dashboard - HRM System</title>
    <!-- Font Awesome & Bootstrap Icons -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <!-- CSS của Manager -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/dashboard.css">
</head>
<body>

    <!-- Sidebar Menu Manager -->
    <div class="sidebar">
        <div class="sidebar-header">
            <h3>HRM System</h3>
            <p></p>
        </div>

        <!-- Menu chính -->
        <div class="nav-menu">
            <a href="${pageContext.request.contextPath}/manager/dashboard" class="nav-item active">
                <i class="bi bi-house"></i> Dashboard
            </a>
            <a href="${pageContext.request.contextPath}/manager/leave-approval" class="nav-item">
                <i class="bi bi-calendar-check"></i> Duyệt nghỉ phép
            </a>
            <a href="${pageContext.request.contextPath}/manager/overtime-approval" class="nav-item">
                <i class="bi bi-clock-history"></i> Duyệt OT
            </a>
            <a href="${pageContext.request.contextPath}/manager/kpi" class="nav-item">
                <i class="bi bi-bar-chart-line"></i> Đánh giá KPI
            </a>
            <a href="${pageContext.request.contextPath}/manager/recruitment-request" class="nav-item">
                <i class="bi bi-megaphone"></i> Đề xuất tuyển dụng
            </a>
            <a href="${pageContext.request.contextPath}/manager/salary-increase" class="nav-item">
                <i class="bi bi-cash-coin"></i> Đề xuất tăng lương
            </a>
            <a href="${pageContext.request.contextPath}/manager/team-report" class="nav-item">
                <i class="bi bi-graph-up-arrow"></i> Báo cáo nhóm
            </a>
        </div>

        <!-- Logout -->
        <div class="nav-menu logout">
            <a href="${pageContext.request.contextPath}/logout" class="nav-item">
                <i class="bi bi-box-arrow-right"></i> Đăng xuất
            </a>
        </div>
    </div> <!-- Kết thúc sidebar -->

    <!-- Main Content -->
    <div class="main-content">
        <h1 class="page-title">Dashboard Quản lý</h1>

        <!-- Thống kê nhanh -->
        <div class="stats-grid">
            <div class="stat-card card-employee">
                <div class="stat-title">Nhân viên trong nhóm</div>
                <div class="stat-number">${totalEmployees}</div>
                <div class="stat-link"><a href="${pageContext.request.contextPath}/manager/team-report">Xem chi tiết →</a></div>
            </div>
            <div class="stat-card card-leave">
                <div class="stat-title">Đơn nghỉ chờ duyệt</div>
                <div class="stat-number">${pendingLeaves}</div>
                <div class="stat-link"><a href="${pageContext.request.contextPath}/manager/leave-approval">Duyệt ngay →</a></div>
            </div>
            <div class="stat-card card-ot">
                <div class="stat-title">Đơn OT chờ duyệt</div>
                <div class="stat-number">${pendingOT}</div>
                <div class="stat-link"><a href="${pageContext.request.contextPath}/manager/overtime-approval">Duyệt ngay →</a></div>
            </div>
            <div class="stat-card card-request">
                <div class="stat-title">Đề xuất chờ xử lý</div>
                <div class="stat-number">${pendingRequests}</div>
                <div class="stat-link"><a href="${pageContext.request.contextPath}/manager/recruitment-request">Xem →</a></div>
            </div>
        </div>

        <!-- Danh sách đơn nghỉ gần đây -->
        <div class="recent-card">
            <div class="card-header">
                <i class="fa-regular fa-file-lines"></i> Đơn nghỉ phép gần đây
                <a href="${pageContext.request.contextPath}/manager/leave-approval">Xem tất cả</a>
            </div>
            <c:choose>
                <c:when test="${empty recentLeaves}">
                    <div style="padding: 20px; text-align: center;">Không có đơn nghỉ phép nào.</div>
                </c:when>
                <c:otherwise>
                    <table class="recent-table">
                        <thead>
                            <tr>
                                <th>Nhân viên</th>
                                <th>Từ ngày</th>
                                <th>Đến ngày</th>
                                <th>Số ngày</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${recentLeaves}" var="leave">
                                <tr>
                                    <td>${leave.employeeName}</td>
                                    <td><fmt:formatDate value="${leave.startDate}" pattern="dd/MM/yyyy"/></td>
                                    <td><fmt:formatDate value="${leave.endDate}" pattern="dd/MM/yyyy"/></td>
                                    <td>${leave.days}</td>
                                    <td><span class="status-pending">Chờ duyệt</span></td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/manager/leave-approval?leaveId=${leave.leaveId}" class="btn-approve">Duyệt</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Danh sách OT gần đây -->
        <div class="recent-card">
            <div class="card-header">
                <i class="bi bi-clock-history"></i> Đơn OT gần đây
                <a href="${pageContext.request.contextPath}/manager/overtime-approval">Xem tất cả</a>
            </div>
            <c:choose>
                <c:when test="${empty recentOT}">
                    <div style="padding: 20px; text-align: center;">Không có đơn OT nào.</div>
                </c:when>
                <c:otherwise>
                    <table class="recent-table">
                        <thead>
                            <tr>
                                <th>Nhân viên</th>
                                <th>Ngày OT</th>
                                <th>Số giờ</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${recentOT}" var="ot">
                                <tr>
                                    <td>${ot.employeeName}</td>
                                    <td><fmt:formatDate value="${ot.otDate}" pattern="dd/MM/yyyy"/></td>
                                    <td>${ot.hours}</td>
                                    <td><span class="status-pending">Chờ duyệt</span></td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/manager/overtime-approval?otId=${ot.otId}" class="btn-approve">Duyệt</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div> <!-- Kết thúc main-content -->

</body>
</html>