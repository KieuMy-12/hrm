package dao;

import model.Employee;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    // ==================== LẤY NHÂN VIÊN KÈM EMAIL ====================

    public Employee findById(int empId) throws Exception {
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                "FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id WHERE e.emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Employee findByUserId(int userId) throws Exception {
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                "FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id WHERE e.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Employee> findByManager(int managerId) throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                "FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id WHERE e.manager_id = ? ORDER BY e.last_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Employee> findByDepartment(int deptId) throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                "FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id WHERE e.department_id = ? ORDER BY e.last_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ==================== TÌM KIẾM VÀ PHÂN TRANG (kèm email) ====================

    public List<Employee> searchWithPagination(String keyword, Integer departmentId, String status, int offset, int limit) throws Exception {
        List<Employee> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                        "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                        "FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (e.first_name LIKE ? OR e.last_name LIKE ? OR e.phone LIKE ? OR u.username LIKE ? OR u.email LIKE ?)");
            String like = "%" + keyword + "%";
            for (int i = 0; i < 5; i++) params.add(like);
        }
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
            params.add(departmentId);
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND e.status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY e.emp_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add(offset);
        params.add(limit);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i+1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countSearch(String keyword, Integer departmentId, String status) throws Exception {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (e.first_name LIKE ? OR e.last_name LIKE ? OR e.phone LIKE ? OR u.username LIKE ? OR u.email LIKE ?)");
            String like = "%" + keyword + "%";
            for (int i = 0; i < 5; i++) params.add(like);
        }
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
            params.add(departmentId);
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND e.status = ?");
            params.add(status);
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i+1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ==================== CRUD CƠ BẢN ====================

    public List<Employee> findAll() throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                "FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id ORDER BY e.emp_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Employee emp) throws Exception {
        String sql = "INSERT INTO Employees (user_id, first_name, last_name, dob, phone, address, hire_date, department_id, position_id, manager_id, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, emp.getUserId());
            ps.setString(2, emp.getFirstName());
            ps.setString(3, emp.getLastName());
            ps.setDate(4, emp.getDob() != null ? new java.sql.Date(emp.getDob().getTime()) : null);
            ps.setString(5, emp.getPhone());
            ps.setString(6, emp.getAddress());
            ps.setDate(7, new java.sql.Date(emp.getHireDate().getTime()));
            ps.setObject(8, emp.getDepartmentId(), Types.INTEGER);
            ps.setObject(9, emp.getPositionId(), Types.INTEGER);
            ps.setObject(10, emp.getManagerId(), Types.INTEGER);
            ps.setString(11, emp.getStatus());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) emp.setEmpId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Employee emp) throws Exception {
        String sql = "UPDATE Employees SET first_name=?, last_name=?, dob=?, phone=?, address=?, hire_date=?, " +
                "department_id=?, position_id=?, manager_id=?, status=? WHERE emp_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getFirstName());
            ps.setString(2, emp.getLastName());
            ps.setDate(3, emp.getDob() != null ? new java.sql.Date(emp.getDob().getTime()) : null);
            ps.setString(4, emp.getPhone());
            ps.setString(5, emp.getAddress());
            ps.setDate(6, new java.sql.Date(emp.getHireDate().getTime()));
            ps.setObject(7, emp.getDepartmentId(), Types.INTEGER);
            ps.setObject(8, emp.getPositionId(), Types.INTEGER);
            ps.setObject(9, emp.getManagerId(), Types.INTEGER);
            ps.setString(10, emp.getStatus());
            ps.setInt(11, emp.getEmpId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int empId) throws Exception {
        String sql = "DELETE FROM Employees WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // ==================== HELPER ====================

    private Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setEmpId(rs.getInt("emp_id"));
        e.setUserId(rs.getInt("user_id"));
        e.setFirstName(rs.getString("first_name"));
        e.setLastName(rs.getString("last_name"));
        e.setDob(rs.getDate("dob"));
        e.setPhone(rs.getString("phone"));
        e.setAddress(rs.getString("address"));
        e.setHireDate(rs.getDate("hire_date"));
        e.setDepartmentId(getIntOrNull(rs, "department_id"));
        e.setPositionId(getIntOrNull(rs, "position_id"));
        e.setManagerId(getIntOrNull(rs, "manager_id"));
        e.setStatus(rs.getString("status"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setEmail(rs.getString("email"));   // ✅ đã thêm email
        return e;
    }

    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }
    // Thêm vào EmployeeDAO.java
    public int countAllActive() throws Exception {
        String sql = "SELECT COUNT(*) FROM Employees WHERE status = 'active'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    // Sửa lại phương thức findByRole trong EmployeeDAO
    public List<Employee> findByRole(String roleName) throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                "FROM Employees e " +
                "LEFT JOIN Users u ON e.user_id = u.user_id " +
                "JOIN UserRoles ur ON e.user_id = ur.user_id " +
                "JOIN Roles r ON ur.role_id = r.role_id " +
                "WHERE r.role_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String getManagerNameById(int managerId) throws Exception {
        String sql = "SELECT first_name, last_name FROM Employees WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("first_name") + " " + rs.getString("last_name");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    public int countByDepartment(int deptId) throws Exception {
        String sql = "SELECT COUNT(*) FROM Employees WHERE department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public List<Employee> findByPosition(int positionId) throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, " +
                "e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email " +
                "FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id WHERE e.position_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, positionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs)); // map là phương thức map hiện có
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public int countByPosition(int positionId) throws Exception {
        String sql = "SELECT COUNT(*) FROM Employees WHERE position_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, positionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    public List<Employee> findRecent(int limit) throws Exception {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT e.emp_id, e.user_id, e.first_name, e.last_name, e.dob, e.phone, e.address, e.hire_date, e.department_id, e.position_id, e.manager_id, e.status, e.created_at, u.email FROM Employees e LEFT JOIN Users u ON e.user_id = u.user_id ORDER BY e.created_at DESC OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

}