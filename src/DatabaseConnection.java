import java.sql.*;

public class DatabaseConnection {
    private static Connection conn;

    public static Connection connect() {
        try {
            if (conn == null) {
                String url = "jdbc:mysql://localhost:3306/pelaporan_fasilitas";
                String user = "root";
                String pass = "";

                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(url, user, pass);
                System.out.println("✓ Database terhubung!");
            }
        } catch (Exception e) {
            System.out.println("✗ Koneksi gagal: " + e.getMessage());
        }
        return conn;
    }
}