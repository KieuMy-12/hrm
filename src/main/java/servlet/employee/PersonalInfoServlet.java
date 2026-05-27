package servlet.employee;

import dao.DepartmentDAO;
import dao.EmployeeDAO;
import dao.PositionDAO;
import model.Department;
import model.Employee;
import model.Position;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/employee/profile")
public class PersonalInfoServlet extends HttpServlet {
    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private DepartmentDAO departmentDAO = new DepartmentDAO();
    private PositionDAO positionDAO = new PositionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee emp = null;
        try {
            emp = employeeDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Lấy tên phòng ban và chức vụ
        String departmentName = "";
        String positionName = "";
        if (emp.getDepartmentId() != null) {
            Department dept = null;
            try {
                dept = departmentDAO.findById(emp.getDepartmentId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            departmentName = (dept != null) ? dept.getDeptName() : "Chưa có";
        } else {
            departmentName = "Chưa có";
        }
        if (emp.getPositionId() != null) {
            Position pos = null;
            try {
                pos = positionDAO.findById(emp.getPositionId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            positionName = (pos != null) ? pos.getPosName() : "Chưa có";
        } else {
            positionName = "Chưa có";
        }

        req.setAttribute("employee", emp);
        req.setAttribute("departmentName", departmentName);
        req.setAttribute("positionName", positionName);
        req.getRequestDispatcher("/view/employee/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee emp = null;
        try {
            emp = employeeDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        String phone = req.getParameter("phone");
        String address = req.getParameter("address");

        emp.setPhone(phone);
        emp.setAddress(address);

        try {
            if (employeeDAO.update(emp)) {
                resp.sendRedirect(req.getContextPath() + "/employee/profile?success=updated");
            } else {
                resp.sendRedirect(req.getContextPath() + "/employee/profile?error=update_failed");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}