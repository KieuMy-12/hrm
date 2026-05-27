package dao;

import model.TrainingRegistration;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrainingRegistrationDAO {

    public boolean isRegistered(int courseId, int empId) throws Exception {
        String sql = "SELECT 1 FROM TrainingRegistrations WHERE course_id = ? AND emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setInt(2, empId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean register(int courseId, int empId) throws Exception {
        String sql = "INSERT INTO TrainingRegistrations (course_id, emp_id, registration_date, completion_status) VALUES (?, ?, CAST(GETDATE() AS DATE), 0)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setInt(2, empId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<TrainingRegistration> findByEmployee(int empId) throws Exception {
        List<TrainingRegistration> list = new ArrayList<>();
        String sql = "SELECT * FROM TrainingRegistrations WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private TrainingRegistration map(ResultSet rs) throws SQLException {
        TrainingRegistration tr = new TrainingRegistration();
        tr.setRegId(rs.getInt("reg_id"));
        tr.setCourseId(rs.getInt("course_id"));
        tr.setEmpId(rs.getInt("emp_id"));
        tr.setRegistrationDate(rs.getDate("registration_date"));
        tr.setCompletionStatus(rs.getBoolean("completion_status"));
        tr.setCompletionDate(rs.getDate("completion_date"));
        return tr;
    }
    public List<Map<String, Object>> findRegistrationsWithCourseName(int empId) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT tr.reg_id, tr.course_id, tr.registration_date, tr.completion_status, tr.completion_date, tc.course_name " +
                "FROM TrainingRegistrations tr JOIN TrainingCourses tc ON tr.course_id = tc.course_id " +
                "WHERE tr.emp_id = ? ORDER BY tr.registration_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("regId", rs.getInt("reg_id"));
                    map.put("courseId", rs.getInt("course_id"));
                    map.put("courseName", rs.getString("course_name"));
                    map.put("registrationDate", rs.getDate("registration_date"));
                    map.put("completionStatus", rs.getBoolean("completion_status"));
                    map.put("completionDate", rs.getDate("completion_date"));
                    list.add(map);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    // Thêm vào TrainingRegistrationDAO
    // Trong TrainingRegistrationDAO
    public List<Map<String, Object>> findRegistrationsByCourse(int courseId) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT tr.reg_id, tr.emp_id, tr.registration_date, tr.completion_status, tr.completion_date, " +
                "e.first_name, e.last_name, u.email " +  // lấy email từ Users
                "FROM TrainingRegistrations tr " +
                "JOIN Employees e ON tr.emp_id = e.emp_id " +
                "JOIN Users u ON e.user_id = u.user_id " +
                "WHERE tr.course_id = ? " +
                "ORDER BY tr.registration_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("reg_id", rs.getInt("reg_id"));
                    row.put("emp_id", rs.getInt("emp_id"));
                    row.put("employeeName", rs.getString("first_name") + " " + rs.getString("last_name"));
                    row.put("email", rs.getString("email"));
                    row.put("registration_date", rs.getDate("registration_date"));
                    row.put("completion_status", rs.getBoolean("completion_status"));
                    row.put("completion_date", rs.getDate("completion_date"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateCompletionStatus(int regId, boolean completed, Date completionDate) throws Exception {
        String sql = "UPDATE TrainingRegistrations SET completion_status = ?, completion_date = ? WHERE reg_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, completed);
            ps.setDate(2, completionDate);
            ps.setInt(3, regId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
    public int countRegistrationsByCourse(int courseId) throws Exception {
        String sql = "SELECT COUNT(*) FROM TrainingRegistrations WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}