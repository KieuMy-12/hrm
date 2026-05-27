package dao;

import model.SalaryIncreaseRequest;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalaryIncreaseRequestDAO {

    // Lấy danh sách đề xuất của một manager
    public List<SalaryIncreaseRequest> findByManager(int managerId) throws Exception {
        List<SalaryIncreaseRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM SalaryIncreaseRequests WHERE requested_by_manager = ? ORDER BY requested_date DESC";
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
    public List<SalaryIncreaseRequest> findByStatus(String status) throws Exception {
        List<SalaryIncreaseRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM SalaryIncreaseRequests WHERE status = ? ORDER BY requested_date ASC";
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
    public boolean insert(SalaryIncreaseRequest req) throws Exception {
        String sql = "INSERT INTO SalaryIncreaseRequests (emp_id, requested_by_manager, requested_date, current_salary, proposed_salary, kpi_reference, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, req.getEmpId());
            ps.setInt(2, req.getRequestedByManager());
            ps.setDate(3, new java.sql.Date(req.getRequestedDate().getTime()));
            ps.setBigDecimal(4, req.getCurrentSalary());
            ps.setBigDecimal(5, req.getProposedSalary());
            ps.setString(6, req.getKpiReference());
            ps.setString(7, req.getStatus());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) req.setReqId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Cập nhật trạng thái (HR duyệt/từ chối)
    public boolean updateStatus(int reqId, String status, int approvedByHr, java.util.Date approvedDate) throws Exception {
        String sql = "UPDATE SalaryIncreaseRequests SET status = ?, approved_by_hr = ?, approved_date = ? WHERE req_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, approvedByHr);
            ps.setDate(3, new java.sql.Date(approvedDate.getTime()));
            ps.setInt(4, reqId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Xóa đề xuất (chỉ khi còn pending, Manager có thể hủy)
    public boolean delete(int reqId) throws Exception {
        String sql = "DELETE FROM SalaryIncreaseRequests WHERE req_id = ? AND status = 'pending'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reqId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private SalaryIncreaseRequest map(ResultSet rs) throws SQLException {
        SalaryIncreaseRequest r = new SalaryIncreaseRequest();
        r.setReqId(rs.getInt("req_id"));
        r.setEmpId(rs.getInt("emp_id"));
        r.setRequestedByManager(rs.getInt("requested_by_manager"));
        r.setRequestedDate(rs.getDate("requested_date"));
        r.setCurrentSalary(rs.getBigDecimal("current_salary"));
        r.setProposedSalary(rs.getBigDecimal("proposed_salary"));
        r.setKpiReference(rs.getString("kpi_reference"));
        r.setStatus(rs.getString("status"));
        r.setApprovedByHr(getIntOrNull(rs, "approved_by_hr"));
        r.setApprovedDate(rs.getDate("approved_date"));
        return r;
    }

    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }
}