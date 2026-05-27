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
    <title>${employee == null ? 'Thêm nhân viên' : 'Cập nhật nhân viên'} - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/employee-form.css">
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
    <div class="form-card">
        <h2 class="form-title">${employee == null ? 'Thêm nhân viên mới' : 'Cập nhật thông tin nhân viên'}</h2>
        <form method="post" action="${pageContext.request.contextPath}/hr/employees">
            <input type="hidden" name="action" value="${employee == null ? 'create' : 'update'}">
            <c:if test="${employee != null}"><input type="hidden" name="empId" value="${employee.empId}"></c:if>

            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-person-badge"></i> Họ *</label>
                    <input type="text" name="firstName" value="${employee.firstName}" required>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-person"></i> Tên *</label>
                    <input type="text" name="lastName" value="${employee.lastName}" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-envelope"></i> Email *</label>
                    <input type="email" name="email" value="${employee.email}" required>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-telephone"></i> Điện thoại</label>
                    <input type="text" name="phone" value="${employee.phone}">
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-calendar"></i> Ngày sinh</label>
                    <input type="date" name="dob" value="<fmt:formatDate value='${employee.dob}' pattern='yyyy-MM-dd'/>">
                </div>
                <div class="form-group">
                    <label><i class="bi bi-calendar-check"></i> Ngày vào làm *</label>
                    <input type="date" name="hireDate" value="<fmt:formatDate value='${employee.hireDate}' pattern='yyyy-MM-dd'/>" required>
                </div>
            </div>

            <div class="form-group">
                <label><i class="bi bi-house-door"></i> Địa chỉ</label>
                <textarea name="address" rows="2">${employee.address}</textarea>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-building"></i> Phòng ban</label>
                    <select name="departmentId">
                        <option value="">-- Chọn --</option>
                        <c:forEach items="${departments}" var="dept">
                            <option value="${dept.deptId}" ${employee.departmentId == dept.deptId ? 'selected' : ''}>${dept.deptName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-briefcase"></i> Chức vụ</label>
                    <select name="positionId">
                        <option value="">-- Chọn --</option>
                        <c:forEach items="${positions}" var="pos">
                            <option value="${pos.posId}" ${employee.positionId == pos.posId ? 'selected' : ''}>${pos.posName}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-person-check"></i> Quản lý trực tiếp</label>
                    <select name="managerId">
                        <option value="">-- Không --</option>
                        <c:forEach items="${managers}" var="mgr">
                            <option value="${mgr.empId}" ${employee.managerId == mgr.empId ? 'selected' : ''}>${mgr.firstName} ${mgr.lastName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-flag"></i> Trạng thái</label>
                    <select name="status">
                        <option value="active" ${employee.status == 'active' ? 'selected' : ''}>Đang làm việc</option>
                        <option value="inactive" ${employee.status == 'inactive' ? 'selected' : ''}>Tạm nghỉ</option>
                        <option value="resigned" ${employee.status == 'resigned' ? 'selected' : ''}>Đã nghỉ</option>
                    </select>
                </div>
            </div>

            <c:if test="${employee == null}">
                <div class="form-row">
                    <div class="form-group">
                        <label><i class="bi bi-person-circle"></i> Tên đăng nhập *</label>
                        <input type="text" name="username" required>
                    </div>
                    <div class="form-group">
                        <label><i class="bi bi-key"></i> Mật khẩu *</label>
                        <input type="password" name="password" required>
                    </div>
                </div>
            </c:if>

            <div class="form-actions">
                <button type="submit" class="btn-submit"><i class="bi bi-save"></i> Lưu</button>
                <a href="${pageContext.request.contextPath}/hr/employees" class="btn-cancel"><i class="bi bi-arrow-left"></i> Hủy</a>
            </div>
        </form>
    </div>
</div>

</body>
</html>