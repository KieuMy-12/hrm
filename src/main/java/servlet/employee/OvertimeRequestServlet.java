package servlet.employee;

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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@WebServlet("/employee/overtime")
public class OvertimeRequestServlet extends HttpServlet {
    private OvertimeRequestDAO otDAO = new OvertimeRequestDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee emp = null;
        try {
            emp = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        String status = req.getParameter("status");
        String fromDate = req.getParameter("fromDate");
        String toDate = req.getParameter("toDate");
        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (Exception ignored) {}
        int offset = (page - 1) * PAGE_SIZE;

        List<OvertimeRequest> otList = null;
        try {
            otList = otDAO.findByEmployeeWithFilters(emp.getEmpId(), status, fromDate, toDate, offset, PAGE_SIZE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = otDAO.countByEmployeeWithFilters(emp.getEmpId(), status, fromDate, toDate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);

        req.setAttribute("otList", otList);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("statusFilter", status);
        req.setAttribute("fromDate", fromDate);
        req.setAttribute("toDate", toDate);
        req.getRequestDispatcher("/view/employee/overtime.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee emp = null;
        try {
            emp = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        if ("create".equals(action)) {
            try {
                String otDateStr = req.getParameter("otDate");
                double hours = Double.parseDouble(req.getParameter("hours"));
                String reason = req.getParameter("reason");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date otDate = sdf.parse(otDateStr);

                OvertimeRequest ot = new OvertimeRequest();
                ot.setEmpId(emp.getEmpId());
                ot.setOtDate(otDate);
                ot.setHours(hours);
                ot.setReason(reason);
                ot.setStatus("pending");

                if (otDAO.insert(ot)) {
                    resp.sendRedirect(req.getContextPath() + "/employee/overtime?success=created");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/employee/overtime?error=failed");
                }
            } catch (Exception e) {
                e.printStackTrace();
                resp.sendRedirect(req.getContextPath() + "/employee/overtime?error=invalid");
            }
        } else if ("cancel".equals(action)) {
            int otId = Integer.parseInt(req.getParameter("otId"));
            try {
                if (otDAO.cancel(otId)) {
                    resp.sendRedirect(req.getContextPath() + "/employee/overtime?success=cancelled");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/employee/overtime?error=cancel_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}