package com.courcach.Database;
import com.courcach.Server.Utils.PasswordUtil;

import java.sql.*;

public class DatabaseConnection {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/flight_management_system?useUnicode=true&characterEncoding=utf8",
                "root",
                "12345"
        );
    }
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            initializeDatabase(conn);
            return conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }


    private static void initializeDatabase(Connection conn) throws SQLException {
       createDefaultAdminIfNotExists(conn);
    }

    private static void createDefaultAdminIfNotExists(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE login= 'admin'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            rs.next();
            if (rs.getInt(1) == 0) {
                String salt = PasswordUtil.generateSalt();
                String passwordHash = PasswordUtil.hashPassword("admin", salt);

                String insertSql = "INSERT INTO users (login, password, firstName, lastName, email, salt, role_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    pstmt.setString(1, "admin");
                    pstmt.setString(2, passwordHash);
                    pstmt.setString(3, "System");
                    pstmt.setString(4, "Administrator");
                    pstmt.setString(5, "admin@gmail.com");
                    pstmt.setString(6, salt);
                    pstmt.setInt(7, 1);


                    int affectedRows = pstmt.executeUpdate();
                    if (affectedRows > 0) {
                        System.out.println("Админ создан");
                    }
                }
            } else {
                System.out.println("Админ уже существует");
            }
        }
    }
}