package servlet.admin;

import dao.DepartmentDAO;
import dao.EmployeeDAO;
import model.Department;
import model.Employee;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/show-employees")
public class DepartmentEmployeesServlet extends HttpServlet {
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String deptIdParam = req.getParameter("deptId");
        if (deptIdParam == null || deptIdParam.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/admin/show-employees?error=missing_dept");
            return;
        }
        int deptId = Integer.parseInt(deptIdParam);
        Department department = null;
        try {
            department = deptDAO.findById(deptId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<Employee> employees = null;
        try {
            employees = empDAO.findByDepartment(deptId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        req.setAttribute("department", department);
        req.setAttribute("employees", employees);
        req.getRequestDispatcher("/view/admin/department-employees.jsp").forward(req, resp);
    }
}