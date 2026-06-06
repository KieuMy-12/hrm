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
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@WebServlet("/admin/users")
public class UserManagementServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private RoleDAO roleDAO = new RoleDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private PositionDAO posDAO = new PositionDAO();
    private PayrollDAO payrollDAO = new PayrollDAO();
    private static final int PAGE_SIZE = 10;

    // ========== CÁC HÀM HỖ TRỢ AN TOÀN ==========
    private int getIntParam(HttpServletRequest req, String name, int defaultValue) {
        String val = req.getParameter(name);
        if (val == null || val.trim().isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private Integer getIntegerParam(HttpServletRequest req, String name) {
        String val = req.getParameter(name);
        if (val == null || val.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal getBigDecimalParam(HttpServletRequest req, String name) {
        String val = req.getParameter(name);
        if (val == null || val.trim().isEmpty()) return null;
        try {
            return new BigDecimal(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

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

        String action = req.getParameter("action");
        try {
            if ("add".equals(action)) {
                req.setAttribute("roles", roleDAO.findAll());
                req.setAttribute("departments", deptDAO.findAll());
                req.setAttribute("positions", posDAO.findAll());
                req.setAttribute("managers", empDAO.findByRole("Manager"));
                req.getRequestDispatcher("/view/admin/user-form.jsp").forward(req, resp);
                return;
            } else if ("edit".equals(action)) {
                int userId = getIntParam(req, "id", 0);
                if (userId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                User user = userDAO.findById(userId);
                Employee emp = empDAO.findByUserId(userId);
                BigDecimal currentSalary = null;
                if (emp != null) {
                    List<Payroll> payrolls = payrollDAO.findByEmployee(emp.getEmpId());
                    if (!payrolls.isEmpty()) {
                        currentSalary = payrolls.get(0).getBaseSalary();
                    }
                }
                req.setAttribute("user", user);
                req.setAttribute("employee", emp);
                req.setAttribute("currentSalary", currentSalary);
                req.setAttribute("roles", roleDAO.findAll());
                req.setAttribute("departments", deptDAO.findAll());
                req.setAttribute("positions", posDAO.findAll());
                req.setAttribute("managers", empDAO.findByRole("Manager"));
                req.getRequestDispatcher("/view/admin/user-form.jsp").forward(req, resp);
                return;
            } else if ("delete".equals(action)) {
                int userId = getIntParam(req, "id", 0);
                if (userId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                if (userDAO.deleteUser(userId)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?success=deleted");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=delete_failed");
                }
                return;
            } else if ("toggleStatus".equals(action)) {
                int userId = getIntParam(req, "id", 0);
                if (userId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                User user = userDAO.findById(userId);
                if (user != null) {
                    user.setActive(!user.isActive());
                    if (userDAO.updateUser(user)) {
                        resp.sendRedirect(req.getContextPath() + "/admin/users?success=toggle");
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/admin/users?error=toggle_failed");
                    }
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=notfound");
                }
                return;
            } else if ("roles".equals(action)) {
                int userId = getIntParam(req, "userId", 0);
                if (userId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                User user = userDAO.findById(userId);
                req.setAttribute("user", user);
                req.setAttribute("roles", roleDAO.findAll());
                req.getRequestDispatcher("/view/admin/user-roles.jsp").forward(req, resp);
                return;
            } else if ("salary".equals(action)) {
                int userId = getIntParam(req, "userId", 0);
                if (userId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                User user = userDAO.findById(userId);
                Employee emp = empDAO.findByUserId(userId);
                if (emp == null) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=employee_not_found");
                    return;
                }
                List<Payroll> payrollList = payrollDAO.findByEmployee(emp.getEmpId());
                req.setAttribute("user", user);
                req.setAttribute("employee", emp);
                req.setAttribute("payrollList", payrollList);
                req.getRequestDispatcher("/view/employee/salary.jsp").forward(req, resp);
                return;
            } else if ("editSalary".equals(action)) {
                int payrollId = getIntParam(req, "payrollId", 0);
                if (payrollId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                Payroll payroll = payrollDAO.findById(payrollId);
                if (payroll == null) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=payroll_not_found");
                    return;
                }
                Employee emp = empDAO.findById(payroll.getEmpId());
                User user = userDAO.findById(emp.getUserId());
                req.setAttribute("payroll", payroll);
                req.setAttribute("employee", emp);
                req.setAttribute("user", user);
                req.getRequestDispatcher("/view/admin/employee-salary-edit.jsp").forward(req, resp);
                return;
            }

            // --- Mặc định: danh sách người dùng (tìm kiếm, lọc, phân trang) ---
            String keyword = req.getParameter("keyword");
            String isActiveStr = req.getParameter("isActive");
            Boolean isActive = null;
            if (isActiveStr != null && !isActiveStr.isEmpty()) {
                isActive = Boolean.parseBoolean(isActiveStr);
            }
            Integer roleId = getIntegerParam(req, "roleId"); // an toàn, trả về null nếu không hợp lệ

            int page = getIntParam(req, "page", 1);
            int offset = (page - 1) * PAGE_SIZE;

            List<User> users = userDAO.searchWithPagination(keyword, isActive, roleId, offset, PAGE_SIZE);
            int totalRecords = userDAO.countUsers(keyword, isActive, roleId);
            int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
            List<Role> allRoles = roleDAO.findAll();
            List<Employee> allEmployees = empDAO.findAll();

            req.setAttribute("users", users);
            req.setAttribute("employees", allEmployees);
            req.setAttribute("roles", allRoles);
            req.setAttribute("keyword", keyword);
            req.setAttribute("isActiveFilter", isActive);
            req.setAttribute("roleIdFilter", roleId);
            req.setAttribute("currentPage", page);
            req.setAttribute("totalPages", totalPages);
            req.getRequestDispatcher("/view/admin/user-list.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin/users?error=system");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        try {
            if ("create".equals(action) || "update".equals(action)) {
                boolean isUpdate = "update".equals(action);
                int userId = isUpdate ? getIntParam(req, "userId", 0) : 0;

                String username = req.getParameter("username");
                String password = req.getParameter("password");
                String email = req.getParameter("email");
                boolean isActive = "true".equals(req.getParameter("isActive"));

                // Thông tin nhân viên
                String firstName = req.getParameter("firstName");
                String lastName = req.getParameter("lastName");
                String phone = req.getParameter("phone");
                String address = req.getParameter("address");
                Date dob = parseDate(req.getParameter("dob"));
                Date hireDate = parseDate(req.getParameter("hireDate"));
                Integer departmentId = parseIntOrNull(req.getParameter("departmentId"));
                Integer positionId = parseIntOrNull(req.getParameter("positionId"));
                Integer managerId = parseIntOrNull(req.getParameter("managerId"));
                String empStatus = req.getParameter("empStatus");

                BigDecimal baseSalary = getBigDecimalParam(req, "baseSalary");

                String[] roleIdsParam = req.getParameterValues("roleIds");
                List<Integer> roleIds = new ArrayList<>();
                if (roleIdsParam != null) {
                    for (String id : roleIdsParam) {
                        Integer roleId = parseIntOrNull(id);
                        if (roleId != null) roleIds.add(roleId);
                    }
                }

                User user;
                if (isUpdate) {
                    user = userDAO.findById(userId);
                    if (user == null) {
                        resp.sendRedirect(req.getContextPath() + "/admin/users?error=notfound");
                        return;
                    }
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setActive(isActive);
                    if (password != null && !password.trim().isEmpty()) {
                        userDAO.resetPassword(userId, password);
                    }
                    userDAO.updateUser(user);
                } else {
                    user = new User();
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setActive(isActive);
                    if (!userDAO.createUser(user, password)) {
                        resp.sendRedirect(req.getContextPath() + "/admin/users?error=create_failed");
                        return;
                    }
                    userId = user.getUserId();
                }

                // Xử lý Employee
                Employee emp = empDAO.findByUserId(userId);
                if (emp == null) {
                    emp = new Employee();
                    emp.setUserId(userId);
                    emp.setFirstName(firstName);
                    emp.setLastName(lastName);
                    emp.setDob(dob);
                    emp.setPhone(phone);
                    emp.setAddress(address);
                    emp.setHireDate(hireDate != null ? hireDate : new Date());
                    emp.setDepartmentId(departmentId);
                    emp.setPositionId(positionId);
                    emp.setManagerId(managerId);
                    emp.setStatus(empStatus != null ? empStatus : "active");
                    empDAO.insert(emp);
                } else {
                    emp.setFirstName(firstName);
                    emp.setLastName(lastName);
                    emp.setDob(dob);
                    emp.setPhone(phone);
                    emp.setAddress(address);
                    emp.setHireDate(hireDate);
                    emp.setDepartmentId(departmentId);
                    emp.setPositionId(positionId);
                    emp.setManagerId(managerId);
                    emp.setStatus(empStatus);
                    empDAO.update(emp);
                }

                // Cập nhật roles
                userDAO.updateUserRoles(userId, roleIds);

                // Xử lý lương
                if (baseSalary != null && baseSalary.compareTo(BigDecimal.ZERO) > 0 && emp.getEmpId() > 0) {
                    List<Payroll> existingPayrolls = payrollDAO.findByEmployee(emp.getEmpId());
                    if (!existingPayrolls.isEmpty()) {
                        Payroll latest = existingPayrolls.get(0);
                        if (latest.getBaseSalary().compareTo(baseSalary) != 0) {
                            latest.setBaseSalary(baseSalary);
                            payrollDAO.update(latest);
                        }
                    } else {
                        int startMonth = LocalDate.now().getMonthValue();
                        int startYear = LocalDate.now().getYear();
                        Payroll payroll = new Payroll();
                        payroll.setEmpId(emp.getEmpId());
                        payroll.setMonth(startMonth);
                        payroll.setYear(startYear);
                        payroll.setBaseSalary(baseSalary);
                        payroll.setOvertimePay(BigDecimal.ZERO);
                        payroll.setAllowance(BigDecimal.ZERO);
                        payroll.setBonus(BigDecimal.ZERO);
                        payroll.setDeduction(BigDecimal.ZERO);
                        payroll.setStatus("draft");
                        payroll.setCalculatedDate(new Date());
                        payroll.setApprovedByHr(null);
                        payrollDAO.insert(payroll);
                    }
                }

                resp.sendRedirect(req.getContextPath() + "/admin/users?success=save");

            } else if ("updateRoles".equals(action)) {
                int userId = getIntParam(req, "userId", 0);
                if (userId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                String[] roleIdsParam = req.getParameterValues("roleIds");
                List<Integer> roleIds = new ArrayList<>();
                if (roleIdsParam != null) {
                    for (String id : roleIdsParam) {
                        Integer roleId = parseIntOrNull(id);
                        if (roleId != null) roleIds.add(roleId);
                    }
                }
                if (userDAO.updateUserRoles(userId, roleIds)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?success=roles_updated");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=roles_update_failed");
                }

            } else if ("updateSalary".equals(action)) {
                int payrollId = getIntParam(req, "payrollId", 0);
                if (payrollId == 0) {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=invalid_id");
                    return;
                }
                BigDecimal baseSalary = getBigDecimalParam(req, "baseSalary");
                BigDecimal overtimePay = getBigDecimalParam(req, "overtimePay");
                BigDecimal allowance = getBigDecimalParam(req, "allowance");
                BigDecimal bonus = getBigDecimalParam(req, "bonus");
                BigDecimal deduction = getBigDecimalParam(req, "deduction");
                String status = req.getParameter("status");

                if (baseSalary == null) baseSalary = BigDecimal.ZERO;
                if (overtimePay == null) overtimePay = BigDecimal.ZERO;
                if (allowance == null) allowance = BigDecimal.ZERO;
                if (bonus == null) bonus = BigDecimal.ZERO;
                if (deduction == null) deduction = BigDecimal.ZERO;

                Payroll payroll = payrollDAO.findById(payrollId);
                if (payroll != null) {
                    payroll.setBaseSalary(baseSalary);
                    payroll.setOvertimePay(overtimePay);
                    payroll.setAllowance(allowance);
                    payroll.setBonus(bonus);
                    payroll.setDeduction(deduction);
                    payroll.setStatus(status);
                    payroll.setCalculatedDate(new Date());
                    if (payrollDAO.update(payroll)) {
                        resp.sendRedirect(req.getContextPath() + "/admin/users?action=salary&userId=" + payroll.getEmpId() + "&success=salary_updated");
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/admin/users?action=salary&userId=" + payroll.getEmpId() + "&error=update_failed");
                    }
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/users?error=payroll_not_found");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin/users?error=system");
        }
    }

    // ========== CÁC HÀM TIỆN ÍCH (giữ nguyên) ==========
    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseIntOrNull(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}