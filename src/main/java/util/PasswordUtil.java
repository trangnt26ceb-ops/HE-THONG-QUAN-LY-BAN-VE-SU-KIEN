package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Lop ho tro bam mat khau bang thuat toan SHA-256 co san trong Java.
 * Ket qua la chuoi 64 ky tu viet thuong, khop voi HAM HASHBYTES('SHA2_256', ...) trong SQL Server.
 */
public class PasswordUtil {

    /**
     * Bam mot chuoi mat khau goc thanh chuoi SHA-256 (hex chu thuong).
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            return "";
        }
        try {
            // Tao doi tuong bam su dung thuat toan SHA-256
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Chuyen mat khau thanh mang byte (chuan UTF-8) va tien hanh bam
            byte[] hashBytes = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));

            // Chuyen tung byte thanh 2 ky tu hex (0-9, a-f)
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < hashBytes.length; i++) {
                String hex = String.format("%02x", hashBytes[i]);
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            // SHA-256 luon co san trong JDK 17 nen truong hop nay gan nhu khong xay ra
            throw new RuntimeException("Khong tim thay thuat toan SHA-256", e);
        }
    }

    /**
     * Kiem tra mat khau nguoi dung nhap vao co khop voi mat khau da bam trong CSDL khong.
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }
        String inputHash = hashPassword(plainPassword);
        return inputHash.equalsIgnoreCase(storedHash);
    }
}