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
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/hr/recruitment-requests")
public class RecruitmentRequestHRServlet extends HttpServlet {
    private RecruitmentRequestDAO reqDAO = new RecruitmentRequestDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private PositionDAO posDAO = new PositionDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();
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
        // Xử lý duyệt / từ chối
        if ("approve".equals(action) || "reject".equals(action)) {
            int reqId = Integer.parseInt(req.getParameter("id"));
            HttpSession session = req.getSession(false);
            User user = (User) session.getAttribute("loggedUser");
            Employee hr = null;
            try {
                hr = empDAO.findByUserId(user.getUserId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            String status = "approve".equals(action) ? "approved" : "rejected";
            boolean success = false;
            try {
                success = reqDAO.updateStatus(reqId, status, hr.getEmpId(), Date.valueOf(LocalDate.now()));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            if (success) {
                resp.sendRedirect(req.getContextPath() + "/hr/recruitment-requests?success=updated");
            } else {
                resp.sendRedirect(req.getContextPath() + "/hr/recruitment-requests?error=update_failed");
            }
            return;
        }

        // Lọc và phân trang
        String statusFilter = req.getParameter("status");
        if (statusFilter == null) statusFilter = "pending";

        int page = 1;
        try {
            page = Integer.parseInt(req.getParameter("page"));
        } catch (NumberFormatException ignored) {}
        int offset = (page - 1) * PAGE_SIZE;

        List<RecruitmentRequest> requests = null;
        try {
            requests = reqDAO.findByStatusWithPagination(statusFilter, offset, PAGE_SIZE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = reqDAO.countByStatus(statusFilter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);

        // Bổ sung tên người gửi, chức vụ, phòng ban
        for (RecruitmentRequest r : requests) {
            Employee mgr = null;
            try {
                mgr = empDAO.findById(r.getManagerId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            r.setmanagerName(mgr != null ? mgr.getFirstName() + " " + mgr.getLastName() : "N/A");
            Position pos = null;
            try {
                pos = posDAO.findById(r.getPositionId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            r.setpositionName(pos != null ? pos.getPosName() : "N/A");
            Department dept = null;
            try {
                dept = deptDAO.findById(r.getDepartmentId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            r.setdepartmentName(dept != null ? dept.getDeptName() : "N/A");
        }

        req.setAttribute("requests", requests);
        req.setAttribute("statusFilter", statusFilter);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.getRequestDispatcher("/view/hr/recruitment-requests.jsp").forward(req, resp);
    }
}