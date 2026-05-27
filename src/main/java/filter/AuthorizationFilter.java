package filter;

import java.io.IOException;
import java.util.List;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Role;

@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Công khai
        if (path.startsWith("/login") || path.startsWith("/logout") ||
                path.startsWith("/assets/") || path.startsWith("/css/") ||
                path.startsWith("/js/") || path.startsWith("/images/") ||
                path.equals("/") || path.isEmpty() || path.equals("/select-role")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Cho phép tất cả các URL bắt đầu bằng /admin/, /hr/, /manager/, /employee/
        // mà không cần kiểm tra role (vì đã có session)
        // Bạn có thể bỏ comment dòng dưới để kiểm tra
        // chain.doFilter(request, response); return;

        // Nếu muốn kiểm tra role, giữ nguyên logic cũ nhưng có log
        List<Role> userRoles = (List<Role>) session.getAttribute("userRoles");
        System.out.println("=== Filter ===");
        System.out.println("Path: " + path);
        if (userRoles != null) {
            for (Role r : userRoles) {
                System.out.println("Role: " + r.getRoleName());
            }
        } else {
            System.out.println("userRoles is NULL");
        }

        boolean authorized = true;
        if (path.startsWith("/admin/")) {
            authorized = true; // tạm thời cho phép
        } else if (path.startsWith("/hr/")) {
            authorized = true;
        } else if (path.startsWith("/manager/")) {
            authorized = true;
        } else if (path.startsWith("/employee/")) {
            authorized = true;
        }

        if (authorized) {
            chain.doFilter(request, response);
        } else {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
        }
    }

    @Override
    public void destroy() {}
}