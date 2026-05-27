package dao;

import model.Payroll;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    // ==================== CRUD CƠ BẢN ====================

    public Payroll findById(int payrollId) throws Exception {
        String sql = "SELECT * FROM Payroll WHERE payroll_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payrollId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Payroll findByEmployeeAndMonth(int empId, int month, int year) throws Exception {
        String sql = "SELECT * FROM Payroll WHERE emp_id = ? AND month = ? AND year = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Payroll> findByEmployee(int empId) throws Exception {
        List<Payroll> list = new ArrayList<>();
        String sql = "SELECT * FROM Payroll WHERE emp_id = ? ORDER BY year DESC, month DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Payroll> findByMonth(int month, int year, Integer departmentId) throws Exception {
        List<Payroll> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT p.* FROM Payroll p JOIN Employees e ON p.emp_id = e.emp_id WHERE p.month = ? AND p.year = ?");
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
        }
        sql.append(" ORDER BY e.last_name");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            if (departmentId != null) ps.setInt(3, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Thêm mới bảng lương
    public boolean insert(Payroll payroll) throws Exception {
        String sql = "INSERT INTO Payroll (emp_id, month, year, base_salary, overtime_pay, allowance, bonus, deduction, status, calculated_date, approved_by_hr) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payroll.getEmpId());
            ps.setInt(2, payroll.getMonth());
            ps.setInt(3, payroll.getYear());
            ps.setBigDecimal(4, payroll.getBaseSalary());
            ps.setBigDecimal(5, payroll.getOvertimePay());
            ps.setBigDecimal(6, payroll.getAllowance());
            ps.setBigDecimal(7, payroll.getBonus());
            ps.setBigDecimal(8, payroll.getDeduction());
            ps.setString(9, payroll.getStatus());
            ps.setDate(10, new java.sql.Date(payroll.getCalculatedDate().getTime()));
            ps.setObject(11, payroll.getApprovedByHr(), Types.INTEGER);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) payroll.setPayrollId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Cập nhật bảng lương (dùng khi sửa lương)
    public boolean update(Payroll payroll) throws Exception {
        String sql = "UPDATE Payroll SET base_salary=?, overtime_pay=?, allowance=?, bonus=?, deduction=?, status=?, calculated_date=?, approved_by_hr=? WHERE payroll_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, payroll.getBaseSalary());
            ps.setBigDecimal(2, payroll.getOvertimePay());
            ps.setBigDecimal(3, payroll.getAllowance());
            ps.setBigDecimal(4, payroll.getBonus());
            ps.setBigDecimal(5, payroll.getDeduction());
            ps.setString(6, payroll.getStatus());
            ps.setDate(7, new java.sql.Date(payroll.getCalculatedDate().getTime()));
            ps.setObject(8, payroll.getApprovedByHr(), Types.INTEGER);
            ps.setInt(9, payroll.getPayrollId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Upsert: thêm nếu chưa có, cập nhật nếu đã có (dùng cho tính lương tự động)
    public boolean save(Payroll payroll) throws Exception {
        Payroll existing = findByEmployeeAndMonth(payroll.getEmpId(), payroll.getMonth(), payroll.getYear());
        if (existing != null) {
            payroll.setPayrollId(existing.getPayrollId());
            return update(payroll);
        } else {
            return insert(payroll);
        }
    }

    // Cập nhật trạng thái
    public boolean updateStatus(int payrollId, String status, Integer approvedByHr) throws Exception {
        String sql = "UPDATE Payroll SET status = ?, approved_by_hr = ? WHERE payroll_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setObject(2, approvedByHr, Types.INTEGER);
            ps.setInt(3, payrollId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Xóa bảng lương
    public boolean delete(int payrollId) throws Exception {
        String sql = "DELETE FROM Payroll WHERE payroll_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payrollId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Payroll map(ResultSet rs) throws SQLException {
        Payroll p = new Payroll();
        p.setPayrollId(rs.getInt("payroll_id"));
        p.setEmpId(rs.getInt("emp_id"));
        p.setMonth(rs.getInt("month"));
        p.setYear(rs.getInt("year"));
        p.setBaseSalary(rs.getBigDecimal("base_salary"));
        p.setOvertimePay(rs.getBigDecimal("overtime_pay"));
        p.setAllowance(rs.getBigDecimal("allowance"));
        p.setBonus(rs.getBigDecimal("bonus"));
        p.setDeduction(rs.getBigDecimal("deduction"));
        p.setTotalNet(rs.getBigDecimal("total_net"));
        p.setStatus(rs.getString("status"));
        p.setCalculatedDate(rs.getDate("calculated_date"));
        p.setApprovedByHr(getIntOrNull(rs, "approved_by_hr"));
        return p;
    }

    private Integer getIntOrNull(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : val;
    }
    public Payroll findSpecific(int empId, int month, int year) throws Exception {
        String sql = "SELECT * FROM Payroll WHERE emp_id = ? AND month = ? AND year = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}