package dao;

import model.RecruitmentPost;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecruitmentPostDAO {

    public RecruitmentPost findById(int id) throws Exception {
        String sql = "SELECT * FROM RecruitmentPosts WHERE post_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<RecruitmentPost> findAllWithFilters(String status, String keyword, int offset, int limit) throws Exception {
        List<RecruitmentPost> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM RecruitmentPosts WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + keyword + "%");
        }
        sql.append(" ORDER BY posted_date DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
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

    public int countWithFilters(String status, String keyword) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM RecruitmentPosts WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + keyword + "%");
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

    public boolean insert(RecruitmentPost post) throws Exception {
        String sql = "INSERT INTO RecruitmentPosts (title, description, requirements, posted_date, expiry_date, status, created_by) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getDescription());
            ps.setString(3, post.getRequirements());
            ps.setDate(4, new java.sql.Date(post.getPostedDate().getTime()));
            ps.setDate(5, post.getExpiryDate() != null ? new java.sql.Date(post.getExpiryDate().getTime()) : null);
            ps.setString(6, post.getStatus());
            ps.setInt(7, post.getCreatedBy());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) post.setPostId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(RecruitmentPost post) throws Exception {
        String sql = "UPDATE RecruitmentPosts SET title=?, description=?, requirements=?, expiry_date=?, status=? WHERE post_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getDescription());
            ps.setString(3, post.getRequirements());
            ps.setDate(4, post.getExpiryDate() != null ? new java.sql.Date(post.getExpiryDate().getTime()) : null);
            ps.setString(5, post.getStatus());
            ps.setInt(6, post.getPostId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int id) throws Exception {
        String sql = "DELETE FROM RecruitmentPosts WHERE post_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int countByStatus(String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM RecruitmentPosts WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private RecruitmentPost map(ResultSet rs) throws SQLException {
        RecruitmentPost p = new RecruitmentPost();
        p.setPostId(rs.getInt("post_id"));
        p.setTitle(rs.getString("title"));
        p.setDescription(rs.getString("description"));
        p.setRequirements(rs.getString("requirements"));
        p.setPostedDate(rs.getDate("posted_date"));
        p.setExpiryDate(rs.getDate("expiry_date"));
        p.setStatus(rs.getString("status"));
        p.setCreatedBy(rs.getInt("created_by"));
        return p;
    }
    public List<RecruitmentPost> findRecent(int limit) throws Exception {
        List<RecruitmentPost> list = new ArrayList<>();
        String sql = "SELECT TOP (?) post_id, title, description, requirements, posted_date, expiry_date, status, created_by FROM RecruitmentPosts ORDER BY posted_date DESC";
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