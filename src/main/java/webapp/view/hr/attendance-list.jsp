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
    <title>Chấm công - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/attendance-list.css">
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
    <h1 class="page-title">Chấm công</h1>

    <!-- Thông báo -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-circle"></i> Thao tác thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="bi bi-exclamation-circle"></i> Có lỗi xảy ra!</div>
    </c:if>

    <!-- Bộ lọc -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Tháng</label>
                <input type="number" name="month" value="${selectedMonth}" min="1" max="12">
            </div>
            <div class="filter-group">
                <label>Năm</label>
                <input type="number" name="year" value="${selectedYear}" min="2000">
            </div>
            <div class="filter-group">
                <label>Phòng ban</label>
                <select name="deptId">
                    <option value="">Tất cả</option>
                    <c:forEach items="${departments}" var="d">
                        <option value="${d.deptId}" ${selectedDept == d.deptId ? 'selected' : ''}>${d.deptName}</option>
                    </c:forEach>
                </select>
            </div>
            <button type="submit" class="btn-primary">Xem</button>
        </form>
    </div>

    <!-- Bảng chấm công -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Nhân viên</th>
                    <th>Ngày</th>
                    <th>Giờ vào</th>
                    <th>Giờ ra</th>
                    <th>Đi muộn</th>
                    <th>Nghỉ</th>
                    <th>Số giờ làm</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${attendanceList}" var="att">
                    <c:set var="emp" value="${null}"/>
                    <c:forEach items="${employees}" var="e">
                        <c:if test="${e.empId == att.empId}">
                            <c:set var="emp" value="${e}"/>
                        </c:if>
                    </c:forEach>
                    <tr class="${att.absent ? 'row-absent' : (att.late ? 'row-late' : '')}">
                        <td>${emp.firstName} ${emp.lastName}</td>
                        <td><fmt:formatDate value="${att.workDate}" pattern="dd/MM/yyyy"/></td>
                        <td>${att.checkIn != null ? att.checkIn : '--:--'}</td>
                        <td>${att.checkOut != null ? att.checkOut : '--:--'}</td>
                        <td><c:if test="${att.late}"><span class="badge-late">✔ Muộn</span></c:if></td>
                        <td><c:if test="${att.absent}"><span class="badge-absent">✔ Nghỉ</span></c:if></td>
                        <td>${att.actualWorkingHours} giờ</td>
                        <td class="action-links">
                            <a href="?action=edit&attId=${att.attId}&empId=${att.empId}&workDate=${att.workDate}" class="btn-edit"><i class="bi bi-pencil"></i> Sửa</a>
                            <a href="?action=delete&attId=${att.attId}" onclick="return confirm('Xóa bản ghi này?')" class="btn-delete"><i class="bi bi-trash"></i> Xóa</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty attendanceList}">
                    <tr><td colspan="8" style="text-align:center">Không có dữ liệu chấm công.</td></c:if>
            </tbody>
        </table>
    </div>
</div>

</body>
</html>