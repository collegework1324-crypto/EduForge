package com.eduforge.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnectionUtil {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/eduforge?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root123";

    private static String getEnvOrDefault(String envKey, String fallbackKey, String defaultValue) {
        String val = System.getenv(envKey);
        if (val != null && !val.trim().isEmpty()) return val.trim();
        if (fallbackKey != null) {
            val = System.getenv(fallbackKey);
            if (val != null && !val.trim().isEmpty()) return val.trim();
        }
        return defaultValue;
    }

    public static String getURL() {
        String dbUrl = getEnvOrDefault("DB_URL", "MYSQL_URL", null);
        if (dbUrl != null) return dbUrl;

        String databaseUrl = System.getenv("DATABASE_URL");
        if (databaseUrl != null && !databaseUrl.trim().isEmpty()) return databaseUrl.trim();

        String mysqlHost = System.getenv("MYSQLHOST");
        String mysqlPort = getEnvOrDefault("MYSQLPORT", null, "3306");
        String mysqlDb = getEnvOrDefault("MYSQLDATABASE", "MYSQL_DATABASE", "eduforge");

        if (mysqlHost != null && !mysqlHost.trim().isEmpty()) {
            return "jdbc:mysql://" + mysqlHost.trim() + ":" + mysqlPort + "/" + mysqlDb + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true";
        }

        return DEFAULT_URL;
    }

    public static String getUser() {
        return getEnvOrDefault("DB_USER", "MYSQLUSER", DEFAULT_USER);
    }

    public static String getPassword() {
        return getEnvOrDefault("DB_PASSWORD", "MYSQLPASSWORD", DEFAULT_PASSWORD);
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to register MySQL JDBC Driver", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getURL(), getUser(), getPassword());
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
