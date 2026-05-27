package dao;

import model.RecruitmentRequest;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecruitmentRequestDAO {

    // Lấy danh sách đề xuất của một manager
    public List<RecruitmentRequest> findByManager(int managerId) throws Exception {
        List<RecruitmentRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM RecruitmentRequests WHERE manager_id = ? ORDER BY created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Lấy danh sách đề xuất theo trạng thái (cho HR)
    public List<RecruitmentRequest> findByStatus(String status) throws Exception {
        List<RecruitmentRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM RecruitmentRequests WHERE status = ? ORDER BY created_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Thêm mới đề xuất
    public boolean insert(RecruitmentRequest req) throws Exception {
        String sql = "INSERT INTO RecruitmentRequests (manager_id, position_id, department_id, reason, status, created_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, req.getManagerId());
            ps.setInt(2, req.getPositionId());
            ps.setInt(3, req.getDepartmentId());
            ps.setString(4, req.getReason());
            ps.setString(5, req.getStatus());
            ps.setDate(6, new java.sql.Date(req.getCreatedDate().getTime()));
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) req.setRequestId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Cập nhật trạng thái (HR duyệt/từ chối)
    public boolean updateStatus(int requestId, String status, int approvedByHr, Date approvedDate) throws Exception {
        String sql = "UPDATE RecruitmentRequests SET status = ?, approved_by_hr = ?, approved_date = ? WHERE request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, approvedByHr);
            ps.setDate(3, new java.sql.Date(approvedDate.getTime()));
            ps.setInt(4, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Xóa đề xuất (chỉ khi còn pending, Manager có thể hủy)
    public boolean delete(int requestId) throws Exception {
        String sql = "DELETE FROM RecruitmentRequests WHERE request_id = ? AND status = 'pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private RecruitmentRequest map(ResultSet rs) throws SQLException {
        RecruitmentRequest r = new RecruitmentRequest();
        r.setRequestId(rs.getInt("request_id"));
        r.setManagerId(rs.getInt("manager_id"));
        r.setPositionId(rs.getInt("position_id"));
        r.setDepartmentId(rs.getInt("department_id"));
        r.setReason(rs.getString("reason"));
        r.setStatus(rs.getString("status"));
        r.setCreatedDate(rs.getDate("created_date"));
        r.setApprovedByHr(getIntOrNull(rs, "approved_by_hr"));
        r.setApprovedDate(rs.getDate("approved_date"));
        return r;
    }

    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }
    public List<RecruitmentRequest> findByStatusWithPagination(String status, int offset, int limit) throws Exception {
        List<RecruitmentRequest> list = new ArrayList<>();
        String sql;
        if ("all".equalsIgnoreCase(status)) {
            sql = "SELECT * FROM RecruitmentRequests ORDER BY created_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        } else {
            sql = "SELECT * FROM RecruitmentRequests WHERE status = ? ORDER BY created_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            if (!"all".equalsIgnoreCase(status)) {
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

    public int countByStatus(String status) throws Exception {
        String sql;
        if ("all".equalsIgnoreCase(status)) {
            sql = "SELECT COUNT(*) FROM RecruitmentRequests";
        } else {
            sql = "SELECT COUNT(*) FROM RecruitmentRequests WHERE status = ?";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!"all".equalsIgnoreCase(status)) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}