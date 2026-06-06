# Hệ thống Quản lý Nhân sự HRM (Human Resource Management System)

## 1. Giới thiệu tổng quan
Hệ thống Quản lý Nhân sự (HRM) là một ứng dụng nền tảng web toàn diện được thiết kế để tự động hóa và số hóa các hoạt động quản trị nguồn nhân lực cho các doanh nghiệp nhỏ và vừa. Hệ thống hỗ trợ tối ưu hóa việc quản lý hồ sơ nhân viên, chấm công, tính lương và các quy trình phê duyệt nội bộ, giúp giảm thiểu sai sót thủ công và nâng cao tính minh bạch.

Dự án được xây dựng theo kiến trúc **MVC kết hợp 3-Layer** (Presentation, Business Logic, Data Access) nhằm đảm bảo tính tách biệt trách nhiệm, dễ dàng bảo trì và mở rộng.

## 2. Các chức năng chính (8 Modules)
Hệ thống bao quát các nghiệp vụ nhân sự cốt lõi thông qua 8 module chức năng:
*   **Quản lý tổ chức & Nhân viên:** Quản lý phòng ban, chức vụ, hồ sơ cá nhân và lịch sử làm việc.
*   **Quản lý Tuyển dụng:** Đăng tin tuyển dụng và xử lý các đề xuất tuyển dụng từ bộ phận quản lý.
*   **Quản lý Đào tạo:** Quản lý khóa học, upload tài liệu học tập (PDF, video, link) và theo dõi tiến độ đào tạo.
*   **Quản lý Chấm công:** Ghi nhận công theo ngày và xem báo cáo lịch sử theo tháng/năm.
*   **Nghỉ phép & Làm thêm giờ (OT):** Quy trình gửi đơn và phê duyệt đa cấp theo cơ chế **Manager → HR**.
*   **Đánh giá KPI:** Chấm điểm hiệu suất nhân viên theo tháng/quý/năm để làm căn cứ tính thưởng.
*   **Tính lương & Phúc lợi:** Tự động tính lương dựa trên công thực tế, OT, thưởng KPI và các khoản khấu trừ.
*   **Báo cáo & Thống kê:** Dashboard trực quan với biểu đồ **Chart.js** và hỗ trợ xuất báo cáo ra file **Excel/PDF**.

## 3. Công nghệ và Kỹ thuật sử dụng
Hệ thống tận dụng các công nghệ Java Web mạnh mẽ và thư viện chuyên dụng:
*   **Backend:** Java 11, Java Servlet 4.0, JSP 2.3.
*   **Quản lý dự án:** Apache Maven 3.8+.
*   **Cơ sở dữ liệu:** Microsoft SQL Server 2019/2022.
*   **Máy chủ ứng dụng:** Apache Tomcat 9.x.
*   **Bảo mật:** 
    *   Mã hóa mật khẩu một chiều bằng **jBCrypt 0.4**.
    *   Kiểm soát truy cập dựa trên vai trò (RBAC) với 4 vai trò: Admin, HR, Manager, Employee.
    *   Sử dụng **AuthorizationFilter** để ngăn chặn truy cập trái phép.
*   **Thư viện hỗ trợ:** Apache POI (Excel), iTextPDF (PDF), Log4j2 (Ghi log).

## 4. Hướng dẫn cài đặt và Chạy dự án

### Yêu cầu hệ thống (Prerequisites)
*   **JDK 11** hoặc cao hơn.
*   **Apache Maven 3.8+**.
*   **Microsoft SQL Server** (2019 trở lên).
*   **Apache Tomcat 9.x**.
*   **IDE:** IntelliJ IDEA (Khuyên dùng) hoặc Eclipse.

### Các bước thực hiện
1.  **Thiết lập Cơ sở dữ liệu:**
    *   Mở **SQL Server Management Studio (SSMS)**.
    *   Tạo Database mới (ví dụ: `HRM_DB`) và chạy script SQL đính kèm để khởi tạo 14 bảng dữ liệu chính.
2.  **Cấu hình Kết nối:**
    *   Mở dự án trong IDE và tìm lớp `DBConnection` trong package `util`.
    *   Cập nhật `url`, `user` và `password` phù hợp với tài khoản SQL Server của bạn.
3.  **Build Dự án:**
    *   Sử dụng Maven để tải các dependencies và build file `.war`:
    ```bash
    mvn clean install
    ```
4.  **Triển khai (Deploy):**
    *   Cấu hình Tomcat 9.x trong IDE và add dự án vào server.
    *   Khởi động Server và truy cập qua địa chỉ: `http://localhost:8080/HRMsystem`.

## 5. Tài khoản Đăng nhập Mặc định
Bạn có thể sử dụng các tài khoản sau để kiểm tra chức năng hệ thống:
*   **Quản trị viên (Admin):** `admin` / `admin123`.
*   **Nhân viên mẫu:** Tham khảo bảng dữ liệu `Employees` để lấy thông tin đăng nhập khác.

## 6. Kiểm thử (Testing)
Hệ thống đã trải qua quá trình kiểm thử **Black-box Testing** toàn diện với **35 kịch bản (Test Cases)** từ TC01 đến TC35, đạt tỷ lệ thành công **100% Pass** trên mọi chức năng cốt lõi.

## 7. Thông tin Tác giả
*   **Sinh viên thực hiện:** Trương Kiều My (MSSV: 1040080145).
*   **Giảng viên hướng dẫn:** Th.S Từ Thanh Trí.
*   **Đơn vị:** Khoa Công nghệ Thông tin - Trường Đại học Tài nguyên và Môi trường TP.HCM.
