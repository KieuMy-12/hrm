package servlet.hr;

import dao.*;
import model.Employee;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.text.ParseException;

@WebServlet("/hr/employees")
public class EmployeeManagementServlet extends HttpServlet {
    private EmployeeDAO empDAO = new EmployeeDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private PositionDAO posDAO = new PositionDAO();
    private UserDAO userDAO = new UserDAO();
    private static final int PAGE_SIZE = 10;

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
        if ("add".equals(action)) {
            // Hiển thị form thêm nhân viên
            try {
                req.setAttribute("departments", deptDAO.findAll());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                req.setAttribute("positions", posDAO.findAll());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.getRequestDispatcher("/view/hr/employee-form.jsp").forward(req, resp);
            return;
        } else if ("edit".equals(action)) {
            int empId = Integer.parseInt(req.getParameter("id"));
            Employee emp = null;
            try {
                emp = empDAO.findById(empId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.setAttribute("employee", emp);
            try {
                req.setAttribute("departments", deptDAO.findAll());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            try {
                req.setAttribute("positions", posDAO.findAll());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.getRequestDispatcher("/view/hr/employee-form.jsp").forward(req, resp);
            return;
        } else if ("delete".equals(action)) {
            int empId = Integer.parseInt(req.getParameter("id"));
            // Xóa mềm: cập nhật status thành 'inactive'
            Employee emp = null;
            try {
                emp = empDAO.findById(empId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (emp != null) {
                emp.setStatus("inactive");
                try {
                    if (empDAO.update(emp)) {
                        resp.sendRedirect(req.getContextPath() + "/hr/employees?success=deleted");
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/hr/employees?error=delete_failed");
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                resp.sendRedirect(req.getContextPath() + "/hr/employees?error=notfound");
            }
            return;
        }

        // Danh sách nhân viên có tìm kiếm, phân trang
        String keyword = req.getParameter("keyword");
        String deptIdStr = req.getParameter("deptId");
        String status = req.getParameter("status");
        Integer deptId = (deptIdStr != null && !deptIdStr.isEmpty()) ? Integer.parseInt(deptIdStr) : null;
        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (Exception ignored) {}
        int offset = (page - 1) * PAGE_SIZE;

        List<Employee> employees = null;
        try {
            employees = empDAO.searchWithPagination(keyword, deptId, status, offset, PAGE_SIZE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = empDAO.countSearch(keyword, deptId, status);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);

        req.setAttribute("employees", employees);
        try {
            req.setAttribute("departments", deptDAO.findAll());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("keyword", keyword);
        req.setAttribute("selectedDept", deptId);
        req.setAttribute("statusFilter", status);
        req.getRequestDispatcher("/view/hr/employee-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        if ("create".equals(action) || "update".equals(action)) {
            int empId = action.equals("update") ? parseInt(req.getParameter("empId"), 0) : 0;
            String firstName = req.getParameter("firstName");
            String lastName = req.getParameter("lastName");
            String email = req.getParameter("email");
            String phone = req.getParameter("phone");
            String address = req.getParameter("address");
            Date dob = parseDate(req.getParameter("dob"));
            Date hireDate = parseDate(req.getParameter("hireDate"));
            int deptId = parseInt(req.getParameter("departmentId"), 0);
            int posId = parseInt(req.getParameter("positionId"), 0);
            Integer managerId = parseIntToInteger(req.getParameter("managerId"));  // xử lý null
            String status = req.getParameter("status");

            if (action.equals("create")) {
                String username = req.getParameter("username");
                String password = req.getParameter("password");
                User user = new User();
                user.setUsername(username);
                user.setEmail(email);
                user.setActive(true);
                try {
                    if (userDAO.createUser(user, password)) {
                        Employee emp = new Employee();
                        emp.setUserId(user.getUserId());
                        emp.setFirstName(firstName);
                        emp.setLastName(lastName);
                        emp.setDob(dob);
                        emp.setPhone(phone);
                        emp.setAddress(address);
                        emp.setHireDate(hireDate);
                        emp.setDepartmentId(deptId != 0 ? deptId : null);
                        emp.setPositionId(posId != 0 ? posId : null);
                        emp.setManagerId(managerId);
                        emp.setStatus(status);
                        empDAO.insert(emp);
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else { // update
                Employee emp = null;
                try {
                    emp = empDAO.findById(empId);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                if (emp != null) {
                    emp.setFirstName(firstName);
                    emp.setLastName(lastName);
                    emp.setDob(dob);
                    emp.setPhone(phone);
                    emp.setAddress(address);
                    emp.setHireDate(hireDate);
                    emp.setDepartmentId(deptId != 0 ? deptId : null);
                    emp.setPositionId(posId != 0 ? posId : null);
                    emp.setManagerId(managerId);
                    emp.setStatus(status);
                    try {
                        empDAO.update(emp);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    // Cập nhật email trong bảng Users
                    User user = null;
                    try {
                        user = userDAO.findById(emp.getUserId());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    if (user != null) {
                        user.setEmail(email);
                        try {
                            userDAO.updateUser(user);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
            resp.sendRedirect(req.getContextPath() + "/hr/employees?success=save");
        }
    }

    // Helper method chuyển đổi an toàn từ String sang int
    private int parseInt(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Helper method chuyển đổi sang Integer (có thể null)
    private Integer parseIntToInteger(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }
}