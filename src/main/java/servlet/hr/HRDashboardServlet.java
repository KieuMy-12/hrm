package servlet.hr;

import dao.EmployeeDAO;
import dao.LeaveRequestDAO;
import dao.RecruitmentPostDAO;
import dao.TrainingCourseDAO;
import model.Employee;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/hr/dashboard")
public class HRDashboardServlet extends HttpServlet {
    private EmployeeDAO empDAO = new EmployeeDAO();
    private LeaveRequestDAO leaveDAO = new LeaveRequestDAO();
    private RecruitmentPostDAO recruitDAO = new RecruitmentPostDAO();
    private TrainingCourseDAO trainingDAO = new TrainingCourseDAO();

    private boolean checkLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        User user = (User) session.getAttribute("loggedUser");
        boolean isHR = user.getRoles().stream().anyMatch(r -> "HR".equals(r.getRoleName()));
        if (!isHR) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        try {
            // 1. Thống kê số lượng
            int totalEmployees = empDAO.countAllActive();
            int approvedLeaves = leaveDAO.countAllByStatus("approved");      // đã duyệt
            int openRecruitments = recruitDAO.countByStatus("open");
            int ongoingTrainings = trainingDAO.countByStatus("ongoing");

            // 2. Danh sách 5 nhân viên mới nhất
            List<Employee> recentEmployees = empDAO.findRecent(5);

            // 3. Danh sách 5 đơn nghỉ đã duyệt gần đây (kèm tên nhân viên, loại nghỉ)
            List<Map<String, Object>> recentApprovedLeaves = leaveDAO.findRecentApprovedWithDetails(5);

            // 4. Danh sách 5 tin tuyển dụng mới nhất
            List<model.RecruitmentPost> recentRecruitmentPosts = recruitDAO.findRecent(5);

            // 5. Danh sách 5 khóa đào tạo sắp diễn ra
            List<model.TrainingCourse> upcomingTrainings = trainingDAO.findUpcoming(5);

            req.setAttribute("totalEmployees", totalEmployees);
            req.setAttribute("approvedLeaves", approvedLeaves);
            req.setAttribute("openRecruitments", openRecruitments);
            req.setAttribute("ongoingTrainings", ongoingTrainings);
            req.setAttribute("recentEmployees", recentEmployees);
            req.setAttribute("recentApprovedLeaves", recentApprovedLeaves);
            req.setAttribute("recentRecruitmentPosts", recentRecruitmentPosts);
            req.setAttribute("upcomingTrainings", upcomingTrainings);

            req.getRequestDispatcher("/view/hr/dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/hr/dashboard?error=system");
        }
    }
}