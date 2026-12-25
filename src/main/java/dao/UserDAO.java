package dao;

import model.User;
import util.DBConnection;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Lop thao tac du lieu cho bang dbo.users.
 */
public class UserDAO {

    /**
     * Kiem tra dang nhap bang username va mat khau goc.
     * Tra ve doi tuong User neu dung va tai khoan dang hoat dong, nguoc lai tra ve null.
     */
    public User login(String username, String plainPassword) {
        String sql = "SELECT user_id, full_name, username, password_hash, role, is_active "
                + "FROM dbo.users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean active = rs.getBoolean("is_active");
                    String storedHash = rs.getString("password_hash");

                    if (!active) {
                        return null; // Tai khoan da bi khoa
                    }
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("full_name"),
                                rs.getString("username"),
                                storedHash,
                                rs.getString("role"),
                                active
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi dang nhap: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lay toan bo danh sach tai khoan.
     */
    public ArrayList<User> getAll() {
        ArrayList<User> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, username, password_hash, role, is_active "
                + "FROM dbo.users ORDER BY user_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new User(
                        rs.getInt("user_id"),
                        rs.getString("full_name"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getBoolean("is_active")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay danh sach user: " + e.getMessage());
        }
        return list;
    }

    /**
     * Tim kiem tai khoan theo ho ten hoac username.
     */
    public ArrayList<User> search(String keyword) {
        ArrayList<User> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, username, password_hash, role, is_active "
                + "FROM dbo.users WHERE full_name LIKE ? OR username LIKE ? ORDER BY user_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new User(
                            rs.getInt("user_id"),
                            rs.getString("full_name"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("role"),
                            rs.getBoolean("is_active")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi tim kiem user: " + e.getMessage());
        }
        return list;
    }

    /**
     * Them tai khoan moi (tu dong bam mat khau bang SHA-256).
     */
    public boolean insert(User user, String plainPassword) {
        String sql = "INSERT INTO dbo.users (full_name, username, password_hash, role, is_active) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, PasswordUtil.hashPassword(plainPassword));
            ps.setString(4, user.getRole());
            ps.setBoolean(5, user.isActive());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi them user: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cap nhat ho ten va vai tro tai khoan.
     */
    public boolean update(User user) {
        String sql = "UPDATE dbo.users SET full_name = ?, role = ?, is_active = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getRole());
            ps.setBoolean(3, user.isActive());
            ps.setInt(4, user.getUserId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi cap nhat user: " + e.getMessage());
            return false;
        }
    }

    /**
     * Khoa hoac mo khoa tai khoan.
     */
    public boolean setActiveStatus(int userId, boolean active) {
        String sql = "UPDATE dbo.users SET is_active = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi khoa/mo khoa user: " + e.getMessage());
            return false;
        }
    }

    /**
     * Doi mat khau cho mot tai khoan.
     */
    public boolean changePassword(int userId, String newPlainPassword) {
        String sql = "UPDATE dbo.users SET password_hash = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, PasswordUtil.hashPassword(newPlainPassword));
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi doi mat khau: " + e.getMessage());
            return false;
        }
    }

    /**
     * Kiem tra username da ton tai trong CSDL chua.
     */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM dbo.users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Loi kiem tra username: " + e.getMessage());
        }
        return false;
    }
}