package servlet.employee;

import dao.EmployeeDAO;
import dao.TrainingCourseDAO;
import dao.TrainingMaterialDAO;
import dao.TrainingRegistrationDAO;
import model.Employee;
import model.TrainingCourse;
import model.TrainingMaterial;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/employee/training")
public class TrainingRegisterServlet extends HttpServlet {
    private TrainingCourseDAO courseDAO = new TrainingCourseDAO();
    private TrainingRegistrationDAO regDAO = new TrainingRegistrationDAO();
    private TrainingMaterialDAO materialDAO = new TrainingMaterialDAO(); // Thêm
    private EmployeeDAO empDAO = new EmployeeDAO();
    private static final int PAGE_SIZE = 6;

    private boolean checkLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        if ("detail".equals(action)) {
            int courseId = Integer.parseInt(req.getParameter("id"));
            TrainingCourse course = null;
            try {
                course = courseDAO.findById(courseId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            List<TrainingMaterial> materials = null;
            try {
                materials = materialDAO.findByCourseId(courseId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.setAttribute("course", course);
            req.setAttribute("materials", materials);
            req.getRequestDispatcher("/view/employee/training-detail.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee emp = null;
        try {
            emp = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        String keyword = req.getParameter("keyword");
        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (Exception ignored) {}
        int offset = (page - 1) * PAGE_SIZE;

        List<TrainingCourse> courses = null;
        try {
            courses = courseDAO.findOpenWithKeyword(keyword, offset, PAGE_SIZE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = courseDAO.countOpenWithKeyword(keyword);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);

        List<Map<String, Object>> myRegistrations = null;
        try {
            myRegistrations = regDAO.findRegistrationsWithCourseName(emp.getEmpId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("courses", courses);
        req.setAttribute("myRegistrations", myRegistrations);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/view/employee/training-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        int courseId = Integer.parseInt(req.getParameter("courseId"));
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee emp = null;
        try {
            emp = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        try {
            if (regDAO.isRegistered(courseId, emp.getEmpId())) {
                resp.sendRedirect(req.getContextPath() + "/employee/training?error=already");
            } else {
                if (regDAO.register(courseId, emp.getEmpId())) {
                    resp.sendRedirect(req.getContextPath() + "/employee/training?success=registered");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/employee/training?error=failed");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}