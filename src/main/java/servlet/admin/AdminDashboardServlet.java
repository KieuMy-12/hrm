package servlet.admin;

import dao.*;
import model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private RoleDAO roleDAO = new RoleDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private PositionDAO posDAO = new PositionDAO();

    private boolean checkLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        User user = (User) session.getAttribute("loggedUser");
        boolean isAdmin = user.getRoles().stream().anyMatch(r -> "Admin".equals(r.getRoleName()));
        if (!isAdmin) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        try {
            // Thống kê số lượng
            int totalUsers = userDAO.countAll();
            int totalEmployees = empDAO.countAllActive();
            int totalRoles = roleDAO.countAll();
            int totalDepartments = deptDAO.countAll();
            int totalPositions = posDAO.countAll();

            // Danh sách 5 bản ghi mới nhất
            List<User> recentUsers = userDAO.findRecent(5);
            List<Employee> recentEmployees = empDAO.findRecent(5);
            List<Department> recentDepartments = deptDAO.findRecent(5);
            List<Position> recentPositions = posDAO.findRecent(5);

            req.setAttribute("totalUsers", totalUsers);
            req.setAttribute("totalEmployees", totalEmployees);
            req.setAttribute("totalRoles", totalRoles);
            req.setAttribute("totalDepartments", totalDepartments);
            req.setAttribute("totalPositions", totalPositions);
            req.setAttribute("recentUsers", recentUsers);
            req.setAttribute("recentEmployees", recentEmployees);
            req.setAttribute("recentDepartments", recentDepartments);
            req.setAttribute("recentPositions", recentPositions);

            req.getRequestDispatcher("/view/admin/dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard?error=system");
        }
    }
}