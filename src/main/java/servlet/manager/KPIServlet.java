package servlet.manager;

import dao.EmployeeDAO;
import dao.KPIDAO;
import model.Employee;
import model.KPI;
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

@WebServlet("/manager/kpi")
public class KPIServlet extends HttpServlet {
    private KPIDAO kpiDAO = new KPIDAO();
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

        String monthStr = req.getParameter("month");
        String yearStr = req.getParameter("year");
        Integer month = null, year = null;
        if (monthStr != null && !monthStr.isEmpty()) month = Integer.parseInt(monthStr);
        if (yearStr != null && !yearStr.isEmpty()) year = Integer.parseInt(yearStr);

        List<KPI> kpiList = null;
        try {
            kpiList = kpiDAO.findByManagerAndMonth(manager.getEmpId(), month, year);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<Employee> subordinates = null;
        try {
            subordinates = empDAO.findByManager(manager.getEmpId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("kpiList", kpiList);
        req.setAttribute("subordinates", subordinates);
        req.setAttribute("selectedMonth", month);
        req.setAttribute("selectedYear", year);
        req.getRequestDispatcher("/view/manager/kpi.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        int empId = Integer.parseInt(req.getParameter("empId"));
        int month = Integer.parseInt(req.getParameter("month"));
        int year = Integer.parseInt(req.getParameter("year"));
        BigDecimal score = new BigDecimal(req.getParameter("score"));
        String comments = req.getParameter("comments");

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee manager = null;
        try {
            manager = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        KPI kpi = new KPI();
        kpi.setEmpId(empId);
        kpi.setMonth(month);
        kpi.setYear(year);
        kpi.setScore(score);
        kpi.setComments(comments);
        kpi.setManagerId(manager.getEmpId());
        kpi.setCreatedDate(new Date());

        try {
            if (kpiDAO.insertOrUpdate(kpi)) {
                resp.sendRedirect(req.getContextPath() + "/manager/kpi?success=true");
            } else {
                resp.sendRedirect(req.getContextPath() + "/manager/kpi?error=true");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}