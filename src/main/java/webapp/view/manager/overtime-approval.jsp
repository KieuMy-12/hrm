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
    <title>Duyệt OT - Manager</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/manager/overtime-approval.css">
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
        <a href="${pageContext.request.contextPath}/manager/overtime-approval" class="nav-item active"><i class="bi bi-clock-history"></i> Duyệt OT</a>
        <a href="${pageContext.request.contextPath}/manager/kpi" class="nav-item"><i class="bi bi-bar-chart-line"></i> Đánh giá KPI</a>
        <a href="${pageContext.request.contextPath}/manager/recruitment-request" class="nav-item"><i class="bi bi-megaphone"></i> Đề xuất tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/manager/salary-increase" class="nav-item"><i class="bi bi-cash-coin"></i> Đề xuất tăng lương</a>
        <a href="${pageContext.request.contextPath}/manager/team-report" class="nav-item"><i class="bi bi-graph-up-arrow"></i> Báo cáo nhóm</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<!-- MAIN CONTENT -->
<div class="main-content">
    <h1 class="page-title">Duyệt đơn OT</h1>

    <!-- Thông báo thành công / lỗi -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success"><i class="bi bi-check-circle"></i> Đã ${param.success == 'approve' ? 'duyệt' : 'từ chối'} đơn OT thành công!</div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error"><i class="bi bi-exclamation-circle"></i> Thao tác thất bại.</div>
    </c:if>

    <!-- Bộ lọc trạng thái -->
    <form method="get" class="filter-bar">
        <div class="filter-group">
            <label>Trạng thái</label>
            <select name="status">
                <option value="pending" ${statusFilter == 'pending' ? 'selected' : ''}>Chờ duyệt</option>
                <option value="approved" ${statusFilter == 'approved' ? 'selected' : ''}>Đã duyệt</option>
                <option value="rejected" ${statusFilter == 'rejected' ? 'selected' : ''}>Từ chối</option>
                <option value="all" ${statusFilter == 'all' ? 'selected' : ''}>Tất cả</option>
            </select>
        </div>
        <button type="submit" class="btn-filter">Lọc</button>
    </form>

    <!-- Bảng danh sách đơn OT -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Nhân viên</th>
                    <th>Ngày OT</th>
                    <th>Số giờ</th>
                    <th>Lý do</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${otList}" var="otItem">
                    <tr>
                        <td>${otItem.otId}</td>
                        <td>${otItem.employeeName}</td>
                        <td><fmt:formatDate value="${otItem.otDate}" pattern="dd/MM/yyyy"/></td>
                        <td>${otItem.hours}</td>
                        <td>${otItem.reason}</td>
                        <td><span class="status-badge status-${otItem.status}">${otItem.status == 'pending' ? 'Chờ duyệt' : (otItem.status == 'approved' ? 'Đã duyệt' : 'Từ chối')}</span></td>
                        <td>
                            <c:if test="${otItem.status == 'pending'}">
                                <button onclick="openModal(${otItem.otId}, 'approve')" class="btn-approve">Duyệt</button>
                                <button onclick="openModal(${otItem.otId}, 'reject')" class="btn-reject">Từ chối</button>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty otList}">
                    <tr><td colspan="7" style="text-align:center">Không có đơn OT nào.</td></c:if>
            </tbody>
        </table>
    </div>

    <!-- Phân trang -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="?page=${currentPage-1}&status=${statusFilter}">« Trước</a>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&status=${statusFilter}" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <a href="?page=${currentPage+1}&status=${statusFilter}">Sau »</a>
            </c:if>
        </div>
    </c:if>
</div>

<!-- Modal nhập ghi chú -->
<div id="modal" class="modal">
    <div class="modal-content">
        <h3>Nhập ghi chú</h3>
        <form method="post" action="${pageContext.request.contextPath}/manager/overtime-approval">
            <input type="hidden" name="otId" id="otId">
            <input type="hidden" name="action" id="action">
            <textarea name="notes" rows="3" placeholder="Ghi chú (không bắt buộc)"></textarea>
            <div class="modal-buttons">
                <button type="button" onclick="closeModal()" class="btn-cancel-modal">Hủy</button>
                <button type="submit" class="btn-confirm-modal">Xác nhận</button>
            </div>
        </form>
    </div>
</div>

<script>
    function openModal(id, act) {
        document.getElementById('otId').value = id;
        document.getElementById('action').value = act;
        document.getElementById('modal').style.display = 'flex';
    }

    function closeModal() {
        document.getElementById('modal').style.display = 'none';
    }

    window.onclick = function(event) {
        if (event.target === document.getElementById('modal')) {
            closeModal();
        }
    };
</script>

</body>
</html>