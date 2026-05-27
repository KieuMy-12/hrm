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
    <title>Tài liệu khóa học - HR</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/hr/training-material.css">
</head>
<body>

<!-- Sidebar -->
<div class="sidebar">
    <div class="sidebar-header">
        <h3>HRM System</h3>
        <p>HR Portal</p>
    </div>
    <div class="nav-menu">
        <a href="${pageContext.request.contextPath}/hr/dashboard" class="nav-item"><i class="bi bi-house"></i> Dashboard</a>
        <a href="${pageContext.request.contextPath}/hr/employees" class="nav-item"><i class="bi bi-people"></i> Hồ sơ nhân viên</a>
        <a href="${pageContext.request.contextPath}/hr/recruitment" class="nav-item"><i class="bi bi-megaphone"></i> Tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/hr/recruitment-requests" class="nav-item"><i class="bi bi-file-earmark-plus"></i> Đề xuất tuyển dụng</a>
        <a href="${pageContext.request.contextPath}/hr/training" class="nav-item active"><i class="bi bi-mortarboard"></i> Đào tạo</a>
        <a href="${pageContext.request.contextPath}/hr/attendance" class="nav-item"><i class="bi bi-clock-history"></i> Chấm công</a>
        <a href="${pageContext.request.contextPath}/hr/payroll" class="nav-item"><i class="bi bi-cash-stack"></i> Tính lương</a>
        <a href="${pageContext.request.contextPath}/hr/report" class="nav-item"><i class="bi bi-bar-chart-line"></i> Báo cáo</a>
    </div>
    <div class="nav-menu logout">
        <a href="${pageContext.request.contextPath}/logout" class="nav-item"><i class="bi bi-box-arrow-right"></i> Đăng xuất</a>
    </div>
</div>

<div class="main-content">
    <a href="${pageContext.request.contextPath}/hr/training" class="btn-back"><i class="bi bi-arrow-left"></i> Quay lại danh sách khóa học</a>
    <h1 class="page-title">Tài liệu khóa học: ${course.courseName}</h1>

    <!-- Form upload tài liệu -->
    <div class="form-card">
        <div class="card-header">➕ Thêm tài liệu mới</div>
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/hr/training" enctype="multipart/form-data">
                <input type="hidden" name="action" value="uploadMaterial">
                <input type="hidden" name="courseId" value="${course.courseId}">
                <div class="form-group">
                    <label><i class="bi bi-tag"></i> Loại tài liệu</label>
                    <select name="materialType" id="materialType">
                        <option value="file">📄 File (PDF, DOC, ...)</option>
                        <option value="image">🖼️ Hình ảnh</option>
                        <option value="video">🎬 Video</option>
                        <option value="link">🔗 Đường dẫn (URL)</option>
                    </select>
                </div>
                <div class="form-group">
                    <label><i class="bi bi-card-heading"></i> Tên tài liệu *</label>
                    <input type="text" name="materialName" required>
                </div>
                <div class="form-group" id="fileGroup">
                    <label><i class="bi bi-upload"></i> Chọn file</label>
                    <input type="file" name="file">
                </div>
                <div class="form-group" id="urlGroup" style="display:none;">
                    <label><i class="bi bi-link"></i> URL (đường dẫn)</label>
                    <input type="text" name="externalLink" placeholder="https://...">
                </div>
                <div class="form-group" id="imageGroup" style="display:none;">
                    <label><i class="bi bi-image"></i> URL ảnh (nếu không upload file)</label>
                    <input type="text" name="imageUrl" placeholder="https://...">
                </div>
                <div class="form-group" id="videoGroup" style="display:none;">
                    <label><i class="bi bi-camera-reels"></i> URL video (nếu không upload file)</label>
                    <input type="text" name="videoUrl" placeholder="https://...">
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn-submit"><i class="bi bi-cloud-upload"></i> Tải lên</button>
                </div>
            </form>
        </div>
    </div>

    <!-- Danh sách tài liệu -->
    <div class="list-card">
        <div class="card-header">📂 Danh sách tài liệu</div>
        <div class="card-body">
            <div style="overflow-x: auto;">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên</th>
                            <th>Loại</th>
                            <th>Nội dung</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${materials}" var="m">
                            <tr>
                                <td>${m.materialId}</td>
                                <td>${m.materialName}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${m.materialType == 'file'}">📄 File</c:when>
                                        <c:when test="${m.materialType == 'image'}">🖼️ Ảnh</c:when>
                                        <c:when test="${m.materialType == 'video'}">🎬 Video</c:when>
                                        <c:when test="${m.materialType == 'link'}">🔗 Link</c:when>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${m.materialType == 'file'}">
                                            <a href="${pageContext.request.contextPath}/${m.filePath}" target="_blank" class="btn-download"><i class="bi bi-download"></i> Tải xuống</a>
                                        </c:when>
                                        <c:when test="${m.materialType == 'image'}">
                                            <img src="${m.imageUrl}" style="max-height:60px; max-width:100px;" />
                                        </c:when>
                                        <c:when test="${m.materialType == 'video'}">
                                            <video width="120" controls><source src="${m.videoUrl}"></video>
                                        </c:when>
                                        <c:when test="${m.materialType == 'link'}">
                                            <a href="${m.externalLink}" target="_blank" class="btn-link"><i class="bi bi-box-arrow-up-right"></i> Mở link</a>
                                        </c:when>
                                    </c:choose>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/hr/training?action=deleteMaterial&materialId=${m.materialId}&courseId=${course.courseId}" class="btn-delete" onclick="return confirm('Xóa tài liệu này?')"><i class="bi bi-trash"></i> Xóa</a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty materials}">
                            <tr><td colspan="5" style="text-align:center">Chưa có tài liệu nào.</td></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<script>
    const typeSelect = document.getElementById('materialType');
    const fileGroup = document.getElementById('fileGroup');
    const urlGroup = document.getElementById('urlGroup');
    const imageGroup = document.getElementById('imageGroup');
    const videoGroup = document.getElementById('videoGroup');
    function toggleInputs() {
        const type = typeSelect.value;
        fileGroup.style.display = 'none';
        urlGroup.style.display = 'none';
        imageGroup.style.display = 'none';
        videoGroup.style.display = 'none';
        if (type === 'file') {
            fileGroup.style.display = 'block';
        } else if (type === 'image') {
            fileGroup.style.display = 'block';
            imageGroup.style.display = 'block';
        } else if (type === 'video') {
            fileGroup.style.display = 'block';
            videoGroup.style.display = 'block';
        } else if (type === 'link') {
            urlGroup.style.display = 'block';
        }
    }
    typeSelect.addEventListener('change', toggleInputs);
    toggleInputs();
</script>

</body>
</html>