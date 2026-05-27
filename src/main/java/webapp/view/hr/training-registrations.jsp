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
    <title>Quản lý đăng ký khóa học - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/training-registrations.css">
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
    <a href="${pageContext.request.contextPath}/hr/training" class="btn-back"><i class="bi bi-arrow-left"></i> Quay lại danh sách khóa học</a>
    <h1 class="page-title">Quản lý đăng ký: ${course.courseName}</h1>

    <!-- Thông báo -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-circle"></i> Cập nhật trạng thái thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="bi bi-exclamation-circle"></i> Có lỗi xảy ra, vui lòng thử lại.</div>
    </c:if>

    <!-- Bảng danh sách -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Nhân viên</th>
                    <th>Ngày đăng ký</th>
                    <th>Trạng thái</th>
                    <th>Ngày hoàn thành</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${registrations}" var="reg">
                    <tr>
                        <td>${reg.reg_id}</td>
                        <td>${reg.employeeName}</td>
                        <td><fmt:formatDate value="${reg.registration_date}" pattern="dd/MM/yyyy"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${reg.completion_status}">
                                    <span class="status-badge status-completed"><i class="bi bi-check-circle-fill"></i> Hoàn thành</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="status-badge status-pending"><i class="bi bi-clock-history"></i> Đang học</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:if test="${reg.completion_date != null}">
                                <fmt:formatDate value="${reg.completion_date}" pattern="dd/MM/yyyy"/>
                            </c:if>
                        </td>
                        <td>
                            <c:if test="${!reg.completion_status}">
                                <a href="${pageContext.request.contextPath}/hr/training?action=updateStatus&regId=${reg.reg_id}&courseId=${course.courseId}&completed=true"
                                   class="btn-update" onclick="return confirm('Đánh dấu nhân viên này đã hoàn thành khóa học?')">
                                    <i class="bi bi-check-lg"></i> Hoàn thành
                                </a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty registrations}">
                    <tr><td colspan="6" style="text-align:center">Chưa có nhân viên nào đăng ký khóa học này.</td></c:if>
            </tbody>
        </table>
    </div>
</div>

</body>
</html>