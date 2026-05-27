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
    <title>Đơn OT - HRM System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/overtime.css">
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
        <a href="${pageContext.request.contextPath}/employee/overtime" class="nav-item active"><i class="bi bi-clock-history"></i>Đơn OT</a>
        <a href="${pageContext.request.contextPath}/employee/salary" class="nav-item"><i class="bi bi-cash-stack"></i>Bảng lương</a>
        <a href="${pageContext.request.contextPath}/employee/training" class="nav-item"><i class="bi bi-mortarboard"></i>Đào tạo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i>Đăng xuất</a>
    </div>
</div>

<!-- Main content -->
<div class="main-content">
    <h1 class="page-title">Đơn đăng ký làm thêm giờ (OT)</h1>

    <!-- Alert -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${param.success == 'created'}"><i class="fa-regular fa-paper-plane"></i> Đã gửi đơn OT thành công!</c:when>
                <c:when test="${param.success == 'cancelled'}"><i class="fa-regular fa-paper-plane"></i> Đã hủy đơn OT.</c:when>
                <c:otherwise><i class="fa-solid fa-toggle-on"></i> Thành công!</c:otherwise>
            </c:choose>
        </div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error">
            <c:choose>
                <c:when test="${param.error == 'failed'}"><i class="bi bi-x-square"></i> Gửi đơn thất bại.</c:when>
                <c:when test="${param.error == 'invalid'}"><i class="bi bi-x-square"></i> Dữ liệu không hợp lệ.</c:when>
                <c:when test="${param.error == 'cancel_failed'}"><i class="fa-regular fa-circle-exclamation"></i> Hủy đơn thất bại.</c:when>
                <c:otherwise><i class="fa-regular fa-circle-exclamation"></i> Có lỗi xảy ra.</c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <!-- Form tạo đơn OT -->
    <div class="form-card">
        <div class="card-header toggle-form" id="toggleFormBtn">
            <i class="bi bi-file-earmark-plus-fill"></i> Đăng ký OT
            <span class="arrow"><i class="fa-regular fa-square-caret-down"></i></span>
        </div>
        <div class="card-body form-body" id="otFormBody">
            <form method="post" action="${pageContext.request.contextPath}/employee/overtime">
                <input type="hidden" name="action" value="create">
                <div class="form-group">
                    <label>Ngày OT *</label>
                    <input type="date" name="otDate" required>
                </div>
                <div class="form-group">
                    <label>Số giờ *</label>
                    <input type="number" step="0.5" name="hours" required>
                </div>
                <div class="form-group">
                    <label>Lý do</label>
                    <textarea name="reason" rows="3"></textarea>
                </div>
                <button type="submit" class="btn-submit">Gửi đơn</button>
            </form>
        </div>
    </div>

    <!-- Danh sách đơn OT -->
    <div class="list-card">
        <div class="card-header"><i class="fa-solid fa-book"></i> Danh sách OT</div>
        <div class="card-body">
            <!-- Bộ lọc -->
            <form method="get" class="filter-bar">
                <div class="filter-group">
                    <label>Trạng thái</label>
                    <select name="status">
                        <option value="">Tất cả</option>
                        <option value="pending" ${statusFilter=='pending'?'selected':''}>Chờ duyệt</option>
                        <option value="approved" ${statusFilter=='approved'?'selected':''}>Đã duyệt</option>
                        <option value="rejected" ${statusFilter=='rejected'?'selected':''}>Từ chối</option>
                    </select>
                </div>
                <div class="filter-group">
                    <label>Từ ngày</label>
                    <input type="date" name="fromDate" value="${fromDate}">
                </div>
                <div class="filter-group">
                    <label>Đến ngày</label>
                    <input type="date" name="toDate" value="${toDate}">
                </div>
                <button type="submit" class="btn-filter">Lọc</button>
            </form>

            <!-- Bảng dữ liệu -->
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Ngày OT</th>
                        <th>Số giờ</th>
                        <th>Lý do</th>
                        <th>Trạng thái</th>
                        <th>Người duyệt</th>
                        <th>Hủy</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${otList}" var="otItem">
                        <tr id="row-${otItem.otId}">
                            <td>${otItem.otId}</td>
                            <td><fmt:formatDate value="${otItem.otDate}" pattern="dd/MM/yyyy"/></td>
                            <td>${otItem.hours}</td>
                            <td>${otItem.reason}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${otItem.status == 'pending'}">
                                        <span class="status-pending">Chờ duyệt</span>
                                    </c:when>
                                    <c:when test="${otItem.status == 'approved'}">
                                        <span class="status-approved">Đã duyệt</span>
                                    </c:when>
                                    <c:when test="${otItem.status == 'rejected'}">
                                        <span class="status-rejected">Từ chối</span>
                                    </c:when>
                                    <c:otherwise>${otItem.status}</c:otherwise>
                                </c:choose>
                            </td>
                            <td>${otItem.approvedByManager}</td>
                            <td>
                                <c:if test="${otItem.status == 'pending'}">
                                    <button onclick="cancelOT(${otItem.otId})" class="btn-cancel">Hủy</button>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty otList}">
                        <tr><td colspan="7" style="text-align:center">Chưa có đơn OT nào.</td></tr>
                    </c:if>
                </tbody>
            </table>

            <!-- Phân trang -->
            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <c:if test="${currentPage > 1}">
                        <a href="?page=${currentPage-1}&status=${statusFilter}&fromDate=${fromDate}&toDate=${toDate}">« Trước</a>
                    </c:if>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <a href="?page=${i}&status=${statusFilter}&fromDate=${fromDate}&toDate=${toDate}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                    </c:forEach>
                    <c:if test="${currentPage < totalPages}">
                        <a href="?page=${currentPage+1}&status=${statusFilter}&fromDate=${fromDate}&toDate=${toDate}">Sau »</a>
                    </c:if>
                </div>
            </c:if>
        </div>
    </div>
</div>

<script>
function cancelOT(otId) {
    if (confirm('Bạn có chắc muốn hủy đơn OT này?')) {
        fetch('${pageContext.request.contextPath}/employee/overtime?action=cancel&otId=' + otId, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
        .then(response => response.redirected ? response.url : null)
        .then(url => {
            if (url && url.includes('success=cancelled')) {
                // Cập nhật giao diện
                const statusSpan = document.querySelector('#row-' + otId + ' td:nth-child(5) span');
                if (statusSpan) {
                    statusSpan.innerText = 'Đã hủy';
                    statusSpan.className = 'status-cancelled';
                }
                const btnCell = document.querySelector('#row-' + otId + ' td:last-child');
                if (btnCell) btnCell.innerHTML = '';
                alert('Hủy đơn OT thành công!');
            } else {
                alert('Hủy đơn thất bại, vui lòng thử lại.');
            }
        })
        .catch(error => {
            console.error('Lỗi:', error);
            alert('Lỗi kết nối, không thể hủy đơn.');
        });
    }
}

document.addEventListener('DOMContentLoaded', function() {
    const toggleBtn = document.getElementById('toggleFormBtn');
    const formBody = document.getElementById('otFormBody');
    if (toggleBtn && formBody) {
        toggleBtn.addEventListener('click', function() {
            formBody.classList.toggle('show');
            const arrow = toggleBtn.querySelector('.arrow');
            if (formBody.classList.contains('show')) arrow.innerHTML = '<i class="fa-regular fa-square-caret-down"></i>';
            else arrow.innerHTML = '<i class="fa-regular fa-square-caret-up"></i>';
        });
    }
});
</script>
</body>
</html>