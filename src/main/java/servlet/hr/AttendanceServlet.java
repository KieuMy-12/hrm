package servlet.hr;

import dao.AttendanceDAO;
import dao.EmployeeDAO;
import dao.DepartmentDAO;
import model.Attendance;
import model.Employee;
import model.Department;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/hr/attendance")
public class AttendanceServlet extends HttpServlet {
    private AttendanceDAO attDAO = new AttendanceDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();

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

        String action = req.getParameter("action");
        try {
            // ===== HIỂN THỊ FORM THÊM/SỬA =====
            if ("edit".equals(action) || "add".equals(action)) {
                int attId = 0;
                String attIdParam = req.getParameter("attId");
                if (attIdParam != null && !attIdParam.trim().isEmpty()) {
                    attId = Integer.parseInt(attIdParam);
                }
                int empId = 0;
                String empIdParam = req.getParameter("empId");
                if (empIdParam == null || empIdParam.trim().isEmpty()) {
                    resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=missing_emp");
                    return;
                }
                empId = Integer.parseInt(empIdParam);
                Date workDate = null;
                String workDateStr = req.getParameter("workDate");
                if (workDateStr != null && !workDateStr.trim().isEmpty()) {
                    workDate = Date.valueOf(workDateStr);
                } else {
                    resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=missing_date");
                    return;
                }

                Attendance att = attDAO.findById(attId);
                if (att == null) {
                    att = new Attendance();
                    att.setEmpId(empId);
                    att.setWorkDate(workDate);
                }
                req.setAttribute("attendance", att);
                req.setAttribute("empId", empId);
                req.setAttribute("workDate", workDate.toString());
                req.getRequestDispatcher("/view/hr/attendance-form.jsp").forward(req, resp);
                return;
            }

            // ===== XÓA BẢN GHI =====
            if ("delete".equals(action)) {
                String attIdParam = req.getParameter("attId");
                if (attIdParam == null || attIdParam.trim().isEmpty()) {
                    resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=missing_id");
                    return;
                }
                int attId = Integer.parseInt(attIdParam);
                attDAO.delete(attId);
                resp.sendRedirect(req.getContextPath() + "/hr/attendance?success=deleted");
                return;
            }

            // ===== MẶC ĐỊNH: DANH SÁCH CHẤM CÔNG (CÓ LỌC) =====
            int month = LocalDate.now().getMonthValue();
            int year = LocalDate.now().getYear();
            String monthParam = req.getParameter("month");
            if (monthParam != null && !monthParam.trim().isEmpty()) {
                month = Integer.parseInt(monthParam);
            }
            String yearParam = req.getParameter("year");
            if (yearParam != null && !yearParam.trim().isEmpty()) {
                year = Integer.parseInt(yearParam);
            }
            Integer deptId = null;
            String deptIdParam = req.getParameter("deptId");
            if (deptIdParam != null && !deptIdParam.trim().isEmpty()) {
                deptId = Integer.parseInt(deptIdParam);
            }

            List<Attendance> attendanceList = attDAO.findAllByMonth(month, year, deptId);
            List<Employee> employees = empDAO.findAll();
            List<Department> departments = deptDAO.findAll();

            req.setAttribute("attendanceList", attendanceList);
            req.setAttribute("employees", employees);
            req.setAttribute("departments", departments);
            req.setAttribute("selectedMonth", month);
            req.setAttribute("selectedYear", year);
            req.setAttribute("selectedDept", deptId);
            req.getRequestDispatcher("/view/hr/attendance-list.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=system");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        try {
            int attId = 0;
            String attIdParam = req.getParameter("attId");
            if (attIdParam != null && !attIdParam.trim().isEmpty()) {
                attId = Integer.parseInt(attIdParam);
            }

            String empIdParam = req.getParameter("empId");
            if (empIdParam == null || empIdParam.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=missing_emp");
                return;
            }
            int empId = Integer.parseInt(empIdParam);

            String workDateStr = req.getParameter("workDate");
            if (workDateStr == null || workDateStr.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=missing_date");
                return;
            }
            Date workDate = Date.valueOf(workDateStr);

            Time checkIn = parseTime(req.getParameter("checkIn"));
            Time checkOut = parseTime(req.getParameter("checkOut"));
            boolean isLate = req.getParameter("isLate") != null;
            boolean isAbsent = req.getParameter("isAbsent") != null;

            Attendance att = new Attendance();
            att.setAttId(attId);
            att.setEmpId(empId);
            att.setWorkDate(workDate);
            att.setCheckIn(checkIn);
            att.setCheckOut(checkOut);
            att.setLate(isLate);
            att.setAbsent(isAbsent);

            if (attDAO.save(att)) {
                resp.sendRedirect(req.getContextPath() + "/hr/attendance?success=save");
            } else {
                resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/hr/attendance?error=system");
        }
    }

    private Time parseTime(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) return null;
        try {
            return Time.valueOf(timeStr); // HH:MM:SS
        } catch (IllegalArgumentException e) {
            try {
                // Nếu chỉ có HH:MM, thêm :00
                return Time.valueOf(timeStr + ":00");
            } catch (IllegalArgumentException ex) {
                return null;
            }
        }
    }
}