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
    <title>${user == null ? 'Thêm người dùng' : 'Cập nhật người dùng'} - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/user-form.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>Admin Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="nav-item"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/admin/users" class="nav-item active"><i class="bi bi-people"></i> Quản lý người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/roles" class="nav-item"><i class="bi bi-shield-lock"></i> Quản lý vai trò</a>
        <a href="${pageContext.request.contextPath}/admin/departments" class="nav-item"><i class="bi bi-building"></i> Quản lý phòng ban</a>
        <a href="${pageContext.request.contextPath}/admin/positions" class="nav-item"><i class="bi bi-briefcase"></i> Quản lý chức vụ</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <div class="form-card">
        <h2 class="form-title">${user == null ? 'Thêm người dùng mới' : 'Cập nhật người dùng'}</h2>
        <form method="post" action="${pageContext.request.contextPath}/admin/users" id="userForm">
            <input type="hidden" name="action" value="${user == null ? 'create' : 'update'}">
            <c:if test="${user != null}">
                <input type="hidden" name="userId" value="${user.userId}">
            </c:if>

            <!-- Thông tin tài khoản -->
            <div class="section-title"><i class="bi bi-person-circle"></i> Thông tin tài khoản</div>
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-person"></i> Tên đăng nhập *</label>
                    <input type="text" name="username" value="${user.username}" required ${user != null ? 'readonly' : ''}>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-key"></i> Mật khẩu ${user == null ? '*' : '(để trống nếu không đổi)'}</label>
                    <input type="password" name="password" ${user == null ? 'required' : ''}>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-envelope"></i> Email *</label>
                    <input type="email" name="email" value="${user.email}" required>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-toggle-on"></i> Trạng thái tài khoản</label>
                    <select name="isActive">
                        <option value="true" ${user == null || user.active ? 'selected' : ''}>Hoạt động</option>
                        <option value="false" ${user != null && !user.active ? 'selected' : ''}>Khóa</option>
                    </select>
                </div>
            </div>

            <!-- Thông tin nhân viên -->
            <div class="section-title"><i class="bi bi-person-badge"></i> Thông tin nhân viên</div>
            <div class="form-row">
                <div class="form-group">
                    <label>Họ *</label>
                    <input type="text" name="firstName" value="${employee.firstName}" required>
                </div>
                <div class="form-group">
                    <label>Tên *</label>
                    <input type="text" name="lastName" value="${employee.lastName}" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-calendar"></i> Ngày sinh</label>
                    <input type="date" name="dob" value="<fmt:formatDate value='${employee.dob}' pattern='yyyy-MM-dd'/>">
                </div>
                <div class="form-group">
                    <label><i class="bi bi-telephone"></i> Điện thoại</label>
                    <input type="text" name="phone" value="${employee.phone}">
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
                    <label><i class="bi bi-calendar-check"></i> Ngày vào làm</label>
                    <input type="date" name="hireDate" value="<fmt:formatDate value='${employee.hireDate}' pattern='yyyy-MM-dd'/>">
                </div>
                <div class="form-group">
                    <label><i class="bi bi-person-check"></i> Quản lý trực tiếp</label>
                    <select name="managerId">
                        <option value="">-- Không --</option>
                        <c:forEach items="${managers}" var="mgr">
                            <option value="${mgr.empId}" ${employee.managerId == mgr.empId ? 'selected' : ''}>${mgr.firstName} ${mgr.lastName}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-cash-stack"></i> Lương cơ bản (VNĐ)</label>
                    <input type="text" name="baseSalary" class="salary-input"
                           value="<fmt:formatNumber value='${currentSalary}' pattern='#,##0' />"
                           placeholder="Ví dụ: 15,000,000">
                    <small class="text-muted">Có thể nhập số có dấu phẩy (tự động xử lý).</small>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-flag"></i> Trạng thái làm việc</label>
                    <select name="status">
                        <option value="active" ${employee.status == 'active' ? 'selected' : ''}>Đang làm việc</option>
                        <option value="inactive" ${employee.status == 'inactive' ? 'selected' : ''}>Tạm nghỉ</option>
                        <option value="resigned" ${employee.status == 'resigned' ? 'selected' : ''}>Đã nghỉ</option>
                    </select>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label><i class="bi bi-shield-lock"></i> Vai trò (chọn nhiều)</label>
                    <div class="checkbox-group">
                        <c:forEach items="${roles}" var="role">
                            <label>
                                <input type="checkbox" name="roleIds" value="${role.roleId}"
                                    <c:if test="${user != null}">
                                        <c:forEach items="${user.roles}" var="ur">
                                            ${ur.roleId == role.roleId ? 'checked' : ''}
                                        </c:forEach>
                                    </c:if>
                                > ${role.roleName}
                            </label>
                        </c:forEach>
                    </div>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn-submit"><i class="bi bi-save"></i> Lưu</button>
                <a href="${pageContext.request.contextPath}/admin/users" class="btn-cancel"><i class="bi bi-arrow-left"></i> Hủy</a>
            </div>
        </form>
    </div>
</div>

<script>
    // Xử lý trường lương: loại bỏ dấu phẩy trước khi submit
    document.getElementById('userForm').addEventListener('submit', function() {
        const salaryField = document.querySelector('input[name="baseSalary"]');
        if (salaryField) {
            let rawValue = salaryField.value.trim();
            if (rawValue !== '') {
                salaryField.value = rawValue.replace(/,/g, '');
            }
        }
    });
</script>

</body>
</html>