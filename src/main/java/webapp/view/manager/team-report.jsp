<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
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
    <title>Báo cáo nhóm - Manager</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.0/dist/chart.umd.min.js"></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/team-report.css">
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
        <a href="${pageContext.request.contextPath}/manager/salary-increase" class="nav-item"><i class="bi bi-cash-coin"></i> Đề xuất tăng lương</a>
        <a href="${pageContext.request.contextPath}/manager/team-report" class="nav-item active"><i class="bi bi-graph-up-arrow"></i> Báo cáo nhóm</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Báo cáo nhóm</h1>

    <!-- Form lọc -->
    <div class="filter-card">
        <form method="get" action="${pageContext.request.contextPath}/manager/team-report" id="filterForm">
            <div class="filter-row">
                <div class="filter-group">
                    <label>Loại báo cáo</label>
                    <select name="reportType" id="reportType" onchange="toggleDateRange()">
                        <option value="month" ${param.reportType == 'month' ? 'selected' : (empty param.reportType ? 'selected' : '')}>Theo tháng</option>
                        <option value="quarter" ${param.reportType == 'quarter' ? 'selected' : ''}>Theo quý</option>
                        <option value="year" ${param.reportType == 'year' ? 'selected' : ''}>Theo năm</option>
                        <option value="custom" ${param.reportType == 'custom' ? 'selected' : ''}>Tùy chỉnh khoảng thời gian</option>
                    </select>
                </div>
                <div class="filter-group" id="monthYearGroup">
                    <label>Tháng</label>
                    <select name="month">
                        <c:forEach begin="1" end="12" var="m">
                            <option value="${m}" ${param.month == m ? 'selected' : (empty param.month && m == selectedMonth ? 'selected' : '')}>Tháng ${m}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="filter-group" id="yearGroup">
                    <label>Năm</label>
                    <select name="year">
                        <c:forEach begin="2020" end="2030" var="y">
                            <option value="${y}" ${param.year == y ? 'selected' : (empty param.year && y == selectedYear ? 'selected' : '')}>${y}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="filter-group" id="quarterGroup" style="display:none;">
                    <label>Quý</label>
                    <select name="quarter">
                        <option value="1" ${param.quarter == '1' ? 'selected' : ''}>Quý 1 (1-3)</option>
                        <option value="2" ${param.quarter == '2' ? 'selected' : ''}>Quý 2 (4-6)</option>
                        <option value="3" ${param.quarter == '3' ? 'selected' : ''}>Quý 3 (7-9)</option>
                        <option value="4" ${param.quarter == '4' ? 'selected' : ''}>Quý 4 (10-12)</option>
                    </select>
                </div>
                <div class="filter-group" id="dateRangeGroup" style="display:none;">
                    <label>Từ ngày</label>
                    <input type="date" name="fromDate" value="${param.fromDate}">
                    <label>Đến ngày</label>
                    <input type="date" name="toDate" value="${param.toDate}">
                </div>
                <div class="filter-group">
                    <label>&nbsp;</label>
                    <button type="submit" class="btn-primary">Xem báo cáo</button>
                </div>
            </div>
        </form>
        <div class="btn-export-group">
            <a href="#" onclick="exportReport('excel')" class="btn-excel"><i class="bi bi-clipboard2-data-fill"></i> Xuất Excel</a>
            <a href="#" onclick="exportReport('pdf')" class="btn-pdf"><i class="bi bi-file-earmark-bar-graph"></i> Xuất PDF</a>
        </div>
    </div>

    <!-- Thống kê tổng hợp -->
    <div class="summary-cards">
        <div class="summary-card"><h4>Số nhân viên trong nhóm</h4><div class="number">${summary.totalEmployees}</div></div>
        <div class="summary-card"><h4>KPI trung bình nhóm</h4><div class="number"><fmt:formatNumber value="${summary.avgKpiTeam}" pattern="#.##"/></div></div>
        <div class="summary-card"><h4>Tổng ngày nghỉ (có phép)</h4><div class="number"><fmt:formatNumber value="${summary.totalLeaveDays}" pattern="#"/></div></div>
        <div class="summary-card"><h4>Tổng giờ OT</h4><div class="number"><fmt:formatNumber value="${summary.totalOtHours}" pattern="#.##"/></div></div>
    </div>

    <!-- Biểu đồ -->
    <div class="chart-container">
        <canvas id="teamChart" width="400" height="200"></canvas>
    </div>

    <!-- Bảng chi tiết -->
    <div style="overflow-x: auto;">
        <table class="data-table" id="reportTable">
            <thead>
                <tr>
                    <th>Nhân viên</th>
                    <th>KPI TB</th>
                    <th>Số ngày nghỉ (đã duyệt)</th>
                    <th>Tổng giờ OT (đã duyệt)</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${teamReport}" var="emp">
                    <tr>
                        <td>${emp.fullName}</td>
                        <td><fmt:formatNumber value="${emp.avgKpi}" pattern="#.##"/></td>
                        <td>${emp.totalLeaves}</td>
                        <td>${emp.totalOtHours}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty teamReport}">
                    <tr><td colspan="4" style="text-align:center">Không có dữ liệu cho khoảng thời gian này.</td></c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
    function toggleDateRange() {
        const type = document.getElementById('reportType').value;
        document.getElementById('monthYearGroup').style.display = (type === 'month' || type === 'quarter' || type === 'year') ? 'flex' : 'none';
        document.getElementById('quarterGroup').style.display = (type === 'quarter') ? 'flex' : 'none';
        document.getElementById('dateRangeGroup').style.display = (type === 'custom') ? 'flex' : 'none';
    }

    function exportReport(format) {
        const form = document.getElementById('filterForm');
        const params = new URLSearchParams(new FormData(form)).toString();
        let url = '';
        if (format === 'excel') {
            url = '${pageContext.request.contextPath}/manager/export-excel?' + params;
        } else if (format === 'pdf') {
            url = '${pageContext.request.contextPath}/manager/export-pdf?' + params;
        }
        window.location.href = url;
    }

    window.onload = function() {
        toggleDateRange();
        // Vẽ biểu đồ
        const labels = [], kpiData = [], otData = [];
        <c:forEach items="${teamReport}" var="emp">
            labels.push('${emp.fullName}');
            kpiData.push(${emp.avgKpi != null ? emp.avgKpi : 0});
            otData.push(${emp.totalOtHours != null ? emp.totalOtHours : 0});
        </c:forEach>
        const ctx = document.getElementById('teamChart').getContext('2d');
        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [
                    { label: 'KPI trung bình (0-100)', data: kpiData, backgroundColor: 'rgba(54,162,235,0.6)', yAxisID: 'y' },
                    { label: 'Tổng giờ OT', data: otData, backgroundColor: 'rgba(255,99,132,0.6)', yAxisID: 'y1' }
                ]
            },
            options: {
                responsive: true,
                scales: {
                    y: { beginAtZero: true, title: { display: true, text: 'Điểm KPI' } },
                    y1: { position: 'right', beginAtZero: true, title: { display: true, text: 'Giờ OT' } }
                }
            }
        });
    };
</script>

</body>
</html>