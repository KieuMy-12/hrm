<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng nhập - HRM System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth/login.css">
</head>
<body>

<div class="login-container">
    <h2>Đăng nhập HRM</h2>

    <!-- Hiển thị lỗi nếu có -->
    <%
        String error = request.getParameter("error");
        if (error != null) {
            String errorMsg = "";
            if ("invalid".equals(error)) errorMsg = "Sai tên đăng nhập hoặc mật khẩu!";
            else if ("blocked".equals(error)) errorMsg = "Tài khoản đã bị khóa. Vui lòng liên hệ HR.";
            else if ("no_role".equals(error)) errorMsg = "Tài khoản chưa được phân quyền.";
            else if ("system".equals(error)) errorMsg = "Lỗi hệ thống, vui lòng thử lại sau.";
            else errorMsg = "Đăng nhập thất bại, vui lòng thử lại.";
    %>
        <div class="error-message"> <%= errorMsg %></div>
    <%
        }
    %>

    <form action="${pageContext.request.contextPath}/login" method="post">
        <div class="form-group">
            <input type="text" name="username" placeholder="Tên đăng nhập" required autofocus>
        </div>
        <div class="form-group">
            <input type="password" name="password" placeholder="Mật khẩu" required>
        </div>
        <button type="submit" class="btn-login">Đăng nhập</button>
    </form>

    <div class="info">
        <p>Hệ thống quản lý nhân sự</p>
    </div>
</div>

<!-- Modal Quên mật khẩu -->
<div id="forgotModal" class="modal">
    <div class="modal-content">
        <h3>Khôi phục mật khẩu</h3>
        <p>Nhập email đăng ký tài khoản của bạn</p>
        <input type="email" id="resetEmail" placeholder="Email của bạn" required>
        <div>
            <button onclick="sendResetLink()">Gửi yêu cầu</button>
            <button class="btn-cancel" onclick="closeModal()">Hủy</button>
        </div>
        <div id="resetMessage" style="margin-top: 10px; font-size: 13px;"></div>
    </div>
</div>

<script>
    function openForgotModal() {
        document.getElementById('forgotModal').style.display = 'flex';
        document.getElementById('resetMessage').innerHTML = '';
    }

    function closeModal() {
        document.getElementById('forgotModal').style.display = 'none';
    }

    function sendResetLink() {
        var email = document.getElementById('resetEmail').value;
        if (!email) {
            document.getElementById('resetMessage').innerHTML = '<span style="color:red;">Vui lòng nhập email!</span>';
            return;
        }
        // Gửi AJAX request đến servlet xử lý quên mật khẩu
        var xhr = new XMLHttpRequest();
        xhr.open('POST', '${pageContext.request.contextPath}/forgot-password', true);
        xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                var response = JSON.parse(xhr.responseText);
                if (response.success) {
                    document.getElementById('resetMessage').innerHTML = '<span style="color:green;">' + response.message + '</span>';
                    setTimeout(function() { closeModal(); }, 3000);
                } else {
                    document.getElementById('resetMessage').innerHTML = '<span style="color:red;">' + response.message + '</span>';
                }
            }
        };
        xhr.send('email=' + encodeURIComponent(email));
    }

    // Đóng modal khi click ra ngoài
    window.onclick = function(event) {
        var modal = document.getElementById('forgotModal');
        if (event.target === modal) {
            closeModal();
        }
    };
</script>

</body>
</html>