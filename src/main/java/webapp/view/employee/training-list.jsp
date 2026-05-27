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
    <title>Đào tạo - HRM System</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/employee/training-list.css">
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
        <a href="${pageContext.request.contextPath}/employee/salary" class="nav-item"><i class="bi bi-cash-stack"></i>Bảng lương</a>
        <a href="${pageContext.request.contextPath}/employee/training" class="nav-item active"><i class="bi bi-mortarboard"></i>Đào tạo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i>Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <h1 class="page-title">Đào tạo</h1>

    <!-- Thông báo -->
    <c:if test="${param.success != null}">
        <div class="alert alert-success">
            <i class="fa-regular fa-square-check"></i> Đăng ký khóa học thành công!
        </div>
    </c:if>
    <c:if test="${param.error != null}">
        <div class="alert alert-error">
            <c:choose>
                <c:when test="${param.error == 'already'}"><i class="bi bi-x-square"></i> Bạn đã đăng ký khóa học này rồi!</c:when>
                <c:when test="${param.error == 'failed'}"><i class="bi bi-x-square"></i> Đăng ký thất bại, vui lòng thử lại.</c:when>
                <c:otherwise><i class="fa-regular fa-circle-exclamation"></i> Có lỗi xảy ra.</c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <!-- Danh sách khóa học đang mở -->
    <div class="card">
        <div class="card-header"><i class="fa-brands fa-leanpub"></i> Khóa học đang mở</div>
        <div class="card-body">
            <!-- Tìm kiếm -->
            <form method="get" class="search-form">
                <input type="text" name="keyword" class="search-input" placeholder="Tìm theo tên khóa học..." value="${keyword}">
                <button type="submit" class="btn-search">Tìm kiếm</button>
            </form>

            <!-- Danh sách khóa học dạng grid -->
            <c:choose>
                <c:when test="${empty courses}">
                    <div style="text-align: center; padding: 30px;">Không có khóa học nào đang mở.</div>
                </c:when>
                <c:otherwise>
                    <div class="course-grid">
                        <c:forEach items="${courses}" var="course">
                            <div class="course-card">
                                <div class="course-name">${course.courseName}</div>
                                <div class="course-desc">${course.description}</div>
                                <div class="course-meta">
                                    <i class="fa-regular fa-calendar-days"></i> <fmt:formatDate value="${course.startDate}" pattern="dd/MM/yyyy"/> - <fmt:formatDate value="${course.endDate}" pattern="dd/MM/yyyy"/>
                                    &nbsp;|&nbsp; <i class="fa-solid fa-users"></i> Tối đa: ${course.maxParticipants}
                                </div>
                                <div class="course-actions">
                                    <a href="${pageContext.request.contextPath}/employee/training?action=detail&id=${course.courseId}" class="btn-detail"><i class="fa-brands fa-leanpub"></i> Xem chi tiết</a>
                                    <form method="post" style="display:inline;" action="${pageContext.request.contextPath}/employee/training">
                                        <input type="hidden" name="courseId" value="${course.courseId}">
                                        <button type="submit" class="btn-register"><i class="fa-regular fa-pen-to-square"></i> Đăng ký</button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>
                    </div>

                    <!-- Phân trang -->
                    <c:if test="${totalPages > 1}">
                        <div class="pagination">
                            <c:if test="${currentPage > 1}">
                                <a href="?page=${currentPage-1}&keyword=${keyword}">« Trước</a>
                            </c:if>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <a href="?page=${i}&keyword=${keyword}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                            </c:forEach>
                            <c:if test="${currentPage < totalPages}">
                                <a href="?page=${currentPage+1}&keyword=${keyword}">Sau »</a>
                            </c:if>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <!-- Khóa học đã đăng ký -->
    <div class="card">
        <div class="card-header"><i class="fa-brands fa-leanpub"></i> Khóa học của tôi</div>
        <div class="card-body">
            <c:choose>
                <c:when test="${empty myRegistrations}">
                    <div style="text-align: center; padding: 20px;">Bạn chưa đăng ký khóa học nào.</div>
                </c:when>
                <c:otherwise>
                    <table class="registered-table">
                        <thead>
                            <tr>
                                <th>Tên khóa học</th>
                                <th>Ngày đăng ký</th>
                                <th>Tiến độ</th>
                                <th>Ngày hoàn thành</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${myRegistrations}" var="reg">
                                <tr>
                                    <td>${reg.courseName}</td>
                                    <td><fmt:formatDate value="${reg.registrationDate}" pattern="dd/MM/yyyy"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${reg.completionStatus}">
                                                <span class="badge-completed">Hoàn thành</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-pending">Đang học</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:if test="${reg.completionDate != null}">
                                            <fmt:formatDate value="${reg.completionDate}" pattern="dd/MM/yyyy"/>
                                        </c:if>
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