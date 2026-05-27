package servlet.manager;

import dao.EmployeeDAO;
import dao.OvertimeRequestDAO;
import model.Employee;
import model.OvertimeRequest;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

@WebServlet("/manager/overtime-approval")
public class OvertimeApprovalServlet extends HttpServlet {
    private OvertimeRequestDAO otDAO = new OvertimeRequestDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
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

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee manager = null;
        try {
            manager = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Lấy tham số lọc và phân trang
        String status = req.getParameter("status");
        if (status == null || status.isEmpty()) status = "pending";
        int page = 1;
        try {
            page = Integer.parseInt(req.getParameter("page"));
        } catch (NumberFormatException ignored) {}
        int offset = (page - 1) * PAGE_SIZE;

        // Lấy danh sách OT kèm tên nhân viên (dùng Map)
        List<Map<String, Object>> otList = null;
        try {
            otList = otDAO.findPendingByManagerWithNames(manager.getEmpId(), status, offset, PAGE_SIZE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = otDAO.countPendingByManager(manager.getEmpId(), status);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);

        req.setAttribute("otList", otList);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("statusFilter", status);
        req.getRequestDispatcher("/view/manager/overtime-approval.jsp").forward(req, resp);
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        int otId = Integer.parseInt(req.getParameter("otId"));
        String notes = req.getParameter("notes");

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee manager = null;
        try {
            manager = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        boolean success = false;
        if ("approve".equals(action)) {
            try {
                success = otDAO.approveOT(otId, manager.getEmpId(), new Date(), notes);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if ("reject".equals(action)) {
            try {
                success = otDAO.rejectOT(otId, manager.getEmpId(), new Date(), notes);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        if (success) {
            resp.sendRedirect(req.getContextPath() + "/manager/overtime-approval?success=" + action);
        } else {
            resp.sendRedirect(req.getContextPath() + "/manager/overtime-approval?error=failed");
        }
    }
}