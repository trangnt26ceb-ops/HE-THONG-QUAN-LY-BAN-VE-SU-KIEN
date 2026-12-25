package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lop quan ly ket noi JDBC toi Microsoft SQL Server.
 * Dat tap trung mot cho de khi doi mat khau hoac ten server chi can sua 1 file duy nhat.
 */
public class DBConnection {

    // ---- THONG TIN CAU HINH KET NOI (BAN TU DIEN PHU HOP VOI MAY CUA MINH) ----
    private static final String SERVER = "localhost";
    private static final String PORT = "1433";
    private static final String DATABASE_NAME = "event_ticketing";

    // Tai khoan SQL Server Authentication (ban da bat o Giai doan 2)
    private static final String USER = "sa";
    private static final String PASSWORD = "12345";

    // Chuoi JDBC URL ket noi den SQL Server
    // encrypt=true;trustServerCertificate=true giúp khong bi loi SSL khi chay tren may ca nhan
    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT
                    + ";databaseName=" + DATABASE_NAME
                    + ";encrypt=true;trustServerCertificate=true;";

    /**
     * Lay doi tuong Connection de cac lop DAO gui cau lenh SQL.
     * Nem ra SQLException neu ket noi that bai de noi goi tu xu ly.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Kiem tra ket noi nhanh (tra ve true neu ket noi thanh cong).
     */
    public static boolean testConnection() {
        // try-with-resources: tu dong dong Connection sau khi thoat khoi block
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.out.println("Loi ket noi SQL Server: " + e.getMessage());
            return false;
        }
    }
}