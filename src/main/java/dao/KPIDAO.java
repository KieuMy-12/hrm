package dao;

import model.KPI;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KPIDAO {
    public List<KPI> findByEmployee(int empId) throws Exception {
        List<KPI> list = new ArrayList<>();
        String sql = "SELECT * FROM KPI WHERE emp_id = ? ORDER BY year DESC, month DESC";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<KPI> findByManagerAndMonth(int managerId, Integer month, Integer year) throws Exception {
        List<KPI> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT k.* FROM KPI k JOIN Employees e ON k.emp_id = e.emp_id WHERE e.manager_id = ?");
        if (month != null) sql.append(" AND k.month = ?");
        if (year != null) sql.append(" AND k.year = ?");
        sql.append(" ORDER BY k.year DESC, k.month DESC");
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, managerId);
            if (month != null) ps.setInt(idx++, month);
            if (year != null) ps.setInt(idx++, year);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public KPI findSpecific(int empId, int month, int year) throws Exception {
        String sql = "SELECT * FROM KPI WHERE emp_id = ? AND month = ? AND year = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId); ps.setInt(2, month); ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insertOrUpdate(KPI kpi) throws Exception {
        KPI existing = findSpecific(kpi.getEmpId(), kpi.getMonth(), kpi.getYear());
        if (existing == null) {
            String sql = "INSERT INTO KPI (emp_id, month, year, score, comments, manager_id, created_date) VALUES (?,?,?,?,?,?,?)";
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, kpi.getEmpId()); ps.setInt(2, kpi.getMonth()); ps.setInt(3, kpi.getYear());
                ps.setBigDecimal(4, kpi.getScore()); ps.setString(5, kpi.getComments());
                ps.setInt(6, kpi.getManagerId()); ps.setDate(7, new java.sql.Date(kpi.getCreatedDate().getTime()));
                return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            String sql = "UPDATE KPI SET score = ?, comments = ?, manager_id = ?, created_date = ? WHERE emp_id = ? AND month = ? AND year = ?";
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setBigDecimal(1, kpi.getScore()); ps.setString(2, kpi.getComments());
                ps.setInt(3, kpi.getManagerId()); ps.setDate(4, new java.sql.Date(kpi.getCreatedDate().getTime()));
                ps.setInt(5, kpi.getEmpId()); ps.setInt(6, kpi.getMonth()); ps.setInt(7, kpi.getYear());
                return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }

    private KPI map(ResultSet rs) throws SQLException {
        KPI k = new KPI();
        k.setKpiId(rs.getInt("kpi_id"));
        k.setEmpId(rs.getInt("emp_id"));
        k.setMonth(rs.getInt("month"));
        k.setYear(rs.getInt("year"));
        k.setScore(rs.getBigDecimal("score"));
        k.setComments(rs.getString("comments"));
        k.setManagerId(rs.getInt("manager_id"));
        k.setCreatedDate(rs.getDate("created_date"));
        return k;
    }
}