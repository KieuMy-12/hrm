package servlet.manager;

import dao.EmployeeDAO;
import dao.PositionDAO;
import dao.DepartmentDAO;
import dao.RecruitmentRequestDAO;
import model.Employee;
import model.Position;
import model.Department;
import model.RecruitmentRequest;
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

@WebServlet("/manager/recruitment-request")
public class RecruitmentRequestServlet extends HttpServlet {
    private RecruitmentRequestDAO reqDAO = new RecruitmentRequestDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private PositionDAO posDAO = new PositionDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();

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

        // Lấy danh sách chức vụ và phòng ban để hiển thị trong form
        List<Position> positions = null;
        try {
            positions = posDAO.findAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<Department> departments = null;
        try {
            departments = deptDAO.findAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<RecruitmentRequest> myRequests = null;
        try {
            myRequests = reqDAO.findByManager(manager.getEmpId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("positions", positions);
        req.setAttribute("departments", departments);
        req.setAttribute("myRequests", myRequests);
        req.getRequestDispatcher("/view/manager/recruitment-request.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee manager = null;
        try {
            manager = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        if ("create".equals(action)) {
            int positionId = Integer.parseInt(req.getParameter("positionId"));
            int departmentId = Integer.parseInt(req.getParameter("departmentId"));
            String reason = req.getParameter("reason");

            RecruitmentRequest rr = new RecruitmentRequest();
            rr.setManagerId(manager.getEmpId());
            rr.setPositionId(positionId);
            rr.setDepartmentId(departmentId);
            rr.setReason(reason);
            rr.setStatus("pending");
            rr.setCreatedDate(new Date());

            try {
                if (reqDAO.insert(rr)) {
                    resp.sendRedirect(req.getContextPath() + "/manager/recruitment-request?success=created");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/manager/recruitment-request?error=failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if ("cancel".equals(action)) {
            int requestId = Integer.parseInt(req.getParameter("requestId"));
            try {
                if (reqDAO.delete(requestId)) {
                    resp.sendRedirect(req.getContextPath() + "/manager/recruitment-request?success=cancelled");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/manager/recruitment-request?error=cancel_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}