package dao;

import model.TrainingCourse;
import model.TrainingMaterial;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainingMaterialDAO {

    public List<TrainingMaterial> findByCourse(int courseId) throws Exception {
        List<TrainingMaterial> list = new ArrayList<>();
        String sql = "SELECT * FROM TrainingMaterials WHERE course_id = ? ORDER BY uploaded_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(TrainingMaterial material) throws Exception {
        String sql = "INSERT INTO TrainingMaterials (course_id, material_type, material_name, file_path, image_url, video_url, external_link, uploaded_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, material.getCourseId());
            ps.setString(2, material.getMaterialType());
            ps.setString(3, material.getMaterialName());
            ps.setString(4, material.getFilePath());
            ps.setString(5, material.getImageUrl());
            ps.setString(6, material.getVideoUrl());
            ps.setString(7, material.getExternalLink());
            ps.setInt(8, material.getUploadedBy());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) material.setMaterialId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int materialId) throws Exception {
        String sql = "DELETE FROM TrainingMaterials WHERE material_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, materialId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private TrainingMaterial map(ResultSet rs) throws SQLException {
        TrainingMaterial tm = new TrainingMaterial();
        tm.setMaterialId(rs.getInt("material_id"));
        tm.setCourseId(rs.getInt("course_id"));
        tm.setMaterialType(rs.getString("material_type"));
        tm.setMaterialName(rs.getString("material_name"));
        tm.setFilePath(rs.getString("file_path"));
        tm.setImageUrl(rs.getString("image_url"));
        tm.setVideoUrl(rs.getString("video_url"));
        tm.setExternalLink(rs.getString("external_link"));
        tm.setUploadedAt(rs.getTimestamp("uploaded_at"));
        tm.setUploadedBy(rs.getInt("uploaded_by"));
        return tm;
    }
    public static List<TrainingMaterial> findByCourseId(int courseId) throws Exception {
        List<TrainingMaterial> list = new ArrayList<>();
        String sql = "SELECT * FROM TrainingMaterials WHERE course_id = ? ORDER BY material_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TrainingMaterial m = new TrainingMaterial();
                    m.setMaterialId(rs.getInt("material_id"));
                    m.setCourseId(rs.getInt("course_id"));
                    m.setMaterialType(rs.getString("material_type"));
                    m.setMaterialName(rs.getString("material_name"));
                    m.setFilePath(rs.getString("file_path"));
                    m.setImageUrl(rs.getString("image_url"));
                    m.setVideoUrl(rs.getString("video_url"));
                    m.setExternalLink(rs.getString("external_link"));
                    m.setUploadedAt(rs.getTimestamp("uploaded_at"));
                    m.setUploadedBy(rs.getInt("uploaded_by"));
                    list.add(m);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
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

}