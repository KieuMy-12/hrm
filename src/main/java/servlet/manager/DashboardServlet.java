package servlet.manager;

import dao.EmployeeDAO;
import dao.LeaveRequestDAO;
import dao.OvertimeRequestDAO;
import model.Employee;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/manager/dashboard")
public class DashboardServlet extends HttpServlet {
    private EmployeeDAO empDAO = new EmployeeDAO();
    private LeaveRequestDAO leaveDAO = new LeaveRequestDAO();
    private OvertimeRequestDAO otDAO = new OvertimeRequestDAO();

    private boolean checkLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee manager = null;
        try {
            manager = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Lấy danh sách nhân viên cấp dưới
        List<Employee> subordinates = null;
        try {
            subordinates = empDAO.findByManager(manager.getEmpId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalEmployees = subordinates.size();

        // Đếm đơn nghỉ chờ duyệt của nhân viên cấp dưới
        int pendingLeaves = 0;
        List<Map<String, Object>> recentLeaves = new ArrayList<>();
        for (Employee emp : subordinates) {
            int count = 0;
            try {
                count = leaveDAO.countByEmployeeWithFilters(emp.getEmpId(), "pending", null, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            pendingLeaves += count;
            // Lấy 5 đơn gần nhất
            List<model.LeaveRequest> leaves = null;
            try {
                leaves = leaveDAO.findByEmployeeWithFilters(emp.getEmpId(), "pending", null, null, 0, 5);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            for (model.LeaveRequest l : leaves) {
                Map<String, Object> m = new HashMap<>();
                m.put("leaveId", l.getLeaveId());
                m.put("employeeName", emp.getFirstName() + " " + emp.getLastName());
                m.put("startDate", l.getStartDate());
                m.put("endDate", l.getEndDate());
                m.put("days", l.getDays());
                recentLeaves.add(m);
            }
        }

        // Đếm đơn OT chờ duyệt
        int pendingOT = 0;
        List<Map<String, Object>> recentOT = new ArrayList<>();
        for (Employee emp : subordinates) {
            int count = 0;
            try {
                count = otDAO.countByEmployeeWithFilters(emp.getEmpId(), "pending", null, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            pendingOT += count;
            List<model.OvertimeRequest> ots = null;
            try {
                ots = otDAO.findByEmployeeWithFilters(emp.getEmpId(), "pending", null, null, 0, 5);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            for (model.OvertimeRequest o : ots) {
                Map<String, Object> m = new HashMap<>();
                m.put("otId", o.getOtId());
                m.put("employeeName", emp.getFirstName() + " " + emp.getLastName());
                m.put("otDate", o.getOtDate());
                m.put("hours", o.getHours());
                recentOT.add(m);
            }
        }

        // Đề xuất chờ (tạm thời 0 - sẽ update sau khi có RecruitmentRequestDAO)
        int pendingRequests = 0;

        req.setAttribute("totalEmployees", totalEmployees);
        req.setAttribute("pendingLeaves", pendingLeaves);
        req.setAttribute("pendingOT", pendingOT);
        req.setAttribute("pendingRequests", pendingRequests);
        req.setAttribute("recentLeaves", recentLeaves);
        req.setAttribute("recentOT", recentOT);

        req.getRequestDispatcher("/view/manager/dashboard.jsp").forward(req, resp);
    }
}