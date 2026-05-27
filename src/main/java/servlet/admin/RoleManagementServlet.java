package servlet.admin;

import dao.RoleDAO;
import dao.UserDAO;
import model.Role;
import model.Permission;
import model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/roles")
public class RoleManagementServlet extends HttpServlet {
    private RoleDAO roleDAO = new RoleDAO();
    private UserDAO userDAO = new UserDAO();

    private boolean checkLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        User user = (User) session.getAttribute("loggedUser");
        // Kiểm tra role admin (có thể bổ sung sau)
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        if ("add".equals(action)) {
            req.getRequestDispatcher("/view/admin/role-form.jsp").forward(req, resp);
            return;
        } else if ("edit".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            Role role = null;
            try {
                role = roleDAO.findById(id);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.setAttribute("role", role);
            req.getRequestDispatcher("/view/admin/role-form.jsp").forward(req, resp);
            return;
        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            try {
                if (roleDAO.delete(id)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?success=deleted");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?error=delete_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return;
        } else if ("permissions".equals(action)) {
            int roleId = Integer.parseInt(req.getParameter("id"));
            Role role = null;
            try {
                role = roleDAO.findById(roleId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            List<Permission> allPerms = roleDAO.getAllPermissions();
            List<Permission> rolePerms = null;
            try {
                rolePerms = roleDAO.getPermissionsByRole(roleId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            req.setAttribute("role", role);
            req.setAttribute("allPermissions", allPerms);
            req.setAttribute("rolePermissions", rolePerms);
            req.getRequestDispatcher("/view/admin/role-permissions.jsp").forward(req, resp);
            return;
        }

        // Hiển thị danh sách vai trò
        String keyword = req.getParameter("keyword");
        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (Exception e) {}
        int pageSize = 10;
        int offset = (page - 1) * pageSize;

        List<Role> roleList = null;
        try {
            roleList = roleDAO.searchWithPagination(keyword, offset, pageSize);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalRecords = 0;
        try {
            totalRecords = roleDAO.countSearch(keyword);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

        // Lấy số lượng user cho mỗi role
        Map<Integer, Integer> userCounts = new HashMap<>();
        for (Role role : roleList) {
            int count = 0;
            try {
                count = userDAO.countUsersByRole(role.getRoleId());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            userCounts.put(role.getRoleId(), count);
        }

        req.setAttribute("roleList", roleList);
        req.setAttribute("userCounts", userCounts);
        req.setAttribute("keyword", keyword);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.getRequestDispatcher("/view/admin/role-list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        if ("create".equals(action)) {
            String roleName = req.getParameter("roleName");
            String description = req.getParameter("description");
            Role role = new Role();
            role.setRoleName(roleName);
            role.setDescription(description);
            try {
                if (roleDAO.insert(role)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?success=created");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?error=create_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if ("update".equals(action)) {
            int roleId = Integer.parseInt(req.getParameter("roleId"));
            String roleName = req.getParameter("roleName");
            String description = req.getParameter("description");
            Role role = new Role();
            role.setRoleId(roleId);
            role.setRoleName(roleName);
            role.setDescription(description);
            try {
                if (roleDAO.update(role)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?success=updated");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?error=update_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else if ("updatePermissions".equals(action)) {
            int roleId = Integer.parseInt(req.getParameter("roleId"));
            String[] permIds = req.getParameterValues("permIds");
            List<Integer> permIdList = new ArrayList<>();
            if (permIds != null) {
                for (String id : permIds) {
                    permIdList.add(Integer.parseInt(id));
                }
            }
            try {
                if (roleDAO.updateRolePermissions(roleId, permIdList)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?success=permissions_updated");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/roles?error=permissions_update_failed");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}