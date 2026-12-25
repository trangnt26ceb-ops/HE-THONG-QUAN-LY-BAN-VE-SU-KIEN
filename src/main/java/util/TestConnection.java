package util;

import util.DBConnection;
import util.PasswordUtil;
import util.TicketCodeGenerator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Chuong trinh nho dung de kiem tra ket noi SQL Server va cac lop util.
 */
public class TestConnection {
    public static void main(String[] args) {
        System.out.println("=== 1. KIEM TRA KET NOI SQL SERVER ===");
        if (!DBConnection.testConnection()) {
            System.out.println("Ket noi THAT BAI! Vui long kiem tra lai cau hinh.");
            return;
        }
        System.out.println("Ket noi SQL Server THANH CONG!");

        System.out.println("\n=== 2. THU DOC TAI KHOAN 'admin' & SO SANH MAT KHAU ===");
        String sql = "SELECT full_name, username, password_hash, role FROM dbo.users WHERE username = ?";

        // try-with-resources: tu dong dong Connection va PreparedStatement
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "admin"); // Gan gia tri vao dau ? thu 1
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String fullName = rs.getString("full_name");
                    String storedHash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    boolean match = PasswordUtil.verifyPassword("admin123", storedHash);
                    System.out.println("Ho ten: " + fullName + " | Vai tro: " + role);
                    System.out.println("Khop mat khau 'admin123': " + match);
                } else {
                    System.out.println("Khong tim thay tai khoan admin!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi truy van: " + e.getMessage());
        }

        System.out.println("\n=== 3. THU SINH 3 MA VE MAU ===");
        for (int i = 1; i <= 3; i++) {
            System.out.println("Ve " + i + ": " + TicketCodeGenerator.generateCode());
        }
    }
}