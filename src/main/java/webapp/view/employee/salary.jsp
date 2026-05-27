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
    <title>Bảng lương - HRM System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/salary.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p></p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/employee/dashboard" class="nav-item"><i class="bi bi-house"></i>Dashboard</a>
        <a href="${pageContext.request.contextPath}/employee/profile" class="nav-item"><i class="bi bi-person"></i>Thông tin cá nhân</a>
        <a href="${pageContext.request.contextPath}/employee/leave" class="nav-item"><i class="bi bi-calendar-check"></i>Đơn nghỉ phép</a>
        <a href="${pageContext.request.contextPath}/employee/overtime" class="nav-item"><i class="bi bi-clock-history"></i>Đơn OT</a>
        <a href="${pageContext.request.contextPath}/employee/salary" class="nav-item active"><i class="bi bi-cash-stack"></i>Bảng lương</a>
        <a href="${pageContext.request.contextPath}/employee/training" class="nav-item"><i class="bi bi-mortarboard"></i>Đào tạo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i>Đăng xuất</a>
    </div>
</div>

<!-- Main content -->
<div class="main-content">
    <h1 class="page-title">Bảng lương</h1>

    <!-- Form lọc theo tháng/năm -->
    <div class="filter-card">
        <div class="card-header"><i class="bi bi-search"></i> Tra cứu lương</div>
        <div class="card-body">
            <form method="get" class="filter-form">
                <div class="filter-group">
                    <label>Tháng</label>
                    <select name="month">
                        <option value="">-- Chọn tháng --</option>
                        <c:forEach begin="1" end="12" var="m">
                            <option value="${m}" ${selectedMonth == m ? 'selected' : ''}>Tháng ${m}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="filter-group">
                    <label>Năm</label>
                    <select name="year">
                        <option value="">-- Chọn năm --</option>
                        <c:forEach begin="2020" end="2030" var="y">
                            <option value="${y}" ${selectedYear == y ? 'selected' : ''}>${y}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="filter-group">
                    <label>&nbsp;</label>
                    <button type="submit" class="btn-filter">Xem</button>
                </div>
                <div class="filter-group">
                    <label>&nbsp;</label>
                    <a href="${pageContext.request.contextPath}/employee/salary" class="btn-reset">Xóa lọc</a>
                </div>
            </form>
        </div>
    </div>

    <!-- Hiển thị danh sách lương -->
    <div class="list-card">
        <div class="card-header"><i class="fa-regular fa-clipboard"></i> Chi tiết lương</div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty payrollList}">
                    <div class="no-data">Không tìm thấy bảng lương nào. Vui lòng chọn tháng/năm khác.</div>
                </c:when>
                <c:otherwise>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Tháng/Năm</th>
                                <th class="text-right">Lương cơ bản</th>
                                <th class="text-right">Tiền OT</th>
                                <th class="text-right">Phụ cấp</th>
                                <th class="text-right">Thưởng</th>
                                <th class="text-right">Khấu trừ</th>
                                <th class="text-right">Thực lĩnh</th>
                                <th>Trạng thái</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${payrollList}" var="payItem">
                                <tr>
                                    <td>${payItem.month}/${payItem.year}</td>
                                    <td class="text-right"><fmt:formatNumber value="${payItem.baseSalary}" type="currency" currencySymbol="₫" groupingUsed="true"/></td>
                                    <td class="text-right"><fmt:formatNumber value="${payItem.overtimePay}" type="currency" currencySymbol="₫" groupingUsed="true"/></td>
                                    <td class="text-right"><fmt:formatNumber value="${payItem.allowance}" type="currency" currencySymbol="₫" groupingUsed="true"/></td>
                                    <td class="text-right"><fmt:formatNumber value="${payItem.bonus}" type="currency" currencySymbol="₫" groupingUsed="true"/></td>
                                    <td class="text-right"><fmt:formatNumber value="${payItem.deduction}" type="currency" currencySymbol="₫" groupingUsed="true"/></td>
                                    <td class="text-right"><strong><fmt:formatNumber value="${payItem.totalNet}" type="currency" currencySymbol="₫" groupingUsed="true"/></strong></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${payItem.status == 'draft'}"><span style="color: #ffc107;">Nháp</span></c:when>
                                            <c:when test="${payItem.status == 'approved'}"><span style="color: #28a745;">Đã duyệt</span></c:when>
                                            <c:when test="${payItem.status == 'paid'}"><span style="color: #17a2b8;">Đã thanh toán</span></c:when>
                                            <c:otherwise>${payItem.status}</c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

</body>
</html>