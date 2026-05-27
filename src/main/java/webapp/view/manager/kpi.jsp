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
    <title>Đánh giá KPI - Manager</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/kpi.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>Manager Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/manager/dashboard" class="nav-item"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/manager/leave-approval" class="nav-item"><i class="bi bi-calendar-check"></i> Duyệt nghỉ phép</a>
        <a href="${pageContext.request.contextPath}/manager/overtime-approval" class="nav-item"><i class="bi bi-clock-history"></i> Duyệt OT</a>
        <a href="${pageContext.request.contextPath}/manager/kpi" class="nav-item active"><i class="bi bi-bar-chart-line"></i> Đánh giá KPI</a>
        <a href="${pageContext.request.contextPath}/manager/recruitment-request" class="nav-item"><i class="bi bi-megaphone"></i> Đề xuất tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/manager/salary-increase" class="nav-item"><i class="bi bi-cash-coin"></i> Đề xuất tăng lương</a>
        <a href="${pageContext.request.contextPath}/manager/team-report" class="nav-item"><i class="bi bi-graph-up-arrow"></i> Báo cáo nhóm</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Đánh giá KPI</h1>

    <!-- Alert -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-circle"></i> Đã lưu đánh giá KPI thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="bi bi-exclamation-circle"></i> Lưu đánh giá thất bại. Vui lòng thử lại.</div>
    </c:if>

    <!-- Form -->
    <div class="card">
        <div class="toggle-header" id="toggleKpiForm">
            <span><i class="bi bi-plus-circle"></i> Chấm điểm KPI cho nhân viên</span>
            <span class="arrow"><i class="fa-regular fa-square-caret-down"></i></span>
        </div>
        <div class="form-body" id="kpiFormBody">
            <form method="post" action="${pageContext.request.contextPath}/manager/kpi">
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
                    <label>Tháng *</label>
                    <input type="number" name="month" min="1" max="12" required placeholder="VD: 3">
                </div>
                <div class="form-group">
                    <label>Năm *</label>
                    <input type="number" name="year" min="2020" max="2030" required placeholder="VD: 2025">
                </div>
                <div class="form-group">
                    <label>Điểm số (0 - 100) *</label>
                    <input type="number" step="0.01" name="score" min="0" max="100" required placeholder="VD: 85.5">
                </div>
                <div class="form-group">
                    <label>Nhận xét / Góp ý</label>
                    <textarea name="comments" rows="3" placeholder="Nhập nhận xét..."></textarea>
                </div>
                <button type="submit" class="btn-submit">Lưu đánh giá</button>
            </form>
        </div>
    </div>

    <!-- Danh sách KPI -->
    <div class="card">
        <div class="card-header"><i class="fa-solid fa-book"></i> Danh sách KPI đã đánh giá</div>
        <div class="card-body">
            <form method="get" class="filter-bar">
                <div class="filter-group">
                    <label>Tháng</label>
                    <input type="number" name="month" min="1" max="12" value="${selectedMonth}" placeholder="Tháng">
                </div>
                <div class="filter-group">
                    <label>Năm</label>
                    <input type="number" name="year" min="2020" value="${selectedYear}" placeholder="Năm">
                </div>
                <button type="submit" class="btn-filter">Lọc</button>
                <a href="${pageContext.request.contextPath}/manager/kpi" class="btn-reset">Xóa lọc</a>
            </form>

            <div style="overflow-x: auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Nhân viên</th>
                            <th>Tháng/Năm</th>
                            <th>Điểm</th>
                            <th>Nhận xét</th>
                            <th>Ngày đánh giá</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${kpiList}" var="kpiItem">
                            <tr>
                                <td>
                                    <c:forEach items="${subordinates}" var="emp">
                                        <c:if test="${emp.empId == kpiItem.empId}">
                                            ${emp.firstName} ${emp.lastName}
                                        </c:if>
                                    </c:forEach>
                                </td>
                                <td>${kpiItem.month}/${kpiItem.year}</td>
                                <td>${kpiItem.score}</td>
                                <td>${kpiItem.comments}</td>
                                <td><fmt:formatDate value="${kpiItem.createdDate}" pattern="dd/MM/yyyy"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty kpiList}">
                            <tr><td colspan="5" style="text-align: center;">Chưa có đánh giá nào.</td></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const toggleBtn = document.getElementById('toggleKpiForm');
        const formBody = document.getElementById('kpiFormBody');
        if (toggleBtn && formBody) {
            toggleBtn.addEventListener('click', function() {
                formBody.classList.toggle('show');
                const arrow = toggleBtn.querySelector('.arrow');
                if (formBody.classList.contains('show')) {
                    arrow.innerHTML = '<i class="fa-regular fa-square-caret-down"></i>';
                } else {
                    arrow.innerHTML = '<i class="fa-regular fa-square-caret-up"></i>';
                }
            });
        }
    });
</script>

</body>
</html>