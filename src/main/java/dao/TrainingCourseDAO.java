package dao;

import model.TrainingCourse;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainingCourseDAO {

    public List<TrainingCourse> findOpenWithKeyword(String keyword, int offset, int limit) throws Exception {
        List<TrainingCourse> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM TrainingCourses WHERE status IN ('upcoming', 'ongoing') AND end_date >= CAST(GETDATE() AS DATE)");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND course_name LIKE ?");
        }
        sql.append(" ORDER BY start_date OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(idx++, "%" + keyword + "%");
            }
            ps.setInt(idx++, offset);
            ps.setInt(idx, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countOpenWithKeyword(String keyword) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM TrainingCourses WHERE status IN ('upcoming', 'ongoing') AND end_date >= CAST(GETDATE() AS DATE)");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND course_name LIKE ?");
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public TrainingCourse findById(int id) throws Exception {
        String sql = "SELECT * FROM TrainingCourses WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private TrainingCourse map(ResultSet rs) throws SQLException {
        TrainingCourse tc = new TrainingCourse();
        tc.setCourseId(rs.getInt("course_id"));
        tc.setCourseName(rs.getString("course_name"));
        tc.setDescription(rs.getString("description"));
        tc.setStartDate(rs.getDate("start_date"));
        tc.setEndDate(rs.getDate("end_date"));
        tc.setMaxParticipants(rs.getInt("max_participants"));
        tc.setStatus(rs.getString("status"));
        tc.setCreatedByHr(rs.getInt("created_by_hr"));
        return tc;
    }
    public int countByStatus(String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM TrainingCourses WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    public int countWithFilters(String keyword, String status) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM TrainingCourses WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND course_name LIKE ?");
            params.add("%" + keyword + "%");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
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
    public boolean insert(TrainingCourse course) throws Exception {
        String sql = "INSERT INTO TrainingCourses (course_name, description, start_date, end_date, max_participants, status, created_by_hr) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, course.getCourseName());
            ps.setString(2, course.getDescription());
            ps.setDate(3, new java.sql.Date(course.getStartDate().getTime()));
            ps.setDate(4, new java.sql.Date(course.getEndDate().getTime()));
            ps.setObject(5, course.getMaxParticipants(), Types.INTEGER);
            ps.setString(6, course.getStatus());
            ps.setInt(7, course.getCreatedByHr());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) course.setCourseId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(TrainingCourse course) throws Exception {
        String sql = "UPDATE TrainingCourses SET course_name=?, description=?, start_date=?, end_date=?, max_participants=?, status=? WHERE course_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseName());
            ps.setString(2, course.getDescription());
            ps.setDate(3, new java.sql.Date(course.getStartDate().getTime()));
            ps.setDate(4, new java.sql.Date(course.getEndDate().getTime()));
            ps.setObject(5, course.getMaxParticipants(), Types.INTEGER);
            ps.setString(6, course.getStatus());
            ps.setInt(7, course.getCourseId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int courseId) throws Exception {
        String sql = "DELETE FROM TrainingCourses WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public List<TrainingCourse> findAll() throws Exception {
        List<TrainingCourse> list = new ArrayList<>();
        String sql = "SELECT * FROM TrainingCourses ORDER BY start_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public List<TrainingCourse> findAllWithFilters(String keyword, String status, int offset, int limit) throws Exception {
        List<TrainingCourse> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM TrainingCourses WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND course_name LIKE ?");
            params.add("%" + keyword + "%");
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY start_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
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
    public List<TrainingCourse> findUpcoming(int limit) throws Exception {
        List<TrainingCourse> list = new ArrayList<>();
        String sql = "SELECT TOP (?) course_id, course_name, description, start_date, end_date, max_participants, status, created_by_hr FROM TrainingCourses WHERE status = 'upcoming' ORDER BY start_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}