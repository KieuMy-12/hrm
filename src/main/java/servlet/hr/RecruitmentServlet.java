package servlet.hr;

import dao.EmployeeDAO;
import dao.RecruitmentPostDAO;
import model.Employee;
import model.RecruitmentPost;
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

@WebServlet("/hr/recruitment")
public class RecruitmentServlet extends HttpServlet {
    private RecruitmentPostDAO postDAO = new RecruitmentPostDAO();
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

        String action = req.getParameter("action");
        if ("add".equals(action)) {
            req.getRequestDispatcher("/view/hr/recruitment-form.jsp").forward(req, resp);
            return;
        } else if ("edit".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            RecruitmentPost post = null;
            try {
                post = postDAO.findById(id);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.setAttribute("post", post);
            req.getRequestDispatcher("/view/hr/recruitment-form.jsp").forward(req, resp);
            return;
        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            try {
                postDAO.delete(id);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            resp.sendRedirect(req.getContextPath() + "/hr/recruitment?success=deleted");
            return;
        }

        // Danh sách tin tuyển dụng
        String status = req.getParameter("status");
        String keyword = req.getParameter("keyword");
        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (Exception ignored) {}
        int offset = (page - 1) * PAGE_SIZE;

        List<RecruitmentPost> posts = null;
        try {
            posts = postDAO.findAllWithFilters(status, keyword, offset, PAGE_SIZE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = postDAO.countWithFilters(status, keyword);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);

        req.setAttribute("posts", posts);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("statusFilter", status);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/view/hr/recruitment-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee hr = null;
        try {
            hr = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (hr == null) {
            resp.sendRedirect(req.getContextPath() + "/hr/recruitment?error=hr_not_found");
            return;
        }

        String action = req.getParameter("action");
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String requirements = req.getParameter("requirements");
        String expiryDateStr = req.getParameter("expiryDate");
        String status = req.getParameter("status");

        RecruitmentPost post = new RecruitmentPost();
        post.setTitle(title);
        post.setDescription(description);
        post.setRequirements(requirements);
        post.setStatus(status);
        post.setCreatedBy(hr.getEmpId());
        post.setPostedDate(new Date()); // ngày đăng là hiện tại

        if (expiryDateStr != null && !expiryDateStr.isEmpty()) {
            try {
                post.setExpiryDate(new SimpleDateFormat("yyyy-MM-dd").parse(expiryDateStr));
            } catch (Exception e) { e.printStackTrace(); }
        }

        boolean success;
        if ("create".equals(action)) {
            try {
                success = postDAO.insert(post);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if ("update".equals(action)) {
            int id = Integer.parseInt(req.getParameter("postId"));
            post.setPostId(id);
            try {
                success = postDAO.update(post);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            success = false;
        }

        if (success) {
            resp.sendRedirect(req.getContextPath() + "/hr/recruitment?success=save");
        } else {
            resp.sendRedirect(req.getContextPath() + "/hr/recruitment?error=save_failed");
        }
    }
}