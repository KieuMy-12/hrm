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
    <title>Bảng lương - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/payroll-list.css">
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
        <a href="${pageContext.request.contextPath}/hr/payroll" class="nav-item active"><i class="bi bi-cash-stack"></i> Tính lương</a>
        <a href="${pageContext.request.contextPath}/hr/report" class="nav-item"><i class="bi bi-bar-chart-line"></i> Báo cáo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Bảng lương</h1>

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
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary">Xem</button>
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <a href="?action=calculate" class="btn-calc">+ Tính lương</a>
            </div>
        </form>
    </div>

    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>Nhân viên</th>
                    <th>Tháng/Năm</th>
                    <th>Lương cơ bản</th>
                    <th>OT</th>
                    <th>Phụ cấp</th>
                    <th>Thực lĩnh</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${payrollList}" var="p">
                    <c:set var="emp" value="${null}"/>
                    <c:forEach items="${employees}" var="e">
                        <c:if test="${e.empId == p.empId}"><c:set var="emp" value="${e}"/></c:if>
                    </c:forEach>
                    <tr>
                        <td>${emp.firstName} ${emp.lastName}</td>
                        <td>${p.month}/${p.year}</td>
                        <td><fmt:formatNumber value="${p.baseSalary}" type="currency" currencySymbol="₫"/></td>
                        <td><fmt:formatNumber value="${p.overtimePay}" type="currency" currencySymbol="₫"/></td>
                        <td><fmt:formatNumber value="${p.allowance}" type="currency" currencySymbol="₫"/></td>
                        <td><fmt:formatNumber value="${p.totalNet}" type="currency" currencySymbol="₫"/></td>
                        <td>
                            <span class="status-badge status-${p.status}">
                                ${p.status == 'draft' ? 'Nháp' : (p.status == 'approved' ? 'Đã duyệt' : 'Đã thanh toán')}
                            </span>
                        </td>
                        <td>
                            <div class="action-links">
                                <a href="?action=detail&id=${p.payrollId}" class="btn-detail">Chi tiết</a>
                                <a href="?action=edit&id=${p.payrollId}" class="btn-edit">Sửa</a>
                                <c:if test="${p.status == 'draft'}">
                                    <button onclick="approvePayroll(${p.payrollId}, this)" class="btn-approve">Duyệt</button>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty payrollList}">
                    <tr><td colspan="8" style="text-align:center">Chưa có bảng lương nào.</td></c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
function approvePayroll(payrollId, btn) {
    if (confirm('Duyệt bảng lương này? Sau khi duyệt, không thể sửa hoặc hủy.')) {
        btn.disabled = true;
        btn.innerText = 'Đang xử lý...';
        fetch('${pageContext.request.contextPath}/hr/payroll?action=approve&id=' + payrollId + '&ajax=true')
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    const row = btn.closest('tr');
                    const statusSpan = row.querySelector('.status-badge');
                    if (statusSpan) {
                        statusSpan.innerText = 'Đã duyệt';
                        statusSpan.className = 'status-badge status-approved';
                    }
                    const actionDiv = row.querySelector('.action-links');
                    if (actionDiv) {
                        actionDiv.innerHTML = '<a href="?action=detail&id=' + payrollId + '" class="btn-detail">Chi tiết</a> <span style="color:green;">(Đã duyệt)</span>';
                    }
                    alert('✅ Duyệt lương thành công!');
                } else {
                    alert('❌ Duyệt lương thất bại: ' + (data.message || 'Vui lòng thử lại'));
                    btn.disabled = false;
                    btn.innerText = 'Duyệt';
                }
            })
            .catch(error => {
                console.error('Lỗi: ', error);
                alert('❌ Lỗi kết nối, vui lòng thử lại.');
                btn.disabled = false;
                btn.innerText = 'Duyệt';
            });
    }
}
</script>

</body>
</html>