package dao;

import model.Event;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

/**
 * Lop thao tac du lieu cho bang dbo.events.
 */
public class EventDAO {

    /**
     * Lay tat ca su kien, sap xep theo thoi gian bat dau.
     */
    public ArrayList<Event> getAll() {
        ArrayList<Event> list = new ArrayList<>();
        String sql = "SELECT event_id, event_name, description, location, start_time, end_time "
                + "FROM dbo.events ORDER BY start_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay danh sach su kien: " + e.getMessage());
        }
        return list;
    }

    /**
     * Lay chi cac su kien UPCOMING (dung cho man hinh Ban ve).
     */
    public ArrayList<Event> getUpcomingEvents() {
        ArrayList<Event> result = new ArrayList<>();
        ArrayList<Event> all = getAll();
        for (int i = 0; i < all.size(); i++) {
            Event ev = all.get(i);
            if ("UPCOMING".equals(ev.getStatus())) {
                result.add(ev);
            }
        }
        return result;
    }

    /**
     * Tim kiem su kien theo ten hoac dia diem.
     */
    public ArrayList<Event> search(String keyword) {
        ArrayList<Event> list = new ArrayList<>();
        String sql = "SELECT event_id, event_name, description, location, start_time, end_time "
                + "FROM dbo.events WHERE event_name LIKE ? OR location LIKE ? "
                + "ORDER BY start_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi tim kiem su kien: " + e.getMessage());
        }
        return list;
    }

    /**
     * Them su kien moi.
     */
    public boolean insert(Event event) {
        String sql = "INSERT INTO dbo.events (event_name, description, location, start_time, end_time) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, event.getEventName());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getLocation());
            ps.setTimestamp(4, Timestamp.valueOf(event.getStartTime()));
            ps.setTimestamp(5, Timestamp.valueOf(event.getEndTime()));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi them su kien: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cap nhat thong tin su kien.
     */
    public boolean update(Event event) {
        String sql = "UPDATE dbo.events SET event_name = ?, description = ?, location = ?, "
                + "start_time = ?, end_time = ? WHERE event_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, event.getEventName());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getLocation());
            ps.setTimestamp(4, Timestamp.valueOf(event.getStartTime()));
            ps.setTimestamp(5, Timestamp.valueOf(event.getEndTime()));
            ps.setInt(6, event.getEventId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi cap nhat su kien: " + e.getMessage());
            return false;
        }
    }

    /**
     * Kiem tra su kien da co don hang nao chua (de ngan xoa nham lich su giao dich).
     */
    public boolean hasOrders(int eventId) {
        String sql = "SELECT COUNT(*) FROM dbo.orders o "
                + "JOIN dbo.ticket_types tt ON o.ticket_type_id = tt.ticket_type_id "
                + "WHERE tt.event_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi kiem tra don hang cua su kien: " + e.getMessage());
        }
        return false;
    }

    /**
     * Xoa su kien khi chua co don hang (xoa luon cac hang ve cua su kien do).
     */
    public boolean delete(int eventId) {
        if (hasOrders(eventId)) {
            return false;
        }
        String deleteTicketTypesSql = "DELETE FROM dbo.ticket_types WHERE event_id = ?";
        String deleteEventSql = "DELETE FROM dbo.events WHERE event_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(deleteTicketTypesSql);
                 PreparedStatement ps2 = conn.prepareStatement(deleteEventSql)) {

                ps1.setInt(1, eventId);
                ps1.executeUpdate();

                ps2.setInt(1, eventId);
                int rows = ps2.executeUpdate();

                conn.commit();
                return rows > 0;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Loi xoa su kien: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Loi ket noi khi xoa su kien: " + e.getMessage());
            return false;
        }
    }

    /**
     * Dem tong so su kien trong he thong (phuc vu Dashboard).
     */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM dbo.events";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Loi dem su kien: " + e.getMessage());
        }
        return 0;
    }

    private Event mapRow(ResultSet rs) throws SQLException {
        return new Event(
                rs.getInt("event_id"),
                rs.getString("event_name"),
                rs.getString("description"),
                rs.getString("location"),
                rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getTimestamp("end_time").toLocalDateTime()
        );
    }
}