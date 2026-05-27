package dao;

import model.LeaveRequest;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LeaveRequestDAO {

    public LeaveRequest findById(int leaveId) throws Exception {
        String sql = "SELECT * FROM LeaveRequests WHERE leave_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, leaveId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Lấy danh sách đơn nghỉ của một nhân viên (có lọc)
    public List<LeaveRequest> findByEmployeeWithFilters(int empId, String status, String fromDate, String toDate, int offset, int limit) throws Exception {
        List<LeaveRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM LeaveRequests WHERE emp_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(empId);

        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND start_date >= ?");
            params.add(java.sql.Date.valueOf(fromDate));
        }
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND end_date <= ?");
            params.add(java.sql.Date.valueOf(toDate));
        }
        sql.append(" ORDER BY created_at DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add(offset);
        params.add(limit);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Đếm tổng số đơn (cho phân trang)
    public int countByEmployeeWithFilters(int empId, String status, String fromDate, String toDate) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM LeaveRequests WHERE emp_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(empId);
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND start_date >= ?");
            params.add(java.sql.Date.valueOf(fromDate));
        }
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND end_date <= ?");
            params.add(java.sql.Date.valueOf(toDate));
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean insert(LeaveRequest lr) throws Exception {
        String sql = "INSERT INTO LeaveRequests (emp_id, leave_type_id, start_date, end_date, days, reason, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, lr.getEmpId());
            ps.setInt(2, lr.getLeaveTypeId());
            ps.setDate(3, new java.sql.Date(lr.getStartDate().getTime()));
            ps.setDate(4, new java.sql.Date(lr.getEndDate().getTime()));
            ps.setDouble(5, lr.getDays());
            ps.setString(6, lr.getReason());
            ps.setString(7, lr.getStatus());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) lr.setLeaveId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean cancel(int leaveId) throws Exception {
        System.out.println(">>>>>>>>>> CANCEL METHOD EXECUTED <<<<<<<<<<");
        String sql = "UPDATE LeaveRequests SET status = 'cancelled' WHERE leave_id = ? AND status = 'pending'";
        System.out.println("[DAO] cancel called with leaveId=" + leaveId);
        System.out.println("[DAO] SQL: " + sql);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, leaveId);
            int affected = ps.executeUpdate();
            System.out.println("[DAO] Affected rows: " + affected);
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    private LeaveRequest map(ResultSet rs) throws SQLException {
        LeaveRequest lr = new LeaveRequest();
        lr.setLeaveId(rs.getInt("leave_id"));
        lr.setEmpId(rs.getInt("emp_id"));
        lr.setLeaveTypeId(rs.getInt("leave_type_id"));
        lr.setStartDate(rs.getDate("start_date"));
        lr.setEndDate(rs.getDate("end_date"));
        lr.setDays(rs.getDouble("days"));
        lr.setReason(rs.getString("reason"));
        lr.setStatus(rs.getString("status"));
        lr.setApprovedByManager(getIntOrNull(rs, "approved_by_manager"));
        lr.setApprovedDate(rs.getDate("approved_date"));
        lr.setNotes(rs.getString("notes"));
        lr.setCreatedAt(rs.getTimestamp("created_at"));
        return lr;
    }

    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }
    // Lấy danh sách đơn nghỉ của nhân viên cấp dưới (theo managerId) có hỗ trợ lọc và phân trang
    public List<LeaveRequest> findPendingByManager(int managerId, String status, int offset, int limit) throws Exception {
        List<LeaveRequest> list = new ArrayList<>();
        String sql = "SELECT lr.* FROM LeaveRequests lr " +
                "JOIN Employees e ON lr.emp_id = e.emp_id " +
                "WHERE e.manager_id = ? ";
        if (status != null && !status.trim().isEmpty()) {
            sql += " AND lr.status = ? ";
        }
        sql += " ORDER BY lr.created_at DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, managerId);
            if (status != null && !status.trim().isEmpty()) {
                ps.setString(idx++, status);
            }
            ps.setInt(idx++, offset);
            ps.setInt(idx, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Đếm số lượng đơn của cấp dưới (dùng cho phân trang)
    public int countPendingByManager(int managerId, String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM LeaveRequests lr " +
                "JOIN Employees e ON lr.emp_id = e.emp_id " +
                "WHERE e.manager_id = ? ";
        if (status != null && !status.trim().isEmpty()) {
            sql += " AND lr.status = ? ";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            if (status != null && !status.trim().isEmpty()) {
                ps.setString(2, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Duyệt đơn (approve)
    public boolean approve(int leaveId, int approvedByManager, java.util.Date approvedDate, String notes) throws Exception {
        String sql = "UPDATE LeaveRequests SET status = 'approved', approved_by_manager = ?, approved_date = ?, notes = ? WHERE leave_id = ? AND status = 'pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, approvedByManager);
            ps.setDate(2, new java.sql.Date(approvedDate.getTime()));
            ps.setString(3, notes);
            ps.setInt(4, leaveId);
            int affected = ps.executeUpdate();
            System.out.println("[Approve] leaveId=" + leaveId + ", affected=" + affected);
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Từ chối đơn (reject)
    public boolean reject(int leaveId, int approvedByManager, java.util.Date approvedDate, String notes) throws Exception {
        String sql = "UPDATE LeaveRequests SET status = 'rejected', approved_by_manager = ?, approved_date = ?, notes = ? WHERE leave_id = ? AND status = 'pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, approvedByManager);
            ps.setDate(2, new java.sql.Date(approvedDate.getTime()));
            ps.setString(3, notes);
            ps.setInt(4, leaveId);
            int affected = ps.executeUpdate();
            System.out.println("[Reject] leaveId=" + leaveId + ", affected=" + affected);
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Map<String, Object>> findPendingByManagerWithNames(int managerId, String status, int offset, int limit) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT lr.leave_id, lr.start_date, lr.end_date, lr.days, lr.reason, lr.status, " +
                "e.first_name + ' ' + e.last_name AS employee_name, " +
                "lt.type_name AS leave_type_name " +
                "FROM LeaveRequests lr " +
                "INNER JOIN Employees e ON lr.emp_id = e.emp_id " +
                "INNER JOIN LeaveTypes lt ON lr.leave_type_id = lt.leave_type_id " +
                "WHERE e.manager_id = ? ";
        if (status != null && !status.isEmpty() && !"all".equals(status)) {
            sql += " AND lr.status = ? ";
        }
        sql += " ORDER BY lr.created_at DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, managerId);
            if (status != null && !status.isEmpty() && !"all".equals(status)) {
                ps.setString(idx++, status);
            }
            ps.setInt(idx++, offset);
            ps.setInt(idx, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("leaveId", rs.getInt("leave_id"));
                    row.put("employeeName", rs.getString("employee_name"));
                    row.put("leaveTypeName", rs.getString("leave_type_name"));
                    row.put("startDate", rs.getDate("start_date"));
                    row.put("endDate", rs.getDate("end_date"));
                    row.put("days", rs.getDouble("days"));
                    row.put("reason", rs.getString("reason"));
                    row.put("status", rs.getString("status"));
                    list.add(row);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public int countAllByStatus(String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM LeaveRequests WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Map<String, Object>> findRecentPendingWithDetails(int limit) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT TOP (?) lr.leave_id, lr.start_date, lr.end_date, lr.days, lr.reason, " +
                "e.first_name + ' ' + e.last_name AS employee_name, " +
                "lt.type_name AS leave_type_name " +
                "FROM LeaveRequests lr " +
                "JOIN Employees e ON lr.emp_id = e.emp_id " +
                "JOIN LeaveTypes lt ON lr.leave_type_id = lt.leave_type_id " +
                "WHERE lr.status = 'pending' " +
                "ORDER BY lr.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("leaveId", rs.getInt("leave_id"));
                    map.put("employeeName", rs.getString("employee_name"));
                    map.put("leaveTypeName", rs.getString("leave_type_name"));
                    map.put("startDate", rs.getDate("start_date"));
                    map.put("endDate", rs.getDate("end_date"));
                    map.put("days", rs.getDouble("days"));
                    map.put("reason", rs.getString("reason"));
                    list.add(map);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Lấy 5 đơn đã duyệt gần đây (kèm thông tin nhân viên và loại nghỉ)
    public List<Map<String, Object>> findRecentApprovedWithDetails(int limit) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT TOP (?) lr.leave_id, lr.start_date, lr.end_date, lr.days, lr.reason, " +
                "e.first_name + ' ' + e.last_name AS employee_name, " +
                "lt.type_name AS leave_type_name " +
                "FROM LeaveRequests lr " +
                "JOIN Employees e ON lr.emp_id = e.emp_id " +
                "JOIN LeaveTypes lt ON lr.leave_type_id = lt.leave_type_id " +
                "WHERE lr.status = 'approved' " +
                "ORDER BY lr.approved_date DESC";  // hoặc created_at DESC
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("leaveId", rs.getInt("leave_id"));
                    map.put("employeeName", rs.getString("employee_name"));
                    map.put("leaveTypeName", rs.getString("leave_type_name"));
                    map.put("startDate", rs.getDate("start_date"));
                    map.put("endDate", rs.getDate("end_date"));
                    map.put("days", rs.getDouble("days"));
                    map.put("reason", rs.getString("reason"));
                    list.add(map);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}