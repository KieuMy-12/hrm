package servlet.auth;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dao.UserDAO;
import model.User;
import model.Role;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    // ===================== GET =====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HttpSession session = request.getSession(false);

            // Nếu đã login -> xử lý chuyển hướng theo số lượng roles
            if (session != null && session.getAttribute("loggedUser") != null) {
                User user = (User) session.getAttribute("loggedUser");
                List<Role> roles = user.getRoles();
                if (roles == null || roles.isEmpty()) {
                    response.sendRedirect(request.getContextPath() + "/login?error=no_role");
                    return;
                }
                if (roles.size() == 1) {
                    redirectToDashboardByRole(request, response, roles.get(0).getRoleName());
                } else {
                    response.sendRedirect(request.getContextPath() + "/select-role");
                }
                return;
            }

            // Hiển thị trang login
            request.getRequestDispatcher("/view/auth/login.jsp")
                    .forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/login?error=system");
        }
    }

    // ===================== POST =====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String username = request.getParameter("username");
            String password = request.getParameter("password");

            // Validate input
            if (username == null || username.trim().isEmpty() ||
                    password == null || password.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/login?error=invalid");
                return;
            }

            // Authenticate
            User user = userDAO.authenticate(username, password);

            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/login?error=invalid");
                return;
            }

            if (!user.isActive()) {
                response.sendRedirect(request.getContextPath() + "/login?error=blocked");
                return;
            }

            // Tạo session và lưu thông tin
            HttpSession session = request.getSession(true);
            session.setAttribute("loggedUser", user);
            session.setAttribute("userRoles", user.getRoles());
            session.setMaxInactiveInterval(30 * 60); // 30 phút

            List<Role> roles = user.getRoles();
            if (roles == null || roles.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/login?error=no_role");
                return;
            }

            // Quyết định chuyển hướng
            if (roles.size() == 1) {
                redirectToDashboardByRole(request, response, roles.get(0).getRoleName());
            } else {
                response.sendRedirect(request.getContextPath() + "/select-role");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/login?error=system");
        }
    }

    // ===================== HELPER =====================
    private void redirectToDashboardByRole(HttpServletRequest request, HttpServletResponse response, String roleName) throws IOException {
        String contextPath = request.getContextPath();
        switch (roleName.toLowerCase()) {
            case "admin":
                response.sendRedirect(contextPath + "/admin/dashboard");
                break;
            case "hr":
                response.sendRedirect(contextPath + "/hr/dashboard");
                break;
            case "manager":
                response.sendRedirect(contextPath + "/manager/dashboard");
                break;
            default:
                response.sendRedirect(contextPath + "/employee/dashboard");
                break;
        }
    }
}