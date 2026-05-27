package servlet.admin;

import dao.DepartmentDAO;
import dao.EmployeeDAO;
import model.Department;
import model.Employee;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/departments")
public class DepartmentManagementServlet extends HttpServlet {
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();

    private boolean checkLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");

        // 1. Xem danh sách nhân viên theo phòng ban
        if ("employees".equals(action)) {
            String deptIdParam = req.getParameter("deptId");
            if (deptIdParam == null || deptIdParam.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/admin/show-employees?error=missing_dept");
                return;
            }
            int deptId = Integer.parseInt(deptIdParam);
            resp.sendRedirect(req.getContextPath() + "/admin/show-employees?deptId=" + deptId);
            return;
        }

        // 2. Hiển thị form thêm phòng ban
        if ("add".equals(action)) {
            List<Employee> managers = null;
            try {
                managers = empDAO.findByRole("Manager");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.setAttribute("managers", managers);
            req.getRequestDispatcher("/view/admin/department-form.jsp").forward(req, resp);
            return;
        }

        // 3. Hiển thị form sửa phòng ban
        if ("edit".equals(action)) {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/admin/departments?error=missing_id");
                return;
            }
            int id = Integer.parseInt(idParam);
            Department dept = null;
            try {
                dept = deptDAO.findById(id);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (dept == null) {
                resp.sendRedirect(req.getContextPath() + "/admin/departments?error=not_found");
                return;
            }
            List<Employee> managers = null;
            try {
                managers = empDAO.findByRole("Manager");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.setAttribute("department", dept);
            req.setAttribute("managers", managers);
            req.getRequestDispatcher("/view/admin/department-form.jsp").forward(req, resp);
            return;
        }

        // 4. Xóa phòng ban
        if ("delete".equals(action)) {
            String idParam = req.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/admin/departments?error=missing_id");
                return;
            }
            int id = Integer.parseInt(idParam);
            try {
                if (deptDAO.delete(id)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/departments?success=deleted");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/departments?error=delete_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return;
        }

        // 5. Mặc định: hiển thị danh sách phòng ban (có tìm kiếm, phân trang)
        String keyword = req.getParameter("keyword");
        int page = 1;
        String pageParam = req.getParameter("page");
        if (pageParam != null && !pageParam.trim().isEmpty()) {
            try {
                page = Integer.parseInt(pageParam);
            } catch (NumberFormatException e) {
                page = 1;
            }
        }
        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        List<Department> deptList = null;
        try {
            deptList = deptDAO.searchWithPagination(keyword, offset, pageSize);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = deptDAO.countSearch(keyword);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

        if (deptList != null) {
            for (Department d : deptList) {
                int count = 0;
                try {
                    count = empDAO.countByDepartment(d.getDeptId());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                d.setEmployeeCount(count);
                if (d.getManagerId() != null) {
                    String managerName = null;
                    try {
                        managerName = empDAO.getManagerNameById(d.getManagerId());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    d.setManagerName(managerName);
                }
            }
        }

        req.setAttribute("departmentList", deptList);
        req.setAttribute("keyword", keyword);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.getRequestDispatcher("/view/admin/department-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        String deptName = req.getParameter("deptName");
        String managerIdStr = req.getParameter("managerId");
        Integer managerId = (managerIdStr != null && !managerIdStr.trim().isEmpty()) ? Integer.parseInt(managerIdStr) : null;

        if ("create".equals(action)) {
            Department dept = new Department();
            dept.setDeptName(deptName);
            dept.setManagerId(managerId);
            try {
                if (deptDAO.insert(dept)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/departments?success=created");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/departments?error=create_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if ("update".equals(action)) {
            String idParam = req.getParameter("deptId");
            if (idParam == null || idParam.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/admin/departments?error=missing_id");
                return;
            }
            int deptId = Integer.parseInt(idParam);
            Department dept = new Department();
            dept.setDeptId(deptId);
            dept.setDeptName(deptName);
            dept.setManagerId(managerId);
            try {
                if (deptDAO.update(dept)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/departments?success=updated");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/departments?error=update_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}