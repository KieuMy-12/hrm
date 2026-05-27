package servlet.hr;

import dao.*;
import model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@WebServlet("/hr/payroll")
public class PayrollServlet extends HttpServlet {
    private PayrollDAO payrollDAO = new PayrollDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private PositionDAO posDAO = new PositionDAO();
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

        String action = req.getParameter("action");
        if ("calculate".equals(action)) {
            try {
                req.setAttribute("departments", deptDAO.findAll());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.getRequestDispatcher("/view/hr/payroll-calculate.jsp").forward(req, resp);
            return;
        } else if ("edit".equals(action)) {
            int payrollId = Integer.parseInt(req.getParameter("id"));
            Payroll payroll = null;
            try {
                payroll = payrollDAO.findById(payrollId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (payroll != null) {
                Employee emp = null;
                try {
                    emp = empDAO.findById(payroll.getEmpId());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                req.setAttribute("payroll", payroll);
                req.setAttribute("employee", emp);
                req.getRequestDispatcher("/view/hr/payroll-edit.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/hr/payroll?error=notfound");
            }
            return;
        } else if ("detail".equals(action)) {
            int payrollId = Integer.parseInt(req.getParameter("id"));
            Payroll payroll = null;
            try {
                payroll = payrollDAO.findById(payrollId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (payroll != null) {
                Employee emp = null;
                try {
                    emp = empDAO.findById(payroll.getEmpId());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                req.setAttribute("payroll", payroll);
                req.setAttribute("employee", emp);
                req.getRequestDispatcher("/view/hr/payroll-detail.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/hr/payroll?error=notfound");
            }
            return;
        } else if ("approve".equals(action)) {
            int payrollId = Integer.parseInt(req.getParameter("id"));
            HttpSession session = req.getSession(false);
            User user = (User) session.getAttribute("loggedUser");
            Employee hr = null;
            try {
                hr = empDAO.findByUserId(user.getUserId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            boolean success = false;
            try {
                success = payrollDAO.updateStatus(payrollId, "approved", hr.getEmpId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // Kiểm tra nếu là Ajax request
            String ajax = req.getParameter("ajax");
            if ("true".equals(ajax)) {
                resp.setContentType("application/json");
                resp.setCharacterEncoding("UTF-8");
                PrintWriter out = resp.getWriter();
                if (success) {
                    out.print("{\"success\":true, \"message\":\"Đã duyệt lương thành công!\"}");
                } else {
                    out.print("{\"success\":false, \"message\":\"Duyệt lương thất bại!\"}");
                }
                out.flush();
                return;
            } else {
                if (success) {
                    resp.sendRedirect(req.getContextPath() + "/hr/payroll?success=approved");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/hr/payroll?error=failed");
                }
                return;
            }
        } else if ("delete".equals(action)) {
            int payrollId = Integer.parseInt(req.getParameter("id"));
            try {
                if (payrollDAO.delete(payrollId)) {
                    resp.sendRedirect(req.getContextPath() + "/hr/payroll?success=deleted");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/hr/payroll?error=delete_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return;
        }

        // Mặc định: danh sách bảng lương
        int month = req.getParameter("month") != null ? Integer.parseInt(req.getParameter("month")) : LocalDate.now().getMonthValue();
        int year = req.getParameter("year") != null ? Integer.parseInt(req.getParameter("year")) : LocalDate.now().getYear();
        String deptIdStr = req.getParameter("deptId");
        Integer deptId = (deptIdStr != null && !deptIdStr.isEmpty()) ? Integer.parseInt(deptIdStr) : null;

        List<Payroll> payrollList = null;
        try {
            payrollList = payrollDAO.findByMonth(month, year, deptId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<Employee> employees = null;
        try {
            employees = empDAO.findAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<Department> departments = null;
        try {
            departments = deptDAO.findAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("payrollList", payrollList);
        req.setAttribute("employees", employees);
        req.setAttribute("departments", departments);
        req.setAttribute("selectedMonth", month);
        req.setAttribute("selectedYear", year);
        req.setAttribute("selectedDept", deptId);
        req.getRequestDispatcher("/view/hr/payroll-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        if ("calculate".equals(action)) {
            // Tính lương hàng loạt
            int month = Integer.parseInt(req.getParameter("month"));
            int year = Integer.parseInt(req.getParameter("year"));
            String deptIdStr = req.getParameter("deptId");
            Integer deptId = (deptIdStr != null && !deptIdStr.isEmpty()) ? Integer.parseInt(deptIdStr) : null;

            List<Employee> employees;
            if (deptId != null) {
                try {
                    employees = empDAO.findByDepartment(deptId);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                try {
                    employees = empDAO.findAll();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            int successCount = 0;
            for (Employee emp : employees) {
                BigDecimal baseSalary = null;
                try {
                    baseSalary = getBaseSalaryByPosition(emp.getPositionId());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                double totalOtHours = 0;
                try {
                    totalOtHours = otDAO.getTotalApprovedHoursByMonth(emp.getEmpId(), month, year);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                BigDecimal overtimePay = BigDecimal.valueOf(totalOtHours).multiply(BigDecimal.valueOf(50000));
                BigDecimal allowance = BigDecimal.valueOf(1000000);
                BigDecimal bonus = BigDecimal.ZERO;
                BigDecimal deduction = baseSalary.multiply(BigDecimal.valueOf(0.105));

                Payroll payroll = new Payroll();
                payroll.setEmpId(emp.getEmpId());
                payroll.setMonth(month);
                payroll.setYear(year);
                payroll.setBaseSalary(baseSalary);
                payroll.setOvertimePay(overtimePay);
                payroll.setAllowance(allowance);
                payroll.setBonus(bonus);
                payroll.setDeduction(deduction);
                payroll.setStatus("draft");
                payroll.setCalculatedDate(new Date());
                payroll.setApprovedByHr(null);

                try {
                    if (payrollDAO.save(payroll)) successCount++;
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            resp.sendRedirect(req.getContextPath() + "/hr/payroll?success=calculated&count=" + successCount);
            return;
        } else if ("update".equals(action)) {
            // Cập nhật lương (sửa lương)
            int payrollId = Integer.parseInt(req.getParameter("payrollId"));
            BigDecimal baseSalary = new BigDecimal(req.getParameter("baseSalary"));
            BigDecimal overtimePay = new BigDecimal(req.getParameter("overtimePay"));
            BigDecimal allowance = new BigDecimal(req.getParameter("allowance"));
            BigDecimal bonus = new BigDecimal(req.getParameter("bonus"));
            BigDecimal deduction = new BigDecimal(req.getParameter("deduction"));
            String status = req.getParameter("status");

            Payroll payroll = null;
            try {
                payroll = payrollDAO.findById(payrollId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (payroll != null) {
                payroll.setBaseSalary(baseSalary);
                payroll.setOvertimePay(overtimePay);
                payroll.setAllowance(allowance);
                payroll.setBonus(bonus);
                payroll.setDeduction(deduction);
                payroll.setStatus(status);
                payroll.setCalculatedDate(new Date());
                // totalNet sẽ tự động tính trong DB

                try {
                    if (payrollDAO.update(payroll)) {
                        resp.sendRedirect(req.getContextPath() + "/hr/payroll?success=updated");
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/hr/payroll?error=update_failed");
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                resp.sendRedirect(req.getContextPath() + "/hr/payroll?error=notfound");
            }
            return;
        }
    }

    private BigDecimal getBaseSalaryByPosition(Integer positionId) throws Exception {
        if (positionId == null) return BigDecimal.ZERO;
        Position pos = posDAO.findById(positionId);
        return pos != null ? pos.getBaseSalary() : BigDecimal.ZERO;
    }
}