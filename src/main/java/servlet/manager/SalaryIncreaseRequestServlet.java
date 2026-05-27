package servlet.manager;

import dao.EmployeeDAO;
import dao.SalaryIncreaseRequestDAO;
import model.Employee;
import model.SalaryIncreaseRequest;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@WebServlet("/manager/salary-increase")
public class SalaryIncreaseRequestServlet extends HttpServlet {
    private SalaryIncreaseRequestDAO reqDAO = new SalaryIncreaseRequestDAO();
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

        List<Employee> subordinates = null;
        try {
            subordinates = empDAO.findByManager(manager.getEmpId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<SalaryIncreaseRequest> myRequests = null;
        try {
            myRequests = reqDAO.findByManager(manager.getEmpId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("subordinates", subordinates);
        req.setAttribute("myRequests", myRequests);
        req.getRequestDispatcher("/view/manager/salary-increase.jsp").forward(req, resp);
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
            int empId = Integer.parseInt(req.getParameter("empId"));
            BigDecimal currentSalary = new BigDecimal(req.getParameter("currentSalary"));
            BigDecimal proposedSalary = new BigDecimal(req.getParameter("proposedSalary"));
            String kpiReference = req.getParameter("kpiReference");

            SalaryIncreaseRequest sir = new SalaryIncreaseRequest();
            sir.setEmpId(empId);
            sir.setRequestedByManager(manager.getEmpId());
            sir.setRequestedDate(new Date());
            sir.setCurrentSalary(currentSalary);
            sir.setProposedSalary(proposedSalary);
            sir.setKpiReference(kpiReference);
            sir.setStatus("pending");

            try {
                if (reqDAO.insert(sir)) {
                    resp.sendRedirect(req.getContextPath() + "/manager/salary-increase?success=created");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/manager/salary-increase?error=failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if ("cancel".equals(action)) {
            int reqId = Integer.parseInt(req.getParameter("reqId"));
            try {
                if (reqDAO.delete(reqId)) {
                    resp.sendRedirect(req.getContextPath() + "/manager/salary-increase?success=cancelled");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/manager/salary-increase?error=cancel_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}