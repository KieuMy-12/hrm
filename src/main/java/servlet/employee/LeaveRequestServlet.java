package servlet.employee;

import dao.EmployeeDAO;
import dao.LeaveRequestDAO;
import dao.LeaveTypeDAO;
import model.Employee;
import model.LeaveRequest;
import model.LeaveType;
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

@WebServlet("/employee/leave")
public class LeaveRequestServlet extends HttpServlet {
    private LeaveRequestDAO leaveDAO = new LeaveRequestDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private LeaveTypeDAO leaveTypeDAO = new LeaveTypeDAO();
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
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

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
        try {
            page = Integer.parseInt(req.getParameter("page"));
        } catch (NumberFormatException ignored) {}
        int offset = (page - 1) * PAGE_SIZE;

        List<LeaveRequest> leaveList = null;
        try {
            leaveList = leaveDAO.findByEmployeeWithFilters(emp.getEmpId(), status, fromDate, toDate, offset, PAGE_SIZE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = leaveDAO.countByEmployeeWithFilters(emp.getEmpId(), status, fromDate, toDate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);
        List<LeaveType> leaveTypes = null;
        try {
            leaveTypes = leaveTypeDAO.findAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("leaveList", leaveList);
        req.setAttribute("leaveTypes", leaveTypes);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("statusFilter", status);
        req.setAttribute("fromDate", fromDate);
        req.setAttribute("toDate", toDate);
        req.getRequestDispatcher("/view/employee/leave.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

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
                int leaveTypeId = Integer.parseInt(req.getParameter("leaveTypeId"));
                String startDateStr = req.getParameter("startDate");
                String endDateStr = req.getParameter("endDate");
                double days = Double.parseDouble(req.getParameter("days"));
                String reason = req.getParameter("reason");

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date startDate = sdf.parse(startDateStr);
                Date endDate = sdf.parse(endDateStr);

                LeaveRequest lr = new LeaveRequest();
                lr.setEmpId(emp.getEmpId());
                lr.setLeaveTypeId(leaveTypeId);
                lr.setStartDate(startDate);
                lr.setEndDate(endDate);
                lr.setDays(days);
                lr.setReason(reason);
                lr.setStatus("pending");

                if (leaveDAO.insert(lr)) {
                    resp.sendRedirect(req.getContextPath() + "/employee/leave?success=created");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/employee/leave?error=failed");
                }
            } catch (Exception e) {
                e.printStackTrace();
                resp.sendRedirect(req.getContextPath() + "/employee/leave?error=invalid");
            }
        } else if ("cancel".equals(action)) {
            int leaveId = Integer.parseInt(req.getParameter("leaveId"));
            System.out.println("Cancel action received for leaveId=" + leaveId);
            boolean cancelled = false;
            try {
                cancelled = leaveDAO.cancel(leaveId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            System.out.println("Cancel result: " + cancelled);
            if (cancelled) {
                resp.sendRedirect(req.getContextPath() + "/employee/leave?success=cancelled");
            } else {
                resp.sendRedirect(req.getContextPath() + "/employee/leave?error=cancel_failed");
            }
        }
    }
}