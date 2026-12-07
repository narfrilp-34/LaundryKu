package laundryku.util;

import java.sql.*;

public class Koneksi {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/laundryku", "root", "PASSWORD_ANDA");
    }
}