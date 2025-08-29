package databaseConnection;

import java.sql.*;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/smart_companion";
    private static final String USER = "root";
    private static final String PASS = "";

    private DBConnection() {
        // Private constructor to prevent instantiation
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
    }

    public static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ignored) {}
        }
    }

    public static void closeQuietly(Statement stmt) {
        if (stmt != null) {
            try { stmt.close(); }
            catch (SQLException ignored) {}
        }
    }

    public static void closeQuietly(ResultSet rs) {
        if (rs != null) {
            try { rs.close(); }
            catch (SQLException ignored) {}
        }
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                }
            } catch (SQLException ignored) {}
        }
    }
}
