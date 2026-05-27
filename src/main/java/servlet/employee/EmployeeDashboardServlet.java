package servlet.employee;

import dao.EmployeeDAO;
import dao.LeaveRequestDAO;
import dao.OvertimeRequestDAO;
import dao.PayrollDAO;
import dao.TrainingRegistrationDAO;
import model.Employee;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/employee/dashboard")
public class EmployeeDashboardServlet extends HttpServlet {
    private EmployeeDAO empDAO = new EmployeeDAO();
    private LeaveRequestDAO leaveDAO = new LeaveRequestDAO();
    private OvertimeRequestDAO otDAO = new OvertimeRequestDAO();
    private TrainingRegistrationDAO trainingRegDAO = new TrainingRegistrationDAO();
    private PayrollDAO payrollDAO = new PayrollDAO();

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
        Employee emp = null;
        try {
            emp = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Thống kê đơn nghỉ phép
        int pendingLeaves = 0;
        try {
            pendingLeaves = leaveDAO.countByEmployeeWithFilters(emp.getEmpId(), "pending", null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int approvedLeaves = 0;
        try {
            approvedLeaves = leaveDAO.countByEmployeeWithFilters(emp.getEmpId(), "approved", null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int rejectedLeaves = 0;
        try {
            rejectedLeaves = leaveDAO.countByEmployeeWithFilters(emp.getEmpId(), "rejected", null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalLeaves = pendingLeaves + approvedLeaves + rejectedLeaves;

        // Thống kê OT
        int pendingOT = 0;
        try {
            pendingOT = otDAO.countByEmployeeWithFilters(emp.getEmpId(), "pending", null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int approvedOT = 0;
        try {
            approvedOT = otDAO.countByEmployeeWithFilters(emp.getEmpId(), "approved", null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalOT = pendingOT + approvedOT;

        // Số khóa học đã đăng ký
        int registeredCourses = 0;
        try {
            registeredCourses = trainingRegDAO.findByEmployee(emp.getEmpId()).size();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Lấy lương gần nhất
        List<model.Payroll> payrollList = null;
        try {
            payrollList = payrollDAO.findByEmployee(emp.getEmpId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        BigDecimal lastSalary = null;
        if (!payrollList.isEmpty()) {
            lastSalary = payrollList.get(0).getTotalNet();
        }

        req.setAttribute("employee", emp);
        req.setAttribute("pendingLeaves", pendingLeaves);
        req.setAttribute("approvedLeaves", approvedLeaves);
        req.setAttribute("rejectedLeaves", rejectedLeaves);
        req.setAttribute("totalLeaves", totalLeaves);
        req.setAttribute("pendingOT", pendingOT);
        req.setAttribute("approvedOT", approvedOT);
        req.setAttribute("totalOT", totalOT);
        req.setAttribute("registeredCourses", registeredCourses);
        req.setAttribute("lastSalary", lastSalary);

        req.getRequestDispatcher("/view/employee/dashboard.jsp").forward(req, resp);
    }
}