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
    <title>Quản lý nhân viên - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/employee-list.css">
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
        <a href="${pageContext.request.contextPath}/hr/employees" class="nav-item active"><i class="bi bi-people"></i> Hồ sơ nhân viên</a>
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

<!-- ================================ MAIN CONTENT ================================ -->
<div class="main-content">
    <h1 class="page-title">Quản lý hồ sơ nhân viên</h1>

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
                <label><i class="bi bi-search"></i> Từ khóa</label>
                <input type="text" name="keyword" value="${keyword}" placeholder="Tên, số điện thoại">
            </div>
            <div class="filter-group">
                <label><i class="bi bi-building"></i> Phòng ban</label>
                <select name="deptId">
                    <option value="">Tất cả</option>
                    <c:forEach items="${departments}" var="dept">
                        <option value="${dept.deptId}" ${selectedDept == dept.deptId ? 'selected' : ''}>${dept.deptName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="filter-group">
                <label><i class="bi bi-flag"></i> Trạng thái</label>
                <select name="status">
                    <option value="">Tất cả</option>
                    <option value="active" ${statusFilter == 'active' ? 'selected' : ''}>Đang làm việc</option>
                    <option value="inactive" ${statusFilter == 'inactive' ? 'selected' : ''}>Tạm nghỉ</option>
                    <option value="resigned" ${statusFilter == 'resigned' ? 'selected' : ''}>Đã nghỉ</option>
                </select>
            </div>
            <button type="submit" class="btn-primary"><i class="bi bi-search"></i> Tìm kiếm</button>
            <a href="${pageContext.request.contextPath}/hr/employees?action=add" class="btn-add"><i class="bi bi-plus-circle"></i> Thêm nhân viên</a>
        </form>
    </div>

    <!-- Bảng danh sách nhân viên -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Họ tên</th>
                    <th>Điện thoại</th>
                    <th>Phòng ban</th>
                    <th>Chức vụ</th>
                    <th>Ngày vào làm</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${employees}" var="emp">
                    <tr>
                        <td>${emp.empId}</td>
                        <td>${emp.firstName} ${emp.lastName}</td>
                        <td>${emp.phone != null ? emp.phone : '--'}</td>
                        <td>
                            <c:forEach items="${departments}" var="dept">
                                <c:if test="${dept.deptId == emp.departmentId}">${dept.deptName}</c:if>
                            </c:forEach>
                        </td>
                        <td>
                            <c:forEach items="${positions}" var="pos">
                                <c:if test="${pos.posId == emp.positionId}">${pos.posName}</c:if>
                            </c:forEach>
                        </td>
                        <td><fmt:formatDate value="${emp.hireDate}" pattern="dd/MM/yyyy"/></td>
                        <td>
                            <span class="status-badge status-${emp.status}">
                                ${emp.status == 'active' ? 'Đang làm việc' : (emp.status == 'inactive' ? 'Tạm nghỉ' : 'Đã nghỉ')}
                            </span>
                        </td>
                        <td>
                            <div class="action-links">
                                <a href="?action=edit&id=${emp.empId}" class="btn-edit"><i class="bi bi-pencil"></i> Sửa</a>
                                <a href="?action=delete&id=${emp.empId}" onclick="return confirm('Xóa nhân viên này?')" class="btn-delete"><i class="bi bi-trash"></i> Xóa</a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty employees}">
                    <tr><td colspan="8" style="text-align:center">Không có nhân viên nào.</td></c:if>
            </tbody>
        </table>
    </div>

    <!-- Phân trang -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="?page=${currentPage-1}&keyword=${keyword}&deptId=${selectedDept}&status=${statusFilter}">« Trước</a>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&keyword=${keyword}&deptId=${selectedDept}&status=${statusFilter}" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <a href="?page=${currentPage+1}&keyword=${keyword}&deptId=${selectedDept}&status=${statusFilter}">Sau »</a>
            </c:if>
        </div>
    </c:if>
</div>

</body>
</html>