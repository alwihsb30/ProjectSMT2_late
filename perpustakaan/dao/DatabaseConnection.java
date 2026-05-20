package perpustakaan.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/perpustakaan";
    private static final String USER = "root";
    private static final String PASS = "";
    private static Connection connection;
    
    // Konstruktor private agar tidak bisa di-instansiasi dari luar (Singleton)
    private DatabaseConnection() {}
    
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASS);
            }
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Gagal terhubung ke Database MySQL!");
            // Melempar error agar aplikasi berhenti daripada menghasilkan NullPointerException di DAO
            throw new RuntimeException(e); 
        }
            
        return connection;
    }
}