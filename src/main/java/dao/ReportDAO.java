package dao;

import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    /**
     * Lấy báo cáo chi tiết từng nhân viên trong nhóm của manager,
     * trong khoảng thời gian từ fromDate đến toDate.
     * @param managerId ID của manager
     * @param fromDate ngày bắt đầu (java.sql.Date)
     * @param toDate ngày kết thúc (java.sql.Date)
     * @return List<Map<String, Object>> mỗi Map chứa: empId, fullName, avgKpi, totalLeaves, totalOtHours
     */
    public List<Map<String, Object>> getTeamReport(int managerId, Date fromDate, Date toDate) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql =
                "SELECT " +
                        "    e.emp_id, " +
                        "    e.first_name, " +
                        "    e.last_name, " +
                        "    COALESCE(AVG(k.score), 0) AS avg_kpi, " +
                        "    COALESCE(SUM(CASE WHEN lr.status = 'approved' AND lr.start_date BETWEEN ? AND ? THEN lr.days ELSE 0 END), 0) AS total_leaves, " +
                        "    COALESCE(SUM(CASE WHEN ot.status = 'approved' AND ot.ot_date BETWEEN ? AND ? THEN ot.hours ELSE 0 END), 0) AS total_ot_hours " +
                        "FROM Employees e " +
                        "LEFT JOIN KPI k ON e.emp_id = k.emp_id " +
                        "    AND k.created_date BETWEEN ? AND ? " +
                        "LEFT JOIN LeaveRequests lr ON e.emp_id = lr.emp_id " +
                        "LEFT JOIN OvertimeRequests ot ON e.emp_id = ot.emp_id " +
                        "WHERE e.manager_id = ? " +
                        "GROUP BY e.emp_id, e.first_name, e.last_name " +
                        "ORDER BY e.last_name";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Set các tham số cho BETWEEN (6 lần)
            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);
            ps.setDate(3, fromDate);
            ps.setDate(4, toDate);
            ps.setDate(5, fromDate);
            ps.setDate(6, toDate);
            ps.setInt(7, managerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("empId", rs.getInt("emp_id"));
                    row.put("fullName", rs.getString("first_name") + " " + rs.getString("last_name"));
                    row.put("avgKpi", rs.getBigDecimal("avg_kpi"));
                    row.put("totalLeaves", rs.getInt("total_leaves"));
                    row.put("totalOtHours", rs.getDouble("total_ot_hours"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy tổng hợp báo cáo cho nhóm của manager trong khoảng thời gian.
     * @param managerId ID của manager
     * @param fromDate ngày bắt đầu
     * @param toDate ngày kết thúc
     * @return Map chứa: totalEmployees, avgKpiTeam, totalLeaveDays, totalOtHours
     */
    public Map<String, Object> getTeamSummary(int managerId, Date fromDate, Date toDate) throws Exception {
        Map<String, Object> summary = new HashMap<>();
        String sql =
                "SELECT " +
                        "    COUNT(DISTINCT e.emp_id) AS total_employees, " +
                        "    COALESCE(AVG(k.score), 0) AS avg_kpi_team, " +
                        "    COALESCE(SUM(CASE WHEN lr.status = 'approved' AND lr.start_date BETWEEN ? AND ? THEN lr.days ELSE 0 END), 0) AS total_leave_days, " +
                        "    COALESCE(SUM(CASE WHEN ot.status = 'approved' AND ot.ot_date BETWEEN ? AND ? THEN ot.hours ELSE 0 END), 0) AS total_ot_hours " +
                        "FROM Employees e " +
                        "LEFT JOIN KPI k ON e.emp_id = k.emp_id " +
                        "    AND k.created_date BETWEEN ? AND ? " +
                        "LEFT JOIN LeaveRequests lr ON e.emp_id = lr.emp_id " +
                        "LEFT JOIN OvertimeRequests ot ON e.emp_id = ot.emp_id " +
                        "WHERE e.manager_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, fromDate);
            ps.setDate(2, toDate);
            ps.setDate(3, fromDate);
            ps.setDate(4, toDate);
            ps.setDate(5, fromDate);
            ps.setDate(6, toDate);
            ps.setInt(7, managerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary.put("totalEmployees", rs.getInt("total_employees"));
                    summary.put("avgKpiTeam", rs.getBigDecimal("avg_kpi_team"));
                    summary.put("totalLeaveDays", rs.getDouble("total_leave_days"));
                    summary.put("totalOtHours", rs.getDouble("total_ot_hours"));
                } else {
                    // Trường hợp không có nhân viên
                    summary.put("totalEmployees", 0);
                    summary.put("avgKpiTeam", BigDecimal.ZERO);
                    summary.put("totalLeaveDays", 0.0);
                    summary.put("totalOtHours", 0.0);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return summary;
    }
    // Thêm vào ReportDAO.java
    public List<Map<String, Object>> getHRReport(int month, int year, Integer departmentId) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT " +
                        "e.emp_id, e.first_name, e.last_name, d.dept_name, p.pos_name, " +
                        "COALESCE(AVG(k.score), 0) as avg_kpi, " +
                        "COALESCE(SUM(CASE WHEN lr.status = 'approved' AND MONTH(lr.start_date)=? AND YEAR(lr.start_date)=? THEN lr.days ELSE 0 END), 0) as total_leaves, " +
                        "COALESCE(SUM(CASE WHEN ot.status = 'approved' AND MONTH(ot.ot_date)=? AND YEAR(ot.ot_date)=? THEN ot.hours ELSE 0 END), 0) as total_ot_hours, " +
                        "COALESCE(pay.total_net, 0) as total_net_salary " +
                        "FROM Employees e " +
                        "LEFT JOIN Departments d ON e.department_id = d.dept_id " +
                        "LEFT JOIN Positions p ON e.position_id = p.pos_id " +
                        "LEFT JOIN KPI k ON e.emp_id = k.emp_id AND k.month = ? AND k.year = ? " +
                        "LEFT JOIN LeaveRequests lr ON e.emp_id = lr.emp_id " +
                        "LEFT JOIN OvertimeRequests ot ON e.emp_id = ot.emp_id " +
                        "LEFT JOIN Payroll pay ON e.emp_id = pay.emp_id AND pay.month = ? AND pay.year = ? " +
                        "WHERE e.status = 'active' "
        );
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
        }
        sql.append(" GROUP BY e.emp_id, e.first_name, e.last_name, d.dept_name, p.pos_name, pay.total_net ORDER BY e.last_name");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, month); ps.setInt(idx++, year); // for leaves
            ps.setInt(idx++, month); ps.setInt(idx++, year); // for OT
            ps.setInt(idx++, month); ps.setInt(idx++, year); // for KPI
            ps.setInt(idx++, month); ps.setInt(idx++, year); // for payroll
            if (departmentId != null) ps.setInt(idx, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("empId", rs.getInt("emp_id"));
                    row.put("fullName", rs.getString("first_name") + " " + rs.getString("last_name"));
                    row.put("department", rs.getString("dept_name"));
                    row.put("position", rs.getString("pos_name"));
                    row.put("avgKpi", rs.getBigDecimal("avg_kpi"));
                    row.put("totalLeaves", rs.getDouble("total_leaves"));
                    row.put("totalOtHours", rs.getDouble("total_ot_hours"));
                    row.put("totalNetSalary", rs.getBigDecimal("total_net_salary"));
                    list.add(row);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Map<String, Object> getHRSummary(int month, int year, Integer departmentId) throws Exception {
        Map<String, Object> summary = new HashMap<>();
        StringBuilder sql = new StringBuilder(
                "SELECT " +
                        "COUNT(DISTINCT e.emp_id) as total_employees, " +
                        "COALESCE(AVG(k.score), 0) as avg_kpi_all, " +
                        "COALESCE(SUM(CASE WHEN lr.status = 'approved' AND MONTH(lr.start_date)=? AND YEAR(lr.start_date)=? THEN lr.days ELSE 0 END), 0) as total_leave_days, " +
                        "COALESCE(SUM(CASE WHEN ot.status = 'approved' AND MONTH(ot.ot_date)=? AND YEAR(ot.ot_date)=? THEN ot.hours ELSE 0 END), 0) as total_ot_hours, " +
                        "COALESCE(SUM(pay.total_net), 0) as total_salary_cost " +
                        "FROM Employees e " +
                        "LEFT JOIN KPI k ON e.emp_id = k.emp_id AND k.month = ? AND k.year = ? " +
                        "LEFT JOIN LeaveRequests lr ON e.emp_id = lr.emp_id " +
                        "LEFT JOIN OvertimeRequests ot ON e.emp_id = ot.emp_id " +
                        "LEFT JOIN Payroll pay ON e.emp_id = pay.emp_id AND pay.month = ? AND pay.year = ? " +
                        "WHERE e.status = 'active' "
        );
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, month); ps.setInt(idx++, year);
            ps.setInt(idx++, month); ps.setInt(idx++, year);
            ps.setInt(idx++, month); ps.setInt(idx++, year);
            ps.setInt(idx++, month); ps.setInt(idx++, year);
            if (departmentId != null) ps.setInt(idx, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary.put("totalEmployees", rs.getInt("total_employees"));
                    summary.put("avgKpiAll", rs.getBigDecimal("avg_kpi_all"));
                    summary.put("totalLeaveDays", rs.getDouble("total_leave_days"));
                    summary.put("totalOtHours", rs.getDouble("total_ot_hours"));
                    summary.put("totalSalaryCost", rs.getBigDecimal("total_salary_cost"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return summary;
    }
}