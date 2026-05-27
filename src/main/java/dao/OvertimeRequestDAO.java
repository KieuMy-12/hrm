package dao;

import model.OvertimeRequest;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OvertimeRequestDAO {

    public List<OvertimeRequest> findByEmployeeWithFilters(int empId, String status, String fromDate, String toDate, int offset, int limit) throws Exception {
        List<OvertimeRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM OvertimeRequests WHERE emp_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(empId);
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND ot_date >= ?");
            params.add(java.sql.Date.valueOf(fromDate));
        }
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND ot_date <= ?");
            params.add(java.sql.Date.valueOf(toDate));
        }
        sql.append(" ORDER BY ot_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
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

    public int countByEmployeeWithFilters(int empId, String status, String fromDate, String toDate) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM OvertimeRequests WHERE emp_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(empId);
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (fromDate != null && !fromDate.trim().isEmpty()) {
            sql.append(" AND ot_date >= ?");
            params.add(java.sql.Date.valueOf(fromDate));
        }
        if (toDate != null && !toDate.trim().isEmpty()) {
            sql.append(" AND ot_date <= ?");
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

    public boolean insert(OvertimeRequest ot) throws Exception {
        String sql = "INSERT INTO OvertimeRequests (emp_id, ot_date, hours, reason, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ot.getEmpId());
            ps.setDate(2, new java.sql.Date(ot.getOtDate().getTime()));
            ps.setDouble(3, ot.getHours());
            ps.setString(4, ot.getReason());
            ps.setString(5, ot.getStatus());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) ot.setOtId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean cancel(int otId) throws Exception {
        String sql = "UPDATE OvertimeRequests SET status = 'rejected' WHERE ot_id = ? AND status = 'pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, otId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private OvertimeRequest map(ResultSet rs) throws SQLException {
        OvertimeRequest ot = new OvertimeRequest();
        ot.setOtId(rs.getInt("ot_id"));
        ot.setEmpId(rs.getInt("emp_id"));
        ot.setOtDate(rs.getDate("ot_date"));
        ot.setHours(rs.getDouble("hours"));
        ot.setReason(rs.getString("reason"));
        ot.setStatus(rs.getString("status"));
        ot.setApprovedByManager(getIntOrNull(rs, "approved_by_manager"));
        ot.setApprovedDate(rs.getDate("approved_date"));
        ot.setCreatedAt(rs.getTimestamp("created_at"));
        return ot;
    }

    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }
    // Lấy danh sách đơn OT của nhân viên cấp dưới (theo managerId) có hỗ trợ lọc và phân trang
    public List<OvertimeRequest> findPendingByManager(int managerId, String status, int offset, int limit) throws Exception {
        List<OvertimeRequest> list = new ArrayList<>();
        String sql = "SELECT ot.* FROM OvertimeRequests ot " +
                "JOIN Employees e ON ot.emp_id = e.emp_id " +
                "WHERE e.manager_id = ? ";
        if (status != null && !status.trim().isEmpty() && !"all".equals(status)) {
            sql += " AND ot.status = ? ";
        }
        sql += " ORDER BY ot.ot_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, managerId);
            if (status != null && !status.trim().isEmpty() && !"all".equals(status)) {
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

    // Đếm số lượng đơn OT của cấp dưới (dùng cho phân trang)
    public int countPendingByManager(int managerId, String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM OvertimeRequests ot " +
                "JOIN Employees e ON ot.emp_id = e.emp_id " +
                "WHERE e.manager_id = ? ";
        if (status != null && !status.trim().isEmpty() && !"all".equals(status)) {
            sql += " AND ot.status = ? ";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setInt(idx++, managerId);
            if (status != null && !status.trim().isEmpty() && !"all".equals(status)) {
                ps.setString(idx++, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Duyệt OT (approve)
    public boolean approveOT(int otId, int approvedByManager, java.util.Date approvedDate, String notes) throws Exception {
        String sql = "UPDATE OvertimeRequests SET status = 'approved', approved_by_manager = ?, approved_date = ?, reason = CONCAT(reason, ' (Ghi chú: ', ?, ')') WHERE ot_id = ? AND status = 'pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, approvedByManager);
            ps.setDate(2, new java.sql.Date(approvedDate.getTime()));
            ps.setString(3, notes != null ? notes : "");
            ps.setInt(4, otId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Từ chối OT (reject)
    public boolean rejectOT(int otId, int approvedByManager, java.util.Date approvedDate, String notes) throws Exception {
        String sql = "UPDATE OvertimeRequests SET status = 'rejected', approved_by_manager = ?, approved_date = ?, reason = CONCAT(reason, ' (Lý do từ chối: ', ?, ')') WHERE ot_id = ? AND status = 'pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, approvedByManager);
            ps.setDate(2, new java.sql.Date(approvedDate.getTime()));
            ps.setString(3, notes != null ? notes : "");
            ps.setInt(4, otId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
    public double getTotalApprovedHoursByMonth(int empId, int month, int year) throws Exception {
        String sql = "SELECT COALESCE(SUM(hours), 0) FROM OvertimeRequests WHERE emp_id = ? AND status = 'approved' AND MONTH(ot_date) = ? AND YEAR(ot_date) = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public List<Map<String, Object>> findPendingByManagerWithNames(int managerId, String status, int offset, int limit) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT ot.ot_id, ot.ot_date, ot.hours, ot.reason, ot.status, " +
                "e.first_name + ' ' + e.last_name AS employee_name " +
                "FROM OvertimeRequests ot " +
                "INNER JOIN Employees e ON ot.emp_id = e.emp_id " +
                "WHERE e.manager_id = ? ";
        if (status != null && !status.isEmpty() && !"all".equals(status)) {
            sql += " AND ot.status = ? ";
        }
        sql += " ORDER BY ot.ot_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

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
                    row.put("otId", rs.getInt("ot_id"));
                    row.put("employeeName", rs.getString("employee_name"));
                    row.put("otDate", rs.getDate("ot_date"));
                    row.put("hours", rs.getDouble("hours"));
                    row.put("reason", rs.getString("reason"));
                    row.put("status", rs.getString("status"));
                    list.add(row);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }


}