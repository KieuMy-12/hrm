package dao;

import model.Position;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PositionDAO {

    public Position findById(int posId) throws Exception {
        String sql = "SELECT pos_id, pos_name, base_salary FROM Positions WHERE pos_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, posId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Position> findAll() throws Exception {
        List<Position> list = new ArrayList<>();
        String sql = "SELECT pos_id, pos_name, base_salary FROM Positions ORDER BY pos_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Position pos) throws Exception {
        String sql = "INSERT INTO Positions (pos_name, base_salary) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pos.getPosName());
            ps.setBigDecimal(2, pos.getBaseSalary());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) pos.setPosId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Position pos) throws Exception {
        String sql = "UPDATE Positions SET pos_name = ?, base_salary = ? WHERE pos_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pos.getPosName());
            ps.setBigDecimal(2, pos.getBaseSalary());
            ps.setInt(3, pos.getPosId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int posId) throws Exception {
        // Bước 1: Kiểm tra ràng buộc với RecruitmentRequests
        if (isReferencedByRecruitmentRequests(posId)) {
            // Không xóa được, trả về false và có thể log
            System.err.println("Không thể xóa chức vụ " + posId + " vì còn yêu cầu tuyển dụng tham chiếu.");
            return false;
        }

        // Bước 2: Thực hiện xóa nếu không có ràng buộc
        String sql = "DELETE FROM Positions WHERE pos_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, posId);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Position map(ResultSet rs) throws SQLException {
        Position p = new Position();
        p.setPosId(rs.getInt("pos_id"));
        p.setPosName(rs.getString("pos_name"));
        p.setBaseSalary(rs.getBigDecimal("base_salary"));
        return p;
    }
    public List<Position> searchWithPagination(String keyword, int offset, int limit) throws Exception {
        List<Position> list = new ArrayList<>();
        String sql = "SELECT pos_id, pos_name, base_salary FROM Positions WHERE 1=1";
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND pos_name LIKE ?";
        }
        sql += " ORDER BY pos_id OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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

    public int countSearch(String keyword) throws Exception {
        String sql = "SELECT COUNT(*) FROM Positions WHERE 1=1";
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " AND pos_name LIKE ?";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
    public int countAll() throws Exception {
        String sql = "SELECT COUNT(*) FROM Positions";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Position> findRecent(int limit) throws Exception {
        List<Position> list = new ArrayList<>();
        String sql = "SELECT pos_id, pos_name, base_salary, created_at FROM Positions ORDER BY created_at DESC OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    public boolean isReferencedByOtherTables(int posId) throws Exception {
        String sql = "SELECT COUNT(*) FROM RecruitmentRequests WHERE position_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, posId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return true;
                }
            }
        }
        // Kiểm tra thêm các bảng khác nếu cần
        return false;
    }
    public boolean isReferencedByRecruitmentRequests(int posId) throws Exception {
        String sql = "SELECT COUNT(*) FROM RecruitmentRequests WHERE position_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, posId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}