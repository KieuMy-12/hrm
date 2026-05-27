package servlet.auth;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Role;

@WebServlet("/select-role")
public class SelectRoleServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        List<Role> roles = (List<Role>) session.getAttribute("userRoles");
        req.setAttribute("roles", roles);
        req.getRequestDispatcher("/view/auth/select-role.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String roleName = req.getParameter("role");
        if (roleName == null || roleName.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/select-role?error=required");
            return;
        }
        // Lưu role đã chọn vào session nếu cần (có thể dùng để hiển thị menu, filter)
        req.getSession().setAttribute("currentRole", roleName);
        switch (roleName.toLowerCase()) {
            case "admin":
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
                break;
            case "hr":
                resp.sendRedirect(req.getContextPath() + "/hr/dashboard");
                break;
            case "manager":
                resp.sendRedirect(req.getContextPath() + "/manager/dashboard");
                break;
            default:
                resp.sendRedirect(req.getContextPath() + "/employee/dashboard");
                break;
        }
    }
}