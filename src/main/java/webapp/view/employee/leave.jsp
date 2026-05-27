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
    <title>Đơn nghỉ phép - HRM System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/leave.css">
</head>
<body>
<div class="sidebar">
    <div class="sidebar-header"><h3>HRM System</h3><p>Employee Portal</p></div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/employee/dashboard" class="nav-item"><i class="bi bi-house"></i>Dashboard</a>
        <a href="${pageContext.request.contextPath}/employee/profile" class="nav-item"><i class="bi bi-person"></i>Thông tin cá nhân</a>
        <a href="${pageContext.request.contextPath}/employee/leave" class="nav-item active"><i class="bi bi-calendar-check"></i>Đơn nghỉ phép</a>
        <a href="${pageContext.request.contextPath}/employee/overtime" class="nav-item"><i class="bi bi-clock-history"></i>Đơn OT</a>
        <a href="${pageContext.request.contextPath}/employee/salary" class="nav-item"><i class="bi bi-cash-stack"></i>Bảng lương</a>
        <a href="${pageContext.request.contextPath}/employee/training" class="nav-item"><i class="bi bi-mortarboard"></i>Đào tạo</a>
    </div>
    <div class="nav-menu logout"><a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i>Đăng xuất</a></div>
</div>
<div class="main-content">
    <h1 class="page-title">Đơn nghỉ phép</h1>

    <!-- Alert -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="fa-regular fa-paper-plane"></i> Thao tác thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="fa-regular fa-circle-exclamation"></i> Có lỗi xảy ra!</div>
    </c:if>

    <!-- Form tạo đơn -->
    <div class="form-card">
        <div class="card-header toggle-form" id="toggleLeaveFormBtn"><i class="bi bi-file-earmark-plus-fill"></i>Tạo đơn nghỉ phép mới<span class="arrow"><i class="bi bi-caret-down-square"></i></span></div>
        <div class="card-body form-body" id="leaveFormBody">
            <form method="post" action="${pageContext.request.contextPath}/employee/leave">
                <input type="hidden" name="action" value="create">
                <div class="form-group">
                    <label>Loại nghỉ *</label>
                    <select name="leaveTypeId" required>
                        <option value="">-- Chọn loại nghỉ --</option>
                        <c:forEach items="${leaveTypes}" var="typeItem">
                            <option value="${typeItem.leaveTypeId}">${typeItem.typeName}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group"><label>Từ ngày *</label><input type="date" name="startDate" required></div>
                <div class="form-group"><label>Đến ngày *</label><input type="date" name="endDate" required></div>
                <div class="form-group"><label>Số ngày *</label><input type="number" step="0.5" name="days" required></div>
                <div class="form-group"><label>Lý do</label><textarea name="reason" rows="3"></textarea></div>
                <button type="submit" class="btn-submit">Gửi đơn</button>
            </form>
        </div>
    </div>

    <!-- Danh sách đơn -->
    <div class="list-card">
        <div class="card-header"><i class="fa-solid fa-book"></i> Danh sách đơn nghỉ của bạn</div>
        <div class="card-body">
            <form method="get" class="filter-bar">
                <div class="filter-group"><label>Trạng thái</label>
                    <select name="status">
                        <option value="">Tất cả</option>
                        <option value="pending" ${statusFilter=='pending'?'selected':''}>Chờ duyệt</option>
                        <option value="approved" ${statusFilter=='approved'?'selected':''}>Đã duyệt</option>
                        <option value="rejected" ${statusFilter=='rejected'?'selected':''}>Từ chối</option>
                        <option value="cancelled" ${statusFilter=='cancelled'?'selected':''}>Đã hủy</option>
                    </select>
                </div>
                <div class="filter-group"><label>Từ ngày</label><input type="date" name="fromDate" value="${fromDate}"></div>
                <div class="filter-group"><label>Đến ngày</label><input type="date" name="toDate" value="${toDate}"></div>
                <button type="submit" class="btn-filter">Lọc</button>
            </form>
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Loại nghỉ</th>
                        <th>Từ ngày</th>
                        <th>Đến ngày</th>
                        <th>Số ngày</th>
                        <th>Lý do</th>
                        <th>Trạng thái</th>
                        <th>Hủy</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${leaveList}" var="lr">
                        <tr id="row-${lr.leaveId}">
                            <td>${lr.leaveId}</td>
                            <td>
                                <c:set var="tname" value=""/>
                                <c:forEach items="${leaveTypes}" var="typeItem">
                                    <c:if test="${typeItem.leaveTypeId == lr.leaveTypeId}">
                                        <c:set var="tname" value="${typeItem.typeName}"/>
                                    </c:if>
                                </c:forEach>
                                ${not empty tname ? tname : lr.leaveTypeId}
                            </td>
                            <td><fmt:formatDate value="${lr.startDate}" pattern="dd/MM/yyyy"/></td>
                            <td><fmt:formatDate value="${lr.endDate}" pattern="dd/MM/yyyy"/></td>
                            <td>${lr.days}</td>
                            <td>${lr.reason}</td>
                            <td><span id="status-${lr.leaveId}" class="status-${lr.status}">${lr.status == 'pending' ? 'Chờ duyệt' : (lr.status == 'approved' ? 'Đã duyệt' : (lr.status == 'rejected' ? 'Từ chối' : 'Đã hủy'))}</span></td>
                            <td>
                                <c:if test="${lr.status == 'pending'}">
                                    <button onclick="cancelLeave(${lr.leaveId})" class="btn-cancel">Hủy</button>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty leaveList}">
                        <tr><td colspan="8" style="text-align:center">Không có đơn nghỉ nào.</td></c:if>
                </tbody>
            </table>

            <!-- Phân trang -->
            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <c:if test="${currentPage > 1}">
                        <a href="?page=${currentPage-1}&status=${statusFilter}&fromDate=${fromDate}&toDate=${toDate}">«</a>
                    </c:if>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <a href="?page=${i}&status=${statusFilter}&fromDate=${fromDate}&toDate=${toDate}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                    </c:forEach>
                    <c:if test="${currentPage < totalPages}">
                        <a href="?page=${currentPage+1}&status=${statusFilter}&fromDate=${fromDate}&toDate=${toDate}">»</a>
                    </c:if>
                </div>
            </c:if>
        </div>
    </div>
</div>

<script>
function cancelLeave(leaveId) {
    if (confirm('Bạn có chắc muốn hủy đơn này?')) {
        fetch('${pageContext.request.contextPath}/employee/leave?action=cancel&leaveId=' + leaveId, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        })
        .then(response => response.redirected ? response.url : null)
        .then(url => {
            if (url && url.includes('success=cancelled')) {
                // Cập nhật giao diện
                const statusSpan = document.getElementById('status-' + leaveId);
                if (statusSpan) {
                    statusSpan.innerText = 'Đã hủy';
                    statusSpan.className = 'status-cancelled';
                }
                const btnCell = document.querySelector('#row-' + leaveId + ' td:last-child');
                if (btnCell) btnCell.innerHTML = '';
                alert('Hủy đơn thành công!');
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
    const toggleBtn = document.getElementById('toggleLeaveFormBtn');
    const formBody = document.getElementById('leaveFormBody');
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