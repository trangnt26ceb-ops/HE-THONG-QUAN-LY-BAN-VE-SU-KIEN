package dao;

import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Lop thao tac du lieu cho bang dbo.tickets (tra cuu va check-in ve).
 */
public class TicketDAO {

    /**
     * Lop con don gian de gom thong tin tra ve cho man hinh Check-in.
     * Dung class tinh nay giup sinh vien de doc ma khong can tao them nhieu file.
     */
    public static class TicketDetail {
        public int ticketId;
        public String ticketCode;
        public boolean checkedIn;
        public LocalDateTime checkInTime;
        public String customerName;
        public String customerPhone;
        public String ticketName;
        public String eventName;
        public LocalDateTime startTime;
        public LocalDateTime endTime;

        public String getEventStatus() {
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(startTime)) {
                return "UPCOMING";
            } else if (now.isAfter(endTime)) {
                return "ENDED";
            } else {
                return "ONGOING";
            }
        }
    }

    /**
     * Tra cuu thong tin day du cua mot ve theo ma ticket_code (VD: TK-B20002).
     * Tra ve null neu khong tim thay.
     */
    public TicketDetail findByCode(String ticketCode) {
        String sql = "SELECT t.ticket_id, t.ticket_code, t.is_checked_in, t.check_in_time, "
                + "o.customer_name, o.customer_phone, tt.ticket_name, "
                + "e.event_name, e.start_time, e.end_time "
                + "FROM dbo.tickets t "
                + "JOIN dbo.orders o ON t.order_id = o.order_id "
                + "JOIN dbo.ticket_types tt ON o.ticket_type_id = tt.ticket_type_id "
                + "JOIN dbo.events e ON tt.event_id = e.event_id "
                + "WHERE t.ticket_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ticketCode.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TicketDetail detail = new TicketDetail();
                    detail.ticketId = rs.getInt("ticket_id");
                    detail.ticketCode = rs.getString("ticket_code");
                    detail.checkedIn = rs.getBoolean("is_checked_in");
                    Timestamp ciTime = rs.getTimestamp("check_in_time");
                    detail.checkInTime = (ciTime != null) ? ciTime.toLocalDateTime() : null;
                    detail.customerName = rs.getString("customer_name");
                    detail.customerPhone = rs.getString("customer_phone");
                    detail.ticketName = rs.getString("ticket_name");
                    detail.eventName = rs.getString("event_name");
                    detail.startTime = rs.getTimestamp("start_time").toLocalDateTime();
                    detail.endTime = rs.getTimestamp("end_time").toLocalDateTime();
                    return detail;
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi tra cuu ve: " + e.getMessage());
        }
        return null;
    }

    /**
     * Xac nhan check-in ve.
     * Dieu kien AND is_checked_in = 0 giup ngan chan check-in 2 lan ngay ca trong SQL.
     */
    public boolean checkIn(int ticketId) {
        String sql = "UPDATE dbo.tickets SET is_checked_in = 1, check_in_time = SYSDATETIME() "
                + "WHERE ticket_id = ? AND is_checked_in = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ticketId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi check-in ve: " + e.getMessage());
            return false;
        }
    }

    /**
     * Dem tong so ve da check-in (phuc vu Dashboard & Bao cao).
     */
    public int countCheckedIn() {
        String sql = "SELECT COUNT(*) FROM dbo.tickets WHERE is_checked_in = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Loi dem ve da check-in: " + e.getMessage());
        }
        return 0;
    }
}