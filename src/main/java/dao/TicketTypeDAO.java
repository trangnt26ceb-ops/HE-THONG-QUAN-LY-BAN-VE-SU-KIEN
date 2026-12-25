package dao;

import model.TicketType;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Lop thao tac du lieu cho bang dbo.ticket_types.
 */
public class TicketTypeDAO {

    /**
     * Lay danh sach cac hang ve thuoc ve mot su kien cu the.
     */
    public ArrayList<TicketType> getByEventId(int eventId) {
        ArrayList<TicketType> list = new ArrayList<>();
        String sql = "SELECT ticket_type_id, event_id, ticket_name, price, total_quantity, "
                + "sold_quantity, max_per_order "
                + "FROM dbo.ticket_types WHERE event_id = ? ORDER BY price ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TicketType(
                            rs.getInt("ticket_type_id"),
                            rs.getInt("event_id"),
                            rs.getString("ticket_name"),
                            rs.getDouble("price"),
                            rs.getInt("total_quantity"),
                            rs.getInt("sold_quantity"),
                            rs.getInt("max_per_order")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi lay danh sach hang ve: " + e.getMessage());
        }
        return list;
    }

    /**
     * Them hang ve moi.
     */
    public boolean insert(TicketType tt) {
        String sql = "INSERT INTO dbo.ticket_types "
                + "(event_id, ticket_name, price, total_quantity, sold_quantity, max_per_order) "
                + "VALUES (?, ?, ?, ?, 0, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, tt.getEventId());
            ps.setString(2, tt.getTicketName());
            ps.setDouble(3, tt.getPrice());
            ps.setInt(4, tt.getTotalQuantity());
            ps.setInt(5, tt.getMaxPerOrder());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi them hang ve: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sua thong tin hang ve (khong cho phep total_quantity nho hon sold_quantity).
     */
    public boolean update(TicketType tt) {
        String sql = "UPDATE dbo.ticket_types SET ticket_name = ?, price = ?, total_quantity = ?, "
                + "max_per_order = ? WHERE ticket_type_id = ? AND ? >= sold_quantity";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tt.getTicketName());
            ps.setDouble(2, tt.getPrice());
            ps.setInt(3, tt.getTotalQuantity());
            ps.setInt(4, tt.getMaxPerOrder());
            ps.setInt(5, tt.getTicketTypeId());
            ps.setInt(6, tt.getTotalQuantity());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi cap nhat hang ve: " + e.getMessage());
            return false;
        }
    }

    /**
     * Kiem tra hang ve da co don hang chua.
     */
    public boolean hasOrders(int ticketTypeId) {
        String sql = "SELECT COUNT(*) FROM dbo.orders WHERE ticket_type_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi kiem tra don hang cua hang ve: " + e.getMessage());
        }
        return false;
    }

    /**
     * Xoa hang ve khi chua phat sinh giao dich nao.
     */
    public boolean delete(int ticketTypeId) {
        if (hasOrders(ticketTypeId)) {
            return false;
        }
        String sql = "DELETE FROM dbo.ticket_types WHERE ticket_type_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketTypeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi xoa hang ve: " + e.getMessage());
            return false;
        }
    }
}