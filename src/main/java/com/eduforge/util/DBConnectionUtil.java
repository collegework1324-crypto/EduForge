package com.eduforge.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnectionUtil {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/eduforge?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root123";

    private static String getEnv(String key) {
        String val = System.getenv(key);
        return (val != null && !val.trim().isEmpty()) ? val.trim() : null;
    }

    public static String getURL() {
        String url = getEnv("DB_URL");
        if (url == null) url = getEnv("MYSQL_URL");
        if (url == null) url = getEnv("DATABASE_URL");

        if (url != null) {
            if (url.startsWith("mysql://")) {
                url = "jdbc:" + url;
            }
            if (!url.contains("useSSL=")) {
                url += (url.contains("?") ? "&" : "?") + "useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true";
            }
            return url;
        }

        String host = getEnv("MYSQLHOST");
        String port = getEnv("MYSQLPORT");
        if (port == null) port = "3306";
        String db = getEnv("MYSQLDATABASE");
        if (db == null) db = getEnv("MYSQL_DATABASE");

        if (host != null) {
            return "jdbc:mysql://" + host + ":" + port + "/" + (db != null ? db : "railway") + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true";
        }

        return DEFAULT_URL;
    }

    public static String getUser() {
        String user = getEnv("DB_USER");
        if (user == null) user = getEnv("MYSQLUSER");
        return (user != null) ? user : DEFAULT_USER;
    }

    public static String getPassword() {
        String pass = getEnv("DB_PASSWORD");
        if (pass == null) pass = getEnv("MYSQLPASSWORD");
        if (pass == null) pass = getEnv("MYSQL_ROOT_PASSWORD");
        return (pass != null) ? pass : DEFAULT_PASSWORD;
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
