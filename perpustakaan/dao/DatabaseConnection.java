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

    // TODO: lengkapi method dan validasi lanjutan
}
