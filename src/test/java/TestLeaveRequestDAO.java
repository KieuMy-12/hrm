
import dao.LeaveRequestDAO;
import util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TestLeaveRequestDAO {
    public static void main(String[] args) {
        int leaveId = 29; // chọn đơn đang pending
        try {
            // Kiểm tra trạng thái trước khi cancel
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT status FROM LeaveRequests WHERE leave_id = ?")) {
                ps.setInt(1, leaveId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    System.out.println("Status before: " + rs.getString("status"));
                }
            }

            LeaveRequestDAO dao = new LeaveRequestDAO();
            boolean result = dao.cancel(leaveId);
            System.out.println("Cancel result: " + result);

            // Kiểm tra sau
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT status FROM LeaveRequests WHERE leave_id = ?")) {
                ps.setInt(1, leaveId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    System.out.println("Status after: " + rs.getString("status"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}