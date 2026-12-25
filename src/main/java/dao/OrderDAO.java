package dao;

import model.Order;
import util.DBConnection;
import util.TicketCodeGenerator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Lop thao tac du lieu cho bang dbo.orders va cac truy van thong ke doanh thu.
 */
public class OrderDAO {

    /**
     * Ban ve tai quay su dung JDBC TRANSACTION.
     * Tra ve danh sach ma ve (TK-XXXXXX) vua phat hanh neu thanh cong.
     * Tra ve danh sach rong (size == 0) neu that bai (da tu dong rollback).
     */
    public ArrayList<String> sellTickets(Order order) {
        ArrayList<String> generatedCodes = new ArrayList<>();

        String checkSql = "SELECT total_quantity, sold_quantity, max_per_order, price "
                + "FROM dbo.ticket_types WHERE ticket_type_id = ?";
        String insertOrderSql = "INSERT INTO dbo.orders "
                + "(user_id, ticket_type_id, customer_name, customer_phone, customer_email, "
                + "quantity, total_amount, payment_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PAID')";
        String updateStockSql = "UPDATE dbo.ticket_types "
                + "SET sold_quantity = sold_quantity + ? "
                + "WHERE ticket_type_id = ? AND (sold_quantity + ?) <= total_quantity";
        String checkCodeSql = "SELECT COUNT(*) FROM dbo.tickets WHERE ticket_code = ?";
        String insertTicketSql = "INSERT INTO dbo.tickets (order_id, ticket_code, is_checked_in) "
                + "VALUES (?, ?, 0)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            // TAT che do tu dong luu de bat dau mot Transaction
            conn.setAutoCommit(false);

            // BUOC 0: Kiem tra ton kho, gioi han mua va tinh lai tong tien cho chinh xac
            int remaining;
            int maxPerOrder;
            double unitPrice;
            try (PreparedStatement psCheck = conn.prepareStatement(checkSql)) {
                psCheck.setInt(1, order.getTicketTypeId());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return new ArrayList<>();
                    }
                    remaining = rs.getInt("total_quantity") - rs.getInt("sold_quantity");
                    maxPerOrder = rs.getInt("max_per_order");
                    unitPrice = rs.getDouble("price");
                }
            }

            if (order.getQuantity() <= 0 || order.getQuantity() > remaining || order.getQuantity() > maxPerOrder) {
                conn.rollback();
                return new ArrayList<>();
            }

            double realTotal = unitPrice * order.getQuantity();
            order.setTotalAmount(realTotal);

            // BUOC 1: Luu don hang vao bang orders va lay ra order_id vua tao
            int newOrderId = -1;
            try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setInt(1, order.getUserId());
                psOrder.setInt(2, order.getTicketTypeId());
                psOrder.setString(3, order.getCustomerName());
                psOrder.setString(4, order.getCustomerPhone());
                psOrder.setString(5, order.getCustomerEmail());
                psOrder.setInt(6, order.getQuantity());
                psOrder.setDouble(7, realTotal);

                psOrder.executeUpdate();
                try (ResultSet keys = psOrder.getGeneratedKeys()) {
                    if (keys.next()) {
                        newOrderId = keys.getInt(1);
                        order.setOrderId(newOrderId);
                    }
                }
            }

            if (newOrderId == -1) {
                conn.rollback();
                return new ArrayList<>();
            }

            // BUOC 2: Cap nhat tang sold_quantity trong bang ticket_types
            try (PreparedStatement psStock = conn.prepareStatement(updateStockSql)) {
                psStock.setInt(1, order.getQuantity());
                psStock.setInt(2, order.getTicketTypeId());
                psStock.setInt(3, order.getQuantity());

                int updatedRows = psStock.executeUpdate();
                if (updatedRows == 0) {
                    conn.rollback();
                    return new ArrayList<>();
                }
            }

            // BUOC 3: Sinh du so luong ma ve duy nhat va luu vao bang tickets
            for (int i = 0; i < order.getQuantity(); i++) {
                String code = generateUniqueCode(conn, checkCodeSql, generatedCodes);
                try (PreparedStatement psTicket = conn.prepareStatement(insertTicketSql)) {
                    psTicket.setInt(1, newOrderId);
                    psTicket.setString(2, code);
                    psTicket.executeUpdate();
                }
                generatedCodes.add(code);
            }

            // CA 3 BUOC DEU THANH CONG -> CHOT LUU VAO SQL SERVER
            conn.commit();
            return generatedCodes;

        } catch (SQLException e) {
            System.out.println("Loi giao dich ban ve (da rollback): " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.out.println("Loi khi rollback: " + ex.getMessage());
                }
            }
            return new ArrayList<>();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.out.println("Loi dong ket noi: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Ham ho tro dam bao ma ve TK-XXXXXX khong trung voi DB va khong trung trong cung don hang.
     */
    private String generateUniqueCode(Connection conn, String checkSql, ArrayList<String> currentBatch)
            throws SQLException {
        while (true) {
            String candidate = TicketCodeGenerator.generateCode();
            if (currentBatch.contains(candidate)) {
                continue;
            }
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, candidate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        return candidate;
                    }
                }
            }
        }
    }

    /**
     * Lay tong doanh thu (chi tinh cac don hang PAID).
     */
    public double getTotalRevenue() {
        String sql = "SELECT ISNULL(SUM(total_amount), 0) FROM dbo.orders WHERE payment_status = 'PAID'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.out.println("Loi tinh tong doanh thu: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Lay tong so ve da ban trong toan he thong.
     */
    public int getTotalSoldTickets() {
        String sql = "SELECT ISNULL(SUM(sold_quantity), 0) FROM dbo.ticket_types";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Loi tinh tong ve da ban: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Lay tong so ve con lai trong toan he thong.
     */
    public int getTotalRemainingTickets() {
        String sql = "SELECT ISNULL(SUM(total_quantity - sold_quantity), 0) FROM dbo.ticket_types";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Loi tinh tong ve con lai: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Lay bang thong ke doanh thu theo tung su kien va tung hang ve (phuc vu JTable).
     * Neu eventId <= 0 thi lay tat ca su kien.
     */
    public ArrayList<Object[]> getRevenueReport(int eventId) {
        ArrayList<Object[]> rows = new ArrayList<>();
        String sql = "SELECT e.event_name, tt.ticket_name, tt.total_quantity, tt.sold_quantity, "
                + "(tt.total_quantity - tt.sold_quantity) AS remaining_qty, "
                + "ISNULL(SUM(CASE WHEN o.payment_status = 'PAID' THEN o.total_amount ELSE 0 END), 0) AS revenue "
                + "FROM dbo.events e "
                + "JOIN dbo.ticket_types tt ON e.event_id = tt.event_id "
                + "LEFT JOIN dbo.orders o ON tt.ticket_type_id = o.ticket_type_id ";

        if (eventId > 0) {
            sql += "WHERE e.event_id = ? ";
        }
        sql += "GROUP BY e.event_name, tt.ticket_name, tt.total_quantity, tt.sold_quantity "
                + "ORDER BY e.event_name ASC, tt.ticket_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (eventId > 0) {
                ps.setInt(1, eventId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[6];
                    row[0] = rs.getString("event_name");
                    row[1] = rs.getString("ticket_name");
                    row[2] = rs.getInt("total_quantity");
                    row[3] = rs.getInt("sold_quantity");
                    row[4] = rs.getInt("remaining_qty");
                    row[5] = rs.getDouble("revenue");
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi lay bao cao doanh thu: " + e.getMessage());
        }
        return rows;
    }
}