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
    <title>Đề xuất tăng lương - Manager</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/salary-increase.css">
</head>
<body>

<!-- Sidebar Menu Manager -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>Manager Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/manager/dashboard" class="nav-item"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/manager/leave-approval" class="nav-item"><i class="bi bi-calendar-check"></i> Duyệt nghỉ phép</a>
        <a href="${pageContext.request.contextPath}/manager/overtime-approval" class="nav-item"><i class="bi bi-clock-history"></i> Duyệt OT</a>
        <a href="${pageContext.request.contextPath}/manager/kpi" class="nav-item"><i class="bi bi-bar-chart-line"></i> Đánh giá KPI</a>
        <a href="${pageContext.request.contextPath}/manager/recruitment-request" class="nav-item"><i class="bi bi-megaphone"></i> Đề xuất tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/manager/salary-increase" class="nav-item active"><i class="bi bi-cash-coin"></i> Đề xuất tăng lương</a>
        <a href="${pageContext.request.contextPath}/manager/team-report" class="nav-item"><i class="bi bi-graph-up-arrow"></i> Báo cáo nhóm</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Đề xuất tăng lương</h1>

    <!-- Thông báo -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${param.success == 'created'}"><i class="bi bi-check-circle"></i> Đã gửi đề xuất tăng lương thành công!</c:when>
                <c:when test="${param.success == 'cancelled'}"><i class="bi bi-check-circle"></i> Đã hủy đề xuất.</c:when>
            </c:choose>
        </div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error">
            <c:choose>
                <c:when test="${param.error == 'failed'}"><i class="bi bi-exclamation-circle"></i> Gửi đề xuất thất bại.</c:when>
                <c:when test="${param.error == 'cancel_failed'}"><i class="bi bi-exclamation-circle"></i> Hủy đề xuất thất bại.</c:when>
            </c:choose>
        </div>
    </c:if>

    <!-- Form tạo đề xuất -->
    <div class="card">
        <div class="toggle-header" id="toggleSalaryForm">
            <span><i class="bi bi-plus-circle"></i> Tạo đề xuất tăng lương</span>
            <span class="arrow">▼</span>
        </div>
        <div class="form-body" id="salaryFormBody">
            <form method="post" action="${pageContext.request.contextPath}/manager/salary-increase">
                <input type="hidden" name="action" value="create">
                <div class="form-group">
                    <label>Chọn nhân viên *</label>
                    <select name="empId" required>
                        <option value="">-- Chọn nhân viên --</option>
                        <c:forEach items="${subordinates}" var="emp">
                            <option value="${emp.empId}">${emp.firstName} ${emp.lastName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label>Lương hiện tại (VNĐ) *</label>
                    <input type="number" step="100000" name="currentSalary" required placeholder="Ví dụ: 15000000">
                </div>
                <div class="form-group">
                    <label>Lương đề xuất (VNĐ) *</label>
                    <input type="number" step="100000" name="proposedSalary" required placeholder="Ví dụ: 18000000">
                </div>
                <div class="form-group">
                    <label>KPI tham khảo</label>
                    <textarea name="kpiReference" rows="2" placeholder="VD: Tháng 1/2025 đạt 92 điểm, hoàn thành xuất sắc dự án X"></textarea>
                </div>
                <button type="submit" class="btn-submit">Gửi đề xuất</button>
            </form>
        </div>
    </div>

    <!-- Danh sách đề xuất đã gửi -->
    <div class="card">
        <div class="card-header"><i class="fa-solid fa-book"></i> Danh sách đề xuất của bạn</div>
        <div class="card-body">
            <div style="overflow-x: auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nhân viên</th>
                            <th>Lương hiện tại</th>
                            <th>Lương đề xuất</th>
                            <th>KPI tham khảo</th>
                            <th>Ngày gửi</th>
                            <th>Trạng thái</th>
                            <th>HR duyệt</th>
                            <th>Hủy</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${myRequests}" var="req">
                            <tr>
                                <td>${req.reqId}</td>
                                <td>
                                    <c:forEach items="${subordinates}" var="emp">
                                        <c:if test="${emp.empId == req.empId}">${emp.firstName} ${emp.lastName}</c:if>
                                    </c:forEach>
                                </td>
                                <td><fmt:formatNumber value="${req.currentSalary}" type="currency" currencySymbol="₫" groupingUsed="true"/></td>
                                <td><fmt:formatNumber value="${req.proposedSalary}" type="currency" currencySymbol="₫" groupingUsed="true"/></td>
                                <td>${req.kpiReference}</td>
                                <td><fmt:formatDate value="${req.requestedDate}" pattern="dd/MM/yyyy"/></td>
                                <td>
                                    <span class="status-badge status-${req.status}">
                                        ${req.status == 'pending' ? 'Chờ duyệt' : (req.status == 'approved' ? 'Đã duyệt' : 'Từ chối')}
                                    </span>
                                </td>
                                <td>
                                    <c:if test="${req.approvedByHr != null}">
                                        ${req.approvedByHr}
                                    </c:if>
                                </tr>
                                <td>
                                    <c:if test="${req.status == 'pending'}">
                                        <a href="${pageContext.request.contextPath}/manager/salary-increase?action=cancel&reqId=${req.reqId}" class="btn-cancel" onclick="return confirm('Hủy đề xuất này?')">Hủy</a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty myRequests}">
                            <tr><td colspan="9" style="text-align:center">Bạn chưa gửi đề xuất nào.</td></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const toggleBtn = document.getElementById('toggleSalaryForm');
        const formBody = document.getElementById('salaryFormBody');
        if (toggleBtn && formBody) {
            toggleBtn.addEventListener('click', function() {
                formBody.classList.toggle('show');
                const arrow = toggleBtn.querySelector('.arrow');
                if (formBody.classList.contains('show')) {
                    arrow.innerHTML = '<i class="fa-regular fa-square-caret-up"></i>';
                } else {
                    arrow.innerHTML = '<i class="fa-regular fa-square-caret-down"></i>';
                }
            });
        }
    });
</script>

</body>
</html>