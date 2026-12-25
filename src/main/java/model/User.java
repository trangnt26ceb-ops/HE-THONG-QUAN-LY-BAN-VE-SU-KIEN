package model;

/**
 * Lop dai dien cho tai khoan nguoi dung (Admin va Staff).
 * Tuong ung voi bang dbo.users trong SQL Server.
 */
public class User {
    private int userId;
    private String fullName;
    private String username;
    private String passwordHash;
    private String role; // "ADMIN" hoac "STAFF"
    private boolean active;

    public User() {
    }

    public User(int userId, String fullName, String username, String passwordHash, String role, boolean active) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    // --- GETTER & SETTER ---
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Ham tien ich kiem tra tai khoan co phai Admin khong.
     */
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}