package servlet.admin;

import dao.EmployeeDAO;
import dao.PayrollDAO;
import dao.PositionDAO;
import model.Employee;
import model.Payroll;
import model.Position;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/positions")
public class PositionManagementServlet extends HttpServlet {

    private PositionDAO positionDAO = new PositionDAO();
    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private PayrollDAO payrollDAO = new PayrollDAO();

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
            // Action xem danh sách nhân viên theo chức vụ (kèm lương)
            if ("employees".equals(action)) {
                int posId = Integer.parseInt(req.getParameter("id"));
                Position position = positionDAO.findById(posId);
                if (position == null) {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?error=not_found");
                    return;
                }
                List<Employee> employees = employeeDAO.findByPosition(posId);
                List<Map<String, Object>> employeeList = new ArrayList<>();
                for (Employee emp : employees) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("empId", emp.getEmpId());
                    map.put("fullName", emp.getFirstName() + " " + emp.getLastName());
                    map.put("hireDate", emp.getHireDate());
                    map.put("status", emp.getStatus());
                    List<Payroll> payrolls = payrollDAO.findByEmployee(emp.getEmpId());
                    BigDecimal latestSalary = (payrolls != null && !payrolls.isEmpty()) ? payrolls.get(0).getBaseSalary() : null;
                    map.put("currentSalary", latestSalary);
                    employeeList.add(map);
                }
                req.setAttribute("position", position);
                req.setAttribute("employees", employeeList);
                req.getRequestDispatcher("/view/admin/position-employees.jsp").forward(req, resp);
                return;
            }

            // Action thêm mới
            if ("add".equals(action)) {
                req.getRequestDispatcher("/view/admin/position-form.jsp").forward(req, resp);
                return;
            }

            // Action sửa
            if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Position position = positionDAO.findById(id);
                if (position == null) {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?error=not_found");
                    return;
                }
                req.setAttribute("position", position);
                req.getRequestDispatcher("/view/admin/position-form.jsp").forward(req, resp);
                return;
            }

            // Action xóa
            if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                if (positionDAO.delete(id)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?success=deleted");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?error=delete_failed");
                }
                return;
            }

            // Mặc định: danh sách chức vụ (tìm kiếm, phân trang) kèm số lượng nhân viên
            String keyword = req.getParameter("keyword");
            int page = 1;
            try {
                page = Integer.parseInt(req.getParameter("page"));
            } catch (NumberFormatException ignored) {}
            int pageSize = 10;
            int offset = (page - 1) * pageSize;

            List<Position> positionList = positionDAO.searchWithPagination(keyword, offset, pageSize);
            int totalRecords = positionDAO.countSearch(keyword);
            int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

            // Tính số lượng nhân viên cho mỗi chức vụ
            Map<Integer, Integer> employeeCountMap = new HashMap<>();
            for (Position pos : positionList) {
                int count = employeeDAO.countByPosition(pos.getPosId());
                employeeCountMap.put(pos.getPosId(), count);
            }

            req.setAttribute("positionList", positionList);
            req.setAttribute("employeeCountMap", employeeCountMap);
            req.setAttribute("keyword", keyword);
            req.setAttribute("currentPage", page);
            req.setAttribute("totalPages", totalPages);
            req.getRequestDispatcher("/view/admin/position-list.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin/positions?error=system");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        try {
            String posName = req.getParameter("posName");

            if ("create".equals(action)) {
                Position position = new Position();
                position.setPosName(posName);
                position.setBaseSalary(BigDecimal.ZERO); // giá trị mặc định, không dùng
                if (positionDAO.insert(position)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?success=created");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?error=create_failed");
                }
                return;
            }

            if ("update".equals(action)) {
                int posId = Integer.parseInt(req.getParameter("posId"));
                Position position = new Position();
                position.setPosId(posId);
                position.setPosName(posName);
                position.setBaseSalary(BigDecimal.ZERO);
                if (positionDAO.update(position)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?success=updated");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/positions?error=update_failed");
                }
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin/positions?error=system");
        }
    }
}