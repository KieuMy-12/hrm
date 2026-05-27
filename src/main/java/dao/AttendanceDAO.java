package dao;

import model.Attendance;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // Lấy bản ghi theo ID
    public Attendance findById(int attId) throws Exception {
        String sql = "SELECT * FROM Attendance WHERE att_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Lấy danh sách chấm công của một nhân viên trong tháng
    public List<Attendance> findByEmployeeAndMonth(int empId, int month, int year) throws Exception {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM Attendance WHERE emp_id = ? AND MONTH(work_date) = ? AND YEAR(work_date) = ? ORDER BY work_date";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Lấy danh sách chấm công tất cả nhân viên trong tháng (có thể lọc theo phòng ban)
    public List<Attendance> findAllByMonth(int month, int year, Integer departmentId) throws Exception {
        List<Attendance> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT a.* FROM Attendance a JOIN Employees e ON a.emp_id = e.emp_id WHERE MONTH(a.work_date) = ? AND YEAR(a.work_date) = ?");
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
        }
        sql.append(" ORDER BY e.last_name, a.work_date");
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, month);
            ps.setInt(idx++, year);
            if (departmentId != null) ps.setInt(idx, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // Thêm hoặc cập nhật bản ghi chấm công (upsert)
    public boolean save(Attendance att) throws Exception {
        Attendance existing = findByEmployeeAndDate(att.getEmpId(), (Date) att.getWorkDate());
        if (existing == null) {
            String sql = "INSERT INTO Attendance (emp_id, work_date, check_in, check_out, is_late, is_absent) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, att.getEmpId());
                ps.setDate(2, (Date) att.getWorkDate());
                ps.setTime(3, att.getCheckIn());
                ps.setTime(4, att.getCheckOut());
                ps.setBoolean(5, att.isLate());
                ps.setBoolean(6, att.isAbsent());
                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) att.setAttId(rs.getInt(1));
                    }
                    return true;
                }
            } catch (SQLException e) { e.printStackTrace(); }
        } else {
            String sql = "UPDATE Attendance SET check_in = ?, check_out = ?, is_late = ?, is_absent = ? WHERE att_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setTime(1, att.getCheckIn());
                ps.setTime(2, att.getCheckOut());
                ps.setBoolean(3, att.isLate());
                ps.setBoolean(4, att.isAbsent());
                ps.setInt(5, existing.getAttId());
                return ps.executeUpdate() > 0;
            } catch (SQLException e) { e.printStackTrace(); }
        }
        return false;
    }

    // Xóa bản ghi
    public boolean delete(int attId) throws Exception {
        String sql = "DELETE FROM Attendance WHERE att_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Helper: tìm theo nhân viên và ngày
    private Attendance findByEmployeeAndDate(int empId, Date workDate) throws Exception {
        String sql = "SELECT * FROM Attendance WHERE emp_id = ? AND work_date = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setDate(2, workDate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private Attendance map(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setAttId(rs.getInt("att_id"));
        a.setEmpId(rs.getInt("emp_id"));
        a.setWorkDate(rs.getDate("work_date"));
        a.setCheckIn(rs.getTime("check_in"));
        a.setCheckOut(rs.getTime("check_out"));
        a.setLate(rs.getBoolean("is_late"));
        a.setAbsent(rs.getBoolean("is_absent"));
        a.setActualWorkingHours(rs.getInt("actual_working_hours"));
        return a;
    }
}