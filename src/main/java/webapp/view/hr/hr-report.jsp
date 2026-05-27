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
    <title>Báo cáo nhân sự - HR</title>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/hr-report.css">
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
        <a href="${pageContext.request.contextPath}/hr/training" class="nav-item"><i class="bi bi-mortarboard"></i> Đào tạo</a>
        <a href="${pageContext.request.contextPath}/hr/attendance" class="nav-item"><i class="bi bi-clock-history"></i> Chấm công</a>
        <a href="${pageContext.request.contextPath}/hr/payroll" class="nav-item"><i class="bi bi-cash-stack"></i> Tính lương</a>
        <a href="${pageContext.request.contextPath}/hr/report" class="nav-item active"><i class="bi bi-bar-chart-line"></i> Báo cáo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Báo cáo nhân sự</h1>

    <!-- Bộ lọc -->
    <div class="filter-card">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Tháng</label>
                <input type="number" name="month" value="${selectedMonth}" min="1" max="12">
            </div>
            <div class="filter-group">
                <label>Năm</label>
                <input type="number" name="year" value="${selectedYear}" min="2020">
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
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary">Xem báo cáo</button>
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <a href="?format=excel&month=${selectedMonth}&year=${selectedYear}&deptId=${selectedDept}" class="btn-excel"><i class="bi bi-clipboard2-data-fill"></i> Xuất Excel</a>
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <a href="?format=pdf&month=${selectedMonth}&year=${selectedYear}&deptId=${selectedDept}" class="btn-pdf"><i class="bi bi-file-earmark-bar-graph"></i> Xuất PDF</a>
            </div>
        </form>
    </div>

    <!-- Thống kê tổng hợp -->
    <div class="summary-cards">
        <div class="summary-card">
            <h4>Tổng nhân viên</h4>
            <div class="number">${summary.totalEmployees}</div>
        </div>
        <div class="summary-card">
            <h4>KPI trung bình</h4>
            <div class="number"><fmt:formatNumber value="${summary.avgKpiAll}" pattern="#.##"/></div>
        </div>
        <div class="summary-card">
            <h4>Tổng ngày nghỉ</h4>
            <div class="number"><fmt:formatNumber value="${summary.totalLeaveDays}" pattern="#"/></div>
        </div>
        <div class="summary-card">
            <h4>Tổng giờ OT</h4>
            <div class="number"><fmt:formatNumber value="${summary.totalOtHours}" pattern="#.##"/></div>
        </div>
        <div class="summary-card">
            <h4>Tổng chi lương</h4>
            <div class="number"><fmt:formatNumber value="${summary.totalSalaryCost}" type="currency" currencySymbol="₫"/></div>
        </div>
    </div>

    <!-- Biểu đồ -->
    <div class="chart-container">
        <canvas id="kpiChart" width="400" height="200"></canvas>
    </div>

    <!-- Bảng chi tiết -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Nhân viên</th>
                    <th>Phòng ban</th>
                    <th>Chức vụ</th>
                    <th>KPI TB</th>
                    <th>Số ngày nghỉ</th>
                    <th>Tổng OT</th>
                    <th>Thực lĩnh</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${reportData}" var="row">
                    <tr>
                        <td>${row.fullName}</td>
                        <td>${row.department}</td>
                        <td>${row.position}</td>
                        <td><fmt:formatNumber value="${row.avgKpi}" pattern="#.##"/></td>
                        <td>${row.totalLeaves}</td>
                        <td>${row.totalOtHours}</td>
                        <td><fmt:formatNumber value="${row.totalNetSalary}" type="currency" currencySymbol="₫"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty reportData}">
                    <tr><td colspan="7" style="text-align:center">Không có dữ liệu báo cáo.</td></c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
    const labels = [];
    const kpiData = [];
    <c:forEach items="${reportData}" var="row">
        labels.push('${row.fullName}');
        kpiData.push(${row.avgKpi != null ? row.avgKpi : 0});
    </c:forEach>
    new Chart(document.getElementById('kpiChart'), {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'KPI trung bình',
                data: kpiData,
                backgroundColor: 'rgba(54, 162, 235, 0.6)',
                borderColor: 'rgba(54, 162, 235, 1)',
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: true,
            scales: {
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: 'Điểm KPI'
                    }
                }
            }
        }
    });
</script>

</body>
</html>