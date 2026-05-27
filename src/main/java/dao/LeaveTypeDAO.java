package dao;

import model.LeaveType;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveTypeDAO {
    public List<LeaveType> findAll() throws Exception {
        List<LeaveType> list = new ArrayList<>();
        String sql = "SELECT leave_type_id, type_name, default_days_per_year FROM LeaveTypes ORDER BY leave_type_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LeaveType lt = new LeaveType();
                lt.setLeaveTypeId(rs.getInt("leave_type_id"));
                lt.setTypeName(rs.getString("type_name"));
                lt.setDefaultDaysPerYear(rs.getBigDecimal("default_days_per_year"));
                list.add(lt);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}