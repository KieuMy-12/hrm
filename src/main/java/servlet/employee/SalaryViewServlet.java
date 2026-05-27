package servlet.employee;

import dao.EmployeeDAO;
import dao.PayrollDAO;
import model.Employee;
import model.Payroll;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/employee/salary")
public class SalaryViewServlet extends HttpServlet {
    private PayrollDAO payrollDAO = new PayrollDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();

    // Kiểm tra đăng nhập
    private boolean checkLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Kiểm tra session
        if (!checkLogin(req, resp)) return;

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee emp = null;
        try {
            emp = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Lấy tham số lọc tháng/năm
        String monthStr = req.getParameter("month");
        String yearStr = req.getParameter("year");
        List<Payroll> payrollList;
        Integer selectedMonth = null;
        Integer selectedYear = null;

        if (monthStr != null && !monthStr.isEmpty() && yearStr != null && !yearStr.isEmpty()) {
            try {
                int month = Integer.parseInt(monthStr);
                int year = Integer.parseInt(yearStr);
                selectedMonth = month;
                selectedYear = year;
                Payroll single = payrollDAO.findSpecific(emp.getEmpId(), month, year);
                if (single != null) {
                    payrollList = List.of(single);
                } else {
                    payrollList = List.of(); // không có dữ liệu
                }
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    payrollList = payrollDAO.findByEmployee(emp.getEmpId());
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        } else {
            try {
                payrollList = payrollDAO.findByEmployee(emp.getEmpId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        req.setAttribute("payrollList", payrollList);
        req.setAttribute("selectedMonth", selectedMonth);
        req.setAttribute("selectedYear", selectedYear);
        req.getRequestDispatcher("/view/employee/salary.jsp").forward(req, resp);
    }
}