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
    <title>Thông tin cá nhân - HRM System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/profile.css">
</head>
<body>

<!-- SIDEBAR -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p></p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/employee/dashboard" class="nav-item"><i class="bi bi-house"></i>Dashboard</a>
        <a href="${pageContext.request.contextPath}/employee/profile" class="nav-item active"><i class="bi bi-person"></i>Thông tin cá nhân</a>
        <a href="${pageContext.request.contextPath}/employee/leave" class="nav-item"><i class="bi bi-calendar-check"></i>Đơn nghỉ phép</a>
        <a href="${pageContext.request.contextPath}/employee/overtime" class="nav-item"><i class="bi bi-clock-history"></i>Đơn OT</a>
        <a href="${pageContext.request.contextPath}/employee/salary" class="nav-item"><i class="bi bi-cash-stack"></i>Bảng lương</a>
        <a href="${pageContext.request.contextPath}/employee/training" class="nav-item"><i class="bi bi-mortarboard"></i>Đào tạo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i>Đăng xuất</a>
    </div>
</div>

<!-- MAIN CONTENT -->
<div class="main-content">
    <h1 class="page-title">Thông tin cá nhân</h1>

    <!-- ALERT -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-square"></i> Cập nhật thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="bi bi-x-square"></i> Cập nhật thất bại!</div>
    </c:if>

    <!-- PROFILE CARD -->
    <div class="profile-card">
        <!-- HEADER -->
        <div class="profile-header">
            <div class="avatar-large">
                ${employee.firstName.charAt(0)}${employee.lastName.charAt(0)}
            </div>
            <div class="profile-header-info">
                <h2>${employee.firstName} ${employee.lastName}</h2>
                <p>Mã nhân viên: ${employee.empId}</p>
            </div>
        </div>

        <!-- BODY -->
        <div class="profile-body">
            <!-- INFO ROWS -->
            <div class="info-row">
                <div class="info-label">Email:</div>
                <div class="info-value">${sessionScope.loggedUser.email}</div>
            </div>
            <div class="info-row">
                <div class="info-label">Ngày sinh:</div>
                <div class="info-value">
                    <fmt:formatDate value="${employee.dob}" pattern="dd/MM/yyyy"/>
                </div>
            </div>
            <div class="info-row">
                <div class="info-label">Ngày vào làm:</div>
                <div class="info-value">
                    <fmt:formatDate value="${employee.hireDate}" pattern="dd/MM/yyyy"/>
                </div>
            </div>
            <div class="info-row">
                <div class="info-label">Phòng ban:</div>
                <div class="info-value">${departmentName}</div>
            </div>
            <div class="info-row">
                <div class="info-label">Chức vụ:</div>
                <div class="info-value">${positionName}</div>
            </div>

            <!-- FORM UPDATE -->
            <form method="post" action="${pageContext.request.contextPath}/employee/profile" class="form-update">
                <div class="form-group">
                    <label>Số điện thoại</label>
                    <input type="text" name="phone" value="${employee.phone}">
                </div>
                <div class="form-group">
                    <label>Địa chỉ</label>
                    <textarea name="address">${employee.address}</textarea>
                </div>
                <button type="submit" class="btn-update">Cập nhật</button>
            </form>
        </div>
    </div>
</div>

</body>
</html>