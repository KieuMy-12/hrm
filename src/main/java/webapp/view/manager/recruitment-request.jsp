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
    <title>Đề xuất tuyển dụng - Manager</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/recruitment-request.css">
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
        <a href="${pageContext.request.contextPath}/manager/recruitment-request" class="nav-item active"><i class="bi bi-megaphone"></i> Đề xuất tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/manager/salary-increase" class="nav-item"><i class="bi bi-cash-coin"></i> Đề xuất tăng lương</a>
        <a href="${pageContext.request.contextPath}/manager/team-report" class="nav-item"><i class="bi bi-graph-up-arrow"></i> Báo cáo nhóm</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Đề xuất tuyển dụng</h1>

    <!-- Thông báo -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${param.success == 'created'}"><i class="bi bi-check-circle"></i> Đã gửi đề xuất tuyển dụng thành công!</c:when>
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
        <div class="toggle-header" id="toggleFormBtn">
            <span><i class="bi bi-plus-circle"></i> Tạo đề xuất tuyển dụng mới</span>
            <span class="arrow"><i class="fa-regular fa-square-caret-down"></i></span>
        </div>
        <div class="form-body" id="requestFormBody">
            <form method="post" action="${pageContext.request.contextPath}/manager/recruitment-request">
                <input type="hidden" name="action" value="create">
                <div class="form-group">
                    <label>Vị trí cần tuyển *</label>
                    <select name="positionId" required>
                        <option value="">-- Chọn chức vụ --</option>
                        <c:forEach items="${positions}" var="pos">
                            <option value="${pos.posId}">${pos.posName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label>Phòng ban *</label>
                    <select name="departmentId" required>
                        <option value="">-- Chọn phòng ban --</option>
                        <c:forEach items="${departments}" var="dept">
                            <option value="${dept.deptId}">${dept.deptName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label>Lý do tuyển dụng *</label>
                    <textarea name="reason" rows="3" required placeholder="VD: Mở rộng team, thay thế nhân viên nghỉ việc, dự án mới..."></textarea>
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
                            <th>Vị trí</th>
                            <th>Phòng ban</th>
                            <th>Lý do</th>
                            <th>Ngày gửi</th>
                            <th>Trạng thái</th>
                            <th>HR duyệt</th>
                            <th>Hủy</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${myRequests}" var="req">
                            <tr>
                                <td>${req.requestId}</td>
                                <td>
                                    <c:forEach items="${positions}" var="pos">
                                        <c:if test="${pos.posId == req.positionId}">${pos.posName}</c:if>
                                    </c:forEach>
                                </td>
                                <td>
                                    <c:forEach items="${departments}" var="dept">
                                        <c:if test="${dept.deptId == req.departmentId}">${dept.deptName}</c:if>
                                    </c:forEach>
                                </td>
                                <td>${req.reason}</td>
                                <td><fmt:formatDate value="${req.createdDate}" pattern="dd/MM/yyyy"/></td>
                                <td>
                                    <span class="status-badge status-${req.status}">
                                        ${req.status == 'pending' ? 'Chờ duyệt' : (req.status == 'approved' ? 'Đã duyệt' : 'Từ chối')}
                                    </span>
                                </td>
                                <td>
                                    <c:if test="${req.approvedByHr != null}">
                                        ${req.approvedByHr}
                                    </c:if>
                                </td>
                                <td>
                                    <c:if test="${req.status == 'pending'}">
                                        <a href="${pageContext.request.contextPath}/manager/recruitment-request?action=cancel&requestId=${req.requestId}" class="btn-cancel" onclick="return confirm('Hủy đề xuất này?')">Hủy</a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty myRequests}">
                            <tr><td colspan="8" style="text-align:center">Bạn chưa gửi đề xuất nào.</td></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const toggleBtn = document.getElementById('toggleFormBtn');
        const formBody = document.getElementById('requestFormBody');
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