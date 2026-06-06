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
    <title>Quản lý chức vụ - Admin</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin/position-list.css">
    <style>
        /* Alert styles (nếu chưa có trong common.css) */
        .alert {
            padding: 12px 20px;
            margin-bottom: 20px;
            border-radius: 4px;
            font-size: 14px;
        }
        .alert-success {
            background-color: #d4edda;
            color: #155724;
            border-left: 4px solid #28a745;
        }
        .alert-danger {
            background-color: #f8d7da;
            color: #721c24;
            border-left: 4px solid #dc3545;
        }
        .alert-warning {
            background-color: #fff3cd;
            color: #856404;
            border-left: 4px solid #ffc107;
        }
        .btn-delete {
            background: none;
            border: none;
            color: #dc3545;
            cursor: pointer;
            padding: 0;
            font-size: 0.9rem;
        }
        .btn-delete:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p></p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="nav-item"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/admin/users" class="nav-item"><i class="bi bi-people"></i> Quản lý người dùng</a>
        <a href="${pageContext.request.contextPath}/admin/roles" class="nav-item"><i class="bi bi-people"></i> Quản lý vai trò</a>
        <a href="${pageContext.request.contextPath}/admin/departments" class="nav-item"><i class="bi bi-building"></i> Quản lý phòng ban</a>
        <a href="${pageContext.request.contextPath}/admin/positions" class="nav-item active"><i class="bi bi-briefcase"></i> Quản lý chức vụ</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Quản lý chức vụ</h1>

    <!-- Hiển thị thông báo thành công -->
    <c:if test="${param.success != null}">
        <c:choose>
            <c:when test="${param.success == 'created'}">
                <div class="alert alert-success"><i class="bi bi-check-circle"></i> Thêm chức vụ thành công!</div>
            </c:when>
            <c:when test="${param.success == 'updated'}">
                <div class="alert alert-success"><i class="bi bi-check-circle"></i> Cập nhật chức vụ thành công!</div>
            </c:when>
            <c:when test="${param.success == 'deleted'}">
                <div class="alert alert-success"><i class="bi bi-check-circle"></i> Xóa chức vụ thành công!</div>
            </c:when>
        </c:choose>
    </c:if>

    <!-- Hiển thị thông báo lỗi -->
    <c:if test="${param.error != null}">
        <c:choose>
            <c:when test="${param.error == 'has_employees'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Không thể xóa chức vụ vì còn nhân viên thuộc chức vụ này!</div>
            </c:when>
            <c:when test="${param.error == 'referenced_by_recruitment'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Không thể xóa chức vụ vì có yêu cầu tuyển dụng đang sử dụng. Hãy xóa hoặc cập nhật các yêu cầu tuyển dụng trước.</div>
            </c:when>
            <c:when test="${param.error == 'delete_get_not_allowed'}">
                <div class="alert alert-warning"><i class="bi bi-exclamation-triangle"></i> Phương thức xóa không hợp lệ. Vui lòng sử dụng nút Xóa trên form.</div>
            </c:when>
            <c:when test="${param.error == 'invalid_name'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Tên chức vụ không được để trống!</div>
            </c:when>
            <c:when test="${param.error == 'not_found'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Không tìm thấy chức vụ!</div>
            </c:when>
            <c:when test="${param.error == 'create_failed'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Thêm chức vụ thất bại!</div>
            </c:when>
            <c:when test="${param.error == 'update_failed'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Cập nhật chức vụ thất bại!</div>
            </c:when>
            <c:when test="${param.error == 'delete_failed'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Xóa chức vụ thất bại (lỗi hệ thống)!</div>
            </c:when>
            <c:when test="${param.error == 'system'}">
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Lỗi hệ thống, vui lòng thử lại sau!</div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> Có lỗi xảy ra!</div>
            </c:otherwise>
        </c:choose>
    </c:if>

    <!-- Bộ lọc tìm kiếm -->
    <div class="filter-bar">
        <form method="get" class="filter-form">
            <div class="filter-group">
                <label>Từ khóa</label>
                <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="Tên chức vụ">
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <button type="submit" class="btn-primary"><i class="bi bi-search"></i> Tìm kiếm</button>
            </div>
            <div class="filter-group">
                <label>&nbsp;</label>
                <a href="?action=add" class="btn-add"><i class="bi bi-plus-lg"></i> Thêm chức vụ</a>
            </div>
        </form>
    </div>

    <!-- Bảng danh sách chức vụ -->
    <div style="overflow-x: auto;">
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Tên chức vụ</th>
                    <th>Số nhân viên</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach items="${positionList}" var="p">
                    <tr>
                        <td>${p.posId}</td>
                        <td><c:out value="${p.posName}"/></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/admin/positions?action=employees&id=${p.posId}" class="employee-count-link">
                                <i class="bi bi-people"></i> ${employeeCountMap[p.posId] != null ? employeeCountMap[p.posId] : 0} nhân viên
                            </a>
                        </td>
                        <td class="action-links">
                            <a href="?action=edit&id=${p.posId}" class="btn-edit"><i class="bi bi-pencil"></i> Sửa</a>
                            <!-- Form xóa bằng POST (an toàn) -->
                            <form method="post" action="${pageContext.request.contextPath}/admin/positions" style="display:inline;">
                                <input type="hidden" name="action" value="delete"/>
                                <input type="hidden" name="id" value="${p.posId}"/>
                                <button type="submit" class="btn-delete" onclick="return confirm('Xóa chức vụ này?')">
                                    <i class="bi bi-trash"></i> Xóa
                                </button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty positionList}">
                    <tr><td colspan="4" style="text-align:center">Không có chức vụ nào.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <!-- Phân trang -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:if test="${currentPage > 1}">
                <a href="?page=${currentPage-1}&keyword=<c:out value='${keyword}'/>">« Trước</a>
            </c:if>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="?page=${i}&keyword=<c:out value='${keyword}'/>" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${currentPage < totalPages}">
                <a href="?page=${currentPage+1}&keyword=<c:out value='${keyword}'/>">Sau »</a>
            </c:if>
        </div>
    </c:if>
</div>

</body>
</html>