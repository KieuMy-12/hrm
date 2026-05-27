package dao;

import model.Role;
import model.Permission;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoleDAO {

    // ==================== CRUD CƠ BẢN ====================

    public Role findById(int roleId) throws Exception {
        String sql = "SELECT role_id, role_name, description FROM Roles WHERE role_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Role findByRoleName(String roleName) throws Exception {
        String sql = "SELECT role_id, role_name, description FROM Roles WHERE role_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Role> findAll() throws Exception {
        List<Role> list = new ArrayList<>();
        String sql = "SELECT role_id, role_name, description FROM Roles ORDER BY role_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Role role) throws Exception {
        String sql = "INSERT INTO Roles (role_name, description) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, role.getRoleName());
            ps.setString(2, role.getDescription());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        role.setRoleId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Role role) throws Exception {
        String sql = "UPDATE Roles SET role_name = ?, description = ? WHERE role_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.getRoleName());
            ps.setString(2, role.getDescription());
            ps.setInt(3, role.getRoleId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int roleId) throws Exception {
        // Kiểm tra xem role có đang được sử dụng không
        if (isRoleInUse(roleId)) {
            return false; // Không xóa được vì đang có user hoặc permission liên quan
        }
        String sql = "DELETE FROM Roles WHERE role_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Kiểm tra role có đang được gán cho user hoặc có permission không
    private boolean isRoleInUse(int roleId) throws Exception {
        String sql = "SELECT COUNT(*) FROM UserRoles WHERE role_id = ? UNION ALL SELECT COUNT(*) FROM RolePermissions WHERE role_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            ps.setInt(2, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (rs.getInt(1) > 0) return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ==================== TÌM KIẾM VÀ PHÂN TRANG ====================

    public List<Role> searchWithPagination(String keyword, int offset, int limit) throws Exception {
        List<Role> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT role_id, role_name, description FROM Roles WHERE 1=1");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (role_name LIKE ? OR description LIKE ?)");
        }
        sql.append(" ORDER BY role_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String like = "%" + keyword + "%";
                ps.setString(idx++, like);
                ps.setString(idx++, like);
            }
            ps.setInt(idx++, offset);
            ps.setInt(idx, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countSearch(String keyword) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Roles WHERE 1=1");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (role_name LIKE ? OR description LIKE ?)");
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                String like = "%" + keyword + "%";
                ps.setString(1, like);
                ps.setString(2, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ==================== QUẢN LÝ PHÂN QUYỀN (PERMISSION) ====================

    // Lấy tất cả permissions
    public List<Permission> getAllPermissions() {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT perm_id, url_pattern, http_method, description FROM Permissions ORDER BY perm_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Permission p = new Permission();
                p.setPermId(rs.getInt("perm_id"));
                p.setUrlPattern(rs.getString("url_pattern"));
                p.setHttpMethod(rs.getString("http_method"));
                p.setDescription(rs.getString("description"));
                list.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy danh sách permission đã được gán cho role
    public List<Permission> getPermissionsByRole(int roleId) throws Exception {
        List<Permission> list = new ArrayList<>();
        String sql = "SELECT p.perm_id, p.url_pattern, p.http_method, p.description " +
                "FROM Permissions p JOIN RolePermissions rp ON p.perm_id = rp.perm_id " +
                "WHERE rp.role_id = ? ORDER BY p.perm_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Permission p = new Permission();
                    p.setPermId(rs.getInt("perm_id"));
                    p.setUrlPattern(rs.getString("url_pattern"));
                    p.setHttpMethod(rs.getString("http_method"));
                    p.setDescription(rs.getString("description"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Gán permission cho role
    public boolean assignPermission(int roleId, int permId) throws Exception {
        String sql = "INSERT INTO RolePermissions (role_id, perm_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            ps.setInt(2, permId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Xóa permission khỏi role
    public boolean removePermission(int roleId, int permId) throws Exception {
        String sql = "DELETE FROM RolePermissions WHERE role_id = ? AND perm_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            ps.setInt(2, permId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cập nhật toàn bộ permissions cho role (xóa hết cũ, thêm mới)
    public boolean updateRolePermissions(int roleId, List<Integer> newPermIds) throws Exception {
        // Xóa tất cả permissions hiện tại
        String deleteSql = "DELETE FROM RolePermissions WHERE role_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(deleteSql)) {
            ps.setInt(1, roleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        // Thêm mới
        for (int permId : newPermIds) {
            if (!assignPermission(roleId, permId)) return false;
        }
        return true;
    }

    // ==================== HELPER ====================

    private Role map(ResultSet rs) throws SQLException {
        Role role = new Role();
        role.setRoleId(rs.getInt("role_id"));
        role.setRoleName(rs.getString("role_name"));
        role.setDescription(rs.getString("description"));
        return role;
    }
    public int countAll() throws Exception {
        String sql = "SELECT COUNT(*) FROM Roles";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}